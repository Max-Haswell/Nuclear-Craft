package nc.crafting.machine;

import java.util.ArrayList;

import nc.NuclearCraft;
import nc.crafting.NCRecipeHelper;
import nc.item.NCItems;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraftforge.oredict.OreDictionary;

/**
 * Рецепты «мануфактуры» (Manufactory) из NuclearCraft 2.19d.
 *
 * В 2.19d это промежуточная машина между обычной дробилкой и заводом:
 * один предмет на входе, один на выходе, но операции шире, чем «руда в
 * пыль». Здесь уголь перемалывается в угольную пыль, алмаз — в алмазную,
 * булыжник — в песок, кремень — в гравий, обсидиан — в четыре пыли.
 *
 * Часть рецептов 2.19d опирается на материалы, которых в 1.7.10 нет
 * (кристаллы EnderIO, порошки Thernal Expansion, биопластик). Они
 * пропускаются: рецепт добавляется, только если нужный предмет вообще
 * существует в словаре руд.
 */
public class ManufactoryRecipes extends NCRecipeHelper {
	
	private static final String[] ORE_PREFIXES = {
		"ore", "oreGravel", "oreNetherrack", "oreEndstone", "oreSand",
		"oreBlackgranite", "oreRedgranite", "oreMarble", "oreBasalt"
	};
	private static final ManufactoryRecipes recipes = new ManufactoryRecipes();
	
	public ManufactoryRecipes() {
		super(1, 1);
	}
	
	public static final NCRecipeHelper instance() {
		return recipes;
	}
	
