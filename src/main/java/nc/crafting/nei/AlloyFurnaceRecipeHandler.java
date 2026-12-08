package nc.crafting.nei;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import nc.crafting.machine.AlloyFurnaceRecipes;
import nc.gui.machine.GuiAlloyFurnace;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.ItemStack;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;

/**
 * Страница NEI для плавильной печи.
 *
 * В рецептах машины каждый сплав записан дважды — в обоих порядках слотов,
 * потому что машина не умеет «переставлять» входы. Игроку показывать оба
 * порядка незачем, поэтому здесь записи-зеркала отсеиваются по набору
 * предметов, а не по их позициям.
 */
public class AlloyFurnaceRecipeHandler extends TemplateRecipeHandler {
	
	public class AlloyPair extends TemplateRecipeHandler.CachedRecipe {
		PositionedStack input;
		PositionedStack input2;
		PositionedStack result;
		
		public AlloyPair(Object input, Object input2, Object result) {
			super();
			// Позиции совпадают со слотами окна машины: фоном служит та же
			// текстура ГУИ, поэтому NEI ничего не сдвигает.
			this.input = new PositionedStack(input, 56, 17);
			this.input2 = new PositionedStack(input2, 56, 53);
			this.result = new PositionedStack(result, 116, 35);
		}
		
		public List<PositionedStack> getIngredients() {
			return getCycledIngredients(AlloyFurnaceRecipeHandler.this.cycleticks / 24,
				Arrays.asList(new PositionedStack[] { this.input, this.input2 }));
		}
		
		public PositionedStack getResult() {
			return this.result;
		}
	}
	
	public void loadTransferRects() {
		transferRects.add(new RecipeTransferRect(new Rectangle(76, 30, 30, 24), "alloying", new Object[0]));
	}
	
	public Class<? extends GuiContainer> getGuiClass() {
		return GuiAlloyFurnace.class;
	}
	
	public String getRecipeName() {
		return nc.util.NCChat.text("tile.alloyFurnaceIdle.name");
	}
	
	public void loadCraftingRecipes(String outputId, Object... results) {
		if (outputId.equals("alloying") && getClass() == AlloyFurnaceRecipeHandler.class) {
			Map<Object[], Object[]> recipes = AlloyFurnaceRecipes.instance().getRecipes();
			Set<String> seen = new HashSet<String>();
			for (Map.Entry<Object[], Object[]> recipe : recipes.entrySet()) {
				if (!seen.add(signature(recipe.getKey()))) continue;
				this.arecipes.add(new AlloyPair(recipe.getKey()[0], recipe.getKey()[1], recipe.getValue()[0]));
			}
		} else {
			super.loadCraftingRecipes(outputId, results);
		}
	}
	
	public void loadCraftingRecipes(ItemStack result) {
		Map<Object[], Object[]> recipes = AlloyFurnaceRecipes.instance().getRecipes();
		Set<String> seen = new HashSet<String>();
		for (Map.Entry<Object[], Object[]> recipe : recipes.entrySet()) {
			if (AlloyFurnaceRecipes.instance().containsStack(result, recipe.getValue(), false) == -1) continue;
			if (!seen.add(signature(recipe.getKey()))) continue;
			this.arecipes.add(new AlloyPair(recipe.getKey()[0], recipe.getKey()[1], recipe.getValue()[0]));
		}
	}
	
	public void loadUsageRecipes(String inputId, Object... ingredients) {
		if (inputId.equals("alloying") && getClass() == AlloyFurnaceRecipeHandler.class) {
			loadCraftingRecipes("alloying", new Object[0]);
		} else {
			super.loadUsageRecipes(inputId, ingredients);
		}
	}
	
	public void loadUsageRecipes(ItemStack ingredient) {
		Map<Object[], Object[]> recipes = AlloyFurnaceRecipes.instance().getRecipes();
		Set<String> seen = new HashSet<String>();
		for (Map.Entry<Object[], Object[]> recipe : recipes.entrySet()) {
			if (AlloyFurnaceRecipes.instance().containsStack(ingredient, recipe.getKey(), false) == -1) continue;
			if (!seen.add(signature(recipe.getKey()))) continue;
			this.arecipes.add(new AlloyPair(recipe.getKey()[0], recipe.getKey()[1], recipe.getValue()[0]));
		}
	}
	
	public String getGuiTexture() {
		return "nc:textures/gui/alloyFurnace.png";
	}
	
	public void drawExtras(int recipe) {
		// Стрелка процесса: спрайт лежит в правой части той же текстуры.
		drawProgressBar(79, 34, 176, 20, 24, 16, 40, 0);
	}
	
	/**
	 * Подпись рецепта без учёта порядка входов: набор предметов + выход.
	 * Два зеркальных рецепта дают одинаковую подпись, поэтому второй
	 * отбрасывается.
	 */
	private String signature(Object[] key) {
		List<String> items = new ArrayList<String>();
		for (int i = 0; i < key.length && i < 2; i++) {
			ItemStack stack = firstStack(key[i]);
			items.add(stack == null ? "?" : stack.getItem().getUnlocalizedName() + ":" + stack.getItemDamage());
		}
		java.util.Collections.sort(items);
		StringBuilder builder = new StringBuilder();
		for (String item : items) builder.append(item).append('|');
		return builder.toString();
	}
	
	private ItemStack firstStack(Object obj) {
		if (obj instanceof ItemStack) return (ItemStack) obj;
		if (obj instanceof ItemStack[]) {
			ItemStack[] variants = (ItemStack[]) obj;
			for (int i = 0; i < variants.length; i++) {
				if (variants[i] != null) return variants[i];
			}
		}
		return null;
	}
}
