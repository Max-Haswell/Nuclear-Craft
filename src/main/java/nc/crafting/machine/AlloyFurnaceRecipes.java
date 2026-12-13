package nc.crafting.machine;

import java.util.ArrayList;

import cpw.mods.fml.common.Loader;
import nc.crafting.NCRecipeHelper;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

/**
 * Рецепты плавильной печи (Alloy Furnace).
 *
 * В NuclearCraft 2.19d это сплавление двух предметов в один: медь с оловом
 * дают бронзу, графит с алмазом — твёрдый углерод, и так далее. В 1.12.2
 * почти вся таблица опирается на слитки чужих модов (EnderIO, Thermal
 * Foundation, Tinkers, Immersive Engineering, Advanced Rocketry), которых в
 * сборке 1.7.10 может не быть вовсе.
 *
 * Поэтому рецепты делятся на две группы:
 *  - сплавы из материалов самого мода — добавляются всегда;
 *  - сплавы с чужими слитками — только если такой металл есть в словаре руд.
 * Отсутствие чужого металла не считается ошибкой и не пишется в лог: это
 * штатная ситуация, а не поломка рецепта.
 */
public class AlloyFurnaceRecipes extends NCRecipeHelper {
	
	private static final AlloyFurnaceRecipes recipes = new AlloyFurnaceRecipes();
	
	public AlloyFurnaceRecipes() {
		super(2, 1);
	}
	
	public static final NCRecipeHelper instance() {
		return recipes;
	}
	
