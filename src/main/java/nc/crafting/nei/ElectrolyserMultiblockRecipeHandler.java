package nc.crafting.nei;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import nc.crafting.multiblock.ElectrolyserMultiblockRecipes;
import nc.crafting.multiblock.ElectrolyserMultiblockRecipes.Electrolyte;
import nc.crafting.multiblock.ElectrolyserMultiblockRecipes.FluidRecipe;
import nc.gui.multiblock.GuiElectrolyserMulti;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;

/** NEI recipes for the legacy item mode and upstream liquid electrolysis. */
public class ElectrolyserMultiblockRecipeHandler extends TemplateRecipeHandler {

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

		public List<PositionedStack> getIngredients() {
			if (input == null) return Collections.emptyList();
			return getCycledIngredients(ElectrolyserMultiblockRecipeHandler.this.cycleticks / 24,
				Arrays.asList(new PositionedStack[] {input}));
		}

		public PositionedStack getResult() { return result; }

		public List<PositionedStack> getOtherStacks() {
			ArrayList<PositionedStack> stacks = new ArrayList<PositionedStack>();
			if (result2 != null) stacks.add(result2);
			if (result3 != null) stacks.add(result3);
			if (result4 != null) stacks.add(result4);
			return stacks;
		}
	}

	public class FluidPair extends TemplateRecipeHandler.CachedRecipe {
		private final FluidRecipe recipe;
		private final PositionedStack input;
		private final List<PositionedStack> electrolyteOptions = new ArrayList<PositionedStack>();
		private final PositionedStack[] products = new PositionedStack[4];

		public FluidPair(FluidRecipe recipe) {
			super();
			this.recipe = recipe;
			input = FluidNEIHelper.positionedStack(recipe.input(), 36, 20);
			List<Electrolyte> electrolytes = ElectrolyserMultiblockRecipes.instance().electrolytes();
			int optionIndex = 0;
			for (int i = 0; i < electrolytes.size() && optionIndex < 2; i++) {
				Electrolyte electrolyte = electrolytes.get(i);
				if (!recipe.electrolyteGroup().equals(electrolyte.group())) continue;
				int x = optionIndex == 0 ? 22 : 52;
				electrolyteOptions.add(FluidNEIHelper.positionedStack(
					new FluidStack(electrolyte.fluid(), 1), x, 43));
				optionIndex++;
			}
			FluidStack[] outputs = recipe.outputs();
			int[][] positions = {{125, 14}, {145, 14}, {125, 34}, {145, 34}};
			for (int i = 0; i < outputs.length && i < positions.length; i++) {
				if (outputs[i] != null) products[i] = FluidNEIHelper.positionedStack(
					outputs[i], positions[i][0], positions[i][1]);
			}
		}

		public List<PositionedStack> getIngredients() {
			ArrayList<PositionedStack> ingredients = new ArrayList<PositionedStack>();
			if (input != null) ingredients.add(input);
			for (int i = 0; i < electrolyteOptions.size(); i++) {
				if (electrolyteOptions.get(i) != null) ingredients.add(electrolyteOptions.get(i));
			}
			return getCycledIngredients(ElectrolyserMultiblockRecipeHandler.this.cycleticks / 24, ingredients);
		}

		public PositionedStack getResult() {
			for (int i = 0; i < products.length; i++) if (products[i] != null) return products[i];
			return null;
		}

		public List<PositionedStack> getOtherStacks() {
			ArrayList<PositionedStack> stacks = new ArrayList<PositionedStack>();
			PositionedStack main = getResult();
			boolean skippedMain = false;
			for (PositionedStack product : products) {
				if (product == null) continue;
				if (!skippedMain && product == main) skippedMain = true;
				else stacks.add(product);
			}
			return stacks;
		}
	}

	@Override
	public void loadTransferRects() {
		transferRects.add(new RecipeTransferRect(new Rectangle(65, 14, 57, 34), "electrolysingMultiblock", new Object[0]));
	}

	@Override
	public Class<? extends GuiContainer> getGuiClass() { return GuiElectrolyserMulti.class; }

	@Override
	public String getRecipeName() { return nc.util.NCChat.text("tile.electrolyserControllerIdle.name"); }

	@Override
	public void loadCraftingRecipes(String outputId, Object... results) {
		if (outputId.equals("electrolysingMultiblock") && getClass() == ElectrolyserMultiblockRecipeHandler.class) {
			addAllRecipes();
		} else {
			super.loadCraftingRecipes(outputId, results);
		}
	}

	@Override
	public void loadCraftingRecipes(ItemStack result) {
		if (result == null) return;
		Map<Object[], Object[]> recipes = ElectrolyserMultiblockRecipes.instance().getRecipes();
		for (Map.Entry<Object[], Object[]> recipe : recipes.entrySet()) {
			if (ElectrolyserMultiblockRecipes.instance().containsStack(result, recipe.getValue(), false) != -1) {
				arecipes.add(itemPair(recipe));
			}
		}
		for (FluidRecipe recipe : ElectrolyserMultiblockRecipes.instance().fluidRecipes()) {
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
		if (inputId.equals("electrolysingMultiblock") && getClass() == ElectrolyserMultiblockRecipeHandler.class) {
			addAllRecipes();
		} else {
			super.loadUsageRecipes(inputId, ingredients);
		}
	}

	@Override
	public void loadUsageRecipes(ItemStack ingredient) {
		if (ingredient == null) return;
		Map<Object[], Object[]> recipes = ElectrolyserMultiblockRecipes.instance().getRecipes();
		for (Map.Entry<Object[], Object[]> recipe : recipes.entrySet()) {
			if (ElectrolyserMultiblockRecipes.instance().containsStack(ingredient, recipe.getKey(), false) != -1) {
				arecipes.add(itemPair(recipe));
			}
		}
		for (FluidRecipe recipe : ElectrolyserMultiblockRecipes.instance().fluidRecipes()) {
			boolean matches = FluidNEIHelper.matches(ingredient, recipe.input());
			if (!matches) {
				for (Electrolyte electrolyte : ElectrolyserMultiblockRecipes.instance().electrolytes()) {
					if (recipe.electrolyteGroup().equals(electrolyte.group())
							&& FluidNEIHelper.matches(ingredient, new FluidStack(electrolyte.fluid(), 1))) {
						matches = true;
						break;
					}
				}
			}
			if (matches) arecipes.add(new FluidPair(recipe));
		}
	}

	@Override
	public String getGuiTexture() { return "nc:textures/gui/electrolyserNEI.png"; }

	@Override
	public void drawExtras(int recipeIndex) {
		drawProgressBar(54, 13, 176, 65, 71, 38, 40, 0);
		if (arecipes.get(recipeIndex) instanceof FluidPair) {
			FontRenderer font = Minecraft.getMinecraft().fontRenderer;
			font.drawString("OR", 40, 48, 4210752);
		}
	}

	private void addAllRecipes() {
		Map<Object[], Object[]> itemRecipes = ElectrolyserMultiblockRecipes.instance().getRecipes();
		for (Map.Entry<Object[], Object[]> recipe : itemRecipes.entrySet()) arecipes.add(itemPair(recipe));
		for (FluidRecipe recipe : ElectrolyserMultiblockRecipes.instance().fluidRecipes()) arecipes.add(new FluidPair(recipe));
	}

	private SmeltingPair itemPair(Map.Entry<Object[], Object[]> recipe) {
		return new SmeltingPair(recipe.getKey()[0], recipe.getValue()[0], recipe.getValue()[1], recipe.getValue()[2], recipe.getValue()[3]);
	}
}
