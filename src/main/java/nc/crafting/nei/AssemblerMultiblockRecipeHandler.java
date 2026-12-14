package nc.crafting.nei;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import nc.crafting.multiblock.AssemblerMultiblockRecipes;
import nc.gui.multiblock.GuiAssemblerMultiblock;
import nc.tile.multiblock.TileAssemblerMultiblock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;

/** NEI recipes for the separate core-scaled multiblock assembler. */
public class AssemblerMultiblockRecipeHandler extends TemplateRecipeHandler {

	public class AssemblyPair extends TemplateRecipeHandler.CachedRecipe {
		private final PositionedStack input;
		private final List<PositionedStack> outputs = new ArrayList<PositionedStack>();

		public AssemblyPair(Object[] inputs, Object[] results) {
			super();
			input = inputs == null || inputs.length == 0 || inputs[0] == null
				? null : new PositionedStack(inputs[0], 44, 35);
			if (results == null) return;
			int[][] positions = {{116, 26}, {116, 45}};
			for (int i = 0; i < results.length && i < positions.length; i++) {
				if (results[i] != null) outputs.add(new PositionedStack(results[i], positions[i][0], positions[i][1]));
			}
		}

		@Override
		public List<PositionedStack> getIngredients() {
			return input == null ? Collections.<PositionedStack>emptyList()
				: getCycledIngredients(AssemblerMultiblockRecipeHandler.this.cycleticks / 24,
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
	}

	@Override
	public void loadTransferRects() {
		transferRects.add(new RecipeTransferRect(new Rectangle(66, 35, 31, 16), "assemblerMultiblock", new Object[0]));
	}

	@Override
	public Class<? extends GuiContainer> getGuiClass() {
		return GuiAssemblerMultiblock.class;
	}

	@Override
	public String getRecipeName() {
		return nc.util.NCChat.text("tile.assemblerMultiblockControllerIdle.name");
	}

	@Override
	public void loadCraftingRecipes(String outputId, Object... results) {
		if ("assemblerMultiblock".equals(outputId) && getClass() == AssemblerMultiblockRecipeHandler.class) {
			addAllRecipes();
		} else {
			super.loadCraftingRecipes(outputId, results);
		}
	}

	@Override
	public void loadCraftingRecipes(ItemStack result) {
		if (result == null) return;
		for (Map.Entry<Object[], Object[]> recipe : AssemblerMultiblockRecipes.instance().getRecipes().entrySet()) {
			if (AssemblerMultiblockRecipes.instance().containsStack(result, recipe.getValue(), false) != -1) {
				arecipes.add(new AssemblyPair(recipe.getKey(), recipe.getValue()));
			}
		}
	}

	@Override
	public void loadUsageRecipes(String inputId, Object... ingredients) {
		if ("assemblerMultiblock".equals(inputId) && getClass() == AssemblerMultiblockRecipeHandler.class) {
			addAllRecipes();
		} else {
			super.loadUsageRecipes(inputId, ingredients);
		}
	}

	@Override
	public void loadUsageRecipes(ItemStack ingredient) {
		if (ingredient == null) return;
		for (Map.Entry<Object[], Object[]> recipe : AssemblerMultiblockRecipes.instance().getRecipes().entrySet()) {
			if (AssemblerMultiblockRecipes.instance().containsStack(ingredient, recipe.getKey(), false) != -1) {
				arecipes.add(new AssemblyPair(recipe.getKey(), recipe.getValue()));
			}
		}
	}

	@Override
	public String getGuiTexture() {
		return "nc:textures/gui/separatorNEI.png";
	}

	@Override
	public void drawExtras(int recipeIndex) {
		drawProgressBar(54, 15, 176, 65, 71, 34, 40, 0);
		FontRenderer font = Minecraft.getMinecraft().fontRenderer;
		String details = StatCollector.translateToLocal("nei.assembler.multiblock.output_scale")
			+ " x1-" + TileAssemblerMultiblock.MAX_CORE_OUTPUT;
		font.drawString(details, 83 - font.getStringWidth(details) / 2, 69, 4210752);
	}

	private void addAllRecipes() {
		for (Map.Entry<Object[], Object[]> recipe : AssemblerMultiblockRecipes.instance().getRecipes().entrySet()) {
			arecipes.add(new AssemblyPair(recipe.getKey(), recipe.getValue()));
		}
	}
}
