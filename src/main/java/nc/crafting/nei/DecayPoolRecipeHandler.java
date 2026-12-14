package nc.crafting.nei;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import nc.crafting.multiblock.DecayPoolRecipes;
import nc.crafting.multiblock.DecayPoolRecipes.DecayData;
import nc.crafting.multiblock.DecayPoolRecipes.FluidDecayRecipe;
import nc.crafting.multiblock.DecayPoolRecipes.FluidPreheatRecipe;
import nc.gui.multiblock.GuiDecayPoolMultiblock;
import nc.tile.multiblock.TileDecayPoolMultiblock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;

/** NEI pages for Decay Pool item sources, fluid sources and water preheating. */
public class DecayPoolRecipeHandler extends TemplateRecipeHandler {

	public class DecayPair extends TemplateRecipeHandler.CachedRecipe {
		private final PositionedStack input;
		private final PositionedStack result;
		private final int inputAmount;
		private final int outputAmount;
		private final int lifetime;
		private final int heatPerTick;
		private final boolean fluid;
		private final boolean preheat;

		public DecayPair(Object itemInput, Object itemOutput) {
			super();
			input = itemInput == null ? null : new PositionedStack(itemInput, 44, 35);
			result = itemOutput == null ? null : new PositionedStack(itemOutput, 116, 35);
			inputAmount = 0;
			outputAmount = 0;
			fluid = false;
			preheat = false;
			ItemStack representative = firstStack(itemInput);
			DecayData data = DecayPoolRecipes.instance().itemDecayData(representative);
			lifetime = data == null ? TileDecayPoolMultiblock.BASE_TIME : data.lifetime;
			heatPerTick = data == null ? TileDecayPoolMultiblock.GENERATION_PER_CELL : data.heatPerTick;
		}

		public DecayPair(FluidStack fluidInput, FluidStack fluidOutput, int lifetime, int heatPerTick, boolean preheat) {
			super();
			input = fluidStack(fluidInput, 44, 35);
			result = fluidStack(fluidOutput, 116, 35);
			inputAmount = fluidInput == null ? 0 : fluidInput.amount;
			outputAmount = fluidOutput == null ? 0 : fluidOutput.amount;
			this.lifetime = Math.max(0, lifetime);
			this.heatPerTick = Math.max(0, heatPerTick);
			fluid = true;
			this.preheat = preheat;
		}

		@Override
		public List<PositionedStack> getIngredients() {
			return input == null ? Collections.<PositionedStack>emptyList()
				: getCycledIngredients(DecayPoolRecipeHandler.this.cycleticks / 24,
					Arrays.asList(new PositionedStack[] {input}));
		}

		@Override
		public PositionedStack getResult() {
			return result;
		}
	}

	@Override
	public void loadTransferRects() {
		transferRects.add(new RecipeTransferRect(new Rectangle(66, 32, 34, 18), "decayPool", new Object[0]));
	}

	@Override
	public Class<? extends GuiContainer> getGuiClass() {
		return GuiDecayPoolMultiblock.class;
	}

	@Override
	public String getRecipeName() {
		return nc.util.NCChat.text("tile.decayPoolMultiblockControllerIdle.name");
	}

	@Override
	public void loadCraftingRecipes(String outputId, Object... results) {
		if ("decayPool".equals(outputId) && getClass() == DecayPoolRecipeHandler.class) {
			addAllRecipes();
		} else {
			super.loadCraftingRecipes(outputId, results);
		}
	}

	@Override
	public void loadCraftingRecipes(ItemStack result) {
		if (result == null) return;
		DecayPoolRecipes recipes = DecayPoolRecipes.instance();
		for (Map.Entry<Object[], Object[]> recipe : recipes.getRecipes().entrySet()) {
			if (recipes.containsStack(result, recipe.getValue(), false) != -1) {
				arecipes.add(new DecayPair(first(recipe.getKey()), first(recipe.getValue())));
			}
		}
		for (FluidDecayRecipe recipe : recipes.fluidRecipes()) {
			if (FluidNEIHelper.matches(result, recipe.output())) {
				arecipes.add(fluidPair(recipe));
			}
		}
		FluidPreheatRecipe preheat = recipes.waterPreheatRecipe();
		if (preheat != null && FluidNEIHelper.matches(result, preheat.output())) {
			arecipes.add(new DecayPair(preheat.input(), preheat.output(), preheat.processTime(), 0, true));
		}
	}

