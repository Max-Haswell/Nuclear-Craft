package nc.compat;

import java.lang.reflect.Method;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.World;
import nc.util.NCExplosionConfig;

/**
 * Мягкая совместимость NuclearCraft с модом-библиотекой EventHelper (серверный мод для 1.7.10).
 *
 * EventHelper спрашивает у плагинов приватов (WorldGuard, LWC и т.п.), можно ли игроку
 * ломать блок в этом месте. NuclearCraft обращается к нему через рефлексию, поэтому:
 *  - если EventHelper не установлен, мод работает как раньше;
 *  - если установлен, ядерные и ЭМИ-взрывы перестают ломать чужие приваты.
 *
 * Всё поведение настраивается вместе с параметрами взрывов в config/Events/NuclearCraft.cfg
 */
public class EventHelperCompat {
	/**
	 * Классы API EventHelper (по ним проверяем наличие мода).
	 *
	 * В EventHelper 1.13.x нет класса {@code gamerforEA.eventhelper.util.EventHelper} —
	 * это была ошибка ранней версии моста, из-за неё живой мод не находился и в
	 * лог писалась строка «EventHelper не найден». Настоящие классы лежат в
	 * пакете {@code com.gamerforea.eventhelper} (всё строчными): главный класс
	 * мода и утилита событий, где живут {@code cantBreak} и {@code isPrivateMember}.
	 * Достаточно любого из них — мод может быть собран с другим набором утилит.
	 */
	public static final String[] API_CLASSES = {
		"com.gamerforea.eventhelper.util.EventUtils",
		"com.gamerforea.eventhelper.EventHelper"
	};
	
	/** Общий конфиг настроек NuclearCraft */
	public static final String CONFIG_PATH = NCExplosionConfig.CONFIG_PATH;
	
	private static Boolean available = null;
	private static Boolean enabled = null;
	
	private static Method cantBreak = null;
	
	/** Установлен ли EventHelper на сервере */
	public static boolean isAvailable() {
		if (available == null) available = Boolean.valueOf(detect());
		return available.booleanValue();
	}
	
	/** Включена ли совместимость (конфиг + наличие мода) */
	public static boolean isEnabled() {
		if (enabled == null) {
			enabled = Boolean.valueOf(NCExplosionConfig.isEventHelperCompatibilityEnabled());
		}
		return enabled.booleanValue() && isAvailable();
	}
	
	/** Первый найденный класс API или {@code null}, если мода нет. */
	private static Class<?> apiClass() {
		ClassLoader loader = EventHelperCompat.class.getClassLoader();
		for (int i = 0; i < API_CLASSES.length; i++) {
			try {
				return Class.forName(API_CLASSES[i], false, loader);
			} catch (Throwable ignored) { /* пробуем следующий */ }
		}
		return null;
	}
	
	private static boolean detect() {
		return apiClass() != null;
	}
	
	/**
	 * Метод API по имени и сигнатуре.
	 *
	 * Сигнатура важна: у {@code cantBreak} в EventHelper несколько перегрузок,
	 * и первая найденная по имени может оказаться не той (с {@code double}
	 * координатами вместо {@code int}). Поэтому ищем точное совпадение типов,
	 * а если его нет — любую подходящую по числу аргументов.
	 */
	private static Method findMethod(String name, Class<?>... types) {
		Class<?> api = apiClass();
		if (api == null) return null;
		try {
			return api.getMethod(name, types);
		} catch (Throwable ignored) { /* точной сигнатуры нет */ }
		try {
			Method[] methods = api.getMethods();
			for (int i = 0; i < methods.length; i++) {
				if (methods[i].getName().equals(name) && methods[i].getParameterTypes().length == types.length) {
					return methods[i];
				}
			}
		} catch (Throwable ignored) { /* EventHelper может отсутствовать — это нормально */ }
		return null;
	}
	
	/**
	 * Можно ли устроившему взрыв игроку ломать этот блок.
	 * Если EventHelper недоступен или проверка выключена — возвращает true (обычное поведение мода).
	 */
	public static boolean canBreak(EntityLivingBase player, World world, int x, int y, int z) {
		if (world == null || world.isRemote) return true;
		if (player == null || !(player instanceof EntityPlayerMP)) {
			// Взрыв устроен не игроком (машина, авария реактора) — приваты не проверяем
			return true;
		}
		if (!isEnabled()) return true;
		if (!NCExplosionConfig.shouldProtectExplosions()) return true;
		try {
			if (cantBreak == null) {
				cantBreak = findMethod("cantBreak", EntityPlayer.class, World.class, Integer.TYPE, Integer.TYPE, Integer.TYPE);
			}
			if (cantBreak == null) return true;
			Object result = cantBreak.invoke(null, player, world, Integer.valueOf(x), Integer.valueOf(y), Integer.valueOf(z));
			return !(result instanceof Boolean) || !((Boolean) result).booleanValue();
		} catch (Throwable ignored) {
			return true;
		}
	}
	
	/** Итоговая строка для лога при запуске сервера */
	public static String statusLine() {
		if (!isAvailable()) {
			return "NuclearCraft: EventHelper не найден (искали " + API_CLASSES[0] + ") — работаем в обычном режиме.";
		}
		if (!isEnabled()) {
			return "NuclearCraft: EventHelper найден, совместимость выключена (настройки: " + CONFIG_PATH + ")";
		}
		if (findMethod("cantBreak", EntityPlayer.class, World.class, Integer.TYPE, Integer.TYPE, Integer.TYPE) == null) {
			return "NuclearCraft: EventHelper найден, но в нём нет cantBreak — проверка приватов недоступна.";
		}
		return "NuclearCraft: EventHelper найден, совместимость включена (настройки: " + CONFIG_PATH + ")";
	}
	}
