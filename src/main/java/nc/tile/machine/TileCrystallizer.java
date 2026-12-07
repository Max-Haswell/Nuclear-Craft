package nc.tile.machine;

import nc.NuclearCraft;
import nc.block.machine.BlockCrystallizer;
import nc.crafting.machine.CrystallizerRecipes;
import nc.util.NCDirty;

/**
 * Кристаллизатор (Crystallizer) из NuclearCraft 2.19d.
 *
 * В 2.19d он осаждает кристаллы из растворов; здесь, в предметном каркасе
 * 1.7.10, собирает целый материал из девяти мелких частиц. Энергия,
 * апгрейды и автоматика — как у остальных машин.
 */
public class TileCrystallizer extends TileMachineBase {
	
	public TileCrystallizer() {
		super("crystallizer", 250000, 1, 1, true, true, 400, 16000,
			NuclearCraft.crystallizerSpeed, NuclearCraft.crystallizerEfficiency, CrystallizerRecipes.instance());
	}
	
	/** Значения предыдущего тика — чтобы не помечать блок изменённым зря. */
	protected long[] dirtyState;
	
	public void updateEntity() {
		super.updateEntity();
		if (flag != flag1) {
			flag1 = flag;
			BlockCrystallizer.updateBlockState(flag, worldObj, xCoord, yCoord, zCoord);
		}
		// Помечаем изменённым только при реальном изменении данных
		dirtyState = NCDirty.update(this, dirtyState, energyStorage.getEnergyStored(), cookTime);
	}
}
