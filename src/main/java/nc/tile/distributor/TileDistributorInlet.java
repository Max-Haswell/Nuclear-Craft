package nc.tile.distributor;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidHandler;
import cofh.api.energy.IEnergyHandler;

/**
 * Input port for a distributor network. It accepts items, fluids and RF; the
 * connected outlet parts expose and route the stored contents back out.
 */
public class TileDistributorInlet extends TileDistributorPart implements ISidedInventory, IFluidHandler, IEnergyHandler {

	private ItemStack storedItem;
	private FluidStack storedFluid;
	private int storedEnergy;

	ItemStack getStoredItem() {
		return storedItem;
	}

	FluidStack getStoredFluid() {
		return storedFluid;
	}

	int getStoredEnergy() {
		return storedEnergy;
	}

	void setStoredItem(ItemStack stack) {
		storedItem = stack;
	}

	void setStoredFluid(FluidStack fluid) {
		storedFluid = fluid;
	}

	void setStoredEnergy(int energy) {
		storedEnergy = Math.max(0, energy);
	}

	// Inventory: one shared logical slot, with writes accepted at this inlet.

	@Override
	public int getSizeInventory() {
		return 1;
	}

	@Override
	public ItemStack getStackInSlot(int slot) {
		return slot == 0 ? storedItem : null;
	}

	@Override
	public ItemStack decrStackSize(int slot, int amount) {
		return null;
	}

	@Override
	public ItemStack getStackInSlotOnClosing(int slot) {
		return null;
	}

	@Override
	public void setInventorySlotContents(int slot, ItemStack stack) {
		if (slot != 0) return;
		if (stack == null || stack.stackSize <= 0) {
			if (storedItem != null) {
				storedItem = null;
				markDirty();
			}
			return;
		}
		if (!isItemValidForSlot(slot, stack)) return;

		ItemStack copy = stack.copy();
		int limit = getInventoryStackLimit();
		if (copy.stackSize > limit) copy.stackSize = limit;
		storedItem = copy.stackSize > 0 ? copy : null;
		markDirty();
	}

	@Override
	public String getInventoryName() {
		return "distributor_inlet";
	}

	@Override
	public boolean hasCustomInventoryName() {
		return false;
	}

	@Override
	public int getInventoryStackLimit() {
		return getInletCapacityShare(BASE_ITEM_CAPACITY);
	}

	@Override
	public boolean isUseableByPlayer(EntityPlayer player) {
		return false;
	}

	@Override
	public void openInventory() {}

	@Override
	public void closeInventory() {}

	@Override
	public boolean isItemValidForSlot(int slot, ItemStack stack) {
		if (slot != 0 || stack == null || stack.stackSize <= 0) return false;
		for (TileDistributorInlet inlet : getNetworkInlets()) {
			if (inlet.storedItem != null && !stacksMatch(inlet.storedItem, stack)) return false;
		}
		return true;
	}

	@Override
	public int[] getAccessibleSlotsFromSide(int side) {
		return new int[] {0};
	}

	@Override
	public boolean canInsertItem(int slot, ItemStack stack, int side) {
		return isItemValidForSlot(slot, stack);
	}

	@Override
	public boolean canExtractItem(int slot, ItemStack stack, int side) {
		return false;
	}

	// Fluids: network-wide contents are visible, but only an inlet can fill.

	private FluidStack getNetworkFluidStack() {
		FluidStack selected = null;
		long amount = 0L;
		for (TileDistributorInlet inlet : getNetworkInlets()) {
			FluidStack fluid = inlet.storedFluid;
			if (fluid == null || fluid.amount <= 0) continue;
			if (selected == null) selected = fluid;
			if (selected.isFluidEqual(fluid)) amount += fluid.amount;
		}
		if (selected == null) return null;
		FluidStack result = selected.copy();
		result.amount = clampToInt(amount);
		return result;
	}

	private boolean acceptsFluid(FluidStack fluid) {
		if (fluid == null || fluid.amount <= 0) return false;
		for (TileDistributorInlet inlet : getNetworkInlets()) {
			if (inlet.storedFluid != null && !inlet.storedFluid.isFluidEqual(fluid)) return false;
		}
		return true;
	}

