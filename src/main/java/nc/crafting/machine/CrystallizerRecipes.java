package nc.crafting.machine;

import nc.crafting.NCRecipeHelper;
import nc.item.NCItems;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

/**
 * Рецепты кристаллизатора (Crystallizer).
 *
 * В NuclearCraft 2.19d кристаллизатор выращивает кристаллы из растворов.
 * Растворов в 1.7.10 нет, поэтому машина собирает целый материал из мелких
 * частей: девять частиц — один целый слиток. Ту же роль в 2.19d играет
 * кристаллизатор, когда осаждает порошок из раствора.
 */
public class CrystallizerRecipes extends NCRecipeHelper {
	
	private static final CrystallizerRecipes recipes = new CrystallizerRecipes();
	
	public CrystallizerRecipes() {
		super(1, 1);
	}
	
	public static final NCRecipeHelper instance() {
		return recipes;
	}
	
	public void addRecipes() {
		// Материалы изотопов: девять мелких частиц -> целый слиток
		parts("tinyU238", "U238");
		parts("tinyU235", "U235");
		parts("tinyU233", "U233");
		parts("tinyPu238", "Pu238");
		parts("tinyPu239", "Pu239");
		parts("tinyPu242", "Pu242");
		parts("tinyPu241", "Pu241");
		parts("tinyTh232", "Th232");
		parts("tinyTh230", "Th230");
		parts("dustTinyLead", "ingotLead");
		parts("tinyLi6", "Li6");
		parts("tinyB10", "B10");
		
		// Кварц и родохрозит: мелкая пыль доводится до целого камня
		addRecipe(new ItemStack(NCItems.material, 1, 13), new ItemStack(Items.quartz, 1));
		// В 2.19d кремнезём кристаллизуется из ортокремниевой кислоты;
		// в предметной модели 1.7.10 кварцевый блок служит её доступным заменителем.
		addRecipe(new ItemStack(Blocks.quartz_block, 1), new ItemStack(NCItems.compound, 1, 12));
		addRecipe(new ItemStack(NCItems.material, 1, 73), new ItemStack(NCItems.material, 1, 73));
	}
	
	/** Девять частиц одного материала дают целый предмет. */
	private void parts(String tiny, String full) {
		if (OreDictionary.getOres(tiny).isEmpty()) return;
		if (OreDictionary.getOres(full).isEmpty()) return;
		addRecipe(oreStack(tiny, 9), oreStack(full, 1));
	}
}
