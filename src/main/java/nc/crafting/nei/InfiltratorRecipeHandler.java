package nc.crafting.nei;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import nc.crafting.multiblock.InfiltratorRecipes;
import nc.gui.multiblock.GuiInfiltrator;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.ItemStack;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;

/** Рецепты мультиблок-инфильтратора в NEI: два входа, два выхода. */
public class InfiltratorRecipeHandler extends TemplateRecipeHandler {

	public class SmeltingPair extends TemplateRecipeHandler.CachedRecipe {
		PositionedStack input;
		PositionedStack input2;
		PositionedStack result;
		PositionedStack result2;

		public SmeltingPair(Object input, Object input2, Object result, Object result2) {
			super();
			this.input = new PositionedStack(input, 46, 15);
			this.input2 = new PositionedStack(input2, 46, 33);
			this.result = new PositionedStack(result, 125, 15);
			this.result2 = new PositionedStack(result2, 125, 33);
		}

		public List<PositionedStack> getIngredients() {
			return getCycledIngredients(InfiltratorRecipeHandler.this.cycleticks / 24,
				Arrays.asList(new PositionedStack[] { this.input, this.input2 }));
		}

		public PositionedStack getResult() {
			return this.result;
		}

		public List<PositionedStack> getOtherStacks() {
			ArrayList<PositionedStack> stacks = new ArrayList<PositionedStack>();
			if (this.result2 != null) stacks.add(this.result2);
			return stacks;
		}
	}

	public void loadTransferRects() {
		this.transferRects.add(new TemplateRecipeHandler.RecipeTransferRect(new Rectangle(66, 12, 51, 34), "infiltrating", new Object[0]));
	}

	public Class<? extends GuiContainer> getGuiClass() {
		return GuiInfiltrator.class;
	}

	public String getRecipeName() {
		return nc.util.NCChat.text("tile.infiltratorControllerIdle.name");
	}

	public void loadCraftingRecipes(String outputId, Object... results) {
		if (outputId.equals("infiltrating") && getClass() == InfiltratorRecipeHandler.class) {
			Map<Object[], Object[]> recipes = InfiltratorRecipes.instance().getRecipes();
			for (Map.Entry<Object[], Object[]> recipe : recipes.entrySet()) {
				this.arecipes.add(new SmeltingPair(recipe.getKey()[0], recipe.getKey()[1],
					recipe.getValue()[0], recipe.getValue()[1]));
			}
		} else {
			super.loadCraftingRecipes(outputId, results);
		}
	}

	public void loadCraftingRecipes(ItemStack result) {
		Map<Object[], Object[]> recipes = InfiltratorRecipes.instance().getRecipes();
		for (Map.Entry<Object[], Object[]> recipe : recipes.entrySet()) {
			if (InfiltratorRecipes.instance().containsStack(result, recipe.getValue(), false) != -1) {
				this.arecipes.add(new SmeltingPair(recipe.getKey()[0], recipe.getKey()[1],
					recipe.getValue()[0], recipe.getValue()[1]));
			}
		}
	}

	public void loadUsageRecipes(String inputId, Object... ingredients) {
		if (inputId.equals("infiltrating") && getClass() == InfiltratorRecipeHandler.class) {
			loadCraftingRecipes("infiltrating", new Object[0]);
		} else {
			super.loadUsageRecipes(inputId, ingredients);
		}
	}

	public void loadUsageRecipes(ItemStack ingredient) {
		Map<Object[], Object[]> recipes = InfiltratorRecipes.instance().getRecipes();
		for (Map.Entry<Object[], Object[]> recipe : recipes.entrySet()) {
			if (InfiltratorRecipes.instance().containsStack(ingredient, recipe.getKey(), false) != -1) {
				this.arecipes.add(new SmeltingPair(recipe.getKey()[0], recipe.getKey()[1],
					recipe.getValue()[0], recipe.getValue()[1]));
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
