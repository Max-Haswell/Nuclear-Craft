package nc.crafting;

import java.util.Iterator;
import java.util.List;
import java.util.Map;

import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.item.crafting.IRecipe;

/**
 * Удаление рецептов из верстака и печи.
 *
 * В 1.7.10 нет штатного API для удаления: список рецептов открыт, поэтому
 * проходим по нему и выкидываем всё, что даёт указанный предмет. Заодно
 * чистим печь — иначе «уберите рецепт» работало бы только наполовину.
 */
public class RecipeRemover {

	@SuppressWarnings("unchecked")
	public static void remove(ItemStack output) {
		if (output == null) return;
		// Верстак: любой рецепт, чей результат совпадает по предмету и мете.
		List<IRecipe> recipes = CraftingManager.getInstance().getRecipeList();
		Iterator<IRecipe> iterator = recipes.iterator();
		while (iterator.hasNext()) {
			IRecipe recipe = iterator.next();
			if (recipe == null) continue;
			ItemStack result = recipe.getRecipeOutput();
			if (matches(result, output)) iterator.remove();
		}
		// Печь.
		Map<ItemStack, ItemStack> smelting = FurnaceRecipes.smelting().getSmeltingList();
		Iterator<Map.Entry<ItemStack, ItemStack>> smelt = smelting.entrySet().iterator();
		while (smelt.hasNext()) {
			Map.Entry<ItemStack, ItemStack> entry = smelt.next();
			if (matches(entry.getValue(), output)) smelt.remove();
		}
	}

	private static boolean matches(ItemStack candidate, ItemStack target) {
		if (candidate == null || target == null) return false;
		if (candidate.getItem() != target.getItem()) return false;
		// Метаданные -1 или 32767 у цели означают «любая».
		int wanted = target.getItemDamage();
		return wanted == -1 || wanted == 32767 || candidate.getItemDamage() == wanted;
	}

	/** Есть ли рецепт, дающий этот предмет: для отчёта в логе. */
	public static boolean hasRecipe(ItemStack output) {
		if (output == null) return false;
		List<IRecipe> recipes = CraftingManager.getInstance().getRecipeList();
		for (int i = 0; i < recipes.size(); i++) {
			IRecipe recipe = recipes.get(i);
			if (recipe != null && matches(recipe.getRecipeOutput(), output)) return true;
		}
		return false;
	}

	/** Для отладки: сколько рецептов верстака сейчас зарегистрировано. */
	public static int recipeCount() {
		return CraftingManager.getInstance().getRecipeList().size();
	}
}
