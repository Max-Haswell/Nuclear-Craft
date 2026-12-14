package nc.crafting.nei;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import nc.crafting.machine.FuelReprocessorRecipes;
import nc.gui.machine.GuiFuelReprocessor;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.ItemStack;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;

/** NEI recipes for spent-fuel reprocessing, including all isotope by-products. */
public class FuelReprocessorRecipeHandler extends TemplateRecipeHandler {

	private static final int[][] OUTPUT_POSITIONS = {
		{116, 17}, {134, 35}, {116, 53}, {152, 35}
	};

	public class ReprocessingPair extends TemplateRecipeHandler.CachedRecipe {
		private final PositionedStack input;
		private final List<PositionedStack> outputs = new ArrayList<PositionedStack>();

		public ReprocessingPair(Object[] inputs, Object[] results) {
			super();
			input = inputs == null || inputs.length == 0 || inputs[0] == null
				? null : new PositionedStack(inputs[0], 44, 35);
			if (results == null) return;
			for (int i = 0; i < results.length && i < OUTPUT_POSITIONS.length; i++) {
				Object result = results[i];
				if (result != null) outputs.add(new PositionedStack(result,
					OUTPUT_POSITIONS[i][0], OUTPUT_POSITIONS[i][1]));
			}
		}

		@Override
		public List<PositionedStack> getIngredients() {
			return input == null ? Collections.<PositionedStack>emptyList()
				: getCycledIngredients(FuelReprocessorRecipeHandler.this.cycleticks / 24,
					Arrays.asList(new PositionedStack[] {input}));
		}

		@Override
		public PositionedStack getResult() {
			return outputs.isEmpty() ? null : outputs.get(0);
		}

		@Override
		public List<PositionedStack> getOtherStacks() {
			return outputs.size() < 2 ? Collections.<PositionedStack>emptyList()
				: new ArrayList<PositionedStack>(outputs.subList(1, outputs.size()));
		}
	}

	@Override
	public void loadTransferRects() {
		transferRects.add(new RecipeTransferRect(new Rectangle(76, 34, 32, 18), "fuelReprocessing", new Object[0]));
	}

	@Override
	public Class<? extends GuiContainer> getGuiClass() {
		return GuiFuelReprocessor.class;
	}

	@Override
	public String getRecipeName() {
		return nc.util.NCChat.text("tile.fuelReprocessorIdle.name");
	}

	@Override
	public void loadCraftingRecipes(String outputId, Object... results) {
		if ("fuelReprocessing".equals(outputId) && getClass() == FuelReprocessorRecipeHandler.class) {
			addAllRecipes();
		} else {
			super.loadCraftingRecipes(outputId, results);
		}
	}

	@Override
	public void loadCraftingRecipes(ItemStack result) {
		if (result == null) return;
		for (Map.Entry<Object[], Object[]> recipe : FuelReprocessorRecipes.instance().getRecipes().entrySet()) {
			if (FuelReprocessorRecipes.instance().containsStack(result, recipe.getValue(), false) != -1) {
				arecipes.add(new ReprocessingPair(recipe.getKey(), recipe.getValue()));
			}
		}
	}

	@Override
	public void loadUsageRecipes(String inputId, Object... ingredients) {
		if ("fuelReprocessing".equals(inputId) && getClass() == FuelReprocessorRecipeHandler.class) {
			addAllRecipes();
		} else {
			super.loadUsageRecipes(inputId, ingredients);
		}
	}

	@Override
	public void loadUsageRecipes(ItemStack ingredient) {
		if (ingredient == null) return;
		for (Map.Entry<Object[], Object[]> recipe : FuelReprocessorRecipes.instance().getRecipes().entrySet()) {
			if (FuelReprocessorRecipes.instance().containsStack(ingredient, recipe.getKey(), false) != -1) {
				arecipes.add(new ReprocessingPair(recipe.getKey(), recipe.getValue()));
			}
		}
	}

	@Override
	public String getGuiTexture() {
		// The four-product layout is shared with the multi-output electrolyser page.
		return "nc:textures/gui/electrolyserNEI.png";
	}

	@Override
	public void drawExtras(int recipe) {
		drawProgressBar(3, 15, 176, 31, 16, 34, 240, 7);
		drawProgressBar(65, 32, 3, 174, 70, 38, 40, 0);
	}

	private void addAllRecipes() {
		for (Map.Entry<Object[], Object[]> recipe : FuelReprocessorRecipes.instance().getRecipes().entrySet()) {
			arecipes.add(new ReprocessingPair(recipe.getKey(), recipe.getValue()));
		}
	}
}
