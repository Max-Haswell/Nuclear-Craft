package nc.crafting.machine;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import cpw.mods.fml.common.Loader;
import nc.NuclearCraft;
import nc.block.NCBlocks;
import nc.block.fluid.EnricherFluids;
import nc.crafting.NCRecipeHelper;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidContainerRegistry;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.oredict.OreDictionary;

/** Item-and-fluid recipe list for the 2.19d Enricher processor. */
public class EnricherRecipes extends NCRecipeHelper {

	private static final EnricherRecipes INSTANCE = new EnricherRecipes();

	// NCRecipeHelper invokes addRecipes() from its constructor, before subclass
	// fields are initialized, so this list is created inside addRecipes().
	private List<EnricherRecipe> enricherRecipes;

	public EnricherRecipes() {
		super(1, 0);
	}

	public static EnricherRecipes instance() {
		return INSTANCE;
	}

	@Override
	public void addRecipes() {
		enricherRecipes = new ArrayList<EnricherRecipe>();
		if (!NuclearCraft.defaultProcessorRecipesGlobal || !NuclearCraft.defaultEnricherRecipes) return;

		int bucket = FluidContainerRegistry.BUCKET_VOLUME;
		int gem = 666;
		int ingot = 144;

		addOreRecipe("dustBoronNitride", "water", bucket, "boron_nitride_solution", gem, 1D, 1D);
		addOreRecipe("dustFluorite", "water", bucket, "fluorite_water", gem, 1D, 1D);
		addOreRecipe("dustCalciumSulfate", "water", bucket, "calcium_sulfate_solution", gem, 1D, 1D);
		addOreRecipe("dustSodiumFluoride", "water", bucket, "sodium_fluoride_solution", gem, 1D, 1D);
		addOreRecipe("dustPotassiumFluoride", "water", bucket, "potassium_fluoride_solution", gem, 1D, 1D);
		addOreRecipe("dustSodiumHydroxide", "water", bucket, "sodium_hydroxide_solution", gem, 0.5D, 0.5D);
		addOreRecipe("dustPotassiumHydroxide", "water", bucket, "potassium_hydroxide_solution", gem, 0.5D, 0.5D);
		addOreRecipe("dustBorax", "water", bucket, "borax_solution", gem, 0.5D, 0.5D);
		addOreRecipe("dustIrradiatedBorax", "water", bucket, "irradiated_borax_solution", gem, 0.5D, 0.5D);
		addOreRecipe("dustAmmoniumSulfate", "water", bucket, "ammonium_sulfate_solution", gem, 1D, 1D);
		addOreRecipe("dustAmmoniumBisulfate", "water", bucket, "ammonium_bisulfate_solution", gem, 1D, 1D);
		addOreRecipe("dustAmmoniumPersulfate", "water", bucket, "ammonium_persulfate_solution", gem, 1D, 1D);
		addOreRecipe("dustHydroquinone", "water", bucket, "hydroquinone_solution", gem, 1D, 1D);
		addOreRecipe("dustSodiumHydroquinone", "water", bucket, "sodium_hydroquinone_solution", gem, 1D, 1D);
		addOreRecipe("dustPotassiumHydroquinone", "water", bucket, "potassium_hydroquinone_solution", gem, 1D, 1D);
		addOreRecipe("dustDysprholminite", "water", bucket, "dysprholminite_water", gem, 1D, 1D);

		addOreRecipe("dustNichromite", "barium_oxide", ingot, "bacro_nio", ingot, 2D, 2D);

		if (NCBlocks.glowingMushroom != null) {
			addItemRecipe(new ItemStack(NCBlocks.glowingMushroom, 3), "ethanol", bucket / 4,
				"radaway", bucket / 4, 1D, 0.5D);
			addItemRecipe(new ItemStack(NCBlocks.glowingMushroom, 3), "redstone_ethanol", bucket / 4,
				"radaway_slow", bucket / 4, 1D, 0.5D);
		}

		// Match the upstream ModCheck.thermalFoundationLoaded() condition.
		if (!thermalFoundationLoaded()) {
			addItemRecipe(new ItemStack(Items.snowball, 4), "liquid_helium", 25,
				"cryotheum", 25, 0.5D, 1D);
		}

		addOreRecipe("dustDimensional", "soul", 100, "mysterious_soul", 100, 2D, 1D);
	}

	private boolean thermalFoundationLoaded() {
		return Loader.isModLoaded("thermalfoundation") || Loader.isModLoaded("ThermalFoundation")
			|| Loader.isModLoaded("Thermal Foundation");
	}

