package nc.crafting.machine;

import java.util.ArrayList;

import nc.crafting.NCRecipeHelper;
import nc.item.NCItems;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

/**
 * Рецепты пресса (Pressurizer).
 *
 * В NuclearCraft 2.19d пресс сжимает пыль в слитки и самородки и
 * выпрессовывает пластины из слитков. Здесь та же идея перенесена на
 * предметный каркас машин 1.7.10: один входной слот, один выходной.
 */
public class PressurizerRecipes extends NCRecipeHelper {
	
	private static final PressurizerRecipes recipes = new PressurizerRecipes();
	
	public PressurizerRecipes() {
		super(1, 1);
	}
	
	public static final NCRecipeHelper instance() {
		return recipes;
	}
	
	public void addRecipes() {
		// Пыль -> слиток: прессование вместо плавки
		addRecipe(new ItemStack(NCItems.material, 1, 77), new ItemStack(NCItems.material, 1, 76)); // графит
		addRecipe(new ItemStack(NCItems.material, 1, 79), new ItemStack(NCItems.material, 1, 78)); // твёрдый углерод
		addRecipe(new ItemStack(NCItems.material, 1, 72), new ItemStack(NCItems.material, 1, 71)); // диборид магния
		addRecipe(new ItemStack(NCItems.material, 1, 81), new ItemStack(NCItems.material, 1, 80)); // LiMnO2
		
		// Кристаллизация пыли в самоцвет — задача кристаллизатора, поэтому
		// здесь её нет: пресс отвечает только за металл и плотные блоки.
		
		// Спрессованный блок: четыре пыли обсидиана в блок обсидиана
		if (!OreDictionary.getOres("dustObsidian").isEmpty()) {
			addRecipe(oreStack("dustObsidian", 4), new ItemStack(Blocks.obsidian, 1));
		}
		// Сверхплотный графит: 64 слитка графита дают алмаз
		addRecipe(new ItemStack(NCItems.material, 64, 76), new ItemStack(Items.diamond, 1));
		
		// Медная руда NuclearCraft не имеет ore-dictionary ключа plateCopper.
		addRecipe(new ItemStack(NCItems.material, 1, 0), new ItemStack(NCItems.parts, 2, 0)); // медь -> 2 основных пластины

		// Additional 2.19d compaction and dust-crystal recipes.
		if (!OreDictionary.getOres("dustGraphite").isEmpty()) {
			addRecipe(oreStack("dustGraphite", 1), new ItemStack(Items.coal, 1, 0));
		}
		pressOre("ingotGraphite", 1, "ingotPyrolyticCarbon", 1);
		pressOre("dustDiamond", 1, "gemDiamond", 1);
		pressOre("dustRhodochrosite", 1, "gemRhodochrosite", 1);
		pressOre("dustQuartz", 1, "gemQuartz", 1);
		pressOre("dustNetherQuartz", 1, "gemQuartz", 1);
		pressOre("dustBoronNitride", 1, "gemBoronNitride", 1);
		pressOre("dustFluorite", 1, "gemFluorite", 1);
		pressOre("dustVilliaumite", 1, "gemVilliaumite", 1);
		pressOre("dustCarobbiite", 1, "gemCarobbiite", 1);
		pressOre("dustSteel", 1, "sinteredSteel", 1);
		pressOre("dustZirconia", 1, "sinteredZirconia", 1);
		if (OreDictionary.getOres("ingotMolybdenum").isEmpty()) {
			pressOre("dustMolybdenum", 9, "blockMolybdenum", 1);
		}
		if (OreDictionary.getOres("ingotCopperOxide").isEmpty()) {
			pressOre("dustCopperOxide", 9, "blockCopperOxide", 1);
		}
		String silicaDust = OreDictionary.getOres("dustSiliconDioxide").isEmpty() ? "dustSilica" : "dustSiliconDioxide";
		pressOre("dustClay", 4, silicaDust, 1);
		String enderDust = OreDictionary.getOres("dustEnder").isEmpty() ? "dustEnderPearl" : "dustEnder";
		if (!OreDictionary.getOres(enderDust).isEmpty()) {
			addRecipe(oreStack(enderDust, 1), Items.ender_pearl);
		}
		addPlatePressingRecipes();

		ItemStack[] flour = oreVariants(new String[] {"dustWheat", "foodFlour"}, 2);
		if (NCItems.grahamCracker != null && flour.length > 0) {
			addRecipe((Object) flour, new ItemStack(NCItems.grahamCracker, 1));
		}
	}

