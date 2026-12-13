package nc.crafting.nei;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import nc.crafting.machine.DissolverRecipes;
import nc.crafting.machine.DissolverRecipes.DissolverFluidRecipe;
import nc.gui.machine.GuiDissolver;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;

/** NEI recipes for both legacy material recovery and item-plus-fluid dissolving. */
public class DissolverRecipeHandler extends TemplateRecipeHandler {
	public class DissolvingPair extends TemplateRecipeHandler.CachedRecipe {
		PositionedStack[] inputs;
		PositionedStack result;

		public DissolvingPair(Object input, Object result) {
			super();
			inputs = new PositionedStack[] {
				input == null ? null : new PositionedStack(input, 51, 24)
			};
			this.result = result == null ? null : new PositionedStack(result, 111, 24);
		}

		public DissolvingPair(DissolverFluidRecipe recipe) {
			super();
			FluidStack inputFluid = recipe.input();
			FluidStack outputFluid = recipe.output();
			inputs = new PositionedStack[] {
				new PositionedStack(recipe.representativeItem(), 51, 24),
				FluidNEIHelper.positionedStack(inputFluid, 51, 46)
			};
			result = FluidNEIHelper.positionedStack(outputFluid, 111, 24);
		}

		public List<PositionedStack> getIngredients() {
			List<PositionedStack> ingredients = new ArrayList<PositionedStack>();
			for (PositionedStack input : inputs) if (input != null) ingredients.add(input);
			return getCycledIngredients(DissolverRecipeHandler.this.cycleticks / 24, ingredients);
		}

		public PositionedStack getResult() {
			return result;
		}
	}

	public void loadTransferRects() {
		transferRects.add(new RecipeTransferRect(new Rectangle(74, 23, 24, 18), "dissolving", new Object[0]));
	}

	public Class<? extends GuiContainer> getGuiClass() {
		return GuiDissolver.class;
	}

	public String getRecipeName() {
		return nc.util.NCChat.text("tile.dissolverIdle.name");
	}

	public void loadCraftingRecipes(String outputId, Object... results) {
		if (outputId.equals("dissolving") && getClass() == DissolverRecipeHandler.class) {
			Map<Object[], Object[]> recipes = DissolverRecipes.instance().getRecipes();
			for (Map.Entry<Object[], Object[]> recipe : recipes.entrySet()) {
				this.arecipes.add(new DissolvingPair(recipe.getKey()[0], recipe.getValue()[0]));
			}
			for (DissolverFluidRecipe recipe : DissolverRecipes.instance().fluidRecipes()) {
				this.arecipes.add(new DissolvingPair(recipe));
			}
		} else {
			super.loadCraftingRecipes(outputId, results);
		}
	}

	public void loadCraftingRecipes(ItemStack result) {
		Map<Object[], Object[]> recipes = DissolverRecipes.instance().getRecipes();
		for (Map.Entry<Object[], Object[]> recipe : recipes.entrySet()) {
			if (DissolverRecipes.instance().containsStack(result, recipe.getValue(), false) != -1) {
				this.arecipes.add(new DissolvingPair(recipe.getKey()[0], recipe.getValue()[0]));
			}
		}
		for (DissolverFluidRecipe recipe : DissolverRecipes.instance().fluidRecipes()) {
			if (FluidNEIHelper.matches(result, recipe.output())) this.arecipes.add(new DissolvingPair(recipe));
		}
	}

	public void loadUsageRecipes(String inputId, Object... ingredients) {
		if (inputId.equals("dissolving") && getClass() == DissolverRecipeHandler.class) {
			loadCraftingRecipes("dissolving", new Object[0]);
		} else {
			super.loadUsageRecipes(inputId, ingredients);
		}
	}

	public void loadUsageRecipes(ItemStack ingredient) {
		Map<Object[], Object[]> recipes = DissolverRecipes.instance().getRecipes();
		for (Map.Entry<Object[], Object[]> recipe : recipes.entrySet()) {
			if (DissolverRecipes.instance().containsStack(ingredient, recipe.getKey(), false) != -1) {
				this.arecipes.add(new DissolvingPair(recipe.getKey()[0], recipe.getValue()[0]));
			}
		}
		for (DissolverFluidRecipe recipe : DissolverRecipes.instance().fluidRecipes()) {
			if (recipe.matchesItemType(ingredient) || FluidNEIHelper.matches(ingredient, recipe.input())) {
				this.arecipes.add(new DissolvingPair(recipe));
			}
		}
	}

	public String getGuiTexture() {
		return "nc:textures/gui/hastenerNEI.png";
	}

	public void drawExtras(int recipe) {
		drawProgressBar(3, 15, 176, 31, 16, 34, 240, 7);
		drawProgressBar(74, 23, 176, 14, 24, 16, 40, 0);
	}
}
