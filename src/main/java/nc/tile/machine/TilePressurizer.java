package nc.tile.machine;

import nc.NuclearCraft;
import nc.block.machine.BlockPressurizer;
import nc.crafting.machine.PressurizerRecipes;
import nc.util.NCDirty;

/**
 * Пресс (Pressurizer) из NuclearCraft 2.19d.
 *
 * Сжимает пыль в слитки и кристаллы и выпрессовывает пластины из слитков.
 * В 2.19d машина работает с предметами и без жидкости, поэтому каркас
 * {@link TileMachineBase} подходит без изменений.
 */
public class TilePressurizer extends TileMachineBase {
	
	public TilePressurizer() {
		super("pressurizer", 250000, 1, 1, true, true, 300, 12000,
			NuclearCraft.pressurizerSpeed, NuclearCraft.pressurizerEfficiency, PressurizerRecipes.instance());
	}
	
	/** Значения предыдущего тика — чтобы не помечать блок изменённым зря. */
	protected long[] dirtyState;
	
	public void updateEntity() {
		super.updateEntity();
		if (flag != flag1) {
			flag1 = flag;
			BlockPressurizer.updateBlockState(flag, worldObj, xCoord, yCoord, zCoord);
		}
		// Помечаем изменённым только при реальном изменении данных
		dirtyState = NCDirty.update(this, dirtyState, energyStorage.getEnergyStored(), cookTime);
	}
}
