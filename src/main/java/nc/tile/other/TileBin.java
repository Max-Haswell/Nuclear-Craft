package nc.tile.other;

import net.minecraft.entity.player.EntityPlayer;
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
 * Универсальная мусорка из NuclearCraft 2.19d.
 *
 * Поглощает всё, что в неё подают: предметы (один «бесконечный» слот),
 * жидкость (бездонный бак) и энергию (бесконечная ёмкость). В 2.19d это
 * отдельный {@code TileBin} с заглушками-хранилищами; в 1.7.10 те же роли
 * играют методы {@link IInventory}, {@link IFluidHandler} и
 * {@link IEnergyHandler}, которые просто не сохраняют ничего.
 */
public class TileBin extends TileEntity implements IInventory, IFluidHandler, IEnergyHandler {

	/** Заглушка-«хранилище» предметов: всегда пусто, принять можно всё. */
	private final ItemStack[] slots = new ItemStack[1];

	public TileBin() {
		super();
	}

	// IInventory: всё проглатывается

	public int getSizeInventory() {
		return 1;
	}

	public ItemStack getStackInSlot(int slot) {
		return null;
	}

	public ItemStack decrStackSize(int slot, int count) {
		return null;
	}

	public ItemStack getStackInSlotOnClosing(int slot) {
		return null;
	}

	public void setInventorySlotContents(int slot, ItemStack stack) {
		// предмет уничтожен
	}

	public String getInventoryName() {
		return "bin";
	}

	public boolean hasCustomInventoryName() {
		return false;
	}

	public int getInventoryStackLimit() {
		return 64;
	}

	public boolean isUseableByPlayer(EntityPlayer player) {
		return worldObj.getTileEntity(xCoord, yCoord, zCoord) == this
			&& player.getDistanceSq(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D) <= 64.0D;
	}

	public void openInventory() {}

	public void closeInventory() {}

	public boolean isItemValidForSlot(int slot, ItemStack stack) {
		return true;
	}

	// IFluidHandler: всё выливается в никуда

	public int fill(ForgeDirection from, FluidStack resource, boolean doFill) {
		return resource == null ? 0 : resource.amount;
	}

	public FluidStack drain(ForgeDirection from, FluidStack resource, boolean doDrain) {
		return null;
	}

	public FluidStack drain(ForgeDirection from, int maxDrain, boolean doDrain) {
		return null;
	}

	public boolean canFill(ForgeDirection from, Fluid fluid) {
		return true;
	}

	public boolean canDrain(ForgeDirection from, Fluid fluid) {
		return false;
	}

	public FluidTankInfo[] getTankInfo(ForgeDirection from) {
		return new FluidTankInfo[0];
	}

	// IEnergyHandler: энергия рассеивается

	public boolean canConnectEnergy(ForgeDirection from) {
		return true;
	}

	public int receiveEnergy(ForgeDirection from, int maxReceive, boolean simulate) {
		return maxReceive;
	}

	public int extractEnergy(ForgeDirection from, int maxExtract, boolean simulate) {
		return 0;
	}

	public int getEnergyStored(ForgeDirection from) {
		return 0;
	}

	public int getMaxEnergyStored(ForgeDirection from) {
		// Не Integer.MAX_VALUE: соседи делят на это значение, получая 0 и
		// бесконечно доливая энергию.
		return 1000000;
	}
}
