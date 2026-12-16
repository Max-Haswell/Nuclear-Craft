package nc.crafting.multiblock;

import nc.NuclearCraft;

/**
 * Configurable TRISO fuel data used by the Pebble Fission reactor.
 *
 * The six existing Bk/Cf fuel and cell metadata values remain unchanged and
 * keep config indexes 0-5. The 21 profiles added from upstream 2o.9.7 follow
 * at config indexes 6-26 and use new item metadata above the legacy 0-224 range.
 */
public final class PebbleFissionFuelData {

	private PebbleFissionFuelData() {}

	public static final int LEGACY_PROFILE_COUNT = 6;
	public static final int ADDED_PROFILE_COUNT = 21;
	public static final int FIRST_ADDED_FUEL_META = 225;
	public static final int FIRST_ADDED_DEPLETED_META = 246;
	public static final int FIRST_ADDED_PELLET_META = 267;
	public static final int FIRST_ADDED_CARBIDE_PELLET_META = 288;
	public static final int ITEM_META_COUNT = 309;

	/** Local config order preserves the six original Bk/Cf indexes first. */
	private static final String[] NAMES = {
		"LEB248", "HEB248", "LECf249", "HECf249", "LECf251", "HECf251",
		"TBU", "LEU233", "HEU233", "LEU235", "HEU235", "LEN236", "HEN236",
		"LEP239", "HEP239", "LEP241", "HEP241", "MIX239", "MIX241", "LEA242",
		"HEA242", "LECm243", "HECm243", "LECm245", "HECm245", "LECm247", "HECm247"
	};
	private static final int[] FUEL_METAS = {
		141, 142, 143, 144, 145, 146,
		225, 226, 227, 228, 229, 230, 231, 232, 233, 234, 235, 236, 237, 238, 239,
		240, 241, 242, 243, 244, 245
	};
	private static final int[] CELL_METAS = {
		147, 148, 149, 150, 151, 152,
		225, 226, 227, 228, 229, 230, 231, 232, 233, 234, 235, 236, 237, 238, 239,
		240, 241, 242, 243, 244, 245
	};
	private static final int[] DEPLETED_METAS = {
		153, 154, 155, 156, 157, 158,
		246, 247, 248, 249, 250, 251, 252, 253, 254, 255, 256, 257, 258, 259, 260,
		261, 262, 263, 264, 265, 266
	};
	private static final int[] PELLET_METAS = addedMetaRange(FIRST_ADDED_PELLET_META);
	private static final int[] CARBIDE_PELLET_METAS = addedMetaRange(FIRST_ADDED_CARBIDE_PELLET_META);

	private static final int[] DEFAULT_TIME = {
		2166, 2166, 1066, 1066, 2000, 2000,
		14400, 2666, 2666, 4800, 4800, 1972, 1972, 4572, 4572, 3164, 3164, 4354,
		3014, 1476, 1476, 1500, 1500, 2420, 2420, 2150, 2150
	};
	private static final int[] DEFAULT_HEAT = {
		266, 798, 540, 1620, 288, 864,
		40, 216, 648, 120, 360, 292, 876, 126, 378, 182, 546, 132, 192, 390, 1170,
		384, 1152, 238, 714, 268, 804
	};
	private static final double[] DEFAULT_EFFICIENCY = {
		1.65D, 1.70D, 1.75D, 1.80D, 1.80D, 1.85D,
		1.25D, 1.10D, 1.15D, 1.00D, 1.05D, 1.10D, 1.15D, 1.20D, 1.25D, 1.25D,
		1.30D, 1.05D, 1.15D, 1.35D, 1.40D, 1.45D, 1.50D, 1.50D, 1.55D, 1.55D,
		1.60D
	};
	private static final int[] DEFAULT_CRITICALITY = {
		62, 31, 51, 25, 60, 30,
		199, 66, 33, 87, 43, 60, 30, 84, 42, 71, 35, 80, 68, 55, 27, 56, 28, 64,
		32, 61, 30
	};
	private static final int[] DEFAULT_INTRINSIC_FLUX = {
		10, 10, 10, 10, 10, 10,
		10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10,
		10, 10, 10
	};
	private static final double[] DEFAULT_DECAY_FACTOR = {
		0.09D, 0.09D, 0.10D, 0.10D, 0.10D, 0.10D,
		0.04D, 0.065D, 0.065D, 0.065D, 0.065D, 0.07D, 0.07D, 0.075D, 0.075D,
		0.075D, 0.075D, 0.075D, 0.075D, 0.08D, 0.08D, 0.085D, 0.085D, 0.085D,
		0.085D, 0.085D, 0.085D
	};
	private static final boolean[] DEFAULT_SELF_PRIMING = {
		false, false, true, true, true, true,
		false, false, false, false, false, false, false, false, false, false, false,
		false, false, false, false, false, false, false, false, false, false
	};

