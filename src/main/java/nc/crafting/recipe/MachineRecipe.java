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
	private List<RecipeOutput> outputs;
	/** Время в тиках; 0 — использовать время машины по умолчанию. */
	private final int ticks;
	
	public MachineRecipe(List<RecipeInput> inputs, List<RecipeOutput> outputs, int ticks) {
		this.inputs = Collections.unmodifiableList(new ArrayList<RecipeInput>(inputs));
		this.outputs = Collections.unmodifiableList(new ArrayList<RecipeOutput>(outputs));
		this.ticks = ticks;
	}
	
	public List<RecipeInput> inputs() { return inputs; }
	
	public List<RecipeOutput> outputs() { return outputs; }

	/** Add an alternative item to every input containing one of the source stacks. */
	public boolean addInputVariant(ItemStack[] sources, ItemStack variant) {
		boolean changed = false;
		for (int i = 0; i < inputs.size(); i++) {
			RecipeInput input = inputs.get(i);
			if (input.isEmpty() || !containsAny(input.variants(), sources)) continue;
			if (input.addVariant(variant)) changed = true;
		}
		return changed;
	}

	/** Replace matching outputs while preserving their amounts and probabilities. */
	public boolean replaceOutput(ItemStack source, ItemStack replacement) {
		if (source == null) return false;
		return replaceOutput(new ItemStack[] {source}, replacement);
	}

	/** Replace any output matching a source variant, preserving amount and chance. */
	public boolean replaceOutput(ItemStack[] sources, ItemStack replacement) {
		if (sources == null || replacement == null) return false;
		List<RecipeOutput> revised = null;
		for (int i = 0; i < outputs.size(); i++) {
			RecipeOutput output = outputs.get(i);
			ItemStack stack = output.stack();
			if (!matchesAny(stack, sources)) continue;
			if (revised == null) revised = new ArrayList<RecipeOutput>(outputs);
			ItemStack mapped = replacement.copy();
			mapped.stackSize = output.amount();
			if (stack != null && stack.hasTagCompound()) {
				mapped.setTagCompound((net.minecraft.nbt.NBTTagCompound) stack.getTagCompound().copy());
			}
			if (output.chancePerItem()) {
				revised.set(i, RecipeOutput.chanceEach(mapped, output.amount(), output.chance()));
			} else if (output.chance() < 1F) {
				revised.set(i, RecipeOutput.chance(mapped, output.amount(), output.chance()));
			} else {
				revised.set(i, RecipeOutput.of(mapped, output.amount()));
			}
		}
		if (revised == null) return false;
		outputs = Collections.unmodifiableList(revised);
		return true;
	}

	/** Whether any guaranteed or chance output matches this exact item variant. */
	public boolean hasOutput(ItemStack stack) {
		if (stack == null) return false;
		for (int i = 0; i < outputs.size(); i++) {
			ItemStack output = outputs.get(i).stack();
			if (sameType(output, stack)) return true;
		}
		return false;
	}
	
	public int ticks() { return ticks; }

	private static boolean containsAny(ItemStack[] variants, ItemStack[] sources) {
		if (variants == null || sources == null) return false;
		for (int i = 0; i < variants.length; i++) {
			if (matchesAny(variants[i], sources)) return true;
		}
		return false;
	}

	private static boolean matchesAny(ItemStack stack, ItemStack[] sources) {
		if (stack == null || sources == null) return false;
		for (int i = 0; i < sources.length; i++) {
			ItemStack source = sources[i];
			if (source != null && source.getItem() == stack.getItem()
					&& (source.getItemDamage() == net.minecraftforge.oredict.OreDictionary.WILDCARD_VALUE
						|| source.getItemDamage() == stack.getItemDamage())) return true;
		}
		return false;
	}

	private static boolean sameType(ItemStack first, ItemStack second) {
		return first != null && second != null && first.getItem() == second.getItem()
			&& first.getItemDamage() == second.getItemDamage();
	}
	
	/**
	 * Подходит ли набор предметов под входы рецепта.
	 * @param slots содержимое входных слотов машины
	 */
	public boolean matches(ItemStack[] slots) {
		if (slots == null) return false;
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
			ItemStack stack = o.roll(random);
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
