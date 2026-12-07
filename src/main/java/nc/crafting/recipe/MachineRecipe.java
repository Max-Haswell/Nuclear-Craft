package nc.crafting.recipe;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraft.item.ItemStack;

/**
 * Готовый рецепт машины: список входов (с шансами и пустыми позициями)
 * и список выходов (тоже с шансами).
 *
 * В старой системе рецепт был парой массивов Object[], поиск шёл перебором
 * всех записей, а шансов не существовало вовсе. Здесь у рецепта есть
 * нормальное представление и он умеет сам отвечать на вопросы машины.
 */
public final class MachineRecipe {
	
	private final List<RecipeInput> inputs;
	private final List<RecipeOutput> outputs;
	/** Время в тиках; 0 — использовать время машины по умолчанию. */
	private final int ticks;
	
	public MachineRecipe(List<RecipeInput> inputs, List<RecipeOutput> outputs, int ticks) {
		this.inputs = Collections.unmodifiableList(new ArrayList<RecipeInput>(inputs));
		this.outputs = Collections.unmodifiableList(new ArrayList<RecipeOutput>(outputs));
		this.ticks = ticks;
	}
	
	public List<RecipeInput> inputs() { return inputs; }
	
	public List<RecipeOutput> outputs() { return outputs; }
	
	public int ticks() { return ticks; }
	
	/**
	 * Подходит ли набор предметов под входы рецепта.
	 * @param slots содержимое входных слотов машины
	 */
	public boolean matches(ItemStack[] slots) {
		for (int i = 0; i < inputs.size(); i++) {
			RecipeInput in = inputs.get(i);
			if (in.isEmpty()) continue;
			ItemStack stack = i < slots.length ? slots[i] : null;
			if (!in.matches(stack)) return false;
			if (stack != null && stack.stackSize < in.amount()) return false;
		}
		return true;
	}
	
	/** Какой вход израсходуется этим предметом (-1, если никакой). */
	public int inputIndex(ItemStack stack) {
		for (int i = 0; i < inputs.size(); i++) {
			if (!inputs.get(i).isEmpty() && inputs.get(i).matches(stack)) return i;
		}
		return -1;
	}
	
	/**
	 * Посчитать результат крафта: для каждого выхода отдельный бросок.
	 * @param random генератор случайных чисел
	 */
	public ItemStack[] results(java.util.Random random) {
		List<ItemStack> out = new ArrayList<ItemStack>();
		for (int i = 0; i < outputs.size(); i++) {
			RecipeOutput o = outputs.get(i);
			ItemStack stack = o.roll(random == null ? 0F : random.nextFloat());
			if (stack != null) out.add(stack);
		}
		return out.toArray(new ItemStack[out.size()]);
	}
	
	/** Все возможные результаты без учёта шансов (для NEI и подсказок). */
	public List<ItemStack> allResults() {
		List<ItemStack> out = new ArrayList<ItemStack>();
		for (int i = 0; i < outputs.size(); i++) {
			ItemStack stack = outputs.get(i).stack();
			if (stack != null) {
				stack.stackSize = outputs.get(i).amount();
				out.add(stack);
			}
		}
		return out;
	}
	
	@Override
	public String toString() {
		return inputs + " -> " + outputs;
	}
}
