package nc.util;

import java.io.File;

import net.minecraftforge.common.config.Configuration;

/**
 * Настройки взрывов NuclearCraft.
 *
 * Конфиг лежит в config/Events/NuclearCraft.cfg — той же папке, что использует EventHelper,
 * чтобы все серверные правила были в одном месте.
 *
 * Можно отдельно запретить разрушение блоков у гранаты, ядерной бомбы, антиматерийной бомбы
 * и у аварии реактора. Урон существам при этом сохраняется — взрыв просто не ломает мир.
 */
public class NCExplosionConfig {
	public static final String CONFIG_PATH = "config/Events/NuclearCraft.cfg";
	
	/** Разрешить разрушение блоков ядерной гранатой */
	public static boolean grenadeBreaksBlocks = true;
	/** Разрешить разрушение блоков ядерной бомбой (nuke) */
	public static boolean nukeBreaksBlocks = true;
	/** Разрешить разрушение блоков антиматерийной бомбой */
	public static boolean antimatterBreaksBlocks = true;
	/** Разрешить разрушение блоков при аварии реактора */
	public static boolean reactorBreaksBlocks = true;
	/** Общий выключатель: false — взрывы NuclearCraft не ломают блоки вообще */
	public static boolean allExplosionsBreakBlocks = true;
	
	private static boolean loaded = false;
	
	public static void load() {
		if (loaded) return;
		loaded = true;
		try {
			Configuration config = new Configuration(new File(CONFIG_PATH));
			config.load();
			
			config.addCustomCategoryComment("Explosions",
				"Разрушение блоков взрывами NuclearCraft. Урон существам сохраняется в любом случае.");
			
			allExplosionsBreakBlocks = config.getBoolean("allExplosionsBreakBlocks", "Explosions", true,
				"Общий выключатель: если false, ни один взрыв NuclearCraft не ломает блоки.");
			grenadeBreaksBlocks = config.getBoolean("nuclearGrenadeBreaksBlocks", "Explosions", true,
				"Ядерная граната (NuclearCraft:nuclearGrenade) ломает блоки.");
			nukeBreaksBlocks = config.getBoolean("nukeBreaksBlocks", "Explosions", true,
				"Ядерная бомба (NuclearCraft:nuke) ломает блоки.");
			antimatterBreaksBlocks = config.getBoolean("antimatterBombBreaksBlocks", "Explosions", true,
				"Антиматерийная бомба (NuclearCraft:antimatterBomb) ломает блоки.");
			reactorBreaksBlocks = config.getBoolean("reactorMeltdownBreaksBlocks", "Explosions", true,
				"Авария реактора ломает блоки вокруг него.");
			
			config.save();
		} catch (Throwable ignored) {
			// конфиг недоступен — оставляем поведение по умолчанию
		}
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
	
	public static boolean reactorCanGrief() {
		load();
		return allExplosionsBreakBlocks && reactorBreaksBlocks;
	}
}
