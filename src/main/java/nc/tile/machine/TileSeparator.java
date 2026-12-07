package nc.tile.machine;
 
import nc.util.NCDirty;
import nc.NuclearCraft;
import nc.block.machine.BlockSeparator;
import nc.crafting.machine.SeparatorRecipes;

public class TileSeparator extends TileMachineBase {
	
	public TileSeparator() {
		super("isotopeSeparator", 250000, 1, 2, true, true, 200, 8000, NuclearCraft.separatorSpeed, NuclearCraft.separatorEfficiency, SeparatorRecipes.instance());
	}
	
	/** Значения предыдущего тика — чтобы не помечать блок изменённым зря. */
	protected long[] dirtyState;
	
	public void updateEntity() {
		super.updateEntity();
		if (flag != flag1) {
			flag1 = flag;
			BlockSeparator.updateBlockState(flag, worldObj, xCoord, yCoord, zCoord);
		}
		// Помечаем изменённым только при реальном изменении данных
		dirtyState = NCDirty.update(this, dirtyState, energyStorage.getEnergyStored());
	}
}