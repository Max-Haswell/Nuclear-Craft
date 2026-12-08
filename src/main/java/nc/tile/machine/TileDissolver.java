package nc.tile.machine;

import nc.NuclearCraft;
import nc.block.machine.BlockDissolver;
import nc.crafting.machine.DissolverRecipes;
import nc.util.NCDirty;
import net.minecraftforge.fluids.FluidRegistry;

/**
 * Диссолвер (Dissolver) из NuclearCraft 2.19d.
 *
 * Растворяет слиток в воде, отдавая девять мелких частиц — обратная операция
 * к кристаллизатору. Наследуется от {@link TileMachineFluidIn}: вода
 * закачивается в бак и расходуется по 1000 mB на операцию.
 */
public class TileDissolver extends TileMachineFluidIn {
	
	public TileDissolver() {
		super("dissolver", 250000, 16000, 1, 1, true, true, 400, 16000,
			FluidRegistry.WATER, 1000, NuclearCraft.dissolverSpeed,
			NuclearCraft.dissolverEfficiency, DissolverRecipes.instance());
	}
	
	/** Значения предыдущего тика — чтобы не помечать блок изменённым зря. */
	protected long[] dirtyState;
	
	public void updateEntity() {
		super.updateEntity();
		if (flag != flag1) {
			flag1 = flag;
			BlockDissolver.updateBlockState(flag, worldObj, xCoord, yCoord, zCoord);
		}
		dirtyState = NCDirty.update(this, dirtyState, energyStorage.getEnergyStored(), cookTime, tank.getFluidAmount());
	}
}
