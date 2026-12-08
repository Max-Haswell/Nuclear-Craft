package nc.crafting.nei;

import java.awt.Rectangle;
import java.util.Arrays;
import java.util.List;

import nc.block.NCBlocks;
import nc.gui.multiblock.GuiHeatExchanger;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.ItemStack;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;

/**
 * Справка NEI для теплообменника.
 *
 * Рецепта как такового нет — есть цепочка «пар -> энергия + конденсат».
 * В 2.19d такая справка тоже отдельная страница: слева то, что подают,
 * справа контроллер, а в интерфейсе видно, сколько пара и конденсата.
 *
 * Содержимое страницы намеренно простое: NEI не умеет рисовать жидкости
 * без контейнера, поэтому показываем блоки, из которых собирается корпус.
 */
public class HeatExchangerRecipeHandler extends TemplateRecipeHandler {
	
	public class ExchangerPair extends TemplateRecipeHandler.CachedRecipe {
		PositionedStack input;
		PositionedStack result;
		
		public ExchangerPair(Object input, Object result) {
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
		transferRects.add(new RecipeTransferRect(new Rectangle(70, 25, 24, 18), "heatExchanger", new Object[0]));
	}
	
	public Class<? extends GuiContainer> getGuiClass() {
		return GuiHeatExchanger.class;
	}
	
	public String getRecipeName() {
		return nc.util.NCChat.text("tile.heatExchangerIdle.name");
	}
	
	public String getGuiTexture() {
		return "nc:textures/gui/heatExchangerNEI.png";
	}
	
	public void loadCraftingRecipes(String outputId, Object... results) {
		if (outputId.equals("heatExchanger") && getClass() == HeatExchangerRecipeHandler.class) {
			// Один «рецепт»: корпус из блоков реактора плюс блок меди в основании.
			this.arecipes.add(new ExchangerPair(new ItemStack(NCBlocks.reactorBlock, 48),
				new ItemStack(NCBlocks.heatExchangerIdle)));
			this.arecipes.add(new ExchangerPair(new ItemStack(NCBlocks.reactorBlock, 8),
				new ItemStack(NCBlocks.reactorBlock, 1)));
		} else {
			super.loadCraftingRecipes(outputId, results);
		}
	}
	
	public void loadCraftingRecipes(ItemStack result) {
		if (result != null && result.getItem() == net.minecraft.item.Item.getItemFromBlock(NCBlocks.heatExchangerIdle)) {
			loadCraftingRecipes("heatExchanger");
		}
	}
	
	public void loadUsageRecipes(ItemStack ingredient) {
		if (ingredient != null && ingredient.getItem() == net.minecraft.item.Item.getItemFromBlock(NCBlocks.reactorBlock)) {
			loadCraftingRecipes("heatExchanger");
		}
	}
}
