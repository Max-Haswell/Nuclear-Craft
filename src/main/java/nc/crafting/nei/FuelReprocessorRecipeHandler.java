package nc.crafting.nei;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import nc.crafting.machine.FuelReprocessorRecipes;
import nc.crafting.recipe.MachineRecipe;
import nc.crafting.recipe.RecipeOutput;
import nc.gui.machine.GuiFuelReprocessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;

/** NEI recipes for spent-fuel reprocessing, including independent chance by-products. */
public class FuelReprocessorRecipeHandler extends TemplateRecipeHandler {

	private static final int[][] OUTPUT_POSITIONS = {
		{116, 17}, {134, 35}, {116, 53}, {152, 35},
		{134, 17}, {152, 17}, {134, 53}, {152, 53}
	};

	public class ReprocessingPair extends TemplateRecipeHandler.CachedRecipe {
		private final PositionedStack input;
		private final List<PositionedStack> outputs = new ArrayList<PositionedStack>();
		private final List<Integer> chancePercentages = new ArrayList<Integer>();

		public ReprocessingPair(MachineRecipe recipe) {
			super();
			if (recipe == null || recipe.inputs().isEmpty()) {
				input = null;
				return;
			}
			ItemStack[] variants = recipe.inputs().get(0).variants();
			input = variants == null || variants.length == 0 ? null
				: new PositionedStack(variants, 44, 35);
			for (int i = 0; i < recipe.outputs().size() && i < OUTPUT_POSITIONS.length; i++) {
				RecipeOutput output = recipe.outputs().get(i);
				if (output == null) continue;
				ItemStack stack = output.stack();
				if (stack == null) continue;
				stack.stackSize = output.amount();
				outputs.add(new PositionedStack(stack,
					OUTPUT_POSITIONS[i][0], OUTPUT_POSITIONS[i][1]));
				if (output.chance() < 1F) {
					chancePercentages.add(Integer.valueOf(Math.round(output.chance() * 100F)));
				}
			}
		}

		@Override
		public List<PositionedStack> getIngredients() {
			return input == null ? Collections.<PositionedStack>emptyList()
				: getCycledIngredients(FuelReprocessorRecipeHandler.this.cycleticks / 24,
					Arrays.asList(new PositionedStack[] {input}));
		}

		@Override
		public PositionedStack getResult() {
			return outputs.isEmpty() ? null : outputs.get(0);
		}

		@Override
		public List<PositionedStack> getOtherStacks() {
			return outputs.size() < 2 ? Collections.<PositionedStack>emptyList()
				: new ArrayList<PositionedStack>(outputs.subList(1, outputs.size()));
		}

		private String chanceSummary() {
			if (chancePercentages.isEmpty()) return "";
			StringBuilder summary = new StringBuilder(
				StatCollector.translateToLocal("nc.nei.fuelReprocessor.chance")).append(' ');
			for (int i = 0; i < chancePercentages.size(); i++) {
				if (i > 0) summary.append(" / ");
				summary.append(chancePercentages.get(i).intValue()).append('%');
			}
			return summary.toString();
		}
	}

	@Override
	public void loadTransferRects() {
		transferRects.add(new RecipeTransferRect(new Rectangle(76, 34, 32, 18), "fuelReprocessing", new Object[0]));
	}

	@Override
	public Class<? extends GuiContainer> getGuiClass() {
		return GuiFuelReprocessor.class;
	}

	@Override
	public String getRecipeName() {
		return nc.util.NCChat.text("tile.fuelReprocessorIdle.name");
	}

	@Override
	public void loadCraftingRecipes(String outputId, Object... results) {
		if ("fuelReprocessing".equals(outputId) && getClass() == FuelReprocessorRecipeHandler.class) {
			addAllRecipes();
		} else {
			super.loadCraftingRecipes(outputId, results);
		}
	}

	@Override
	public void loadCraftingRecipes(ItemStack result) {
		if (result == null) return;
		for (MachineRecipe recipe : FuelReprocessorRecipes.instance().recipes()) {
			if (hasOutput(recipe, result)) arecipes.add(new ReprocessingPair(recipe));
		}
	}

	@Override
	public void loadUsageRecipes(String inputId, Object... ingredients) {
		if ("fuelReprocessing".equals(inputId) && getClass() == FuelReprocessorRecipeHandler.class) {
			addAllRecipes();
		} else {
			super.loadUsageRecipes(inputId, ingredients);
		}
	}

	@Override
	public void loadUsageRecipes(ItemStack ingredient) {
		if (ingredient == null) return;
		for (MachineRecipe recipe : FuelReprocessorRecipes.instance().recipes()) {
			if (!recipe.inputs().isEmpty() && recipe.inputs().get(0).matches(ingredient)) {
				arecipes.add(new ReprocessingPair(recipe));
			}
		}
	}

	@Override
	public String getGuiTexture() {
		return "nc:textures/gui/fuelReprocessorNEI.png";
	}

	@Override
	public void drawExtras(int recipe) {
		drawProgressBar(3, 15, 176, 31, 16, 34, 240, 7);
		drawProgressBar(65, 32, 3, 174, 70, 38, 40, 0);
		ReprocessingPair pair = (ReprocessingPair) arecipes.get(recipe);
		String chance = pair.chanceSummary();
		if (chance.length() > 0) {
			FontRenderer font = Minecraft.getMinecraft().fontRenderer;
			font.drawString(font.trimStringToWidth(chance, 170), 3, 72, 4210752);
		}
	}

	private boolean hasOutput(MachineRecipe recipe, ItemStack result) {
		if (recipe == null || result == null) return false;
		for (RecipeOutput output : recipe.outputs()) {
			if (output == null) continue;
			ItemStack stack = output.stack();
			if (stack != null && stack.isItemEqual(result)) return true;
		}
		return false;
	}

	private void addAllRecipes() {
		for (MachineRecipe recipe : FuelReprocessorRecipes.instance().recipes()) {
			arecipes.add(new ReprocessingPair(recipe));
		}
	}
}
