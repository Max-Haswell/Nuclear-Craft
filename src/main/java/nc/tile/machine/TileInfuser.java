package nc.tile.machine;

import nc.NuclearCraft;
import nc.block.machine.BlockInfuser;
import nc.crafting.machine.InfuserRecipes;
import nc.util.NCDirty;
import net.minecraftforge.fluids.FluidRegistry;

/**
 * Инфузер (Infuser) из NuclearCraft 2.19d.
 *
 * В 2.19d инфузер пропускает предмет через жидкость; здесь он использует
 * воду — единственную подходящую жидкость без дополнительных модов.
 * Наследуется от {@link TileMachineFluidIn}: бак на входе, выкачивается
 * ровно столько, сколько нужно на один крафт.
 */
public class TileInfuser extends TileMachineFluidIn {
	
	public TileInfuser() {
		super("infuser", 250000, 16000, 1, 1, true, true, 400, 16000,
			FluidRegistry.WATER, 1000, NuclearCraft.infuserSpeed, NuclearCraft.infuserEfficiency,
			InfuserRecipes.instance());
	}
	
	/** Значения предыдущего тика — чтобы не помечать блок изменённым зря. */
	protected long[] dirtyState;
	
	public void updateEntity() {
		super.updateEntity();
		if (flag != flag1) {
			flag1 = flag;
			BlockInfuser.updateBlockState(flag, worldObj, xCoord, yCoord, zCoord);
		}
		// Помечаем изменённым только при реальном изменении данных
		dirtyState = NCDirty.update(this, dirtyState, energyStorage.getEnergyStored(), cookTime, tank.getFluidAmount());
	}
}
