package nc.tile.machine;

import nc.NuclearCraft;
import nc.block.machine.BlockChemicalReactor;
import nc.crafting.machine.ChemicalReactorRecipes;
import nc.util.NCDirty;

/** Chemical reactor with the original item recipes and 2-input/2-output fluid processing. */
public class TileChemicalReactor extends TileMachineFluidProcessor {
	protected long[] dirtyState;

	public TileChemicalReactor() {
		super("chemicalReactor", 250000, 2, 2, true, true, 200, 8000,
			NuclearCraft.chemicalReactorSpeed, NuclearCraft.chemicalReactorEfficiency,
			ChemicalReactorRecipes.instance(), 2, 2, DEFAULT_TANK_CAPACITY,
			ChemicalReactorRecipes.instance().fluidRecipes());
	}

	@Override
	public void updateEntity() {
		super.updateEntity();
		if (flag != flag1) {
			flag1 = flag;
			BlockChemicalReactor.updateBlockState(flag, worldObj, xCoord, yCoord, zCoord);
		}
		dirtyState = NCDirty.update(this, dirtyState, energyStorage.getEnergyStored(), cookTime,
			inputFluid[0], inputFluid[1], outputFluid[0], outputFluid[1]);
	}
}