	@Override
	public int fill(ForgeDirection from, FluidStack resource, boolean doFill) {
		if (!acceptsFluid(resource)) return 0;
		int capacity = getInletCapacityShare(BASE_FLUID_CAPACITY);
		int current = storedFluid == null ? 0 : storedFluid.amount;
		int accepted = Math.min(resource.amount, Math.max(0, capacity - current));
		if (doFill && accepted > 0) {
			if (storedFluid == null) {
				storedFluid = resource.copy();
				storedFluid.amount = accepted;
			} else {
				storedFluid.amount += accepted;
			}
			markDirty();
		}
		return accepted;
	}

	@Override
	public FluidStack drain(ForgeDirection from, FluidStack resource, boolean doDrain) {
		return null;
	}

	@Override
	public FluidStack drain(ForgeDirection from, int maxDrain, boolean doDrain) {
		return null;
	}

	@Override
	public boolean canFill(ForgeDirection from, Fluid fluid) {
		if (fluid == null) return false;
		for (TileDistributorInlet inlet : getNetworkInlets()) {
			if (inlet.storedFluid != null && inlet.storedFluid.getFluid() != fluid) return false;
		}
		return storedFluid == null || storedFluid.getFluid() == fluid;
	}

	@Override
	public boolean canDrain(ForgeDirection from, Fluid fluid) {
		return false;
	}

	@Override
	public FluidTankInfo[] getTankInfo(ForgeDirection from) {
		FluidStack fluid = getNetworkFluidStack();
		return new FluidTankInfo[] {new FluidTankInfo(fluid, getNetworkCapacity(BASE_FLUID_CAPACITY))};
	}

	// RF: accept locally, while exposing the total network charge to readers.

	@Override
	public boolean canConnectEnergy(ForgeDirection from) {
		return true;
	}

	@Override
	public int receiveEnergy(ForgeDirection from, int maxReceive, boolean simulate) {
		if (maxReceive <= 0) return 0;
		int capacity = getInletCapacityShare(BASE_ENERGY_CAPACITY);
		int received = Math.min(maxReceive, Math.max(0, capacity - storedEnergy));
		if (!simulate && received > 0) {
			storedEnergy += received;
			markDirty();
		}
		return received;
	}

	@Override
	public int extractEnergy(ForgeDirection from, int maxExtract, boolean simulate) {
		return 0;
	}

	@Override
	public int getEnergyStored(ForgeDirection from) {
		long total = 0L;
		for (TileDistributorInlet inlet : getNetworkInlets()) total += inlet.storedEnergy;
		return clampToInt(total);
	}

	@Override
	public int getMaxEnergyStored(ForgeDirection from) {
		return getNetworkCapacity(BASE_ENERGY_CAPACITY);
	}

	// NBT: each inlet persists its own slice of the shared logical storage.

	@Override
	public void readFromNBT(NBTTagCompound nbt) {
		super.readFromNBT(nbt);
		storedEnergy = Math.max(0, nbt.getInteger("distributorEnergy"));
		if (nbt.hasKey("distributorItem")) {
			storedItem = ItemStack.loadItemStackFromNBT(nbt.getCompoundTag("distributorItem"));
			if (storedItem != null && storedItem.stackSize <= 0) storedItem = null;
		}
		if (nbt.hasKey("distributorFluid")) {
			storedFluid = FluidStack.loadFluidStackFromNBT(nbt.getCompoundTag("distributorFluid"));
			if (storedFluid != null && storedFluid.amount <= 0) storedFluid = null;
		}
	}

	@Override
	public void writeToNBT(NBTTagCompound nbt) {
		super.writeToNBT(nbt);
		nbt.setInteger("distributorEnergy", storedEnergy);
		if (storedItem != null && storedItem.stackSize > 0) {
			nbt.setTag("distributorItem", storedItem.writeToNBT(new NBTTagCompound()));
		}
		if (storedFluid != null && storedFluid.amount > 0) {
			nbt.setTag("distributorFluid", storedFluid.writeToNBT(new NBTTagCompound()));
		}
	}
}
