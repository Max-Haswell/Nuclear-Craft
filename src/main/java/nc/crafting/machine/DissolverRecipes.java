package nc.crafting.machine;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import cpw.mods.fml.common.Loader;
import nc.block.NCBlocks;
import nc.crafting.NCRecipeHelper;
import nc.crafting.recipe.FluidRecipeHelper;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.oredict.OreDictionary;

/** Legacy item compatibility and upstream item-plus-fluid dissolver recipes. */
public class DissolverRecipes extends NCRecipeHelper {
	private static final DissolverRecipes recipes = new DissolverRecipes();
	private List<DissolverFluidRecipe> fluidRecipes;

	public DissolverRecipes() {
		super(1, 1);
	}

	public static final DissolverRecipes instance() {
		return recipes;
	}

	@Override
	public void addRecipes() {
		fluidRecipes = new ArrayList<DissolverFluidRecipe>();

		// Existing 1.7.10 recovery recipes are preserved for older worlds.
		dissolve("U238", "tinyU238");
		dissolve("U235", "tinyU235");
		dissolve("U233", "tinyU233");
		dissolve("Pu238", "tinyPu238");
		dissolve("Pu239", "tinyPu239");
		dissolve("Pu242", "tinyPu242");
		dissolve("Pu241", "tinyPu241");
		dissolve("Th232", "tinyTh232");
		dissolve("Th230", "tinyTh230");
		dissolve("ingotLead", "dustTinyLead");
		dissolve("Li6", "tinyLi6");
		dissolve("B10", "tinyB10");
		addRecipe(new ItemStack(NCBlocks.heliumCoolerBlock, 1), new ItemStack(NCBlocks.emptyCoolerBlock, 1));

		// Upstream dissolver: dissolve a powder in water and store the solution.
		addOreFluidRecipe("dustBoronNitride", 1, "water", 1000, "boron_nitride_solution", 666, 1D, 1D);
		addOreFluidRecipe("dustFluorite", 1, "water", 1000, "fluorite_water", 666, 1D, 1D);
		addOreFluidRecipe("dustCalciumSulfate", 1, "water", 1000, "calcium_sulfate_solution", 666, 1D, 1D);
		addOreFluidRecipe("dustSodiumFluoride", 1, "water", 1000, "sodium_fluoride_solution", 666, 1D, 1D);
		addOreFluidRecipe("dustPotassiumFluoride", 1, "water", 1000, "potassium_fluoride_solution", 666, 1D, 1D);
		addOreFluidRecipe("dustSodiumHydroxide", 1, "water", 1000, "sodium_hydroxide_solution", 666, 0.5D, 0.5D);
		addOreFluidRecipe("dustPotassiumHydroxide", 1, "water", 1000, "potassium_hydroxide_solution", 666, 0.5D, 0.5D);
		addOreFluidRecipe("dustBorax", 1, "water", 1000, "borax_solution", 666, 0.5D, 0.5D);

		if (NCBlocks.glowingMushroom != null) {
			addItemFluidRecipe(new ItemStack(NCBlocks.glowingMushroom, 3), "ethanol", 250,
				"radaway", 250, 1D, 0.5D);
		}
		if (!thermalFoundationLoaded()) {
			addItemFluidRecipe(new ItemStack(Items.snowball, 4), "liquid_helium", 25,
				"cryotheum", 25, 0.5D, 1D);
		}
	}

	/** The old full-to-nine-tiny-material recipe. */
	private void dissolve(String full, String tiny) {
		if (OreDictionary.getOres(full).isEmpty() || OreDictionary.getOres(tiny).isEmpty()) return;
		ItemStack[] variants = OreDictionary.getOres(tiny).toArray(new ItemStack[0]);
		if (variants.length == 0) return;
		ItemStack parts = variants[0].copy();
		parts.stackSize = 9;
		addRecipe(oreStack(full, 1), parts);
	}

	private void addOreFluidRecipe(String ore, int itemAmount, String inputFluid, int inputAmount,
			String outputFluid, int outputAmount, double timeMultiplier, double powerMultiplier) {
		ArrayList<ItemStack> ores = OreDictionary.getOres(ore);
		if (ores == null || ores.isEmpty()) return;
		List<ItemStack> variants = new ArrayList<ItemStack>();
		for (int i = 0; i < ores.size(); i++) {
			ItemStack stack = ores.get(i);
			if (stack != null) variants.add(stack.copy());
		}
		addFluidRecipe(variants, itemAmount, inputFluid, inputAmount, outputFluid, outputAmount,
			timeMultiplier, powerMultiplier);
	}

