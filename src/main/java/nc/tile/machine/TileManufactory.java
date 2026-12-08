package nc.tile.machine;

import nc.NuclearCraft;
import nc.block.machine.BlockManufactory;
import nc.crafting.machine.ManufactoryRecipes;
import nc.util.NCDirty;

/**
 * Мануфактура (Manufactory) из NuclearCraft 2.19d.
 *
 * Один предмет на входе, один на выходе. Занимает нишу между обычной
 * дробилкой (та жжёт топливо) и электрической: перемалывает слитки и
 * самоцветы в пыль, камень — в песок, обсидиан — в четыре пыли. Питается RF.
 */
public class TileManufactory extends TileMachineBase {
	
	public TileManufactory() {
		super("manufactory", 250000, 1, 1, true, true, 200, 8000,
			NuclearCraft.manufactorySpeed, NuclearCraft.manufactoryEfficiency, ManufactoryRecipes.instance());
	}
	
	/** Значения предыдущего тика — чтобы не помечать блок изменённым зря. */
	protected long[] dirtyState;
	
	public void updateEntity() {
		super.updateEntity();
		if (flag != flag1) {
			flag1 = flag;
			BlockManufactory.updateBlockState(flag, worldObj, xCoord, yCoord, zCoord);
		}
		// Помечаем изменённым только при реальном изменении данных
		dirtyState = NCDirty.update(this, dirtyState, energyStorage.getEnergyStored(), cookTime);
	}
}
