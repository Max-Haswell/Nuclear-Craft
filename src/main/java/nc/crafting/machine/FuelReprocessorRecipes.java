package nc.crafting.machine;

import nc.crafting.NCRecipeHelper;
import nc.item.NCItems;
import net.minecraft.item.ItemStack;

/**
 * Рецепты репроцессора отработавшего топлива (Fuel Reprocessor) из 2.19d.
 *
 * В апстриме машина разбирает отработавшие топливные стержни на изотопы:
 * из одного стержня получается до четырёх разных материалов, причём чем выше
 * ступень топлива, тем больше побочных продуктов. В 1.7.10 изотопы уже есть
 * (они хранятся в {@code NCItems.material}), поэтому рецепты перенесены
 * напрямую — осколки изотопов вместо стержней-капсул.
 *
 * Вход — отработавшая капсула {@code NCItems.fuel} (метаданные 22–32, 67–74,
 * 119–138), выход — четыре осколка изотопа.
 */
public class FuelReprocessorRecipes extends NCRecipeHelper {

	private static final FuelReprocessorRecipes recipes = new FuelReprocessorRecipes();

	/** Метаданные осколков изотопов в {@link NCItems#material}. */
	private static final int TINY_U238 = 25;
	private static final int TINY_U235 = 27;
	private static final int TINY_U233 = 29;
	private static final int TINY_PU238 = 31;
	private static final int TINY_PU239 = 33;
	private static final int TINY_PU242 = 35;
	private static final int TINY_PU241 = 37;
	private static final int TINY_TH232 = 39;
	private static final int TINY_NP237 = 89;
	private static final int TINY_AM243 = 95;

	public FuelReprocessorRecipes() {
		super(1, 4);
	}

	public static final NCRecipeHelper instance() {
		return recipes;
	}

	public void addRecipes() {
		// TBU: торий-цикл. Отдаёт уран-233 и нептуний.
		reprocess(27, TINY_U233, 16, TINY_U235, 8, TINY_NP237, 8, TINY_NP237, 32);
		// LEU-235 и HEU-235
		reprocess(22, TINY_U238, 40, TINY_NP237, 8, TINY_PU239, 8, TINY_PU241, 8);
		reprocess(23, TINY_U238, 20, TINY_NP237, 16, TINY_PU239, 4, TINY_PU242, 24);
		// LEU-233 и HEU-233
		reprocess(28, TINY_PU239, 4, TINY_PU241, 4, TINY_PU242, 32, TINY_AM243, 24);
		reprocess(29, TINY_NP237, 32, TINY_NP237, 8, TINY_PU242, 16, TINY_AM243, 8);
		// MOX-239 и MOX-241
		reprocess(26, TINY_U238, 40, TINY_PU242, 12, TINY_AM243, 8, TINY_TH232, 4);
		reprocess(32, TINY_U238, 40, TINY_PU241, 8, TINY_PU242, 8, TINY_PU242, 8);
		// Отработавшие оксидные капсулы тех же типов
		reprocess(67, TINY_U238, 40, TINY_NP237, 8, TINY_PU239, 8, TINY_PU241, 8);
		reprocess(68, TINY_U238, 20, TINY_NP237, 16, TINY_PU239, 4, TINY_PU242, 24);
		reprocess(78, TINY_U233, 16, TINY_U235, 8, TINY_NP237, 8, TINY_NP237, 32);
	}

	/** Отработавшая капсула (метаданные) -> четыре осколка изотопов с количеством. */
	private void reprocess(int depletedCell, int out1, int n1, int out2, int n2, int out3, int n3, int out4, int n4) {
		addRecipe(new ItemStack(NCItems.fuel, 1, depletedCell),
			oreStackStack(out1, n1), oreStackStack(out2, n2), oreStackStack(out3, n3), oreStackStack(out4, n4));
	}

	/**
	 * Осколки изотопов лежат в одном предмете с разными метаданными, а
	 * {@link NCRecipeHelper} умеет задавать количество только у рудных строк,
	 * поэтому нужное количество собирается обычной стопкой.
	 */
	private ItemStack oreStackStack(int meta, int size) {
		return new ItemStack(NCItems.material, Math.max(1, Math.min(size, 64)), meta);
	}
}
