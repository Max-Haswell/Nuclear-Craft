package nc.tile.accelerator;

import nc.util.NCDirty;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidHandler;

/**
 * Сверхпроводящий охладитель электромагнита из NuclearCraft 2.19d.
 *
 * Держит электромагниты холодными. В 1.7.10 ускоритель упрощён, поэтому
 * охладитель работает как самодостаточный бак с хладагентом: он принимает
 * жидкость, постепенно её расходует и равномерно распределяет между соседними
 * охладителями, чтобы цепочка не пересыхала с одного конца.
 *
 * Лёд в рецепте не случаен: по умолчанию бак заполняется водой, а «рабочее»
 * состояние включается, когда в баке что-то есть.
 */
public class TileElectromagnetSupercooler extends TileEntity implements IFluidHandler {

	public static final int CAPACITY = 8000;

	public FluidTank tank = new FluidTank(CAPACITY);
	public boolean isActive;

	private int tick;
	private long[] dirtyState;

	public TileElectromagnetSupercooler() {
		super();
	}

	@Override
	public void updateEntity() {
		if (worldObj == null || worldObj.isRemote) return;
		boolean wasActive = isActive;
		isActive = tank.getFluidAmount() > 0;
		tick++;
		if (tick >= 20) {
			tick = 0;
			if (isActive) tank.drain(2, true);
			spread();
		}
		if (wasActive != isActive) {
			nc.block.accelerator.BlockElectromagnetSupercooler.updateBlockState(isActive, worldObj, xCoord, yCoord, zCoord);
		}
		dirtyState = NCDirty.update(this, dirtyState, tank.getFluidAmount(), fluidId());
	}

	private long fluidId() {
		FluidStack stored = tank.getFluid();
		return stored == null || stored.getFluid() == null ? -1L : stored.getFluid().getID();
	}

	private void markTankDirty() {
		markDirty();
	}

	private void spread() {
		if (tank.getFluidAmount() <= 1) return;
		for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
			TileEntity tile = worldObj.getTileEntity(xCoord + side.offsetX, yCoord + side.offsetY, zCoord + side.offsetZ);
			if (!(tile instanceof TileElectromagnetSupercooler)) continue;
			TileElectromagnetSupercooler other = (TileElectromagnetSupercooler) tile;
			int diff = tank.getFluidAmount() - other.tank.getFluidAmount();
			if (diff <= 1) continue;
			FluidStack half = tank.drain(diff / 2, false);
			if (half == null) continue;
			int accepted = other.tank.fill(half, true);
			if (accepted > 0 && tank.drain(accepted, true) != null) {
				markTankDirty();
				other.markTankDirty();
			}
		}
	}

	@Override
	public int fill(ForgeDirection from, FluidStack resource, boolean doFill) {
		if (resource == null || resource.getFluid() == null || !canFill(from, resource.getFluid())) return 0;
		int accepted = tank.fill(resource, doFill);
		if (doFill && accepted > 0) markTankDirty();
		return accepted;
	}

	@Override
	public FluidStack drain(ForgeDirection from, FluidStack resource, boolean doDrain) {
		if (resource == null || resource.getFluid() == null || resource.amount <= 0
				|| tank.getFluid() == null || !tank.getFluid().isFluidEqual(resource)) return null;
		FluidStack drained = tank.drain(resource.amount, doDrain);
		if (doDrain && drained != null) markTankDirty();
		return drained;
	}

	@Override
	public FluidStack drain(ForgeDirection from, int maxDrain, boolean doDrain) {
		FluidStack drained = tank.drain(maxDrain, doDrain);
		if (doDrain && drained != null) markTankDirty();
		return drained;
	}

	@Override
	public boolean canFill(ForgeDirection from, Fluid fluid) {
		return fluid != null;
	}

	@Override
	public boolean canDrain(ForgeDirection from, Fluid fluid) {
		FluidStack stored = tank.getFluid();
		return fluid != null && stored != null && stored.getFluid() == fluid;
	}

	@Override
	public FluidTankInfo[] getTankInfo(ForgeDirection from) {
		return new FluidTankInfo[] { tank.getInfo() };
	}

	@Override
	public void readFromNBT(NBTTagCompound nbt) {
		super.readFromNBT(nbt);
		tick = nbt.getInteger("tick");
		isActive = nbt.getBoolean("isActive");
		tank.readFromNBT(nbt.getCompoundTag("tank"));
	}

	@Override
	public void writeToNBT(NBTTagCompound nbt) {
		super.writeToNBT(nbt);
		nbt.setInteger("tick", tick);
		nbt.setBoolean("isActive", isActive);
		NBTTagCompound tankTag = new NBTTagCompound();
		tank.writeToNBT(tankTag);
		nbt.setTag("tank", tankTag);
	}
}