	public void addRecipes() {
		// --- уголь и графит ---
		addRecipe(new ItemStack(Items.coal, 1, 0), oreStack("dustCoal", 1));
		addRecipe(oreStack("dustCoal", 1), oreStack("dustGraphite", 1));
		String charcoalDust = OreDictionary.getOres("dustCharcoal").isEmpty() ? "dustCoal" : "dustCharcoal";
		addRecipe(new ItemStack(Items.coal, 1, 1), oreStack(charcoalDust, 1));
		
		// --- самоцветы в пыль ---
		dust("gemDiamond", "dustDiamond");
		dust("gemEmerald", "dustEmerald");
		dust("gemQuartz", "dustQuartz");
		dust("gemLapis", "dustLapis");
		dust("gemRhodochrosite", "dustRhodochrosite");
		dust("gemCoal", "dustCoal");
		dust("gemPrismarine", "dustPrismarine");
		dust("gemBoronNitride", "dustBoronNitride");
		dust("gemFluorite", "dustFluorite");
		dust("gemVilliaumite", "dustVilliaumite");
		dust("gemCarobbiite", "dustCarobbiite");
		
		// --- минералы, используемые для фторидов в химических рецептах ---
		dust("dustVilliaumite", "dustSodiumFluoride");
		dust("dustCarobbiite", "dustPotassiumFluoride");

		// --- слитки в пыль (все пары ingotX/dustX из Ore Dictionary) ---
		addIngotDustRecipes();
		
		// --- кремний и ванильные превращения ---
		if (!OreDictionary.getOres("ingotSilicon").isEmpty()) {
			addRecipe(new ItemStack(Blocks.sand, 1), "ingotSilicon");
			addRecipe("ingotSilicon", new ItemStack(NCItems.material, 1, 141));
		} else {
			addRecipe(new ItemStack(Blocks.sand, 1), new ItemStack(NCItems.material, 1, 141));
		}
		addRecipe(new ItemStack(Blocks.obsidian, 1), oreStack("dustObsidian", 4));
		dust("sinteredSteel", "dustSteel");
		dust("sinteredZirconia", "dustZirconia");
		if (OreDictionary.getOres("ingotMolybdenum").isEmpty()) {
			dust("blockMolybdenum", "dustMolybdenum", 9);
		}
		if (OreDictionary.getOres("ingotCopperOxide").isEmpty()) {
			dust("blockCopperOxide", "dustCopperOxide", 9);
		}
		addRecipe(new ItemStack(Blocks.cobblestone, 1), new ItemStack(Blocks.sand, 1));
		addRecipe(new ItemStack(Blocks.gravel, 1), new ItemStack(Items.flint, 1));
		addRecipe(new ItemStack(Blocks.sand, 1), new ItemStack(Blocks.sand, 1));
		addRecipe(new ItemStack(Items.blaze_rod, 1), new ItemStack(Items.blaze_powder, 4));
		addRecipe(new ItemStack(Items.rotten_flesh, 4), new ItemStack(Items.leather, 1));
		addRecipe(new ItemStack(Items.bone, 1), new ItemStack(Items.dye, 6, 15));
		// Prefer upstream's bioplastic output when an integration supplies it;
		// otherwise preserve the local paper recipe (this machine has one output).
		if (!OreDictionary.getOres("bioplastic").isEmpty()) {
			addRecipe(new ItemStack(Items.reeds, 2), oreStack("bioplastic", 1));
		} else {
			addRecipe(new ItemStack(Items.reeds, 2), new ItemStack(Items.paper, 3));
		}
		addRecipe(new ItemStack(Blocks.soul_sand, 1), new ItemStack(Items.glowstone_dust, 2));
		addRecipe(new ItemStack(Blocks.end_stone, 1), oreStack("dustEndstone", 4));
		// Все шесть ванильных видов бревна; количество досок задаётся в конфиге.
		for (int meta = 0; meta < 4; meta++) {
			addRecipe(new ItemStack(Blocks.log, 1, meta), new ItemStack(Blocks.planks, NuclearCraft.manufactoryLogPlanks, meta));
		}
		for (int meta = 0; meta < 2; meta++) {
			addRecipe(new ItemStack(Blocks.log2, 1, meta), new ItemStack(Blocks.planks, NuclearCraft.manufactoryLogPlanks, meta + 4));
		}
		addRecipe("plankWood", new ItemStack(Items.stick, NuclearCraft.manufactoryPlankSticks));
		addRecipe("cropWheat", new ItemStack(NCItems.flour, 1));
		dust("cropBarley", "dustBarley");
		addRecipe(NCItems.roastedCocoaBeans, NCItems.groundCocoaNibs);
		addRecipe(new ItemStack(Items.porkchop, 1), new ItemStack(NCItems.gelatin, 8));
		addRecipe("itemFish", new ItemStack(NCItems.gelatin, 4));

		// Ender IO — ингредиенты регистрируются его словарём руд.
		dust("itemPrecientCrystal", "itemPrecientPowder");
		dust("itemVibrantCrystal", "itemVibrantPowder");
		dust("itemPulsatingCrystal", "itemPulsatingPowder");
		dust("itemEnderCrystal", "itemEnderCrystalPowder");

		// Immersive Engineering, IC2 и AE2: только если оба ключа доступны.
		addRecipe(oreStack("dustCoke", 8), oreStack("dustHOPGraphite", 2));
		addRecipe(new ItemStack(Blocks.clay, 1), oreStack("dustClay", 2));
		addRecipe(oreStack("stone", 1), oreStack("dustStone", 2));
		addRecipe(oreStack("sandstone", 1), oreStack("dustSaltpeter", 2));
		dust("crystalCertusQuartz", "dustCertusQuartz");
		dust("crystalCertusQuartzCharged", "dustCertusQuartz");
		dust("crystalFluix", "dustFluix");
		if (!OreDictionary.getOres("oreCertusQuartz").isEmpty()) {
			dust("oreCertusQuartz", "crystalCertusQuartz", 2);
		}
		// AE2's charged ore is distinct from ordinary Certus Quartz ore.
		dust("oreChargedCertusQuartz", "crystalCertusQuartzCharged", 2);
		String enderDust = !OreDictionary.getOres("dustEnder").isEmpty() ? "dustEnder" : "dustEnderPearl";
		if (!OreDictionary.getOres(enderDust).isEmpty()) {
			addRecipe(new ItemStack(Items.ender_pearl, 1), oreStack(enderDust, 2));
		}
		addOreProcessingWithoutIngots();
	}

