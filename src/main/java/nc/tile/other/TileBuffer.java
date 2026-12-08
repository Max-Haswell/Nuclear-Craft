package nc.tile.other;

import nc.util.NCDirty;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidHandler;

import cofh.api.energy.EnergyStorage;
import cofh.api.energy.IEnergyHandler;

/**
 * Буфер из NuclearCraft 2.19d — промежуточное звено между машинами.
 *
 * В 2.19d буфер принимает и отдаёт предметы, жидкость и RF, а также умеет
 * стоять в обшивке реактора: соседние машины и активные охладители получают
 * из него всё, что нужно. Механика перенесена без изменений, но на локальные
 * 1.7.10-интерфейсы: {@link IInventory} для предметов, {@link IFluidHandler}
 * для жидкости и {@link IEnergyHandler} из CoFH API для энергии.
 *
 * Своего интерфейса у блока нет: он нужен как звено автоматизации, поэтому
 * предметы, жидкость и энергия видны трубам, воронкам и кабелям, а не игроку.
 */
public class TileBuffer extends TileEntity implements IInventory, IFluidHandler, IEnergyHandler {

	/** Ёмкость бака в мВ. */
	public static final int FLUID_CAPACITY = 16000;
	/** Ёмкость внутреннего энергобуфера в RF. */
	public static final int ENERGY_CAPACITY = 32000;
	/** Сколько тиков между раздачами соседям. */
	public static final int PUSH_PERIOD = 10;

	public ItemStack[] slots = new ItemStack[1];
	public FluidTank tank = new FluidTank(FLUID_CAPACITY);
	public EnergyStorage energyStorage = new EnergyStorage(ENERGY_CAPACITY, ENERGY_CAPACITY);

	private int pushCount;
	private long[] dirtyState;

	public TileBuffer() {
		super();
	}

	// Раздача соседям

	public void updateEntity() {
		if (worldObj == null || worldObj.isRemote) return;
		pushCount++;
		if (pushCount >= PUSH_PERIOD) {
			pushCount = 0;
			pushStacks();
			pushFluid();
			pushEnergy();
		}
		dirtyState = NCDirty.update(this, dirtyState, tank.getFluidAmount(), energyStorage.getEnergyStored());
	}

