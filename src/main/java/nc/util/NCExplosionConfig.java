package nc.util;

import java.io.File;

import net.minecraftforge.common.config.Configuration;

/**
 * Настройки разрушения блоков и совместимости NuclearCraft с EventHelper.
 *
 * Все настройки находятся в config/Events/NuclearCraft.cfg, чтобы на сервере
 * не создавался отдельный NuclearCraftEventHelper.cfg.
 * Разрушение блоков всеми взрывами и выброшенной антиматерией по умолчанию выключено.
 */
public class NCExplosionConfig {
	public static final String CONFIG_PATH = "config/Events/NuclearCraft.cfg";
	private static final String LEGACY_EVENT_HELPER_CONFIG_PATH = "config/Events/NuclearCraftEventHelper.cfg";
	private static final String EVENT_HELPER_CATEGORY = "NuclearCraft";

	/** Разрешить разрушение блоков ядерной гранатой */
	public static boolean grenadeBreaksBlocks = false;
	/** Разрешить разрушение блоков ядерной бомбой (nuke) */
	public static boolean nukeBreaksBlocks = false;
	/** Разрешить разрушение блоков антиматерийной бомбой */
	public static boolean antimatterBreaksBlocks = false;
	/** Разрешить разрушение блоков предметом антиматерии, когда он упал на землю */
	public static boolean antimatterItemBreaksBlocks = false;
	/** Разрешить разрушение блоков при аварии реактора */
	public static boolean reactorBreaksBlocks = false;
	/** Общий выключатель: false — NuclearCraft не ломает блоки */
	public static boolean allExplosionsBreakBlocks = false;

	private static boolean eventHelperCompatibility = true;
	private static boolean protectExplosions = true;
	private static boolean loaded = false;

	public static synchronized void load() {
		if (loaded) return;
		loaded = true;

		File legacyConfigFile = new File(LEGACY_EVENT_HELPER_CONFIG_PATH);
		Configuration legacyConfig = loadLegacyConfig(legacyConfigFile);

		try {
			Configuration config = new Configuration(new File(CONFIG_PATH));
			config.load();

			config.addCustomCategoryComment("Explosions",
				"Разрушение блоков взрывами и предметом антиматерии. По умолчанию выключено; урон существам сохраняется.");
			config.addCustomCategoryComment(EVENT_HELPER_CATEGORY,
				"Совместимость с EventHelper и защита территорий при взрывах.");

			allExplosionsBreakBlocks = config.getBoolean("allExplosionsBreakBlocks", "Explosions", false,
				"Общий выключатель: если false, NuclearCraft не ломает блоки.");
			grenadeBreaksBlocks = config.getBoolean("nuclearGrenadeBreaksBlocks", "Explosions", false,
				"Ядерная граната (NuclearCraft:nuclearGrenade) ломает блоки.");
			nukeBreaksBlocks = config.getBoolean("nukeBreaksBlocks", "Explosions", false,
				"Ядерная бомба (NuclearCraft:nuke) ломает блоки.");
			antimatterBreaksBlocks = config.getBoolean("antimatterBombBreaksBlocks", "Explosions", false,
				"Антиматерийная бомба (NuclearCraft:antimatterBomb) ломает блоки.");
			antimatterItemBreaksBlocks = config.getBoolean("antimatterItemBreaksBlocks", "Explosions", false,
				"Предмет антиматерии (NuclearCraft:antimatter) ломает блоки, когда падает на землю.");
			reactorBreaksBlocks = config.getBoolean("reactorMeltdownBreaksBlocks", "Explosions", false,
				"Авария реактора ломает блоки вокруг него.");

			eventHelperCompatibility = config.getBoolean("compatibility", EVENT_HELPER_CATEGORY,
				legacyBoolean(legacyConfig, "compatibility", true),
				"Включить совместимость с EventHelper (проверка приватов для взрывов NuclearCraft).");
			protectExplosions = config.getBoolean("protectExplosions", EVENT_HELPER_CATEGORY,
				legacyBoolean(legacyConfig, "protectExplosions", true),
				"Уважать приваты при взрывах: блоки в чужом привате не разрушаются.");

			config.save();

			// Настройки из старого файла уже сохранены в NuclearCraft.cfg — убираем дубликат.
			if (legacyConfig != null) legacyConfigFile.delete();
		} catch (Throwable ignored) {
			// Конфиг недоступен — оставляем безопасные значения по умолчанию.
		}
	}

	private static Configuration loadLegacyConfig(File file) {
		if (!file.isFile()) return null;
		try {
			Configuration config = new Configuration(file);
			config.load();
			return config;
		} catch (Throwable ignored) {
			// Не удаляем старый файл, если его не удалось прочитать.
			return null;
		}
	}

	private static boolean legacyBoolean(Configuration legacyConfig, String key, boolean defaultValue) {
		if (legacyConfig == null) return defaultValue;
		try {
			return legacyConfig.getBoolean(key, EVENT_HELPER_CATEGORY, defaultValue, "");
		} catch (Throwable ignored) {
			return defaultValue;
		}
	}

	public static boolean isEventHelperCompatibilityEnabled() {
		load();
		return eventHelperCompatibility;
	}

	public static boolean shouldProtectExplosions() {
		load();
		return protectExplosions;
	}

	public static boolean grenadeCanGrief() {
		load();
		return allExplosionsBreakBlocks && grenadeBreaksBlocks;
	}

	public static boolean nukeCanGrief() {
		load();
		return allExplosionsBreakBlocks && nukeBreaksBlocks;
	}

	public static boolean antimatterCanGrief() {
		load();
		return allExplosionsBreakBlocks && antimatterBreaksBlocks;
	}

	public static boolean antimatterItemCanGrief() {
		load();
		return allExplosionsBreakBlocks && antimatterItemBreaksBlocks;
	}

	public static boolean reactorCanGrief() {
		load();
		return allExplosionsBreakBlocks && reactorBreaksBlocks;
	}
}
