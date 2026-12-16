package nc.crafting.machine;

import java.util.ArrayList;
import java.util.List;

import nc.crafting.NCRecipeHelper;
import nc.crafting.multiblock.PebbleFissionFuelData;
import nc.crafting.recipe.MachineRecipe;
import nc.crafting.recipe.RecipeInput;
import nc.crafting.recipe.RecipeOutput;
import nc.item.NCItems;
import net.minecraft.item.ItemStack;

/**
 * Recipes for the NuclearCraft 2.19d spent-fuel reprocessor.
 *
 * Upstream products are ingots. The 1.7.10 item model represents the original
 * isotopes as nine tiny fragments per ingot, while Bk/Cf isotopes use full-item
 * material metadata. The eight ordered outputs also include form-specific
 * graphite/zirconium and independently rolled radioactive dust by-products.
 */
public class FuelReprocessorRecipes extends NCRecipeHelper {

	/** Tiny isotope metadata in {@link NCItems#material}. */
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

	/** Tiny oxide-form isotope metadata. */
	private static final int TINY_U238_OXIDE = 56;
	private static final int TINY_U235_OXIDE = 58;
	private static final int TINY_U233_OXIDE = 60;
	private static final int TINY_PU238_OXIDE = 62;
	private static final int TINY_PU239_OXIDE = 64;
	private static final int TINY_PU242_OXIDE = 66;
	private static final int TINY_PU241_OXIDE = 68;
	private static final int TINY_NP236_OXIDE = 105;
	private static final int TINY_NP237_OXIDE = 107;
	private static final int TINY_AM241_OXIDE = 109;
	private static final int TINY_AM242_OXIDE = 111;
	private static final int TINY_AM243_OXIDE = 113;
	private static final int TINY_CM243_OXIDE = 115;
	private static final int TINY_CM245_OXIDE = 117;
	private static final int TINY_CM246_OXIDE = 119;
	private static final int TINY_CM247_OXIDE = 121;

	/**
	 * Material metadata by form and isotope index:
	 * Bk-247, Bk-248, Cf-249, Cf-250, Cf-251, Cf-252.
	 */
	private static final int[][] BK_CF_FORM_MATERIAL_METAS = {
		{180, 184, 188, 192, 195, 199}, // Carbide (TRISO)
		{181, 185, 189, 124, 196, 200}, // Oxide (Cf-250 keeps its legacy metadata)
		{182, 186, 190, 193, 197, 201}, // Nitride
		{183, 187, 191, 194, 198, 202}  // Zirconium alloy
	};

	private static final int TINY_PARTS_PER_INGOT = 9;
	private static final int MAX_MAIN_PRODUCTS = 4;
	private static final int FORM_TRISO = 0;
	private static final int FORM_OXIDE = 1;
	private static final int FORM_NITRIDE = 2;
	private static final int FORM_ZA = 3;

	// NCRecipeHelper invokes addRecipes() from its constructor; keep this field
	// below all recipe metadata so every table is initialized before use.
	private static final FuelReprocessorRecipes recipes = new FuelReprocessorRecipes();

	public FuelReprocessorRecipes() {
		super(1, 8);
	}

	public static final NCRecipeHelper instance() {
		return recipes;
	}

