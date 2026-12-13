package nc.crafting.machine;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import nc.crafting.NCRecipeHelper;
import nc.crafting.recipe.FluidProcessRecipe;
import nc.crafting.recipe.FluidRecipeHelper;
import nc.item.NCItems;
import net.minecraft.item.ItemStack;

/** Item compatibility recipe and upstream liquid electrolysis recipes. */
public class ElectrolyserRecipes extends NCRecipeHelper {
	private static final ElectrolyserRecipes recipes = new ElectrolyserRecipes();
	private List<FluidProcessRecipe> liquidRecipes;

	public ElectrolyserRecipes() {
		super(1, 4);
	}

	public static final ElectrolyserRecipes instance() {
		return recipes;
	}

	@Override
	public void addRecipes() {
		liquidRecipes = new ArrayList<FluidProcessRecipe>();

		// Legacy item recipe remains available for existing 1.7.10 worlds.
		addRecipe(new ItemStack(NCItems.fuel, 12, 45), new ItemStack(NCItems.fuel, 4, 35),
			new ItemStack(NCItems.fuel, 4, 36), new ItemStack(NCItems.fuel, 3, 36), new ItemStack(NCItems.fuel, 1, 37));

		fluid(new String[] {"water"}, new int[] {1000},
			new String[] {"hydrogen", "deuterium", "oxygen", null}, new int[] {950, 50, 500, 0}, 1.5D, 1D);
		fluid(new String[] {"hydrofluoric_acid"}, new int[] {1000},
			new String[] {"hydrogen", "fluorine", null, null}, new int[] {500, 500, 0, 0}, 1D, 0.5D);
		fluid(new String[] {"naoh"}, new int[] {666},
			new String[] {"sodium", "water", "oxygen", null}, new int[] {144, 1000, 500, 0}, 1.5D, 1.5D);
		fluid(new String[] {"koh"}, new int[] {666},
			new String[] {"potassium", "water", "oxygen", null}, new int[] {144, 1000, 500, 0}, 1.5D, 1.5D);
		fluid(new String[] {"alumina"}, new int[] {144},
			new String[] {"aluminum", "oxygen", null, null}, new int[] {288, 3000, 0, 0}, 2D, 1D);
		fluid(new String[] {"heavywater"}, new int[] {1000},
			new String[] {"deuterium", "tritium", "oxygen", null}, new int[] {950, 50, 500, 0}, 1.5D, 1D);

		addElementFluorideRecipes("thorium", "uranium", "plutonium");
		addIsotopeFluorideRecipes("thorium", 230);
		addIsotopeFluorideRecipes("uranium", 233, 235, 238);
		addIsotopeFluorideRecipes("neptunium", 236, 237);
		addIsotopeFluorideRecipes("plutonium", 238, 239, 241, 242);
		addIsotopeFluorideRecipes("americium", 241, 242, 243);
		addIsotopeFluorideRecipes("curium", 243, 245, 246, 247);
		addIsotopeFluorideRecipes("berkelium", 247, 248);
		addIsotopeFluorideRecipes("californium", 249, 250, 251, 252);

		fluid(new String[] {"fuel_tbu_fluoride"}, new int[] {144},
			new String[] {"fuel_tbu", "fluorine", null, null}, new int[] {144, 1000, 0, 0}, 0.5D, 1D);
		fluid(new String[] {"depleted_fuel_tbu_fluoride"}, new int[] {144},
			new String[] {"depleted_fuel_tbu", "fluorine", null, null}, new int[] {144, 1000, 0, 0}, 0.5D, 1D);
		addFissionFuelFluorideRecipes("eu", 233, 235);
		addFissionFuelFluorideRecipes("en", 236);
		addFissionFuelFluorideRecipes("ep", 239, 241);
		addFissionFuelFluorideRecipes("ea", 242);
		addFissionFuelFluorideRecipes("ecm", 243, 245, 247);
		addFissionFuelFluorideRecipes("eb", 248);
		addFissionFuelFluorideRecipes("ecf", 249, 251);
	}

	private void addElementFluorideRecipes(String... elements) {
		for (String element : elements) {
			fluid(new String[] {element + "_fluoride"}, new int[] {144},
				new String[] {element, "fluorine", null, null}, new int[] {144, 1000, 0, 0}, 0.5D, 1D);
		}
	}

	private void addIsotopeFluorideRecipes(String element, int... isotopes) {
		for (int isotope : isotopes) {
			String name = element + "_" + isotope;
			fluid(new String[] {name + "_fluoride"}, new int[] {144},
				new String[] {name, "fluorine", null, null}, new int[] {144, 1000, 0, 0}, 0.5D, 1D);
		}
	}

	private void addFissionFuelFluorideRecipes(String suffix, int... isotopes) {
		String[] forms = {"fuel_l", "fuel_h", "depleted_fuel_l", "depleted_fuel_h"};
		for (int isotope : isotopes) {
			for (String form : forms) {
				String fuel = form + suffix + "_" + isotope;
				fluid(new String[] {fuel + "_fluoride"}, new int[] {144},
					new String[] {fuel, "fluorine", null, null}, new int[] {144, 1000, 0, 0}, 0.5D, 1D);
			}
		}
	}

	private void fluid(String[] inputs, int[] inputAmounts, String[] outputs, int[] outputAmounts,
			double timeMultiplier, double powerMultiplier) {
		FluidRecipeHelper.add(liquidRecipes, inputs, inputAmounts, outputs, outputAmounts,
			timeMultiplier, powerMultiplier);
	}

	public List<FluidProcessRecipe> fluidRecipes() {
		return Collections.unmodifiableList(liquidRecipes);
	}
}
