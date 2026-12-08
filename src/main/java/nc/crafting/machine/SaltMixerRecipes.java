package nc.crafting.machine;

import nc.crafting.NCRecipeHelper;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

/**
 * Рецепты солевого смесителя (Salt Mixer) из 2.19d.
 *
 * В апстриме смеситель соединяет соли: LiF + BeF2 -> FLiBe, Na + K -> NaK,
 * а изотопы бора и лития обратно в «природный» металл. Здесь та же идея на
 * предметах: два компонента дают сплав или соль.
 *
 * В чём отличие от химического реактора: смеситель не меняет химию, а
 * смешивает — поэтому его рецепты симметричны и без побочных продуктов.
 */
public class SaltMixerRecipes extends NCRecipeHelper {
	
	private static final SaltMixerRecipes recipes = new SaltMixerRecipes();
	
	public SaltMixerRecipes() {
		super(2, 1);
	}
	
	public static final NCRecipeHelper instance() {
		return recipes;
	}
	
	public void addRecipes() {
		// NaK — сплав натрия и калия; в 1.7.10 их нет как руд, берём пыли
		addRecipe(oreStack("dustSodium", 1), oreStack("dustPotassium", 1),
			oreStack("dustNaK", 1));
		// FLiBe: фторид лития + фторид бериллия
		addRecipe(oreStack("dustLithium", 1), oreStack("dustBeryllium", 1),
			oreStack("dustFLiBe", 1));
		// Сталь + бор -> ферробор
		addRecipe(oreStack("ingotSteel", 1), oreStack("dustBoron", 1),
			oreStack("ingotFerroboron", 1));
		// Ферробор + литий -> прочный сплав
		addRecipe(oreStack("ingotFerroboron", 1), oreStack("dustLithium", 1),
			oreStack("ingotTough", 1));
		// Соль + вода -> раствор соли (в виде ведра)
		addRecipe(oreStack("dustSalt", 1), new ItemStack(Items.water_bucket, 1),
			oreStack("dustSaltSolution", 1));
	}
}
