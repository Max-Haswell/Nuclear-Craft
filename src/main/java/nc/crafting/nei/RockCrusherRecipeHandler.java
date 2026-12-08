package nc.crafting.nei;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import nc.crafting.machine.RockCrusherRecipes;
import nc.crafting.recipe.MachineRecipe;
import nc.gui.machine.GuiRockCrusher;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.ItemStack;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;

/**
 * Страница NEI для дробилки камня.
 *
 * Рецепты в наборе хранятся парами «обычный крафт + шансовые побочные
 * продукты». NEI не умеет показывать шанс, поэтому на странице видны все
 * возможные результаты, а основной продукт стоит первым слотом.
 */
public class RockCrusherRecipeHandler extends TemplateRecipeHandler {
	
	public class CrushingPair extends TemplateRecipeHandler.CachedRecipe {
		PositionedStack input;
		PositionedStack result;
		PositionedStack bonus1;
		PositionedStack bonus2;
		
		public CrushingPair(Object input, List<ItemStack> results) {
			super();
			// Позиции совпадают со слотами окна: вход слева, до четырёх выходов справа.
			this.input = new PositionedStack(input, 36, 24);
			this.result = new PositionedStack(results.get(0), 125, 14);
			this.bonus1 = results.size() > 1 ? new PositionedStack(results.get(1), 145, 14) : null;
			this.bonus2 = results.size() > 2 ? new PositionedStack(results.get(2), 125, 34) : null;
		}
		
		public List<PositionedStack> getIngredients() {
			return getCycledIngredients(RockCrusherRecipeHandler.this.cycleticks / 24,
				Arrays.asList(new PositionedStack[] { this.input }));
		}
		
		public PositionedStack getResult() {
			return this.result;
		}
		
		public List<PositionedStack> getOtherStacks() {
			List<PositionedStack> other = new ArrayList<PositionedStack>();
			if (bonus1 != null) other.add(bonus1);
			if (bonus2 != null) other.add(bonus2);
			return other;
		}
	}
	
	public void loadTransferRects() {
		transferRects.add(new RecipeTransferRect(new Rectangle(65, 14, 57, 34), "rockCrushing", new Object[0]));
	}
	
	public Class<? extends GuiContainer> getGuiClass() {
		return GuiRockCrusher.class;
	}
	
	public String getRecipeName() {
		return nc.util.NCChat.text("tile.rockCrusherIdle.name");
	}
	
	public void loadCraftingRecipes(String outputId, Object... results) {
		if (outputId.equals("rockCrushing") && getClass() == RockCrusherRecipeHandler.class) {
			List<MachineRecipe> list = RockCrusherRecipes.instance().recipes();
			for (int i = 0; i < list.size(); i++) {
				MachineRecipe recipe = list.get(i);
				if (recipe.outputs().isEmpty() || recipe.inputs().isEmpty()) continue;
				List<ItemStack> outs = new ArrayList<ItemStack>();
				for (int j = 0; j < recipe.outputs().size(); j++) {
					ItemStack stack = recipe.outputs().get(j).stack();
					if (stack != null) outs.add(stack);
				}
				if (outs.isEmpty()) continue;
				arecipes.add(new CrushingPair(recipe.inputs().get(0).variants(), outs));
			}
		} else {
			super.loadCraftingRecipes(outputId, results);
		}
	}
	
	public void loadCraftingRecipes(ItemStack result) {
		Map<Object[], Object[]> recipes = RockCrusherRecipes.instance().getRecipes();
		for (Map.Entry<Object[], Object[]> recipe : recipes.entrySet()) {
			if (RockCrusherRecipes.instance().containsStack(result, recipe.getValue(), false) == -1) continue;
			List<ItemStack> outs = new ArrayList<ItemStack>();
			for (int i = 0; i < recipe.getValue().length; i++) {
				if (recipe.getValue()[i] instanceof ItemStack) outs.add((ItemStack) recipe.getValue()[i]);
			}
			if (outs.isEmpty()) continue;
			arecipes.add(new CrushingPair(recipe.getKey()[0], outs));
		}
	}
	
	public void loadUsageRecipes(String inputId, Object... ingredients) {
		if (inputId.equals("rockCrushing") && getClass() == RockCrusherRecipeHandler.class) {
			loadCraftingRecipes("rockCrushing", new Object[0]);
		} else {
			super.loadUsageRecipes(inputId, ingredients);
		}
	}
	
	public void loadUsageRecipes(ItemStack ingredient) {
		Map<Object[], Object[]> recipes = RockCrusherRecipes.instance().getRecipes();
		for (Map.Entry<Object[], Object[]> recipe : recipes.entrySet()) {
			if (RockCrusherRecipes.instance().containsStack(ingredient, recipe.getKey(), false) == -1) continue;
			List<ItemStack> outs = new ArrayList<ItemStack>();
			for (int i = 0; i < recipe.getValue().length; i++) {
				if (recipe.getValue()[i] instanceof ItemStack) outs.add((ItemStack) recipe.getValue()[i]);
			}
			if (outs.isEmpty()) continue;
			arecipes.add(new CrushingPair(recipe.getKey()[0], outs));
		}
	}
	
	public String getGuiTexture() {
		return "nc:textures/gui/recyclerNEI.png";
	}
	
	public void drawExtras(int recipe) {
		drawProgressBar(3, 15, 176, 3, 16, 82, 240, 7); // энергия
		drawProgressBar(59, 32, 3, 174, 70, 38, 40, 0);
	}
}
