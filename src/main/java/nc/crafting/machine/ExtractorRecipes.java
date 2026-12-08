package nc.crafting.machine;

import nc.block.NCBlocks;
import nc.crafting.NCRecipeHelper;
import net.minecraft.item.ItemStack;

/**
 * Рецепты экстрактора (Extractor) из 2.19d.
 *
 * В апстриме экстрактор — машина «первого уровня»: она разбирает блоки и
 * подручные материалы на компоненты. Здесь перенесена та часть рецептов,
 * которая опирается на существующие в 1.7.10 предметы: разборка охладителей
 * обратно на корпус и сжатие/расжатие блоков обеднённого топлива.
 *
 * Вход — один предмет, выход — один предмет, энергия не тратится (как в
 * апстриме, где экстрактор считается ручной машиной).
 */
public class ExtractorRecipes extends NCRecipeHelper {

	private static final ExtractorRecipes recipes = new ExtractorRecipes();

	public ExtractorRecipes() {
		super(1, 1);
	}

	public static final NCRecipeHelper instance() {
		return recipes;
	}

	public void addRecipes() {
		// Охладители с материалом разбираются обратно на пустой корпус
		addRecipe(new ItemStack(NCBlocks.quartzCoolerBlock, 1), new ItemStack(NCBlocks.emptyCoolerBlock, 1));
		addRecipe(new ItemStack(NCBlocks.goldCoolerBlock, 1), new ItemStack(NCBlocks.emptyCoolerBlock, 1));
		addRecipe(new ItemStack(NCBlocks.lapisCoolerBlock, 1), new ItemStack(NCBlocks.emptyCoolerBlock, 1));
		addRecipe(new ItemStack(NCBlocks.diamondCoolerBlock, 1), new ItemStack(NCBlocks.emptyCoolerBlock, 1));
		addRecipe(new ItemStack(NCBlocks.ironCoolerBlock, 1), new ItemStack(NCBlocks.emptyCoolerBlock, 1));
		addRecipe(new ItemStack(NCBlocks.emeraldCoolerBlock, 1), new ItemStack(NCBlocks.emptyCoolerBlock, 1));
		addRecipe(new ItemStack(NCBlocks.copperCoolerBlock, 1), new ItemStack(NCBlocks.emptyCoolerBlock, 1));
		addRecipe(new ItemStack(NCBlocks.tinCoolerBlock, 1), new ItemStack(NCBlocks.emptyCoolerBlock, 1));
		addRecipe(new ItemStack(NCBlocks.magnesiumCoolerBlock, 1), new ItemStack(NCBlocks.emptyCoolerBlock, 1));
	}
}
