package nc.tile.machine;
 
import nc.util.NCDirty;
import nc.NuclearCraft;
import nc.block.machine.BlockElectricCrusher;
import nc.crafting.machine.CrusherRecipes;

public class TileElectricCrusher extends TileMachineBase {
	
	public TileElectricCrusher() {
		super("electricCrusher", 250000, 1, 1, true, true, 200, 8000, NuclearCraft.electricCrusherCrushSpeed, NuclearCraft.electricCrusherCrushEfficiency, CrusherRecipes.instance());
	}
	
	/** Значения предыдущего тика — чтобы не помечать блок изменённым зря. */
	protected long[] dirtyState;
	
	public void updateEntity() {
		super.updateEntity();
		if (flag != flag1) {
			flag1 = flag;
			BlockElectricCrusher.updateBlockState(flag, worldObj, xCoord, yCoord, zCoord);
		}
		// Помечаем изменённым только при реальном изменении данных
		dirtyState = NCDirty.update(this, dirtyState, energyStorage.getEnergyStored());
	}
}