	public void addRecipes() {
		// --- сплавы из материалов мода (есть всегда) ---
		ingot("ingotCopper", 3, "ingotTin", 1, "ingotBronze", 4);
		// Диоксид марганца в 1.7.10 зарегистрирован как пыль, слитка нет
		ingotAny(new String[] { "ingotLithium" }, 1,
			new String[] { "ingotManganeseDioxide", "dustManganeseDioxide" }, 1,
			"ingotLithiumManganeseDioxide", 2);
		ingot("ingotMagnesium", 1, "ingotBoron", 2, "ingotMagnesiumDiboride", 3);
		
		// Графит с алмазом дают твёрдый углерод — в 2.19d это «gem»-рецепт
		ingot("ingotGraphite", 2, "gemDiamond", 1, "ingotHardCarbon", 2);
		
		// Термопроводящая керамика теплообменника: твёрдый углерод + бор
		ingot("ingotHardCarbon", 1, "ingotBoron", 1, "ingotThermoconducting", 1);
		// Silicon may be registered under different 1.7.10 Ore Dictionary names;
		// expose the upstream combination only when a silicon form is available.
		addOptionalAlloy(1, new String[] {"itemSilicon", "ingotSilicon"},
			1, new String[] {"ingotGraphite", "dustGraphite"}, new String[] {"ingotSiliconCarbide"}, 2);

		// Standard alloy recipes below also accept matching dust forms, and
		// create nugget/tiny-dust and block recipes when those Ore Dictionary
		// forms exist. This mirrors the upstream volume tiers without assuming
		// that optional mods provide every form.

		// --- сплавы с чужими металлами: только если металл есть в сборке ---
		ingot("ingotGold", 1, "ingotSilver", 1, "ingotElectrum", 2);
		ingot("ingotIron", 2, "ingotNickel", 1, "ingotInvar", 3);
		ingot("ingotCopper", 1, "ingotNickel", 1, "ingotConstantan", 2);
		ingot("ingotCopper", 3, "ingotZinc", 1, "ingotBrass", 4);
		// Алюминий в сборках 1.7.10 пишут и как Aluminum, и как Aluminium
		ingotAny(new String[] { "ingotAluminum", "ingotAluminium" }, 3, new String[] { "ingotCopper" }, 1,
			"ingotAluminumBrass", 4);
		
		// --- цепочка сталь -> ферробор -> Tough ---
		// Повторяем upstream-варианты топлива и количество углерода; доступные
		// формы угля/кокса добавляются только по наличию в Ore Dictionary.
		boolean hasCoke = !OreDictionary.getOres("dustCoke").isEmpty()
			|| !OreDictionary.getOres("fuelCoke").isEmpty();
		int steelCarbonAmount = hasCoke ? 4 : 2;
		addOptionalIngotIngotAlloy(1, new String[] {"ingotIron"}, steelCarbonAmount,
			new String[] {"ingotGraphite"}, new String[] {"ingotSteel"}, 1);
		addOptionalIngotCoalAlloy(1, new String[] {"ingotIron"}, steelCarbonAmount,
			new String[] {"coal"}, new String[] {"ingotSteel"}, 1);
		if (hasCoke) {
			addOptionalIngotFuelAlloy(1, new String[] {"ingotIron"}, 1,
				new String[] {"fuelCoke"}, new String[] {"ingotSteel"}, 1);
		}
		ingot("ingotSteel", 1, "ingotBoron", 1, "ingotFerroboron", 2);
		ingot("ingotFerroboron", 1, "ingotLithium", 1, "ingotTough", 2);

		// --- сплавы 2.19d, которых в порте не было ---
		// Сибуити, олово-серебро и свинец-платина — классические сплавы 3:1.
		ingot("ingotCopper", 3, "ingotSilver", 1, "ingotShibuichi", 4);
		ingot("ingotTin", 3, "ingotSilver", 1, "ingotTinSilver", 4);
		ingot("ingotLead", 3, "ingotPlatinum", 1, "ingotLeadPlatinum", 4);
		// Экстремальный сплав и циркалой — из уже перенесённых металлов.
		ingot("ingotTough", 1, "ingotHardCarbon", 1, "ingotExtreme", 1);
		ingot("ingotZirconium", 7, "ingotTin", 1, "ingotZircaloy", 8);
		// HSLA-сталь: железо и углерод-марганцевая смесь.
		ingotAny(new String[] {"ingotIron"}, 15,
			new String[] {"ingotCarbonManganese", "dustCarbonManganese", "dustCMnBlend"},
			1, "ingotHSLASteel", 16);
		// Дополнительные сплавы 2.19d: цирконий-молибден для солевого
		// реактора и Hastelloy при наличии внешнего слитка Nichrome.
		ingot("ingotZirconium", 1, "dustMolybdenum", 15, "ingotZirconiumMolybdenum", 16);
		ingot("ingotNichrome", 3, "dustMolybdenum", 1, "ingotHastelloy", 4);

		// Дополнительные совместимые рецепты из upstream 2.19d. Необязательные
		// интеграции включаются только при наличии всех ore-dictionary ключей.
		addOptionalAlloy(1, new String[] {"ingotSteel", "dustSteel"},
			1, new String[] {"itemSilicon", "ingotSilicon"}, new String[] {"ingotElectricalSteel"}, 1);
		addOptionalAlloy(1, new String[] {"ingotGold", "dustGold"},
			2, new String[] {"dustEnergetic"}, new String[] {"ingotEnergeticAlloy"}, 1);
		addOptionalAlloy(1, new String[] {"ingotEnergeticAlloy", "dustEnergeticAlloy"},
			1, new String[] {"dustEnder", "dustEnderPearl"}, new ItemStack[] {new ItemStack(Items.ender_pearl)},
			new String[] {"ingotVibrantAlloy"}, 1);
		addOptionalAlloy(1, new String[] {"itemSilicon", "ingotSilicon"},
			1, new String[] {"dustRedstone"}, new String[] {"ingotRedstoneAlloy"}, 1);
		addOptionalAlloy(1, new String[] {"ingotIron", "dustIron"},
			1, new String[] {"dustRedstone"}, new String[] {"ingotConductiveIron"}, 1);
		addOptionalAlloy(1, new String[] {"ingotIron", "dustIron"},
			1, new String[] {"dustEnder", "dustEnderPearl"}, new ItemStack[] {new ItemStack(Items.ender_pearl)},
			new String[] {"ingotPulsatingIron"}, 1);
		addOptionalAlloy(1, new String[] {"ingotSteel", "dustSteel"},
			1, new String[] {"obsidian"}, new String[] {"ingotDarkSteel", "ingotObsidianSteel"}, 1);
		addOptionalAlloy(1, new String[] {"ingotGold", "dustGold"},
			1, new String[0], new ItemStack[] {new ItemStack(Blocks.soul_sand)},
			new String[] {"ingotSoularium"}, 1);
		addOptionalAlloy(1, new String[] {"ingotDarkSteel", "ingotObsidianSteel"},
			2, new String[] {"dustDimensional"}, new String[] {"ingotEndSteel"}, 1);
		addOptionalAlloy(2, new String[] {"ingotLead", "dustLead"},
			1, new String[] {"ingotIron", "dustIron"}, new String[] {"ingotConstructionAlloy"}, 3);
		addOptionalAlloy(1, new String[] {"gemDiamond", "dustDiamond"},
			8, new String[] {"nuggetPulsatingIron"}, new String[] {"itemPulsatingCrystal"}, 1);
		addOptionalAlloy(1, new String[] {"gemEmerald", "dustEmerald"},
			8, new String[] {"nuggetVibrantAlloy"}, new String[] {"itemVibrantCrystal"}, 1);
		addOptionalIngotIngotAlloy(1, new String[] {"ingotCobalt"},
			1, new String[] {"ingotArdite"}, new String[] {"ingotManyullyn"}, 1);
		addOptionalIngotGemAlloy(1, new String[] {"ingotExtreme"},
			1, new String[] {"gemBoronArsenide"}, new String[] {"ingotThermoconducting"}, 2);
		addOptionalIngotIngotAlloy(7, new String[] {"ingotAluminum", "ingotAluminium"},
			3, new String[] {"ingotTitanium"}, new String[] {"ingotTitaniumAluminide"}, 3);
		addOptionalIngotIngotAlloy(1, new String[] {"ingotTitanium"},
			1, new String[] {"ingotIridium"}, new String[] {"ingotTitaniumIridium"}, 2);
		if (!Loader.isModLoaded("qmd")) {
			addOptionalIngotIngotAlloy(1, new String[] {"ingotNickel"},
				1, new String[] {"ingotChromium"}, new String[] {"ingotNichrome"}, 2);
		}
		addOptionalIngotDustAlloy(1, new String[] {"ingotGold"},
			2, new String[] {"dustRedstone"}, new String[] {"ingotRedmetal"}, 1);

		// Endergy recipes from 2.19d, conditional on available 1.7.10 entries.
		addOptionalAlloy(1, new String[] {"itemClay"}, 1, new String[0],
			new ItemStack[] {new ItemStack(Blocks.gravel)}, new String[] {"ingotCrudeSteel"}, 1);
		addOptionalAlloy(1, new String[] {"ingotGold"}, 1,
			new String[] {"itemPulsatingPowder"}, new String[] {"ingotCrystallineAlloy"}, 1);
		addOptionalAlloy(1, new String[] {"ingotMelodicAlloy"}, 1, new String[0],
			new ItemStack[] {new ItemStack(Items.nether_star)}, new String[] {"ingotStellarAlloy"}, 2);
		addOptionalAlloy(1, new String[] {"ingotSilver", "dustSilver"},
			2, new String[] {"dustEnergetic"}, new String[] {"ingotEnergeticSilver"}, 1);
		addOptionalAlloy(1, new String[] {"ingotEnergeticSilver", "dustEnergeticSilver"},
			1, new String[] {"dustEnder", "dustEnderPearl"}, new ItemStack[] {new ItemStack(Items.ender_pearl)},
			new String[] {"ingotVividAlloy"}, 1);
		// Melodic Alloy's chorus-fruit recipe has no 1.7.10 equivalent.

		// Upstream also offers Zirconium and Graphite compounds for fission
		// materials. Most 1.7.10 packs do not expose those ingot/dust/result
		// Ore Dictionary names, so these recipes are added only when all forms
		// are genuinely provided by another mod.
		addFissionAlloyRecipes();

		// Ферробор и сталь нужны турбине; сталь теперь получается из графита,
		// угля или кокса в количествах, совпадающих с upstream-рецептами.
	}