	private void pushStacks() {
		if (slots[0] == null) return;
		for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
			TileEntity tile = neighbour(side);
			if (!(tile instanceof IInventory)) continue;
			IInventory inventory = (IInventory) tile;
			for (int i = 0; i < inventory.getSizeInventory() && slots[0] != null; i++) {
				ItemStack inSlot = inventory.getStackInSlot(i);
				ItemStack buffer = slots[0];
				if (inSlot == null) {
					inventory.setInventorySlotContents(i, buffer.copy());
					slots[0] = null;
					inventory.markDirty();
					return;
				}
				if (inSlot.isItemEqual(buffer) && inSlot.getMaxStackSize() > 1) {
					int limit = Math.min(inSlot.getMaxStackSize(), inventory.getInventoryStackLimit());
					int space = limit - inSlot.stackSize;
					if (space <= 0) continue;
					int move = Math.min(space, buffer.stackSize);
					inSlot.stackSize += move;
					buffer.stackSize -= move;
					inventory.markDirty();
					if (buffer.stackSize <= 0) {
						slots[0] = null;
						return;
					}
				}
			}
		}
	}

	private void pushFluid() {
		if (tank.getFluidAmount() <= 0) return;
		for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
			TileEntity tile = neighbour(side);
			if (!(tile instanceof IFluidHandler)) continue;
			FluidStack offer = tank.drain(tank.getFluidAmount(), false);
			if (offer == null || offer.amount <= 0) return;
			int accepted = ((IFluidHandler) tile).fill(side.getOpposite(), offer, true);
			if (accepted > 0) tank.drain(accepted, true);
		}
	}

	private void pushEnergy() {
		if (energyStorage.getEnergyStored() <= 0) return;
		for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
			TileEntity tile = neighbour(side);
			if (!(tile instanceof IEnergyHandler)) continue;
			IEnergyHandler handler = (IEnergyHandler) tile;
			if (!handler.canConnectEnergy(side.getOpposite())) continue;
			int accepted = handler.receiveEnergy(side.getOpposite(), energyStorage.getEnergyStored(), false);
			if (accepted > 0) energyStorage.extractEnergy(accepted, false);
			if (energyStorage.getEnergyStored() <= 0) return;
		}
	}

	private TileEntity neighbour(ForgeDirection side) {
		return worldObj.getTileEntity(xCoord + side.offsetX, yCoord + side.offsetY, zCoord + side.offsetZ);
	}

	// IInventory

	public int getSizeInventory() {
		return slots.length;
	}

	public ItemStack getStackInSlot(int slot) {
		return slots[slot];
	}

	public ItemStack decrStackSize(int slot, int count) {
		ItemStack stack = slots[slot];
		if (stack == null) return null;
		if (stack.stackSize <= count) {
			slots[slot] = null;
			return stack;
		}
		ItemStack split = stack.splitStack(count);
		if (stack.stackSize <= 0) slots[slot] = null;
		return split;
	}

	public ItemStack getStackInSlotOnClosing(int slot) {
		ItemStack stack = slots[slot];
		slots[slot] = null;
		return stack;
	}

	public void setInventorySlotContents(int slot, ItemStack stack) {
		slots[slot] = stack;
	}

	public String getInventoryName() {
		return "buffer";
	}

	public boolean hasCustomInventoryName() {
		return false;
	}

	public int getInventoryStackLimit() {
		return 64;
	}

	public boolean isUseableByPlayer(net.minecraft.entity.player.EntityPlayer player) {
		return worldObj.getTileEntity(xCoord, yCoord, zCoord) == this
			&& player.getDistanceSq(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D) <= 64.0D;
	}

	public void openInventory() {}

	public void closeInventory() {}

	public boolean isItemValidForSlot(int slot, ItemStack stack) {
		return true;
	}

	// IFluidHandler

	public int fill(ForgeDirection from, FluidStack resource, boolean doFill) {
		return tank.fill(resource, doFill);
	}

	public FluidStack drain(ForgeDirection from, FluidStack resource, boolean doDrain) {
		if (resource == null || !resource.isFluidEqual(tank.getFluid())) return null;
		return tank.drain(resource.amount, doDrain);
	}

	public FluidStack drain(ForgeDirection from, int maxDrain, boolean doDrain) {
		return tank.drain(maxDrain, doDrain);
	}

	public boolean canFill(ForgeDirection from, Fluid fluid) {
		return true;
	}

	public boolean canDrain(ForgeDirection from, Fluid fluid) {
		return true;
	}

	public FluidTankInfo[] getTankInfo(ForgeDirection from) {
		return new FluidTankInfo[] { tank.getInfo() };
	}

	// IEnergyHandler

	public boolean canConnectEnergy(ForgeDirection from) {
		return true;
	}

	public int receiveEnergy(ForgeDirection from, int maxReceive, boolean simulate) {
		return energyStorage.receiveEnergy(maxReceive, simulate);
	}

	public int extractEnergy(ForgeDirection from, int maxExtract, boolean simulate) {
		return energyStorage.extractEnergy(maxExtract, simulate);
	}

	public int getEnergyStored(ForgeDirection from) {
		return energyStorage.getEnergyStored();
	}

	public int getMaxEnergyStored(ForgeDirection from) {
		return energyStorage.getMaxEnergyStored();
	}

	// NBT

	public void readFromNBT(NBTTagCompound nbt) {
		super.readFromNBT(nbt);
		pushCount = nbt.getInteger("pushCount");
		tank.readFromNBT(nbt.getCompoundTag("tank"));
		energyStorage.readFromNBT(nbt);
		if (nbt.hasKey("bufferStack")) {
			slots[0] = ItemStack.loadItemStackFromNBT(nbt.getCompoundTag("bufferStack"));
		}
	}

	public void writeToNBT(NBTTagCompound nbt) {
		super.writeToNBT(nbt);
		nbt.setInteger("pushCount", pushCount);
		NBTTagCompound tankTag = new NBTTagCompound();
		tank.writeToNBT(tankTag);
		nbt.setTag("tank", tankTag);
		energyStorage.writeToNBT(nbt);
		if (slots[0] != null) {
			NBTTagCompound stackTag = new NBTTagCompound();
			slots[0].writeToNBT(stackTag);
			nbt.setTag("bufferStack", stackTag);
		}
	}
}
