package nc.crafting.nei;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import nc.crafting.multiblock.ThermalCycleRecipes;
import nc.crafting.recipe.FluidProcessRecipe;
import nc.gui.multiblock.GuiMultiblockSimple;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;

/** NEI recipe page for the exhaust-steam condensation stage. */
public class CondenserRecipeHandler extends TemplateRecipeHandler {

	public class FluidPair extends TemplateRecipeHandler.CachedRecipe {
		private final PositionedStack input;
		private final PositionedStack result;

		public FluidPair(FluidProcessRecipe recipe) {
			super();
			FluidStack[] inputs = recipe.inputs();
			FluidStack[] outputs = recipe.outputs();
			input = inputs.length == 0 ? null : FluidNEIHelper.positionedStack(inputs[0], 40, 26);
			result = outputs.length == 0 ? null : FluidNEIHelper.positionedStack(outputs[0], 106, 26);
		}

		public List<PositionedStack> getIngredients() {
			if (input == null) return new ArrayList<PositionedStack>();
			return getCycledIngredients(cycleticks / 24, Arrays.asList(new PositionedStack[] {input}));
		}

		public PositionedStack getResult() { return result; }
	}

	public void loadTransferRects() {
		transferRects.add(new RecipeTransferRect(new Rectangle(70, 25, 24, 18), "condensing", new Object[0]));
	}

	public Class<? extends GuiContainer> getGuiClass() { return GuiMultiblockSimple.class; }

	public String getRecipeName() { return nc.util.NCChat.text("tile.condenserControllerIdle.name"); }

	public String getGuiTexture() { return "nc:textures/gui/heatExchangerNEI.png"; }

	public void loadCraftingRecipes(String outputId, Object... results) {
		if (outputId.equals("condensing") && getClass() == CondenserRecipeHandler.class) {
			addAllRecipes();
		} else {
			super.loadCraftingRecipes(outputId, results);
		}
	}

	public void loadCraftingRecipes(ItemStack result) {
		if (result == null) return;
		for (FluidProcessRecipe recipe : ThermalCycleRecipes.condenserRecipes()) {
			for (FluidStack output : recipe.outputs()) {
				if (FluidNEIHelper.matches(result, output)) {
					arecipes.add(new FluidPair(recipe));
					break;
				}
			}
		}
	}

	public void loadUsageRecipes(String inputId, Object... ingredients) {
		if (inputId.equals("condensing") && getClass() == CondenserRecipeHandler.class) {
			addAllRecipes();
		} else {
			super.loadUsageRecipes(inputId, ingredients);
		}
	}

	public void loadUsageRecipes(ItemStack ingredient) {
		if (ingredient == null) return;
		for (FluidProcessRecipe recipe : ThermalCycleRecipes.condenserRecipes()) {
			for (FluidStack input : recipe.inputs()) {
				if (FluidNEIHelper.matches(ingredient, input)) {
					arecipes.add(new FluidPair(recipe));
					break;
				}
			}
		}
	}

	private void addAllRecipes() {
		for (FluidProcessRecipe recipe : ThermalCycleRecipes.condenserRecipes()) arecipes.add(new FluidPair(recipe));
	}
}
