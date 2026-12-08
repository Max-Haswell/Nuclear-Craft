package nc.crafting.nei;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import nc.block.NCBlocks;
import nc.gui.turbine.GuiTurbine;
import nc.turbine.TurbineShaft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.ItemStack;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;

/**
 * Справка NEI для турбины.
 *
 * Рецептов у турбины нет — есть зависимость «длина вала -> мощность».
 * В 2.19d такая справка тоже показывается отдельной страницей, поэтому
 * здесь перечислены все длины вала от одной до восьми лопаток.
 */
public class TurbineRecipeInfoHandler extends TemplateRecipeHandler {
	
	public class ShaftPair extends TemplateRecipeHandler.CachedRecipe {
		PositionedStack input;
		PositionedStack result;
		
		public ShaftPair(Object input, Object result) {
			super();
			this.input = new PositionedStack(input, 40, 26);
			this.result = new PositionedStack(result, 106, 26);
		}
		
		public List<PositionedStack> getIngredients() {
			return getCycledIngredients(cycleticks / 24, Arrays.asList(new PositionedStack[] { this.input }));
		}
		
		public PositionedStack getResult() {
			return this.result;
		}
	}
	
	public void loadTransferRects() {
		transferRects.add(new RecipeTransferRect(new Rectangle(70, 25, 24, 18), "turbine", new Object[0]));
	}
	
	public Class<? extends GuiContainer> getGuiClass() {
		return GuiTurbine.class;
	}
	
	public String getRecipeName() {
		return nc.util.NCChat.text("tile.turbineIdle.name");
	}
	
	public String getGuiTexture() {
		return "nc:textures/gui/reactionGenerator.png";
	}
	
	public void loadCraftingRecipes(String outputId, Object... results) {
		if (outputId.equals("turbine") && getClass() == TurbineRecipeInfoHandler.class) {
			for (int blades = 1; blades <= TurbineShaft.MAX_LENGTH; blades++) {
				this.arecipes.add(new ShaftPair(new ItemStack(NCBlocks.turbineBlade, blades),
					new ItemStack(NCBlocks.turbineIdle)));
			}
		} else {
			super.loadCraftingRecipes(outputId, results);
		}
	}
	
	public void loadCraftingRecipes(ItemStack result) {
		if (result != null && result.getItem() == net.minecraft.item.Item.getItemFromBlock(NCBlocks.turbineIdle)) {
			for (int blades = 1; blades <= TurbineShaft.MAX_LENGTH; blades++) {
				this.arecipes.add(new ShaftPair(new ItemStack(NCBlocks.turbineBlade, blades), new ItemStack(NCBlocks.turbineIdle)));
			}
		}
	}
	
	/** В справке NEI есть подсказка, сколько RF даёт каждый вариант вала. */
	public void loadUsageRecipes(ItemStack ingredient) {
		if (ingredient != null && ingredient.getItem() == net.minecraft.item.Item.getItemFromBlock(NCBlocks.turbineBlade)) {
			loadCraftingRecipes(new ItemStack(NCBlocks.turbineIdle));
		}
	}
}
