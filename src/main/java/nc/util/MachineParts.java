package nc.util;

import nc.block.NCBlocks;
import net.minecraft.block.Block;

/**
 * Таблицы диафрагм и ситовых сборок из 2.19d.
 *
 * В апстриме это два предмета-метаданных ({@code machine_diaphragm},
 * {@code machine_sieve_assembly}), а «эффективность» и «коэффициент
 * контакта» лежат в конфиге отдельными массивами. В порте оба блока — части
 * больших машин, а runtime-значения собраны здесь в одном месте. Числа в
 * локализованных подсказках описывают значения по умолчанию.
 *
 * Порядок вариантов: стальная, полиэфирсульфоновая и цирфоновая диафрагма;
 * стальная, фторопластовая и хастеллоевая ситовая сборка.
 */
public final class MachineParts {

	private MachineParts() {}

	/** Default multipliers, ordered as steel, PES and Zirfon diaphragms. */
	public static final double[] DEFAULT_DIAPHRAGM_EFFICIENCY = {0.8D, 0.9D, 1D};
	/** Default contact factors from upstream, ordered by diaphragm material. */
	public static final double[] DEFAULT_DIAPHRAGM_CONTACT_FACTOR = {1D, 1.5D, 2D};
	/** Compatibility alias for code that reads the upstream defaults. */
	public static final double[] DIAPHRAGM_CONTACT = DEFAULT_DIAPHRAGM_CONTACT_FACTOR;
	/** Default sieve efficiencies: steel, PTFE and Hastelloy. */
	public static final double[] DEFAULT_SIEVE_EFFICIENCY = {0.8D, 0.9D, 1D};
	/** Default large-electrolyser electrode efficiencies, ordered by block metadata. */
	public static final double[] DEFAULT_CATHODE_EFFICIENCY = {0.6D, 0.8D, 1D};
	public static final double[] DEFAULT_ANODE_EFFICIENCY = {0.6D, 0.8D, 1D};
	/** Upstream fission moderator defaults: graphite, beryllium and heavy water. */
	public static final int[] DEFAULT_FISSION_MODERATOR_FLUX = {10, 22, 36};
	public static final double[] DEFAULT_FISSION_MODERATOR_EFFICIENCY = {1.1D, 1.05D, 1D};
	/** Upstream cooling rates for the 32 salt-fission heater variants. */
	public static final int[] DEFAULT_HEATER_COOLING = {
		55, 50, 85, 80, 70, 105, 90, 100, 110, 115, 145, 65, 95, 200, 195, 75,
		120, 60, 160, 130, 125, 150, 175, 170, 165, 180, 140, 135, 185, 190, 155, 205
	};

	/** Configurable block-part values loaded from the main and fission configs. */
	public static double[] DIAPHRAGM_EFFICIENCY = DEFAULT_DIAPHRAGM_EFFICIENCY.clone();
	public static double[] DIAPHRAGM_CONTACT_FACTOR = DEFAULT_DIAPHRAGM_CONTACT_FACTOR.clone();
	public static double[] SIEVE_EFFICIENCY = DEFAULT_SIEVE_EFFICIENCY.clone();
	public static double[] CATHODE_EFFICIENCY = DEFAULT_CATHODE_EFFICIENCY.clone();
	public static double[] ANODE_EFFICIENCY = DEFAULT_ANODE_EFFICIENCY.clone();
	public static int[] FISSION_MODERATOR_FLUX = DEFAULT_FISSION_MODERATOR_FLUX.clone();
	public static double[] FISSION_MODERATOR_EFFICIENCY = DEFAULT_FISSION_MODERATOR_EFFICIENCY.clone();
	public static int[] HEATER_COOLING = DEFAULT_HEATER_COOLING.clone();

	public static final String[] DIAPHRAGM_NAMES = { "sinteredSteel", "polyethersulfone", "zirfon" };
	public static final String[] SIEVE_NAMES = { "steel", "polytetrafluoroethene", "hastelloy" };
	/**
	 * All 32 upstream salt-fission heater rates. Legacy metadata 5 remains
	 * glowstone; {@link #heaterType(Block, int)} maps it to upstream index 6.
	 */
	public static final String[] HEATER_NAMES = {
		"standard", "iron", "redstone", "quartz", "obsidian", "nether_brick", "glowstone", "lapis",
		"gold", "prismarine", "slime", "end_stone", "purpur", "diamond", "emerald", "copper", "tin",
		"lead", "boron", "lithium", "magnesium", "manganese", "aluminum", "silver", "fluorite",
		"villiaumite", "carobbiite", "arsenic", "liquid_nitrogen", "liquid_helium", "enderium", "cryotheum"
	};

	public static final String[] CATHODE_NAMES = { "cathode_iron", "cathode_steel", "cathode_zirconium" };
	public static final String[] ANODE_NAMES = { "anode_copper", "anode_tin", "anode_tinsilver" };

	/** Блок по метаданным или null, если вариант неизвестен. */
	public static Block diaphragm(int meta) {
		switch (meta & 3) {
			case 0: return NCBlocks.machineDiaphragmSinteredSteel;
			case 1: return NCBlocks.machineDiaphragmPolyethersulfone;
			case 2: return NCBlocks.machineDiaphragmZirfon;
			default: return null;
		}
	}

	public static Block sieve(int meta) {
		switch (meta & 3) {
			case 0: return NCBlocks.machineSieveAssemblySteel;
			case 1: return NCBlocks.machineSieveAssemblyPolytetrafluoroethene;
			case 2: return NCBlocks.machineSieveAssemblyHastelloy;
			default: return null;
		}
	}