	private void addOreRecipe(String oreName, String inputFluidName, int inputAmount,
			String outputFluidName, int outputAmount, double timeMultiplier, double powerMultiplier) {
		ArrayList<ItemStack> ores = OreDictionary.getOres(oreName);
		if (ores == null || ores.isEmpty()) return;
		ItemStack[] variants = new ItemStack[ores.size()];
		for (int i = 0; i < ores.size(); i++) {
			ItemStack stack = ores.get(i);
			variants[i] = stack == null ? null : stack.copy();
		}
		addRecipe(variants, 1, fluid(inputFluidName), inputAmount, fluid(outputFluidName), outputAmount,
			timeMultiplier, powerMultiplier);
	}

	private void addItemRecipe(ItemStack item, String inputFluidName, int inputAmount,
			String outputFluidName, int outputAmount, double timeMultiplier, double powerMultiplier) {
		if (item == null) return;
		addRecipe(new ItemStack[] {item.copy()}, item.stackSize, fluid(inputFluidName), inputAmount,
			fluid(outputFluidName), outputAmount, timeMultiplier, powerMultiplier);
	}

	private void addRecipe(ItemStack[] items, int itemAmount, Fluid input, int inputAmount,
			Fluid output, int outputAmount, double timeMultiplier, double powerMultiplier) {
		if (items == null || items.length == 0 || input == null || output == null
				|| itemAmount <= 0 || inputAmount <= 0 || outputAmount <= 0) return;
		ArrayList<ItemStack> validItems = new ArrayList<ItemStack>();
		for (ItemStack item : items) {
			if (item == null) continue;
			ItemStack copy = item.copy();
			copy.stackSize = itemAmount;
			validItems.add(copy);
		}
		if (validItems.isEmpty()) return;
		enricherRecipes.add(new EnricherRecipe(validItems.toArray(new ItemStack[validItems.size()]), itemAmount,
			new FluidStack(input, inputAmount), new FluidStack(output, outputAmount), timeMultiplier, powerMultiplier));
	}

	private Fluid fluid(String name) {
		if ("water".equals(name)) return FluidRegistry.WATER;
		if ("liquid_helium".equals(name)) return NuclearCraft.liquidHelium;
		Fluid fluid = FluidRegistry.getFluid(name);
		return fluid == null ? EnricherFluids.getFluid(name) : fluid;
	}

	public List<EnricherRecipe> fluidRecipes() {
		return Collections.unmodifiableList(enricherRecipes);
	}

	public EnricherRecipe findRecipe(ItemStack item, FluidStack input) {
		if (item == null || input == null) return null;
		for (EnricherRecipe recipe : enricherRecipes) {
			if (recipe.matches(item, input)) return recipe;
		}
		return null;
	}

	public boolean isItemInput(ItemStack item) {
		if (item == null) return false;
		for (EnricherRecipe recipe : enricherRecipes) {
			if (recipe.matchesItem(item, false)) return true;
		}
		return false;
	}

	public boolean isFluidInput(Fluid fluid) {
		if (fluid == null) return false;
		for (EnricherRecipe recipe : enricherRecipes) {
			if (recipe.input().getFluid() == fluid) return true;
		}
		return false;
	}

	@Override
	public boolean validInput(ItemStack input) {
		return isItemInput(input);
	}

	/** One Enricher recipe, with both item and fluid ingredients. */
	public static final class EnricherRecipe {
		private final ItemStack[] items;
		private final int itemAmount;
		private final FluidStack input;
		private final FluidStack output;
		private final double timeMultiplier;
		private final double powerMultiplier;

		private EnricherRecipe(ItemStack[] items, int itemAmount, FluidStack input, FluidStack output,
				double timeMultiplier, double powerMultiplier) {
			this.items = new ItemStack[items.length];
			for (int i = 0; i < items.length; i++) this.items[i] = items[i].copy();
			this.itemAmount = itemAmount;
			this.input = input.copy();
			this.output = output.copy();
			this.timeMultiplier = timeMultiplier;
			this.powerMultiplier = powerMultiplier;
		}

		public ItemStack[] itemInputs() {
			ItemStack[] copy = new ItemStack[items.length];
			for (int i = 0; i < items.length; i++) copy[i] = items[i].copy();
			return copy;
		}

		public int itemAmount() { return itemAmount; }
		public FluidStack input() { return input.copy(); }
		public FluidStack output() { return output.copy(); }
		public double timeMultiplier() { return timeMultiplier; }
		public double powerMultiplier() { return powerMultiplier; }

		public boolean matchesItem(ItemStack stack, boolean checkSize) {
			if (stack == null || (checkSize && stack.stackSize < itemAmount)) return false;
			for (int i = 0; i < items.length; i++) {
				if (OreDictionary.itemMatches(items[i], stack, false)) return true;
			}
			return false;
		}

		public boolean matches(ItemStack item, FluidStack fluid) {
			return matchesItem(item, true) && fluid != null && input.isFluidEqual(fluid) && fluid.amount >= input.amount;
		}
	}
}
