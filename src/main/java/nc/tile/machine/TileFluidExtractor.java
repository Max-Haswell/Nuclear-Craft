package nc.tile.machine;

import nc.NuclearCraft;
import nc.block.machine.BlockFluidExtractor;
import nc.crafting.machine.FluidExtractorRecipes;
import nc.util.NCDirty;
import net.minecraftforge.fluids.FluidRegistry;

/**
 * Жидкостный экстрактор (Fluid Extractor) из NuclearCraft 2.19d.
 *
 * Выжимает жидкость из предмета: на входе охладитель, на выходе пустой
 * корпус и вода (или другая жидкость) в баке. Построен на
 * {@link TileMachineFluidOut} — там уже есть бак, раздача жидкости по трубам
 * и сохранение в NBT, поэтому машине остаётся только назвать свою жидкость.
 */
public class TileFluidExtractor extends TileMachineFluidOut {
	
	public TileFluidExtractor() {
		super("fluidExtractor", 250000, 16000, 1, 1, true, true, 400, 16000,
			FluidRegistry.WATER, 1000, NuclearCraft.fluidExtractorSpeed,
			NuclearCraft.fluidExtractorEfficiency, FluidExtractorRecipes.instance());
	}
	
	/** Значения предыдущего тика — чтобы не помечать блок изменённым зря. */
	protected long[] dirtyState;
	
	public void updateEntity() {
		super.updateEntity();
		if (flag != flag1) {
			flag1 = flag;
			BlockFluidExtractor.updateBlockState(flag, worldObj, xCoord, yCoord, zCoord);
		}
		dirtyState = NCDirty.update(this, dirtyState, energyStorage.getEnergyStored(), cookTime, tank.getFluidAmount());
	}
}