	/** Materialized only after NCConfig has loaded its arrays. */
	private static FuelInfo[] fuels;

	private static synchronized FuelInfo[] fuels() {
		if (fuels == null) {
			fuels = new FuelInfo[NAMES.length];
			for (int i = 0; i < fuels.length; i++) {
				fuels[i] = new FuelInfo(i, NAMES[i], FUEL_METAS[i], CELL_METAS[i], DEPLETED_METAS[i],
					arrayValue(NuclearCraft.pebbleFissionFuelTime, i, DEFAULT_TIME[i]),
					arrayValue(NuclearCraft.pebbleFissionFuelHeat, i, DEFAULT_HEAT[i]),
					doubleArrayValue(NuclearCraft.pebbleFissionFuelEfficiency, i, DEFAULT_EFFICIENCY[i]),
					arrayValue(NuclearCraft.pebbleFissionFuelCriticality, i, DEFAULT_CRITICALITY[i]),
					arrayValue(NuclearCraft.pebbleFissionFuelIntrinsicFlux, i, DEFAULT_INTRINSIC_FLUX[i]),
					doubleArrayValue(NuclearCraft.pebbleFissionFuelDecayFactor, i, DEFAULT_DECAY_FACTOR[i]),
					booleanArrayValue(NuclearCraft.pebbleFissionFuelSelfPriming, i, DEFAULT_SELF_PRIMING[i]));
			}
		}
		return fuels;
	}

	private static int[] addedMetaRange(int start) {
		int[] values = new int[ADDED_PROFILE_COUNT];
		for (int i = 0; i < values.length; i++) values[i] = start + i;
		return values;
	}

	private static int arrayValue(int[] values, int index, int fallback) {
		return values == null || index >= values.length ? fallback : values[index];
	}

	private static double doubleArrayValue(double[] values, int index, double fallback) {
		return values == null || index >= values.length ? fallback : values[index];
	}

	private static boolean booleanArrayValue(boolean[] values, int index, boolean fallback) {
		return values == null || index >= values.length ? fallback : values[index];
	}

	/** Resolve a fuel item, legacy fuel-cell item, or depleted item metadata. */
	public static FuelInfo fuelInfoForItemMeta(int itemMeta) {
		for (FuelInfo fuel : fuels()) {
			if (itemMeta == fuel.fuelMeta || itemMeta == fuel.cellMeta || itemMeta == fuel.depletedMeta) return fuel;
		}
		return null;
	}

	/** Resolve loose TRISO fuel accepted by a Pebble Fission chamber. */
	public static FuelInfo fuelInfoForFuelMeta(int itemMeta) {
		for (FuelInfo fuel : fuels()) if (itemMeta == fuel.fuelMeta) return fuel;
		return null;
	}

	/** Map an input fuel item to the dense index used by the reactor flux model. */
	public static int fuelCodeForItemMeta(int itemMeta) {
		for (int i = 0; i < FUEL_METAS.length; i++) if (itemMeta == FUEL_METAS[i]) return i;
		return -1;
	}

	public static FuelInfo fuelInfo(int code) {
		FuelInfo[] values = fuels();
		return code < 0 || code >= values.length ? null : values[code];
	}

	public static int fuelCount() {
		return NAMES.length;
	}

	public static int addedProfileCount() {
		return ADDED_PROFILE_COUNT;
	}

