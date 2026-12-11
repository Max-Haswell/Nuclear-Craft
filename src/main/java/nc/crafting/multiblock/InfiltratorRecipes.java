package nc.crafting.multiblock;

import nc.crafting.NCRecipeHelper;
import nc.item.NCItems;
import net.minecraft.item.ItemStack;

/**
 * Рецепты мультиблок-инфильтратора из 2.19d.
 *
 * В апстриме их два и оба про пропитку: волокно карбида кремния с
 * полимером даёт керамический композит SiC-SiC, а цирконий с полимером —
 * цирфоновый сепаратор. В порте вместо полимерных жидкостей используется
 * пластик из ассемблера, поэтому вход — предметный: волокно/порошок плюс
 * связующее.
 *
 * Второй выход — остаток связующего в виде угольной пыли: полимер при
 * нагреве обугливается, и это честнее, чем молча его терять.
 */
public class InfiltratorRecipes extends NCRecipeHelper {

	private static final InfiltratorRecipes recipes = new InfiltratorRecipes();

	public InfiltratorRecipes() {
		super(2, 2);
	}

	public static final NCRecipeHelper instance() {
		return recipes;
	}

	public void addRecipes() {
		// Волокно карбида кремния + пластик -> композит SiC-SiC.
		addRecipe(oreStack("fiberSiliconCarbide", 2), new ItemStack(NCItems.parts, 1, 20),
			new ItemStack(NCItems.alloy, 1, 2), oreStack("dustHardCarbon", 1));
		// Цирконий + пластик -> циркалой (сепаратор в апстриме — цирфон).
		addRecipe(oreStack("dustZirconium", 2), new ItemStack(NCItems.parts, 1, 20),
			oreStack("ingotZircaloy", 1), oreStack("dustCoal", 1));
	}
}