	/**
	 * Добавляет преобразование моддед-бревна в доски по реальному рецепту
	 * верстака. У некоторых блоков Ore Dictionary содержит wildcard metadata;
	 * для них проверяются все 16 допустимых метаданных блока.
	 */
	public void addModdedLogRecipes() {
		if (NuclearCraft.manufactoryLogPlanks <= 0) return;
		ArrayList<ItemStack> logs = OreDictionary.getOres("logWood");
		ArrayList<ItemStack> planks = OreDictionary.getOres("plankWood");
		if (logs.isEmpty() || planks.isEmpty()) return;

		Container recipeContainer = new Container() {
			@Override
			public boolean canInteractWith(EntityPlayer player) {
				return false;
			}
		};
		InventoryCrafting fakeGrid = new InventoryCrafting(recipeContainer, 3, 3);
		ArrayList<ItemStack> processedLogs = new ArrayList<ItemStack>();

		for (int i = 0; i < logs.size(); i++) {
			ItemStack log = logs.get(i);
			if (log == null || log.getItem() == null) continue;
			Block block = Block.getBlockFromItem(log.getItem());
			// Like upstream, exact-metadata Ore Dictionary entries may be item-backed;
			// the crafting lookup is the authority on whether they yield planks.
			if (block == Blocks.log || block == Blocks.log2) continue;

			if (log.getItemDamage() == OreDictionary.WILDCARD_VALUE) {
				for (int metadata = 0; metadata < 16; metadata++) {
					addModdedLogRecipe(new ItemStack(log.getItem(), 1, metadata), fakeGrid, planks, processedLogs);
				}
			} else {
				addModdedLogRecipe(log, fakeGrid, planks, processedLogs);
			}
		}
	}

	private void addModdedLogRecipe(ItemStack log, InventoryCrafting fakeGrid,
			ArrayList<ItemStack> planks, ArrayList<ItemStack> processedLogs) {
		ItemStack input = log.copy();
		input.stackSize = 1;
		for (int i = 0; i < processedLogs.size(); i++) {
			ItemStack previous = processedLogs.get(i);
			if (previous.getItem() == input.getItem() && previous.getItemDamage() == input.getItemDamage()) return;
		}
		processedLogs.add(input.copy());

		ItemStack result;
		try {
			fakeGrid.setInventorySlotContents(0, input.copy());
			result = CraftingManager.getInstance().findMatchingRecipe(fakeGrid, null);
		} catch (RuntimeException exception) {
			// An optional mod may have a custom recipe that expects a live world;
			// skip that wood rather than preventing all machine recipes loading.
			return;
		}
		if (result == null || result.getItem() == null || !isWoodPlank(result, planks)) return;

		ItemStack output = result.copy();
		output.stackSize = NuclearCraft.manufactoryLogPlanks;
		addRecipe(input, output);
	}

	private boolean isWoodPlank(ItemStack result, ArrayList<ItemStack> planks) {
		for (int i = 0; i < planks.size(); i++) {
			ItemStack plank = planks.get(i);
			if (plank != null && OreDictionary.itemMatches(plank, result, false)) return true;
		}
		return false;
	}

	/** Пара «вход -> выход» по именам в словаре руд; если чего-то нет — пропуск. */
	private void dust(String in, String out) {
		dust(in, out, 1);
	}

	private void dust(String in, String out, int amount) {
		ArrayList<ItemStack> first = OreDictionary.getOres(in);
		if (first.isEmpty()) return;
		if (OreDictionary.getOres(out).isEmpty()) return;
		addRecipe(oreStack(in, 1), oreStack(out, amount));
	}

	/** Все подходящие пары ingotX/dustX, в том числе из других модов. */
	private void addIngotDustRecipes() {
		ArrayList<ItemStack> seenInputs = new ArrayList<ItemStack>();
		ArrayList<ItemStack> seenOutputs = new ArrayList<ItemStack>();
		ArrayList<Integer> seenAmounts = new ArrayList<Integer>();
		for (String ingot : OreDictionary.getOreNames()) {
			if (!ingot.startsWith("ingot")) continue;
			String metal = ingot.substring("ingot".length());
			// Кремний обрабатывается отдельной веткой ниже: песок -> silicon.
			if ("Silicon".equals(metal)) continue;
			String dustName = "dust" + metal;
			if (markRecipePair(ingot, dustName, 1, seenInputs, seenOutputs, seenAmounts)) {
				dust(ingot, dustName);
			}
			if (NuclearCraft.manufactoryOreProcessing) {
				for (int p = 0; p < ORE_PREFIXES.length; p++) {
					String oreInput = ORE_PREFIXES[p] + metal;
					if (markRecipePair(oreInput, dustName, 2, seenInputs, seenOutputs, seenAmounts)) {
						dust(oreInput, dustName, 2);
					}
				}
			}
		}

	}

