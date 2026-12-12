package nc.tile.distributor;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidHandler;
import cofh.api.energy.IEnergyHandler;
import nc.tile.other.TileBin;
import nc.tile.other.TileBuffer;
import nc.tile.other.TileMachineInterface;

/**
 * Output port for a connected distributor network. One deterministic outlet
 * runs each network transfer cycle; all outlet blocks expose the same pooled
 * contents to adjacent inventories, fluid handlers and RF machines.
 */
public class TileDistributorOutlet extends TileDistributorPart implements ISidedInventory, IFluidHandler, IEnergyHandler {

	private int energyOutputOffset;
	private int itemOutputOffset;
	private int fluidOutputOffset;

	@Override
	public void updateEntity() {
		if (worldObj == null || worldObj.isRemote || (worldObj.getTotalWorldTime() & 3L) != 0L) return;

		List<TileDistributorPart> parts = getNetworkParts();
		List<TileDistributorOutlet> outlets = getNetworkOutlets(parts);
		if (outlets.isEmpty() || outlets.get(0) != this) return;

		List<TileDistributorInlet> inlets = getNetworkInlets(parts);
		if (inlets.isEmpty()) return;

		distributeEnergy(inlets, outlets);
		distributeItems(inlets, outlets);
		distributeFluids(inlets, outlets);
	}

	private static List<TileDistributorInlet> getNetworkInlets(List<TileDistributorPart> parts) {
		List<TileDistributorInlet> inlets = new ArrayList<TileDistributorInlet>();
		for (TileDistributorPart part : parts) {
			if (part instanceof TileDistributorInlet) inlets.add((TileDistributorInlet) part);
		}
		return inlets;
	}

	private static List<TileDistributorOutlet> getNetworkOutlets(List<TileDistributorPart> parts) {
		List<TileDistributorOutlet> outlets = new ArrayList<TileDistributorOutlet>();
		for (TileDistributorPart part : parts) {
			if (part instanceof TileDistributorOutlet) outlets.add((TileDistributorOutlet) part);
		}
		return outlets;
	}

	private boolean isPushTarget(TileEntity tile) {
		return tile != null && !(tile instanceof TileDistributorPart)
			&& !(tile instanceof TileBuffer) && !(tile instanceof TileBin)
			&& !(tile instanceof TileMachineInterface);
	}

	// ------------------------- energy distribution -------------------------

	private void distributeEnergy(List<TileDistributorInlet> inlets, List<TileDistributorOutlet> outlets) {
		int stored = getEnergyTotal(inlets);
		if (stored <= 0) return;

		List<EnergyTarget> targets = new ArrayList<EnergyTarget>();
		long capacitySum = 0L;
		for (TileDistributorOutlet outlet : outlets) {
			for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
				TileEntity tile = neighbour(outlet, side);
				if (!isPushTarget(tile) || !(tile instanceof IEnergyHandler)) continue;
				IEnergyHandler handler = (IEnergyHandler) tile;
				ForgeDirection targetSide = side.getOpposite();
				if (!handler.canConnectEnergy(targetSide)) continue;
				int capacity = Math.max(0, handler.receiveEnergy(targetSide, stored, true));
				if (capacity > 0) {
					targets.add(new EnergyTarget(handler, targetSide));
					capacitySum += capacity;
				}
			}
		}
		if (targets.isEmpty()) return;

