package nc.crafting.nei;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import nc.crafting.multiblock.PebbleFissionFuelData;
import nc.crafting.multiblock.PebbleFissionRecipes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;

/** NEI lookup for Pebble Fission TRISO fuel and its depleted product. */
public class PebbleFissionRecipeHandler extends TemplateRecipeHandler {

	private static final String RECIPE_ID = "pebbleFission";

	public class FuelPair extends TemplateRecipeHandler.CachedRecipe {
		private final PositionedStack input;
		private final PositionedStack result;
		private final PebbleFissionFuelData.FuelInfo fuel;

		public FuelPair(ItemStack inputStack, ItemStack outputStack) {
			super();
			input = new PositionedStack(inputStack.copy(), 51, 24);
			result = new PositionedStack(outputStack.copy(), 111, 24);
			fuel = PebbleFissionFuelData.fuelInfoForItemMeta(inputStack.getItemDamage());
		}

		@Override
		public List<PositionedStack> getIngredients() {
			return getCycledIngredients(PebbleFissionRecipeHandler.this.cycleticks / 24,
				Arrays.asList(new PositionedStack[] {input}));
		}

		@Override
		public PositionedStack getResult() {
			return result;
		}
	}

	@Override
	public String getRecipeName() {
		return StatCollector.translateToLocal("container.pebble_fission_chamber");
	}

	@Override
	public String getGuiTexture() {
		// Reuse the existing one-input/one-output processor recipe panel.
		return "nc:textures/gui/coolerNEI.png";
	}

	@Override
	public void loadCraftingRecipes(String outputId, Object... results) {
		if (RECIPE_ID.equals(outputId) && getClass() == PebbleFissionRecipeHandler.class) {
			addAllRecipes();
		} else {
			super.loadCraftingRecipes(outputId, results);
		}
	}

	@Override
	public void loadCraftingRecipes(ItemStack result) {
		if (result == null) return;
		PebbleFissionRecipes recipes = PebbleFissionRecipes.instance();
		for (Map.Entry<Object[], Object[]> recipe : recipes.getRecipes().entrySet()) {
			if (recipes.containsStack(result, recipe.getValue(), false) < 0) continue;
			ItemStack input = firstStack(recipe.getKey());
			ItemStack output = firstStack(recipe.getValue());
			if (input != null && output != null) arecipes.add(new FuelPair(input, output));
		}
	}

	@Override
	public void loadUsageRecipes(String inputId, Object... ingredients) {
		if (RECIPE_ID.equals(inputId) && getClass() == PebbleFissionRecipeHandler.class) {
			addAllRecipes();
		} else {
			super.loadUsageRecipes(inputId, ingredients);
		}
	}

	@Override
	public void loadUsageRecipes(ItemStack ingredient) {
		if (ingredient == null) return;
		PebbleFissionRecipes recipes = PebbleFissionRecipes.instance();
		for (Map.Entry<Object[], Object[]> recipe : recipes.getRecipes().entrySet()) {
			if (recipes.containsStack(ingredient, recipe.getKey(), false) < 0) continue;
			ItemStack input = firstStack(recipe.getKey());
			ItemStack output = firstStack(recipe.getValue());
			if (input != null && output != null) arecipes.add(new FuelPair(input, output));
		}
	}

	@Override
	public void drawExtras(int recipeIndex) {
		drawProgressBar(74, 23, 176, 14, 24, 16, 40, 0);
		FuelPair pair = (FuelPair) arecipes.get(recipeIndex);
		if (pair.fuel == null) return;
		FontRenderer font = Minecraft.getMinecraft().fontRenderer;
		String ticks = StatCollector.translateToLocal("gui.ticks");
		if ("gui.ticks".equals(ticks)) ticks = "ticks";
		String burn = StatCollector.translateToLocal("nc.tooltip.fission_fuel.burn_time")
			+ ": " + pair.fuel.scaledBurnTime() + " " + ticks;
		String heat = StatCollector.translateToLocal("nc.tooltip.fission_fuel.heat")
			+ ": " + pair.fuel.scaledHeat() + " H/t";
		font.drawString(font.trimStringToWidth(burn, 160), 3, 57, 4210752);
		font.drawString(font.trimStringToWidth(heat, 160), 3, 68, 4210752);
	}

	private void addAllRecipes() {
		for (Map.Entry<Object[], Object[]> recipe : PebbleFissionRecipes.instance().getRecipes().entrySet()) {
			ItemStack input = firstStack(recipe.getKey());
			ItemStack output = firstStack(recipe.getValue());
			if (input != null && output != null) arecipes.add(new FuelPair(input, output));
		}
	}

	private static ItemStack firstStack(Object[] values) {
		if (values == null || values.length == 0) return null;
		Object value = values[0];
		if (value instanceof ItemStack) return (ItemStack) value;
		if (value instanceof ItemStack[]) {
			ItemStack[] variants = (ItemStack[]) value;
			for (ItemStack variant : variants) if (variant != null) return variant;
		}
		return null;
	}
}
