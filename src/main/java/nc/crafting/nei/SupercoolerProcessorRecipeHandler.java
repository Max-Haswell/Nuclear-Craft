package nc.crafting.nei;

import java.awt.Rectangle;
import java.util.Arrays;
import java.util.List;

import nc.NuclearCraft;
import nc.block.NCBlocks;
import nc.crafting.machine.SupercoolerProcessorRecipes;
import nc.crafting.machine.SupercoolerProcessorRecipes.FluidRecipe;
import nc.gui.machine.GuiSupercoolerProcessor;
import nc.item.NCItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;

/** Страница NEI для жидкостных рецептов процессора Supercooler. */
public class SupercoolerProcessorRecipeHandler extends TemplateRecipeHandler {

	public class Pair extends TemplateRecipeHandler.CachedRecipe {
		private final FluidRecipe recipe;
		private final PositionedStack input;
		private final PositionedStack output;

		public Pair(FluidRecipe recipe) {
			super();
			this.recipe = recipe;
			input = new PositionedStack(inputDisplayStack(recipe), 51, 24);
			output = new PositionedStack(outputDisplayStack(recipe), 111, 24);
		}

		@Override
		public List<PositionedStack> getIngredients() {
			return getCycledIngredients(SupercoolerProcessorRecipeHandler.this.cycleticks / 24,
				Arrays.asList(new PositionedStack[] { input }));
		}

		@Override
		public PositionedStack getResult() {
			return output;
		}
	}

	@Override
	public void loadTransferRects() {
		transferRects.add(new RecipeTransferRect(new Rectangle(65, 14, 57, 34), "supercooler", new Object[0]));
	}

	@Override
	public Class<? extends GuiContainer> getGuiClass() {
		return GuiSupercoolerProcessor.class;
	}

	@Override
	public String getRecipeName() {
		return nc.util.NCChat.text("tile.supercoolerProcessorIdle.name");
	}

	@Override
	public void loadCraftingRecipes(String outputId, Object... results) {
		if (outputId.equals("supercooler") && getClass() == SupercoolerProcessorRecipeHandler.class) {
			addAllRecipes();
		} else {
			super.loadCraftingRecipes(outputId, results);
		}
	}

	@Override
	public void loadCraftingRecipes(ItemStack result) {
		if (result == null) return;
		for (FluidRecipe recipe : SupercoolerProcessorRecipes.instance().fluidRecipes()) {
			if (sameType(result, outputDisplayStack(recipe))) arecipes.add(new Pair(recipe));
		}
	}

	@Override
	public void loadUsageRecipes(String inputId, Object... ingredients) {
		if (inputId.equals("supercooler") && getClass() == SupercoolerProcessorRecipeHandler.class) {
			addAllRecipes();
		} else {
			super.loadUsageRecipes(inputId, ingredients);
		}
	}

	@Override
	public void loadUsageRecipes(ItemStack ingredient) {
		if (ingredient == null) return;
		for (FluidRecipe recipe : SupercoolerProcessorRecipes.instance().fluidRecipes()) {
			if (sameType(ingredient, inputDisplayStack(recipe))) arecipes.add(new Pair(recipe));
		}
	}

	@Override
	public String getGuiTexture() {
		return "nc:textures/gui/hastenerNEI.png";
	}

	@Override
	public void drawExtras(int recipeIndex) {
		drawProgressBar(65, 32, 3, 174, 70, 38, 40, 0);
		Pair recipe = (Pair) arecipes.get(recipeIndex);
		String inputAmount = recipe.recipe.input().amount + " mB";
		FluidStack outputFluid = recipe.recipe.fluidOutput();
		String outputAmount = outputFluid == null
			? "x" + recipe.recipe.itemOutput().stackSize
			: outputFluid.amount + " mB";
		FontRenderer fontRenderer = Minecraft.getMinecraft().fontRenderer;
		fontRenderer.drawString(inputAmount, 59 - fontRenderer.getStringWidth(inputAmount) / 2, 56, 4210752);
		fontRenderer.drawString(outputAmount, 119 - fontRenderer.getStringWidth(outputAmount) / 2, 56, 4210752);
	}

	private void addAllRecipes() {
		for (FluidRecipe recipe : SupercoolerProcessorRecipes.instance().fluidRecipes()) {
			arecipes.add(new Pair(recipe));
		}
	}

	/** NEI 1.7 displays ItemStacks, so use a representative fluid block/bucket. */
	private static ItemStack inputDisplayStack(FluidRecipe recipe) {
		FluidStack input = recipe.input();
		if (input.getFluid() == FluidRegistry.getFluid("water")) return new ItemStack(Items.water_bucket);
		if (input.getFluid() == NuclearCraft.helium && NCBlocks.blockHeliumGas != null) {
			return new ItemStack(NCBlocks.blockHeliumGas);
		}
		if (input.getFluid() == NuclearCraft.nitrogen && NCBlocks.blockNitrogen != null) {
			return new ItemStack(NCBlocks.blockNitrogen);
		}
		return new ItemStack(Items.bucket);
	}

	private static ItemStack outputDisplayStack(FluidRecipe recipe) {
		ItemStack itemOutput = recipe.itemOutput();
		if (itemOutput != null) return itemOutput;
		FluidStack output = recipe.fluidOutput();
		if (output == null) return new ItemStack(Items.bucket);
		if (output.getFluid() == NuclearCraft.liquidHelium && NCItems.bucketLiquidHelium != null) {
			return new ItemStack(NCItems.bucketLiquidHelium);
		}
		if (output.getFluid() == NuclearCraft.liquidNitrogen) {
			if (NCItems.bucketLiquidNitrogen != null) return new ItemStack(NCItems.bucketLiquidNitrogen);
			if (NCBlocks.blockLiquidNitrogen != null) return new ItemStack(NCBlocks.blockLiquidNitrogen);
		}
		if (output.getFluid() == FluidRegistry.getFluid("ice")) return new ItemStack(Blocks.ice);
		return new ItemStack(Items.bucket);
	}

	private static boolean sameType(ItemStack first, ItemStack second) {
		return first != null && second != null && first.getItem() == second.getItem()
			&& first.getItemDamage() == second.getItemDamage();
	}
}
