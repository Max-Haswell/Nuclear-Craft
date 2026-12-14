package nc.crafting.multiblock;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import nc.crafting.NCRecipeHelper;
import nc.crafting.recipe.FluidRecipeHelper;
import nc.item.NCItems;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;

/**
 * Item and fluid decay-source recipes for the 2.19d Decay Pool.
 *
 * The legacy block-decay conversions are retained for existing 1.7.10 worlds.
 * The five upstream radioactive dusts and fluids use the upstream source
 * pairings and the upstream lifetime/heat-rate calculation.
 */
public class DecayPoolRecipes extends NCRecipeHelper {

	private static final DecayPoolRecipes recipes = new DecayPoolRecipes();

	// NCRecipeHelper calls addRecipes() from its constructor, so initialize the
	// secondary recipe data there rather than in field initializers.
	private List<FluidDecayRecipe> fluidDecayRecipes;
	private FluidPreheatRecipe waterPreheatRecipe;

	public DecayPoolRecipes() {
		super(1, 1);
	}

	public static final DecayPoolRecipes instance() {
		return recipes;
	}

	public void addRecipes() {
		fluidDecayRecipes = new ArrayList<FluidDecayRecipe>();
		Fluid water = FluidRecipeHelper.fluid("water");
		Fluid preheatedWater = FluidRecipeHelper.fluid("preheated_water");
		if (water == null || preheatedWater == null) {
			throw new IllegalStateException("Missing Decay Pool preheating fluid: water -> preheated_water");
		}
		// Upstream MultiblockDecayPoolRecipes: 1 mB water becomes 1 mB
		// preheated water in 32 ticks while a radioactive source powers the pool.
		waterPreheatRecipe = new FluidPreheatRecipe(new FluidStack(water, 1),
			new FluidStack(preheatedWater, 1), 32);

		// Preserve the 1.7.10 item equivalents already used by this controller.
		decay("blockThorium", "blockLead");
		decay("blockUranium", "blockLead");
		decay("blockU238", "blockThorium");
		decay("blockPu239", "blockU235");
		decay("blockU235", "blockLead");
		decay("blockLithium", "blockBoron");
		decay("blockBoron", "blockGraphite");

		// Upstream DecayPoolHeatSourceRecipes (2.19d): item sources.
		decayDust(5, "Zirconium");
		decayDust(7, "Palladium");
		decayDust(8, "Barium");
		decayDust(9, "Samarium");
		decayDust(10, "Gadolinium");

		// Legacy item-only conversions kept for worlds using the earlier port.
		dust(4, "U233Base");
		dust(1, "dustLead");
		dust(2, "dustLead");

		// Upstream fluid source pairs. One ingot volume is 144 mB. The upstream
		// registry spells this fluid caesium_137; accept cesium_137 instead if
		// another installed mod registered that alias first.
		fluidDecay("strontium_90", "zirconium", 0.0345D);
		fluidDecay("ruthenium_106", "palladium", 0.98D);
		String cesium = FluidRecipeHelper.fluid("cesium_137") != null ? "cesium_137" : "caesium_137";
		fluidDecay(cesium, "barium", 0.033D);
		fluidDecay("promethium_147", "samarium", 0.38D);
		fluidDecay("europium_155", "gadolinium", 0.21D);
	}

	/** Choose dust when available, otherwise the upstream ingot fallback. */
	private void decayDust(int meta, String product) {
		String output = "dust" + product;
		if (net.minecraftforge.oredict.OreDictionary.getOres(output).isEmpty()) output = "ingot" + product;
		dust(meta, output);
	}

	/** Fission dust metadata -> stable material, if the target ore exists. */
	private void dust(int meta, String output) {
		if (net.minecraftforge.oredict.OreDictionary.getOres(output).isEmpty()) return;
		addRecipe(new ItemStack(NCItems.fissionDust, 1, meta), oreStack(output, 1));
	}

	private void decay(String input, String output) {
		if (net.minecraftforge.oredict.OreDictionary.getOres(input).isEmpty()) return;
		if (net.minecraftforge.oredict.OreDictionary.getOres(output).isEmpty()) return;
		addRecipe(oreStack(input, 1), oreStack(output, 1));
	}

	private void fluidDecay(String inputName, String outputName, double radiation) {
		Fluid input = FluidRecipeHelper.fluid(inputName);
		Fluid output = FluidRecipeHelper.fluid(outputName);
		if (input == null || output == null) {
			throw new IllegalStateException("Missing Decay Pool fluid: " + inputName + " -> " + outputName);
		}
		fluidDecayRecipes.add(new FluidDecayRecipe(new FluidStack(input, INGOT_VOLUME),
			new FluidStack(output, INGOT_VOLUME), decayData(radiation)));
	}

