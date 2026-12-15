package nc.crafting.nei;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import nc.NuclearCraft;
import nc.block.NCBlocks;
import nc.crafting.multiblock.ThermalCycleRecipes;
import nc.crafting.recipe.FluidProcessRecipe;
import nc.gui.multiblock.GuiMultiblockSimple;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;
import net.minecraftforge.fluids.FluidStack;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;

/** NEI display for the sixteen coolant-specific Pebble Fission gas coolers. */
public class GasCoolerRecipeHandler extends TemplateRecipeHandler {

	private static final String RECIPE_ID = "pebbleFissionGasCooler";

	public class FluidPair extends TemplateRecipeHandler.CachedRecipe {
		private final PositionedStack input;
		private final PositionedStack result;
		private final PositionedStack cooler;
		private final int variant;

		public FluidPair(FluidProcessRecipe recipe, int variant) {
			super();
			this.variant = variant;
			FluidStack[] inputs = recipe.inputs();
			FluidStack[] outputs = recipe.outputs();
			input = inputs.length == 0 ? null : FluidNEIHelper.positionedStack(inputs[0], 40, 26);
			result = outputs.length == 0 ? null : FluidNEIHelper.positionedStack(outputs[0], 106, 26);
			cooler = new PositionedStack(new ItemStack(NCBlocks.pebbleFissionCooler, 1, variant), 76, 53);
		}

		@Override
		public List<PositionedStack> getIngredients() {
			if (input == null) return new ArrayList<PositionedStack>();
			return getCycledIngredients(cycleticks / 24, Arrays.asList(new PositionedStack[] {input}));
		}

		@Override
		public PositionedStack getResult() {
			return result;
		}

		@Override
		public List<PositionedStack> getOtherStacks() {
			return Arrays.asList(new PositionedStack[] {cooler});
		}
	}

	@Override
	public void loadTransferRects() {
		transferRects.add(new RecipeTransferRect(new Rectangle(70, 25, 24, 18), RECIPE_ID, new Object[0]));
	}

	@Override
	public Class<? extends GuiContainer> getGuiClass() {
		return GuiMultiblockSimple.class;
	}

	@Override
	public String getRecipeName() {
		return nc.util.NCChat.text("tile.pebbleFissionCooler.name");
	}

	@Override
	public String getGuiTexture() {
		return "nc:textures/gui/heatExchangerNEI.png";
	}

	@Override
	public void loadCraftingRecipes(String outputId, Object... results) {
		if (RECIPE_ID.equals(outputId) && getClass() == GasCoolerRecipeHandler.class) {
			addAllRecipes();
		} else {
			super.loadCraftingRecipes(outputId, results);
		}
	}

	@Override
	public void loadCraftingRecipes(ItemStack result) {
		if (result == null) return;
		if (result.getItem() == Item.getItemFromBlock(NCBlocks.pebbleFissionCooler)) {
			addCoolerRecipe(result.getItemDamage());
			return;
		}
		List<FluidProcessRecipe> recipes = ThermalCycleRecipes.gasCoolerRecipes();
		for (int i = 0; i < recipes.size(); i++) {
			for (FluidStack output : recipes.get(i).outputs()) {
				if (FluidNEIHelper.matches(result, output)) {
					arecipes.add(new FluidPair(recipes.get(i), i));
					break;
				}
			}
		}
	}

	@Override
	public void loadUsageRecipes(String inputId, Object... ingredients) {
		if (RECIPE_ID.equals(inputId) && getClass() == GasCoolerRecipeHandler.class) {
			addAllRecipes();
		} else {
			super.loadUsageRecipes(inputId, ingredients);
		}
	}

	@Override
	public void loadUsageRecipes(ItemStack ingredient) {
		if (ingredient == null) return;
		if (ingredient.getItem() == Item.getItemFromBlock(NCBlocks.pebbleFissionCooler)) {
			addCoolerRecipe(ingredient.getItemDamage());
			return;
		}
		List<FluidProcessRecipe> recipes = ThermalCycleRecipes.gasCoolerRecipes();
		for (int i = 0; i < recipes.size(); i++) {
			for (FluidStack input : recipes.get(i).inputs()) {
				if (FluidNEIHelper.matches(ingredient, input)) {
					arecipes.add(new FluidPair(recipes.get(i), i));
					break;
				}
			}
		}
	}

	@Override
	public void drawExtras(int recipeIndex) {
		FluidPair pair = (FluidPair) arecipes.get(recipeIndex);
		int[] rates = NuclearCraft.pebbleFissionCoolerCoolingRates;
		if (rates == null || pair.variant < 0 || pair.variant >= rates.length) return;
		FontRenderer font = Minecraft.getMinecraft().fontRenderer;
		String label = StatCollector.translateToLocal("gui.pebble_fission_cooler.max_input");
		if ("gui.pebble_fission_cooler.max_input".equals(label)) label = "Max coolant: %d mB/t";
		font.drawString(font.trimStringToWidth(String.format(label, Integer.valueOf(rates[pair.variant])), 160), 3, 57, 4210752);
	}

	private void addCoolerRecipe(int variant) {
		List<FluidProcessRecipe> recipes = ThermalCycleRecipes.gasCoolerRecipes();
		if (variant >= 0 && variant < recipes.size()) {
			arecipes.add(new FluidPair(recipes.get(variant), variant));
		}
	}

	private void addAllRecipes() {
		List<FluidProcessRecipe> recipes = ThermalCycleRecipes.gasCoolerRecipes();
		for (int i = 0; i < recipes.size(); i++) arecipes.add(new FluidPair(recipes.get(i), i));
	}
}
