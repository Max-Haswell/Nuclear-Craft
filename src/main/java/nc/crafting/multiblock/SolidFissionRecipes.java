package nc.crafting.multiblock;

import nc.NuclearCraft;
import nc.crafting.NCRecipeHelper;
import nc.item.NCItems;
import net.minecraft.item.ItemStack;

/** Fuel-cell recipes and parameters for the Solid Fuel Fission reactor. */
public class SolidFissionRecipes extends NCRecipeHelper {

	public SolidFissionRecipes() {
		super(1, 1);
	}

	public static SolidFissionRecipes instance() {
		return Holder.INSTANCE;
	}

	private static final class Holder {
		private static final SolidFissionRecipes INSTANCE = new SolidFissionRecipes();
	}

	/** Parameters for one of the 58 solid-fuel cell variants. */
	public static class FuelInfo {
		public final String name;
		public final boolean oxide;
		/** Metadata of the loaded fuel item (not the reactor block metadata). */
		public final int cellMeta;
		public final int depletedMeta;
		public final int time;
		public final int heat;
		public final double efficiency;
		public final int criticality;
		public final int intrinsicFlux;
		public final double decayFactor;
		public final boolean selfPriming;

		public FuelInfo(String name, boolean oxide, int cellMeta, int depletedMeta, int time, int heat,
				double efficiency, int criticality, int intrinsicFlux, double decayFactor, boolean selfPriming) {
			this.name = name;
			this.oxide = oxide;
			this.cellMeta = cellMeta;
			this.depletedMeta = depletedMeta;
			this.time = Math.max(1, time);
			this.heat = Math.max(0, heat);
			this.efficiency = Math.max(0D, efficiency);
			this.criticality = Math.max(1, criticality);
			this.intrinsicFlux = Math.max(0, intrinsicFlux);
			this.decayFactor = Math.max(0D, Math.min(1D, decayFactor));
			this.selfPriming = selfPriming;
		}

		public int scaledBurnTime() {
			long scaled = scale(time, NuclearCraft.fissionEfficiency);
			return clampInt(scale(scaled, NuclearCraft.solidFissionFuelTimeMultiplier), 1);
		}

		public int scaledHeat() {
			long scaled = scale(heat, NuclearCraft.fissionHeat);
			return clampInt(scale(scaled, NuclearCraft.solidFissionHeatMultiplier), 0);
		}

		public double scaledEfficiency() {
			return efficiency * Math.max(0, NuclearCraft.solidFissionEfficiencyMultiplier) / 100D;
		}

		/** Active μrad/t source from this fuel, scaled by the server config. */
		public double processRadiation() {
			double value = nc.radiation.RadiationSources.solidFissionFuelRadiation(name)
				* Math.max(0, NuclearCraft.solidFissionFuelRadiationMultiplier) / 100D;
			return Double.isNaN(value) || Double.isInfinite(value) ? 0D : Math.max(0D, value);
		}

		/** Poison raises the criticality threshold; decay heat does not change it. */
		public int criticalityAtPoison(double poisonFraction) {
			double poison = Double.isNaN(poisonFraction) ? 0D : Math.max(0D, poisonFraction);
			double value = criticality * (1D + Math.min(10D, poison));
			if (Double.isNaN(value) || value <= 0D) return 0;
			return (int) Math.min(Integer.MAX_VALUE, Math.floor(value + 0.5D));
		}

		private static long scale(long value, int multiplier) {
			long positiveMultiplier = Math.max(0, multiplier);
			return (value * positiveMultiplier + 50L) / 100L;
		}

		private static int clampInt(long value, int minimum) {
			return (int) Math.max(minimum, Math.min((long) Integer.MAX_VALUE, value));
		}
	}

