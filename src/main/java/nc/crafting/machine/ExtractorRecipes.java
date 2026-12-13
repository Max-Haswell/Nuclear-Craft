package nc.crafting.machine;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import cpw.mods.fml.common.registry.GameRegistry;
import nc.NuclearCraft;
import nc.block.NCBlocks;
import nc.block.fluid.EnricherFluids;
import nc.crafting.NCRecipeHelper;
import nc.item.NCItems;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.oredict.OreDictionary;

/** Recipes for the 2.19d Extractor processor. */
public class ExtractorRecipes extends NCRecipeHelper {

	private static final ExtractorRecipes recipes = new ExtractorRecipes();

	// NCRecipeHelper calls addRecipes() from super(), before subclass field
	// initializers run, so this list is created in addRecipes().
	private List<FluidOutputRecipe> fluidOutputRecipes;

	public ExtractorRecipes() {
		super(1, 1);
	}

	public static final ExtractorRecipes instance() {
		return recipes;
	}

	@Override
	public void addRecipes() {
		fluidOutputRecipes = new ArrayList<FluidOutputRecipe>();

		// Preserve the 1.7.10 cooler-shell recipes regardless of the new
		// 2.19d default-recipe toggles.
		addRecipe(new ItemStack(NCBlocks.quartzCoolerBlock, 1), new ItemStack(NCBlocks.emptyCoolerBlock, 1));
		addRecipe(new ItemStack(NCBlocks.goldCoolerBlock, 1), new ItemStack(NCBlocks.emptyCoolerBlock, 1));
		addRecipe(new ItemStack(NCBlocks.lapisCoolerBlock, 1), new ItemStack(NCBlocks.emptyCoolerBlock, 1));
		addRecipe(new ItemStack(NCBlocks.diamondCoolerBlock, 1), new ItemStack(NCBlocks.emptyCoolerBlock, 1));
		addRecipe(new ItemStack(NCBlocks.ironCoolerBlock, 1), new ItemStack(NCBlocks.emptyCoolerBlock, 1));
		addRecipe(new ItemStack(NCBlocks.emeraldCoolerBlock, 1), new ItemStack(NCBlocks.emptyCoolerBlock, 1));
		addRecipe(new ItemStack(NCBlocks.copperCoolerBlock, 1), new ItemStack(NCBlocks.emptyCoolerBlock, 1));
		addRecipe(new ItemStack(NCBlocks.tinCoolerBlock, 1), new ItemStack(NCBlocks.emptyCoolerBlock, 1));
		addRecipe(new ItemStack(NCBlocks.magnesiumCoolerBlock, 1), new ItemStack(NCBlocks.emptyCoolerBlock, 1));

		if (!NuclearCraft.defaultProcessorRecipesGlobal || !NuclearCraft.defaultExtractorRecipes) return;

		// 2.19d: Soul Sand -> soulless sand + soul fluid.
		addFluidRecipe(Blocks.soul_sand, new ItemStack(NCBlocks.soullessSandBlock, 1), "soul", 100, 1D, 2D);

		// The moon-turf recipe is available when Advanced Rocketry exposes either
		// its blocks or the upstream turfMoon Ore Dictionary alias.
		ItemStack[] moonTurf = moonTurfVariants();
		if (moonTurf.length > 0) {
			addFluidRecipe(moonTurf, new ItemStack(Blocks.gravel, 1), "helium_3", 250, 1D, 1D);
		}

		// 2.19d: cocoa nibs separate into cocoa solids and 144 mB cocoa butter.
		addFluidRecipe(new ItemStack(NCItems.groundCocoaNibs, 1), new ItemStack(NCItems.cocoaSolids, 1),
			"cocoa_butter", 144, 0.5D, 0.5D);
	}

	private void addFluidRecipe(Object input, ItemStack itemOutput, String fluidName, int amount,
			double timeMultiplier, double powerMultiplier) {
		Fluid fluid = EnricherFluids.getFluid(fluidName);
		ItemStack[] variants = inputVariants(input);
		if (fluid == null || amount <= 0 || variants.length == 0 || itemOutput == null) return;

		addRecipe(input, itemOutput);
		fluidOutputRecipes.add(new FluidOutputRecipe(variants, itemOutput, new FluidStack(fluid, amount),
			timeMultiplier, powerMultiplier));
	}

