package nc.crafting.machine;

import nc.crafting.NCRecipeHelper;
import nc.item.NCItems;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class IrradiatorRecipes extends NCRecipeHelper {

	private static final IrradiatorRecipes recipes = new IrradiatorRecipes();

	public IrradiatorRecipes(){
		super(2, 3);
	}
	public static final NCRecipeHelper instance() {
		return recipes;
	}

	public void addRecipes() {
		recipeNeutron(NCItems.fuel, 1, 41, NCItems.fuel, 2, 38, NCItems.fuel, 2, 40);
		//recipeNeutron2(NCItems.fuel, 1, 42, NCItems.fuel, 2, 38, NCItems.fuel, 2, 40);
		recipeNeutron(NCItems.fuel, 1, 43, NCItems.fuel, 2, 38, NCItems.fuel, 4, 40);

		// Апстримные рецепты облучателя (FissionIrradiatorRecipes): торий даёт
		// пыль, обогащённую протактинием, она — протактиний-233. Вход — слиток
		// или пыль тория, выход — пыль деления; капсула нейтронов та же.
		fissionDust(new ItemStack(NCItems.material, 1, 5), "dustThorium", 3);
		fissionDust(oreStack("dustThorium", 1), "dustThorium", 3);
		fissionDust(new ItemStack(NCItems.fissionDust, 1, 3), "dustTBP", 4);

		// Upstream's third irradiator chain: ingot/dust Bismuth -> Polonium-210.
		// Keep both Ore Dictionary forms so the recipe works with vanilla-era
		// material mods as well as this port's fission-dust Bismuth.
		fissionDust(oreStack("ingotBismuth", 1), "dustBismuth", 2);
		fissionDust(oreStack("dustBismuth", 1), "dustBismuth", 2);
	}

	/**
	 * Облучение: вход, нейтронная капсула, пыль деления на выходе и второй
	 * выход — остаток исходного материала, третий — разряженная капсула.
	 */
	private void fissionDust(Object input, String spareOre, int outMeta) {
		addRecipe(input, new ItemStack(NCItems.fuel, 1, 47),
			new ItemStack(NCItems.fissionDust, 1, outMeta),
			oreStack(spareOre, 1),
			new ItemStack(NCItems.fuel, 1, 48));
	}

	public void recipeNeutron(Item In, int noIn, int metaIn, Item Out, int noOut, int metaOut, Item Out2, int noOut2, int metaOut2) {
		addRecipe(new ItemStack(In, noIn, metaIn), new ItemStack(NCItems.fuel, 1, 47), new ItemStack(Out, noOut, metaOut), new ItemStack(Out2, noOut2, metaOut2), new ItemStack(NCItems.fuel, 1, 48));
	}
	
	public void recipeNeutron2(Item In, int noIn, int metaIn, Item Out, int noOut, int metaOut, Item Out2, int noOut2, int metaOut2) {
		addRecipe(new ItemStack(In, noIn, metaIn), new ItemStack(NCItems.fuel, 1, 47), new ItemStack(Out, noOut, metaOut), new ItemStack(Out2, noOut2, metaOut2), new ItemStack(NCItems.fuel, 1, 47));
	}
}