	@Override
	public void addRecipes() {
		// Legacy carbides. Upstream ingot quantities are mapped to tiny fragments.
		reprocessUpstream(27, TINY_U233, 1, TINY_U238, 5, TINY_NP236, 1, TINY_NP237, 1); // TBU
		reprocessUpstream(22, TINY_U238, 4, TINY_PU239, 1, TINY_PU242, 2, TINY_AM243, 1); // LEU-235
		reprocessUpstream(23, TINY_U238, 3, TINY_NP236, 1, TINY_PU242, 2, TINY_AM243, 1); // HEU-235
		reprocessUpstream(28, TINY_U238, 5, TINY_PU241, 1, TINY_PU242, 1, TINY_AM243, 1); // LEU-233
		reprocessUpstream(29, TINY_U235, 1, TINY_U238, 2, TINY_PU242, 3, TINY_AM243, 1); // HEU-233
		reprocessUpstream(26, TINY_U238, 4, TINY_PU241, 1, TINY_PU242, 2, TINY_AM243, 1); // MIX-239
		reprocessUpstream(32, TINY_U238, 3, TINY_PU241, 1, TINY_PU242, 3, TINY_AM243, 1); // MIX-241
		reprocessUpstream(24, TINY_PU242, 5, TINY_AM242, 1, TINY_AM243, 1, TINY_CM246, 1); // LEP-239
		reprocessUpstream(25, TINY_PU241, 1, TINY_AM242, 1, TINY_AM243, 4, TINY_CM243, 1); // HEP-239
		reprocessUpstreamWithIsotopeOutputs(30,
			new int[] {TINY_PU242, TINY_AM243, TINY_CM246}, new int[] {5, 1, 1},
			new int[] {BK_CF_FORM_MATERIAL_METAS[FORM_TRISO][0]}, new int[] {1}); // LEP-241
		reprocessUpstream(31, TINY_AM241, 1, TINY_AM242, 1, TINY_AM243, 3, TINY_CM246, 2); // HEP-241

		// Legacy oxide cells return oxide isotope fragments and matching actinide form.
		reprocessUpstream(67, TINY_U238_OXIDE, 4, TINY_PU239_OXIDE, 1, TINY_PU242_OXIDE, 2, TINY_AM243_OXIDE, 1); // LEU-235
		reprocessUpstream(68, TINY_U238_OXIDE, 3, TINY_NP236_OXIDE, 1, TINY_PU242_OXIDE, 2, TINY_AM243_OXIDE, 1); // HEU-235
		reprocessUpstream(78, TINY_U233_OXIDE, 1, TINY_U238_OXIDE, 5, TINY_NP236_OXIDE, 1, TINY_NP237_OXIDE, 1); // TBU
		reprocessUpstream(69, TINY_PU242_OXIDE, 5, TINY_AM242_OXIDE, 1, TINY_AM243_OXIDE, 1, TINY_CM246_OXIDE, 1); // LEP-239
		reprocessUpstream(70, TINY_PU241_OXIDE, 1, TINY_AM242_OXIDE, 1, TINY_AM243_OXIDE, 4, TINY_CM243_OXIDE, 1); // HEP-239
		reprocessUpstream(71, TINY_U238_OXIDE, 5, TINY_PU241_OXIDE, 1, TINY_PU242_OXIDE, 1, TINY_AM243_OXIDE, 1); // LEU-233
		reprocessUpstream(72, TINY_U235_OXIDE, 1, TINY_U238_OXIDE, 2, TINY_PU242_OXIDE, 3, TINY_AM243_OXIDE, 1); // HEU-233
		reprocessUpstreamWithIsotopeOutputs(73,
			new int[] {TINY_PU242_OXIDE, TINY_AM243_OXIDE, TINY_CM246_OXIDE}, new int[] {5, 1, 1},
			new int[] {BK_CF_FORM_MATERIAL_METAS[FORM_OXIDE][0]}, new int[] {1}); // LEP-241
		reprocessUpstream(74, TINY_AM241_OXIDE, 1, TINY_AM242_OXIDE, 1, TINY_AM243_OXIDE, 3, TINY_CM246_OXIDE, 2); // HEP-241

		// Advanced actinide carbide cells.
		reprocessUpstream(119, TINY_U238, 4, TINY_NP237, 1, TINY_PU241, 1, TINY_PU242, 2); // LEN-236
		reprocessUpstream(120, TINY_U238, 4, TINY_PU238, 1, TINY_PU241, 1, TINY_PU242, 1); // HEN-236
		reprocessUpstreamWithIsotopeOutputs(121,
			new int[] {TINY_AM243, TINY_CM245, TINY_CM246}, new int[] {3, 1, 3},
			new int[] {BK_CF_FORM_MATERIAL_METAS[FORM_TRISO][1]}, new int[] {1}); // LEA-242
		reprocessUpstreamWithBerkelium247(122,
			new int[] {TINY_AM243, TINY_CM243, TINY_CM246}, new int[] {3, 1, 2}, 1); // HEA-242
		reprocessUpstreamWithIsotopeOutputs(123,
			new int[] {TINY_CM246, TINY_CM247}, new int[] {4, 1},
			new int[] {BK_CF_FORM_MATERIAL_METAS[FORM_TRISO][0], BK_CF_FORM_MATERIAL_METAS[FORM_TRISO][1]},
			new int[] {2, 1}); // LECm-243
		reprocessUpstreamWithIsotopeOutputs(124,
			new int[] {TINY_CM245, TINY_CM246}, new int[] {1, 3},
			new int[] {BK_CF_FORM_MATERIAL_METAS[FORM_TRISO][0], BK_CF_FORM_MATERIAL_METAS[FORM_TRISO][1]},
			new int[] {2, 1}); // HECm-243
		reprocessUpstreamWithIsotopeOutputs(125,
			new int[] {TINY_CM246, TINY_CM247}, new int[] {4, 1},
			new int[] {BK_CF_FORM_MATERIAL_METAS[FORM_TRISO][0], BK_CF_FORM_MATERIAL_METAS[FORM_TRISO][2]},
			new int[] {2, 1}); // LECm-245
		reprocessUpstreamWithIsotopeOutputs(126,
			new int[] {TINY_CM246, TINY_CM247}, new int[] {3, 1},
			new int[] {BK_CF_FORM_MATERIAL_METAS[FORM_TRISO][0], BK_CF_FORM_MATERIAL_METAS[FORM_TRISO][2]},
			new int[] {2, 1}); // HECm-245
		reprocessUpstreamWithIsotopeOutputs(127,
			new int[] {TINY_CM246}, new int[] {5},
			new int[] {BK_CF_FORM_MATERIAL_METAS[FORM_TRISO][0], BK_CF_FORM_MATERIAL_METAS[FORM_TRISO][1],
				BK_CF_FORM_MATERIAL_METAS[FORM_TRISO][2]}, new int[] {1, 1, 1}); // LECm-247
		reprocessMaterials(128,
			new int[] {BK_CF_FORM_MATERIAL_METAS[FORM_TRISO][0], BK_CF_FORM_MATERIAL_METAS[FORM_TRISO][1],
				BK_CF_FORM_MATERIAL_METAS[FORM_TRISO][2], BK_CF_FORM_MATERIAL_METAS[FORM_TRISO][4]},
			new int[] {4, 1, 1, 1}); // HECm-247

		// Oxide counterparts already present as cells in the 1.7.10 item model.
		reprocessUpstream(129, TINY_U238_OXIDE, 4, TINY_NP237_OXIDE, 1, TINY_PU241_OXIDE, 1, TINY_PU242_OXIDE, 2); // LEN-236
		reprocessUpstream(130, TINY_U238_OXIDE, 4, TINY_PU238_OXIDE, 1, TINY_PU241_OXIDE, 1, TINY_PU242_OXIDE, 1); // HEN-236
		reprocessUpstreamWithIsotopeOutputs(131,
			new int[] {TINY_AM243_OXIDE, TINY_CM245_OXIDE, TINY_CM246_OXIDE}, new int[] {3, 1, 3},
			new int[] {BK_CF_FORM_MATERIAL_METAS[FORM_OXIDE][1]}, new int[] {1}); // LEA-242
		reprocessUpstreamWithIsotopeOutputs(132,
			new int[] {TINY_AM243_OXIDE, TINY_CM243_OXIDE, TINY_CM246_OXIDE}, new int[] {3, 1, 2},
			new int[] {BK_CF_FORM_MATERIAL_METAS[FORM_OXIDE][0]}, new int[] {1}); // HEA-242
		reprocessUpstreamWithIsotopeOutputs(133,
			new int[] {TINY_CM246_OXIDE, TINY_CM247_OXIDE}, new int[] {4, 1},
			new int[] {BK_CF_FORM_MATERIAL_METAS[FORM_OXIDE][0], BK_CF_FORM_MATERIAL_METAS[FORM_OXIDE][1]},
			new int[] {2, 1}); // LECm-243
		reprocessUpstreamWithIsotopeOutputs(134,
			new int[] {TINY_CM245_OXIDE, TINY_CM246_OXIDE}, new int[] {1, 3},
			new int[] {BK_CF_FORM_MATERIAL_METAS[FORM_OXIDE][0], BK_CF_FORM_MATERIAL_METAS[FORM_OXIDE][1]},
			new int[] {2, 1}); // HECm-243
		reprocessUpstreamWithIsotopeOutputs(135,
			new int[] {TINY_CM246_OXIDE, TINY_CM247_OXIDE}, new int[] {4, 1},
			new int[] {BK_CF_FORM_MATERIAL_METAS[FORM_OXIDE][0], BK_CF_FORM_MATERIAL_METAS[FORM_OXIDE][2]},
			new int[] {2, 1}); // LECm-245
		reprocessUpstreamWithIsotopeOutputs(136,
			new int[] {TINY_CM246_OXIDE, TINY_CM247_OXIDE}, new int[] {3, 1},
			new int[] {BK_CF_FORM_MATERIAL_METAS[FORM_OXIDE][0], BK_CF_FORM_MATERIAL_METAS[FORM_OXIDE][2]},
			new int[] {2, 1}); // HECm-245
		reprocessUpstreamWithIsotopeOutputs(137,
			new int[] {TINY_CM246_OXIDE}, new int[] {5},
			new int[] {BK_CF_FORM_MATERIAL_METAS[FORM_OXIDE][0], BK_CF_FORM_MATERIAL_METAS[FORM_OXIDE][1],
				BK_CF_FORM_MATERIAL_METAS[FORM_OXIDE][2]}, new int[] {1, 1, 1}); // LECm-247
		reprocessMaterials(138,
			new int[] {BK_CF_FORM_MATERIAL_METAS[FORM_OXIDE][0], BK_CF_FORM_MATERIAL_METAS[FORM_OXIDE][1],
				BK_CF_FORM_MATERIAL_METAS[FORM_OXIDE][2], BK_CF_FORM_MATERIAL_METAS[FORM_OXIDE][4]},
			new int[] {4, 1, 1, 1}); // HECm-247

		// The 21 added Pebble TRISO profiles, translated from the upstream eight-slot recipe table.
		reprocessUpstream(246, TINY_U233, 1, TINY_U238, 5, TINY_NP236, 1, TINY_NP237, 1); // TBU
		reprocessUpstream(247, TINY_U238, 5, TINY_PU241, 1, TINY_PU242, 1, TINY_AM243, 1); // LEU-233
		reprocessUpstream(248, TINY_U235, 1, TINY_U238, 2, TINY_PU242, 3, TINY_AM243, 1); // HEU-233
		reprocessUpstream(249, TINY_U238, 4, TINY_PU239, 1, TINY_PU242, 2, TINY_AM243, 1); // LEU-235
		reprocessUpstream(250, TINY_U238, 3, TINY_NP236, 1, TINY_PU242, 2, TINY_AM243, 1); // HEU-235
		reprocessUpstream(251, TINY_U238, 4, TINY_NP237, 1, TINY_PU241, 1, TINY_PU242, 2); // LEN-236
		reprocessUpstream(252, TINY_U238, 4, TINY_PU238, 1, TINY_PU241, 1, TINY_PU242, 1); // HEN-236
		reprocessUpstream(253, TINY_PU242, 5, TINY_AM242, 1, TINY_AM243, 1, TINY_CM246, 1); // LEP-239
		reprocessUpstream(254, TINY_PU241, 1, TINY_AM242, 1, TINY_AM243, 4, TINY_CM243, 1); // HEP-239
		reprocessUpstreamWithIsotopeOutputs(255,
			new int[] {TINY_PU242, TINY_AM243, TINY_CM246}, new int[] {5, 1, 1},
			new int[] {BK_CF_FORM_MATERIAL_METAS[FORM_TRISO][0]}, new int[] {1}); // LEP-241
		reprocessUpstream(256, TINY_AM241, 1, TINY_AM242, 1, TINY_AM243, 3, TINY_CM246, 2); // HEP-241
		reprocessUpstream(257, TINY_U238, 4, TINY_PU241, 1, TINY_PU242, 2, TINY_AM243, 1); // MIX-239
		reprocessUpstream(258, TINY_U238, 3, TINY_PU241, 1, TINY_PU242, 3, TINY_AM243, 1); // MIX-241
		reprocessUpstreamWithIsotopeOutputs(259,
			new int[] {TINY_AM243, TINY_CM245, TINY_CM246}, new int[] {3, 1, 3},
			new int[] {BK_CF_FORM_MATERIAL_METAS[FORM_TRISO][1]}, new int[] {1}); // LEA-242
		reprocessUpstreamWithIsotopeOutputs(260,
			new int[] {TINY_AM243, TINY_CM243, TINY_CM246}, new int[] {3, 1, 2},
			new int[] {BK_CF_FORM_MATERIAL_METAS[FORM_TRISO][0]}, new int[] {1}); // HEA-242
		reprocessUpstreamWithIsotopeOutputs(261,
			new int[] {TINY_CM246, TINY_CM247}, new int[] {4, 1},
			new int[] {BK_CF_FORM_MATERIAL_METAS[FORM_TRISO][0], BK_CF_FORM_MATERIAL_METAS[FORM_TRISO][1]},
			new int[] {2, 1}); // LECm-243
		reprocessUpstreamWithIsotopeOutputs(262,
			new int[] {TINY_CM245, TINY_CM246}, new int[] {1, 3},
			new int[] {BK_CF_FORM_MATERIAL_METAS[FORM_TRISO][0], BK_CF_FORM_MATERIAL_METAS[FORM_TRISO][1]},
			new int[] {2, 1}); // HECm-243
		reprocessUpstreamWithIsotopeOutputs(263,
			new int[] {TINY_CM246, TINY_CM247}, new int[] {4, 1},
			new int[] {BK_CF_FORM_MATERIAL_METAS[FORM_TRISO][0], BK_CF_FORM_MATERIAL_METAS[FORM_TRISO][2]},
			new int[] {2, 1}); // LECm-245
		reprocessUpstreamWithIsotopeOutputs(264,
			new int[] {TINY_CM246, TINY_CM247}, new int[] {3, 1},
			new int[] {BK_CF_FORM_MATERIAL_METAS[FORM_TRISO][0], BK_CF_FORM_MATERIAL_METAS[FORM_TRISO][2]},
			new int[] {2, 1}); // HECm-245
		reprocessUpstreamWithIsotopeOutputs(265,
			new int[] {TINY_CM246}, new int[] {5},
			new int[] {BK_CF_FORM_MATERIAL_METAS[FORM_TRISO][0], BK_CF_FORM_MATERIAL_METAS[FORM_TRISO][1],
				BK_CF_FORM_MATERIAL_METAS[FORM_TRISO][2]}, new int[] {1, 1, 1}); // LECm-247
		reprocessMaterials(266,
			new int[] {BK_CF_FORM_MATERIAL_METAS[FORM_TRISO][0], BK_CF_FORM_MATERIAL_METAS[FORM_TRISO][1],
				BK_CF_FORM_MATERIAL_METAS[FORM_TRISO][2], BK_CF_FORM_MATERIAL_METAS[FORM_TRISO][4]},
			new int[] {4, 1, 1, 1}); // HECm-247

		// Six Bk/Cf fuel families in carbide, oxide, nitride and ZA forms.
		reprocessBkCfFamily(0, new int[] {0, 1, 2, 4}, new int[] {5, 1, 1, 1}); // LEB-248
		reprocessBkCfFamily(1, new int[] {1, 2, 4, 5}, new int[] {1, 1, 2, 3}); // HEB-248
		reprocessBkCfFamily(2, new int[] {5, 5, 5, 5}, new int[] {2, 2, 2, 2}); // LECf-249
		reprocessBkCfFamily(3, new int[] {3, 5, 5, 5}, new int[] {1, 2, 2, 2}); // HECf-249
		reprocessBkCfFamily(4, new int[] {5, 5, 5, 5}, new int[] {2, 2, 2, 2}); // LECf-251
		reprocessBkCfFamily(5, new int[] {5, 5, 5, 5}, new int[] {2, 2, 2, 1}); // HECf-251
	}

