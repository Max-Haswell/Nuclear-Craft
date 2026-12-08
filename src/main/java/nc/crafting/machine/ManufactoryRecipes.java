package nc.crafting.machine;

import java.util.ArrayList;

import nc.crafting.NCRecipeHelper;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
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
		addRecipe(new ItemStack(Items.coal, 1, 1), oreStack("dustCoal", 1));
		
		// --- самоцветы в пыль ---
		dust("gemDiamond", "dustDiamond");
		dust("gemEmerald", "dustEmerald");
		dust("gemQuartz", "dustQuartz");
		dust("gemLapis", "dustLapis");
		dust("gemRhodochrosite", "dustRhodochrosite");
		dust("gemCoal", "dustCoal");
		
		// --- слитки в пыль (то же умеет дробилка, но здесь без топлива) ---
		dust("ingotIron", "dustIron");
		dust("ingotGold", "dustGold");
		dust("ingotCopper", "dustCopper");
		dust("ingotTin", "dustTin");
		dust("ingotLead", "dustLead");
		dust("ingotSilver", "dustSilver");
		dust("ingotBronze", "dustBronze");
		dust("ingotUranium", "dustUranium");
		dust("ingotThorium", "dustThorium");
		dust("ingotBoron", "dustBoron");
		dust("ingotLithium", "dustLithium");
		dust("ingotGraphite", "dustGraphite");
		dust("ingotHardCarbon", "dustHardCarbon");
		
		// --- ванильные превращения ---
		addRecipe(new ItemStack(Blocks.obsidian, 1), oreStack("dustObsidian", 4));
		addRecipe(new ItemStack(Blocks.cobblestone, 1), new ItemStack(Blocks.sand, 1));
		addRecipe(new ItemStack(Blocks.gravel, 1), new ItemStack(Items.flint, 1));
		addRecipe(new ItemStack(Blocks.sand, 1), new ItemStack(Blocks.sand, 1));
		addRecipe(new ItemStack(Items.blaze_rod, 1), new ItemStack(Items.blaze_powder, 4));
		addRecipe(new ItemStack(Items.rotten_flesh, 4), new ItemStack(Items.leather, 1));
		addRecipe(new ItemStack(Items.bone, 1), new ItemStack(Items.dye, 6, 15));
		addRecipe(new ItemStack(Items.reeds, 2), new ItemStack(Items.paper, 3));
		addRecipe(new ItemStack(Blocks.soul_sand, 1), new ItemStack(Items.glowstone_dust, 2));
	}
	
	/** Пара «вход -> выход» по именам в словаре руд; если чего-то нет — пропуск. */
	private void dust(String in, String out) {
		ArrayList<ItemStack> first = OreDictionary.getOres(in);
		if (first.isEmpty()) return;
		if (OreDictionary.getOres(out).isEmpty()) return;
		addRecipe(oreStack(in, 1), oreStack(out, 1));
	}
}
