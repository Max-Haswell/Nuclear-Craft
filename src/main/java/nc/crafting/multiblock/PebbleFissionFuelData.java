package nc.crafting.multiblock;

import nc.NuclearCraft;

/**
 * Configurable Bk/Cf TRISO fuel data used by the Pebble Fission reactor.
 *
 * The six profile values are checked against later upstream 2o.9.7; the
 * inspected 2.19d slice contains no Pebble reactor model. This legacy port
 * stores loose TRISO fuel in chamber inventories; cellMeta remains available
 * for the existing item recipes and tooltips.
 */
public final class PebbleFissionFuelData {

	private PebbleFissionFuelData() {}

	private static final String[] NAMES = {"LEB248", "HEB248", "LECf249", "HECf249", "LECf251", "HECf251"};
	private static final int[] FUEL_METAS = {141, 142, 143, 144, 145, 146};
	private static final int[] CELL_METAS = {147, 148, 149, 150, 151, 152};
	private static final int[] DEPLETED_METAS = {153, 154, 155, 156, 157, 158};
	private static final int[] DEFAULT_TIME = {2166, 2166, 1066, 1066, 2000, 2000};
	private static final int[] DEFAULT_HEAT = {266, 798, 540, 1620, 288, 864};
	private static final double[] DEFAULT_EFFICIENCY = {1.65D, 1.70D, 1.75D, 1.80D, 1.80D, 1.85D};
	private static final int[] DEFAULT_CRITICALITY = {62, 31, 51, 25, 60, 30};
	private static final int[] DEFAULT_INTRINSIC_FLUX = {10, 10, 10, 10, 10, 10};
	private static final double[] DEFAULT_DECAY_FACTOR = {0.09D, 0.09D, 0.10D, 0.10D, 0.10D, 0.10D};
	private static final boolean[] SELF_PRIMING = {false, false, true, true, true, true};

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
					doubleArrayValue(NuclearCraft.pebbleFissionFuelDecayFactor, i, DEFAULT_DECAY_FACTOR[i]), SELF_PRIMING[i]);
			}
		}
		return fuels;
	}

	private static int arrayValue(int[] values, int index, int fallback) {
		return values == null || index >= values.length ? fallback : values[index];
	}

	private static double doubleArrayValue(double[] values, int index, double fallback) {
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

		/** Active radiation for this fuel; defaults follow upstream's fission rate and remain configurable. */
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