	private void addFissionAlloyRecipes() {
		String[] fissionMaterials = {
			"Uranium233", "Uranium235", "Uranium238", "Neptunium236", "Neptunium237",
			"Plutonium238", "Plutonium239", "Plutonium241", "Plutonium242",
			"Americium241", "Americium242", "Americium243", "Curium243", "Curium245",
			"Curium246", "Curium247", "Berkelium247", "Berkelium248", "Californium249",
			"Californium250", "Californium251", "Californium252", "TBU", "LEU233", "HEU233",
			"LEU235", "HEU235", "LEN236", "HEN236", "LEP239", "HEP239", "LEP241",
			"HEP241", "MIX239", "MIX241", "LEA242", "HEA242", "LECm243", "HECm243",
			"LECm245", "HECm245", "LECm247", "HECm247", "LEB248", "HEB248", "LECf249",
			"HECf249", "LECf251", "HECf251"
		};
		for (int i = 0; i < fissionMaterials.length; i++) {
			String material = fissionMaterials[i];
			addOptionalIngotIngotAlloy(1, new String[] {"ingot" + material},
				1, new String[] {"ingotZirconium"}, new String[] {"ingot" + material + "ZA"}, 1);
			addOptionalIngotIngotAlloy(1, new String[] {"ingot" + material},
				1, new String[] {"ingotGraphite"}, new String[] {"ingot" + material + "Carbide"}, 1);
		}
	}
	
