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

/** Item compatibility recipes and the complete 2.19d/2o.9.7 liquid chemistry chain. */
public class ChemicalReactorRecipes extends NCRecipeHelper {
	// Initialize recipe units before the singleton builds its static recipe list.
	private static final int BUCKET_VOLUME = 1000;
	private static final int INGOT_VOLUME = 144;
	private static final int GEM_VOLUME = 666;
	private static final int COAL_DUST_VOLUME = 100;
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

		addLiquidChemistryRecipes();
	}

	/**
	 * Upstream Chemical Reactor recipe chain, including the hydroquinone,
	 * fluoropolymer, barium and silane branches added after the original 2.19d
	 * release. Names and quantities retain their upstream fluid units.
	 */
	private void addLiquidChemistryRecipes() {
		chemical("boron", INGOT_VOLUME, "hydrogen", BUCKET_VOLUME * 3 / 2,
			"diborane", BUCKET_VOLUME / 2, null, 0, 0.5D, 1D);
		chemical("diborane", BUCKET_VOLUME / 4, "water", BUCKET_VOLUME * 3 / 2,
			"boric_acid", BUCKET_VOLUME / 2, "hydrogen", BUCKET_VOLUME * 3 / 2, 0.5D, 0.5D);
		chemical("nitrogen", BUCKET_VOLUME / 4, "hydrogen", BUCKET_VOLUME * 3 / 4,
			"ammonia", BUCKET_VOLUME / 2, null, 0, 0.5D, 0.5D);
		chemical("boric_acid", BUCKET_VOLUME / 2, "ammonia", BUCKET_VOLUME / 2,
			"boron_nitride_solution", GEM_VOLUME / 2, "water", BUCKET_VOLUME, 0.5D, 0.5D);

		chemical("hydrogen", BUCKET_VOLUME / 2, "oxygen", BUCKET_VOLUME / 4,
			"water", BUCKET_VOLUME / 2, null, 0, 0.5D, 0.5D);
		chemical("deuterium", BUCKET_VOLUME / 2, "oxygen", BUCKET_VOLUME / 4,
			"heavy_water", BUCKET_VOLUME / 2, null, 0, 0.5D, 0.5D);
		chemical("hydrogen", BUCKET_VOLUME / 4, "chlorine", BUCKET_VOLUME / 4,
			"hydrogen_chloride", BUCKET_VOLUME / 4, null, 0, 0.5D, 0.5D);
		chemical("hydrogen", BUCKET_VOLUME / 4, "fluorine", BUCKET_VOLUME / 4,
			"hydrofluoric_acid", BUCKET_VOLUME / 4, null, 0, 0.5D, 0.5D);
		chemical("lithium", INGOT_VOLUME / 2, "fluorine", BUCKET_VOLUME / 4,
			"lif", INGOT_VOLUME / 2, null, 0, 0.5D, 0.5D);
		chemical("beryllium", INGOT_VOLUME / 2, "fluorine", BUCKET_VOLUME / 2,
			"bef2", INGOT_VOLUME / 2, null, 0, 0.5D, 0.5D);

		chemical("sulfur", GEM_VOLUME / 2, "oxygen", BUCKET_VOLUME / 2,
			"sulfur_dioxide", BUCKET_VOLUME / 2, null, 0, 0.5D, 0.5D);
		chemical("sulfur_dioxide", BUCKET_VOLUME / 2, "oxygen", BUCKET_VOLUME / 4,
			"sulfur_trioxide", BUCKET_VOLUME / 2, null, 0, 0.5D, 0.5D);
		chemical("sulfur_trioxide", BUCKET_VOLUME / 4, "water", BUCKET_VOLUME / 4,
			"sulfuric_acid", BUCKET_VOLUME / 4, null, 0, 0.5D, 0.5D);
		chemical("barium", INGOT_VOLUME / 2, "sulfur", GEM_VOLUME / 2,
			"barium_sulfide", INGOT_VOLUME / 2, null, 0, 0.5D, 0.5D);
		chemical("nickel", INGOT_VOLUME / 2, "sulfur", GEM_VOLUME / 2,
			"nickel_sulfide", INGOT_VOLUME / 2, null, 0, 0.5D, 0.5D);
		chemical("aluminum", INGOT_VOLUME, "sulfur", GEM_VOLUME * 3 / 2,
			"aluminum_sulfide", INGOT_VOLUME / 2, null, 0, 1D, 0.5D);
		chemical("barium", INGOT_VOLUME / 2, "oxygen", BUCKET_VOLUME / 4,
			"barium_oxide", INGOT_VOLUME / 2, null, 0, 0.5D, 0.5D);
		chemical("nickel", INGOT_VOLUME / 2, "oxygen", BUCKET_VOLUME / 4,
			"nickel_oxide", INGOT_VOLUME / 2, null, 0, 0.5D, 0.5D);
		chemical("aluminum", INGOT_VOLUME, "oxygen", BUCKET_VOLUME * 3 / 4,
			"alumina", INGOT_VOLUME / 2, null, 0, 1D, 0.5D);
		chemical("sulfur", GEM_VOLUME / 2, "hydrogen", BUCKET_VOLUME / 2,
			"hydrogen_sulfide", BUCKET_VOLUME / 2, null, 0, 1D, 0.5D);
		chemical("sulfur", GEM_VOLUME / 2, "fluorine", BUCKET_VOLUME * 3 / 2,
			"sulfur_hexafluoride", BUCKET_VOLUME / 2, null, 0, 1D, 0.5D);

		chemical("fluorite_water", GEM_VOLUME / 2, "sulfuric_acid", BUCKET_VOLUME / 2,
			"hydrofluoric_acid", BUCKET_VOLUME, "calcium_sulfate_solution", GEM_VOLUME / 2, 1D, 0.5D);
		chemical("sodium_fluoride_solution", GEM_VOLUME / 2, "water", BUCKET_VOLUME / 2,
			"sodium_hydroxide_solution", GEM_VOLUME / 2, "hydrofluoric_acid", BUCKET_VOLUME / 2, 0.5D, 1D);
		chemical("potassium_fluoride_solution", GEM_VOLUME / 2, "water", BUCKET_VOLUME / 2,
			"potassium_hydroxide_solution", GEM_VOLUME / 2, "hydrofluoric_acid", BUCKET_VOLUME / 2, 0.5D, 1D);
		chemical("sodium_fluoride_solution", GEM_VOLUME, "boric_acid", BUCKET_VOLUME * 2,
			"borax_solution", GEM_VOLUME / 2, "hydrofluoric_acid", BUCKET_VOLUME, 1.5D, 1D);
		chemical("ammonia", BUCKET_VOLUME, "sulfuric_acid", BUCKET_VOLUME / 2,
			"ammonium_sulfate_solution", GEM_VOLUME / 2, null, 0, 1D, 1D);
		chemical("ammonium_persulfate_solution", GEM_VOLUME / 2, "water", BUCKET_VOLUME,
			"ammonium_bisulfate_solution", GEM_VOLUME, "hydrogen_peroxide", BUCKET_VOLUME, 0.5D, 1D);
		chemical("sodium", INGOT_VOLUME, "sulfur", GEM_VOLUME / 2,
			"sodium_sulfide", INGOT_VOLUME / 2, null, 0, 1D, 1D);
		chemical("potassium", INGOT_VOLUME, "sulfur", GEM_VOLUME / 2,
			"potassium_sulfide", INGOT_VOLUME / 2, null, 0, 1D, 1D);

		chemical("oxygen_difluoride", BUCKET_VOLUME / 4, "water", BUCKET_VOLUME / 4,
			"oxygen", BUCKET_VOLUME / 4, "hydrofluoric_acid", BUCKET_VOLUME / 2, 0.5D, 1D);
		chemical("oxygen_difluoride", BUCKET_VOLUME / 4, "sulfur_dioxide", BUCKET_VOLUME / 4,
			"sulfur_trioxide", BUCKET_VOLUME / 4, "fluorine", BUCKET_VOLUME / 4, 0.5D, 1D);
		chemical("oxygen", BUCKET_VOLUME / 4, "fluorine", BUCKET_VOLUME / 2,
			"oxygen_difluoride", BUCKET_VOLUME / 2, null, 0, 0.5D, 0.5D);
		chemical("fso_vapor", BUCKET_VOLUME / 4, "water", BUCKET_VOLUME / 4,
			"sulfuric_acid", BUCKET_VOLUME / 4, "oxygen_difluoride", BUCKET_VOLUME / 4, 1D, 1D);
		chemical("manganese_dioxide", INGOT_VOLUME / 2, "carbon", COAL_DUST_VOLUME,
			"manganese", INGOT_VOLUME / 2, "carbon_monoxide", BUCKET_VOLUME, 0.5D, 1D);
		chemical("nickel_oxide", INGOT_VOLUME / 2, "carbon", COAL_DUST_VOLUME / 2,
			"nickel", INGOT_VOLUME / 2, "carbon_monoxide", BUCKET_VOLUME / 2, 0.5D, 1D);

		chemical("sugar", INGOT_VOLUME / 2, "water", BUCKET_VOLUME / 2,
			"ethanol", BUCKET_VOLUME * 2, "carbon_dioxide", BUCKET_VOLUME * 2, 0.5D, 0.5D);
		chemical("carbon_dioxide", BUCKET_VOLUME / 4, "hydrogen", BUCKET_VOLUME / 4,
			"carbon_monoxide", BUCKET_VOLUME / 4, "water", BUCKET_VOLUME / 4, 0.5D, 0.5D);
		chemical("carbon_monoxide", BUCKET_VOLUME / 4, "hydrogen", BUCKET_VOLUME / 2,
			"methanol", BUCKET_VOLUME / 4, null, 0, 0.5D, 0.5D);
		chemical("methanol", BUCKET_VOLUME / 4, "hydrogen", BUCKET_VOLUME / 4,
			"methane", BUCKET_VOLUME / 4, "water", BUCKET_VOLUME / 4, 1D, 1D);
		chemical("methanol", BUCKET_VOLUME / 4, "hydrofluoric_acid", BUCKET_VOLUME / 4,
			"fluoromethane", BUCKET_VOLUME / 4, "water", BUCKET_VOLUME / 4, 0.5D, 1D);
		chemical("fluoromethane", BUCKET_VOLUME / 2, "naoh", GEM_VOLUME / 2,
			"ethene", BUCKET_VOLUME / 4, "sodium_fluoride_solution", GEM_VOLUME / 2, 1D, 1D);
		chemical("fluoromethane", BUCKET_VOLUME / 2, "koh", GEM_VOLUME / 2,
			"ethene", BUCKET_VOLUME / 4, "potassium_fluoride_solution", GEM_VOLUME / 2, 1D, 1D);
		chemical("barium_sulfide", INGOT_VOLUME / 4, "naoh", GEM_VOLUME / 2,
			"barium_oxide", INGOT_VOLUME / 4, "sodium_sulfide", INGOT_VOLUME / 4, 0.5D, 1D);
		chemical("barium_sulfide", INGOT_VOLUME / 4, "koh", GEM_VOLUME / 2,
			"barium_oxide", INGOT_VOLUME / 4, "potassium_sulfide", INGOT_VOLUME / 4, 0.5D, 1D);
		chemical("ethene", BUCKET_VOLUME / 4, "sulfuric_acid", BUCKET_VOLUME / 4,
			"ethanol", BUCKET_VOLUME / 4, "sulfur_trioxide", BUCKET_VOLUME / 4, 0.5D, 1D);
		chemical("ethene", BUCKET_VOLUME / 2, "oxygen", BUCKET_VOLUME / 2,
			"ethyne", BUCKET_VOLUME / 2, "water", BUCKET_VOLUME / 2, 1.5D, 2D);
		chemical("ethene", BUCKET_VOLUME / 4, "ethyne", BUCKET_VOLUME / 2,
			"benzene", BUCKET_VOLUME / 4, "hydrogen", BUCKET_VOLUME / 4, 1.5D, 2D);
		chemical("benzene", BUCKET_VOLUME / 2, "oxygen_difluoride", BUCKET_VOLUME / 4,
			"fluorobenzene", BUCKET_VOLUME / 2, "water", BUCKET_VOLUME / 4, 0.5D, 0.5D);
		chemical("fluorobenzene", BUCKET_VOLUME, "sulfur_trioxide", BUCKET_VOLUME / 2,
			"dfdps", GEM_VOLUME / 2, "water", BUCKET_VOLUME / 2, 1D, 1D);
		chemical("benzene", BUCKET_VOLUME / 4, "fluorine", BUCKET_VOLUME / 2,
			"difluorobenzene", BUCKET_VOLUME / 4, "hydrofluoric_acid", BUCKET_VOLUME / 2, 0.5D, 0.5D);
		chemical("difluorobenzene", BUCKET_VOLUME / 4, "sodium_sulfide", INGOT_VOLUME / 4,
			"polyphenylene_sulfide", INGOT_VOLUME / 4, "sodium_fluoride_solution", GEM_VOLUME / 2, 2D, 1D);
		chemical("difluorobenzene", BUCKET_VOLUME / 4, "potassium_sulfide", INGOT_VOLUME / 4,
			"polyphenylene_sulfide", INGOT_VOLUME / 4, "potassium_fluoride_solution", GEM_VOLUME / 2, 2D, 1D);
		chemical("fluoromethane", BUCKET_VOLUME / 2, "silicon", INGOT_VOLUME / 4,
			"dimethyldifluorosilane", BUCKET_VOLUME / 4, null, 0, 0.5D, 1D);
		chemical("dimethyldifluorosilane", BUCKET_VOLUME / 4, "sodium", INGOT_VOLUME / 2,
			"polydimethylsilylene", INGOT_VOLUME / 4, "sodium_fluoride_solution", GEM_VOLUME / 2, 2D, 1D);
		chemical("dimethyldifluorosilane", BUCKET_VOLUME / 4, "potassium", INGOT_VOLUME / 2,
			"polydimethylsilylene", INGOT_VOLUME / 4, "potassium_fluoride_solution", GEM_VOLUME / 2, 2D, 1D);
		chemical("benzene", BUCKET_VOLUME / 2, "oxygen", BUCKET_VOLUME / 4,
			"phenol", BUCKET_VOLUME / 2, null, 0, 1D, 1D);
		chemical("phenol", BUCKET_VOLUME / 2, "hydrogen_peroxide", BUCKET_VOLUME / 2,
			"hydroquinone_solution", GEM_VOLUME / 2, null, 0, 1D, 1D);
		chemical("hydroquinone_solution", GEM_VOLUME / 2, "sodium_hydroxide_solution", GEM_VOLUME,
			"sodium_hydroquinone_solution", GEM_VOLUME / 2, "water", BUCKET_VOLUME, 1D, 1D);
		chemical("hydroquinone_solution", GEM_VOLUME / 2, "potassium_hydroxide_solution", GEM_VOLUME,
			"potassium_hydroquinone_solution", GEM_VOLUME / 2, "water", BUCKET_VOLUME, 1D, 1D);
		chemical("dfdps", GEM_VOLUME / 2, "sodium_hydroquinone_solution", GEM_VOLUME / 2,
			"polyethersulfone", INGOT_VOLUME / 2, "sodium_fluoride_solution", GEM_VOLUME, 1D, 1D);
		chemical("dfdps", GEM_VOLUME / 2, "potassium_hydroquinone_solution", GEM_VOLUME / 2,
			"polyethersulfone", INGOT_VOLUME / 2, "potassium_fluoride_solution", GEM_VOLUME, 1D, 1D);
		chemical("ethene", BUCKET_VOLUME / 4, "fluorine", BUCKET_VOLUME / 2,
			"polytetrafluoroethene", INGOT_VOLUME / 4, "hydrogen", BUCKET_VOLUME / 2, 2D, 1D);
		chemical("boron", INGOT_VOLUME / 2, "arsenic", GEM_VOLUME / 2,
			"bas", GEM_VOLUME / 2, null, 0, 1D, 1D);
		chemical("alugentum", INGOT_VOLUME / 2, "oxygen", BUCKET_VOLUME * 3,
			"alumina", INGOT_VOLUME, "silver", INGOT_VOLUME / 2, 1D, 0.5D);
		chemical("barium_oxide", INGOT_VOLUME * 3 / 4, "aluminum", INGOT_VOLUME / 2,
			"barium", INGOT_VOLUME * 3 / 4, "alumina", INGOT_VOLUME / 4, 1D, 1D);
		chemical("barium_sulfide", INGOT_VOLUME / 4, "nickel_oxide", INGOT_VOLUME / 4,
			"barium_oxide", INGOT_VOLUME / 4, "nickel_sulfide", INGOT_VOLUME / 4, 0.5D, 1D);
		chemical("nickel_sulfide", INGOT_VOLUME * 3 / 4, "aluminum", INGOT_VOLUME / 2,
			"nickel", INGOT_VOLUME * 3 / 4, "alumina", INGOT_VOLUME / 4, 0.5D, 0.5D);
		chemical("bacro", INGOT_VOLUME / 4, "aluminum", INGOT_VOLUME / 2,
			"baalo", INGOT_VOLUME / 4, "chromium", INGOT_VOLUME / 2, 0.5D, 1D);
		chemical("baalo", INGOT_VOLUME / 4, "aluminum_sulfide", INGOT_VOLUME / 4,
			"barium_sulfide", INGOT_VOLUME / 4, "alumina", INGOT_VOLUME / 2, 0.5D, 1D);
		chemical("dysprholminite_water", GEM_VOLUME / 2, "sulfuric_acid", BUCKET_VOLUME * 5 / 2,
			"hodybeso_solution", GEM_VOLUME / 2, "orthosilicic_acid", BUCKET_VOLUME, 1D, 1D);
		chemical("hodybeso_solution", GEM_VOLUME / 2, "fluorine", BUCKET_VOLUME * 11 / 2,
			"hodybef_vapor", BUCKET_VOLUME / 2, "fso_vapor", BUCKET_VOLUME * 5 / 2, 2D, 1D);

		// Retain the three element-fluoride inputs used by the existing 1.7.10
		// Salt Mixer route; upstream also fluoridates every isotope/fuel fluid.
		addElementFluorideRecipes("thorium", "uranium", "plutonium");
		addIsotopeFluorideRecipes("thorium", 230);
		addIsotopeFluorideRecipes("uranium", 233, 235, 238);
		addIsotopeFluorideRecipes("neptunium", 236, 237);
		addIsotopeFluorideRecipes("plutonium", 238, 239, 241, 242);
		addIsotopeFluorideRecipes("americium", 241, 242, 243);
		addIsotopeFluorideRecipes("curium", 243, 245, 246, 247);
		addIsotopeFluorideRecipes("berkelium", 247, 248);
		addIsotopeFluorideRecipes("californium", 249, 250, 251, 252);

		addFissionFluidFluorideRecipe("fuel_tbu");
		addFissionFluidFluorideRecipe("depleted_fuel_tbu");
		addFissionFuelFluorideRecipes("eu", 233, 235);
		addFissionFuelFluorideRecipes("en", 236);
		addFissionFuelFluorideRecipes("ep", 239, 241);
		addFissionFluidFluorideRecipe("fuel_mix_239");
		addFissionFluidFluorideRecipe("depleted_fuel_mix_239");
		addFissionFluidFluorideRecipe("fuel_mix_241");
		addFissionFluidFluorideRecipe("depleted_fuel_mix_241");
		addFissionFuelFluorideRecipes("ea", 242);
		addFissionFuelFluorideRecipes("ecm", 243, 245, 247);
		addFissionFuelFluorideRecipes("eb", 248);
		addFissionFuelFluorideRecipes("ecf", 249, 251);
	}

	private void addElementFluorideRecipes(String... elements) {
		for (String element : elements) {
			chemical(element, INGOT_VOLUME / 2, "fluorine", BUCKET_VOLUME / 2,
				element + "_fluoride", INGOT_VOLUME / 2, null, 0, 0.5D, 0.5D);
		}
	}

	private void addIsotopeFluorideRecipes(String element, int... isotopes) {
		for (int isotope : isotopes) {
			String name = element + "_" + isotope;
			chemical(name, INGOT_VOLUME / 2, "fluorine", BUCKET_VOLUME / 2,
				name + "_fluoride", INGOT_VOLUME / 2, null, 0, 0.5D, 0.5D);
		}
	}

	private void addFissionFuelFluorideRecipes(String suffix, int... isotopes) {
		String[] forms = {"fuel_l", "fuel_h", "depleted_fuel_l", "depleted_fuel_h"};
		for (int isotope : isotopes) {
			for (String form : forms) {
				String fuel = form + suffix + "_" + isotope;
				addFissionFluidFluorideRecipe(fuel);
			}
		}
	}

	/** A port-local fluid name corresponding to an upstream FISSION_FLUID entry. */
	private void addFissionFluidFluorideRecipe(String fuel) {
		chemical(fuel, INGOT_VOLUME / 2, "fluorine", BUCKET_VOLUME / 2,
			fuel + "_fluoride", INGOT_VOLUME / 2, null, 0, 0.5D, 0.5D);
	}

	private void chemical(String input1, int amount1, String input2, int amount2,
			String output1, int outputAmount1, String output2, int outputAmount2,
			double timeMultiplier, double powerMultiplier) {
		fluid(new String[] {input1, input2}, new int[] {amount1, amount2},
			new String[] {output1, output2}, new int[] {outputAmount1, outputAmount2},
			timeMultiplier, powerMultiplier);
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
