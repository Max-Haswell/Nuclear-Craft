package nc.crafting.machine;

import nc.crafting.NCRecipeHelper;
import nc.item.NCItems;
import net.minecraft.item.ItemStack;

/**
 * Рецепты репроцессора отработавшего топлива (Fuel Reprocessor) из upstream 2.19d.
 *
 * Upstream задаёт выходы в слитках; в 1.7.10 они представлены соответствующими
 * tiny-изотопами (девять осколков на слиток). Оксидное топливо возвращает именно
 * оксидные изотопы. Если для побочного продукта нет совместимого предмета 1.7.10,
 * он пропускается, а не подменяется другим изотопом или химической формой.
 */
public class FuelReprocessorRecipes extends NCRecipeHelper {

	private static final FuelReprocessorRecipes recipes = new FuelReprocessorRecipes();

	/** Метаданные tiny-изотопов в {@link NCItems#material}. */
	private static final int TINY_U238 = 25;
	private static final int TINY_U235 = 27;
	private static final int TINY_U233 = 29;
	private static final int TINY_PU238 = 31;
	private static final int TINY_PU239 = 33;
	private static final int TINY_PU242 = 35;
	private static final int TINY_PU241 = 37;
	private static final int TINY_NP236 = 87;
	private static final int TINY_NP237 = 89;
	private static final int TINY_AM241 = 91;
	private static final int TINY_AM242 = 93;
	private static final int TINY_AM243 = 95;
	private static final int TINY_CM243 = 97;
	private static final int TINY_CM245 = 99;
	private static final int TINY_CM246 = 101;
	private static final int TINY_CM247 = 103;

	/** Oxide-form isotope fragments. */
	private static final int TINY_U238_OXIDE = 56;
	private static final int TINY_U235_OXIDE = 58;
	private static final int TINY_U233_OXIDE = 60;
	private static final int TINY_PU239_OXIDE = 64;
	private static final int TINY_PU242_OXIDE = 66;
	private static final int TINY_PU241_OXIDE = 68;
	private static final int TINY_NP236_OXIDE = 105;
	private static final int TINY_NP237_OXIDE = 107;
	private static final int TINY_AM241_OXIDE = 109;
	private static final int TINY_AM242_OXIDE = 111;
	private static final int TINY_AM243_OXIDE = 113;
	private static final int TINY_CM243_OXIDE = 115;
	private static final int TINY_CM246_OXIDE = 119;

	private static final int BERKELIUM_247 = 150;
	private static final int TINY_PARTS_PER_INGOT = 9;

	public FuelReprocessorRecipes() {
		super(1, 4);
	}

	public static final NCRecipeHelper instance() {
		return recipes;
	}

	public void addRecipes() {
		// Основные рецептуры: количества из upstream указаны в слитках и
		// пересчитываются в tiny-изотопы по девять единиц на слиток.
		reprocessUpstream(27, TINY_U233, 1, TINY_U238, 5, TINY_NP236, 1, TINY_NP237, 1); // TBU
		reprocessUpstream(22, TINY_U238, 4, TINY_PU239, 1, TINY_PU242, 2, TINY_AM243, 1); // LEU-235
		reprocessUpstream(23, TINY_U238, 3, TINY_NP236, 1, TINY_PU242, 2, TINY_AM243, 1); // HEU-235
		reprocessUpstream(28, TINY_U238, 5, TINY_PU241, 1, TINY_PU242, 1, TINY_AM243, 1); // LEU-233
		reprocessUpstream(29, TINY_U235, 1, TINY_U238, 2, TINY_PU242, 3, TINY_AM243, 1); // HEU-233
		reprocessUpstream(26, TINY_U238, 4, TINY_PU241, 1, TINY_PU242, 2, TINY_AM243, 1); // MIX-239
		reprocessUpstream(32, TINY_U238, 3, TINY_PU241, 1, TINY_PU242, 3, TINY_AM243, 1); // MIX-241

		// LEP/HEP: новые совместимые рецепты для четырёх штатных капсул.
		reprocessUpstream(24, TINY_PU242, 5, TINY_AM242, 1, TINY_AM243, 1, TINY_CM246, 1); // LEP-239
		reprocessUpstream(25, TINY_PU241, 1, TINY_AM242, 1, TINY_AM243, 4, TINY_CM243, 1); // HEP-239
		addRecipe(new ItemStack(NCItems.fuel, 1, 30), oreStackStack(TINY_PU242, 5 * TINY_PARTS_PER_INGOT),
			oreStackStack(TINY_AM243, 1 * TINY_PARTS_PER_INGOT), oreStackStack(TINY_CM246, 1 * TINY_PARTS_PER_INGOT),
			new ItemStack(NCItems.material, 1, BERKELIUM_247)); // LEP-241; no tiny-Bk item exists
		reprocessUpstream(31, TINY_AM241, 1, TINY_AM242, 1, TINY_AM243, 3, TINY_CM246, 2); // HEP-241

		// Oxide recipes return oxide-form isotope fragments, not metal fragments.
		reprocessUpstream(67, TINY_U238_OXIDE, 4, TINY_PU239_OXIDE, 1, TINY_PU242_OXIDE, 2, TINY_AM243_OXIDE, 1); // LEU-235
		reprocessUpstream(68, TINY_U238_OXIDE, 3, TINY_NP236_OXIDE, 1, TINY_PU242_OXIDE, 2, TINY_AM243_OXIDE, 1); // HEU-235
		reprocessUpstream(78, TINY_U233_OXIDE, 1, TINY_U238_OXIDE, 5, TINY_NP236_OXIDE, 1, TINY_NP237_OXIDE, 1); // TBU
		reprocessUpstream(69, TINY_PU242_OXIDE, 5, TINY_AM242_OXIDE, 1, TINY_AM243_OXIDE, 1, TINY_CM246_OXIDE, 1); // LEP-239
		reprocessUpstream(70, TINY_PU241_OXIDE, 1, TINY_AM242_OXIDE, 1, TINY_AM243_OXIDE, 4, TINY_CM243_OXIDE, 1); // HEP-239
		reprocessUpstream(71, TINY_U238_OXIDE, 5, TINY_PU241_OXIDE, 1, TINY_PU242_OXIDE, 1, TINY_AM243_OXIDE, 1); // LEU-233
		reprocessUpstream(72, TINY_U235_OXIDE, 1, TINY_U238_OXIDE, 2, TINY_PU242_OXIDE, 3, TINY_AM243_OXIDE, 1); // HEU-233
		reprocessUpstream(73, TINY_PU242_OXIDE, 5, TINY_AM243_OXIDE, 1, TINY_CM246_OXIDE, 1); // LEP-241; Bk-247 oxide is unavailable
		reprocessUpstream(74, TINY_AM241_OXIDE, 1, TINY_AM242_OXIDE, 1, TINY_AM243_OXIDE, 3, TINY_CM246_OXIDE, 2); // HEP-241

		// Advanced actinide fuels. Keep every output with an exact 1.7.10
		// isotope/form; unavailable Bk-248 and Cf-249/251 products are omitted.
		reprocessUpstream(119, TINY_U238, 4, TINY_NP237, 1, TINY_PU241, 1, TINY_PU242, 2); // LEN-236
		reprocessUpstream(120, TINY_U238, 4, TINY_PU238, 1, TINY_PU241, 1, TINY_PU242, 1); // HEN-236
		reprocessUpstream(121, TINY_AM243, 3, TINY_CM245, 1, TINY_CM246, 3); // LEA-242 (Bk-248 unavailable)
		reprocessUpstreamWithBerkelium247(122,
			new int[] {TINY_AM243, TINY_CM243, TINY_CM246}, new int[] {3, 1, 2}, 1); // HEA-242
		reprocessUpstreamWithBerkelium247(123,
			new int[] {TINY_CM246, TINY_CM247}, new int[] {4, 1}, 2); // LECm-243
		reprocessUpstreamWithBerkelium247(124,
			new int[] {TINY_CM245, TINY_CM246}, new int[] {1, 3}, 2); // HECm-243
		reprocessUpstreamWithBerkelium247(125,
			new int[] {TINY_CM246, TINY_CM247}, new int[] {4, 1}, 2); // LECm-245
		reprocessUpstreamWithBerkelium247(126,
			new int[] {TINY_CM246, TINY_CM247}, new int[] {3, 1}, 2); // HECm-245
		reprocessUpstreamWithBerkelium247(127,
			new int[] {TINY_CM246}, new int[] {5}, 1); // LECm-247
		reprocessUpstreamWithBerkelium247(128, new int[0], new int[0], 4); // HECm-247; only Bk-247 is available
	}

