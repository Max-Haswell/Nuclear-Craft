package nc.crafting.multiblock;

import nc.crafting.NCRecipeHelper;
import nc.item.NCItems;
import net.minecraft.item.ItemStack;

/**
 * Рецепты мультиблок-сборщика (Fusion Multiblock из 2.19d).
 *
 * В апстриме большая сборка нужна не для скорости, а для «сложных»
 * рецептов: в ней сходятся несколько предметов сразу, и результат
 * получается только при достаточном числе позиций. Здесь так же: один
 * рецепт — один предмет на входе, но выход считается по числу позиций
 * (см. {@code TileAssemblerMultiblock}), а рецепты подобраны из тех
 * процессов, что в обычных машинах идут по частям.
 */
public class AssemblerMultiblockRecipes extends NCRecipeHelper {

	private static final AssemblerMultiblockRecipes recipes = new AssemblerMultiblockRecipes();

	public AssemblerMultiblockRecipes() {
		super(1, 2);
	}

	public static final NCRecipeHelper instance() {
		return recipes;
	}

	public void addRecipes() {
		// Топливо: смесь пыли урана и фторида натрия — «сборка» из двух стадий.
		addRecipe(new ItemStack(NCItems.compound, 1, 3), new ItemStack(NCItems.fuel, 1, 33),
			new ItemStack(NCItems.material, 1, 0));
		// Пластина сверхпрочного сплава из графита и свинца.
		addRecipe(new ItemStack(NCItems.parts, 2, 3), new ItemStack(NCItems.material, 1, 4),
			new ItemStack(NCItems.material, 1, 5));
		// Продвинутый корпус машины.
		addRecipe(new ItemStack(NCItems.parts, 3, 0), new ItemStack(NCItems.material, 2, 0),
			new ItemStack(NCItems.parts, 1, 3));
	}
}