	/** Translate upstream ingot counts to nine tiny fragments per ingot. */
	private void reprocessUpstream(int depletedCell,
			int out1, int ingots1, int out2, int ingots2, int out3, int ingots3, int out4, int ingots4) {
		List<ItemStack> products = new ArrayList<ItemStack>(4);
		products.add(oreStackStack(out1, ingots1 * TINY_PARTS_PER_INGOT));
		products.add(oreStackStack(out2, ingots2 * TINY_PARTS_PER_INGOT));
		products.add(oreStackStack(out3, ingots3 * TINY_PARTS_PER_INGOT));
		products.add(oreStackStack(out4, ingots4 * TINY_PARTS_PER_INGOT));
		addFuelReprocessingRecipe(depletedCell, products, ingots1 + ingots2 + ingots3 + ingots4);
	}

	/** Mix tiny fragments and full-size Bk/Cf material outputs. */
	private void reprocessUpstreamWithIsotopeOutputs(int depletedCell, int[] tinyMetas,
			int[] tinyIngots, int[] materialMetas, int[] materialCounts) {
		if (tinyMetas == null || tinyIngots == null || materialMetas == null || materialCounts == null
				|| tinyMetas.length != tinyIngots.length || materialMetas.length != materialCounts.length
				|| tinyMetas.length + materialMetas.length > MAX_MAIN_PRODUCTS) return;
		List<ItemStack> products = new ArrayList<ItemStack>(MAX_MAIN_PRODUCTS);
		int totalIngots = 0;
		for (int i = 0; i < tinyMetas.length; i++) {
			if (tinyIngots[i] < 1) return;
			products.add(oreStackStack(tinyMetas[i], tinyIngots[i] * TINY_PARTS_PER_INGOT));
			totalIngots += tinyIngots[i];
		}
		for (int i = 0; i < materialMetas.length; i++) {
			if (materialCounts[i] < 1 || materialCounts[i] > 64) return;
			products.add(new ItemStack(NCItems.material, materialCounts[i], materialMetas[i]));
			totalIngots += materialCounts[i];
		}
		addFuelReprocessingRecipe(depletedCell, products, totalIngots);
	}

