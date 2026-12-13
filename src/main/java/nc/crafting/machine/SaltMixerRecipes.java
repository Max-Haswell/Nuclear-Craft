package nc.crafting.machine;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import nc.crafting.NCRecipeHelper;
import nc.crafting.recipe.FluidProcessRecipe;
import nc.crafting.recipe.FluidRecipeHelper;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

/** Item compatibility recipes plus the upstream fluid-mixing and alloy chains. */
public class SaltMixerRecipes extends NCRecipeHelper {
	private static final int INGOT_VOLUME = 144;
	private static final int NUGGET_VOLUME = INGOT_VOLUME / 9;
	private static final int BUCKET_VOLUME = 1000;
	private static final int EUM_DUST_VOLUME = 250;

	private static final SaltMixerRecipes recipes = new SaltMixerRecipes();
	private List<FluidProcessRecipe> liquidRecipes;

	public SaltMixerRecipes() {
		super(2, 1);
	}

	public static final SaltMixerRecipes instance() {
		return recipes;
	}

	@Override
	public void addRecipes() {
		liquidRecipes = new ArrayList<FluidProcessRecipe>();

		// Legacy item recipes remain available for existing 1.7.10 worlds.
		addRecipe(oreStack("dustSodium", 1), oreStack("dustPotassium", 1), oreStack("dustNaK", 1));
		addRecipe(oreStack("dustLithium", 1), oreStack("dustBeryllium", 1), oreStack("dustFLiBe", 1));
		addRecipe(oreStack("ingotSteel", 1), oreStack("dustBoron", 1), oreStack("ingotFerroboron", 1));
		addRecipe(oreStack("ingotFerroboron", 1), oreStack("dustLithium", 1), oreStack("ingotTough", 1));
		addRecipe(oreStack("dustSalt", 1), new ItemStack(Items.water_bucket, 1), oreStack("dustSaltSolution", 1));

		fluid(new String[] {"lif", "bef2"}, new int[] {INGOT_VOLUME, INGOT_VOLUME / 2},
			new String[] {"flibe"}, new int[] {INGOT_VOLUME / 2}, 0.5D, 1D);
		fluid(new String[] {"sodium", "potassium"}, new int[] {72, 288},
			new String[] {"nak"}, new int[] {144}, 1D, 1D);
		fluid(new String[] {"boron11", "boron10"}, new int[] {INGOT_VOLUME, NUGGET_VOLUME * 3},
			new String[] {"boron"}, new int[] {NUGGET_VOLUME * 12}, 4D / 3D, 1D);
		fluid(new String[] {"lithium7", "lithium6"}, new int[] {INGOT_VOLUME, NUGGET_VOLUME},
			new String[] {"lithium"}, new int[] {NUGGET_VOLUME * 10}, 10D / 9D, 1D);

		addAlloyRecipes("steel", INGOT_VOLUME / 2, "ferroboron", INGOT_VOLUME, "boron");
		addAlloyRecipes("ferroboron", INGOT_VOLUME / 2, "tough", INGOT_VOLUME, "lithium");
		fluid(new String[] {"coal", "diamond"}, new int[] {100, 333},
			new String[] {"hard_carbon"}, new int[] {144}, 1D, 1D);
		fluid(new String[] {"nickel", "chromium"}, new int[] {72, 72},
			new String[] {"nichrome"}, new int[] {144}, 1D, 1D);
		fluid(new String[] {"nichrome", "molybdenum"}, new int[] {108, 36},
			new String[] {"hastelloy"}, new int[] {144}, 1D, 1D);
		fluid(new String[] {"lead_platinum", "ender"}, new int[] {144, 250},
			new String[] {"enderium"}, new int[] {144}, 1D, 1D);
		fluid(new String[] {"radaway", "redstone"}, new int[] {250, 200},
			new String[] {"radaway_slow"}, new int[] {250}, 1D, 0.5D);
		fluid(new String[] {"ethanol", "redstone"}, new int[] {250, 200},
			new String[] {"redstone_ethanol"}, new int[] {250}, 1D, 0.5D);

		fluid(new String[] {"ice", "ethanol"}, new int[] {BUCKET_VOLUME, BUCKET_VOLUME / 4},
			new String[] {"slurry_ice"}, new int[] {BUCKET_VOLUME}, 1D, 1D);
		fluid(new String[] {"slurry_ice", "cryotheum"}, new int[] {BUCKET_VOLUME, EUM_DUST_VOLUME},
			new String[] {"emergency_coolant"}, new int[] {BUCKET_VOLUME}, 1D, 1D);

		fluid(new String[] {"chocolate_liquor", "cocoa_butter"}, new int[] {INGOT_VOLUME / 2, INGOT_VOLUME / 2},
			new String[] {"unsweetened_chocolate"}, new int[] {INGOT_VOLUME}, 0.5D, 0.5D);
		fluid(new String[] {"unsweetened_chocolate", "sugar"}, new int[] {INGOT_VOLUME, INGOT_VOLUME / 2},
			new String[] {"dark_chocolate"}, new int[] {INGOT_VOLUME}, 0.5D, 0.5D);
		fluid(new String[] {"dark_chocolate", "milk"}, new int[] {INGOT_VOLUME, BUCKET_VOLUME / 4},
			new String[] {"milk_chocolate"}, new int[] {INGOT_VOLUME * 2}, 0.5D, 0.5D);
		fluid(new String[] {"gelatin", "water"}, new int[] {INGOT_VOLUME / 2, BUCKET_VOLUME / 4},
			new String[] {"hydrated_gelatin"}, new int[] {INGOT_VOLUME / 2}, 0.5D, 0.5D);
		fluid(new String[] {"hydrated_gelatin", "sugar"}, new int[] {INGOT_VOLUME, INGOT_VOLUME / 2},
			new String[] {"marshmallow"}, new int[] {INGOT_VOLUME}, 1D, 0.5D);

		addCoolantNAKRecipes();
		addFuelIsotopeRecipes("eu", "uranium", 238, 233, 235);
		addFuelIsotopeRecipes("en", "neptunium", 237, 236);
		addFuelIsotopeRecipes("ep", "plutonium", 242, 239, 241);
		// Upstream also blends fertile uranium with plutonium to produce mixed fuel.
		fluid(new String[] {"uranium_238", "plutonium_239"}, new int[] {128, 16},
			new String[] {"fuel_mix_239"}, new int[] {144}, 1D, 1D);
		fluid(new String[] {"uranium_238", "plutonium_241"}, new int[] {128, 16},
			new String[] {"fuel_mix_241"}, new int[] {144}, 1D, 1D);
		addFuelIsotopeRecipes("ea", "americium", 243, 242);
		addFuelIsotopeRecipes("ecm", "curium", 246, 243, 245, 247);
		addFuelIsotopeRecipes("eb", "berkelium", 247, 248);
		addFuelIsotopeRecipes("ecf", "californium", 252, 249, 251);

		addElementFLIBERecipes("thorium", "uranium", "plutonium");
		fluid(new String[] {"fuel_tbu", "thorium_230"}, new int[] {144, 16},
			new String[] {"thorium"}, new int[] {144}, 1D, 1D);
		fluid(new String[] {"fuel_tbu_fluoride", "thorium_230_fluoride"}, new int[] {144, 16},
			new String[] {"thorium_fluoride"}, new int[] {144}, 1D, 1D);
		fluid(new String[] {"fuel_tbu_fluoride_flibe", "thorium_230_fluoride_flibe"}, new int[] {144, 16},
			new String[] {"thorium_fluoride_flibe"}, new int[] {144}, 1D, 1D);

		addIsotopeFLIBERecipes("thorium", 230);
		addIsotopeFLIBERecipes("uranium", 233, 235, 238);
		addIsotopeFLIBERecipes("neptunium", 236, 237);
		addIsotopeFLIBERecipes("plutonium", 238, 239, 241, 242);
		addIsotopeFLIBERecipes("americium", 241, 242, 243);
		addIsotopeFLIBERecipes("curium", 243, 245, 246, 247);
		addIsotopeFLIBERecipes("berkelium", 247, 248);
		addIsotopeFLIBERecipes("californium", 249, 250, 251, 252);

		addFissionFluidFLIBERecipe("fuel_tbu");
		addFissionFluidFLIBERecipe("depleted_fuel_tbu");
		addFissionFuelFLIBERecipes("eu", 233, 235);
		addFissionFuelFLIBERecipes("en", 236);
		addFissionFuelFLIBERecipes("ep", 239, 241);
		addFissionFuelFLIBERecipes("ea", 242);
		addFissionFuelFLIBERecipes("ecm", 243, 245, 247);
		addFissionFuelFLIBERecipes("eb", 248);
		addFissionFuelFLIBERecipes("ecf", 249, 251);
		addFissionFluidFLIBERecipe("fuel_mix_239");
		addFissionFluidFLIBERecipe("depleted_fuel_mix_239");
		addFissionFluidFLIBERecipe("fuel_mix_241");
		addFissionFluidFLIBERecipe("depleted_fuel_mix_241");
	}

