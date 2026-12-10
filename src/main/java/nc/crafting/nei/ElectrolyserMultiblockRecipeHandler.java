package nc.crafting.nei;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import nc.crafting.multiblock.ElectrolyserMultiblockRecipes;
import nc.gui.multiblock.GuiElectrolyserMulti;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.ItemStack;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;

/** Рецепты мультиблок-дистиллера в NEI: один вход, четыре выхода. */
public class ElectrolyserMultiblockRecipeHandler extends TemplateRecipeHandler {

	public class SmeltingPair extends TemplateRecipeHandler.CachedRecipe {
		PositionedStack input;
		PositionedStack result;
		PositionedStack result2;
		PositionedStack result3;
		PositionedStack result4;

		public SmeltingPair(Object input, Object result, Object result2, Object result3, Object result4) {
			super();
			this.input = new PositionedStack(input, 36, 24);
			this.result = new PositionedStack(result, 125, 14);
			this.result2 = new PositionedStack(result2, 145, 14);
			this.result3 = new PositionedStack(result3, 125, 34);
			this.result4 = new PositionedStack(result4, 145, 34);
		}

		public List<PositionedStack> getIngredients() {
			return getCycledIngredients(ElectrolyserMultiblockRecipeHandler.this.cycleticks / 24,
				Arrays.asList(new PositionedStack[] { this.input }));
		}

		public PositionedStack getResult() {
			return this.result;
		}

		public List<PositionedStack> getOtherStacks() {
			ArrayList<PositionedStack> stacks = new ArrayList<PositionedStack>();
			if (this.result2 != null) stacks.add(this.result2);
			if (this.result3 != null) stacks.add(this.result3);
			if (this.result4 != null) stacks.add(this.result4);
			return stacks;
		}
	}

	public void loadTransferRects() {
		this.transferRects.add(new TemplateRecipeHandler.RecipeTransferRect(new Rectangle(65, 14, 57, 34), "electrolysingMultiblock", new Object[0]));
	}

	public Class<? extends GuiContainer> getGuiClass() {
		return GuiElectrolyserMulti.class;
	}

	public String getRecipeName() {
		return nc.util.NCChat.text("tile.electrolyserControllerIdle.name");
	}

	public void loadCraftingRecipes(String outputId, Object... results) {
		if (outputId.equals("electrolysingMultiblock") && getClass() == ElectrolyserMultiblockRecipeHandler.class) {
			Map<Object[], Object[]> recipes = ElectrolyserMultiblockRecipes.instance().getRecipes();
			for (Map.Entry<Object[], Object[]> recipe : recipes.entrySet()) {
				this.arecipes.add(new SmeltingPair(recipe.getKey()[0], recipe.getValue()[0], recipe.getValue()[1], recipe.getValue()[2], recipe.getValue()[3]));
			}
		} else {
			super.loadCraftingRecipes(outputId, results);
		}
	}

	public void loadCraftingRecipes(ItemStack result) {
		Map<Object[], Object[]> recipes = ElectrolyserMultiblockRecipes.instance().getRecipes();
		for (Map.Entry<Object[], Object[]> recipe : recipes.entrySet()) {
			if (ElectrolyserMultiblockRecipes.instance().containsStack(result, recipe.getValue(), false) != -1) {
				this.arecipes.add(new SmeltingPair(recipe.getKey()[0], recipe.getValue()[0], recipe.getValue()[1], recipe.getValue()[2], recipe.getValue()[3]));
			}
		}
	}

	public void loadUsageRecipes(String inputId, Object... ingredients) {
		if (inputId.equals("electrolysingMultiblock") && getClass() == ElectrolyserMultiblockRecipeHandler.class) {
			loadCraftingRecipes("electrolysingMultiblock", new Object[0]);
		} else {
			super.loadUsageRecipes(inputId, ingredients);
		}
	}

	public void loadUsageRecipes(ItemStack ingredient) {
		Map<Object[], Object[]> recipes = ElectrolyserMultiblockRecipes.instance().getRecipes();
		for (Map.Entry<Object[], Object[]> recipe : recipes.entrySet()) {
			if (ElectrolyserMultiblockRecipes.instance().containsStack(ingredient, recipe.getKey(), false) != -1) {
				this.arecipes.add(new SmeltingPair(recipe.getKey()[0], recipe.getValue()[0], recipe.getValue()[1], recipe.getValue()[2], recipe.getValue()[3]));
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