		int distributable = (int) Math.min((long) stored, capacitySum);
		int[] capacities = new int[targets.size()];
		for (int i = 0; i < targets.size(); i++) {
			EnergyTarget target = targets.get(i);
			capacities[i] = Math.max(0, target.handler.receiveEnergy(target.side, stored, true));
		}
		int[] allocations = getAllocations(distributable, capacities, energyOutputOffset);
		for (int i = 0; i < targets.size(); i++) {
			int toSend = Math.min(allocations[i], getEnergyTotal(inlets));
			if (toSend <= 0) continue;
			EnergyTarget target = targets.get(i);
			int sent = Math.min(toSend, Math.max(0, target.handler.receiveEnergy(target.side, toSend, false)));
			if (sent > 0) drainEnergy(inlets, sent);
		}
		energyOutputOffset = (energyOutputOffset + 1) % targets.size();
	}

	private static int getEnergyTotal(List<TileDistributorInlet> inlets) {
		long total = 0L;
		for (TileDistributorInlet inlet : inlets) total += inlet.getStoredEnergy();
		return clampToInt(total);
	}

	private static void drainEnergy(List<TileDistributorInlet> inlets, int amount) {
		int remaining = amount;
		for (TileDistributorInlet inlet : inlets) {
			int stored = inlet.getStoredEnergy();
			int drained = Math.min(stored, remaining);
			if (drained <= 0) continue;
			inlet.setStoredEnergy(stored - drained);
			inlet.markDirty();
			remaining -= drained;
			if (remaining <= 0) return;
		}
	}

	// -------------------------- item distribution --------------------------

	private void distributeItems(List<TileDistributorInlet> inlets, List<TileDistributorOutlet> outlets) {
		List<ItemStack> types = new ArrayList<ItemStack>();
		for (TileDistributorInlet inlet : inlets) {
			ItemStack stack = inlet.getStoredItem();
			if (stack == null || stack.stackSize <= 0) continue;
			boolean seen = false;
			for (ItemStack type : types) {
				if (stacksMatch(type, stack)) {
					seen = true;
					break;
				}
			}
			if (!seen) types.add(stack);
		}

		for (ItemStack type : types) {
			int stored = getItemTotal(inlets, type);
			if (stored <= 0) continue;
			List<InventoryTarget> targets = new ArrayList<InventoryTarget>();
			long capacitySum = 0L;
			for (TileDistributorOutlet outlet : outlets) {
				for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
					TileEntity tile = neighbour(outlet, side);
					if (!isPushTarget(tile) || !(tile instanceof IInventory)) continue;
					IInventory inventory = (IInventory) tile;
					int targetSide = side.getOpposite().ordinal();
					int capacity = getItemCapacity(inventory, type, targetSide);
					if (capacity > 0) {
						targets.add(new InventoryTarget(inventory, targetSide));
						capacitySum += capacity;
					}
				}
			}
			if (targets.isEmpty()) continue;

			int distributable = (int) Math.min((long) stored, capacitySum);
			int[] capacities = new int[targets.size()];
			for (int i = 0; i < targets.size(); i++) {
				InventoryTarget target = targets.get(i);
				capacities[i] = getItemCapacity(target.inventory, type, target.side);
			}
			int[] allocations = getAllocations(distributable, capacities, itemOutputOffset);
			for (int i = 0; i < targets.size(); i++) {
				int toSend = Math.min(allocations[i], getItemTotal(inlets, type));
				if (toSend <= 0) continue;
				InventoryTarget target = targets.get(i);
				int sent = insertItems(target.inventory, target.side, type, toSend);
				if (sent > 0) removeItems(inlets, type, sent);
			}
			itemOutputOffset = (itemOutputOffset + 1) % targets.size();
		}
	}

	private static int getItemTotal(List<TileDistributorInlet> inlets, ItemStack type) {
		long total = 0L;
		for (TileDistributorInlet inlet : inlets) {
			ItemStack stack = inlet.getStoredItem();
			if (stacksMatch(type, stack)) total += stack.stackSize;
		}
		return clampToInt(total);
	}

	private static void removeItems(List<TileDistributorInlet> inlets, ItemStack type, int amount) {
		int remaining = amount;
		for (TileDistributorInlet inlet : inlets) {
			ItemStack stack = inlet.getStoredItem();
			if (!stacksMatch(type, stack)) continue;
			int removed = Math.min(remaining, stack.stackSize);
			stack.stackSize -= removed;
			if (stack.stackSize <= 0) inlet.setStoredItem(null);
			inlet.markDirty();
			remaining -= removed;
			if (remaining <= 0) return;
		}
	}

	private static int getItemCapacity(IInventory inventory, ItemStack offered, int side) {
		long capacity = 0L;
		int[] slots = inventory instanceof ISidedInventory
			? ((ISidedInventory) inventory).getAccessibleSlotsFromSide(side)
			: allSlots(inventory.getSizeInventory());
		if (slots == null) return 0;
		for (int slot : slots) {
			if (slot < 0 || slot >= inventory.getSizeInventory()) continue;
			if (!inventory.isItemValidForSlot(slot, offered)) continue;
			if (inventory instanceof ISidedInventory
					&& !((ISidedInventory) inventory).canInsertItem(slot, offered, side)) continue;

			ItemStack existing = inventory.getStackInSlot(slot);
			int slotLimit = Math.min(offered.getMaxStackSize(), inventory.getInventoryStackLimit());
			if (existing == null || existing.stackSize <= 0) {
				capacity += Math.max(0, slotLimit);
			} else if (stacksMatch(existing, offered)) {
				capacity += Math.max(0, Math.min(existing.getMaxStackSize(), inventory.getInventoryStackLimit()) - existing.stackSize);
			}
		}
		return clampToInt(capacity);
	}

	private static int insertItems(IInventory inventory, int side, ItemStack offered, int amount) {
		int remaining = amount;
		int[] slots = inventory instanceof ISidedInventory
			? ((ISidedInventory) inventory).getAccessibleSlotsFromSide(side)
			: allSlots(inventory.getSizeInventory());
		if (slots == null) return 0;

		for (int slot : slots) {
			if (remaining <= 0) break;
			if (slot < 0 || slot >= inventory.getSizeInventory()) continue;
			if (!inventory.isItemValidForSlot(slot, offered)) continue;
			if (inventory instanceof ISidedInventory
					&& !((ISidedInventory) inventory).canInsertItem(slot, offered, side)) continue;

			ItemStack existing = inventory.getStackInSlot(slot);
			int slotLimit = Math.min(offered.getMaxStackSize(), inventory.getInventoryStackLimit());
			if (existing == null || existing.stackSize <= 0) {
				int moved = Math.min(remaining, Math.max(0, slotLimit));
				if (moved <= 0) continue;
				ItemStack inserted = offered.copy();
				inserted.stackSize = moved;
				inventory.setInventorySlotContents(slot, inserted);
				ItemStack accepted = inventory.getStackInSlot(slot);
				if (stacksMatch(accepted, offered)) {
					remaining -= Math.min(moved, Math.max(0, accepted.stackSize));
				}
			} else if (stacksMatch(existing, offered)) {
				int space = Math.max(0, Math.min(existing.getMaxStackSize(), inventory.getInventoryStackLimit()) - existing.stackSize);
				int moved = Math.min(remaining, space);
				if (moved <= 0) continue;
				int before = existing.stackSize;
				ItemStack updated = existing.copy();
				updated.stackSize += moved;
				inventory.setInventorySlotContents(slot, updated);
				ItemStack accepted = inventory.getStackInSlot(slot);
				if (stacksMatch(accepted, offered)) {
					int increase = Math.max(0, accepted.stackSize - before);
					remaining -= Math.min(moved, increase);
				}
			}
		}
		int inserted = amount - remaining;
		if (inserted > 0) inventory.markDirty();
		return inserted;
	}

	private static int[] allSlots(int size) {
		int[] slots = new int[Math.max(0, size)];
		for (int i = 0; i < slots.length; i++) slots[i] = i;
		return slots;
	}

	// ------------------------- fluid distribution --------------------------

	private void distributeFluids(List<TileDistributorInlet> inlets, List<TileDistributorOutlet> outlets) {
		List<FluidStack> types = new ArrayList<FluidStack>();
		for (TileDistributorInlet inlet : inlets) {
			FluidStack fluid = inlet.getStoredFluid();
			if (fluid == null || fluid.amount <= 0) continue;
			boolean seen = false;
			for (FluidStack type : types) {
				if (type.isFluidEqual(fluid)) {
					seen = true;
					break;
				}
			}
			if (!seen) types.add(fluid);
		}

		for (FluidStack type : types) {
			int stored = getFluidTotal(inlets, type);
			if (stored <= 0) continue;
			List<FluidTarget> targets = new ArrayList<FluidTarget>();
			long capacitySum = 0L;
			for (TileDistributorOutlet outlet : outlets) {
				for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
					TileEntity tile = neighbour(outlet, side);
					if (!isPushTarget(tile) || !(tile instanceof IFluidHandler)) continue;
					IFluidHandler handler = (IFluidHandler) tile;
					int capacity = Math.max(0, handler.fill(side.getOpposite(), copyFluid(type, stored), false));
					if (capacity > 0) {
						targets.add(new FluidTarget(handler, side.getOpposite()));
						capacitySum += capacity;
					}
				}
			}
			if (targets.isEmpty()) continue;

			int distributable = (int) Math.min((long) stored, capacitySum);
			int[] capacities = new int[targets.size()];
			for (int i = 0; i < targets.size(); i++) {
				FluidTarget target = targets.get(i);
				capacities[i] = Math.max(0, target.handler.fill(target.side, copyFluid(type, stored), false));
			}
			int[] allocations = getAllocations(distributable, capacities, fluidOutputOffset);
			for (int i = 0; i < targets.size(); i++) {
				int toSend = Math.min(allocations[i], getFluidTotal(inlets, type));
				if (toSend <= 0) continue;
				FluidTarget target = targets.get(i);
				int sent = Math.min(toSend, Math.max(0, target.handler.fill(target.side, copyFluid(type, toSend), true)));
				if (sent > 0) drainFluids(inlets, type, sent);
			}
			fluidOutputOffset = (fluidOutputOffset + 1) % targets.size();
		}
	}

	private static int getFluidTotal(List<TileDistributorInlet> inlets, FluidStack type) {
		long total = 0L;
		for (TileDistributorInlet inlet : inlets) {
			FluidStack fluid = inlet.getStoredFluid();
			if (fluid != null && fluid.isFluidEqual(type)) total += fluid.amount;
		}
		return clampToInt(total);
	}

	private static void drainFluids(List<TileDistributorInlet> inlets, FluidStack type, int amount) {
		int remaining = amount;
		for (TileDistributorInlet inlet : inlets) {
			FluidStack fluid = inlet.getStoredFluid();
			if (fluid == null || !fluid.isFluidEqual(type)) continue;
			int drained = Math.min(remaining, fluid.amount);
			fluid.amount -= drained;
			if (fluid.amount <= 0) inlet.setStoredFluid(null);
			inlet.markDirty();
			remaining -= drained;
			if (remaining <= 0) return;
		}
	}

	private static FluidStack copyFluid(FluidStack source, int amount) {
		FluidStack copy = source.copy();
		copy.amount = amount;
		return copy;
	}

	private TileEntity neighbour(TileDistributorOutlet outlet, ForgeDirection side) {
		int x = outlet.xCoord + side.offsetX;
		int y = outlet.yCoord + side.offsetY;
		int z = outlet.zCoord + side.offsetZ;
		return worldObj.blockExists(x, y, z) ? worldObj.getTileEntity(x, y, z) : null;
	}

	private static int[] getAllocations(int total, int[] capacities, int offset) {
		int[] allocations = new int[capacities.length];
		if (total <= 0 || capacities.length == 0) return allocations;

		List<Integer> active = new ArrayList<Integer>();
		for (int i = 0; i < capacities.length; i++) {
			if (capacities[i] > 0) active.add(i);
		}
		if (active.isEmpty()) return allocations;

		int activeOffset = offset % active.size();
		if (activeOffset < 0) activeOffset += active.size();
		if (activeOffset != 0) Collections.rotate(active, -activeOffset);

		int[] remainingCapacity = Arrays.copyOf(capacities, capacities.length);
		int remaining = total;
		while (remaining > 0 && !active.isEmpty()) {
			int share = remaining / active.size();
			if (share == 0) share = 1;
			boolean progressed = false;
			List<Integer> nextActive = new ArrayList<Integer>();
			for (int index : active) {
				if (remaining <= 0) break;
				int give = Math.min(share, Math.min(remaining, remainingCapacity[index]));
				if (give > 0) {
					allocations[index] += give;
					remainingCapacity[index] -= give;
					remaining -= give;
					progressed = true;
				}
				if (remainingCapacity[index] > 0) nextActive.add(index);
			}
			if (!progressed) break;
			active = nextActive;
		}
		return allocations;
	}

	// -------------------- output-facing inventory/API ----------------------

	private ItemStack getNetworkItemStack() {
		List<TileDistributorInlet> inlets = getNetworkInlets();
		for (TileDistributorInlet inlet : inlets) {
			ItemStack selected = inlet.getStoredItem();
			if (selected == null || selected.stackSize <= 0) continue;
			long count = 0L;
			for (TileDistributorInlet other : inlets) {
				ItemStack stack = other.getStoredItem();
				if (stacksMatch(selected, stack)) count += stack.stackSize;
			}
			ItemStack result = selected.copy();
			result.stackSize = clampToInt(count);
			return result;
		}
		return null;
	}

	private ItemStack takeItems(int amount) {
		ItemStack selected = getNetworkItemStack();
		if (selected == null || amount <= 0) return null;
		int requested = Math.min(amount, selected.stackSize);
		int remaining = requested;
		List<TileDistributorInlet> inlets = getNetworkInlets();
		for (TileDistributorInlet inlet : inlets) {
			ItemStack stack = inlet.getStoredItem();
			if (!stacksMatch(selected, stack)) continue;
			int removed = Math.min(remaining, stack.stackSize);
			stack.stackSize -= removed;
			if (stack.stackSize <= 0) inlet.setStoredItem(null);
			inlet.markDirty();
			remaining -= removed;
			if (remaining <= 0) break;
		}
		selected.stackSize = requested - remaining;
		return selected.stackSize > 0 ? selected : null;
	}

	@Override
	public int getSizeInventory() {
		return 1;
	}

	@Override
	public ItemStack getStackInSlot(int slot) {
		return slot == 0 ? getNetworkItemStack() : null;
	}

	@Override
	public ItemStack decrStackSize(int slot, int amount) {
		return slot == 0 ? takeItems(amount) : null;
	}

	@Override
	public ItemStack getStackInSlotOnClosing(int slot) {
		return slot == 0 ? takeItems(Integer.MAX_VALUE) : null;
	}

	@Override
	public void setInventorySlotContents(int slot, ItemStack stack) {}

	@Override
	public String getInventoryName() {
		return "distributor_outlet";
	}

	@Override
	public boolean hasCustomInventoryName() {
		return false;
	}

	@Override
	public int getInventoryStackLimit() {
		return getNetworkCapacity(BASE_ITEM_CAPACITY);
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
		return false;
	}

	@Override
	public int[] getAccessibleSlotsFromSide(int side) {
		return new int[] {0};
	}

	@Override
	public boolean canInsertItem(int slot, ItemStack stack, int side) {
		return false;
	}

	@Override
	public boolean canExtractItem(int slot, ItemStack stack, int side) {
		return slot == 0;
	}

	// Fluid outlet: read and drain the first stored fluid type; never fill.

	private FluidStack getNetworkFluidStack() {
		List<TileDistributorInlet> inlets = getNetworkInlets();
		for (TileDistributorInlet inlet : inlets) {
			FluidStack selected = inlet.getStoredFluid();
			if (selected == null || selected.amount <= 0) continue;
			long amount = 0L;
			for (TileDistributorInlet other : inlets) {
				FluidStack fluid = other.getStoredFluid();
				if (fluid != null && fluid.isFluidEqual(selected)) amount += fluid.amount;
			}
			FluidStack result = selected.copy();
			result.amount = clampToInt(amount);
			return result;
		}
		return null;
	}

	private FluidStack takeFluid(FluidStack requested, int maximum, boolean doDrain) {
		List<TileDistributorInlet> inlets = getNetworkInlets();
		FluidStack selected = requested == null ? getNetworkFluidStack() : requested;
		if (selected == null || maximum <= 0) return null;
		int remaining = Math.min(maximum, getFluidTotal(inlets, selected));
		int drained = remaining;
		FluidStack result = null;
		for (TileDistributorInlet inlet : inlets) {
			FluidStack fluid = inlet.getStoredFluid();
			if (fluid == null || !fluid.isFluidEqual(selected)) continue;
			int amount = Math.min(remaining, fluid.amount);
			if (amount <= 0) continue;
			if (result == null) result = copyFluid(fluid, 0);
			result.amount += amount;
			if (doDrain) {
				fluid.amount -= amount;
				if (fluid.amount <= 0) inlet.setStoredFluid(null);
				inlet.markDirty();
			}
			remaining -= amount;
			if (remaining <= 0) break;
		}
		if (result == null || drained <= remaining) return null;
		return result;
	}

	@Override
	public int fill(ForgeDirection from, FluidStack resource, boolean doFill) {
		return 0;
	}

	@Override
	public FluidStack drain(ForgeDirection from, FluidStack resource, boolean doDrain) {
		if (resource == null) return null;
		return takeFluid(resource, resource.amount, doDrain);
	}

	@Override
	public FluidStack drain(ForgeDirection from, int maxDrain, boolean doDrain) {
		return takeFluid(null, maxDrain, doDrain);
	}

	@Override
	public boolean canFill(ForgeDirection from, Fluid fluid) {
		return false;
	}

	@Override
	public boolean canDrain(ForgeDirection from, Fluid fluid) {
		FluidStack stored = getNetworkFluidStack();
		return stored != null && (fluid == null || stored.getFluid() == fluid);
	}

	@Override
	public FluidTankInfo[] getTankInfo(ForgeDirection from) {
		return new FluidTankInfo[] {new FluidTankInfo(getNetworkFluidStack(), getNetworkCapacity(BASE_FLUID_CAPACITY))};
	}

	// RF outlet: energy can be extracted from any connected output face.

	@Override
	public boolean canConnectEnergy(ForgeDirection from) {
		return true;
	}

	@Override
	public int receiveEnergy(ForgeDirection from, int maxReceive, boolean simulate) {
		return 0;
	}

	@Override
	public int extractEnergy(ForgeDirection from, int maxExtract, boolean simulate) {
		if (maxExtract <= 0) return 0;
		int remaining = Math.min(maxExtract, getEnergyStored(from));
		int extracted = remaining;
		for (TileDistributorInlet inlet : getNetworkInlets()) {
			int stored = inlet.getStoredEnergy();
			int amount = Math.min(remaining, stored);
			if (amount <= 0) continue;
			if (!simulate) {
				inlet.setStoredEnergy(stored - amount);
				inlet.markDirty();
			}
			remaining -= amount;
			if (remaining <= 0) break;
		}
		return extracted - remaining;
	}

	@Override
	public int getEnergyStored(ForgeDirection from) {
		long total = 0L;
		for (TileDistributorInlet inlet : getNetworkInlets()) total += inlet.getStoredEnergy();
		return clampToInt(total);
	}

	@Override
	public int getMaxEnergyStored(ForgeDirection from) {
		return getNetworkCapacity(BASE_ENERGY_CAPACITY);
	}

	private static class EnergyTarget {
		private final IEnergyHandler handler;
		private final ForgeDirection side;
		private EnergyTarget(IEnergyHandler handler, ForgeDirection side) {
			this.handler = handler;
			this.side = side;
		}
	}

	private static class InventoryTarget {
		private final IInventory inventory;
		private final int side;
		private InventoryTarget(IInventory inventory, int side) {
			this.inventory = inventory;
			this.side = side;
		}
	}

	private static class FluidTarget {
		private final IFluidHandler handler;
		private final ForgeDirection side;
		private FluidTarget(IFluidHandler handler, ForgeDirection side) {
			this.handler = handler;
			this.side = side;
		}
	}

	@Override
	public void readFromNBT(NBTTagCompound nbt) {
		super.readFromNBT(nbt);
		energyOutputOffset = Math.max(0, nbt.getInteger("distributorEnergyOffset"));
		itemOutputOffset = Math.max(0, nbt.getInteger("distributorItemOffset"));
		fluidOutputOffset = Math.max(0, nbt.getInteger("distributorFluidOffset"));
	}

	@Override
	public void writeToNBT(NBTTagCompound nbt) {
		super.writeToNBT(nbt);
		nbt.setInteger("distributorEnergyOffset", energyOutputOffset);
		nbt.setInteger("distributorItemOffset", itemOutputOffset);
		nbt.setInteger("distributorFluidOffset", fluidOutputOffset);
	}
}
