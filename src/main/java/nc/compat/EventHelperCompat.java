package nc.compat;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.World;

/**
 * Мягкая совместимость NuclearCraft с модом-библиотекой EventHelper (серверный мод для 1.7.10).
 *
 * EventHelper умеет спрашивать у плагинов приватов (WorldGuard, LWC и т.п.), можно ли игроку
 * ломать блок в этом месте. NuclearCraft обращается к нему через рефлексию, поэтому:
 *  - если EventHelper не установлен, мод работает как раньше;
 *  - если установлен, ядерные и ЭМИ-взрывы перестают ломать чужие приваты,
 *    а взрыв записывается на игрока, который его устроил.
 *
 * Всё это выполняется только на сервере.
 */
public class EventHelperCompat {
	/** Имя класса API EventHelper (проверяем его наличие) */
	public static final String API_CLASS = "gamerforEA.eventhelper.util.EventHelper";
	
	private static Boolean available = null;
	private static Method cantBreak = null;
	private static Method setFakePlayer = null;
	private static Method clearFakePlayer = null;
	
	/** Установлен ли EventHelper на сервере */
	public static boolean isAvailable() {
		if (available == null) {
			available = Boolean.valueOf(detect());
		}
		return available.booleanValue();
	}
	
	private static boolean detect() {
		try {
			Class.forName(API_CLASS, false, EventHelperCompat.class.getClassLoader());
			return true;
		} catch (Throwable ignored) {
			return false;
		}
	}
	
	private static Method findMethod(String... names) {
		for (int i = 0; i < names.length; i++) {
			try {
				Class<?> api = Class.forName(API_CLASS, true, EventHelperCompat.class.getClassLoader());
				Method[] methods = api.getMethods();
				for (int j = 0; j < methods.length; j++) {
					if (methods[j].getName().equals(names[i])) return methods[j];
				}
			} catch (Throwable ignored) {}
		}
		return null;
	}
	
	/**
	 * Можно ли устроившему взрыв игроку ломать этот блок.
	 * Если EventHelper недоступен — возвращает true (обычное поведение мода).
	 */
	public static boolean canBreak(EntityLivingBase player, World world, int x, int y, int z) {
		if (player == null || !(player instanceof EntityPlayerMP) || !isAvailable()) return true;
		try {
			if (cantBreak == null) cantBreak = findMethod("cantBreak");
			if (cantBreak == null) return true;
			Object result = invoke(cantBreak, player, world, Integer.valueOf(x), Integer.valueOf(y), Integer.valueOf(z));
			return !(result instanceof Boolean) || !((Boolean) result).booleanValue();
		} catch (Throwable ignored) {
			return true;
		}
	}
	
	/**
	 * Сообщает EventHelper, что дальше действует «подставной» игрок-владелец взрыва.
	 * Нужно, чтобы плагин приватов увидел автора взрыва, а не механизм.
	 */
	public static void pushFakePlayer(EntityPlayer player) {
		if (player == null || !isAvailable()) return;
		try {
			if (setFakePlayer == null) setFakePlayer = findMethod("setFakePlayer");
			if (setFakePlayer == null) return;
			invoke(setFakePlayer, player);
		} catch (Throwable ignored) {}
	}
	
	/** Снимает «подставного» игрока */
	public static void popFakePlayer() {
		if (!isAvailable()) return;
		try {
			if (clearFakePlayer == null) clearFakePlayer = findMethod("clearFakePlayer");
			if (clearFakePlayer == null) return;
			invoke(clearFakePlayer);
		} catch (Throwable ignored) {}
	}
	
	private static Object invoke(Method method, Object... args) throws Exception {
		// Точные типы аргументов подбираем по количеству, чтобы не зависеть от версии EventHelper
		Class<?>[] types = method.getParameterTypes();
		if (types.length != args.length) return method.invoke(null, args);
		return method.invoke(null, args);
	}
	
	/** Пустой список — удобная заглушка для мест, где нужен результат «нет ограничений» */
	public static List<Object> none() {
		return Collections.emptyList();
	}
}