	/**
	 * Добавить рецепт upstream только тогда, когда доступны оба входа и выход.
	 * Списки имён объединяются в варианты одного входа (например, ingot/dust),
	 * а обратный порядок слотов добавляется отдельно для машины 1.7.10.
	 */
	private void addOptionalAlloy(int input1Amount, String[] input1Ores,
			int input2Amount, String[] input2Ores, String[] outputOres, int outputAmount) {
		addOptionalAlloy(oreVariants(input1Amount, input1Ores),
			oreVariants(input2Amount, input2Ores), outputOres, outputAmount);
	}

	/** Exact upstream volume tiers for an ingot + ingot alloy recipe. */
	private void addOptionalIngotIngotAlloy(int input1Amount, String[] input1Ores,
			int input2Amount, String[] input2Ores, String[] outputOres, int outputAmount) {
		addAlloyTiers(input1Amount, input1Ores, input2Amount, input2Ores, outputOres, outputAmount,
			new String[] {"ingot", "dust"}, new String[] {"ingot", "dust"},
			new String[] {"nugget", "tinyDust"}, new String[] {"nugget", "tinyDust"},
			new String[] {"block"}, new String[] {"block"});
	}

	/** The gem side uses gem/dust for ingot output and tinyDust for nugget output. */
	private void addOptionalIngotGemAlloy(int input1Amount, String[] input1Ores,
			int input2Amount, String[] input2Ores, String[] outputOres, int outputAmount) {
		addAlloyTiers(input1Amount, input1Ores, input2Amount, input2Ores, outputOres, outputAmount,
			new String[] {"ingot", "dust"}, new String[] {"gem", "dust"},
			new String[] {"nugget", "tinyDust"}, new String[] {"tinyDust"},
			new String[] {"block"}, new String[] {"block"});
	}

	/** The dust side follows upstream's dust -> tinyDust -> block volume types. */
	private void addOptionalIngotDustAlloy(int input1Amount, String[] input1Ores,
			int input2Amount, String[] input2Ores, String[] outputOres, int outputAmount) {
		addAlloyTiers(input1Amount, input1Ores, input2Amount, input2Ores, outputOres, outputAmount,
			new String[] {"ingot", "dust"}, new String[] {"dust"},
			new String[] {"nugget", "tinyDust"}, new String[] {"tinyDust"},
			new String[] {"block"}, new String[] {"block"});
	}

	/** Coke is a fuel form, not an ingot: upstream uses fuel/dust, tinyDust, block/blockFuel. */
	private void addOptionalIngotFuelAlloy(int input1Amount, String[] input1Ores,
			int input2Amount, String[] input2Ores, String[] outputOres, int outputAmount) {
		addAlloyTiers(input1Amount, input1Ores, input2Amount, input2Ores, outputOres, outputAmount,
			new String[] {"ingot", "dust"}, new String[] {"fuel", "dust"},
			new String[] {"nugget", "tinyDust"}, new String[] {"tinyDust"},
			new String[] {"block"}, new String[] {"block", "blockFuel"});
	}

	/** Coal is exposed as coal/dustCoal, tinyDustCoal and blockCoal upstream. */
	private void addOptionalIngotCoalAlloy(int input1Amount, String[] input1Ores,
			int input2Amount, String[] input2Ores, String[] outputOres, int outputAmount) {
		addAlloyTiers(input1Amount, input1Ores, input2Amount, input2Ores, outputOres, outputAmount,
			new String[] {"ingot", "dust"}, new String[] {"ingot", "dust"},
			new String[] {"nugget", "tinyDust"}, new String[] {"tinyDust"},
			new String[] {"block"}, new String[] {"block"});
	}

