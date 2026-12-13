package nc.crafting.nei;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import nc.crafting.multiblock.DistillerRecipes;
import nc.crafting.recipe.FluidProcessRecipe;
import nc.gui.multiblock.GuiDistiller;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;

/** NEI recipes for the legacy item mode and upstream liquid distillation chain. */
public class DistillerMultiblockRecipeHandler extends TemplateRecipeHandler {

	public class SmeltingPair extends TemplateRecipeHandler.CachedRecipe {
		PositionedStack input;
		PositionedStack result;
		PositionedStack result2;
		PositionedStack result3;

		public SmeltingPair(Object input, Object result, Object result2, Object result3) {
			super();
			this.input = input == null ? null : new PositionedStack(input, 36, 24);
			this.result = result == null ? null : new PositionedStack(result, 125, 14);
			this.result2 = result2 == null ? null : new PositionedStack(result2, 145, 14);
			this.result3 = result3 == null ? null : new PositionedStack(result3, 125, 34);
		}

		public List<PositionedStack> getIngredients() {
			if (input == null) return Collections.emptyList();
			return getCycledIngredients(DistillerMultiblockRecipeHandler.this.cycleticks / 24,
				Arrays.asList(new PositionedStack[] {input}));
		}

		public PositionedStack getResult() { return result; }

		public List<PositionedStack> getOtherStacks() {
			ArrayList<PositionedStack> stacks = new ArrayList<PositionedStack>();
			if (result2 != null) stacks.add(result2);
			if (result3 != null) stacks.add(result3);
			return stacks;
		}
	}

	public class FluidPair extends TemplateRecipeHandler.CachedRecipe {
		private final PositionedStack input;
		private final PositionedStack catalyst;
		private final PositionedStack result;
		private final PositionedStack byproduct;

		public FluidPair(FluidProcessRecipe recipe) {
			super();
			FluidStack[] inputs = recipe.inputs();
			FluidStack[] outputs = recipe.outputs();
			input = inputs.length < 1 ? null : FluidNEIHelper.positionedStack(inputs[0], 36, 18);
			catalyst = inputs.length < 2 ? null : FluidNEIHelper.positionedStack(inputs[1], 36, 42);
			result = outputs.length < 1 ? null : FluidNEIHelper.positionedStack(outputs[0], 125, 14);
			byproduct = outputs.length < 2 ? null : FluidNEIHelper.positionedStack(outputs[1], 145, 34);
		}

		public List<PositionedStack> getIngredients() {
			ArrayList<PositionedStack> ingredients = new ArrayList<PositionedStack>();
			if (input != null) ingredients.add(input);
			if (catalyst != null) ingredients.add(catalyst);
			return getCycledIngredients(DistillerMultiblockRecipeHandler.this.cycleticks / 24, ingredients);
		}

		public PositionedStack getResult() { return result; }

		public List<PositionedStack> getOtherStacks() {
			ArrayList<PositionedStack> stacks = new ArrayList<PositionedStack>();
			if (byproduct != null) stacks.add(byproduct);
			return stacks;
		}
	}

	@Override
	public void loadTransferRects() {
		transferRects.add(new TemplateRecipeHandler.RecipeTransferRect(new Rectangle(65, 14, 57, 34), "distilling", new Object[0]));
	}

	@Override
	public Class<? extends GuiContainer> getGuiClass() { return GuiDistiller.class; }

	@Override
	public String getRecipeName() { return nc.util.NCChat.text("tile.distillerControllerIdle.name"); }

	@Override
	public void loadCraftingRecipes(String outputId, Object... results) {
		if (outputId.equals("distilling") && getClass() == DistillerMultiblockRecipeHandler.class) {
			addAllRecipes();
		} else {
			super.loadCraftingRecipes(outputId, results);
		}
	}

	@Override
	public void loadCraftingRecipes(ItemStack result) {
		if (result == null) return;
		Map<Object[], Object[]> recipes = DistillerRecipes.instance().getRecipes();
		for (Map.Entry<Object[], Object[]> recipe : recipes.entrySet()) {
			if (DistillerRecipes.instance().containsStack(result, recipe.getValue(), false) != -1) {
				arecipes.add(itemPair(recipe));
			}
		}
		for (FluidProcessRecipe recipe : DistillerRecipes.instance().fluidRecipes()) {
			for (FluidStack output : recipe.outputs()) {
				if (FluidNEIHelper.matches(result, output)) {
					arecipes.add(new FluidPair(recipe));
					break;
				}
			}
		}
	}

	@Override
	public void loadUsageRecipes(String inputId, Object... ingredients) {
		if (inputId.equals("distilling") && getClass() == DistillerMultiblockRecipeHandler.class) {
			addAllRecipes();
		} else {
			super.loadUsageRecipes(inputId, ingredients);
		}
	}

	@Override
	public void loadUsageRecipes(ItemStack ingredient) {
		if (ingredient == null) return;
		Map<Object[], Object[]> recipes = DistillerRecipes.instance().getRecipes();
		for (Map.Entry<Object[], Object[]> recipe : recipes.entrySet()) {
			if (DistillerRecipes.instance().containsStack(ingredient, recipe.getKey(), false) != -1) {
				arecipes.add(itemPair(recipe));
			}
		}
		for (FluidProcessRecipe recipe : DistillerRecipes.instance().fluidRecipes()) {
			for (FluidStack input : recipe.inputs()) {
				if (FluidNEIHelper.matches(ingredient, input)) {
					arecipes.add(new FluidPair(recipe));
					break;
				}
			}
		}
	}

	@Override
	public String getGuiTexture() { return "nc:textures/gui/electrolyserNEI.png"; }

	@Override
	public void drawExtras(int recipe) {
		drawProgressBar(54, 13, 176, 65, 71, 38, 40, 0);
	}

	private void addAllRecipes() {
		Map<Object[], Object[]> itemRecipes = DistillerRecipes.instance().getRecipes();
		for (Map.Entry<Object[], Object[]> recipe : itemRecipes.entrySet()) arecipes.add(itemPair(recipe));
		for (FluidProcessRecipe recipe : DistillerRecipes.instance().fluidRecipes()) arecipes.add(new FluidPair(recipe));
	}

	private SmeltingPair itemPair(Map.Entry<Object[], Object[]> recipe) {
		return new SmeltingPair(recipe.getKey()[0], recipe.getValue()[0], recipe.getValue()[1], recipe.getValue()[2]);
	}
}
