package nc.crafting.multiblock;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import nc.crafting.NCRecipeHelper;
import nc.crafting.recipe.FluidRecipeHelper;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;

/** Item compatibility recipes and upstream 2.19d multiblock electrolysis recipes. */
public class ElectrolyserMultiblockRecipes extends NCRecipeHelper {

	private static final ElectrolyserMultiblockRecipes recipes = new ElectrolyserMultiblockRecipes();

	// NCRecipeHelper invokes addRecipes() from the super-constructor.
	private List<FluidRecipe> liquidRecipes;
	private List<Electrolyte> electrolytes;

	public ElectrolyserMultiblockRecipes() {
		super(1, 4);
	}

	public static final ElectrolyserMultiblockRecipes instance() {
		return recipes;
	}

	@Override
	public void addRecipes() {
		liquidRecipes = new ArrayList<FluidRecipe>();
		electrolytes = new ArrayList<Electrolyte>();

		// Keep the legacy item recipes available for existing 1.7.10 worlds.
		addRecipe(new ItemStack(Items.water_bucket, 1),
			oreStack("dustHydrogen", 2), oreStack("dustOxygen", 2));
		addRecipe(oreStack("dustSalt", 2), oreStack("dustSodium", 1), oreStack("dustSaltpeter", 1));
		addRecipe(oreStack("dustUraniumOxide", 2), oreStack("dustUranium", 1), oreStack("dustOxygen", 1));
		addRecipe(oreStack("dustDeuterium", 1), oreStack("dustHydrogen", 1), oreStack("dustTritium", 1));

		// Exact upstream fluid volumes and products (BUCKET_VOLUME = 1000 mB).
		fluid("water", 500, new String[] {"hydrogen", "oxygen"}, new int[] {500, 250}, "hydroxide_solution");
		fluid("le_water", 500, new String[] {"hydrogen", "deuterium", "oxygen"},
			new int[] {375, 125, 250}, "hydroxide_solution");
		fluid("he_water", 500, new String[] {"hydrogen", "deuterium", "oxygen"},
			new int[] {250, 250, 250}, "hydroxide_solution");
		fluid("heavy_water", 500, new String[] {"deuterium", "oxygen"}, new int[] {500, 250}, "hydroxide_solution");
		fluid("hydrofluoric_acid", 250, new String[] {"hydrogen", "fluorine"}, new int[] {250, 250}, "fluoride_solution");

		// Upstream electrolyte groups and their efficiency multipliers.
		electrolyte("hydroxide_solution", "sodium_hydroxide_solution", 0.9D);
		electrolyte("hydroxide_solution", "potassium_hydroxide_solution", 1D);
		electrolyte("fluoride_solution", "sodium_fluoride_solution", 0.9D);
		electrolyte("fluoride_solution", "potassium_fluoride_solution", 1D);
	}

	private void fluid(String inputName, int inputAmount, String[] outputNames, int[] outputAmounts,
			String electrolyteGroup) {
		Fluid input = FluidRecipeHelper.fluid(inputName);
		if (input == null || outputNames.length != outputAmounts.length || outputNames.length > 4) {
			throw new IllegalStateException("Could not resolve an upstream multiblock electrolyser recipe: " + inputName);
		}
		FluidStack[] outputs = new FluidStack[4];
		for (int i = 0; i < outputNames.length; i++) {
			Fluid output = FluidRecipeHelper.fluid(outputNames[i]);
			if (output == null || outputAmounts[i] <= 0) {
				throw new IllegalStateException("Could not resolve an upstream multiblock electrolyser product: " + outputNames[i]);
			}
			outputs[i] = new FluidStack(output, outputAmounts[i]);
		}
		liquidRecipes.add(new FluidRecipe(new FluidStack(input, inputAmount), outputs,
			electrolyteGroup, 1D, 1D));
	}

	private void electrolyte(String group, String fluidName, double efficiency) {
		Fluid fluid = FluidRecipeHelper.fluid(fluidName);
		if (fluid == null) {
			throw new IllegalStateException("Could not resolve upstream electrolyser electrolyte: " + fluidName);
		}
		electrolytes.add(new Electrolyte(group, fluid, efficiency));
	}

	public List<FluidRecipe> fluidRecipes() {
		return Collections.unmodifiableList(liquidRecipes);
	}

	public List<Electrolyte> electrolytes() {
		return Collections.unmodifiableList(electrolytes);
	}

	public FluidRecipe findFluidRecipe(FluidStack input) {
		if (input == null) return null;
		for (int i = 0; i < liquidRecipes.size(); i++) {
			FluidRecipe recipe = liquidRecipes.get(i);
			if (recipe.matches(input)) return recipe;
		}
		return null;
	}

	public boolean acceptsMainFluid(Fluid fluid) {
		if (fluid == null) return false;
		for (int i = 0; i < liquidRecipes.size(); i++) {
			if (liquidRecipes.get(i).input().getFluid() == fluid) return true;
		}
		return false;
	}

	public boolean acceptsElectrolyte(Fluid fluid) {
		if (fluid == null) return false;
		for (int i = 0; i < electrolytes.size(); i++) {
			if (electrolytes.get(i).fluid() == fluid) return true;
		}
		return false;
	}

	/** Return zero unless the tank contains an electrolyte from the required group. */
	public double electrolyteEfficiency(String group, FluidStack stored) {
		if (group == null || stored == null) return 0D;
		for (int i = 0; i < electrolytes.size(); i++) {
			Electrolyte electrolyte = electrolytes.get(i);
			if (group.equals(electrolyte.group()) && stored.getFluid() == electrolyte.fluid()) {
				return electrolyte.efficiency();
			}
		}
		return 0D;
	}

	public static final class FluidRecipe {
		private final FluidStack input;
		private final FluidStack[] outputs;
		private final String electrolyteGroup;
		private final double timeMultiplier;
		private final double powerMultiplier;

		private FluidRecipe(FluidStack input, FluidStack[] outputs, String electrolyteGroup,
				double timeMultiplier, double powerMultiplier) {
			this.input = input.copy();
			this.outputs = copy(outputs);
			this.electrolyteGroup = electrolyteGroup;
			this.timeMultiplier = timeMultiplier;
			this.powerMultiplier = powerMultiplier;
		}

		private static FluidStack[] copy(FluidStack[] stacks) {
			FluidStack[] copy = new FluidStack[stacks.length];
			for (int i = 0; i < stacks.length; i++) copy[i] = stacks[i] == null ? null : stacks[i].copy();
			return copy;
		}

		public FluidStack input() { return input.copy(); }
		public FluidStack[] outputs() { return copy(outputs); }
		public String electrolyteGroup() { return electrolyteGroup; }
		public double timeMultiplier() { return timeMultiplier; }
		public double powerMultiplier() { return powerMultiplier; }

		public boolean matches(FluidStack stored) {
			return stored != null && input.isFluidEqual(stored) && stored.amount >= input.amount;
		}
	}

	public static final class Electrolyte {
		private final String group;
		private final Fluid fluid;
		private final double efficiency;

		private Electrolyte(String group, Fluid fluid, double efficiency) {
			this.group = group;
			this.fluid = fluid;
			this.efficiency = efficiency;
		}

		public String group() { return group; }
		public Fluid fluid() { return fluid; }
		public double efficiency() { return efficiency; }
	}
}
