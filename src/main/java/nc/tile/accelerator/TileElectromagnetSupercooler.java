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
			if (accepted > 0) tank.drain(accepted, true);
		}
	}

	@Override
	public int fill(ForgeDirection from, FluidStack resource, boolean doFill) {
		return tank.fill(resource, doFill);
	}

	@Override
	public FluidStack drain(ForgeDirection from, FluidStack resource, boolean doDrain) {
		if (resource == null || !resource.isFluidEqual(tank.getFluid())) return null;
		return tank.drain(resource.amount, doDrain);
	}

	@Override
	public FluidStack drain(ForgeDirection from, int maxDrain, boolean doDrain) {
		return tank.drain(maxDrain, doDrain);
	}

	@Override
	public boolean canFill(ForgeDirection from, Fluid fluid) {
		return true;
	}

	@Override
	public boolean canDrain(ForgeDirection from, Fluid fluid) {
		return true;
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
