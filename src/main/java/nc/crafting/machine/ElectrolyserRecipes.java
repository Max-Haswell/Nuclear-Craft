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
	private static final int BUCKET_VOLUME = 1000;
	private static final int INGOT_VOLUME = 144;
	private static final int GEM_VOLUME = 666;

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

		// Ten compatible processor recipes from upstream 2.19d. The upstream
		// le/he/heavy-water IDs map to this port's light/semi-heavy/heavy fluids.
		fluid(new String[] {"water"}, new int[] {BUCKET_VOLUME / 2},
			new String[] {"hydrogen", "oxygen", null, null},
			new int[] {BUCKET_VOLUME / 2, BUCKET_VOLUME / 4, 0, 0}, 1D, 1D);
		fluid(new String[] {"le_water"}, new int[] {BUCKET_VOLUME / 2},
			new String[] {"hydrogen", "deuterium", "oxygen", null},
			new int[] {3 * BUCKET_VOLUME / 8, BUCKET_VOLUME / 8, BUCKET_VOLUME / 4, 0}, 1D, 1D);
		fluid(new String[] {"he_water"}, new int[] {BUCKET_VOLUME / 2},
			new String[] {"hydrogen", "deuterium", "oxygen", null},
			new int[] {BUCKET_VOLUME / 4, BUCKET_VOLUME / 4, BUCKET_VOLUME / 4, 0}, 1D, 1D);
		fluid(new String[] {"heavy_water"}, new int[] {BUCKET_VOLUME / 2},
			new String[] {"deuterium", "oxygen", null, null},
			new int[] {BUCKET_VOLUME / 2, BUCKET_VOLUME / 4, 0, 0}, 1D, 1D);
		fluid(new String[] {"hydrofluoric_acid"}, new int[] {BUCKET_VOLUME / 4},
			new String[] {"hydrogen", "fluorine", null, null},
			new int[] {BUCKET_VOLUME / 4, BUCKET_VOLUME / 4, 0, 0}, 1D, 1D);
		fluid(new String[] {"naoh"}, new int[] {GEM_VOLUME / 2},
			new String[] {"sodium", "water", "oxygen", null},
			new int[] {INGOT_VOLUME / 2, BUCKET_VOLUME / 4, BUCKET_VOLUME / 8, 0}, 1D, 1D);
		fluid(new String[] {"koh"}, new int[] {GEM_VOLUME / 2},
			new String[] {"potassium", "water", "oxygen", null},
			new int[] {INGOT_VOLUME / 2, BUCKET_VOLUME / 4, BUCKET_VOLUME / 8, 0}, 1D, 1D);
		fluid(new String[] {"alumina"}, new int[] {INGOT_VOLUME / 2},
			new String[] {"aluminum", "oxygen", null, null},
			new int[] {INGOT_VOLUME, BUCKET_VOLUME * 3 / 4, 0, 0}, 2D, 1D);
		fluid(new String[] {"ammonium_bisulfate_solution"}, new int[] {GEM_VOLUME},
			new String[] {"ammonium_persulfate_solution", "hydrogen", null, null},
			new int[] {GEM_VOLUME / 2, BUCKET_VOLUME / 2, 0, 0}, 1D, 1D);
		fluid(new String[] {"hodybef_vapor"}, new int[] {BUCKET_VOLUME / 4},
			new String[] {"holmium", "dysprosium", "beryllium", "fluorine"},
			new int[] {INGOT_VOLUME / 4, INGOT_VOLUME / 4, INGOT_VOLUME / 2, BUCKET_VOLUME * 3 / 2}, 2D, 1D);

		addElementFluorideRecipes("thorium", "uranium", "plutonium");
		addIsotopeFluorideRecipes("thorium", 230);
		addIsotopeFluorideRecipes("uranium", 233, 235, 238);
		addIsotopeFluorideRecipes("neptunium", 236, 237);
		addIsotopeFluorideRecipes("plutonium", 238, 239, 241, 242);
		addIsotopeFluorideRecipes("americium", 241, 242, 243);
		addIsotopeFluorideRecipes("curium", 243, 245, 246, 247);
		addIsotopeFluorideRecipes("berkelium", 247, 248);
		addIsotopeFluorideRecipes("californium", 249, 250, 251, 252);

		fluid(new String[] {"fuel_tbu_fluoride"}, new int[] {INGOT_VOLUME / 2},
			new String[] {"fuel_tbu", "fluorine", null, null},
			new int[] {INGOT_VOLUME / 2, BUCKET_VOLUME / 2, 0, 0}, 0.5D, 1D);
		fluid(new String[] {"depleted_fuel_tbu_fluoride"}, new int[] {INGOT_VOLUME / 2},
			new String[] {"depleted_fuel_tbu", "fluorine", null, null},
			new int[] {INGOT_VOLUME / 2, BUCKET_VOLUME / 2, 0, 0}, 0.5D, 1D);
		addFissionFuelFluorideRecipes("eu", 233, 235);
		addFissionFuelFluorideRecipes("en", 236);
		addFissionFuelFluorideRecipes("ep", 239, 241);
		addFissionMixFluorideRecipes(239, 241);
		addFissionFuelFluorideRecipes("ea", 242);
		addFissionFuelFluorideRecipes("ecm", 243, 245, 247);
		addFissionFuelFluorideRecipes("eb", 248);
		addFissionFuelFluorideRecipes("ecf", 249, 251);
	}

	private void addElementFluorideRecipes(String... elements) {
		for (String element : elements) {
			fluid(new String[] {element + "_fluoride"}, new int[] {INGOT_VOLUME / 2},
				new String[] {element, "fluorine", null, null},
				new int[] {INGOT_VOLUME / 2, BUCKET_VOLUME / 2, 0, 0}, 0.5D, 1D);
		}
	}

	private void addIsotopeFluorideRecipes(String element, int... isotopes) {
		for (int isotope : isotopes) {
			String name = element + "_" + isotope;
			fluid(new String[] {name + "_fluoride"}, new int[] {INGOT_VOLUME / 2},
				new String[] {name, "fluorine", null, null},
				new int[] {INGOT_VOLUME / 2, BUCKET_VOLUME / 2, 0, 0}, 0.5D, 1D);
		}
	}

	private void addFissionFuelFluorideRecipes(String suffix, int... isotopes) {
		String[] forms = {"fuel_l", "fuel_h", "depleted_fuel_l", "depleted_fuel_h"};
		for (int isotope : isotopes) {
			for (String form : forms) {
				String fuel = form + suffix + "_" + isotope;
				fluid(new String[] {fuel + "_fluoride"}, new int[] {INGOT_VOLUME / 2},
					new String[] {fuel, "fluorine", null, null},
					new int[] {INGOT_VOLUME / 2, BUCKET_VOLUME / 2, 0, 0}, 0.5D, 1D);
			}
		}
	}

	private void addFissionMixFluorideRecipes(int... isotopes) {
		for (int isotope : isotopes) {
			String fuel = "fuel_mix_" + isotope;
			addFuelFluorideRecipe(fuel);
			addFuelFluorideRecipe("depleted_" + fuel);
		}
	}

	private void addFuelFluorideRecipe(String fuel) {
		fluid(new String[] {fuel + "_fluoride"}, new int[] {INGOT_VOLUME / 2},
			new String[] {fuel, "fluorine", null, null},
			new int[] {INGOT_VOLUME / 2, BUCKET_VOLUME / 2, 0, 0}, 0.5D, 1D);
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
