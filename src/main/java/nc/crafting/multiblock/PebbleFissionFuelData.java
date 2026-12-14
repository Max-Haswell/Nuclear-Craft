package nc.crafting.multiblock;

/**
 * Default fuel parameters from upstream 2.19d's Pebble Fission recipes.
 *
 * This is data/tooltip support only: the 1.7.10 port does not yet include the
 * pebble-bed multiblock controller, chambers, or fuel-bunch simulation.
 */
public final class PebbleFissionFuelData {

	private PebbleFissionFuelData() {}

	private static final FuelInfo[] FUELS = new FuelInfo[] {
		new FuelInfo("LEB248", 141, 147, 153, 2166, 266, 1.65D, 62, 10, 0.09D, false),
		new FuelInfo("HEB248", 142, 148, 154, 2166, 798, 1.70D, 31, 10, 0.09D, false),
		new FuelInfo("LECf249", 143, 149, 155, 1066, 540, 1.75D, 51, 10, 0.10D, true),
		new FuelInfo("HECf249", 144, 150, 156, 1066, 1620, 1.80D, 25, 10, 0.10D, true),
		new FuelInfo("LECf251", 145, 151, 157, 2000, 288, 1.80D, 60, 10, 0.10D, true),
		new FuelInfo("HECf251", 146, 152, 158, 2000, 864, 1.85D, 30, 10, 0.10D, true)
	};

	/** Resolve a fresh fuel, its fuel-cell item, or its depleted-cell item. */
	public static FuelInfo fuelInfoForItemMeta(int itemMeta) {
		for (FuelInfo fuel : FUELS) {
			if (itemMeta == fuel.fuelMeta || itemMeta == fuel.cellMeta || itemMeta == fuel.depletedMeta) return fuel;
		}
		return null;
	}

	public static final class FuelInfo {
		public final String name;
		public final int fuelMeta;
		public final int cellMeta;
		public final int depletedMeta;
		public final int time;
		public final int heat;
		public final double efficiency;
		public final int criticality;
		public final int intrinsicFlux;
		public final double decayFactor;
		public final boolean selfPriming;

		private FuelInfo(String name, int fuelMeta, int cellMeta, int depletedMeta, int time, int heat,
				double efficiency, int criticality, int intrinsicFlux, double decayFactor, boolean selfPriming) {
			this.name = name;
			this.fuelMeta = fuelMeta;
			this.cellMeta = cellMeta;
			this.depletedMeta = depletedMeta;
			this.time = time;
			this.heat = heat;
			this.efficiency = efficiency;
			this.criticality = criticality;
			this.intrinsicFlux = intrinsicFlux;
			this.decayFactor = decayFactor;
			this.selfPriming = selfPriming;
		}
	}
}
