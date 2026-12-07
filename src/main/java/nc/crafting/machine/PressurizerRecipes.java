package nc.crafting.machine;

import nc.crafting.NCRecipeHelper;
import nc.item.NCItems;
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
		
		// Пыль -> кристалл
		addRecipe(new ItemStack(NCItems.material, 1, 11), new ItemStack(Items.diamond, 1)); // алмазная пыль
		addRecipe(new ItemStack(NCItems.material, 1, 13), new ItemStack(Items.quartz, 1)); // кварцевая пыль
		addRecipe(new ItemStack(NCItems.material, 1, 14), new ItemStack(Items.coal, 1)); // угольная пыль
		
		// Спрессованный блок: четыре пыли обсидиана в блок обсидиана
		pressOre("dustObsidian", 4, "obsidian", 1);
		// Сверхплотный графит: 64 слитка графита дают алмаз
		addRecipe(new ItemStack(NCItems.material, 64, 76), new ItemStack(Items.diamond, 1));
		
		// Пластины: слиток -> пластина
		pressOre("ingotIron", 1, "plateIron", 1);
		pressOre("ingotTin", 1, "plateTin", 1);
		pressOre("ingotLead", 1, "plateLead", 1);
		addRecipe(new ItemStack(NCItems.material, 1, 0), new ItemStack(NCItems.parts, 2, 0)); // медь -> 2 основных пластины
	}
	
	/** Рецепт через ore dictionary; пропускается, если записи нет в словаре. */
	private void pressOre(String input, int inAmount, String output, int outAmount) {
		if (OreDictionary.getOres(input).isEmpty()) return;
		if (OreDictionary.getOres(output).isEmpty()) return;
		addRecipe(oreStack(input, inAmount), oreStack(output, outAmount));
	}
}
