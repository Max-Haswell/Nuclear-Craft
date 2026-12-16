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
	private final boolean chancePerItem;
	
	private RecipeOutput(ItemStack stack, int amount, float chance, boolean chancePerItem) {
		this.stack = stack == null ? null : stack.copy();
		this.amount = amount;
		this.chance = chance;
		this.chancePerItem = chancePerItem;
	}
	
	public static RecipeOutput of(ItemStack stack) {
		return new RecipeOutput(stack, stack == null ? 0 : stack.stackSize, 1F, false);
	}
	
	public static RecipeOutput of(ItemStack stack, int amount) {
		return new RecipeOutput(stack, amount, 1F, false);
	}
	
	/** The whole stack is produced with the supplied probability. */
	public static RecipeOutput chance(ItemStack stack, int amount, float chance) {
		return new RecipeOutput(stack, amount, chance, false);
	}

	/** Each item in the maximum stack independently uses the supplied probability. */
	public static RecipeOutput chanceEach(ItemStack stack, int maxAmount, float chance) {
		return new RecipeOutput(stack, maxAmount, chance, true);
	}
	
	public ItemStack stack() { return stack == null ? null : stack.copy(); }
	
	public int amount() { return amount; }
	
	public float chance() { return chance; }

	public boolean chancePerItem() { return chancePerItem; }
	
	/** Roll a whole-stack chance; per-item outputs must use the Random overload. */
	public ItemStack roll(float roll) {
		if (chancePerItem) throw new IllegalStateException("Per-item chance outputs require a Random");
		if (stack == null || chance <= 0F || roll >= chance) return null;
		ItemStack out = stack.copy();
		out.stackSize = amount;
		return out;
	}

	/** Roll a whole-stack chance or an independent binomial chance for each item. */
	public ItemStack roll(java.util.Random random) {
		if (stack == null || chance <= 0F) return null;
		if (random == null) random = new java.util.Random();
		if (!chancePerItem) return roll(random.nextFloat());
		int resultAmount = 0;
		for (int i = 0; i < amount; i++) {
			if (random.nextFloat() < chance) resultAmount++;
		}
		if (resultAmount <= 0) return null;
		ItemStack out = stack.copy();
		out.stackSize = resultAmount;
		return out;
	}
	
	@Override
	public String toString() {
		if (stack == null) return "<пусто>";
		StringBuilder sb = new StringBuilder();
		sb.append(stack.getItem().getUnlocalizedName()).append(':').append(stack.getItemDamage()).append('×').append(amount);
		if (chance < 1F) sb.append(" @").append(Math.round(chance * 100)).append('%')
			.append(chancePerItem ? " per item" : "");
		return sb.toString();
	}
}
