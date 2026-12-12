package nc.crafting.multiblock;

import nc.crafting.NCRecipeHelper;
import nc.item.NCItems;
import net.minecraft.item.ItemStack;

/**
 * Рецепты мультиблока-пула распада (Decay Pool) из 2.19d.
 *
 * В апстриме пул распада — это «батарея» из блоков распада: несколько
 * источников складывают выработку, а тепло отводится жидкостью. Здесь
 * предметный аналог: пул принимает те же материалы, что генератор распада,
 * но обрабатывает их пачками по числу ячеек в полости.
 *
 * Рецепты намеренно повторяют цепочку распада генератора: торий → свинец,
 * уран → свинец, уран-238 → торий и так далее. Разница только в том, что
 * пул делает это быстрее и за раз перерабатывает несколько предметов.
 */
public class DecayPoolRecipes extends NCRecipeHelper {

	private static final DecayPoolRecipes recipes = new DecayPoolRecipes();

	public DecayPoolRecipes() {
		super(1, 1);
	}

	public static final NCRecipeHelper instance() {
		return recipes;
	}

	public void addRecipes() {
		// Те же пары, что у генератора распада, но по предметам: блоки топлива
		// превращаются в блоки продуктов.
		decay("blockThorium", "blockLead");
		decay("blockUranium", "blockLead");
		decay("blockU238", "blockThorium");
		decay("blockPu239", "blockU235");
		decay("blockU235", "blockLead");
		decay("blockLithium", "blockBoron");
		decay("blockBoron", "blockGraphite");

		// Источники тепла пула распада (DecayPoolHeatSourceRecipes 2.19d):
		// Sr-90 -> Zr, Pa-233 -> U-233, Ru-106 -> Pd, Pm-147 -> Sm,
		// Eu-155 -> Gd. Палладий и гадолиний остаются необязательными
		// выходами: рецепты появятся только если их добавит другая модификация.
		dust(5, "dustZirconium");
		dust(4, "U233Base");
		dust(7, "dustPalladium");
		dust(9, "ingotSamarium");
		dust(10, "dustGadolinium");
		// Дополнительные старые преобразования пула для радия и полония.
		dust(1, "dustLead");
		dust(2, "dustLead");
	}

	/** Пыль деления (метаданные) -> стабильный материал. */
	private void dust(int meta, String output) {
		if (net.minecraftforge.oredict.OreDictionary.getOres(output).isEmpty()) return;
		addRecipe(new ItemStack(NCItems.fissionDust, 1, meta), oreStack(output, 1));
	}

	private void decay(String input, String output) {
		if (net.minecraftforge.oredict.OreDictionary.getOres(input).isEmpty()) return;
		if (net.minecraftforge.oredict.OreDictionary.getOres(output).isEmpty()) return;
		addRecipe(oreStack(input, 1), oreStack(output, 1));
	}

	/** Для отчёта: сколько рецептов реально добавилось. */
	public int count() {
		return getRecipes().size();
	}
}
