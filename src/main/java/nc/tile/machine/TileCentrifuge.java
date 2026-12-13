package nc.tile.machine;

import nc.NuclearCraft;
import nc.block.machine.BlockCentrifuge;
import nc.crafting.machine.CentrifugeRecipes;
import nc.util.NCDirty;

/** Centrifuge with one fluid input and four fluid product tanks. */
public class TileCentrifuge extends TileMachineFluidProcessor {
	protected long[] dirtyState;

	public TileCentrifuge() {
		super("centrifuge", 250000, 1, 4, true, true, 200, 8000,
			NuclearCraft.centrifugeSpeed, NuclearCraft.centrifugeEfficiency,
			CentrifugeRecipes.instance(), 1, 4, DEFAULT_TANK_CAPACITY,
			CentrifugeRecipes.instance().fluidRecipes());
	}

	@Override
	public void updateEntity() {
		super.updateEntity();
		if (flag != flag1) {
			flag1 = flag;
			BlockCentrifuge.updateBlockState(flag, worldObj, xCoord, yCoord, zCoord);
		}
		dirtyState = NCDirty.update(this, dirtyState, energyStorage.getEnergyStored(), cookTime,
			inputFluid[0], outputFluid[0], outputFluid[1], outputFluid[2], outputFluid[3]);
	}
}
