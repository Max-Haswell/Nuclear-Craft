package nc.crafting.multiblock;

/**
 * Undercooling lifetime model for Pebble Fission fuel.
 *
 * Upstream scales fuel lifetime by the ratio of available cooling plus a small
 * leniency to raw fission heating. This legacy implementation has one shared
 * thermal buffer instead of upstream heat clusters, so it applies the ratio to
 * the whole reactor and caps extreme rates for bounded per-tick processing.
 */
public final class PebbleFissionBurnModel {

	/** One chamber cannot hold more than a stack of 64 TRISO pellets. */
	public static final double MAX_BURN_SPEED = 64D;

	private PebbleFissionBurnModel() {}

	/** Return the remaining-lifetime factor, clamped away from zero. */
	public static double undercoolingLifetimeFactor(double rawHeating, double cooling, double leniency) {
		if (Double.isNaN(rawHeating) || rawHeating <= 0D) return 1D;
		if (Double.isInfinite(rawHeating)) return 1D / MAX_BURN_SPEED;

		double availableCooling = nonNegative(cooling) + nonNegative(leniency);
		if (Double.isInfinite(availableCooling) || availableCooling >= rawHeating) return 1D;
		if (availableCooling <= 0D) return 1D / MAX_BURN_SPEED;
		return Math.max(1D / MAX_BURN_SPEED, availableCooling / rawHeating);
	}

	/** The upstream chamber advances fuel by the inverse of its lifetime factor. */
	public static double burnSpeedMultiplier(double rawHeating, double cooling, double leniency) {
		return 1D / undercoolingLifetimeFactor(rawHeating, cooling, leniency);
	}

	private static double nonNegative(double value) {
		return Double.isNaN(value) || value <= 0D ? 0D : value;
	}
}
