package nc.compat;

import java.io.File;
import java.lang.reflect.Method;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.World;
import net.minecraftforge.common.config.Configuration;

/**
 * Мягкая совместимость NuclearCraft с модом-библиотекой EventHelper (серверный мод для 1.7.10).
 *
 * EventHelper спрашивает у плагинов приватов (WorldGuard, LWC и т.п.), можно ли игроку
 * ломать блок в этом месте. NuclearCraft обращается к нему через рефлексию, поэтому:
 *  - если EventHelper не установлен, мод работает как раньше;
 *  - если установлен, ядерные и ЭМИ-взрывы перестают ломать чужие приваты.
 *
 * Всё поведение настраивается в конфиге config/Events/NuclearCraftEventHelper.cfg
 */
public class EventHelperCompat {
	/** Имя класса API EventHelper (по нему проверяем наличие мода) */
	public static final String API_CLASS = "gamerforEA.eventhelper.util.EventHelper";
	
	/** Путь к конфигу: та же папка, что использует EventHelper */
	public static final String CONFIG_PATH = "config/Events/NuclearCraftEventHelper.cfg";
	
	private static Boolean available = null;
	private static Boolean enabled = null;
	
	private static Method cantBreak = null;
	private static Method setFakePlayer = null;
	private static Method clearFakePlayer = null;
	
	/** Установлен ли EventHelper на сервере */
	public static boolean isAvailable() {
		if (available == null) available = Boolean.valueOf(detect());
		return available.booleanValue();
	}
	
	/** Включена ли совместимость (конфиг + наличие мода) */
	public static boolean isEnabled() {
		if (enabled == null) {
			enabled = Boolean.valueOf(readBoolean("compatibility", true,
				"Включить совместимость с EventHelper (проверка приватов для взрывов NuclearCraft)."));
		}
		return enabled.booleanValue() && isAvailable();
	}
	
	private static boolean readBoolean(String key, boolean def, String comment) {
		try {
			Configuration config = new Configuration(new File(CONFIG_PATH));
			config.load();
			boolean value = config.getBoolean(key, "NuclearCraft", def, comment);
			config.save();
			return value;
		} catch (Throwable ignored) {
			return def;   // если конфиг недоступен — работаем по умолчанию
		}
	}
	
	private static boolean read(String key, boolean def, String comment) {
		return readBoolean(key, def, comment);
	}
	
	private static boolean detect() {
		try {
			Class.forName(API_CLASS, false, EventHelperCompat.class.getClassLoader());
			return true;
		} catch (Throwable ignored) {
			return false;
		}
	}
	
	private static Method findMethod(String name) {
		try {
			Class<?> api = Class.forName(API_CLASS, true, EventHelperCompat.class.getClassLoader());
			Method[] methods = api.getMethods();
			for (int i = 0; i < methods.length; i++) {
				if (methods[i].getName().equals(name)) return methods[i];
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
		if (!read("protectExplosions", true,
			"Уважать приваты при взрывах: блоки в чужом привате не разрушаются.")) return true;
		try {
			if (cantBreak == null) cantBreak = findMethod("cantBreak");
			if (cantBreak == null) return true;
			Object result = cantBreak.invoke(null, player, world, Integer.valueOf(x), Integer.valueOf(y), Integer.valueOf(z));
			return !(result instanceof Boolean) || !((Boolean) result).booleanValue();
		} catch (Throwable ignored) {
			return true;
		}
	}
	
	/** Сообщает EventHelper, что дальше действует игрок-владелец взрыва */
	public static void pushFakePlayer(EntityPlayer player) {
		if (player == null || !isEnabled()) return;
		if (!read("useFakePlayer", true,
			"Сообщать EventHelper игрока-владельца взрыва (подставной игрок), чтобы плагины приватов видели автора.")) return;
		try {
			if (setFakePlayer == null) setFakePlayer = findMethod("setFakePlayer");
			if (setFakePlayer == null) return;
			setFakePlayer.invoke(null, player);
		} catch (Throwable ignored) { /* EventHelper может отсутствовать — это нормально */ }
	}
	
	/** Снимает «подставного» игрока */
	public static void popFakePlayer() {
		if (!isEnabled()) return;
		try {
			if (clearFakePlayer == null) clearFakePlayer = findMethod("clearFakePlayer");
			if (clearFakePlayer == null) return;
			clearFakePlayer.invoke(null);
		} catch (Throwable ignored) { /* EventHelper может отсутствовать — это нормально */ }
	}
	
	/** Итоговая строка для лога при запуске сервера */
	public static String statusLine() {
		if (!isAvailable()) return "NuclearCraft: EventHelper не найден — работаем в обычном режиме.";
		return "NuclearCraft: EventHelper найден, совместимость " + (isEnabled() ? "включена" : "выключена")
			+ " (настройки: " + CONFIG_PATH + ")";
	}
	}
