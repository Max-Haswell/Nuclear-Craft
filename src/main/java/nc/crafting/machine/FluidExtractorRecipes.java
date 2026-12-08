package nc.crafting.machine;

import nc.block.NCBlocks;
import nc.crafting.NCRecipeHelper;
import net.minecraft.item.ItemStack;

/**
 * Рецепты жидкостного экстрактора (Fluid Extractor).
 *
 * В NuclearCraft 2.19d экстрактор выжимает из предмета жидкость: охладители
 * отдают воду или гелий, а пустая тара возвращается отдельно. В 1.7.10
 * жидкостей меньше, поэтому машина разбирает охладители: забрали воду —
 * получили пустой корпус и воду в бак.
 *
 * Выход двойной (предмет и жидкость), поэтому машина построена на
 * {@link nc.tile.machine.TileMachineFluidOut}.
 */
public class FluidExtractorRecipes extends NCRecipeHelper {
	
	private static final FluidExtractorRecipes recipes = new FluidExtractorRecipes();
	
	public FluidExtractorRecipes() {
		super(1, 1);
	}
	
	public static final NCRecipeHelper instance() {
		return recipes;
	}
	
	public void addRecipes() {
		// Охладители отдают воду и пустой корпус
		addRecipe(new ItemStack(NCBlocks.waterCoolerBlock, 1), new ItemStack(NCBlocks.emptyCoolerBlock, 1));
		addRecipe(new ItemStack(NCBlocks.coolantCoolerBlock, 1), new ItemStack(NCBlocks.emptyCoolerBlock, 1));
		addRecipe(new ItemStack(NCBlocks.redstoneCoolerBlock, 1), new ItemStack(NCBlocks.emptyCoolerBlock, 1));
		addRecipe(new ItemStack(NCBlocks.glowstoneCoolerBlock, 1), new ItemStack(NCBlocks.emptyCoolerBlock, 1));
	}
}
