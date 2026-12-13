package nc.crafting.machine;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import nc.crafting.NCRecipeHelper;
import nc.crafting.recipe.FluidProcessRecipe;
import nc.crafting.recipe.FluidRecipeHelper;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

/** Item compatibility recipes plus the upstream liquid centrifuging chains. */
public class CentrifugeRecipes extends NCRecipeHelper {
	private static final CentrifugeRecipes recipes = new CentrifugeRecipes();
	private List<FluidProcessRecipe> liquidRecipes;

	public CentrifugeRecipes() {
		super(1, 4);
	}

	public static final CentrifugeRecipes instance() {
		return recipes;
	}

	@Override
	public void addRecipes() {
		liquidRecipes = new ArrayList<FluidProcessRecipe>();

		// Legacy item recipes remain available for existing 1.7.10 worlds.
		addRecipe(oreStack("dustUranium", 1), oreStack("dustUranium", 1),
			oreStack("dustLead", 1), oreStack("dustThorium", 1), oreStack("dustBoron", 1));
		addRecipe(oreStack("dustThorium", 1), oreStack("dustThorium", 1),
			oreStack("dustLead", 1), oreStack("dustUranium", 1), oreStack("dustLithium", 1));
		addRecipe(oreStack("dustBoron", 1), oreStack("dustBoron", 1),
			oreStack("dustLithium", 1), oreStack("dustGraphite", 1), oreStack("dustCoal", 1));
		addRecipe(oreStack("dustLithium", 1), oreStack("dustLithium", 1),
			oreStack("dustBoron", 1), oreStack("dustGraphite", 1), oreStack("dustCoal", 1));
		addRecipe(new ItemStack(Items.redstone, 1), new ItemStack(Items.redstone, 1),
			new ItemStack(Items.glowstone_dust, 1), oreStack("dustGold", 1), oreStack("dustCopper", 1));
		addRecipe(new ItemStack(Items.glowstone_dust, 1), new ItemStack(Items.glowstone_dust, 1),
			oreStack("dustGold", 1), new ItemStack(Items.redstone, 1), oreStack("dustSilver", 1));
		addRecipe(oreStack("gemQuartz", 1), oreStack("gemQuartz", 1),
			new ItemStack(Items.glowstone_dust, 1), oreStack("dustTin", 1), oreStack("dustIron", 1));
		addRecipe(oreStack("gemLapis", 1), oreStack("gemLapis", 1),
			oreStack("dustBoron", 1), oreStack("dustLead", 1), oreStack("dustGold", 1));
		addRecipe(oreStack("gemDiamond", 1), oreStack("gemDiamond", 1),
			oreStack("dustGraphite", 1), oreStack("dustObsidian", 1), oreStack("dustQuartz", 1));

		// Upstream 2.19d fluid separations.
		fluid(new String[] {"redstone_ethanol"}, new int[] {500},
			new String[] {"ethanol", "redstone", null, null}, new int[] {500, 400, 0, 0}, 1D, 0.5D);
		fluid(new String[] {"bacro_nio"}, new int[] {72},
			new String[] {"nickel_oxide", "bacro", null, null}, new int[] {72, 72, 0, 0}, 0.5D, 0.5D);

		// Isotope separation, NAK coolant recovery and TBU conversion.
		fluid(new String[] {"boron"}, new int[] {144},
			new String[] {"boron11", "boron10", null, null}, new int[] {144, 48, 0, 0}, 1D, 1D);
		fluid(new String[] {"lithium"}, new int[] {144},
			new String[] {"lithium7", "lithium6", null, null}, new int[] {144, 48, 0, 0}, 1D, 1D);
		addCoolantNAKRecipes();

		fluid(new String[] {"thorium"}, new int[] {144},
			new String[] {"fuel_tbu", "thorium_230", null, null}, new int[] {144, 16, 0, 0}, 1D, 1D);
		fluid(new String[] {"thorium_fluoride"}, new int[] {144},
			new String[] {"fuel_tbu_fluoride", "thorium_230_fluoride", null, null}, new int[] {144, 16, 0, 0}, 1D, 1D);
		fluid(new String[] {"thorium_fluoride_flibe"}, new int[] {144},
			new String[] {"fuel_tbu_fluoride_flibe", "thorium_230_fluoride_flibe", null, null}, new int[] {144, 16, 0, 0}, 1D, 1D);

		addFuelIsotopeRecipes("eu", "uranium", 238, 233, 235);
		addFuelIsotopeRecipes("en", "neptunium", 237, 236);
		addFuelIsotopeRecipes("ep", "plutonium", 242, 239, 241);
		addFuelIsotopeRecipes("ea", "americium", 243, 242);
		addFuelIsotopeRecipes("ecm", "curium", 246, 243, 245, 247);
		addFuelIsotopeRecipes("eb", "berkelium", 247, 248);
		addFuelIsotopeRecipes("ecf", "californium", 252, 249, 251);

		addIsotopeMixRecipes("uranium", 238, 235);
		addIsotopeMixRecipes("plutonium", 239, 242);
		addIsotopeFLIBERecipes("thorium", 230);
		addIsotopeFLIBERecipes("uranium", 233, 235, 238);
		addIsotopeFLIBERecipes("neptunium", 236, 237);
		addIsotopeFLIBERecipes("plutonium", 238, 239, 241, 242);
		addIsotopeFLIBERecipes("americium", 241, 242, 243);
		addIsotopeFLIBERecipes("curium", 243, 245, 246, 247);
		addIsotopeFLIBERecipes("berkelium", 247, 248);
		addIsotopeFLIBERecipes("californium", 249, 250, 251, 252);

		fluid(new String[] {"fuel_tbu_fluoride_flibe"}, new int[] {288},
			new String[] {"fuel_tbu_fluoride", "flibe", null, null}, new int[] {144, 144, 0, 0}, 1D, 1D);
		fluid(new String[] {"depleted_fuel_tbu_fluoride_flibe"}, new int[] {288},
			new String[] {"depleted_fuel_tbu_fluoride", "flibe", null, null}, new int[] {144, 144, 0, 0}, 1D, 1D);
		addFissionFuelFLIBERecipes("eu", 233, 235);
		addFissionFuelFLIBERecipes("en", 236);
		addFissionFuelFLIBERecipes("ep", 239, 241);
		addFissionFuelFLIBERecipes("ea", 242);
		addFissionFuelFLIBERecipes("ecm", 243, 245, 247);
		addFissionFuelFLIBERecipes("eb", 248);
		addFissionFuelFLIBERecipes("ecf", 249, 251);

		// Depleted-fuel reprocessing into four actinide fractions.
		addReprocessingRecipes("tbu", "uranium_233", 4, "uranium_235", 2, "neptunium_236", 2, "neptunium_237", 8);
		addReprocessingRecipes("leu_235", "uranium_238", 10, "neptunium_237", 2, "plutonium_239", 2, "plutonium_241", 2);
		addReprocessingRecipes("heu_235", "uranium_238", 5, "neptunium_237", 4, "plutonium_239", 1, "plutonium_242", 6);
		addReprocessingRecipes("leu_233", "plutonium_239", 1, "plutonium_241", 1, "plutonium_242", 8, "americium_243", 6);
		addReprocessingRecipes("heu_233", "neptunium_236", 8, "neptunium_237", 2, "plutonium_242", 4, "americium_243", 2);
		addReprocessingRecipes("len_236", "neptunium_237", 1, "plutonium_242", 8, "americium_242", 2, "americium_243", 5);
		addReprocessingRecipes("hen_236", "uranium_238", 4, "plutonium_238", 2, "plutonium_239", 2, "plutonium_242", 8);
		addReprocessingRecipes("lep_239", "plutonium_239", 2, "plutonium_242", 6, "curium_243", 1, "curium_246", 7);
		addReprocessingRecipes("hep_239", "americium_241", 2, "americium_242", 6, "curium_245", 2, "curium_246", 6);
		addReprocessingRecipes("lep_241", "plutonium_242", 1, "americium_242", 1, "americium_243", 2, "curium_246", 12);
		addReprocessingRecipes("hep_241", "americium_241", 2, "curium_245", 2, "curium_246", 6, "curium_247", 6);
		addReprocessingRecipes("lea_242", "curium_243", 2, "curium_245", 2, "curium_246", 10, "curium_247", 2);
		addReprocessingRecipes("hea_242", "curium_245", 4, "curium_246", 8, "curium_247", 2, "berkelium_247", 2);
		addReprocessingRecipes("lecm_243", "curium_246", 8, "berkelium_247", 4, "berkelium_248", 2, "californium_249", 2);
		addReprocessingRecipes("hecm_243", "curium_246", 6, "berkelium_247", 6, "berkelium_248", 2, "californium_249", 2);
		addReprocessingRecipes("lecm_245", "berkelium_247", 10, "berkelium_248", 2, "californium_249", 1, "californium_252", 3);
		addReprocessingRecipes("hecm_245", "berkelium_247", 12, "berkelium_248", 1, "californium_249", 1, "californium_251", 2);
		addReprocessingRecipes("lecm_247", "berkelium_247", 5, "berkelium_248", 1, "californium_251", 2, "californium_252", 8);
		addReprocessingRecipes("hecm_247", "berkelium_248", 2, "californium_249", 2, "californium_251", 6, "californium_252", 6);
		addReprocessingRecipes("leb_248", "californium_249", 1, "californium_251", 1, "californium_252", 7, "californium_252", 7);
		addReprocessingRecipes("heb_248", "californium_250", 2, "californium_251", 2, "californium_252", 6, "californium_252", 6);
		addReprocessingRecipes("lecf_249", "californium_250", 4, "californium_251", 2, "californium_252", 5, "californium_252", 5);
		addReprocessingRecipes("hecf_249", "californium_250", 8, "californium_251", 4, "californium_252", 2, "californium_252", 2);
		addReprocessingRecipes("lecf_251", "californium_251", 1, "californium_252", 5, "californium_252", 5, "californium_252", 5);
		addReprocessingRecipes("hecf_251", "californium_251", 4, "californium_252", 4, "californium_252", 4, "californium_252", 4);
	}

