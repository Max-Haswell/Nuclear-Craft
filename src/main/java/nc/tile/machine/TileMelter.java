package nc.tile.machine;

import java.util.List;

import nc.NuclearCraft;
import nc.block.machine.BlockMelter;
import nc.crafting.machine.MelterRecipes;
import nc.util.NCDirty;
import net.minecraft.item.ItemStack;

/**
 * Плавильня (Melter) — первая из машин, перенесённых из NuclearCraft 2.19d.
 *
 * В 1.7.10 у мода не было машины, которая плавит пыль и руду в слитки:
 * для этого приходилось строить дробилку и ванильную печь. Каркас взят
 * общий ({@link TileMachineBase}), поэтому энергия, апгрейды скорости и
 * эффективности, автоматический вывод и сохранение в NBT работают так же,
 * как у остальных машин мода.
 *
 * Отличие от соседей — шансовый побочный выход: с вероятностью 20% плавка
 * даёт лишний слиток. Шанс бросается отдельно от основного рецепта, поэтому
 * гарантированный результат никогда не «съедается» неудачным броском.
 */
public class TileMelter extends TileMachineBase {
	
	public TileMelter() {
		super("melter", 250000, 1, 1, true, true, 200, 8000,
			NuclearCraft.melterSpeed, NuclearCraft.melterEfficiency, MelterRecipes.instance());
	}
	
	/** Значения предыдущего тика — чтобы не помечать блок изменённым зря. */
	protected long[] dirtyState;
	
	public void updateEntity() {
		super.updateEntity();
		if (flag != flag1) {
			flag1 = flag;
			BlockMelter.updateBlockState(flag, worldObj, xCoord, yCoord, zCoord);
		}
		// Помечаем изменённым только при реальном изменении данных
		dirtyState = NCDirty.update(this, dirtyState, energyStorage.getEnergyStored(), cookTime);
	}
	
	/**
	 * После обычной плавки бросаем шанс на побочный слиток. Вход запоминаем
	 * до вызова базового метода — он уже израсходует предмет из слота.
	 */
	public void cookItem() {
		ItemStack[] before = inputs();
		super.cookItem();
		if (worldObj == null || worldObj.isRemote) return;
		List<ItemStack> bonus = recipes.rollChanceOutputs(worldObj.rand, before);
		for (int i = 0; i < bonus.size(); i++) {
			ItemStack stack = bonus.get(i);
			if (stack == null) continue;
			ItemStack out = slots[inputSize];
			if (out == null) {
				slots[inputSize] = stack.copy();
			} else if (out.isItemEqual(stack) && out.stackSize + stack.stackSize <= out.getMaxStackSize()) {
				out.stackSize += stack.stackSize;
			}
		}
	}
}
