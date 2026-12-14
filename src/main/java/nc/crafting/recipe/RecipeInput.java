package nc.crafting.recipe;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

/**
 * Один вход рецепта: набор допустимых предметов и количество.
 *
 * В отличие от старой реализации, вход может быть пустым (тогда позиция
 * просто не участвует в проверке) и может задавать шанс — например,
 * «иногда этот компонент расходуется».
 */
public final class RecipeInput {
	
	/** Допустимые варианты предмета. Пустой массив — позиция не важна. */
	private ItemStack[] variants;
	private final int amount;
	private final float chance;
	
	private RecipeInput(ItemStack[] variants, int amount, float chance) {
		this.variants = variants == null ? new ItemStack[0] : variants;
		this.amount = amount;
		this.chance = chance;
	}
	
	public static RecipeInput of(ItemStack... variants) {
		int amount = variants.length > 0 && variants[0] != null ? variants[0].stackSize : 1;
		return new RecipeInput(variants, amount, 1F);
	}
	
	public static RecipeInput of(int amount, ItemStack... variants) {
		return new RecipeInput(variants, amount, 1F);
	}
	
	/** Вход, который расходуется не всегда (например, катализатор). */
	public static RecipeInput chance(float chance, ItemStack... variants) {
		int amount = variants.length > 0 && variants[0] != null ? variants[0].stackSize : 1;
		return new RecipeInput(variants, amount, chance);
	}
	
	/** Позиция без предмета: проверка всегда проходит. */
	public static RecipeInput empty() {
		return new RecipeInput(null, 0, 0F);
	}
	
	public ItemStack[] variants() { return variants; }

	/** Whether this input already accepts the supplied item and metadata. */
	public boolean contains(ItemStack stack) {
		if (stack == null) return false;
		for (int i = 0; i < variants.length; i++) {
			ItemStack variant = variants[i];
			if (variant != null && variant.getItem() == stack.getItem()
					&& (variant.getItemDamage() == OreDictionary.WILDCARD_VALUE
						|| variant.getItemDamage() == stack.getItemDamage())) return true;
		}
		return false;
	}

	/**
	 * Add a late Ore Dictionary variant without changing the recipe's required
	 * amount or its existing alternatives. This is used for optional mods whose
	 * Ore Dictionary entries may be registered after NC's machine recipes.
	 */
	public boolean addVariant(ItemStack stack) {
		if (stack == null || stack.getItem() == null || contains(stack)) return false;
		ItemStack[] extended = new ItemStack[variants.length + 1];
		for (int i = 0; i < variants.length; i++) {
			extended[i] = variants[i];
		}
		extended[variants.length] = stack.copy();
		extended[variants.length].stackSize = amount;
		variants = extended;
		return true;
	}
	
	public int amount() { return amount; }
	
	public float chance() { return chance; }
	
	public boolean isEmpty() { return variants.length == 0; }
	
	/** Подходит ли предмет под этот вход (без учёта количества). */
	public boolean matches(ItemStack stack) {
		if (isEmpty()) return true;
		if (stack == null) return false;
		for (int i = 0; i < variants.length; i++) {
			ItemStack v = variants[i];
			if (v == null) continue;
			if (v.getItem() == stack.getItem() && (v.getItemDamage() == OreDictionary.WILDCARD_VALUE
					|| v.getItemDamage() == stack.getItemDamage())) return true;
		}
		return false;
	}
	
	/** Сколько таких предметов нужно. */
	public int required(ItemStack stack) {
		return matches(stack) ? amount : 0;
	}
	
	/**
	 * Сколько предмета будет израсходовано при одном крафте.
	 * Для шансовых входов результат случаен.
	 */
	public int consume(float roll) {
		return roll < chance ? amount : 0;
	}
	
	public List<ItemStack> display() {
		return new ArrayList<ItemStack>(Arrays.asList(variants));
	}
	
	@Override
	public String toString() {
		if (isEmpty()) return "<пусто>";
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < variants.length; i++) {
			if (i > 0) sb.append('/');
			ItemStack v = variants[i];
			sb.append(v == null ? "null" : v.getItem().getUnlocalizedName()).append(':').append(v == null ? 0 : v.getItemDamage());
		}
		sb.append('×').append(amount);
		if (chance < 1F) sb.append(" @").append(Math.round(chance * 100)).append('%');
		return sb.toString();
	}
}
