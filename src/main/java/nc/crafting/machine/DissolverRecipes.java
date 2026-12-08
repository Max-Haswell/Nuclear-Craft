package nc.crafting.machine;

import nc.block.NCBlocks;
import nc.crafting.NCRecipeHelper;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

/**
 * Рецепты диссолвера (Dissolver).
 *
 * В NuclearCraft 2.19d диссолвер растворяет твёрдый порошок в воде и отдаёт
 * раствор, из которого кристаллизатор потом снова выращивает материал.
 * Растворов в 1.7.10 нет, поэтому пара машин работает иначе: диссолвер
 * разбирает целый слиток на девять мелких частиц, а кристаллизатор собирает
 * их обратно. Воду диссолвер при этом тратит — ровно как и в 2.19d.
 */
public class DissolverRecipes extends NCRecipeHelper {
	
	private static final DissolverRecipes recipes = new DissolverRecipes();
	
	public DissolverRecipes() {
		super(1, 1);
	}
	
	public static final NCRecipeHelper instance() {
		return recipes;
	}
	
	public void addRecipes() {
		// Целый изотоп -> девять мелких частиц в воде
		dissolve("U238", "tinyU238");
		dissolve("U235", "tinyU235");
		dissolve("U233", "tinyU233");
		dissolve("Pu238", "tinyPu238");
		dissolve("Pu239", "tinyPu239");
		dissolve("Pu242", "tinyPu242");
		dissolve("Pu241", "tinyPu241");
		dissolve("Th232", "tinyTh232");
		dissolve("Th230", "tinyTh230");
		dissolve("ingotLead", "dustTinyLead");
		dissolve("Li6", "tinyLi6");
		dissolve("B10", "tinyB10");
		
		// Охладитель в воде распадается на пустой корпус
		addRecipe(new ItemStack(NCBlocks.heliumCoolerBlock, 1), new ItemStack(NCBlocks.emptyCoolerBlock, 1));
	}
	
	/**
	 * Слиток распадается на девять мелких частиц того же материала.
	 * Данные берутся из ore dictionary, поэтому чужие моды тоже работают.
	 */
	private void dissolve(String full, String tiny) {
		if (OreDictionary.getOres(full).isEmpty()) return;
		if (OreDictionary.getOres(tiny).isEmpty()) return;
		ItemStack[] variants = OreDictionary.getOres(tiny).toArray(new ItemStack[0]);
		if (variants.length == 0) return;
		ItemStack parts = variants[0].copy();
		parts.stackSize = 9;
		addRecipe(oreStack(full, 1), parts);
	}
}
