package nc.crafting.nei;

import java.awt.Rectangle;
import java.util.Arrays;
import java.util.List;

import nc.NuclearCraft;
import nc.crafting.machine.InfuserRecipes;
import nc.crafting.machine.InfuserRecipes.FluidRecipe;
import nc.gui.machine.GuiInfuser;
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

/** NEI-представление предметно-жидкостных рецептов инфузера. */
public class InfuserRecipeHandler extends TemplateRecipeHandler {

	public class InfusingPair extends TemplateRecipeHandler.CachedRecipe {
		private final FluidRecipe recipe;
		private final PositionedStack itemInput;
		private final PositionedStack fluidInput;
		private final PositionedStack result;

		public InfusingPair(FluidRecipe recipe) {
			super();
			this.recipe = recipe;
			itemInput = new PositionedStack(recipe.itemInputs(), 51, 24);
			fluidInput = new PositionedStack(fluidDisplayStack(recipe.input().getFluid()), 51, 45);
			result = new PositionedStack(recipe.output(), 111, 24);
		}

		@Override
		public List<PositionedStack> getIngredients() {
			return getCycledIngredients(InfuserRecipeHandler.this.cycleticks / 24,
				Arrays.asList(new PositionedStack[] {itemInput, fluidInput}));
		}

		@Override
		public PositionedStack getResult() {
			return result;
		}
	}

	@Override
	public void loadTransferRects() {
		transferRects.add(new RecipeTransferRect(new Rectangle(74, 23, 24, 18), "infusing", new Object[0]));
	}

	@Override
	public Class<? extends GuiContainer> getGuiClass() {
		return GuiInfuser.class;
	}

	@Override
	public String getRecipeName() {
		return nc.util.NCChat.text("tile.infuserIdle.name");
	}

	@Override
	public void loadCraftingRecipes(String outputId, Object... results) {
		if (outputId.equals("infusing") && getClass() == InfuserRecipeHandler.class) {
			addAllRecipes();
		} else {
			super.loadCraftingRecipes(outputId, results);
		}
	}

	@Override
	public void loadCraftingRecipes(ItemStack output) {
		if (output == null) return;
		for (FluidRecipe recipe : InfuserRecipes.instance().fluidRecipes()) {
			if (sameType(output, recipe.output())) arecipes.add(new InfusingPair(recipe));
		}
	}

	@Override
	public void loadUsageRecipes(String inputId, Object... ingredients) {
		if (inputId.equals("infusing") && getClass() == InfuserRecipeHandler.class) {
			addAllRecipes();
		} else {
			super.loadUsageRecipes(inputId, ingredients);
		}
	}

	@Override
	public void loadUsageRecipes(ItemStack ingredient) {
		if (ingredient == null) return;
		for (FluidRecipe recipe : InfuserRecipes.instance().fluidRecipes()) {
			FluidStack fluid = recipe.input();
			if (recipe.matchesItem(ingredient) || sameType(ingredient, fluidDisplayStack(fluid.getFluid()))) {
				arecipes.add(new InfusingPair(recipe));
			}
		}
	}

	@Override
	public String getGuiTexture() {
		return "nc:textures/gui/hastenerNEI.png";
	}

	@Override
	public void drawExtras(int recipeIndex) {
		drawProgressBar(3, 15, 176, 31, 16, 34, 240, 7);
		drawProgressBar(74, 23, 176, 14, 24, 16, 40, 0);
		InfusingPair pair = (InfusingPair) arecipes.get(recipeIndex);
		String amount = pair.recipe.input().amount + " mB";
		FontRenderer font = Minecraft.getMinecraft().fontRenderer;
		font.drawString(amount, 59 - font.getStringWidth(amount) / 2, 64, 4210752);
	}

	private void addAllRecipes() {
		for (FluidRecipe recipe : InfuserRecipes.instance().fluidRecipes()) {
			arecipes.add(new InfusingPair(recipe));
		}
	}

	/** В NEI 1.7 жидкость показывается её ведром или блоком. */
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