	private static final String[] PLATE_BLACKLIST = {"Graphite"};

	private void addPlatePressingRecipes() {
		ArrayList<ItemStack> seenInputs = new ArrayList<ItemStack>();
		ArrayList<ItemStack> seenOutputs = new ArrayList<ItemStack>();
		for (String ore : OreDictionary.getOreNames()) {
			if (ore.startsWith("plateDense")) {
				String regularPlate = "plate" + ore.substring("plateDense".length());
				pressOreOnce(regularPlate, 9, ore, 1, seenInputs, seenOutputs);
				continue;
			}
			if (!ore.startsWith("plate")) continue;
			String material = ore.substring("plate".length());
			if (isPlateBlacklisted(material)) continue;
			String ingot = "ingot" + material;
			String gem = "gem" + material;
			if (!OreDictionary.getOres(ingot).isEmpty()) pressOreOnce(ingot, 1, ore, 1, seenInputs, seenOutputs);
			else if (!OreDictionary.getOres(gem).isEmpty()) pressOreOnce(gem, 1, ore, 1, seenInputs, seenOutputs);
		}
	}

	private void pressOreOnce(String input, int inAmount, String output, int outAmount,
			ArrayList<ItemStack> seenInputs, ArrayList<ItemStack> seenOutputs) {
		ArrayList<ItemStack> inputs = OreDictionary.getOres(input);
		ArrayList<ItemStack> outputs = OreDictionary.getOres(output);
		if (inputs.isEmpty() || outputs.isEmpty()) return;
		ItemStack inputStack = inputs.get(0);
		ItemStack outputStack = outputs.get(0);
		for (int i = 0; i < seenInputs.size(); i++) {
			if (sameType(seenInputs.get(i), inputStack) && sameType(seenOutputs.get(i), outputStack)) return;
		}
		seenInputs.add(inputStack.copy());
		seenOutputs.add(outputStack.copy());
		pressOre(input, inAmount, output, outAmount);
	}

	private boolean sameType(ItemStack first, ItemStack second) {
		return first.getItem() == second.getItem() && first.getItemDamage() == second.getItemDamage();
	}

	private boolean isPlateBlacklisted(String material) {
		for (int i = 0; i < PLATE_BLACKLIST.length; i++) {
			if (PLATE_BLACKLIST[i].equals(material)) return true;
		}
		return false;
	}

	private ItemStack[] oreVariants(String[] oreNames, int amount) {
		java.util.ArrayList<ItemStack> variants = new java.util.ArrayList<ItemStack>();
		for (int i = 0; i < oreNames.length; i++) {
			for (ItemStack ore : OreDictionary.getOres(oreNames[i])) {
				if (ore == null) continue;
				ItemStack copy = ore.copy();
				copy.stackSize = amount;
				variants.add(copy);
			}
		}
		return variants.toArray(new ItemStack[variants.size()]);
	}
	
	/** Рецепт через ore dictionary; пропускается, если записи нет в словаре. */
	private void pressOre(String input, int inAmount, String output, int outAmount) {
		if (OreDictionary.getOres(input).isEmpty()) return;
		if (OreDictionary.getOres(output).isEmpty()) return;
		addRecipe(oreStack(input, inAmount), oreStack(output, outAmount));
	}
}