	private void reprocessMaterials(int depletedCell, int[] materialMetas, int[] materialCounts) {
		reprocessUpstreamWithIsotopeOutputs(depletedCell, new int[0], new int[0], materialMetas, materialCounts);
	}

	/** Register the upstream's four solid forms for one of the six Bk/Cf fuels. */
	private void reprocessBkCfFamily(int family, int[] isotopeIndexes, int[] materialCounts) {
		if (family < 0 || family >= 6 || isotopeIndexes == null || materialCounts == null
				|| isotopeIndexes.length != materialCounts.length || isotopeIndexes.length > MAX_MAIN_PRODUCTS) return;
		for (int form = FORM_TRISO; form <= FORM_ZA; form++) {
			int depletedCell = form == FORM_TRISO ? 153 + family : 195 + family * 3 + form - 1;
			int[] materialMetas = new int[isotopeIndexes.length];
			for (int i = 0; i < isotopeIndexes.length; i++) {
				int isotopeIndex = isotopeIndexes[i];
				if (isotopeIndex < 0 || isotopeIndex >= BK_CF_FORM_MATERIAL_METAS[form].length
						|| materialCounts[i] < 1 || materialCounts[i] > 64) return;
				materialMetas[i] = BK_CF_FORM_MATERIAL_METAS[form][isotopeIndex];
			}
			reprocessMaterials(depletedCell, materialMetas, materialCounts);
		}
	}