	/** Блоки катодов и анодов: по три варианта, вариант — метаданные. */
	public static Block cathodes() { return NCBlocks.electrolyserCathode; }

	public static Block anodes() { return NCBlocks.electrolyserAnode; }

	/** Индекс варианта диафрагмы или -1. */
	public static int diaphragmIndex(Block block) {
		for (int i = 0; i < 3; i++) if (diaphragm(i) == block) return i;
		return -1;
	}

	/** Индекс варианта ситовой сборки или -1. */
	public static int sieveIndex(Block block) {
		for (int i = 0; i < 3; i++) if (sieve(i) == block) return i;
		return -1;
	}

	/** Map an active moderator block to its upstream configuration index. */
	public static int moderatorType(Block block, int meta) {
		if (block == NCBlocks.graphiteBlock) return 0;
		if (block == NCBlocks.blockBlock && meta == 11) return 1;
		if (block == NCBlocks.blockHeavyWater || block == NCBlocks.heavyWaterModerator) return 2;
		return -1;
	}

	private static double configured(double[] values, double[] defaults, int index) {
		if (index < 0 || index >= defaults.length) return 1D;
		return values != null && index < values.length ? values[index] : defaults[index];
	}

	private static int configured(int[] values, int[] defaults, int index) {
		if (index < 0 || index >= defaults.length) return 0;
		return values != null && index < values.length ? values[index] : defaults[index];
	}

	/** Safely converts a speed multiplier into ticks, treating zero as disabled. */
	public static int operationTime(int baseTicks, double speed, int minimumTicks) {
		if (Double.isNaN(speed) || speed <= 0D) return Integer.MAX_VALUE;
		double ticks = baseTicks / speed;
		if (Double.isNaN(ticks) || ticks >= Integer.MAX_VALUE) return Integer.MAX_VALUE;
		return Math.max(minimumTicks, (int) Math.round(ticks));
	}

	public static double diaphragmEfficiency(int index) {
		return configured(DIAPHRAGM_EFFICIENCY, DEFAULT_DIAPHRAGM_EFFICIENCY, index);
	}

	public static double diaphragmContactFactor(int index) {
		return configured(DIAPHRAGM_CONTACT_FACTOR, DEFAULT_DIAPHRAGM_CONTACT_FACTOR, index);
	}

	public static double sieveEfficiency(int index) {
		return configured(SIEVE_EFFICIENCY, DEFAULT_SIEVE_EFFICIENCY, index);
	}

	public static double cathodeEfficiency(int index) {
		return configured(CATHODE_EFFICIENCY, DEFAULT_CATHODE_EFFICIENCY, index);
	}

	public static double anodeEfficiency(int index) {
		return configured(ANODE_EFFICIENCY, DEFAULT_ANODE_EFFICIENCY, index);
	}

	public static int moderatorFlux(int index) {
		return configured(FISSION_MODERATOR_FLUX, DEFAULT_FISSION_MODERATOR_FLUX, index);
	}

	public static double moderatorEfficiency(int index) {
		return configured(FISSION_MODERATOR_EFFICIENCY, DEFAULT_FISSION_MODERATOR_EFFICIENCY, index);
	}

	/**
	 * Efficiency of the best available cathode/anode. If none are present, the
	 * multiplier remains one so legacy layouts without electrodes still run.
	 */
	public static double bestCathodeEfficiency(int[] counts) {
		return best(counts, CATHODE_EFFICIENCY, DEFAULT_CATHODE_EFFICIENCY);
	}

	public static double bestAnodeEfficiency(int[] counts) {
		return best(counts, ANODE_EFFICIENCY, DEFAULT_ANODE_EFFICIENCY);
	}

	private static double best(int[] counts, double[] efficiency, double[] defaults) {
		if (counts == null) return 1D;
		double best = 0D;
		boolean found = false;
		for (int i = 0; i < counts.length && i < defaults.length; i++) {
			if (counts[i] > 0) {
				double value = configured(efficiency, defaults, i);
				best = found ? Math.max(best, value) : value;
				found = true;
			}
		}
		return found ? best : 1D;
	}

	/** Upstream heater index for either of the two 16-variant blocks. */
	public static int heaterType(Block block, int meta) {
		if (meta < 0 || meta >= 16) return -1;
		if (block == NCBlocks.saltFissionHeater) {
			if (meta <= 4) return meta;
			if (meta == 5) return 6; // Keep legacy metadata 5 as glowstone.
			if (meta == 6) return 5; // New nether-brick variant occupies the next free slot.
			return meta; // Metadata 7–15 retain their upstream indices.
		}
		if (block == NCBlocks.saltFissionHeater2) return 16 + meta;
		return -1;
	}

	/** Cooling rate for a registered heater block and its metadata. */
	public static double heaterCooling(Block block, int meta) {
		int type = heaterType(block, meta);
		return type < 0 ? heaterCooling(0) : configured(HEATER_COOLING, DEFAULT_HEATER_COOLING, type);
	}

	/** Legacy single-block lookup; metadata 5 remains the old glowstone variant. */
	public static double heaterCooling(int meta) {
		return heaterCooling(NCBlocks.saltFissionHeater, meta);
	}

	/** Best available diaphragm multiplier, or one when no diaphragms exist. */
	public static double bestDiaphragmEfficiency(int[] counts) {
		return best(counts, DIAPHRAGM_EFFICIENCY, DEFAULT_DIAPHRAGM_EFFICIENCY);
	}

	/** Best available sieve multiplier, or one when no sieve assemblies exist. */
	public static double bestSieveEfficiency(int[] counts) {
		return best(counts, SIEVE_EFFICIENCY, DEFAULT_SIEVE_EFFICIENCY);
	}
}
