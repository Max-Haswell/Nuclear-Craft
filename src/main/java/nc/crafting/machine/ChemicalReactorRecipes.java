package nc.crafting.machine;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import nc.crafting.NCRecipeHelper;
import nc.crafting.recipe.FluidProcessRecipe;
import nc.crafting.recipe.FluidRecipeHelper;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

/** Item compatibility recipes plus the upstream liquid chemistry chain. */
public class ChemicalReactorRecipes extends NCRecipeHelper {
	private static final ChemicalReactorRecipes recipes = new ChemicalReactorRecipes();
	private List<FluidProcessRecipe> liquidRecipes;

	public ChemicalReactorRecipes() {
		super(2, 2);
	}

	public static final ChemicalReactorRecipes instance() {
		return recipes;
	}

	@Override
	public void addRecipes() {
		// NCRecipeHelper invokes this from its constructor, before fields initialize.
		liquidRecipes = new ArrayList<FluidProcessRecipe>();

		// Legacy item recipes remain available for existing 1.7.10 worlds.
		addRecipe(new ItemStack(Items.coal, 1, 0), oreStack("dustSulphur", 1),
			new ItemStack(Items.gunpowder, 1), oreStack("dustCoal", 1));
		addRecipe(new ItemStack(Items.coal, 1, 0), oreStack("dustSaltpeter", 1),
			new ItemStack(Items.gunpowder, 2), oreStack("dustCoal", 1));
		addRecipe(new ItemStack(Blocks.sand, 1), new ItemStack(Items.coal, 1, 1),
			new ItemStack(Blocks.glass, 1), oreStack("dustObsidian", 1));
		addRecipe(new ItemStack(Items.snowball, 1), oreStack("dustObsidian", 1),
			new ItemStack(Blocks.obsidian, 1), new ItemStack(Items.water_bucket, 1));
		addRecipe(oreStack("dustBoron", 1), oreStack("dustGraphite", 1),
			oreStack("dustBoronCarbide", 1), oreStack("dustCoal", 1));

		// Basic gas synthesis, acid production, fluorine chemistry and solvents.
		fluid(new String[] {"boron", "hydrogen"}, new int[] {144, 3000},
			new String[] {"diborane", null}, new int[] {1000, 0}, 1D, 1D);
		fluid(new String[] {"diborane", "water"}, new int[] {500, 3000},
			new String[] {"boric_acid", "hydrogen"}, new int[] {1000, 3000}, 0.5D, 0.5D);
		fluid(new String[] {"nitrogen", "hydrogen"}, new int[] {1000, 3000},
			new String[] {"ammonia", null}, new int[] {2000, 0}, 1D, 0.5D);
		fluid(new String[] {"boric_acid", "ammonia"}, new int[] {1000, 1000},
			new String[] {"boron_nitride_solution", "water"}, new int[] {666, 2000}, 1D, 0.5D);
		fluid(new String[] {"lithium", "fluorine"}, new int[] {144, 500},
			new String[] {"lif", null}, new int[] {144, 0}, 1D, 0.5D);
		fluid(new String[] {"beryllium", "fluorine"}, new int[] {144, 1000},
			new String[] {"bef2", null}, new int[] {144, 0}, 1D, 0.5D);
		fluid(new String[] {"sulfur", "oxygen"}, new int[] {666, 1000},
			new String[] {"sulfur_dioxide", null}, new int[] {1000, 0}, 1D, 0.5D);
		fluid(new String[] {"sulfur_dioxide", "oxygen"}, new int[] {1000, 500},
			new String[] {"sulfur_trioxide", null}, new int[] {1000, 0}, 0.5D, 0.5D);
		fluid(new String[] {"sulfur_trioxide", "water"}, new int[] {1000, 1000},
			new String[] {"sulfuric_acid", null}, new int[] {1000, 0}, 1D, 0.5D);

		// Salt solutions form acid and recover their useful co-products.
		fluid(new String[] {"fluorite_water", "sulfuric_acid"}, new int[] {666, 1000},
			new String[] {"hydrofluoric_acid", "calcium_sulfate_solution"}, new int[] {2000, 666}, 1.5D, 0.5D);
		fluid(new String[] {"sodium_fluoride_solution", "water"}, new int[] {666, 1000},
			new String[] {"sodium_hydroxide_solution", "hydrofluoric_acid"}, new int[] {666, 1000}, 1D, 1D);
		fluid(new String[] {"potassium_fluoride_solution", "water"}, new int[] {666, 1000},
			new String[] {"potassium_hydroxide_solution", "hydrofluoric_acid"}, new int[] {666, 1000}, 1D, 1D);
		fluid(new String[] {"sodium_fluoride_solution", "boric_acid"}, new int[] {666, 2000},
			new String[] {"borax_solution", "hydrofluoric_acid"}, new int[] {333, 1000}, 1.5D, 1D);

		// Fluoride gases and carbon chemistry.
		fluid(new String[] {"oxygen_difluoride", "water"}, new int[] {1000, 1000},
			new String[] {"oxygen", "hydrofluoric_acid"}, new int[] {1000, 2000}, 1D, 1D);
		fluid(new String[] {"oxygen_difluoride", "sulfur_dioxide"}, new int[] {1000, 1000},
			new String[] {"sulfur_trioxide", "fluorine"}, new int[] {1000, 1000}, 1D, 1D);
		fluid(new String[] {"oxygen", "fluorine"}, new int[] {1000, 2000},
			new String[] {"oxygen_difluoride", null}, new int[] {2000, 0}, 1.5D, 0.5D);
		fluid(new String[] {"manganese_dioxide", "carbon"}, new int[] {144, 200},
			new String[] {"manganese", "carbon_monoxide"}, new int[] {144, 2000}, 1D, 1D);
		fluid(new String[] {"sugar", "water"}, new int[] {144, 1000},
			new String[] {"ethanol", "carbon_dioxide"}, new int[] {4000, 4000}, 1.5D, 0.5D);
		fluid(new String[] {"carbon_dioxide", "hydrogen"}, new int[] {1000, 1000},
			new String[] {"carbon_monoxide", "water"}, new int[] {1000, 1000}, 1D, 0.5D);
		fluid(new String[] {"carbon_monoxide", "hydrogen"}, new int[] {1000, 2000},
			new String[] {"methanol", null}, new int[] {1000, 0}, 1D, 0.5D);
		fluid(new String[] {"methanol", "hydrofluoric_acid"}, new int[] {1000, 1000},
			new String[] {"fluoromethane", "water"}, new int[] {1000, 1000}, 1D, 1D);
		fluid(new String[] {"fluoromethane", "naoh"}, new int[] {1000, 666},
			new String[] {"ethene", "sodium_fluoride_solution"}, new int[] {500, 666}, 1D, 1D);
		fluid(new String[] {"fluoromethane", "koh"}, new int[] {1000, 666},
			new String[] {"ethene", "potassium_fluoride_solution"}, new int[] {500, 666}, 1D, 1D);
		fluid(new String[] {"ethene", "sulfuric_acid"}, new int[] {1000, 1000},
			new String[] {"ethanol", "sulfur_trioxide"}, new int[] {1000, 1000}, 1D, 1D);
		fluid(new String[] {"hydrogen", "chlorine"}, new int[] {1000, 1000},
			new String[] {"hydrogen_chloride", null}, new int[] {1000, 0}, 1D, 0.5D);

		// Ore-liquid reactions and molten boron-arsenic synthesis.
		fluid(new String[] {"boron", "arsenic"}, new int[] {144, 666},
			new String[] {"bas", null}, new int[] {666, 0}, 1D, 1D);
		fluid(new String[] {"alugentum", "oxygen"}, new int[] {72, 3000},
			new String[] {"alumina", "silver"}, new int[] {144, 72}, 1D, 0.5D);

		addElementFluorideRecipes("thorium", "uranium", "plutonium");
		addIsotopeFluorideRecipes("thorium", 230);
		addIsotopeFluorideRecipes("uranium", 233, 235, 238);
		addIsotopeFluorideRecipes("neptunium", 236, 237);
		addIsotopeFluorideRecipes("plutonium", 238, 239, 241, 242);
		addIsotopeFluorideRecipes("americium", 241, 242, 243);
		addIsotopeFluorideRecipes("curium", 243, 245, 246, 247);
		addIsotopeFluorideRecipes("berkelium", 247, 248);
		addIsotopeFluorideRecipes("californium", 249, 250, 251, 252);

		fluid(new String[] {"fuel_tbu", "fluorine"}, new int[] {144, 1000},
			new String[] {"fuel_tbu_fluoride", null}, new int[] {144, 0}, 1D, 0.5D);
		fluid(new String[] {"depleted_fuel_tbu", "fluorine"}, new int[] {144, 1000},
			new String[] {"depleted_fuel_tbu_fluoride", null}, new int[] {144, 0}, 1D, 0.5D);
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
			fluid(new String[] {element, "fluorine"}, new int[] {144, 1000},
				new String[] {element + "_fluoride", null}, new int[] {144, 0}, 0.5D, 1D);
		}
	}

	private void addIsotopeFluorideRecipes(String element, int... isotopes) {
		for (int isotope : isotopes) {
			String name = element + "_" + isotope;
			fluid(new String[] {name, "fluorine"}, new int[] {144, 1000},
				new String[] {name + "_fluoride", null}, new int[] {144, 0}, 1D, 0.5D);
		}
	}

	private void addFissionFuelFluorideRecipes(String suffix, int... isotopes) {
		String[] forms = {"fuel_l", "fuel_h", "depleted_fuel_l", "depleted_fuel_h"};
		for (int isotope : isotopes) {
			for (String form : forms) {
				String fuel = form + suffix + "_" + isotope;
				fluid(new String[] {fuel, "fluorine"}, new int[] {144, 1000},
					new String[] {fuel + "_fluoride", null}, new int[] {144, 0}, 1D, 0.5D);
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