	private void reprocessUpstreamWithBerkelium247(int depletedCell, int[] isotopeMetas,
			int[] ingotCounts, int berkeliumIngots) {
		if (isotopeMetas == null || ingotCounts == null || isotopeMetas.length != ingotCounts.length
				|| isotopeMetas.length > MAX_MAIN_PRODUCTS - 1 || berkeliumIngots < 1) return;
		reprocessUpstreamWithIsotopeOutputs(depletedCell, isotopeMetas, ingotCounts,
			new int[] {BK_CF_FORM_MATERIAL_METAS[FORM_TRISO][0]}, new int[] {berkeliumIngots});
	}

	/** Build the upstream's eight ordered output positions for one depleted cell. */
	private void addFuelReprocessingRecipe(int depletedCell, List<ItemStack> products, int totalIngots) {
		if (products == null || products.size() > MAX_MAIN_PRODUCTS || totalIngots < 0) return;
		WasteProfile profile = wasteProfile(depletedCell);
		int extraReturn = 9 - totalIngots;
		List<RecipeOutput> outputs = new ArrayList<RecipeOutput>(outputSize);
		outputs.add(guaranteedOutput(products, 0));
		outputs.add(guaranteedOutput(products, 1));
		outputs.add(profile == null ? emptyOutput()
			: chanceOreOutput(profile.firstWaste, 2, profile.firstChance));
		if (profile != null && profile.form == FORM_TRISO) {
			outputs.add(oreOutput("dustGraphite", Math.max(1, extraReturn + 2)));
		} else if (profile != null && profile.form == FORM_ZA && extraReturn > 0) {
			outputs.add(oreOutput("dustZirconium", extraReturn));
		} else {
			outputs.add(emptyOutput());
		}
		outputs.add(guaranteedOutput(products, 2));
		outputs.add(guaranteedOutput(products, 3));
		outputs.add(profile == null ? emptyOutput()
			: chanceOreOutput(profile.secondWaste, 2, profile.secondChance));
		outputs.add(profile != null && profile.form == FORM_TRISO ? siliconCarbideOutput() : emptyOutput());
		if (outputs.size() != outputSize) return;

		List<RecipeInput> inputs = new ArrayList<RecipeInput>(1);
		inputs.add(RecipeInput.of(new ItemStack(NCItems.fuel, 1, depletedCell)));
		addRecipe(new MachineRecipe(inputs, outputs, 0));
	}

