package nc.crafting.nei;

import java.awt.Rectangle;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import nc.crafting.machine.ExtractorRecipes;
import nc.crafting.machine.ExtractorRecipes.FluidOutputRecipe;
import nc.gui.machine.GuiExtractor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.Fluid;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;

/** NEI recipes for the 2.19d Extractor, including fluid side-products. */
public class ExtractorRecipeHandler extends TemplateRecipeHandler {

	public class ExtractorPair extends TemplateRecipeHandler.CachedRecipe {
		private final FluidOutputRecipe fluidRecipe;
		private final PositionedStack input;
		private final PositionedStack itemOutput;
		private final PositionedStack fluidOutput;

		public ExtractorPair(Object input, Object itemOutput, FluidOutputRecipe fluidRecipe) {
			super();
			this.fluidRecipe = fluidRecipe;
			this.input = new PositionedStack(input, 51, 24);
			this.itemOutput = new PositionedStack(itemOutput, 111, 24);
			// The far-right column on the shared NEI texture is the fluid tank.
			this.fluidOutput = fluidRecipe == null ? null
				: new PositionedStack(fluidDisplayStack(fluidRecipe.fluidOutput().getFluid()), 151, 35);
		}

		@Override
		public List<PositionedStack> getIngredients() {
			return getCycledIngredients(ExtractorRecipeHandler.this.cycleticks / 24,
				Arrays.asList(new PositionedStack[] { input }));
		}

		@Override
		public PositionedStack getResult() {
			return itemOutput;
		}

		@Override
		public List<PositionedStack> getOtherStacks() {
			return fluidOutput == null ? Collections.<PositionedStack>emptyList()
				: Arrays.asList(new PositionedStack[] { fluidOutput });
		}
	}

	@Override
	public void loadTransferRects() {
		transferRects.add(new RecipeTransferRect(new Rectangle(74, 23, 24, 18), "extractor", new Object[0]));
	}

	@Override
	public Class<? extends GuiContainer> getGuiClass() {
		return GuiExtractor.class;
	}

	@Override
	public String getRecipeName() {
		return nc.util.NCChat.text("tile.extractorIdle.name");
	}

	@Override
	public void loadCraftingRecipes(String outputId, Object... results) {
		if (outputId.equals("extractor") && getClass() == ExtractorRecipeHandler.class) {
			addAllRecipes();
		} else {
			super.loadCraftingRecipes(outputId, results);
		}
	}

	@Override
	public void loadCraftingRecipes(ItemStack result) {
		if (result == null) return;
		Map<Object[], Object[]> recipes = ExtractorRecipes.instance().getRecipes();
		for (Map.Entry<Object[], Object[]> entry : recipes.entrySet()) {
			FluidOutputRecipe fluidRecipe = fluidRecipeFor(entry.getKey()[0]);
			boolean itemMatch = ExtractorRecipes.instance().containsStack(result, entry.getValue(), false) != -1;
			boolean fluidMatch = fluidRecipe != null
				&& sameType(result, fluidDisplayStack(fluidRecipe.fluidOutput().getFluid()));
			if (itemMatch || fluidMatch) {
				arecipes.add(new ExtractorPair(entry.getKey()[0], entry.getValue()[0], fluidRecipe));
			}
		}
	}

	@Override
	public void loadUsageRecipes(String inputId, Object... ingredients) {
		if (inputId.equals("extractor") && getClass() == ExtractorRecipeHandler.class) {
			addAllRecipes();
		} else {
			super.loadUsageRecipes(inputId, ingredients);
		}
	}

	@Override
	public void loadUsageRecipes(ItemStack ingredient) {
		if (ingredient == null) return;
		Map<Object[], Object[]> recipes = ExtractorRecipes.instance().getRecipes();
		for (Map.Entry<Object[], Object[]> entry : recipes.entrySet()) {
			if (ExtractorRecipes.instance().containsStack(ingredient, entry.getKey(), false) != -1) {
				arecipes.add(new ExtractorPair(entry.getKey()[0], entry.getValue()[0],
					fluidRecipeFor(entry.getKey()[0])));
			}
		}
	}

	@Override
	public String getGuiTexture() {
		return "nc:textures/gui/heliumExtractorNEI.png";
	}

	@Override
	public void drawExtras(int recipeIndex) {
		drawProgressBar(74, 23, 176, 14, 24, 16, 40, 0);
		ExtractorPair pair = (ExtractorPair) arecipes.get(recipeIndex);
		if (pair.fluidRecipe != null) {
			String amount = pair.fluidRecipe.fluidOutput().amount + " mB";
			FontRenderer font = Minecraft.getMinecraft().fontRenderer;
			font.drawString(amount, 159 - font.getStringWidth(amount) / 2, 65, 4210752);
		}
	}

	private void addAllRecipes() {
		Map<Object[], Object[]> recipes = ExtractorRecipes.instance().getRecipes();
		for (Map.Entry<Object[], Object[]> entry : recipes.entrySet()) {
			arecipes.add(new ExtractorPair(entry.getKey()[0], entry.getValue()[0],
				fluidRecipeFor(entry.getKey()[0])));
		}
	}

	private FluidOutputRecipe fluidRecipeFor(Object input) {
		ExtractorRecipes handler = ExtractorRecipes.instance();
		if (input instanceof ItemStack) {
			return handler.findFluidOutputRecipe((ItemStack) input);
		}
		if (input instanceof ItemStack[]) {
			for (ItemStack stack : (ItemStack[]) input) {
				FluidOutputRecipe recipe = handler.findFluidOutputRecipe(stack);
				if (recipe != null) return recipe;
			}
		}
		return null;
	}

	private static ItemStack fluidDisplayStack(Fluid fluid) {
		return fluid != null && fluid.getBlock() != null
			? new ItemStack(fluid.getBlock()) : new ItemStack(Items.bucket);
	}

	private static boolean sameType(ItemStack first, ItemStack second) {
		return first != null && second != null && first.getItem() == second.getItem()
			&& first.getItemDamage() == second.getItemDamage();
	}
}