	/**
	 * Keep the declared stack counts at every tier, as upstream does in
	 * addAlloyRecipes; only Ore Dictionary form and output prefix change.
	 */
	private void addAlloyTiers(int input1Amount, String[] input1Ores,
			int input2Amount, String[] input2Ores, String[] outputOres, int outputAmount,
			String[] input1IngotForms, String[] input2IngotForms,
			String[] input1NuggetForms, String[] input2NuggetForms,
			String[] input1BlockForms, String[] input2BlockForms) {
		addAlloyVolumeRecipes(input1Ores, input1Amount, input1IngotForms,
			input2Ores, input2Amount, input2IngotForms, outputOres, outputAmount, "ingot");
		addAlloyVolumeRecipes(input1Ores, input1Amount, input1NuggetForms,
			input2Ores, input2Amount, input2NuggetForms, outputOres, outputAmount, "nugget");
		addAlloyVolumeRecipes(input1Ores, input1Amount, input1BlockForms,
			input2Ores, input2Amount, input2BlockForms, outputOres, outputAmount, "block");
	}

	/** Upstream recipe with a vanilla ItemStack and optional ore-dictionary forms. */
	private void addOptionalAlloy(int input1Amount, String[] input1Ores,
			int input2Amount, String[] input2Ores, ItemStack[] fixedInput2,
			String[] outputOres, int outputAmount) {
		addOptionalAlloy(oreVariants(input1Amount, input1Ores),
			ingredientVariants(input2Amount, input2Ores, fixedInput2), outputOres, outputAmount);
	}

	private void addOptionalAlloy(ItemStack[] input1, ItemStack[] input2,
			String[] outputOres, int outputAmount) {
		if (input1.length == 0 || input2.length == 0) return;
		ItemStack output = firstOreStack(outputOres, outputAmount);
		if (output == null) return;

		addRecipe((Object) input1, (Object) input2, output);
		addRecipe((Object) input2, (Object) input1, output.copy());
	}

	private ItemStack[] oreVariants(int amount, String[] oreNames) {
		return ingredientVariants(amount, oreNames, new ItemStack[0]);
	}

	private ItemStack[] ingredientVariants(int amount, String[] oreNames, ItemStack[] fixedItems) {
		ArrayList<ItemStack> variants = new ArrayList<ItemStack>();
		for (int i = 0; i < fixedItems.length; i++) {
			addVariant(variants, fixedItems[i], amount);
		}
		for (int i = 0; i < oreNames.length; i++) {
			ArrayList<ItemStack> ores = OreDictionary.getOres(oreNames[i]);
			for (int j = 0; j < ores.size(); j++) {
				addVariant(variants, ores.get(j), amount);
			}
		}
		return variants.toArray(new ItemStack[variants.size()]);
	}

	private void addVariant(ArrayList<ItemStack> variants, ItemStack candidate, int amount) {
		if (candidate == null || candidate.getItem() == null) return;
		for (int i = 0; i < variants.size(); i++) {
			if (sameType(variants.get(i), candidate)) return;
		}
		ItemStack copy = candidate.copy();
		copy.stackSize = amount;
		variants.add(copy);
	}

	private ItemStack firstOreStack(String[] oreNames, int amount) {
		for (int i = 0; i < oreNames.length; i++) {
			ArrayList<ItemStack> ores = OreDictionary.getOres(oreNames[i]);
			if (ores != null && !ores.isEmpty() && ores.get(0) != null) {
				ItemStack output = ores.get(0).copy();
				output.stackSize = amount;
				return output;
			}
		}
		return null;
	}

	private boolean sameType(ItemStack first, ItemStack second) {
		return first != null && second != null && first.getItem() == second.getItem()
			&& first.getItemDamage() == second.getItemDamage();
	}

	/**
	 * Сплавление слитков: {@code in1 x size1 + in2 x size2 -> out x sizeOut}.
	 *
	 * Если нужного металла нет в словаре руд, рецепт просто не добавляется:
	 * машина не должна показывать в NEI рецепт, который невозможно выполнить.
	 */
	private void ingot(String in1, int size1, String in2, int size2, String out, int sizeOut) {
		ingotAny(new String[] { in1 }, size1, new String[] { in2 }, size2, out, sizeOut);
	}
	
	/**
	 * Создать все доступные объёмные варианты сплава: слитки/пыль, самородки/
	 * tiny dust и блоки. Каждый вход остаётся одним слотом, а Ore Dictionary
	 * предоставляет набор допустимых форм для этого уровня объёма.
	 */
	private void ingotAny(String[] in1, int size1, String[] in2, int size2, String out, int sizeOut) {
		String[] outputs = new String[] {out};
		addAlloyTiers(size1, in1, size2, in2, outputs, sizeOut,
			alloyStandardForms(in1), alloyStandardForms(in2),
			alloySmallForms(in1), alloySmallForms(in2),
			alloyBlockForms(in1), alloyBlockForms(in2));
	}

