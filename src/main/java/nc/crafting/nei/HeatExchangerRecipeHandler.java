package nc.crafting.nei;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import nc.block.NCBlocks;
import nc.crafting.multiblock.ThermalCycleRecipes;
import nc.crafting.recipe.FluidProcessRecipe;
import nc.gui.multiblock.GuiHeatExchanger;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;

/** NEI information for the heat exchanger's casing and fluid conversions. */
public class HeatExchangerRecipeHandler extends TemplateRecipeHandler {

	public class ExchangerPair extends TemplateRecipeHandler.CachedRecipe {
		PositionedStack input;
		PositionedStack result;

		public ExchangerPair(Object input, Object result) {
			super();
			this.input = new PositionedStack(input, 40, 26);
			this.result = new PositionedStack(result, 106, 26);
		}

		public List<PositionedStack> getIngredients() {
			return getCycledIngredients(cycleticks / 24, Arrays.asList(new PositionedStack[] {input}));
		}

		public PositionedStack getResult() { return result; }
	}

	public class FluidPair extends TemplateRecipeHandler.CachedRecipe {
		private final PositionedStack input;
		private final PositionedStack result;

		public FluidPair(FluidProcessRecipe recipe) {
			super();
			FluidStack[] inputs = recipe.inputs();
			FluidStack[] outputs = recipe.outputs();
			input = inputs.length == 0 ? null : FluidNEIHelper.positionedStack(inputs[0], 40, 26);
			result = outputs.length == 0 ? null : FluidNEIHelper.positionedStack(outputs[0], 106, 26);
		}

		public List<PositionedStack> getIngredients() {
			if (input == null) return new ArrayList<PositionedStack>();
			return getCycledIngredients(cycleticks / 24, Arrays.asList(new PositionedStack[] {input}));
		}

		public PositionedStack getResult() { return result; }
	}

	public void loadTransferRects() {
		transferRects.add(new RecipeTransferRect(new Rectangle(70, 25, 24, 18), "heatExchanger", new Object[0]));
	}

	public Class<? extends GuiContainer> getGuiClass() { return GuiHeatExchanger.class; }

	public String getRecipeName() { return nc.util.NCChat.text("tile.heatExchangerIdle.name"); }

	public String getGuiTexture() { return "nc:textures/gui/heatExchangerNEI.png"; }

	public void loadCraftingRecipes(String outputId, Object... results) {
		if (outputId.equals("heatExchanger") && getClass() == HeatExchangerRecipeHandler.class) {
			addStructureRecipes();
			addFluidRecipes();
		} else {
			super.loadCraftingRecipes(outputId, results);
		}
	}

	public void loadCraftingRecipes(ItemStack result) {
		if (result == null) return;
		if (result.getItem() == net.minecraft.item.Item.getItemFromBlock(NCBlocks.heatExchangerIdle)) {
			addStructureRecipes();
		}
		for (FluidProcessRecipe recipe : ThermalCycleRecipes.heatExchangerRecipes()) {
			for (FluidStack output : recipe.outputs()) {
				if (FluidNEIHelper.matches(result, output)) {
					arecipes.add(new FluidPair(recipe));
					break;
				}
			}
		}
	}

	public void loadUsageRecipes(String inputId, Object... ingredients) {
		if (inputId.equals("heatExchanger") && getClass() == HeatExchangerRecipeHandler.class) {
			addStructureRecipes();
			addFluidRecipes();
		} else {
			super.loadUsageRecipes(inputId, ingredients);
		}
	}

	public void loadUsageRecipes(ItemStack ingredient) {
		if (ingredient == null) return;
		if (ingredient.getItem() == net.minecraft.item.Item.getItemFromBlock(NCBlocks.reactorBlock)) {
			addStructureRecipes();
		}
		for (FluidProcessRecipe recipe : ThermalCycleRecipes.heatExchangerRecipes()) {
			for (FluidStack input : recipe.inputs()) {
				if (FluidNEIHelper.matches(ingredient, input)) {
					arecipes.add(new FluidPair(recipe));
					break;
				}
			}
		}
	}

	private void addStructureRecipes() {
		arecipes.add(new ExchangerPair(new ItemStack(NCBlocks.reactorBlock, 48),
			new ItemStack(NCBlocks.heatExchangerIdle)));
		arecipes.add(new ExchangerPair(new ItemStack(NCBlocks.reactorBlock, 8),
			new ItemStack(NCBlocks.reactorBlock, 1)));
	}

	private void addFluidRecipes() {
		for (FluidProcessRecipe recipe : ThermalCycleRecipes.heatExchangerRecipes()) {
			arecipes.add(new FluidPair(recipe));
		}
	}
}
