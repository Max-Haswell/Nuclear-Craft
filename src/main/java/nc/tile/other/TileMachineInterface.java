package nc.tile.other;

import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidHandler;

import cofh.api.energy.IEnergyHandler;

/**
 * Интерфейс машины из NuclearCraft 2.19d — «удлинитель» для автоматизации.
 *
 * Сам блок ничего не хранит: все обращения к инвентарю, жидкости и энергии он
 * перенаправляет на соседнюю машину. В 2.19d для этого используется
 * {@code TileDummy} с поиском мастер-блока; здесь достаточно одного соседа,
 * потому что интерфейс в 1.7.10 ставят вплотную к машине (так же, как
 * описано в подсказке предмета).
 */
public class TileMachineInterface extends TileEntity implements IInventory, IFluidHandler, IEnergyHandler {

	/** Машина, к которой подключён интерфейс, или null. */
	private TileEntity target() {
		for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
			TileEntity tile = worldObj.getTileEntity(xCoord + side.offsetX, yCoord + side.offsetY, zCoord + side.offsetZ);
			if (tile instanceof IInventory || tile instanceof IFluidHandler || tile instanceof IEnergyHandler) {
				return tile;
			}
		}
		return null;
	}

	private IInventory targetInventory() {
		TileEntity tile = target();
		return tile instanceof IInventory ? (IInventory) tile : null;
	}

	// IInventory — переадресация

	public int getSizeInventory() {
		IInventory inventory = targetInventory();
		return inventory == null ? 0 : inventory.getSizeInventory();
	}

	public ItemStack getStackInSlot(int slot) {
		IInventory inventory = targetInventory();
		return inventory == null ? null : inventory.getStackInSlot(slot);
	}

	public ItemStack decrStackSize(int slot, int count) {
		IInventory inventory = targetInventory();
		return inventory == null ? null : inventory.decrStackSize(slot, count);
	}

	public ItemStack getStackInSlotOnClosing(int slot) {
		IInventory inventory = targetInventory();
		return inventory == null ? null : inventory.getStackInSlotOnClosing(slot);
	}

	public void setInventorySlotContents(int slot, ItemStack stack) {
		IInventory inventory = targetInventory();
		if (inventory != null) inventory.setInventorySlotContents(slot, stack);
	}

	public String getInventoryName() {
		IInventory inventory = targetInventory();
		return inventory == null ? "machineInterface" : inventory.getInventoryName();
	}

	public boolean hasCustomInventoryName() {
		return false;
	}

	public int getInventoryStackLimit() {
		IInventory inventory = targetInventory();
		return inventory == null ? 64 : inventory.getInventoryStackLimit();
	}

	public boolean isUseableByPlayer(net.minecraft.entity.player.EntityPlayer player) {
		return false;
	}

	public void openInventory() {}

	public void closeInventory() {}

	public boolean isItemValidForSlot(int slot, ItemStack stack) {
		IInventory inventory = targetInventory();
		return inventory != null && inventory.isItemValidForSlot(slot, stack);
	}

	// IFluidHandler — переадресация

	public int fill(ForgeDirection from, FluidStack resource, boolean doFill) {
		TileEntity tile = target();
		if (!(tile instanceof IFluidHandler)) return 0;
		return ((IFluidHandler) tile).fill(from.getOpposite(), resource, doFill);
	}

	public FluidStack drain(ForgeDirection from, FluidStack resource, boolean doDrain) {
		TileEntity tile = target();
		if (!(tile instanceof IFluidHandler)) return null;
		return ((IFluidHandler) tile).drain(from.getOpposite(), resource, doDrain);
	}

	public FluidStack drain(ForgeDirection from, int maxDrain, boolean doDrain) {
		TileEntity tile = target();
		if (!(tile instanceof IFluidHandler)) return null;
		return ((IFluidHandler) tile).drain(from.getOpposite(), maxDrain, doDrain);
	}

	public boolean canFill(ForgeDirection from, Fluid fluid) {
		TileEntity tile = target();
		return tile instanceof IFluidHandler && ((IFluidHandler) tile).canFill(from.getOpposite(), fluid);
	}

	public boolean canDrain(ForgeDirection from, Fluid fluid) {
		TileEntity tile = target();
		return tile instanceof IFluidHandler && ((IFluidHandler) tile).canDrain(from.getOpposite(), fluid);
	}

	public FluidTankInfo[] getTankInfo(ForgeDirection from) {
		TileEntity tile = target();
		if (!(tile instanceof IFluidHandler)) return new FluidTankInfo[0];
		return ((IFluidHandler) tile).getTankInfo(from.getOpposite());
	}

	// IEnergyHandler — переадресация

	public boolean canConnectEnergy(ForgeDirection from) {
		TileEntity tile = target();
		return tile instanceof IEnergyHandler && ((IEnergyHandler) tile).canConnectEnergy(from.getOpposite());
	}

	public int receiveEnergy(ForgeDirection from, int maxReceive, boolean simulate) {
		TileEntity tile = target();
		if (!(tile instanceof IEnergyHandler)) return 0;
		return ((IEnergyHandler) tile).receiveEnergy(from.getOpposite(), maxReceive, simulate);
	}

	public int extractEnergy(ForgeDirection from, int maxExtract, boolean simulate) {
		TileEntity tile = target();
		if (!(tile instanceof IEnergyHandler)) return 0;
		return ((IEnergyHandler) tile).extractEnergy(from.getOpposite(), maxExtract, simulate);
	}

	public int getEnergyStored(ForgeDirection from) {
		TileEntity tile = target();
		if (!(tile instanceof IEnergyHandler)) return 0;
		return ((IEnergyHandler) tile).getEnergyStored(from.getOpposite());
	}

	public int getMaxEnergyStored(ForgeDirection from) {
		TileEntity tile = target();
		if (!(tile instanceof IEnergyHandler)) return 0;
		return ((IEnergyHandler) tile).getMaxEnergyStored(from.getOpposite());
	}
}
