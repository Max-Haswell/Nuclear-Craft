package nc.tile.machine;

import nc.NuclearCraft;
import nc.block.machine.BlockFuelReprocessor;
import nc.crafting.machine.FuelReprocessorRecipes;
import nc.util.NCDirty;

/**
 * Репроцессор отработавшего топлива из NuclearCraft 2.19d.
 *
 * Разбирает отработавшие капсулы на осколки изотопов: на входе одна капсула,
 * на выходе четыре стопки материалов. Собственного кода почти нет — машина
 * наследует общий {@link TileMachineBase} (RF-питание, апгрейды, поиск
 * рецепта), а отличается только набором рецептов и раскладкой слотов.
 */
public class TileFuelReprocessor extends TileMachineBase {

	public TileFuelReprocessor() {
		super("fuelReprocessor", 250000, 1, 4, true, true, 300, 12000,
			NuclearCraft.fuelReprocessorSpeed, NuclearCraft.fuelReprocessorEfficiency, FuelReprocessorRecipes.instance());
	}

	/** Значения предыдущего тика — чтобы не помечать блок изменённым зря. */
	protected long[] dirtyState;

	@Override
	public void updateEntity() {
		super.updateEntity();
		if (flag != flag1) {
			flag1 = flag;
			BlockFuelReprocessor.updateBlockState(flag, worldObj, xCoord, yCoord, zCoord);
		}
		dirtyState = NCDirty.update(this, dirtyState, energyStorage.getEnergyStored(), cookTime);
	}
}