	private void addCoolantNAKRecipes() {
		// Retain the 1.7.10-only fluid IDs for existing saves and integrations.
		coolant("liquidhelium", 500);
		coolant("ender", 1000);

		// Full 2.19d coolant list with upstream volumes and process multipliers.
		coolantUpstream("iron", 144);
		coolantUpstream("redstone", 200);
		coolantUpstream("quartz", 1332);
		coolantUpstream("obsidian", 360);
		coolantUpstream("nether_brick", 360);
		coolantUpstream("glowstone", 500);
		coolantUpstream("lapis", 1332);
		coolantUpstream("gold", 144);
		coolantUpstream("prismarine", 144);
		coolantUpstream("slime", 288);
		coolantUpstream("end_stone", 360);
		coolantUpstream("purpur", 360);
		coolantUpstream("diamond", 666);
		coolantUpstream("emerald", 666);
		coolantUpstream("copper", 144);
		coolantUpstream("tin", 144);
		coolantUpstream("lead", 144);
		coolantUpstream("boron", 144);
		coolantUpstream("lithium", 144);
		coolantUpstream("magnesium", 144);
		coolantUpstream("manganese", 144);
		coolantUpstream("aluminum", 144);
		coolantUpstream("silver", 144);
		coolantUpstream("fluorite", 1332);
		coolantUpstream("villiaumite", 1332);
		coolantUpstream("carobbiite", 1332);
		coolantUpstream("arsenic", 1332);
		coolantUpstream("liquid_nitrogen", 250);
		coolantUpstream("liquid_helium", 250);
		coolantUpstream("enderium", 144);
		coolantUpstream("cryotheum", 250);
	}

