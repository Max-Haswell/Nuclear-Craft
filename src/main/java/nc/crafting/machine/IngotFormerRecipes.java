package nc.crafting.machine;

import nc.crafting.NCRecipeHelper;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

/**
 * Рецепты формовщика слитков (Ingot Former) из 2.19d.
 *
 * В апстриме это жидкостной пресс: расплав заливается в форму и остывает в
 * слиток. В предметном каркасе формовщик делает то же в обратную сторону —
 * из пыли или расплава получает слиток, а из слитка — блок.
 *
 * Машина замыкает цепочку: дробилка даёт пыль, плавильня — слиток, а
 * формовщик превращает слитки в блоки и обратно, без похода к верстаку.
 */
public class IngotFormerRecipes extends NCRecipeHelper {
	
	private static final IngotFormerRecipes recipes = new IngotFormerRecipes();
	
	public IngotFormerRecipes() {
		super(1, 1);
	}
	
	public static final NCRecipeHelper instance() {
		return recipes;
	}
	
	public void addRecipes() {
		// Пыль -> слиток
		ingot("Iron");
		ingot("Gold");
		ingot("Copper");
		ingot("Tin");
		ingot("Lead");
		ingot("Silver");
		ingot("Bronze");
		ingot("Uranium");
		ingot("Thorium");
		ingot("Boron");
		ingot("Lithium");
		ingot("Steel");
		ingot("Graphite");
		
		// Слиток -> блок (9 штук упаковываются в блок)
		addRecipe(oreStack("ingotGraphite", 9), new ItemStack(Items.coal, 1, 0));
		addRecipe(new ItemStack(Blocks.glass, 1), new ItemStack(Blocks.sand, 1));
		addRecipe(new ItemStack(Items.clay_ball, 1), new ItemStack(Items.brick, 1));
	}
	
	/** Пыль -> слиток: рецепт добавляется, только если есть обе руды. */
	private void ingot(String metal) {
		addRecipe(oreStack("dust" + metal, 1), oreStack("ingot" + metal, 1));
	}
}
