package nc.crafting.nei;

import java.awt.Rectangle;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import nc.crafting.machine.RadiationScrubberRecipes;
import nc.gui.radiation.GuiScrubber;
import nc.item.NCItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.oredict.OreDictionary;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;

/** NEI pages for the scrubber's borax and RadAway processing routes. */
public class RadiationScrubberRecipeHandler extends TemplateRecipeHandler {

	public class ScrubberPair extends TemplateRecipeHandler.CachedRecipe {
		private final int recipe;
		private final PositionedStack input;
		private final PositionedStack result;

		public ScrubberPair(int recipe) {
			super();
			this.recipe = recipe;
			if (recipe == RadiationScrubberRecipes.BORAX) {
				input = new PositionedStack(boraxVariants(), 30, 32);
				result = new PositionedStack(new ItemStack(NCItems.compound, 1, 11), 108, 32);
			} else {
				Fluid inputFluid = RadiationScrubberRecipes.inputFluid(recipe);
				Fluid outputFluid = RadiationScrubberRecipes.outputFluid(recipe);
				input = fluidStack(inputFluid, 52, 32);
				result = fluidStack(outputFluid, 138, 32);
			}
		}

		@Override
		public List<PositionedStack> getIngredients() {
			return input == null ? Collections.<PositionedStack>emptyList()
				: getCycledIngredients(RadiationScrubberRecipeHandler.this.cycleticks / 24,
					Arrays.asList(new PositionedStack[] {input}));
		}

		@Override
		public PositionedStack getResult() {
			return result;
		}
	}

	@Override
	public void loadTransferRects() {
		transferRects.add(new RecipeTransferRect(new Rectangle(72, 32, 34, 18), "scrubbing", new Object[0]));
	}

	@Override
	public Class<? extends GuiContainer> getGuiClass() {
		return GuiScrubber.class;
	}

	@Override
	public String getRecipeName() {
		return nc.util.NCChat.text("tile.scrubber.name");
	}

	@Override
	public void loadCraftingRecipes(String outputId, Object... results) {
		if ("scrubbing".equals(outputId) && getClass() == RadiationScrubberRecipeHandler.class) {
			addAllRecipes();
		} else {
			super.loadCraftingRecipes(outputId, results);
		}
	}

	@Override
	public void loadCraftingRecipes(ItemStack result) {
		if (result == null) return;
		if (sameType(result, new ItemStack(NCItems.compound, 1, 11))) {
			arecipes.add(new ScrubberPair(RadiationScrubberRecipes.BORAX));
		}
		for (int recipe = RadiationScrubberRecipes.RADAWAY;
			recipe < RadiationScrubberRecipes.RECIPE_COUNT; recipe++) {
			Fluid output = RadiationScrubberRecipes.outputFluid(recipe);
			if (output != null && FluidNEIHelper.matches(result, new FluidStack(output, 1))) {
				arecipes.add(new ScrubberPair(recipe));
			}
		}
	}

	@Override
	public void loadUsageRecipes(String inputId, Object... ingredients) {
		if ("scrubbing".equals(inputId) && getClass() == RadiationScrubberRecipeHandler.class) {
			addAllRecipes();
		} else {
			super.loadUsageRecipes(inputId, ingredients);
		}
	}

	@Override
	public void loadUsageRecipes(ItemStack ingredient) {
		if (ingredient == null) return;
		if (RadiationScrubberRecipes.isBorax(ingredient)) {
			arecipes.add(new ScrubberPair(RadiationScrubberRecipes.BORAX));
		}
		for (int recipe = RadiationScrubberRecipes.RADAWAY;
			recipe < RadiationScrubberRecipes.RECIPE_COUNT; recipe++) {
			Fluid input = RadiationScrubberRecipes.inputFluid(recipe);
			if (input != null && FluidNEIHelper.matches(ingredient, new FluidStack(input, 1))) {
				arecipes.add(new ScrubberPair(recipe));
			}
		}
	}

	@Override
	public String getGuiTexture() {
		return "nc:textures/gui/radiationScrubber.png";
	}

	@Override
	public void drawExtras(int recipeIndex) {
		ScrubberPair pair = (ScrubberPair) arecipes.get(recipeIndex);
		FontRenderer font = Minecraft.getMinecraft().fontRenderer;
		if (pair.recipe != RadiationScrubberRecipes.BORAX) {
			String amount = RadiationScrubberRecipes.FLUID_AMOUNT + " mB";
			font.drawString(amount, 59 - font.getStringWidth(amount) / 2, 51, 4210752);
			font.drawString(amount, 145 - font.getStringWidth(amount) / 2, 51, 4210752);
		}
		int ticks = RadiationScrubberRecipes.processTime(pair.recipe);
		int power = RadiationScrubberRecipes.processPower(pair.recipe);
		String efficiency = new DecimalFormat("0.##").format(RadiationScrubberRecipes.efficiency(pair.recipe));
		String details = ticks + "t | " + power + " RF/t | "
			+ StatCollector.translateToLocal("nei.scrubber.efficiency") + " x" + efficiency;
		font.drawString(details, 88 - font.getStringWidth(details) / 2, 67, 4210752);
	}

	private void addAllRecipes() {
		for (int recipe = 0; recipe < RadiationScrubberRecipes.RECIPE_COUNT; recipe++) {
			if (recipe == RadiationScrubberRecipes.BORAX
					|| (RadiationScrubberRecipes.inputFluid(recipe) != null
					&& RadiationScrubberRecipes.outputFluid(recipe) != null)) {
				arecipes.add(new ScrubberPair(recipe));
			}
		}
	}

	private static ItemStack[] boraxVariants() {
		ArrayList<ItemStack> ores = OreDictionary.getOres("dustBorax");
		if (ores.isEmpty()) return new ItemStack[] {new ItemStack(NCItems.compound, 1, 7)};
		ItemStack[] variants = new ItemStack[ores.size()];
		for (int i = 0; i < ores.size(); i++) variants[i] = ores.get(i).copy();
		return variants;
	}

	private static PositionedStack fluidStack(Fluid fluid, int x, int y) {
		if (fluid == null) return null;
		ItemStack icon = FluidNEIHelper.displayStack(new FluidStack(fluid, 1));
		return icon == null ? null : new PositionedStack(icon, x, y);
	}

	private static boolean sameType(ItemStack first, ItemStack second) {
		return first != null && second != null && first.getItem() == second.getItem()
			&& first.getItemDamage() == second.getItemDamage();
	}
}
