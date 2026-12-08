package nc.tile.machine;

import nc.NuclearCraft;
import nc.block.machine.BlockCentrifuge;
import nc.crafting.machine.CentrifugeRecipes;
import nc.util.NCDirty;

/**
 * Процессор centrifuge из NuclearCraft 2.19d.
 *
 * Построен на общем {@link TileMachineBase}: RF-питание, апгрейды скорости и
 * энергии, поиск рецепта по входу. Машина отличается только набором рецептов
 * и раскладкой слотов, поэтому собственного кода почти нет.
 */
public class TileCentrifuge extends TileMachineBase {
	
	public TileCentrifuge() {
		super("centrifuge", 250000, 1, 4, true, true, 200, 8000,
			NuclearCraft.centrifugeSpeed, NuclearCraft.centrifugeEfficiency, CentrifugeRecipes.instance());
	}
	
	/** Значения предыдущего тика — чтобы не помечать блок изменённым зря. */
	protected long[] dirtyState;
	
	public void updateEntity() {
		super.updateEntity();
		if (flag != flag1) {
			flag1 = flag;
			BlockCentrifuge.updateBlockState(flag, worldObj, xCoord, yCoord, zCoord);
		}
		dirtyState = NCDirty.update(this, dirtyState, energyStorage.getEnergyStored(), cookTime);
	}
}
