package nc.crafting.multiblock;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import nc.NuclearCraft;
import nc.block.fluid.ProcessorFluids;
import nc.crafting.recipe.FluidProcessRecipe;
import nc.crafting.recipe.FluidRecipeHelper;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;

/**
 * Fluid conversions for the 2.19d heat-exchanger, turbine and condenser cycle.
 *
 * The legacy steam IDs stay usable, while the newer pressure/exhaust grades
 * follow the upstream mB ratios. Gas-coolant conversions are included here as
 * well so the cycle can accept the hot and exhaust gases used by Pebble Fission.
 */
public final class ThermalCycleRecipes {

	private static List<FluidProcessRecipe> heatExchangerRecipes = Collections.emptyList();
	private static List<FluidProcessRecipe> turbineRecipes = Collections.emptyList();
	private static List<FluidProcessRecipe> condenserRecipes = Collections.emptyList();
	private static List<FluidProcessRecipe> gasCoolerRecipes = Collections.emptyList();
	private static boolean initialized;

	private ThermalCycleRecipes() {}

	private static synchronized void initialize() {
		if (initialized) return;
		Fluid highPressureSteam = fluid("high_pressure_steam");
		Fluid exhaustSteam = fluid("exhaust_steam");
		Fluid lowPressureSteam = fluid("low_pressure_steam");
		Fluid lowQualitySteam = fluid("low_quality_steam");
		Fluid condensateWater = fluid("condensate_water");
		if (highPressureSteam == null || exhaustSteam == null || lowPressureSteam == null
				|| lowQualitySteam == null || condensateWater == null) return;

		ArrayList<FluidProcessRecipe> exchanger = new ArrayList<FluidProcessRecipe>();
		ArrayList<FluidProcessRecipe> turbine = new ArrayList<FluidProcessRecipe>();
		ArrayList<FluidProcessRecipe> condenser = new ArrayList<FluidProcessRecipe>();
		ArrayList<FluidProcessRecipe> gasCooler = new ArrayList<FluidProcessRecipe>();
		Fluid water = fluid("water");

		// Retain the 1.7.10 steam behavior for existing reactor builds.
		add(exchanger, NuclearCraft.steam, 1, water, 1);
		add(exchanger, NuclearCraft.denseSteam, 1, water, 1);
		addExternalSteam(exchanger, water, 1);
		addExternalDenseSteam(exchanger, water, 1);
		add(turbine, NuclearCraft.steam, 1, lowQualitySteam, 2);
		add(turbine, NuclearCraft.denseSteam, 1, exhaustSteam, 4);
		addExternalSteam(turbine, lowQualitySteam, 2);
		addExternalDenseSteam(turbine, exhaustSteam, 4);
		add(condenser, NuclearCraft.steam, 20, water, 1);
		add(condenser, NuclearCraft.denseSteam, 20, water, 1);
		addExternalSteam(condenser, water, 1, 20);
		addExternalDenseSteam(condenser, water, 1, 20);

		// Upstream steam-grade recipes. Heat exchanger ratios are input -> output.
		add(exchanger, highPressureSteam, 1, lowPressureSteam, 4);
		add(exchanger, exhaustSteam, 1, lowPressureSteam, 1);
		add(exchanger, lowQualitySteam, 32, condensateWater, 1);

		// Turbine expansion: high-pressure steam yields exhaust steam; lower
		// grades produce low-quality steam for the condenser.
		add(turbine, highPressureSteam, 1, exhaustSteam, 4);
		add(turbine, lowPressureSteam, 1, lowQualitySteam, 2);

		// Condenser ratios from 2.19d: exhaust 16:1 and low-quality 32:1.
		add(condenser, exhaustSteam, 16, condensateWater, 1);
		add(condenser, lowQualitySteam, 32, condensateWater, 1);

		// The gas coolants are also used by Pebble Fission. Upstream produces
		// two mB of hot gas from one mB of base coolant; turbines expand one mB
		// of hot gas into two mB of exhaust, and heat exchangers return
		// two/four mB of hot/exhaust gas to one mB of coolant.
		for (int i = 0; i < ProcessorFluids.GAS_COOLANTS.length; i++) {
			String coolant = ProcessorFluids.GAS_COOLANTS[i];
			Fluid base = FluidRecipeHelper.fluid(coolant);
			Fluid hot = fluid(coolant + "_hot");
			Fluid exhaust = fluid(coolant + "_exhaust");
			add(gasCooler, base, 1, hot, 2);
			add(turbine, hot, 1, exhaust, 2);
			add(exchanger, hot, 2, base, 1);
			add(exchanger, exhaust, 4, base, 1);
		}

		heatExchangerRecipes = Collections.unmodifiableList(exchanger);
		turbineRecipes = Collections.unmodifiableList(turbine);
		condenserRecipes = Collections.unmodifiableList(condenser);
		gasCoolerRecipes = Collections.unmodifiableList(gasCooler);
		initialized = true;
	}