	@Override
	public void loadUsageRecipes(String inputId, Object... ingredients) {
		if ("decayPool".equals(inputId) && getClass() == DecayPoolRecipeHandler.class) {
			addAllRecipes();
		} else {
			super.loadUsageRecipes(inputId, ingredients);
		}
	}

	@Override
	public void loadUsageRecipes(ItemStack ingredient) {
		if (ingredient == null) return;
		DecayPoolRecipes recipes = DecayPoolRecipes.instance();
		for (Map.Entry<Object[], Object[]> recipe : recipes.getRecipes().entrySet()) {
			if (recipes.containsStack(ingredient, recipe.getKey(), false) != -1) {
				arecipes.add(new DecayPair(first(recipe.getKey()), first(recipe.getValue())));
			}
		}
		for (FluidDecayRecipe recipe : recipes.fluidRecipes()) {
			if (FluidNEIHelper.matches(ingredient, recipe.input())) arecipes.add(fluidPair(recipe));
		}
		FluidPreheatRecipe preheat = recipes.waterPreheatRecipe();
		if (preheat != null && FluidNEIHelper.matches(ingredient, preheat.input())) {
			arecipes.add(new DecayPair(preheat.input(), preheat.output(), preheat.processTime(), 0, true));
		}
	}

	@Override
	public String getGuiTexture() {
		return "nc:textures/gui/electrolyserNEI.png";
	}

	@Override
	public void drawExtras(int recipeIndex) {
		drawProgressBar(54, 13, 176, 65, 71, 38, 40, 0);
		DecayPair pair = (DecayPair) arecipes.get(recipeIndex);
		FontRenderer font = Minecraft.getMinecraft().fontRenderer;
		if (pair.fluid) {
			String input = pair.inputAmount + " mB";
			String output = pair.outputAmount + " mB";
			font.drawString(input, 48 - font.getStringWidth(input) / 2, 55, 4210752);
			font.drawString(output, 120 - font.getStringWidth(output) / 2, 55, 4210752);
		}
		String ticks = StatCollector.translateToLocal("gui.ticks");
		if ("gui.ticks".equals(ticks)) ticks = "ticks";
		String detail = pair.preheat
			? pair.lifetime + " " + ticks + " / mB"
			: pair.lifetime + " " + ticks + " / " + pair.heatPerTick + " RF/t"
				+ (pair.fluid ? "" : " " + StatCollector.translateToLocal("nei.decayPool.per_cell"));
		font.drawString(detail, 83 - font.getStringWidth(detail) / 2, 69, 4210752);
	}

	private void addAllRecipes() {
		DecayPoolRecipes recipes = DecayPoolRecipes.instance();
		for (Map.Entry<Object[], Object[]> recipe : recipes.getRecipes().entrySet()) {
			arecipes.add(new DecayPair(first(recipe.getKey()), first(recipe.getValue())));
		}
		for (FluidDecayRecipe recipe : recipes.fluidRecipes()) arecipes.add(fluidPair(recipe));
		FluidPreheatRecipe preheat = recipes.waterPreheatRecipe();
		if (preheat != null) arecipes.add(new DecayPair(preheat.input(), preheat.output(), preheat.processTime(), 0, true));
	}

	private DecayPair fluidPair(FluidDecayRecipe recipe) {
		return new DecayPair(recipe.input(), recipe.output(), recipe.lifetime(), recipe.heatPerTick(), false);
	}

	private static Object first(Object[] values) {
		return values == null || values.length == 0 ? null : values[0];
	}

	private static ItemStack firstStack(Object value) {
		if (value instanceof ItemStack) return (ItemStack) value;
		if (value instanceof ItemStack[]) {
			ItemStack[] variants = (ItemStack[]) value;
			for (int i = 0; i < variants.length; i++) if (variants[i] != null) return variants[i];
		}
		return null;
	}

	private static PositionedStack fluidStack(FluidStack stack, int x, int y) {
		if (stack == null || stack.getFluid() == null) return null;
		ItemStack icon = FluidNEIHelper.displayStack(new FluidStack(stack.getFluid(), 1));
		return icon == null ? null : new PositionedStack(icon, x, y);
	}
}
