package nc.crafting.multiblock;

import nc.crafting.NCRecipeHelper;
import nc.item.NCItems;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

/**
 * Рецепты мультиблок-электролизёра из 2.19d.
 *
 * В апстриме большой электролизёр раскладывает воду и рассолы на газы и
 * щёлочи, а электроды из разных материалов задают, что именно получится.
 * В порте электроды — блоки корпуса внутри полости; каждый электрод
 * увеличивает выход и позволяет брать рецепты «поглубже».
 *
 * Рецепты предметные, как у остальных процессоров порта: вход — материал,
 * выход — два продукта разложения.
 */
public class ElectrolyserMultiblockRecipes extends NCRecipeHelper {

	private static final ElectrolyserMultiblockRecipes recipes = new ElectrolyserMultiblockRecipes();

	public ElectrolyserMultiblockRecipes() {
		super(1, 4);
	}

	public static final NCRecipeHelper instance() {
		return recipes;
	}

	public void addRecipes() {
		// Вода: водород и кислород. В порте газы — это те же материалы мода,
		// поэтому выходом служат водород и кислород из таблицы топлива.
		addRecipe(new ItemStack(Items.water_bucket, 1),
			oreStack("dustHydrogen", 2), oreStack("dustOxygen", 2));
		// Соль: натрий и хлор.
		addRecipe(oreStack("dustSalt", 2), oreStack("dustSodium", 1), oreStack("dustSaltpeter", 1));
		// Оксид урана: уран и кислород.
		addRecipe(oreStack("dustUraniumOxide", 2), oreStack("dustUranium", 1), oreStack("dustOxygen", 1));
		// Тяжёлая вода: дейтерий и кислород.
		addRecipe(oreStack("dustDeuterium", 1), oreStack("dustHydrogen", 1), oreStack("dustTritium", 1));
	}
}