	private RecipeOutput guaranteedOutput(List<ItemStack> products, int index) {
		return index < products.size() ? RecipeOutput.of(products.get(index)) : emptyOutput();
	}

	private RecipeOutput emptyOutput() {
		return RecipeOutput.of((ItemStack) null);
	}

	private RecipeOutput oreOutput(String oreName, int amount) {
		RecipeOutput output = toOutput(oreStack(oreName, amount));
		return output == null ? emptyOutput() : output;
	}

	/** Upstream chance items are rolled independently, not as one all-or-none stack. */
	private RecipeOutput chanceOreOutput(String oreName, int maxAmount, int chancePercent) {
		if (chancePercent <= 0 || maxAmount <= 0) return emptyOutput();
		RecipeOutput output = toOutput(oreStack(oreName, maxAmount));
		return output == null ? emptyOutput()
			: RecipeOutput.chanceEach(output.stack(), maxAmount, chancePercent / 100F);
	}

	private RecipeOutput siliconCarbideOutput() {
		RecipeOutput dust = toOutput(oreStack("dustSiliconCarbide", 1));
		return dust == null ? oreOutput("ingotSiliconCarbide", 1) : dust;
	}

	private WasteProfile wasteProfile(int depletedCell) {
		if (depletedCell >= PebbleFissionFuelData.FIRST_ADDED_DEPLETED_META
				&& depletedCell < PebbleFissionFuelData.FIRST_ADDED_PELLET_META) {
			return addedPebbleWasteProfile(depletedCell - PebbleFissionFuelData.FIRST_ADDED_DEPLETED_META);
		}
		if (depletedCell >= 153 && depletedCell <= 158) {
			return bkCfWasteProfile(depletedCell - 153, FORM_TRISO);
		}
		if (depletedCell >= 195 && depletedCell <= 212) {
			int offset = depletedCell - 195;
			return bkCfWasteProfile(offset / 3, FORM_OXIDE + offset % 3);
		}
		switch (depletedCell) {
			case 22: case 67: case 119: case 129:
				return profile("dustMolybdenum", "dustCesium137", 25, 25, fuelForm(depletedCell));
			case 23: case 68: case 120: case 130:
				return profile("dustMolybdenum", "dustCesium137", 75, 75, fuelForm(depletedCell));
			case 24: case 26: case 30: case 32: case 69: case 73:
				return profile("dustStrontium90", "dustPromethium147", 25, 25, fuelForm(depletedCell));
			case 25: case 31: case 70: case 74:
				return profile("dustStrontium90", "dustPromethium147", 75, 75, fuelForm(depletedCell));
			case 27: case 28: case 71: case 78:
				return profile("dustStrontium90", "dustCesium137", 25, 25, fuelForm(depletedCell));
			case 29: case 72:
				return profile("dustStrontium90", "dustCesium137", 75, 75, fuelForm(depletedCell));
			case 121: case 123: case 131: case 133:
				return profile("dustMolybdenum", "dustPromethium147", 25, 25, fuelForm(depletedCell));
			case 122: case 124: case 132: case 134:
				return profile("dustMolybdenum", "dustPromethium147", 75, 75, fuelForm(depletedCell));
			case 125: case 127: case 135: case 137:
				return profile("dustMolybdenum", "dustEuropium155", 30, 20, fuelForm(depletedCell));
			case 126: case 128: case 136: case 138:
				return profile("dustMolybdenum", "dustEuropium155", 90, 60, fuelForm(depletedCell));
			default:
				return null;
		}
	}

