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
	private static final int INGOT_VOLUME = 144;
	private static final int NUGGET_VOLUME = INGOT_VOLUME / 9;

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
		// Upstream ratios use 12 boron nuggets and 10 lithium nuggets per batch.
		fluid(new String[] {"boron"}, new int[] {NUGGET_VOLUME * 12},
			new String[] {"boron11", "boron10", null, null},
			new int[] {INGOT_VOLUME, NUGGET_VOLUME * 3, 0, 0}, 4D / 3D, 1D);
		fluid(new String[] {"lithium"}, new int[] {NUGGET_VOLUME * 10},
			new String[] {"lithium7", "lithium6", null, null},
			new int[] {INGOT_VOLUME, NUGGET_VOLUME, 0, 0}, 10D / 9D, 1D);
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
		// SaltMixerRecipes produces fuel_mix_* IDs in this 1.7.10 port;
		// split them using the upstream MIX-239/MIX-241 isotope ratios.
		for (int fissile : new int[] {239, 241}) {
			fluid(new String[] {"fuel_mix_" + fissile}, new int[] {144},
				new String[] {"uranium_238", "plutonium_" + fissile, null, null},
				new int[] {128, 16, 0, 0}, 1D, 1D);
		}
		addFuelIsotopeRecipes("ea", "americium", 243, 242);
		addFuelIsotopeRecipes("ecm", "curium", 246, 243, 245, 247);
		addFuelIsotopeRecipes("eb", "berkelium", 247, 248);
		addFuelIsotopeRecipes("ecf", "californium", 252, 249, 251);

		// Upstream uranium isotope separation: 10 nugget-volumes yield 9 U-238 + 1 U-235.
		fluid(new String[] {"uranium"}, new int[] {NUGGET_VOLUME * 10},
			new String[] {"uranium_238", "uranium_235", null, null},
			new int[] {INGOT_VOLUME, NUGGET_VOLUME, 0, 0}, 10D / 9D, 1D);
		// Retain this additional 1.7.10 port recipe for the available plutonium fluid.
		addIsotopeMixRecipes("plutonium", 239, 242);
		addIsotopeFLIBERecipes("thorium", 230);
		addIsotopeFLIBERecipes("uranium", 233, 235, 238);
		addIsotopeFLIBERecipes("neptunium", 236, 237);
		addIsotopeFLIBERecipes("plutonium", 238, 239, 241, 242);
		addIsotopeFLIBERecipes("americium", 241, 242, 243);
		addIsotopeFLIBERecipes("curium", 243, 245, 246, 247);
		addIsotopeFLIBERecipes("berkelium", 247, 248);
		addIsotopeFLIBERecipes("californium", 249, 250, 251, 252);

		addFissionFluidFLIBERecipes("fuel_tbu");
		addFissionFluidFLIBERecipes("depleted_fuel_tbu");
		addFissionFuelFLIBERecipes("eu", 233, 235);
		addFissionFuelFLIBERecipes("en", 236);
		addFissionFuelFLIBERecipes("ep", 239, 241);
		addFissionFuelFLIBERecipes("ea", 242);
		addFissionFuelFLIBERecipes("ecm", 243, 245, 247);
		addFissionFuelFLIBERecipes("eb", 248);
		addFissionFuelFLIBERecipes("ecf", 249, 251);
		addFissionFluidFLIBERecipes("fuel_mix_239");
		addFissionFluidFLIBERecipes("depleted_fuel_mix_239");
		addFissionFluidFLIBERecipes("fuel_mix_241");
		addFissionFluidFLIBERecipes("depleted_fuel_mix_241");

		// Depleted-fuel actinide fractions follow the upstream 2.19d isotope ratios.
		addReprocessingRecipes("tbu", "uranium_233", 1, "uranium_238", 5, "neptunium_236", 1, "neptunium_237", 1);
		addReprocessingRecipes("leu_233", "uranium_238", 5, "plutonium_241", 1, "plutonium_242", 1, "americium_243", 1);
		addReprocessingRecipes("heu_233", "uranium_235", 1, "uranium_238", 2, "plutonium_242", 3, "americium_243", 1);
		addReprocessingRecipes("leu_235", "uranium_238", 4, "plutonium_239", 1, "plutonium_242", 2, "americium_243", 1);
		addReprocessingRecipes("heu_235", "uranium_238", 3, "neptunium_236", 1, "plutonium_242", 2, "americium_243", 1);
		addReprocessingRecipes("len_236", "uranium_238", 4, "neptunium_237", 1, "plutonium_241", 1, "plutonium_242", 2);
		addReprocessingRecipes("hen_236", "uranium_238", 4, "plutonium_238", 1, "plutonium_241", 1, "plutonium_242", 1);
		addReprocessingRecipes("lep_239", "plutonium_242", 5, "americium_242", 1, "americium_243", 1, "curium_246", 1);
		addReprocessingRecipes("hep_239", "plutonium_241", 1, "americium_242", 1, "americium_243", 4, "curium_243", 1);
		addReprocessingRecipes("lep_241", "plutonium_242", 5, "americium_243", 1, "curium_246", 1, "berkelium_247", 1);
		addReprocessingRecipes("hep_241", "americium_241", 1, "americium_242", 1, "americium_243", 3, "curium_246", 2);
		addReprocessingRecipes("mix_239", "uranium_238", 4, "plutonium_241", 1, "plutonium_242", 2, "americium_243", 1);
		addReprocessingRecipes("mix_241", "uranium_238", 3, "plutonium_241", 1, "plutonium_242", 3, "americium_243", 1);
		addReprocessingRecipes("lea_242", "americium_243", 3, "curium_245", 1, "curium_246", 3, "berkelium_248", 1);
		addReprocessingRecipes("hea_242", "americium_243", 3, "curium_243", 1, "curium_246", 2, "berkelium_247", 1);
		addReprocessingRecipes("lecm_243", "curium_246", 4, "curium_247", 1, "berkelium_247", 2, "berkelium_248", 1);
		addReprocessingRecipes("hecm_243", "curium_245", 1, "curium_246", 3, "berkelium_247", 2, "berkelium_248", 1);
		addReprocessingRecipes("lecm_245", "curium_246", 4, "curium_247", 1, "berkelium_247", 2, "californium_249", 1);
		addReprocessingRecipes("hecm_245", "curium_246", 3, "curium_247", 1, "berkelium_247", 2, "californium_249", 1);
		addReprocessingRecipes("lecm_247", "curium_246", 5, "berkelium_247", 1, "berkelium_248", 1, "californium_249", 1);
		addReprocessingRecipes("hecm_247", "berkelium_247", 4, "berkelium_248", 1, "californium_249", 1, "californium_251", 1);
		addReprocessingRecipes("leb_248", "berkelium_247", 5, "berkelium_248", 1, "californium_249", 1, "californium_251", 1);
		addReprocessingRecipes("heb_248", "berkelium_248", 1, "californium_249", 1, "californium_251", 2, "californium_252", 3);
		addReprocessingRecipes("lecf_249", "californium_252", 2, "californium_252", 2, "californium_252", 2, "californium_252", 2);
		addReprocessingRecipes("hecf_249", "californium_250", 1, "californium_252", 2, "californium_252", 2, "californium_252", 2);
		addReprocessingRecipes("lecf_251", "californium_252", 2, "californium_252", 2, "californium_252", 2, "californium_252", 2);
		addReprocessingRecipes("hecf_251", "californium_252", 2, "californium_252", 2, "californium_252", 2, "californium_252", 1);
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
					new int[] {NUGGET_VOLUME * 6, NUGGET_VOLUME * 3, 0, 0}, 1D, 1D);
			}
		}
	}

	private void addIsotopeMixRecipes(String element, int major, int minor) {
		for (String type : new String[] {"", "_fluoride", "_fluoride_flibe"}) {
			fluid(new String[] {element + type}, new int[] {NUGGET_VOLUME * 10},
				new String[] {element + "_" + major + type, element + "_" + minor + type, null, null},
				new int[] {INGOT_VOLUME, NUGGET_VOLUME, 0, 0}, 10D / 9D, 1D);
		}
	}

	private void addIsotopeFLIBERecipes(String element, int... isotopes) {
		for (int isotope : isotopes) {
			addFissionFluidFLIBERecipes(element + "_" + isotope);
		}
	}

	private void addFissionFuelFLIBERecipes(String suffix, int... isotopes) {
		String[] forms = {"fuel_l", "fuel_h", "depleted_fuel_l", "depleted_fuel_h"};
		for (int isotope : isotopes) {
			for (String form : forms) {
				addFissionFluidFLIBERecipes(form + suffix + "_" + isotope);
			}
		}
	}

	private void addReprocessingRecipes(String fuel, String out1, int n1, String out2, int n2,
			String out3, int n3, String out4, int n4) {
		// Upstream consumes one ingot-volume (144 mB) and uses normal process
		// multipliers. This port has four output tanks, so it retains the four
		// actinide fractions but cannot expose upstream's two chance-waste streams.
		fluid(new String[] {"depleted_fuel_" + fuel}, new int[] {144},
			new String[] {out1, out2, out3, out4}, new int[] {16 * n1, 16 * n2, 16 * n3, 16 * n4}, 1D, 1D);
	}

	private void addFissionFluidFLIBERecipes(String fuel) {
		fluid(new String[] {fuel + "_fluoride_flibe"}, new int[] {INGOT_VOLUME / 2},
			new String[] {fuel + "_fluoride", "flibe", null, null},
			new int[] {INGOT_VOLUME / 2, INGOT_VOLUME / 2, 0, 0}, 0.5D, 1D);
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