	private static ItemStack[] moonTurfVariants() {
		List<ItemStack> variants = new ArrayList<ItemStack>();
		addBlockVariant(variants, GameRegistry.findBlock("advancedrocketry", "moonturf"));
		addBlockVariant(variants, GameRegistry.findBlock("advancedrocketry", "moonturf_dark"));
		for (ItemStack stack : OreDictionary.getOres("turfMoon")) {
			addVariant(variants, stack);
		}
		return variants.toArray(new ItemStack[variants.size()]);
	}

	private static void addBlockVariant(List<ItemStack> variants, Block block) {
		if (block != null) addVariant(variants, new ItemStack(block, 1, 0));
	}

	private static void addVariant(List<ItemStack> variants, ItemStack stack) {
		if (stack == null) return;
		ItemStack copy = stack.copy();
		copy.stackSize = 1;
		for (ItemStack existing : variants) {
			if (existing.getItem() == copy.getItem() && existing.getItemDamage() == copy.getItemDamage()) return;
		}
		variants.add(copy);
	}

	private static ItemStack[] inputVariants(Object input) {
		List<ItemStack> variants = new ArrayList<ItemStack>();
		if (input instanceof ItemStack) {
			addVariant(variants, (ItemStack) input);
		} else if (input instanceof ItemStack[]) {
			for (ItemStack stack : (ItemStack[]) input) addVariant(variants, stack);
		} else if (input instanceof Block) {
			addVariant(variants, new ItemStack((Block) input, 1));
		} else if (input instanceof Item) {
			addVariant(variants, new ItemStack((Item) input, 1));
		} else if (input instanceof String) {
			for (ItemStack stack : OreDictionary.getOres((String) input)) addVariant(variants, stack);
		}
		return variants.toArray(new ItemStack[variants.size()]);
	}

	public FluidOutputRecipe findFluidOutputRecipe(ItemStack... inputs) {
		if (inputs == null || inputs.length == 0 || inputs[0] == null) return null;
		for (FluidOutputRecipe recipe : fluidOutputRecipes) {
			if (recipe.matches(inputs[0])) return recipe;
		}
		return null;
	}

	public List<FluidOutputRecipe> fluidOutputRecipes() {
		return Collections.unmodifiableList(fluidOutputRecipes);
	}

	/** Item output plus the optional fluid product of one Extractor recipe. */
	public static final class FluidOutputRecipe {
		private final ItemStack[] inputs;
		private final ItemStack itemOutput;
		private final FluidStack fluidOutput;
		private final double timeMultiplier;
		private final double powerMultiplier;

		private FluidOutputRecipe(ItemStack[] inputs, ItemStack itemOutput, FluidStack fluidOutput,
				double timeMultiplier, double powerMultiplier) {
			this.inputs = new ItemStack[inputs.length];
			for (int i = 0; i < inputs.length; i++) this.inputs[i] = inputs[i].copy();
			this.itemOutput = itemOutput.copy();
			this.fluidOutput = fluidOutput.copy();
			this.timeMultiplier = timeMultiplier;
			this.powerMultiplier = powerMultiplier;
		}

		public ItemStack[] inputs() {
			ItemStack[] copy = new ItemStack[inputs.length];
			for (int i = 0; i < inputs.length; i++) copy[i] = inputs[i].copy();
			return copy;
		}

		public ItemStack itemOutput() { return itemOutput.copy(); }
		public FluidStack fluidOutput() { return fluidOutput.copy(); }
		public double timeMultiplier() { return timeMultiplier; }
		public double powerMultiplier() { return powerMultiplier; }

		public boolean matches(ItemStack input) {
			if (input == null) return false;
			for (ItemStack variant : inputs) {
				if (variant.getItem() == input.getItem()
						&& (variant.getItemDamage() == OreDictionary.WILDCARD_VALUE
							|| variant.getItemDamage() == input.getItemDamage())) return true;
			}
			return false;
		}
	}
}