	/**
	 * Catch up recipes for Ore Dictionary entries registered during another
	 * mod's init. NC's machine tables are built in init; postInit is the first
	 * point where every mod has completed its normal registration lifecycle.
	 */
	public void addLateOreDictionaryRecipes() {
		String[] oreNames = OreDictionary.getOreNames();
		ArrayList<String> processedMetals = new ArrayList<String>();
		for (int i = 0; i < oreNames.length; i++) {
			String ingot = oreNames[i];
			if (!ingot.startsWith("ingot")) continue;
			String metal = ingot.substring("ingot".length());
			if (processedMetals.contains(metal)) continue;
			processedMetals.add(metal);
			if ("Silicon".equals(metal)) continue;
			String dustName = "dust" + metal;
			if (OreDictionary.getOres(dustName).isEmpty()) continue;

			addLateOreRecipes(OreDictionary.getOres(ingot), dustName, 1);
			if (NuclearCraft.manufactoryOreProcessing) {
				for (int p = 0; p < ORE_PREFIXES.length; p++) {
					addLateOreRecipes(OreDictionary.getOres(ORE_PREFIXES[p] + metal), dustName, 2);
				}
			}
		}
		addOreProcessingWithoutIngots();
	}

	private void addLateOreRecipes(ArrayList<ItemStack> inputs, String dustName, int amount) {
		for (int i = 0; i < inputs.size(); i++) {
			ItemStack input = inputs.get(i);
			if (input == null || input.getItem() == null) continue;
			if (input.getItemDamage() == OreDictionary.WILDCARD_VALUE) {
				// Block metadata in 1.7.10 is four bits; check variants separately
				// so an explicit recipe for one does not suppress the remaining ones.
				for (int metadata = 0; metadata < 16; metadata++) {
					addLateOreRecipe(new ItemStack(input.getItem(), 1, metadata), dustName, amount);
				}
			} else {
				addLateOreRecipe(input, dustName, amount);
			}
		}
	}

	private void addLateOreRecipe(ItemStack input, String dustName, int amount) {
		if (input == null || validInput(input)) return;
		ItemStack singleInput = input.copy();
		singleInput.stackSize = 1;
		addRecipe(singleInput, oreStack(dustName, amount));
	}

	private void addOreProcessingWithoutIngots() {
		if (!NuclearCraft.manufactoryOreProcessing) return;
		String[] oreNames = OreDictionary.getOreNames();
		for (int i = 0; i < oreNames.length; i++) {
			String oreName = oreNames[i];
			String prefix = longestOrePrefix(oreName);
			if (prefix == null || oreName.length() == prefix.length()) continue;
			String metal = oreName.substring(prefix.length());
			if (!OreDictionary.getOres("ingot" + metal).isEmpty()) continue;
			String dustName = "dust" + metal;
			if (OreDictionary.getOres(dustName).isEmpty()) continue;

			// Preserve explicit recipes (for example, AE2 ore -> crystal) and
			// add only unhandled variants of each Ore Dictionary entry.
			addLateOreRecipes(OreDictionary.getOres(oreName), dustName, 2);
		}
	}

	private String longestOrePrefix(String oreName) {
		String longest = null;
		for (int i = 0; i < ORE_PREFIXES.length; i++) {
			String prefix = ORE_PREFIXES[i];
			if (oreName.startsWith(prefix) && (longest == null || prefix.length() > longest.length())) {
				longest = prefix;
			}
		}
		return longest;
	}

	private boolean markRecipePair(String inputName, String outputName, int outputAmount,
			ArrayList<ItemStack> inputs, ArrayList<ItemStack> outputs, ArrayList<Integer> amounts) {
		ArrayList<ItemStack> input = OreDictionary.getOres(inputName);
		ArrayList<ItemStack> output = OreDictionary.getOres(outputName);
		if (input.isEmpty() || output.isEmpty()) return false;
		ItemStack inputStack = input.get(0);
		ItemStack outputStack = output.get(0);
		for (int i = 0; i < inputs.size(); i++) {
			if (sameType(inputs.get(i), inputStack) && sameType(outputs.get(i), outputStack)
					&& amounts.get(i).intValue() == outputAmount) return false;
		}
		inputs.add(inputStack.copy());
		outputs.add(outputStack.copy());
		amounts.add(Integer.valueOf(outputAmount));
		return true;
	}

	private boolean sameType(ItemStack first, ItemStack second) {
		return first.getItem() == second.getItem() && first.getItemDamage() == second.getItemDamage();
	}

}
