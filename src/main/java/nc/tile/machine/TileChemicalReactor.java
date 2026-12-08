package nc.tile.machine;

import nc.NuclearCraft;
import nc.block.machine.BlockChemicalReactor;
import nc.crafting.machine.ChemicalReactorRecipes;
import nc.util.NCDirty;

/**
 * Процессор chemicalReactor из NuclearCraft 2.19d.
 *
 * Построен на общем {@link TileMachineBase}: RF-питание, апгрейды скорости и
 * энергии, поиск рецепта по входу. Машина отличается только набором рецептов
 * и раскладкой слотов, поэтому собственного кода почти нет.
 */
public class TileChemicalReactor extends TileMachineBase {
	
	public TileChemicalReactor() {
		super("chemicalReactor", 250000, 2, 2, true, true, 200, 8000,
			NuclearCraft.chemicalReactorSpeed, NuclearCraft.chemicalReactorEfficiency, ChemicalReactorRecipes.instance());
	}
	
	/** Значения предыдущего тика — чтобы не помечать блок изменённым зря. */
	protected long[] dirtyState;
	
	public void updateEntity() {
		super.updateEntity();
		if (flag != flag1) {
			flag1 = flag;
			BlockChemicalReactor.updateBlockState(flag, worldObj, xCoord, yCoord, zCoord);
		}
		dirtyState = NCDirty.update(this, dirtyState, energyStorage.getEnergyStored(), cookTime);
	}
}
