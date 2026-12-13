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

		// Item sources from DecayPoolHeatSourceRecipes (2.19d): Sr-90 -> Zr,
		// Ru-106 -> Pd, Cs-137 -> Ba, Pm-147 -> Sm and Eu-155 -> Gd. The
		// port falls back from dust to ingot exactly as the upstream handler.
		decayDust(5, "Zirconium");
		decayDust(7, "Palladium");
		decayDust(8, "Barium");
		decayDust(9, "Samarium");
		decayDust(10, "Gadolinium");
		// Keep the legacy Pa-233 conversion and radium/polonium decay recipes.
		dust(4, "U233Base");
		dust(1, "dustLead");
		dust(2, "dustLead");
	}

	/** Choose dust when available, otherwise the upstream ingot fallback. */
	private void decayDust(int meta, String product) {
		String output = "dust" + product;
		if (net.minecraftforge.oredict.OreDictionary.getOres(output).isEmpty()) output = "ingot" + product;
		dust(meta, output);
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
