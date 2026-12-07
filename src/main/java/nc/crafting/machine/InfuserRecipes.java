package nc.crafting.machine;

import nc.crafting.NCRecipeHelper;
import net.minecraft.init.Blocks;
import nc.item.NCItems;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

/**
 * Рецепты инфузера (Infuser).
 *
 * В NuclearCraft 2.19d инфузер пропускает предмет через жидкость: вода
 * размягчает глину, гасит известь, превращает песчаник в камень и так далее.
 * Здесь используется тот же принцип, но только с водой — единственной
 * жидкостью, которая есть в 1.7.10 без сторонних модов.
 */
public class InfuserRecipes extends NCRecipeHelper {
	
	private static final InfuserRecipes recipes = new InfuserRecipes();
	
	public InfuserRecipes() {
		super(1, 1);
	}
	
	public static final NCRecipeHelper instance() {
		return recipes;
	}
	
	public void addRecipes() {
		// Земля, размоченная водой, превращается в глину (как в 2.19d)
		addRecipe(new ItemStack(Blocks.dirt, 1), new ItemStack(Blocks.clay, 1));
		addRecipe(new ItemStack(Blocks.grass, 1), new ItemStack(Blocks.clay, 1));
		addRecipe(new ItemStack(Blocks.hardened_clay, 1), new ItemStack(Items.clay_ball, 4));
		// Кирпич, размоченный водой, снова становится глиняным шариком
		addRecipe(new ItemStack(Items.brick, 1), new ItemStack(Items.clay_ball, 1));
		// Песок с водой даёт глину — так же, как в 2.19d
		addRecipe(new ItemStack(Blocks.sand, 4), new ItemStack(Blocks.clay, 1));
		// Пыль обсидиана с водой спекается в блок обсидиана
		addRecipe(new ItemStack(NCItems.material, 4, 52), new ItemStack(Blocks.obsidian, 1));
	}
}
