package nc.crafting.nei;

import java.awt.Rectangle;
import java.text.DecimalFormat;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import nc.crafting.machine.CrystallizerRecipes;
import nc.crafting.machine.CrystallizerRecipes.FluidRecipe;
import nc.gui.machine.GuiCrystallizer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;

/** NEI recipes for both the legacy item and 2.19d fluid Crystallizer modes. */
public class CrystallizerRecipeHandler extends TemplateRecipeHandler {

	public class CrystallizingPair extends TemplateRecipeHandler.CachedRecipe {
		private final PositionedStack input;
		private final PositionedStack result;
		private final FluidRecipe fluidRecipe;

		public CrystallizingPair(Object input, Object result) {
			this(input, result, null);
		}

		public CrystallizingPair(FluidRecipe recipe) {
			this(fluidDisplayStack(recipe.input().getFluid()), recipe.output(), recipe);
		}

		private CrystallizingPair(Object input, Object result, FluidRecipe recipe) {
			super();
			this.input = new PositionedStack(input, 51, 24);
			this.result = new PositionedStack(result, 111, 24);
			this.fluidRecipe = recipe;
		}

		@Override
		public List<PositionedStack> getIngredients() {
			return getCycledIngredients(CrystallizerRecipeHandler.this.cycleticks / 24,
				Arrays.asList(new PositionedStack[] {input}));
		}

		@Override
		public PositionedStack getResult() {
			return result;
		}
	}

	@Override
	public void loadTransferRects() {
		transferRects.add(new RecipeTransferRect(new Rectangle(74, 23, 24, 18), "crystallizing", new Object[0]));
	}

	@Override
	public Class<? extends GuiContainer> getGuiClass() {
		return GuiCrystallizer.class;
	}

	@Override
	public String getRecipeName() {
		return nc.util.NCChat.text("tile.crystallizerIdle.name");
	}

	@Override
	public void loadCraftingRecipes(String outputId, Object... results) {
		if (outputId.equals("crystallizing") && getClass() == CrystallizerRecipeHandler.class) {
			addAllRecipes();
		} else {
			super.loadCraftingRecipes(outputId, results);
		}
	}

	@Override
	public void loadCraftingRecipes(ItemStack result) {
		if (result == null) return;
		Map<Object[], Object[]> recipes = CrystallizerRecipes.instance().getRecipes();
		for (Map.Entry<Object[], Object[]> recipe : recipes.entrySet()) {
			if (CrystallizerRecipes.instance().containsStack(result, recipe.getValue(), false) != -1) {
				arecipes.add(new CrystallizingPair(recipe.getKey()[0], recipe.getValue()[0]));
			}
		}
		for (FluidRecipe recipe : CrystallizerRecipes.instance().fluidRecipes()) {
			if (sameType(result, recipe.output())) arecipes.add(new CrystallizingPair(recipe));
		}
	}

	@Override
	public void loadUsageRecipes(String inputId, Object... ingredients) {
		if (inputId.equals("crystallizing") && getClass() == CrystallizerRecipeHandler.class) {
			addAllRecipes();
		} else {
			super.loadUsageRecipes(inputId, ingredients);
		}
	}

	@Override
	public void loadUsageRecipes(ItemStack ingredient) {
		if (ingredient == null) return;
		Map<Object[], Object[]> recipes = CrystallizerRecipes.instance().getRecipes();
		for (Map.Entry<Object[], Object[]> recipe : recipes.entrySet()) {
			if (CrystallizerRecipes.instance().containsStack(ingredient, recipe.getKey(), false) != -1) {
				arecipes.add(new CrystallizingPair(recipe.getKey()[0], recipe.getValue()[0]));
			}
		}
		for (FluidRecipe recipe : CrystallizerRecipes.instance().fluidRecipes()) {
			if (sameType(ingredient, fluidDisplayStack(recipe.input().getFluid()))) {
				arecipes.add(new CrystallizingPair(recipe));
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
		CrystallizingPair pair = (CrystallizingPair) arecipes.get(recipeIndex);
		if (pair.fluidRecipe != null) {
			FontRenderer font = Minecraft.getMinecraft().fontRenderer;
			String amount = pair.fluidRecipe.input().amount + " mB";
			font.drawString(amount, 59 - font.getStringWidth(amount) / 2, 56, 4210752);
			if (pair.fluidRecipe.radiation() > 0D) {
				String radiation = StatCollector.translateToLocalFormatted("nei.crystallizer.radiation",
					new DecimalFormat("0.##").format(pair.fluidRecipe.radiation()));
				font.drawString(radiation, 88 - font.getStringWidth(radiation) / 2, 67, 4210752);
			}
		}
	}

	private void addAllRecipes() {
		Map<Object[], Object[]> recipes = CrystallizerRecipes.instance().getRecipes();
		for (Map.Entry<Object[], Object[]> recipe : recipes.entrySet()) {
			arecipes.add(new CrystallizingPair(recipe.getKey()[0], recipe.getValue()[0]));
		}
		for (FluidRecipe recipe : CrystallizerRecipes.instance().fluidRecipes()) {
			arecipes.add(new CrystallizingPair(recipe));
		}
	}

	private static ItemStack fluidDisplayStack(Fluid fluid) {
		if (fluid == null) return new ItemStack(Items.bucket);
		if (fluid == FluidRegistry.WATER) return new ItemStack(Items.water_bucket);
		return fluid.getBlock() == null ? new ItemStack(Items.bucket) : new ItemStack(fluid.getBlock());
	}

	private static boolean sameType(ItemStack first, ItemStack second) {
		return first != null && second != null && first.getItem() == second.getItem()
			&& first.getItemDamage() == second.getItemDamage();
	}
}