	private static void addExternalSteam(List<FluidProcessRecipe> recipes, Fluid output, int outputAmount) {
		addExternalSteam(recipes, output, outputAmount, 1);
	}

	private static void addExternalSteam(List<FluidProcessRecipe> recipes, Fluid output, int outputAmount, int inputAmount) {
		Fluid externalSteam = FluidRegistry.getFluid("steam");
		if (externalSteam != null && externalSteam != NuclearCraft.steam) {
			add(recipes, externalSteam, inputAmount, output, outputAmount);
		}
	}

	private static void addExternalDenseSteam(List<FluidProcessRecipe> recipes, Fluid output, int outputAmount) {
		addExternalDenseSteam(recipes, output, outputAmount, 1);
	}

	private static void addExternalDenseSteam(List<FluidProcessRecipe> recipes, Fluid output, int outputAmount, int inputAmount) {
		Fluid externalDenseSteam = FluidRegistry.getFluid("denseSteam");
		if (externalDenseSteam != null && externalDenseSteam != NuclearCraft.denseSteam) {
			add(recipes, externalDenseSteam, inputAmount, output, outputAmount);
		}
	}

	private static Fluid fluid(String name) {
		if ("steam".equals(name)) {
			Fluid externalSteam = FluidRegistry.getFluid(name);
			return externalSteam != null ? externalSteam : NuclearCraft.steam;
		}
		return FluidRecipeHelper.fluid(name);
	}

	private static void add(List<FluidProcessRecipe> recipes, Fluid input, int inputAmount,
			Fluid output, int outputAmount) {
		if (input == null || output == null || inputAmount <= 0 || outputAmount <= 0) return;
		recipes.add(new FluidProcessRecipe(
			new FluidStack[] {new FluidStack(input, inputAmount)},
			new FluidStack[] {new FluidStack(output, outputAmount)}, 1D, 1D));
	}

	public static List<FluidProcessRecipe> heatExchangerRecipes() {
		initialize();
		return heatExchangerRecipes;
	}

	public static List<FluidProcessRecipe> turbineRecipes() {
		initialize();
		return turbineRecipes;
	}

	public static List<FluidProcessRecipe> condenserRecipes() {
		initialize();
		return condenserRecipes;
	}

	public static List<FluidProcessRecipe> gasCoolerRecipes() {
		initialize();
		return gasCoolerRecipes;
	}

	public static FluidProcessRecipe findGasCoolerRecipe(FluidStack input) {
		return find(gasCoolerRecipes(), input);
	}

	public static boolean acceptsGasCoolerInput(Fluid input) {
		return accepts(gasCoolerRecipes(), input);
	}

	public static FluidProcessRecipe findHeatExchangerRecipe(FluidStack input) {
		return find(heatExchangerRecipes(), input);
	}

	public static FluidProcessRecipe findTurbineRecipe(FluidStack input) {
		return find(turbineRecipes(), input);
	}

	public static FluidProcessRecipe findCondenserRecipe(FluidStack input) {
		return find(condenserRecipes(), input);
	}

	public static boolean acceptsHeatExchangerInput(Fluid input) {
		return accepts(heatExchangerRecipes(), input);
	}

	public static boolean acceptsTurbineInput(Fluid input) {
		return accepts(turbineRecipes(), input);
	}

	public static boolean acceptsCondenserInput(Fluid input) {
		return accepts(condenserRecipes(), input);
	}

	private static FluidProcessRecipe find(List<FluidProcessRecipe> recipes, FluidStack input) {
		if (input == null) return null;
		for (int i = 0; i < recipes.size(); i++) {
			FluidProcessRecipe recipe = recipes.get(i);
			if (recipe.matches(new FluidStack[] {input})) return recipe;
		}
		return null;
	}

	private static boolean accepts(List<FluidProcessRecipe> recipes, Fluid input) {
		if (input == null) return false;
		for (int i = 0; i < recipes.size(); i++) {
			if (recipes.get(i).acceptsInput(0, input)) return true;
		}
		return false;
	}
}