	/**
	 * Code order preserves the existing solid-fission cell variants: the first
	 * eleven conventional fuels, their oxide forms, then newer isotopes, their
	 * oxides, and TBU oxide. Bk/Cf oxide, nitride and ZA forms follow; upstream
	 * solid-fission recipes do not include TRISO, giving 58 variants across four
	 * metadata-limited cell blocks (16/16/16/10).
	 */
	public static final FuelInfo[] FUELS = new FuelInfo[] {
		new FuelInfo("LEU235", false, 11, 22, 4800, 120, 1.0D, 87, 10, 0.065D, false),
		new FuelInfo("HEU235", false, 12, 23, 4800, 360, 1.05D, 43, 10, 0.065D, false),
		new FuelInfo("LEP239", false, 13, 24, 4572, 126, 1.2D, 84, 10, 0.075D, false),
		new FuelInfo("HEP239", false, 14, 25, 4572, 378, 1.25D, 35, 10, 0.075D, false),
		new FuelInfo("MOX239", false, 15, 26, 4354, 132, 1.05D, 80, 10, 0.075D, false),
		new FuelInfo("TBU", false, 16, 27, 14400, 40, 1.25D, 199, 10, 0.04D, false),
		new FuelInfo("LEU233", false, 17, 28, 2666, 216, 1.1D, 66, 10, 0.065D, false),
		new FuelInfo("HEU233", false, 18, 29, 2666, 648, 1.15D, 33, 10, 0.065D, false),
		new FuelInfo("LEP241", false, 19, 30, 3164, 182, 1.25D, 71, 10, 0.075D, false),
		new FuelInfo("HEP241", false, 20, 31, 3164, 546, 1.3D, 35, 10, 0.075D, false),
		new FuelInfo("MOX241", false, 21, 32, 3014, 192, 1.15D, 68, 10, 0.075D, false),

		new FuelInfo("LEU235", true, 59, 67, 4800, 120, 1.0D, 102, 0, 0.065D, false),
		new FuelInfo("HEU235", true, 60, 68, 4800, 360, 1.05D, 51, 0, 0.065D, false),
		new FuelInfo("LEP239", true, 61, 69, 4572, 126, 1.2D, 99, 0, 0.075D, false),
		new FuelInfo("HEP239", true, 62, 70, 4572, 378, 1.25D, 42, 0, 0.075D, false),
		new FuelInfo("LEU233", true, 63, 71, 2666, 216, 1.1D, 78, 0, 0.065D, false),
		new FuelInfo("HEU233", true, 64, 72, 2666, 648, 1.15D, 39, 0, 0.065D, false),
		new FuelInfo("LEP241", true, 65, 73, 3164, 182, 1.25D, 84, 0, 0.075D, false),
		new FuelInfo("HEP241", true, 66, 74, 3164, 546, 1.3D, 42, 0, 0.075D, false),

		new FuelInfo("LEN236", false, 99, 119, 1972, 292, 1.1D, 60, 10, 0.07D, false),
		new FuelInfo("HEN236", false, 100, 120, 1972, 876, 1.15D, 30, 10, 0.07D, false),
		new FuelInfo("LEA242", false, 101, 121, 1476, 390, 1.35D, 55, 10, 0.08D, false),
		new FuelInfo("HEA242", false, 102, 122, 1476, 1170, 1.4D, 27, 10, 0.08D, false),
		new FuelInfo("LEC243", false, 103, 123, 1500, 384, 1.45D, 56, 10, 0.085D, false),
		new FuelInfo("HEC243", false, 104, 124, 1500, 1152, 1.5D, 32, 10, 0.085D, false),
		new FuelInfo("LEC245", false, 105, 125, 2420, 238, 1.5D, 64, 10, 0.085D, false),
		new FuelInfo("HEC245", false, 106, 126, 2420, 714, 1.55D, 32, 10, 0.085D, false),
		new FuelInfo("LEC247", false, 107, 127, 2150, 268, 1.55D, 61, 10, 0.085D, false),
		new FuelInfo("HEC247", false, 108, 128, 2150, 804, 1.6D, 30, 10, 0.085D, false),

		new FuelInfo("LEN236", true, 109, 129, 1972, 292, 1.1D, 70, 0, 0.07D, false),
		new FuelInfo("HEN236", true, 110, 130, 1972, 876, 1.15D, 35, 0, 0.07D, false),
		new FuelInfo("LEA242", true, 111, 131, 1476, 390, 1.35D, 65, 0, 0.08D, false),
		new FuelInfo("HEA242", true, 112, 132, 1476, 1170, 1.4D, 32, 0, 0.08D, false),
		new FuelInfo("LEC243", true, 113, 133, 1500, 384, 1.45D, 66, 0, 0.085D, false),
		new FuelInfo("HEC243", true, 114, 134, 1500, 1152, 1.5D, 37, 0, 0.085D, false),
		new FuelInfo("LEC245", true, 115, 135, 2420, 238, 1.5D, 75, 0, 0.085D, false),
		new FuelInfo("HEC245", true, 116, 136, 2420, 714, 1.55D, 37, 0, 0.085D, false),
		new FuelInfo("LEC247", true, 117, 137, 2150, 268, 1.55D, 72, 0, 0.085D, false),
		new FuelInfo("HEC247", true, 118, 138, 2150, 804, 1.6D, 36, 0, 0.085D, false),
		new FuelInfo("TBU", true, 77, 78, 14400, 40, 1.25D, 234, 0, 0.04D, false),

		// Upstream 2.19d Bk/Cf solid-fission forms: oxide, nitride and ZA only.
		// TRISO fuels remain available as item variants but are not cell recipes.
		new FuelInfo("LEB248Oxide", true, 177, 195, 2166, 266, 1.65D, 73, 0, 0.09D, false),
		new FuelInfo("LEB248Nitride", false, 178, 196, 2716, 212, 1.65D, 91, 0, 0.09D, false),
		new FuelInfo("LEB248ZA", false, 179, 197, 1734, 332, 1.65D, 62, 0, 0.09D, false),
		new FuelInfo("HEB248Oxide", true, 180, 198, 2166, 798, 1.70D, 36, 0, 0.09D, false),
		new FuelInfo("HEB248Nitride", false, 181, 199, 2716, 636, 1.70D, 45, 0, 0.09D, false),
		new FuelInfo("HEB248ZA", false, 182, 200, 1734, 996, 1.70D, 31, 0, 0.09D, false),
		new FuelInfo("LECf249Oxide", true, 183, 201, 1066, 540, 1.75D, 60, 0, 0.10D, true),
		new FuelInfo("LECf249Nitride", false, 184, 202, 1334, 432, 1.75D, 75, 0, 0.10D, true),
		new FuelInfo("LECf249ZA", false, 185, 203, 852, 676, 1.75D, 51, 0, 0.10D, true),
		new FuelInfo("HECf249Oxide", true, 186, 204, 1066, 1620, 1.80D, 30, 0, 0.10D, true),
		new FuelInfo("HECf249Nitride", false, 187, 205, 1334, 1296, 1.80D, 37, 0, 0.10D, true),
		new FuelInfo("HECf249ZA", false, 188, 206, 852, 2028, 1.80D, 25, 0, 0.10D, true),
		new FuelInfo("LECf251Oxide", true, 189, 207, 2000, 288, 1.80D, 71, 0, 0.10D, true),
		new FuelInfo("LECf251Nitride", false, 190, 208, 2504, 230, 1.80D, 89, 0, 0.10D, true),
		new FuelInfo("LECf251ZA", false, 191, 209, 1600, 360, 1.80D, 60, 0, 0.10D, true),
		new FuelInfo("HECf251Oxide", true, 192, 210, 2000, 864, 1.85D, 35, 0, 0.10D, true),
		new FuelInfo("HECf251Nitride", false, 193, 211, 2504, 690, 1.85D, 44, 0, 0.10D, true),
		new FuelInfo("HECf251ZA", false, 194, 212, 1600, 1080, 1.85D, 30, 0, 0.10D, true)
	};