	private void addAlloyRecipes(String input1, int amount1, String output, int outputAmount, String... input2Fluids) {
		for (String input2 : input2Fluids) {
			fluid(new String[] {input1, input2}, new int[] {amount1, 72},
				new String[] {output}, new int[] {outputAmount}, 1D, 1D);
		}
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

	private void coolant(String name, int amount) {
		fluid(new String[] {name, "nak"}, new int[] {amount, 576},
			new String[] {name + "_nak"}, new int[] {576}, 1.5D, 1.5D);
	}

	private void coolantUpstream(String name, int amount) {
		fluid(new String[] {name, "nak"}, new int[] {amount, 144},
			new String[] {name + "_nak"}, new int[] {144}, 0.5D, 1D);
	}

	private void addFuelIsotopeRecipes(String suffix, String element, int fertile, int... fissiles) {
		for (int fissile : fissiles) {
			fluid(new String[] {element + "_" + fertile, element + "_" + fissile},
				new int[] {INGOT_VOLUME * 8 / 9, NUGGET_VOLUME},
				new String[] {"fuel_l" + suffix + "_" + fissile},
				new int[] {INGOT_VOLUME}, 1D, 1D);
			fluid(new String[] {"fuel_l" + suffix + "_" + fissile, element + "_" + fissile},
				new int[] {NUGGET_VOLUME * 3, NUGGET_VOLUME},
				new String[] {"fuel_h" + suffix + "_" + fissile},
				new int[] {NUGGET_VOLUME * 4}, 0.5D, 1D);
		}
	}

	private void addElementFLIBERecipes(String... elements) {
		for (String element : elements) {
			fluid(new String[] {element + "_fluoride", "flibe"}, new int[] {144, 144},
				new String[] {element + "_fluoride_flibe"}, new int[] {288}, 1D, 1D);
		}
	}

	private void addIsotopeFLIBERecipes(String element, int... isotopes) {
		for (int isotope : isotopes) {
			addFissionFluidFLIBERecipe(element + "_" + isotope);
		}
	}

	private void addFissionFuelFLIBERecipes(String suffix, int... isotopes) {
		String[] forms = {"fuel_l", "fuel_h", "depleted_fuel_l", "depleted_fuel_h"};
		for (int isotope : isotopes) {
			for (String form : forms) {
				addFissionFluidFLIBERecipe(form + suffix + "_" + isotope);
			}
		}
	}

	/** Match upstream's half-ingot fluoride + half-ingot FLiBe conversion. */
	private void addFissionFluidFLIBERecipe(String fluidName) {
		fluid(new String[] {fluidName + "_fluoride", "flibe"},
			new int[] {INGOT_VOLUME / 2, INGOT_VOLUME / 2},
			new String[] {fluidName + "_fluoride_flibe"},
			new int[] {INGOT_VOLUME / 2}, 0.5D, 1D);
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
