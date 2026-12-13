package nc.tile.machine;

import nc.NuclearCraft;
import nc.block.machine.BlockSaltMixer;
import nc.crafting.machine.SaltMixerRecipes;
import nc.util.NCDirty;

/** Salt mixer with the original item recipes and a two-fluid mixing mode. */
public class TileSaltMixer extends TileMachineFluidProcessor {
	protected long[] dirtyState;

	public TileSaltMixer() {
		super("saltMixer", 250000, 2, 1, true, true, 200, 8000,
			NuclearCraft.saltMixerSpeed, NuclearCraft.saltMixerEfficiency,
			SaltMixerRecipes.instance(), 2, 1, DEFAULT_TANK_CAPACITY,
			SaltMixerRecipes.instance().fluidRecipes());
	}

	@Override
	public void updateEntity() {
		super.updateEntity();
		if (flag != flag1) {
			flag1 = flag;
			BlockSaltMixer.updateBlockState(flag, worldObj, xCoord, yCoord, zCoord);
		}
		dirtyState = NCDirty.update(this, dirtyState, energyStorage.getEnergyStored(), cookTime,
			inputFluid[0], inputFluid[1], outputFluid[0]);
	}
}
