package nc.crafting.recipe;

import java.util.List;

import nc.NuclearCraft;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;

/** Helpers for building fluid recipes without silently substituting items. */
public final class FluidRecipeHelper {
	private FluidRecipeHelper() {}

	public static FluidProcessRecipe add(List<FluidProcessRecipe> recipes,
			String[] inputNames, int[] inputAmounts, String[] outputNames, int[] outputAmounts,
			double timeMultiplier, double powerMultiplier) {
		if (recipes == null || inputNames == null || inputAmounts == null
				|| outputNames == null || outputAmounts == null
				|| inputNames.length != inputAmounts.length || outputNames.length != outputAmounts.length) return null;

		FluidStack[] inputs = resolve(inputNames, inputAmounts);
		FluidStack[] outputs = resolve(outputNames, outputAmounts);
		if (inputs == null || outputs == null) return null;

		FluidProcessRecipe recipe = new FluidProcessRecipe(inputs, outputs, timeMultiplier, powerMultiplier);
		if (!recipe.hasInputs() || !recipe.hasOutputs()) return null;
		recipes.add(recipe);
		return recipe;
	}

	private static FluidStack[] resolve(String[] names, int[] amounts) {
		FluidStack[] stacks = new FluidStack[names.length];
		for (int i = 0; i < names.length; i++) {
			if (names[i] == null) continue;
			if (amounts[i] <= 0) return null;
			Fluid fluid = fluid(names[i]);
			if (fluid == null) return null;
			stacks[i] = new FluidStack(fluid, amounts[i]);
		}
		return stacks;
	}

	/** Resolve upstream spellings to the already-registered 1.7.10 fluids. */
	public static Fluid fluid(String name) {
		if (name == null) return null;
		if ("water".equals(name)) return FluidRegistry.WATER != null ? FluidRegistry.WATER : FluidRegistry.getFluid("water");
		if ("le_water".equals(name)) return NuclearCraft.lightWater;
		if ("he_water".equals(name)) return NuclearCraft.semiHeavyWater;
		if ("heavywater".equals(name) || "heavy_water".equals(name)) return NuclearCraft.heavyWater;
		if ("sulfuric_acid".equals(name)) return NuclearCraft.sulfuricAcid;
		if ("hydrofluoric_acid".equals(name)) return NuclearCraft.hydrofluoricAcid;
		if ("sulfur_dioxide".equals(name)) return NuclearCraft.sulfurDioxide;
		if ("sulfur_trioxide".equals(name)) return NuclearCraft.sulfurTrioxide;
		if ("hydrogen_sulfide".equals(name)) {
			Fluid upstreamNamedHydrogenSulfide = FluidRegistry.getFluid(name);
			return upstreamNamedHydrogenSulfide != null ? upstreamNamedHydrogenSulfide : NuclearCraft.hydrogenSulfide;
		}
		if ("depleted_hydrogen_sulfide".equals(name)) {
			Fluid upstreamNamedDepletedHydrogenSulfide = FluidRegistry.getFluid(name);
			return upstreamNamedDepletedHydrogenSulfide != null ? upstreamNamedDepletedHydrogenSulfide : NuclearCraft.depletedHydrogenSulfide;
		}
		if ("liquid_helium".equals(name)) return NuclearCraft.liquidHelium;
		if ("liquidhelium".equals(name)) {
			Fluid upstreamNamedHelium = FluidRegistry.getFluid(name);
			return upstreamNamedHelium != null ? upstreamNamedHelium : NuclearCraft.liquidHelium;
		}
		Fluid fluid = FluidRegistry.getFluid(name);
		return fluid;
	}
}