	/**
	 * Upstream uses INGOT_VOLUME (144 mB), and derives the mean lifetime and
	 * heat per tick from the source radiation with RecipeHelper's formula.
	 */
	private static final int INGOT_VOLUME = 144;
	private static final double DECAY_SCALE = 1E-6D;

	private static DecayData decayData(double radiation) {
		double scaledRadiation = radiation / 9D;
		double multiplier = scaledRadiation > DECAY_SCALE
			? Math.log(2D) / Math.log1p(scaledRadiation / DECAY_SCALE)
			: Math.log1p(DECAY_SCALE / scaledRadiation) / Math.log(2D);
		int lifetime = roundTo(20D * 12000D * multiplier, 20);
		int heatPerTick = roundTo(20D / multiplier, 5);
		return new DecayData(Math.max(1, lifetime), Math.max(1, heatPerTick));
	}

	private static int roundTo(double value, int multiple) {
		return (int) (Math.floor(value / multiple + 0.5D) * multiple);
	}

	/** The decay rate/lifetime for one upstream radioactive item source. */
	public DecayData itemDecayData(ItemStack input) {
		if (input == null || input.getItem() != NCItems.fissionDust) return null;
		switch (input.getItemDamage()) {
			case 5: return decayData(0.0345D); // Strontium-90 -> Zirconium
			case 7: return decayData(0.98D);   // Ruthenium-106 -> Palladium
			case 8: return decayData(0.033D);  // Cesium-137 -> Barium
			case 9: return decayData(0.38D);   // Promethium-147 -> Samarium
			case 10: return decayData(0.21D);  // Europium-155 -> Gadolinium
			default: return null;
		}
	}

	public FluidDecayRecipe findFluidRecipe(FluidStack input) {
		if (input == null || input.amount <= 0) return null;
		for (int i = 0; i < fluidDecayRecipes.size(); i++) {
			FluidDecayRecipe recipe = fluidDecayRecipes.get(i);
			if (recipe.matches(input)) return recipe;
		}
		return null;
	}

	public boolean acceptsFluid(Fluid fluid) {
		if (fluid == null) return false;
		for (int i = 0; i < fluidDecayRecipes.size(); i++) {
			if (fluidDecayRecipes.get(i).accepts(fluid)) return true;
		}
		return false;
	}

	public boolean acceptsWaterPreheatFluid(Fluid fluid) {
		return waterPreheatRecipe != null && waterPreheatRecipe.accepts(fluid);
	}

	public FluidPreheatRecipe findWaterPreheatRecipe(FluidStack input) {
		return waterPreheatRecipe != null && waterPreheatRecipe.matches(input) ? waterPreheatRecipe : null;
	}

	public FluidPreheatRecipe waterPreheatRecipe() {
		return waterPreheatRecipe;
	}

	public List<FluidDecayRecipe> fluidRecipes() {
		return Collections.unmodifiableList(fluidDecayRecipes);
	}

	/** For reports and tests: number of registered item recipes. */
	public int count() {
		return getRecipes().size();
	}

	/** One-millibucket water preheating recipe supplied by the decay pool. */
	public static final class FluidPreheatRecipe {
		private final FluidStack input;
		private final FluidStack output;
		private final int processTime;

		private FluidPreheatRecipe(FluidStack input, FluidStack output, int processTime) {
			this.input = input.copy();
			this.output = output.copy();
			this.processTime = Math.max(1, processTime);
		}

		public boolean matches(FluidStack stack) {
			return stack != null && stack.amount >= input.amount && input.isFluidEqual(stack);
		}

		public boolean accepts(Fluid fluid) {
			return fluid != null && input.getFluid() == fluid;
		}

		public FluidStack input() { return input.copy(); }
		public FluidStack output() { return output.copy(); }
		public int processTime() { return processTime; }
	}

	public static final class DecayData {
		public final int lifetime;
		public final int heatPerTick;

		private DecayData(int lifetime, int heatPerTick) {
			this.lifetime = lifetime;
			this.heatPerTick = heatPerTick;
		}
	}

	public static final class FluidDecayRecipe {
		private final FluidStack input;
		private final FluidStack output;
		private final DecayData decayData;

		private FluidDecayRecipe(FluidStack input, FluidStack output, DecayData decayData) {
			this.input = input.copy();
			this.output = output.copy();
			this.decayData = decayData;
		}

		public boolean matches(FluidStack stack) {
			return stack != null && stack.amount >= input.amount && input.isFluidEqual(stack);
		}

		public boolean accepts(Fluid fluid) {
			return fluid != null && input.getFluid() == fluid;
		}

		public FluidStack input() { return input.copy(); }
		public FluidStack output() { return output.copy(); }
		public int lifetime() { return decayData.lifetime; }
		public int heatPerTick() { return decayData.heatPerTick; }
	}
}