	private WasteProfile addedPebbleWasteProfile(int profileIndex) {
		switch (profileIndex) {
			case 0: case 1:
				return profile("dustStrontium90", "dustCesium137", 25, 25, FORM_TRISO);
			case 2:
				return profile("dustStrontium90", "dustCesium137", 75, 75, FORM_TRISO);
			case 3: case 5:
				return profile("dustMolybdenum", "dustCesium137", 25, 25, FORM_TRISO);
			case 4: case 6:
				return profile("dustMolybdenum", "dustCesium137", 75, 75, FORM_TRISO);
			case 7: case 9: case 11: case 12:
				return profile("dustStrontium90", "dustPromethium147", 25, 25, FORM_TRISO);
			case 8: case 10:
				return profile("dustStrontium90", "dustPromethium147", 75, 75, FORM_TRISO);
			case 13: case 15:
				return profile("dustMolybdenum", "dustPromethium147", 25, 25, FORM_TRISO);
			case 14: case 16:
				return profile("dustMolybdenum", "dustPromethium147", 75, 75, FORM_TRISO);
			case 17: case 19:
				return profile("dustMolybdenum", "dustEuropium155", 30, 20, FORM_TRISO);
			case 18: case 20:
				return profile("dustMolybdenum", "dustEuropium155", 90, 60, FORM_TRISO);
			default:
				return null;
		}
	}