	/** Map upstream ingot yields to 1.7.10's nine tiny fragments per ingot. */
	private void reprocessUpstream(int depletedCell,
			int out1, int ingots1, int out2, int ingots2, int out3, int ingots3, int out4, int ingots4) {
		reprocess(depletedCell, out1, ingots1 * TINY_PARTS_PER_INGOT,
			out2, ingots2 * TINY_PARTS_PER_INGOT, out3, ingots3 * TINY_PARTS_PER_INGOT,
			out4, ingots4 * TINY_PARTS_PER_INGOT);
	}

	/** Overload for upstream recipes whose fourth isotope has no 1.7.10 item form. */
	private void reprocessUpstream(int depletedCell,
			int out1, int ingots1, int out2, int ingots2, int out3, int ingots3) {
		addRecipe(new ItemStack(NCItems.fuel, 1, depletedCell),
			oreStackStack(out1, ingots1 * TINY_PARTS_PER_INGOT),
			oreStackStack(out2, ingots2 * TINY_PARTS_PER_INGOT),
			oreStackStack(out3, ingots3 * TINY_PARTS_PER_INGOT));
	}

	/** Retain the exact full-item Bk-247 output where the tiny form is absent. */
	private void reprocessUpstreamWithBerkelium247(int depletedCell, int[] isotopeMetas,
			int[] ingotCounts, int berkeliumIngots) {
		if (isotopeMetas == null || ingotCounts == null || isotopeMetas.length != ingotCounts.length
				|| isotopeMetas.length > 3 || berkeliumIngots < 1) return;
		Object[] recipe = new Object[isotopeMetas.length + 2];
		recipe[0] = new ItemStack(NCItems.fuel, 1, depletedCell);
		for (int i = 0; i < isotopeMetas.length; i++) {
			recipe[i + 1] = oreStackStack(isotopeMetas[i], ingotCounts[i] * TINY_PARTS_PER_INGOT);
		}
		recipe[recipe.length - 1] = new ItemStack(NCItems.material, berkeliumIngots, BERKELIUM_247);
		addRecipe(recipe);
	}

	/** Create a recipe with four isotope-fragment outputs. */
	private void reprocess(int depletedCell, int out1, int n1, int out2, int n2, int out3, int n3, int out4, int n4) {
		addRecipe(new ItemStack(NCItems.fuel, 1, depletedCell),
			oreStackStack(out1, n1), oreStackStack(out2, n2), oreStackStack(out3, n3), oreStackStack(out4, n4));
	}

	/**
	 * Осколки лежат в одном предмете с разными метаданными, поэтому количество
	 * задаётся размером ItemStack, а не ore-dictionary строкой.
	 */
	private ItemStack oreStackStack(int meta, int size) {
		return new ItemStack(NCItems.material, Math.max(1, Math.min(size, 64)), meta);
	}
}
