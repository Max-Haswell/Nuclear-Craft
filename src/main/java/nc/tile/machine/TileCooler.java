package nc.tile.machine;

import nc.util.NCDirty;
import nc.NuclearCraft;
import nc.block.machine.BlockCooler;
import nc.crafting.machine.CoolerRecipes;

public class TileCooler extends TileMachineBase {
	
	public TileCooler() {
		super("cooler", 250000, 1, 1, true, true, 20000, 2000000, NuclearCraft.coolerSpeed, NuclearCraft.coolerEfficiency, CoolerRecipes.instance());
	}
	
	/** Значения предыдущего тика — чтобы не помечать блок изменённым зря. */
	protected long[] dirtyState;
	
	public void updateEntity() {
		super.updateEntity();
		if (flag != flag1) {
			flag1 = flag;
			BlockCooler.updateBlockState(flag, worldObj, xCoord, yCoord, zCoord);
		}
		// Помечаем изменённым только при реальном изменении данных
		dirtyState = NCDirty.update(this, dirtyState, energyStorage.getEnergyStored());
	}
}