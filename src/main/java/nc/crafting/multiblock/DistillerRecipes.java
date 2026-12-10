package nc.crafting.multiblock;

import nc.crafting.NCRecipeHelper;
import nc.item.NCItems;
import net.minecraft.item.ItemStack;

/**
 * Рецепты дистиллера — мультиблока из 2.19d.
 *
 * В апстриме дистиллер работает только с жидкостями: тяжёлая вода
 * разделяется на лёгкую и сверхлёгкую, сероводород уносит «отработанную»
 * фракцию. В порте дистиллер предметный, как и остальные процессоры: он
 * разделяет материалы на компоненты, а не жидкости.
 *
 * Рецепты подобраны по смыслу разделения: смесь → части, сплав → основа и
 * легирующая добавка, раствор → осадок и вода.
 */
public class DistillerRecipes extends NCRecipeHelper {

	private static final DistillerRecipes recipes = new DistillerRecipes();

	public DistillerRecipes() {
		super(1, 3);
	}

	public static final NCRecipeHelper instance() {
		return recipes;
	}

	public void addRecipes() {
		// Солевой раствор: вода уходит, соль остаётся.
		addRecipe(oreStack("dustSalt", 2), new ItemStack(NCItems.material, 2, 0), new ItemStack(NCItems.material, 1, 1));
		// Дроблёная руда: пыль металла отделяется от породы.
		addRecipe(oreStack("dustUranium", 3), oreStack("dustUranium", 1), oreStack("dustLead", 1));
		addRecipe(oreStack("dustThorium", 3), oreStack("dustThorium", 1), oreStack("dustLead", 1));
		// Солевой блок: тяжёлая фракция и лёгкая.
		addRecipe(new ItemStack(NCItems.material, 1, 0), oreStack("dustSalt", 1), oreStack("dustLapis", 1));
		// Топливная таблетка: разбор на оболочку и топливо.
		addRecipe(new ItemStack(NCItems.fuel, 1, 48), new ItemStack(NCItems.fuel, 1, 47), new ItemStack(NCItems.parts, 1, 3));
	}
}