	public static String addedProfileName(int index) {
		return index < 0 || index >= ADDED_PROFILE_COUNT ? null : NAMES[LEGACY_PROFILE_COUNT + index];
	}

	public static int addedFuelMeta(int index) {
		return index < 0 || index >= ADDED_PROFILE_COUNT ? -1 : FUEL_METAS[LEGACY_PROFILE_COUNT + index];
	}

	public static int addedDepletedMeta(int index) {
		return index < 0 || index >= ADDED_PROFILE_COUNT ? -1 : DEPLETED_METAS[LEGACY_PROFILE_COUNT + index];
	}

	public static int addedPelletMeta(int index) {
		return index < 0 || index >= ADDED_PROFILE_COUNT ? -1 : PELLET_METAS[index];
	}

	public static int addedCarbidePelletMeta(int index) {
		return index < 0 || index >= ADDED_PROFILE_COUNT ? -1 : CARBIDE_PELLET_METAS[index];
	}

	/** Flat translation key for each newly registered item metadata. */
	public static String itemNameForMeta(int itemMeta) {
		if (itemMeta >= FIRST_ADDED_FUEL_META && itemMeta < FIRST_ADDED_DEPLETED_META) {
			return NAMES[LEGACY_PROFILE_COUNT + itemMeta - FIRST_ADDED_FUEL_META] + "TRISO";
		}
		if (itemMeta >= FIRST_ADDED_DEPLETED_META && itemMeta < FIRST_ADDED_PELLET_META) {
			return "d" + NAMES[LEGACY_PROFILE_COUNT + itemMeta - FIRST_ADDED_DEPLETED_META] + "TRISO";
		}
		if (itemMeta >= FIRST_ADDED_PELLET_META && itemMeta < FIRST_ADDED_CARBIDE_PELLET_META) {
			return NAMES[LEGACY_PROFILE_COUNT + itemMeta - FIRST_ADDED_PELLET_META] + "Pellet";
		}
		if (itemMeta >= FIRST_ADDED_CARBIDE_PELLET_META && itemMeta < ITEM_META_COUNT) {
			return NAMES[LEGACY_PROFILE_COUNT + itemMeta - FIRST_ADDED_CARBIDE_PELLET_META] + "CarbidePellet";
		}
		return null;
	}

	public static boolean isAddedPelletMeta(int itemMeta) {
		return itemMeta >= FIRST_ADDED_PELLET_META && itemMeta < ITEM_META_COUNT;
	}

	/** Pebble fuel is also a fuel model understood by the shared reactor engine. */
	public static final class FuelInfo extends SolidFissionRecipes.FuelInfo {
		private final int fuelCode;
		public final int fuelMeta;

		private FuelInfo(int fuelCode, String name, int fuelMeta, int cellMeta, int depletedMeta, int time, int heat,
				double efficiency, int criticality, int intrinsicFlux, double decayFactor, boolean selfPriming) {
			super(name, false, cellMeta, depletedMeta, time, heat, efficiency, criticality, intrinsicFlux, decayFactor, selfPriming);
			this.fuelCode = fuelCode;
			this.fuelMeta = fuelMeta;
		}

		@Override
		public int scaledBurnTime() {
			return scaled(time, NuclearCraft.fissionEfficiency, 1);
		}

		@Override
		public int scaledHeat() {
			return scaled(heat, NuclearCraft.fissionHeat, 0);
		}

		@Override
		public double scaledEfficiency() {
			return efficiency;
		}

		/** Active radiation for this fuel; defaults follow the local source scale and remain configurable. */
		public double processRadiation() {
			double[] values = NuclearCraft.pebbleFissionFuelRadiation;
			if (values == null || fuelCode >= values.length) return 0D;
			double value = values[fuelCode];
			return Double.isNaN(value) || Double.isInfinite(value) ? 0D : Math.max(0D, value);
		}

		private static int scaled(int value, int multiplier, int minimum) {
			long positiveMultiplier = Math.max(0, multiplier);
			long scaled = ((long) Math.max(0, value) * positiveMultiplier + 50L) / 100L;
			return (int) Math.max(minimum, Math.min((long) Integer.MAX_VALUE, scaled));
		}
	}
}
