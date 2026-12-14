package nc.crafting.nei;

import java.awt.Rectangle;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import nc.crafting.machine.DecayGeneratorRecipes;
import nc.crafting.recipe.MachineRecipe;
import nc.crafting.recipe.RecipeInput;
import nc.crafting.recipe.RecipeOutput;
import nc.gui.generator.GuiDecayGenerator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;

/** NEI page for Decay Generator recipes, including per-fuel time and RF/t. */
public class DecayGeneratorRecipeHandler extends TemplateRecipeHandler {

	public class DecayPair extends TemplateRecipeHandler.CachedRecipe {
		private final MachineRecipe recipe;
		private final PositionedStack input;
		private final PositionedStack result;

		public DecayPair(MachineRecipe recipe) {
			super();
			this.recipe = recipe;
			RecipeInput recipeInput = recipe.inputs().get(0);
			RecipeOutput recipeOutput = recipe.outputs().get(0);
			input = new PositionedStack(recipeInput.variants(), 56, 35);
			result = new PositionedStack(recipeOutput.stack(), 104, 35);
		}

		@Override
		public List<PositionedStack> getIngredients() {
			return getCycledIngredients(DecayGeneratorRecipeHandler.this.cycleticks / 24,
				Arrays.asList(new PositionedStack[] { input }));
		}

		@Override
		public PositionedStack getResult() {
			return result;
		}
	}

	@Override
	public void loadTransferRects() {
		transferRects.add(new RecipeTransferRect(new Rectangle(74, 34, 24, 18), "decay", new Object[0]));
	}

	@Override
	public Class<? extends GuiContainer> getGuiClass() {
		return GuiDecayGenerator.class;
	}

	@Override
	public String getRecipeName() {
		return nc.util.NCChat.text("tile.decayGeneratorIdle.name");
	}

	@Override
	public void loadCraftingRecipes(String outputId, Object... results) {
		if (outputId.equals("decay") && getClass() == DecayGeneratorRecipeHandler.class) {
			addAllRecipes();
		} else {
			super.loadCraftingRecipes(outputId, results);
		}
	}

	@Override
	public void loadCraftingRecipes(ItemStack result) {
		if (result == null) return;
		for (MachineRecipe recipe : DecayGeneratorRecipes.instance().recipes()) {
			for (RecipeOutput output : recipe.outputs()) {
				if (sameType(result, output.stack())) {
					arecipes.add(new DecayPair(recipe));
					break;
				}
			}
		}
	}

	@Override
	public void loadUsageRecipes(String inputId, Object... ingredients) {
		if (inputId.equals("decay") && getClass() == DecayGeneratorRecipeHandler.class) {
			addAllRecipes();
		} else {
			super.loadUsageRecipes(inputId, ingredients);
		}
	}

	@Override
	public void loadUsageRecipes(ItemStack ingredient) {
		if (ingredient == null) return;
		for (MachineRecipe recipe : DecayGeneratorRecipes.instance().recipes()) {
			for (RecipeInput input : recipe.inputs()) {
				if (matches(input, ingredient)) {
					arecipes.add(new DecayPair(recipe));
					break;
				}
			}
		}
	}

	@Override
	public String getGuiTexture() {
		return "nc:textures/gui/reactionGenerator.png";
	}

	@Override
	public void drawExtras(int recipeIndex) {
		drawProgressBar(3, 15, 176, 31, 16, 34, 240, 7);
		drawProgressBar(74, 23, 176, 14, 24, 16, 40, 0);
		DecayPair pair = (DecayPair) arecipes.get(recipeIndex);
		int ticks = pair.recipe.ticks() > 0 ? pair.recipe.ticks() : DecayGeneratorRecipes.DEFAULT_TICKS;
		String stats = String.format(Locale.US, "%.2f RF/t | %d %s",
			DecayGeneratorRecipes.instance().powerFor(pair.recipe), ticks, tickUnit());
		Minecraft.getMinecraft().fontRenderer.drawString(stats,
			88 - Minecraft.getMinecraft().fontRenderer.getStringWidth(stats) / 2, 65, 4210752);
	}

	private static String tickUnit() {
		String tickUnit = StatCollector.translateToLocal("gui.ticks");
		return "gui.ticks".equals(tickUnit) ? "ticks" : tickUnit;
	}

	private void addAllRecipes() {
		for (MachineRecipe recipe : DecayGeneratorRecipes.instance().recipes()) {
			arecipes.add(new DecayPair(recipe));
		}
	}

	private static boolean matches(RecipeInput input, ItemStack stack) {
		for (ItemStack variant : input.variants()) {
			if (sameType(variant, stack)) return true;
		}
		return false;
	}

	private static boolean sameType(ItemStack first, ItemStack second) {
		return first != null && second != null && first.getItem() == second.getItem()
			&& first.getItemDamage() == second.getItemDamage();
	}
}