	private void coolant(String name, int productAmount) {
		fluid(new String[] {name + "_nak"}, new int[] {576},
			new String[] {name, "nak", null, null}, new int[] {productAmount, 576, 0, 0}, 2D, 1D);
	}

	private void coolantUpstream(String name, int productAmount) {
		fluid(new String[] {name + "_nak"}, new int[] {144},
			new String[] {name, "nak", null, null}, new int[] {productAmount, 144, 0, 0}, 0.5D, 1D);
	}

	private void addFuelIsotopeRecipes(String suffix, String element, int fertile, int... fissiles) {
		for (String type : new String[] {"", "_fluoride"}) {
			for (int fissile : fissiles) {
				fluid(new String[] {"fuel_l" + suffix + "_" + fissile + type}, new int[] {144},
					new String[] {element + "_" + fertile + type, element + "_" + fissile + type, null, null},
					new int[] {128, 16, 0, 0}, 1D, 1D);
				fluid(new String[] {"fuel_h" + suffix + "_" + fissile + type}, new int[] {144},
					new String[] {element + "_" + fertile + type, element + "_" + fissile + type, null, null},
					new int[] {80, 64, 0, 0}, 1D, 1D);
			}
		}
	}

	private void addIsotopeMixRecipes(String element, int major, int minor) {
		for (String type : new String[] {"", "_fluoride", "_fluoride_flibe"}) {
			fluid(new String[] {element + type}, new int[] {144},
				new String[] {element + "_" + major + type, element + "_" + minor + type, null, null},
				new int[] {144, 16, 0, 0}, 1D, 1D);
		}
	}

	private void addIsotopeFLIBERecipes(String element, int... isotopes) {
		for (int isotope : isotopes) {
			String name = element + "_" + isotope;
			fluid(new String[] {name + "_fluoride_flibe"}, new int[] {288},
				new String[] {name + "_fluoride", "flibe", null, null}, new int[] {144, 144, 0, 0}, 1D, 1D);
		}
	}

	private void addFissionFuelFLIBERecipes(String suffix, int... isotopes) {
		String[] forms = {"fuel_l", "fuel_h", "depleted_fuel_l", "depleted_fuel_h"};
		for (int isotope : isotopes) {
			for (String form : forms) {
				String fuel = form + suffix + "_" + isotope;
				fluid(new String[] {fuel + "_fluoride_flibe"}, new int[] {288},
					new String[] {fuel + "_fluoride", "flibe", null, null}, new int[] {144, 144, 0, 0}, 1D, 1D);
			}
		}
	}

	private void addReprocessingRecipes(String fuel, String out1, int n1, String out2, int n2,
			String out3, int n3, String out4, int n4) {
		fluid(new String[] {"depleted_fuel_" + fuel}, new int[] {324},
			new String[] {out1, out2, out3, out4}, new int[] {16 * n1, 16 * n2, 16 * n3, 16 * n4}, 0.5D, 0.5D);
	}

	private void fluid(String[] inputs, int[] inputAmounts, String[] outputs, int[] outputAmounts,
			double timeMultiplier, double powerMultiplier) {
		FluidRecipeHelper.add(liquidRecipes, inputs, inputAmounts, outputs, outputAmounts,
			timeMultiplier, powerMultiplier);
	}

	public List<FluidProcessRecipe> fluidRecipes() {
		return Collections.unmodifiableList(liquidRecipes);
	}
}
