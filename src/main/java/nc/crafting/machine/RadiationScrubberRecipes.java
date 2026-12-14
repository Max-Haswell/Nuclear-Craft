package nc.crafting.machine;

import nc.NuclearCraft;
import nc.block.fluid.EnricherFluids;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.oredict.OreDictionary;

/**
 * The three upstream 2.19d radiation-scrubber agents and their configurable
 * process stats. The item recipe consumes one borax dust; the two liquid
 * recipes consume 250 mB per batch.
 */
public final class RadiationScrubberRecipes {

	public static final int BORAX = 0;
	public static final int RADAWAY = 1;
	public static final int RADAWAY_SLOW = 2;
	public static final int RECIPE_COUNT = 3;
	public static final int FLUID_AMOUNT = 250;

	private static final int[] DEFAULT_TIME = {12000, 2400, 96000};
	private static final int[] DEFAULT_POWER = {200, 40, 20};
	private static final double[] DEFAULT_EFFICIENCY = {1D, 5D, 0.25D};
	private static final double[] DEFAULT_NON_LINEAR_PARAMETERS = {2.14280951676725D, 3D, 4D, 2D};

	private RadiationScrubberRecipes() {}

	public static int processTime(int recipe) {
		int[] values = NuclearCraft.radiationScrubberTime;
		int value = values != null && recipe >= 0 && recipe < values.length
			? values[recipe] : DEFAULT_TIME[validRecipe(recipe) ? recipe : BORAX];
		return Math.max(1, value);
	}

	public static int processPower(int recipe) {
		int[] values = NuclearCraft.radiationScrubberPower;
		int value = values != null && recipe >= 0 && recipe < values.length
			? values[recipe] : DEFAULT_POWER[validRecipe(recipe) ? recipe : BORAX];
		return Math.max(0, value);
	}

	public static double efficiency(int recipe) {
		double[] values = NuclearCraft.radiationScrubberEfficiency;
		double value = values != null && recipe >= 0 && recipe < values.length
			? values[recipe] : DEFAULT_EFFICIENCY[validRecipe(recipe) ? recipe : BORAX];
		return Double.isNaN(value) || Double.isInfinite(value) ? 0D : Math.max(0D, value);
	}

	public static boolean isNonLinear() {
		return NuclearCraft.radiationScrubberNonLinear;
	}

	public static int searchRadius() {
		int radius = NuclearCraft.radiationScrubberRadius;
		return Math.max(1, Math.min(10, radius <= 0 ? 4 : radius));
	}

	/** Maximum one-scrubber rate before recipe efficiency and obstruction. */
	public static double maximumFraction() {
		if (isNonLinear()) return 1D;
		double fraction = NuclearCraft.radiationScrubberFraction;
		if (Double.isNaN(fraction) || Double.isInfinite(fraction)) return 0.125D;
		return Math.max(0D, Math.min(1D, fraction));
	}

	public static double nonLinearFraction(double effectiveScrubbers) {
		if (effectiveScrubbers <= 0D || Double.isNaN(effectiveScrubbers)) return 0D;
		double[] configured = NuclearCraft.radiationScrubberParam;
		double a = parameter(configured, 0, DEFAULT_NON_LINEAR_PARAMETERS[0]);
		double b = parameter(configured, 1, DEFAULT_NON_LINEAR_PARAMETERS[1]);
		double c = parameter(configured, 2, DEFAULT_NON_LINEAR_PARAMETERS[2]);
		double d = parameter(configured, 3, DEFAULT_NON_LINEAR_PARAMETERS[3]);
		if (a <= 1D || b <= 0D || c <= 0D || d <= 0D) return 0D;

		double exponent = Math.pow(effectiveScrubbers / b,
			Math.pow(effectiveScrubbers / c + 1D, 1D / d));
		if (Double.isInfinite(exponent)) return 1D;
		if (Double.isNaN(exponent)) return 0D;
		double fraction = 1D - Math.pow(a, -exponent);
		if (Double.isNaN(fraction) || Double.isInfinite(fraction)) return 0D;
		return Math.max(0D, Math.min(1D, fraction));
	}

	public static boolean isBorax(ItemStack stack) {
		if (stack == null || stack.getItem() == null) return false;
		int[] ids = OreDictionary.getOreIDs(stack);
		for (int i = 0; i < ids.length; i++) {
			if ("dustBorax".equals(OreDictionary.getOreName(ids[i]))) return true;
		}
		return false;
	}

	public static int fluidRecipe(FluidStack input) {
		if (input == null || input.getFluid() == null) return -1;
		if (input.getFluid() == fluid("radaway")) return RADAWAY;
		if (input.getFluid() == fluid("radaway_slow")) return RADAWAY_SLOW;
		return -1;
	}

	public static Fluid inputFluid(int recipe) {
		if (recipe == RADAWAY) return fluid("radaway");
		if (recipe == RADAWAY_SLOW) return fluid("radaway_slow");
		return null;
	}

	public static Fluid outputFluid(int recipe) {
		if (recipe == RADAWAY) return fluid("ethanol");
		if (recipe == RADAWAY_SLOW) return fluid("redstone_ethanol");
		return null;
	}

	private static Fluid fluid(String name) {
		Fluid result = FluidRegistry.getFluid(name);
		return result != null ? result : EnricherFluids.getFluid(name);
	}

	private static double parameter(double[] values, int index, double fallback) {
		double value = values != null && index >= 0 && index < values.length ? values[index] : fallback;
		return Double.isNaN(value) || Double.isInfinite(value) ? fallback : Math.max(0.000001D, value);
	}

	private static boolean validRecipe(int recipe) {
		return recipe >= 0 && recipe < RECIPE_COUNT;
	}
}
