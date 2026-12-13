package nc.crafting.nei;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import nc.crafting.machine.ChemicalReactorRecipes;
import nc.crafting.recipe.FluidProcessRecipe;
import nc.gui.machine.GuiChemicalReactor;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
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
				if (in[i] != null) inputs[i] = new PositionedStack(in[i], 41 + i * 20, 43);
			}
			outputs = new PositionedStack[out.length];
			int[][] pos = { { 130, 33 }, { 150, 33 }, { 130, 53 }, { 150, 53 } };
			for (int i = 0; i < out.length && i < pos.length; i++) {
				if (out[i] != null) outputs[i] = new PositionedStack(out[i], pos[i][0], pos[i][1]);
			}
		}

		public Pair(FluidProcessRecipe recipe) {
			super();
			FluidStack[] in = recipe.inputs();
			inputs = new PositionedStack[in.length];
			for (int i = 0; i < in.length; i++) {
				ItemStack stack = FluidNEIHelper.displayStack(in[i]);
				if (stack != null) inputs[i] = new PositionedStack(stack, 41 + i * 20, 43);
			}
			FluidStack[] out = recipe.outputs();
			outputs = new PositionedStack[out.length];
			int[][] pos = { { 130, 33 }, { 150, 33 }, { 130, 53 }, { 150, 53 } };
			for (int i = 0; i < out.length; i++) {
				ItemStack stack = FluidNEIHelper.displayStack(out[i]);
				if (stack != null) outputs[i] = new PositionedStack(stack, pos[i][0], pos[i][1]);
			}
		}
		
		public List<PositionedStack> getIngredients() {
			List<PositionedStack> ingredients = new ArrayList<PositionedStack>();
			for (PositionedStack input : inputs) if (input != null) ingredients.add(input);
			return getCycledIngredients(ChemicalReactorRecipeHandler.this.cycleticks / 24, ingredients);
		}
		
		public PositionedStack getResult() {
			for (PositionedStack output : outputs) if (output != null) return output;
			return null;
		}
		
		public List<PositionedStack> getOtherStacks() {
			List<PositionedStack> list = new ArrayList<PositionedStack>();
			PositionedStack result = getResult();
			boolean skippedResult = false;
			for (PositionedStack output : outputs) {
				if (output == null) continue;
				if (!skippedResult && output == result) skippedResult = true;
				else list.add(output);
			}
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
			for (FluidProcessRecipe recipe : ChemicalReactorRecipes.instance().fluidRecipes()) {
				this.arecipes.add(new Pair(recipe));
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
		for (FluidProcessRecipe recipe : ChemicalReactorRecipes.instance().fluidRecipes()) {
			for (FluidStack output : recipe.outputs()) {
				if (FluidNEIHelper.matches(result, output)) {
					this.arecipes.add(new Pair(recipe));
					break;
				}
			}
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
		for (FluidProcessRecipe recipe : ChemicalReactorRecipes.instance().fluidRecipes()) {
			for (FluidStack input : recipe.inputs()) {
				if (FluidNEIHelper.matches(ingredient, input)) {
					this.arecipes.add(new Pair(recipe));
					break;
				}
			}
		}
	}
	
	public String getGuiTexture() {
		return "nc:textures/gui/electrolyserNEI.png";
	}
	
	public void drawExtras(int recipe) {
		drawProgressBar(65, 32, 3, 174, 70, 38, 40, 0);
	}
}
