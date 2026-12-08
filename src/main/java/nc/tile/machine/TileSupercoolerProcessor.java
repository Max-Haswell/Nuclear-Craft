package nc.tile.machine;

import nc.NuclearCraft;
import nc.block.machine.BlockSupercoolerProcessor;
import nc.crafting.machine.SupercoolerProcessorRecipes;
import nc.util.NCDirty;

/**
 * Процессор supercooler из NuclearCraft 2.19d.
 *
 * Построен на общем {@link TileMachineBase}: RF-питание, апгрейды скорости и
 * энергии, поиск рецепта по входу. Машина отличается только набором рецептов
 * и раскладкой слотов, поэтому собственного кода почти нет.
 */
public class TileSupercoolerProcessor extends TileMachineBase {
	
	public TileSupercoolerProcessor() {
		super("supercooler", 250000, 1, 1, true, true, 200, 8000,
			NuclearCraft.supercoolerProcessorSpeed, NuclearCraft.supercoolerProcessorEfficiency, SupercoolerProcessorRecipes.instance());
	}
	
	/** Значения предыдущего тика — чтобы не помечать блок изменённым зря. */
	protected long[] dirtyState;
	
	public void updateEntity() {
		super.updateEntity();
		if (flag != flag1) {
			flag1 = flag;
			BlockSupercoolerProcessor.updateBlockState(flag, worldObj, xCoord, yCoord, zCoord);
		}
		dirtyState = NCDirty.update(this, dirtyState, energyStorage.getEnergyStored(), cookTime);
	}
}
