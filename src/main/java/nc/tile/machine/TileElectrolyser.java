package nc.tile.machine;

import nc.NuclearCraft;
import nc.block.machine.BlockElectrolyser;
import nc.crafting.machine.ElectrolyserRecipes;
import nc.util.NCDirty;

/** Electrolyser with one fluid input and four independently drainable products. */
public class TileElectrolyser extends TileMachineFluidProcessor {
	protected long[] dirtyState;

	public TileElectrolyser() {
		super("electrolyser", 250000, 1, 4, true, true, 20000, 1000000,
			NuclearCraft.electrolyserSpeed, NuclearCraft.electrolyserEfficiency,
			ElectrolyserRecipes.instance(), 1, 4, DEFAULT_TANK_CAPACITY,
			ElectrolyserRecipes.instance().fluidRecipes());
	}

	@Override
	public void updateEntity() {
		super.updateEntity();
		if (flag != flag1) {
			flag1 = flag;
			BlockElectrolyser.updateBlockState(flag, worldObj, xCoord, yCoord, zCoord);
		}
		dirtyState = NCDirty.update(this, dirtyState, energyStorage.getEnergyStored(), cookTime,
			inputFluid[0], outputFluid[0], outputFluid[1], outputFluid[2], outputFluid[3]);
	}
}
