package nc.crafting.nei;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import nc.crafting.machine.RockCrusherRecipes;
import nc.crafting.recipe.MachineRecipe;
import nc.gui.machine.GuiRockCrusher;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.ItemStack;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;

/** NEI page for Rock Crusher recipes, including chance-only upstream recipes. */
public class RockCrusherRecipeHandler extends TemplateRecipeHandler {

	public class CrushingPair extends TemplateRecipeHandler.CachedRecipe {
		PositionedStack input;
		PositionedStack result;
		PositionedStack bonus1;
		PositionedStack bonus2;

		public CrushingPair(ItemStack[] inputs, List<ItemStack> results) {
			super();
			// Positions match the GUI: one input and up to three outputs.
			this.input = new PositionedStack(inputs, 36, 24);
			this.result = new PositionedStack(results.get(0), 125, 14);
			this.bonus1 = results.size() > 1 ? new PositionedStack(results.get(1), 145, 14) : null;
			this.bonus2 = results.size() > 2 ? new PositionedStack(results.get(2), 125, 34) : null;
		}

		public List<PositionedStack> getIngredients() {
			return getCycledIngredients(RockCrusherRecipeHandler.this.cycleticks / 24,
				Arrays.asList(new PositionedStack[] {this.input}));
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
			List<MachineRecipe> recipes = RockCrusherRecipes.instance().recipes();
			for (int i = 0; i < recipes.size(); i++) addRecipe(recipes.get(i));
		} else {
			super.loadCraftingRecipes(outputId, results);
		}
	}

	public void loadCraftingRecipes(ItemStack result) {
		List<MachineRecipe> recipes = RockCrusherRecipes.instance().recipes();
		for (int i = 0; i < recipes.size(); i++) {
			MachineRecipe recipe = recipes.get(i);
			if (hasOutput(recipe, result)) addRecipe(recipe);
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
		List<MachineRecipe> recipes = RockCrusherRecipes.instance().recipes();
		for (int i = 0; i < recipes.size(); i++) {
			MachineRecipe recipe = recipes.get(i);
			if (!recipe.inputs().isEmpty() && recipe.inputs().get(0).matches(ingredient)) addRecipe(recipe);
		}
	}

	private void addRecipe(MachineRecipe recipe) {
		if (recipe == null || recipe.inputs().isEmpty() || recipe.outputs().isEmpty()) return;
		ItemStack[] inputs = recipe.inputs().get(0).variants();
		if (inputs == null || inputs.length == 0) return;
		List<ItemStack> outputs = new ArrayList<ItemStack>();
		for (int i = 0; i < recipe.outputs().size(); i++) {
			ItemStack output = recipe.outputs().get(i).stack();
			if (output != null) {
				output.stackSize = recipe.outputs().get(i).amount();
				outputs.add(output);
			}
		}
		if (!outputs.isEmpty()) arecipes.add(new CrushingPair(inputs, outputs));
	}

	private boolean hasOutput(MachineRecipe recipe, ItemStack result) {
		if (recipe == null || result == null) return false;
		for (int i = 0; i < recipe.outputs().size(); i++) {
			ItemStack output = recipe.outputs().get(i).stack();
			if (output != null && output.isItemEqual(result)) return true;
		}
		return false;
	}

	public String getGuiTexture() {
		return "nc:textures/gui/recyclerNEI.png";
	}

	public void drawExtras(int recipe) {
		drawProgressBar(3, 15, 176, 3, 16, 82, 240, 7); // energy
		drawProgressBar(59, 32, 3, 174, 70, 38, 40, 0);
	}
}
