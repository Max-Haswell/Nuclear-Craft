package nc.crafting.machine;

import nc.crafting.NCRecipeHelper;
import net.minecraft.item.ItemStack;

/**
 * Рецепты процессора supercooler (2.19d).
 *
 * В апстриме это жидкостной процессор, но предметный каркас порта умеет
 * работать и с ним: вход/выход остаются предметами, а смысл операции —
 * разделение, синтез или формовка — сохраняется. Жидкости появятся позже,
 * когда в порте будет полноценный жидкостной слой; тогда рецепты добавятся
 * рядом, а предметные останутся как «ручной» режим.
 */
public class SupercoolerProcessorRecipes extends NCRecipeHelper {
	
	private static final SupercoolerProcessorRecipes recipes = new SupercoolerProcessorRecipes();
	
	public SupercoolerProcessorRecipes() {
		super(1, 1);
	}
	
	public static final NCRecipeHelper instance() {
		return recipes;
	}
	
	public void addRecipes() {
		// Рецепты добавляются ниже отдельными строками: так проще дополнять
		// машину, не переписывая весь файл.
	}
}
