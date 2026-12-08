package nc.tile.machine;

import nc.NuclearCraft;
import nc.block.machine.BlockSaltMixer;
import nc.crafting.machine.SaltMixerRecipes;
import nc.util.NCDirty;

/**
 * Процессор saltMixer из NuclearCraft 2.19d.
 *
 * Построен на общем {@link TileMachineBase}: RF-питание, апгрейды скорости и
 * энергии, поиск рецепта по входу. Машина отличается только набором рецептов
 * и раскладкой слотов, поэтому собственного кода почти нет.
 */
public class TileSaltMixer extends TileMachineBase {
	
	public TileSaltMixer() {
		super("saltMixer", 250000, 2, 1, true, true, 200, 8000,
			NuclearCraft.saltMixerSpeed, NuclearCraft.saltMixerEfficiency, SaltMixerRecipes.instance());
	}
	
	/** Значения предыдущего тика — чтобы не помечать блок изменённым зря. */
	protected long[] dirtyState;
	
	public void updateEntity() {
		super.updateEntity();
		if (flag != flag1) {
			flag1 = flag;
			BlockSaltMixer.updateBlockState(flag, worldObj, xCoord, yCoord, zCoord);
		}
		dirtyState = NCDirty.update(this, dirtyState, energyStorage.getEnergyStored(), cookTime);
	}
}
