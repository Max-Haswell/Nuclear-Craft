package nc.crafting.recipe;

import net.minecraft.item.ItemStack;

/**
 * Один выход рецепта: предмет, количество и шанс появления.
 *
 * Шанс нужен для побочных продуктов (например, «с 25% выпадет пыль»),
 * которых в старой системе не было вовсе.
 */
public final class RecipeOutput {
	
	private final ItemStack stack;
	private final int amount;
	private final float chance;
	
	private RecipeOutput(ItemStack stack, int amount, float chance) {
		this.stack = stack == null ? null : stack.copy();
		this.amount = amount;
		this.chance = chance;
	}
	
	public static RecipeOutput of(ItemStack stack) {
		return new RecipeOutput(stack, stack == null ? 0 : stack.stackSize, 1F);
	}
	
	public static RecipeOutput of(ItemStack stack, int amount) {
		return new RecipeOutput(stack, amount, 1F);
	}
	
	public static RecipeOutput chance(ItemStack stack, int amount, float chance) {
		return new RecipeOutput(stack, amount, chance);
	}
	
	public ItemStack stack() { return stack == null ? null : stack.copy(); }
	
	public int amount() { return amount; }
	
	public float chance() { return chance; }
	
	/** Выдать результат или null, если шанс не выпал. */
	public ItemStack roll(float roll) {
		if (stack == null || chance <= 0F || roll >= chance) return null;
		ItemStack out = stack.copy();
		out.stackSize = amount;
		return out;
	}
	
	@Override
	public String toString() {
		if (stack == null) return "<пусто>";
		StringBuilder sb = new StringBuilder();
		sb.append(stack.getItem().getUnlocalizedName()).append(':').append(stack.getItemDamage()).append('×').append(amount);
		if (chance < 1F) sb.append(" @").append(Math.round(chance * 100)).append('%');
		return sb.toString();
	}
}