	private String[] alloyStandardForms(String[] oreNames) {
		if (hasOrePrefix(oreNames, "gem")) return new String[] {"gem", "dust"};
		if (hasOrePrefix(oreNames, "fuel")) return new String[] {"fuel", "dust"};
		return new String[] {"ingot", "dust"};
	}

	private String[] alloySmallForms(String[] oreNames) {
		if (hasOrePrefix(oreNames, "gem") || hasOrePrefix(oreNames, "fuel")
				|| hasCoal(oreNames)) return new String[] {"tinyDust"};
		return new String[] {"nugget", "tinyDust"};
	}

	private String[] alloyBlockForms(String[] oreNames) {
		if (hasOrePrefix(oreNames, "fuel")) return new String[] {"block", "blockFuel"};
		return new String[] {"block"};
	}

	private boolean hasOrePrefix(String[] oreNames, String prefix) {
		for (int i = 0; i < oreNames.length; i++) {
			if (prefix.equals(alloyMaterialPrefix(oreNames[i]))) return true;
		}
		return false;
	}

	private boolean hasCoal(String[] oreNames) {
		for (int i = 0; i < oreNames.length; i++) {
			if ("coal".equals(oreNames[i])) return true;
		}
		return false;
	}

	private void addAlloyVolumeRecipes(String[] input1Ores, int input1Amount, String[] input1Forms,
			String[] input2Ores, int input2Amount, String[] input2Forms,
			String[] outputOres, int outputAmount, String outputForm) {
		ItemStack[] input1 = alloyInputVariants(input1Ores, input1Forms, input1Amount);
		ItemStack[] input2 = alloyInputVariants(input2Ores, input2Forms, input2Amount);
		if (input1.length == 0 || input2.length == 0) return;
		ItemStack output = alloyOutput(outputOres, outputForm, outputAmount);
		if (output == null) return;

		addRecipe((Object) input1, (Object) input2, output);
		addRecipe((Object) input2, (Object) input1, output.copy());
	}

	private ItemStack[] alloyInputVariants(String[] oreNames, String[] forms, int amount) {
		ArrayList<ItemStack> variants = new ArrayList<ItemStack>();
		for (int i = 0; i < oreNames.length; i++) {
			String oreName = oreNames[i];
			if (oreName == null) continue;
			if ("coal".equals(oreName)) {
				if ("ingot".equals(forms[0])) {
					addOreVariants(variants, "coal", amount);
					addOreVariants(variants, "dustCoal", amount);
				} else if ("nugget".equals(forms[0]) || "tinyDust".equals(forms[0])) {
					addOreVariants(variants, "tinyDustCoal", amount);
				} else if ("block".equals(forms[0])) {
					addOreVariants(variants, "blockCoal", amount);
				}
				continue;
			}

			String material = alloyMaterialType(oreName);
			if (material == null) continue;
			for (int form = 0; form < forms.length; form++) {
				addOreVariants(variants, forms[form] + material, amount);
			}
		}
		return variants.toArray(new ItemStack[variants.size()]);
	}

	private void addOreVariants(ArrayList<ItemStack> variants, String oreName, int amount) {
		ArrayList<ItemStack> ores = OreDictionary.getOres(oreName);
		for (int i = 0; i < ores.size(); i++) {
			addVariant(variants, ores.get(i), amount);
		}
	}

	private ItemStack alloyOutput(String[] outputOres, String outputForm, int amount) {
		for (int i = 0; i < outputOres.length; i++) {
			String material = alloyMaterialType(outputOres[i]);
			if (material == null) continue;
			ItemStack output = firstOreStack(new String[] {outputForm + material}, amount);
			if (output != null) return output;
		}
		return null;
	}

	private String alloyMaterialType(String oreName) {
		String prefix = alloyMaterialPrefix(oreName);
		return prefix == null ? null : oreName.substring(prefix.length());
	}

	private String alloyMaterialPrefix(String oreName) {
		if (oreName == null) return null;
		String[] prefixes = {"tinyDust", "ingot", "nugget", "block", "fuel", "dust", "gem"};
		for (int i = 0; i < prefixes.length; i++) {
			if (oreName.startsWith(prefixes[i]) && oreName.length() > prefixes[i].length()) {
				return prefixes[i];
			}
		}
		return null;
	}
}
