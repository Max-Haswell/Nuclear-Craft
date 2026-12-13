package nc.crafting.multiblock;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import nc.crafting.NCRecipeHelper;
import nc.crafting.recipe.FluidProcessRecipe;
import nc.crafting.recipe.FluidRecipeHelper;
import nc.item.NCItems;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;

/** Item compatibility recipes and the upstream 2.19d liquid distillation chain. */
public class DistillerRecipes extends NCRecipeHelper {

	private static final DistillerRecipes recipes = new DistillerRecipes();

	// NCRecipeHelper calls addRecipes() from super(), so initialize these there.
	private List<FluidProcessRecipe> liquidRecipes;

	public DistillerRecipes() {
		super(1, 3);
	}

	public static final DistillerRecipes instance() {
		return recipes;
	}

	public void addRecipes() {
		liquidRecipes = new ArrayList<FluidProcessRecipe>();

		// Legacy item recipes remain available for existing 1.7.10 worlds.
		addRecipe(oreStack("dustSalt", 2), new ItemStack(NCItems.material, 2, 0), new ItemStack(NCItems.material, 1, 1));
		addRecipe(oreStack("dustUranium", 3), oreStack("dustUranium", 1), oreStack("dustLead", 1));
		addRecipe(oreStack("dustThorium", 3), oreStack("dustThorium", 1), oreStack("dustLead", 1));
		addRecipe(new ItemStack(NCItems.material, 1, 0), oreStack("dustSalt", 1), oreStack("dustLapis", 1));
		addRecipe(new ItemStack(NCItems.fuel, 1, 48), new ItemStack(NCItems.fuel, 1, 47), new ItemStack(NCItems.parts, 1, 3));

		// Upstream multiblock distiller recipes, 250 mB per input/output.
		// The depleted H2S side stream is an input to the water pre-heating step,
		// which regenerates hydrogen sulfide for the isotope-separation loop.
		fluid(new String[] {"water", "hydrogen_sulfide"}, new int[] {250, 250},
			new String[] {"le_water", "depleted_hydrogen_sulfide"}, new int[] {250, 250}, 1D, 0.5D);
		fluid(new String[] {"le_water", "hydrogen_sulfide"}, new int[] {250, 250},
			new String[] {"he_water", "depleted_hydrogen_sulfide"}, new int[] {250, 250}, 1D, 0.5D);
		fluid(new String[] {"he_water", "hydrogen_sulfide"}, new int[] {250, 250},
			new String[] {"heavy_water", "depleted_hydrogen_sulfide"}, new int[] {250, 250}, 1D, 0.5D);
		fluid(new String[] {"water", "depleted_hydrogen_sulfide"}, new int[] {250, 250},
			new String[] {"preheated_water", "hydrogen_sulfide"}, new int[] {250, 250}, 0.5D, 1D);
	}

	private void fluid(String[] inputs, int[] inputAmounts, String[] outputs, int[] outputAmounts,
			double timeMultiplier, double powerMultiplier) {
		FluidProcessRecipe recipe = FluidRecipeHelper.add(liquidRecipes, inputs, inputAmounts,
			outputs, outputAmounts, timeMultiplier, powerMultiplier);
		if (recipe == null) {
			throw new IllegalStateException("Could not resolve an upstream distiller fluid recipe");
		}
	}

	public List<FluidProcessRecipe> fluidRecipes() {
		return Collections.unmodifiableList(liquidRecipes);
	}

	/** Find a recipe using the primary-water and sulfur-side-stream tanks. */
	public FluidProcessRecipe findFluidRecipe(FluidStack[] stored) {
		for (int i = 0; i < liquidRecipes.size(); i++) {
			FluidProcessRecipe recipe = liquidRecipes.get(i);
			if (recipe.matches(stored)) return recipe;
		}
		return null;
	}

	/** Whether a fluid is valid in one of the machine's two input tanks. */
	public boolean acceptsFluid(int tank, Fluid fluid) {
		if (fluid == null || tank < 0 || tank > 1) return false;
		for (int i = 0; i < liquidRecipes.size(); i++) {
			FluidProcessRecipe recipe = liquidRecipes.get(i);
			if (recipe.acceptsInput(tank, fluid)) return true;
		}
		return false;
	}
}