	public static FuelInfo fuelInfo(int cellCode) {
		return cellCode < 0 || cellCode >= FUELS.length ? null : FUELS[cellCode];
	}

	/** Resolve Bk/Cf raw, cell or depleted item metadata to its solid-fission data. */
	public static FuelInfo fuelInfoForItemMeta(int itemMeta) {
		int cellMeta = itemMeta;
		if (itemMeta >= 159 && itemMeta <= 176) cellMeta += 18;
		else if (itemMeta >= 195 && itemMeta <= 212) cellMeta -= 18;
		if (cellMeta < 177 || cellMeta > 194) return null;
		for (FuelInfo fuel : FUELS) {
			if (fuel.cellMeta == cellMeta) return fuel;
		}
		return null;
	}

	public static int cellVariantCount() {
		return FUELS.length;
	}

	public static int depletedMeta(int cellCode) {
		FuelInfo fuel = fuelInfo(cellCode);
		return fuel == null ? -1 : fuel.depletedMeta;
	}

	@Override
	public void addRecipes() {
		for (FuelInfo fuel : FUELS) {
			addRecipe(new ItemStack(NCItems.fuel, 1, fuel.cellMeta),
				new ItemStack(NCItems.fuel, 1, fuel.depletedMeta));
		}
	}
}
