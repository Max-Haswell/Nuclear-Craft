package nc.crafting.nei;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import nc.crafting.machine.ElectrolyserRecipes;
import nc.crafting.recipe.FluidProcessRecipe;
import nc.gui.machine.GuiElectrolyser;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;

public class ElectrolyserRecipeHandler extends TemplateRecipeHandler {
	public class SmeltingPair extends TemplateRecipeHandler.CachedRecipe {
		PositionedStack input;
		PositionedStack result;
		PositionedStack result2;
		PositionedStack result3;
		PositionedStack result4;

		public SmeltingPair(Object input, Object result, Object result2, Object result3, Object result4) {
			super();
			this.input = input == null ? null : new PositionedStack(input, 36, 24);
			this.result = result == null ? null : new PositionedStack(result, 125, 14);
			this.result2 = result2 == null ? null : new PositionedStack(result2, 145, 14);
			this.result3 = result3 == null ? null : new PositionedStack(result3, 125, 34);
			this.result4 = result4 == null ? null : new PositionedStack(result4, 145, 34);
		}

		public SmeltingPair(FluidProcessRecipe recipe) {
			super();
			FluidStack[] inputs = recipe.inputs();
			FluidStack[] outputs = recipe.outputs();
			input = inputs.length == 0 ? null : FluidNEIHelper.positionedStack(inputs[0], 36, 24);
			result = outputs.length < 1 ? null : FluidNEIHelper.positionedStack(outputs[0], 125, 14);
			result2 = outputs.length < 2 ? null : FluidNEIHelper.positionedStack(outputs[1], 145, 14);
			result3 = outputs.length < 3 ? null : FluidNEIHelper.positionedStack(outputs[2], 125, 34);
			result4 = outputs.length < 4 ? null : FluidNEIHelper.positionedStack(outputs[3], 145, 34);
		}

		public List<PositionedStack> getIngredients() {
			if (input == null) return Collections.emptyList();
			return getCycledIngredients(
					ElectrolyserRecipeHandler.this.cycleticks / 24,
					Arrays.asList(new PositionedStack[] { this.input }));
		}

		public PositionedStack getResult() {
			if (result != null) return result;
			if (result2 != null) return result2;
			if (result3 != null) return result3;
			return result4;
		}

		public List<PositionedStack> getOtherStacks() {
			ArrayList<PositionedStack> stacks = new ArrayList<PositionedStack>();
			PositionedStack mainResult = getResult();
			PositionedStack[] products = {result, result2, result3, result4};
			boolean skippedMain = false;
			for (PositionedStack product : products) {
				if (product == null) continue;
				if (!skippedMain && product == mainResult) skippedMain = true;
				else stacks.add(product);
			}
			return stacks;
		}

        public PositionedStack getOtherStack() {
            return this.result2;
        }
        
        public PositionedStack getOtherStack2() {
            return this.result3;
        }
        
        public PositionedStack getOtherStack3() {
            return this.result4;
        }
	}

	public void loadTransferRects() {
		this.transferRects.add(new TemplateRecipeHandler.RecipeTransferRect(new Rectangle(65, 14, 57, 34), "electrolysing", new Object[0]));
	}

	public Class<? extends GuiContainer> getGuiClass() {
		return GuiElectrolyser.class;
	}

	public String getRecipeName() {
		return nc.util.NCChat.text("tile.electrolyserIdle.name");
	}

	public void loadCraftingRecipes(String outputId, Object... results) {
		if ((outputId.equals("electrolysing"))	&& (getClass() == ElectrolyserRecipeHandler.class)) {
			Map<Object[], Object[]> recipes = ElectrolyserRecipes.instance().getRecipes();
			for (Map.Entry<Object[], Object[]> recipe : recipes.entrySet()) {
				this.arecipes.add(new SmeltingPair(recipe.getKey()[0], recipe.getValue()[0], recipe.getValue()[1], recipe.getValue()[2], recipe.getValue()[3]));
			}
			for (FluidProcessRecipe recipe : ElectrolyserRecipes.instance().fluidRecipes()) {
				this.arecipes.add(new SmeltingPair(recipe));
			}
		} else {
			super.loadCraftingRecipes(outputId, results);
		}
	}

	public void loadCraftingRecipes(ItemStack result) {
		Map<Object[], Object[]> recipes = ElectrolyserRecipes.instance().getRecipes();
		for (Map.Entry<Object[], Object[]> recipe : recipes.entrySet()) {
			int pos = ElectrolyserRecipes.instance().containsStack(result, recipe.getValue(), false);
			if (pos!=-1) {
				this.arecipes.add(new SmeltingPair(recipe.getKey()[0], recipe.getValue()[0], recipe.getValue()[1], recipe.getValue()[2], recipe.getValue()[3]));
			}
		}
		for (FluidProcessRecipe recipe : ElectrolyserRecipes.instance().fluidRecipes()) {
			for (FluidStack output : recipe.outputs()) {
				if (FluidNEIHelper.matches(result, output)) {
					this.arecipes.add(new SmeltingPair(recipe));
					break;
				}
			}
		}
	}

	public void loadUsageRecipes(String inputId, Object... ingredients) {
		if ((inputId.equals("electrolysing"))&& (getClass() == ElectrolyserRecipeHandler.class)) {
			loadCraftingRecipes("electrolysing", new Object[0]);
		} else {
			super.loadUsageRecipes(inputId, ingredients);
		}
	}

	public void loadUsageRecipes(ItemStack ingredient) {
		Map<Object[], Object[]> recipes = ElectrolyserRecipes.instance().getRecipes();
		for (Map.Entry<Object[], Object[]> recipe : recipes.entrySet()) {
			int pos = ElectrolyserRecipes.instance().containsStack(ingredient, recipe.getKey(), false);
			if (pos!=-1) {
				this.arecipes.add(new SmeltingPair(recipe.getKey()[0], recipe.getValue()[0], recipe.getValue()[1], recipe.getValue()[2], recipe.getValue()[3]));
			}
		}
		for (FluidProcessRecipe recipe : ElectrolyserRecipes.instance().fluidRecipes()) {
			for (FluidStack input : recipe.inputs()) {
				if (FluidNEIHelper.matches(ingredient, input)) {
					this.arecipes.add(new SmeltingPair(recipe));
					break;
				}
			}
		}
	}

	public String getGuiTexture() {
		return "nc:textures/gui/electrolyserNEI.png";
	}

	public void drawExtras(int recipe) {
		drawProgressBar(3, 15, 176, 31, 16, 34, 240, 7); //energy
		drawProgressBar(54, 13, 176, 65, 71, 38, 40, 0);
	}
}