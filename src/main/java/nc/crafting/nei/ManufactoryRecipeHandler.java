package nc.crafting.nei;

import java.awt.Rectangle;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import nc.crafting.machine.ManufactoryRecipes;
import nc.gui.machine.GuiManufactory;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.ItemStack;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;

/** Страница NEI для мануфактуры: один вход, один выход. */
public class ManufactoryRecipeHandler extends TemplateRecipeHandler {
	
	public class ManufacturePair extends TemplateRecipeHandler.CachedRecipe {
		PositionedStack input;
		PositionedStack result;
		
		public ManufacturePair(Object input, Object result) {
			super();
			this.input = new PositionedStack(input, 56, 35);
			this.result = new PositionedStack(result, 116, 35);
		}
		
		public List<PositionedStack> getIngredients() {
			return getCycledIngredients(ManufactoryRecipeHandler.this.cycleticks / 24,
				Arrays.asList(new PositionedStack[] { this.input }));
		}
		
		public PositionedStack getResult() {
			return this.result;
		}
	}
	
	public void loadTransferRects() {
		transferRects.add(new RecipeTransferRect(new Rectangle(76, 30, 30, 24), "manufacturing", new Object[0]));
	}
	
	public Class<? extends GuiContainer> getGuiClass() {
		return GuiManufactory.class;
	}
	
	public String getRecipeName() {
		return nc.util.NCChat.text("tile.manufactoryIdle.name");
	}
	
	public void loadCraftingRecipes(String outputId, Object... results) {
		if (outputId.equals("manufacturing") && getClass() == ManufactoryRecipeHandler.class) {
			Map<Object[], Object[]> recipes = ManufactoryRecipes.instance().getRecipes();
			for (Map.Entry<Object[], Object[]> recipe : recipes.entrySet()) {
				this.arecipes.add(new ManufacturePair(recipe.getKey()[0], recipe.getValue()[0]));
			}
		} else {
			super.loadCraftingRecipes(outputId, results);
		}
	}
	
	public void loadCraftingRecipes(ItemStack result) {
		Map<Object[], Object[]> recipes = ManufactoryRecipes.instance().getRecipes();
		for (Map.Entry<Object[], Object[]> recipe : recipes.entrySet()) {
			if (ManufactoryRecipes.instance().containsStack(result, recipe.getValue(), false) == -1) continue;
			this.arecipes.add(new ManufacturePair(recipe.getKey()[0], recipe.getValue()[0]));
		}
	}
	
	public void loadUsageRecipes(String inputId, Object... ingredients) {
		if (inputId.equals("manufacturing") && getClass() == ManufactoryRecipeHandler.class) {
			loadCraftingRecipes("manufacturing", new Object[0]);
		} else {
			super.loadUsageRecipes(inputId, ingredients);
		}
	}
	
	public void loadUsageRecipes(ItemStack ingredient) {
		Map<Object[], Object[]> recipes = ManufactoryRecipes.instance().getRecipes();
		for (Map.Entry<Object[], Object[]> recipe : recipes.entrySet()) {
			if (ManufactoryRecipes.instance().containsStack(ingredient, recipe.getKey(), false) == -1) continue;
			this.arecipes.add(new ManufacturePair(recipe.getKey()[0], recipe.getValue()[0]));
		}
	}
	
	public String getGuiTexture() {
		return "nc:textures/gui/hastener.png";
	}
	
	public void drawExtras(int recipe) {
		drawProgressBar(79, 34, 176, 14, 24, 16, 40, 0);
	}
}
