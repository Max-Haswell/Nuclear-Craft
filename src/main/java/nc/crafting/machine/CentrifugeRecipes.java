package nc.crafting.machine;

import nc.crafting.NCRecipeHelper;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

/**
 * Рецепты центрифуги (Centrifuge) из NuclearCraft 2.19d.
 *
 * В апстриме центрифуга делит жидкость на изотопы (бор-10/11, литий-6/7) и
 * разгоняет охладители. Изотопных жидкостей в порте нет, поэтому машина
 * делает проверяемое предметами: разделяет пыль на компоненты и отжимает
 * охладители.
 *
 * Выходов четыре, но заполнять все четыре позиции обязательно (таков
 * каркас порта): побочные продукты поэтому вынесены в отдельные рецепты,
 * а не в «пустые» слоты одного.
 */
public class CentrifugeRecipes extends NCRecipeHelper {
	
	private static final CentrifugeRecipes recipes = new CentrifugeRecipes();
	
	public CentrifugeRecipes() {
		super(1, 4);
	}
	
	public static final NCRecipeHelper instance() {
		return recipes;
	}
	
	public void addRecipes() {
		// --- разделение пыли: тяжёлые актиниды дают лёгкие фракции ---
		addRecipe(oreStack("dustUranium", 1), oreStack("dustUranium", 1),
			oreStack("dustLead", 1), oreStack("dustThorium", 1), oreStack("dustBoron", 1));
		addRecipe(oreStack("dustThorium", 1), oreStack("dustThorium", 1),
			oreStack("dustLead", 1), oreStack("dustUranium", 1), oreStack("dustLithium", 1));
		addRecipe(oreStack("dustBoron", 1), oreStack("dustBoron", 1),
			oreStack("dustLithium", 1), oreStack("dustGraphite", 1), oreStack("dustCoal", 1));
		addRecipe(oreStack("dustLithium", 1), oreStack("dustLithium", 1),
			oreStack("dustBoron", 1), oreStack("dustGraphite", 1), oreStack("dustCoal", 1));
		
		// --- охладители 2.19d разгоняются в компоненты ---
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
	}
}
