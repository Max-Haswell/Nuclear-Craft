package nc.crafting.nei;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import nc.crafting.multiblock.DistillerRecipes;
import nc.gui.multiblock.GuiDistiller;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.ItemStack;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;

/** Рецепты мультиблок-дистиллера в NEI: один вход, три выхода. */
public class DistillerMultiblockRecipeHandler extends TemplateRecipeHandler {

	public class SmeltingPair extends TemplateRecipeHandler.CachedRecipe {
		PositionedStack input;
		PositionedStack result;
		PositionedStack result2;
		PositionedStack result3;

		public SmeltingPair(Object input, Object result, Object result2, Object result3) {
			super();
			this.input = new PositionedStack(input, 36, 24);
			this.result = new PositionedStack(result, 125, 14);
			this.result2 = new PositionedStack(result2, 145, 14);
			this.result3 = new PositionedStack(result3, 125, 34);
		}

		public List<PositionedStack> getIngredients() {
			return getCycledIngredients(DistillerMultiblockRecipeHandler.this.cycleticks / 24,
				Arrays.asList(new PositionedStack[] { this.input }));
		}

		public PositionedStack getResult() {
			return this.result;
		}

		public List<PositionedStack> getOtherStacks() {
			ArrayList<PositionedStack> stacks = new ArrayList<PositionedStack>();
			if (this.result2 != null) stacks.add(this.result2);
			if (this.result3 != null) stacks.add(this.result3);
			return stacks;
		}
	}

	public void loadTransferRects() {
		this.transferRects.add(new TemplateRecipeHandler.RecipeTransferRect(new Rectangle(65, 14, 57, 34), "distilling", new Object[0]));
	}

	public Class<? extends GuiContainer> getGuiClass() {
		return GuiDistiller.class;
	}

	public String getRecipeName() {
		return nc.util.NCChat.text("tile.distillerControllerIdle.name");
	}

	public void loadCraftingRecipes(String outputId, Object... results) {
		if (outputId.equals("distilling") && getClass() == DistillerMultiblockRecipeHandler.class) {
			Map<Object[], Object[]> recipes = DistillerRecipes.instance().getRecipes();
			for (Map.Entry<Object[], Object[]> recipe : recipes.entrySet()) {
				this.arecipes.add(new SmeltingPair(recipe.getKey()[0], recipe.getValue()[0], recipe.getValue()[1], recipe.getValue()[2]));
			}
		} else {
			super.loadCraftingRecipes(outputId, results);
		}
	}

	public void loadCraftingRecipes(ItemStack result) {
		Map<Object[], Object[]> recipes = DistillerRecipes.instance().getRecipes();
		for (Map.Entry<Object[], Object[]> recipe : recipes.entrySet()) {
			if (DistillerRecipes.instance().containsStack(result, recipe.getValue(), false) != -1) {
				this.arecipes.add(new SmeltingPair(recipe.getKey()[0], recipe.getValue()[0], recipe.getValue()[1], recipe.getValue()[2]));
			}
		}
	}

	public void loadUsageRecipes(String inputId, Object... ingredients) {
		if (inputId.equals("distilling") && getClass() == DistillerMultiblockRecipeHandler.class) {
			loadCraftingRecipes("distilling", new Object[0]);
		} else {
			super.loadUsageRecipes(inputId, ingredients);
		}
	}

	public void loadUsageRecipes(ItemStack ingredient) {
		Map<Object[], Object[]> recipes = DistillerRecipes.instance().getRecipes();
		for (Map.Entry<Object[], Object[]> recipe : recipes.entrySet()) {
			if (DistillerRecipes.instance().containsStack(ingredient, recipe.getKey(), false) != -1) {
				this.arecipes.add(new SmeltingPair(recipe.getKey()[0], recipe.getValue()[0], recipe.getValue()[1], recipe.getValue()[2]));
			}
		}
	}

	public String getGuiTexture() {
		return "nc:textures/gui/electrolyserNEI.png";
	}

	public void drawExtras(int recipe) {
		drawProgressBar(54, 13, 176, 65, 71, 38, 40, 0);
	}
}