	private void addItemFluidRecipe(ItemStack item, String inputFluid, int inputAmount,
			String outputFluid, int outputAmount, double timeMultiplier, double powerMultiplier) {
		if (item == null) return;
		List<ItemStack> variants = new ArrayList<ItemStack>();
		variants.add(item.copy());
		addFluidRecipe(variants, item.stackSize, inputFluid, inputAmount, outputFluid, outputAmount,
			timeMultiplier, powerMultiplier);
	}

	private void addFluidRecipe(List<ItemStack> items, int itemAmount, String inputFluid, int inputAmount,
			String outputFluid, int outputAmount, double timeMultiplier, double powerMultiplier) {
		Fluid input = FluidRecipeHelper.fluid(inputFluid);
		Fluid output = FluidRecipeHelper.fluid(outputFluid);
		if (items == null || items.isEmpty() || itemAmount <= 0 || input == null || output == null
				|| inputAmount <= 0 || outputAmount <= 0) return;
		fluidRecipes.add(new DissolverFluidRecipe(items, itemAmount,
			new FluidStack(input, inputAmount), new FluidStack(output, outputAmount),
			timeMultiplier, powerMultiplier));
	}

	private boolean thermalFoundationLoaded() {
		return Loader.isModLoaded("thermalfoundation") || Loader.isModLoaded("ThermalFoundation")
			|| Loader.isModLoaded("Thermal Foundation");
	}

	public List<DissolverFluidRecipe> fluidRecipes() {
		return Collections.unmodifiableList(fluidRecipes);
	}

	public boolean isFluidItemInput(ItemStack item) {
		if (item == null) return false;
		for (int i = 0; i < fluidRecipes.size(); i++) {
			if (fluidRecipes.get(i).matchesItemType(item)) return true;
		}
		return false;
	}

	public DissolverFluidRecipe findFluidRecipe(ItemStack item) {
		if (item == null) return null;
		for (int i = 0; i < fluidRecipes.size(); i++) {
			DissolverFluidRecipe recipe = fluidRecipes.get(i);
			if (recipe.matches(item)) return recipe;
		}
		return null;
	}

	public boolean isFluidInput(Fluid fluid) {
		if (fluid == null) return false;
		for (int i = 0; i < fluidRecipes.size(); i++) {
			if (fluidRecipes.get(i).input().getFluid() == fluid) return true;
		}
		return false;
	}

	public static final class DissolverFluidRecipe {
		private final ItemStack[] items;
		private final int itemAmount;
		private final FluidStack input;
		private final FluidStack output;
		private final double timeMultiplier;
		private final double powerMultiplier;

		private DissolverFluidRecipe(List<ItemStack> variants, int itemAmount, FluidStack input,
				FluidStack output, double timeMultiplier, double powerMultiplier) {
			items = new ItemStack[variants.size()];
			for (int i = 0; i < variants.size(); i++) items[i] = variants.get(i).copy();
			this.itemAmount = itemAmount;
			this.input = input.copy();
			this.output = output.copy();
			this.timeMultiplier = timeMultiplier;
			this.powerMultiplier = powerMultiplier;
		}

		public int itemAmount() { return itemAmount; }
		public FluidStack input() { return input.copy(); }
		public FluidStack output() { return output.copy(); }
		public ItemStack representativeItem() {
			if (items.length == 0) return null;
			ItemStack stack = items[0].copy();
			stack.stackSize = itemAmount;
			return stack;
		}
		public double timeMultiplier() { return timeMultiplier; }
		public double powerMultiplier() { return powerMultiplier; }

		public boolean matches(ItemStack stack) {
			return stack != null && stack.stackSize >= itemAmount && matchesItemType(stack);
		}

		public boolean matchesItemType(ItemStack stack) {
			if (stack == null) return false;
			for (int i = 0; i < items.length; i++) {
				if (OreDictionary.itemMatches(items[i], stack, false)) return true;
			}
			return false;
		}
	}
}
