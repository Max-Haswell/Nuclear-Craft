package nc.crafting.machine;

import nc.crafting.NCRecipeHelper;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

/**
 * Рецепты криостата-суперкулера (Supercooler) из 2.19d.
 *
 * Апстрим охлаждает гелий в жидкий гелий, азот в жидкий азот и воду в лёд.
 * В предметном каркасе порта охлаждение выражается в заморозке предметов:
 * вода в лёд, лава-пыль в обсидиан, снег в плотный снег.
 *
 * Отдельный класс, потому что в порте уже есть «криостат электромагнита»
 * (TileSupercooler) — это другая машина, из ускорителя. Здесь именно
 * процессор 2.19d, и имя класса поэтому с суффиксом Processor.
 */
public class SupercoolerRecipes extends NCRecipeHelper {
	
	private static final SupercoolerRecipes recipes = new SupercoolerRecipes();
	
	public SupercoolerRecipes() {
		super(1, 1);
	}
	
	public static final NCRecipeHelper instance() {
		return recipes;
	}
	
	public void addRecipes() {
		addRecipe(new ItemStack(Items.water_bucket, 1), new ItemStack(Blocks.ice, 1));
		addRecipe(new ItemStack(Blocks.snow, 1), new ItemStack(Blocks.ice, 1));
		addRecipe(oreStack("dustObsidian", 1), new ItemStack(Blocks.obsidian, 1));
		addRecipe(new ItemStack(Items.blaze_rod, 1), new ItemStack(Items.blaze_powder, 2));
		addRecipe(oreStack("dustBoron", 1), oreStack("dustLithium", 1));
	}
}
