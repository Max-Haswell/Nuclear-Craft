package nc.crafting.nei;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import nc.NuclearCraft;
import nc.crafting.machine.EnricherRecipes;
import nc.crafting.machine.EnricherRecipes.EnricherRecipe;
import nc.gui.machine.GuiEnricher;
import nc.item.NCItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;

/** NEI recipes for item + fluid Enricher conversions. */
public class EnricherRecipeHandler extends TemplateRecipeHandler {

	public class EnricherPair extends TemplateRecipeHandler.CachedRecipe {
		private final EnricherRecipe recipe;
		private final PositionedStack itemInput;
		private final PositionedStack fluidInput;
		private final PositionedStack output;

		public EnricherPair(EnricherRecipe recipe) {
			super();
			this.recipe = recipe;
			itemInput = new PositionedStack(recipe.itemInputs(), 46, 35);
			fluidInput = new PositionedStack(fluidDisplayStack(recipe.input().getFluid()), 66, 35);
			output = new PositionedStack(fluidDisplayStack(recipe.output().getFluid()), 126, 34);
		}

		@Override
		public List<PositionedStack> getIngredients() {
			return getCycledIngredients(EnricherRecipeHandler.this.cycleticks / 24,
				Arrays.asList(new PositionedStack[] {itemInput, fluidInput}));
		}

		@Override
		public PositionedStack getResult() {
			return output;
		}
	}

	@Override
	public void loadTransferRects() {
		transferRects.add(new RecipeTransferRect(new Rectangle(82, 37, 38, 16), "enriching", new Object[0]));
	}

	@Override
	public Class<? extends GuiContainer> getGuiClass() {
		return GuiEnricher.class;
	}

	@Override
	public String getRecipeName() {
		return nc.util.NCChat.text("tile.enricherIdle.name");
	}

	@Override
	public void loadCraftingRecipes(String outputId, Object... results) {
		if (outputId.equals("enriching") && getClass() == EnricherRecipeHandler.class) {
			addAllRecipes();
		} else {
			super.loadCraftingRecipes(outputId, results);
		}
	}

	@Override
	public void loadCraftingRecipes(ItemStack result) {
		if (result == null) return;
		for (EnricherRecipe recipe : EnricherRecipes.instance().fluidRecipes()) {
			if (sameType(result, fluidDisplayStack(recipe.output().getFluid()))) arecipes.add(new EnricherPair(recipe));
		}
	}

	@Override
	public void loadUsageRecipes(String inputId, Object... ingredients) {
		if (inputId.equals("enriching") && getClass() == EnricherRecipeHandler.class) {
			addAllRecipes();
		} else {
			super.loadUsageRecipes(inputId, ingredients);
		}
	}

	@Override
	public void loadUsageRecipes(ItemStack ingredient) {
		if (ingredient == null) return;
		for (EnricherRecipe recipe : EnricherRecipes.instance().fluidRecipes()) {
			if (recipe.matchesItem(ingredient, false)
					|| sameType(ingredient, fluidDisplayStack(recipe.input().getFluid()))) {
				arecipes.add(new EnricherPair(recipe));
			}
		}
	}

	@Override
	public String getGuiTexture() {
		return "nc:textures/gui/enricher.png";
	}

	@Override
	public void drawExtras(int recipeIndex) {
		EnricherPair pair = (EnricherPair) arecipes.get(recipeIndex);
		FluidStack input = pair.recipe.input();
		FluidStack output = pair.recipe.output();
		String inputAmount = input.amount + " mB";
		String outputAmount = output.amount + " mB";
		FontRenderer font = Minecraft.getMinecraft().fontRenderer;
		font.drawString(inputAmount, 78 - font.getStringWidth(inputAmount) / 2, 56, 4210752);
		font.drawString(outputAmount, 128 - font.getStringWidth(outputAmount) / 2, 56, 4210752);
	}

	private void addAllRecipes() {
		for (EnricherRecipe recipe : EnricherRecipes.instance().fluidRecipes()) arecipes.add(new EnricherPair(recipe));
	}

	/** NEI 1.7 has no fluid ingredient widget, so show the registered fluid block. */
	private static ItemStack fluidDisplayStack(Fluid fluid) {
		if (fluid == null) return new ItemStack(Items.bucket);
		if (fluid == FluidRegistry.WATER) return new ItemStack(Items.water_bucket);
		if (fluid == NuclearCraft.liquidHelium && NCItems.bucketLiquidHelium != null) {
			return new ItemStack(NCItems.bucketLiquidHelium);
		}
		if (fluid.getBlock() != null) return new ItemStack(fluid.getBlock());
		return new ItemStack(Items.bucket);
	}

	private static boolean sameType(ItemStack first, ItemStack second) {
		return first != null && second != null && first.getItem() == second.getItem()
			&& first.getItemDamage() == second.getItemDamage();
	}
}