	private WasteProfile bkCfWasteProfile(int family, int form) {
		if (family < 0 || family >= 6) return null;
		boolean highEnriched = family % 2 == 1;
		int split = family < 2 ? 50 : 60;
		int enrichmentFactor = highEnriched ? 3 : 1; // upstream m = 1.5 or 0.5
		String secondWaste = family < 4 ? "dustPromethium147" : "dustEuropium155";
		return profile("dustRuthenium106", secondWaste,
			split * enrichmentFactor / 2, (100 - split) * enrichmentFactor / 2, form);
	}

	private WasteProfile profile(String firstWaste, String secondWaste,
			int firstChance, int secondChance, int form) {
		return new WasteProfile(firstWaste, secondWaste, firstChance, secondChance, form);
	}

	private int fuelForm(int depletedCell) {
		if ((depletedCell >= 67 && depletedCell <= 74) || depletedCell == 78
				|| (depletedCell >= 129 && depletedCell <= 138)) return FORM_OXIDE;
		return FORM_TRISO;
	}

	private static final class WasteProfile {
		private final String firstWaste;
		private final String secondWaste;
		private final int firstChance;
		private final int secondChance;
		private final int form;

		private WasteProfile(String firstWaste, String secondWaste,
				int firstChance, int secondChance, int form) {
			this.firstWaste = firstWaste;
			this.secondWaste = secondWaste;
			this.firstChance = firstChance;
			this.secondChance = secondChance;
			this.form = form;
		}
	}

	/** Tiny isotopes share one metadata item, so the stack count carries yield. */
	private ItemStack oreStackStack(int meta, int size) {
		return new ItemStack(NCItems.material, Math.max(1, Math.min(size, 64)), meta);
	}
}
