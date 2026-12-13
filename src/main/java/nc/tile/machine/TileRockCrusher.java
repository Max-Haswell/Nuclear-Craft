package nc.tile.machine;

import java.util.ArrayList;
import java.util.List;

import nc.NuclearCraft;
import nc.block.machine.BlockRockCrusher;
import nc.crafting.machine.RockCrusherRecipes;
import nc.crafting.recipe.MachineRecipe;
import nc.crafting.recipe.RecipeOutput;
import nc.util.NCDirty;
import net.minecraft.item.ItemStack;

/**
 * Rock Crusher with a single item input and up to three item outputs.
 * Recipes can combine a guaranteed product with chance by-products or consist
 * entirely of independent chance outputs, as in the upstream stone recipes.
 */
public class TileRockCrusher extends TileMachineBase {

	public TileRockCrusher() {
		super("rockCrusher", 250000, 1, 3, true, true, 300, 12000,
			NuclearCraft.rockCrusherSpeed, NuclearCraft.rockCrusherEfficiency, RockCrusherRecipes.instance());
	}

	/** Значения предыдущего тика — чтобы не помечать блок изменённым зря. */
	protected long[] dirtyState;

	public void updateEntity() {
		super.updateEntity();
		if (flag != flag1) {
			flag1 = flag;
			BlockRockCrusher.updateBlockState(flag, worldObj, xCoord, yCoord, zCoord);
		}
		// Помечаем изменённым только при реальном изменении данных
		dirtyState = NCDirty.update(this, dirtyState, energyStorage.getEnergyStored(), cookTime);
	}

	/**
	 * Check output capacity without requiring every optional chance product to
	 * fit. A chance-only recipe can run when at least one possible output fits.
	 */
	public boolean canCook() {
		for (int i = 0; i < inputSize; i++) {
			if (slots[i] == null) {
				flag = false;
				return false;
			}
		}
		if (cookTime >= getProcessTime) {
			flag = true;
			return true;
		}
		if (hasEnergy && energyStorage.getEnergyStored() < 1 * ((int) Math.ceil(getEnergyRequired / getProcessTime))) {
			flag = false;
			return false;
		}
		MachineRecipe recipe = recipes.findRecipe(inputs());
		if (recipe == null) {
			flag = false;
			return false;
		}

		// Guaranteed products must fit. Upstream granite/diorite/andesite
		// recipes have only chance outputs, so any one possible result is enough
		// free space to run; products that do not fit are simply discarded.
		ItemStack main = mainResult(recipe);
		if (main != null) {
			flag = canFitAnywhere(main);
			return flag;
		}
		for (int i = 0; i < recipe.outputs().size(); i++) {
			RecipeOutput possible = recipe.outputs().get(i);
			if (possible.chance() <= 0F) continue;
			ItemStack stack = possible.stack();
			if (stack == null) continue;
			stack.stackSize = possible.amount();
			if (canFitAnywhere(stack)) {
				flag = true;
				return true;
			}
		}
		flag = false;
		return false;
	}

	/**
	 * Roll and insert every possible result before consuming the input; a recipe
	 * may have a guaranteed output, chance-only outputs, or both.
	 */
	public void cookItem() {
		MachineRecipe recipe = recipes.findRecipe(inputs());
		if (recipe == null) return;
		List<ItemStack> results = new ArrayList<ItemStack>();
		ItemStack main = mainResult(recipe);
		if (main != null) results.add(main);
		if (worldObj != null) {
			for (int i = 0; i < recipe.outputs().size(); i++) {
				RecipeOutput out = recipe.outputs().get(i);
				if (out.chance() >= 1F) continue;
				ItemStack rolled = out.roll(worldObj.rand.nextFloat());
				if (rolled != null) results.add(rolled);
			}
		}
		for (int i = 0; i < results.size(); i++) {
			insert(results.get(i));
		}
		for (int i = 0; i < inputSize; i++) {
			if (slots[i] == null) continue;
			slots[i].stackSize -= 1;
			if (slots[i].stackSize <= 0) slots[i] = null;
		}
	}

	/** Первый гарантированный выход рецепта (шанс 100%). */
	private ItemStack mainResult(MachineRecipe recipe) {
		for (int i = 0; i < recipe.outputs().size(); i++) {
			RecipeOutput out = recipe.outputs().get(i);
			if (out.chance() < 1F) continue;
			ItemStack stack = out.stack();
			if (stack == null) continue;
			stack.stackSize = out.amount();
			return stack;
		}
		return null;
	}

	/** Есть ли в выходных слотах место под этот предмет. */
	private boolean canFitAnywhere(ItemStack stack) {
		for (int j = 0; j < outputSize; j++) {
			ItemStack out = slots[inputSize + j];
			if (out == null) return true;
			if (out.isItemEqual(stack) && out.stackSize + stack.stackSize <= out.getMaxStackSize()) return true;
		}
		return false;
	}

	/** Положить предмет в подходящий выходной слот; если места нет — пропустить. */
	private void insert(ItemStack stack) {
		for (int j = 0; j < outputSize; j++) {
			ItemStack out = slots[inputSize + j];
			if (out == null) {
				slots[inputSize + j] = stack.copy();
				return;
			}
			if (out.isItemEqual(stack) && out.stackSize + stack.stackSize <= out.getMaxStackSize()) {
				out.stackSize += stack.stackSize;
				return;
			}
		}
	}
}
