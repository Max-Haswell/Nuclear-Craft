package nc.crafting.machine;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import nc.NuclearCraft;
import nc.crafting.NCRecipeHelper;
import nc.crafting.recipe.MachineRecipe;
import nc.crafting.recipe.RecipeInput;
import nc.crafting.recipe.RecipeOutput;
import net.minecraftforge.oredict.OreDictionary;

/** Decay Generator recipes and per-isotope settings from NuclearCraft 2.19d. */
public class DecayGeneratorRecipes extends NCRecipeHelper {

	/** Fallback for port-specific recipes without an upstream isotope setting. */
	public static final int DEFAULT_TICKS = 12000;
	private static final int[] LEGACY_TICKS = {165260, 136120, 145415, 19740, 6360, 1680, 1545, 1265, 645};
	private static final String[] FORMS = {"", "Carbide", "Oxide", "Nitride", "ZA"};
	private static final String[] NON_FISSION_FORMS = {"", "Oxide", "Nitride"};

	private static final DecayGeneratorRecipes recipes = new DecayGeneratorRecipes();

	/** Identity map keeps the upstream decay_power index attached to the exact recipe. */
	private Map<MachineRecipe, Integer> powerIndices;

	public DecayGeneratorRecipes() {
		super(1, 1);
	}

	public static final DecayGeneratorRecipes instance() {
		return recipes;
	}

	@Override
	public void addRecipes() {
		// NCRecipeHelper invokes this from its constructor, before subclass field
		// initializers run, so initialize the map here rather than inline.
		powerIndices = new IdentityHashMap<MachineRecipe, Integer>();

		// The nine upstream fuel families. Where a 1.7.10 pack has equivalent
		// Ore Dictionary block forms, the recipe keeps carbide/oxide/nitride/ZA
		// inputs and outputs in the same form. Missing optional forms are skipped.
		decayFamily("Thorium", "Lead", 0);
		decayFamily("Uranium", "Uranium238", 1);
		String uranium238Output = OreDictionary.getOres("blockRadium").isEmpty() ? "Lead" : "Radium";
		decayFamily("Uranium238", uranium238Output, 2);
		String neptuniumOutput = OreDictionary.getOres("blockBismuth").isEmpty() ? "Lead" : "Bismuth";
		decayFamily("Neptunium237", neptuniumOutput, 3);
		decayFamily("Plutonium242", "Uranium238", 4);
		decayFamily("Americium243", "Lead", 5);
		decayFamily("Curium246", "Plutonium242", 6);
		decayFamily("Berkelium247", "Americium243", 7);
		decayFamily("Californium252", "Lead", 8);

		// Port-specific compatibility recipes retained from the earlier 1.7.10
		// implementation; they use the legacy global scale and fixed duration.
		decay("Th230", "blockLead", -1, 43920);
		decay("blockLithium", "blockBoron", -1, 4000);
		decay("blockBoron", "blockGraphite", -1, 4000);
	}

	private void decayFamily(String input, String output, int fuelIndex) {
		String[] forms = isNonFissionOutput(output) ? NON_FISSION_FORMS : FORMS;
		for (int i = 0; i < forms.length; i++) {
			String form = forms[i];
			String inputOre = "block" + input + form;
			String outputOre = "block" + output + (isNonFissionOutput(output) ? "" : form);
			decay(inputOre, outputOre, fuelIndex, fallbackTicks(fuelIndex));
		}
	}

	private static boolean isNonFissionOutput(String isotope) {
		return "Lead".equals(isotope) || "Bismuth".equals(isotope)
			|| "Radium".equals(isotope) || "Thorium".equals(isotope);
	}

	private static int fallbackTicks(int index) {
		return index >= 0 && index < LEGACY_TICKS.length ? LEGACY_TICKS[index] : DEFAULT_TICKS;
	}

	/** Adds a recipe if both Ore Dictionary entries exist, attaching its fuel index. */
	private void decay(String input, String output, int fuelIndex, int fallbackLifetime) {
		if (OreDictionary.getOres(input).isEmpty() || OreDictionary.getOres(output).isEmpty()) return;
		RecipeInput in = toInput(oreStack(input, 1));
		if (in.isEmpty()) return;
		RecipeOutput out = toOutput(oreStack(output, 1));
		if (out == null) return;
		List<RecipeInput> ins = new ArrayList<RecipeInput>();
		ins.add(in);
		List<RecipeOutput> outs = new ArrayList<RecipeOutput>();
		outs.add(out);

		MachineRecipe recipe = new MachineRecipe(ins, outs, configuredLifetime(fuelIndex, fallbackLifetime));
		addRecipe(recipe);
		if (fuelIndex >= 0) powerIndices.put(recipe, Integer.valueOf(fuelIndex));
	}

	private static int configuredLifetime(int index, int fallback) {
		double[] lifetimes = NuclearCraft.decayGeneratorLifetime;
		if (index < 0 || lifetimes == null || index >= lifetimes.length) return fallback;
		double lifetime = lifetimes[index];
		if (Double.isNaN(lifetime) || Double.isInfinite(lifetime) || lifetime < 1D) return fallback;
		return (int) Math.min(Integer.MAX_VALUE, Math.round(lifetime));
	}

	/** Per-recipe RF/t, scaled by the legacy 20 RF/t compatibility setting. */
	public double powerFor(MachineRecipe recipe) {
		if (recipe == null) return 0D;
		Integer index = powerIndices == null ? null : powerIndices.get(recipe);
		if (index == null) return Math.max(0, NuclearCraft.decayGeneratorRF);
		double[] powers = NuclearCraft.decayGeneratorPower;
		if (powers == null || index.intValue() < 0 || index.intValue() >= powers.length) {
			return Math.max(0, NuclearCraft.decayGeneratorRF);
		}
		double power = powers[index.intValue()];
		if (Double.isNaN(power) || Double.isInfinite(power) || power < 0D) return 0D;
		return power * Math.max(0, NuclearCraft.decayGeneratorRF) / 20D;
	}
}
