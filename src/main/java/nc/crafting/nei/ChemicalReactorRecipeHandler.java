package nc.crafting.nei;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import nc.crafting.machine.ChemicalReactorRecipes;
import nc.gui.machine.GuiChemicalReactor;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.ItemStack;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;

/** Страница NEI для процессора chemicalReactor. */
public class ChemicalReactorRecipeHandler extends TemplateRecipeHandler {
	
	public class Pair extends TemplateRecipeHandler.CachedRecipe {
		PositionedStack[] inputs;
		PositionedStack[] outputs;
		
		public Pair(Object[] in, Object[] out) {
			super();
			inputs = new PositionedStack[in.length];
			for (int i = 0; i < in.length; i++) {
				inputs[i] = new PositionedStack(in[i], 41 + i * 20, 43);
			}
			outputs = new PositionedStack[out.length];
			int[][] pos = { { 130, 33 }, { 150, 33 }, { 130, 53 }, { 150, 53 } };
			for (int i = 0; i < out.length; i++) {
				outputs[i] = new PositionedStack(out[i], pos[i][0], pos[i][1]);
			}
		}
		
		public List<PositionedStack> getIngredients() {
			return getCycledIngredients(ChemicalReactorRecipeHandler.this.cycleticks / 24, Arrays.asList(inputs));
		}
		
		public PositionedStack getResult() {
			return outputs[0];
		}
		
		public List<PositionedStack> getOtherStacks() {
			List<PositionedStack> list = new ArrayList<PositionedStack>();
			for (int i = 1; i < outputs.length; i++) list.add(outputs[i]);
			return list;
		}
	}
	
	public void loadTransferRects() {
		transferRects.add(new RecipeTransferRect(new Rectangle(65, 14, 57, 34), "chemicalReactor", new Object[0]));
	}
	
	public Class<? extends GuiContainer> getGuiClass() {
		return GuiChemicalReactor.class;
	}
	
	public String getRecipeName() {
		return nc.util.NCChat.text("tile.chemicalReactorIdle.name");
	}
	
	public void loadCraftingRecipes(String outputId, Object... results) {
		if (outputId.equals("chemicalReactor") && getClass() == ChemicalReactorRecipeHandler.class) {
			Map<Object[], Object[]> recipes = ChemicalReactorRecipes.instance().getRecipes();
			for (Map.Entry<Object[], Object[]> recipe : recipes.entrySet()) {
				this.arecipes.add(new Pair(recipe.getKey(), recipe.getValue()));
			}
		} else {
			super.loadCraftingRecipes(outputId, results);
		}
	}
	
	public void loadCraftingRecipes(ItemStack result) {
		Map<Object[], Object[]> recipes = ChemicalReactorRecipes.instance().getRecipes();
		for (Map.Entry<Object[], Object[]> recipe : recipes.entrySet()) {
			if (ChemicalReactorRecipes.instance().containsStack(result, recipe.getValue(), false) == -1) continue;
			this.arecipes.add(new Pair(recipe.getKey(), recipe.getValue()));
		}
	}
	
	public void loadUsageRecipes(String inputId, Object... ingredients) {
		if (inputId.equals("chemicalReactor") && getClass() == ChemicalReactorRecipeHandler.class) {
			loadCraftingRecipes("chemicalReactor", new Object[0]);
		} else {
			super.loadUsageRecipes(inputId, ingredients);
		}
	}
	
	public void loadUsageRecipes(ItemStack ingredient) {
		Map<Object[], Object[]> recipes = ChemicalReactorRecipes.instance().getRecipes();
		for (Map.Entry<Object[], Object[]> recipe : recipes.entrySet()) {
			if (ChemicalReactorRecipes.instance().containsStack(ingredient, recipe.getKey(), false) == -1) continue;
			this.arecipes.add(new Pair(recipe.getKey(), recipe.getValue()));
		}
	}
	
	public String getGuiTexture() {
		return "nc:textures/gui/electrolyserNEI.png";
	}
	
	public void drawExtras(int recipe) {
		drawProgressBar(65, 32, 3, 174, 70, 38, 40, 0);
	}
}
