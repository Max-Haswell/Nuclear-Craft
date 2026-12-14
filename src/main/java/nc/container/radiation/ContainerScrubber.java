package nc.container.radiation;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import nc.tile.radiation.TileScrubber;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

/** Inventory screen and synchronized processor values for the radiation scrubber. */
public class ContainerScrubber extends Container {

	private final TileScrubber tile;
	private int lastCookLow;
	private int lastEnergyLow;
	private int lastTimeLow;
	private int lastInputLow;
	private int lastOutputLow;
	private int lastRemovedLow;
	private int inputFluidId = Integer.MIN_VALUE;
	private int outputFluidId = Integer.MIN_VALUE;

	public ContainerScrubber(InventoryPlayer inventory, TileScrubber tile) {
		this.tile = tile;
		addSlotToContainer(new Slot(tile, 0, 30, 32) {
			@Override
			public boolean isItemValid(ItemStack stack) {
				return ContainerScrubber.this.tile.isItemValidForSlot(0, stack);
			}
		});
		addSlotToContainer(new Slot(tile, 1, 108, 32) {
			@Override
			public boolean isItemValid(ItemStack stack) {
				return false;
			}
		});

		for (int row = 0; row < 3; row++) {
			for (int col = 0; col < 9; col++) {
				addSlotToContainer(new Slot(inventory, col + row * 9 + 9,
					8 + col * 18, 84 + row * 18));
			}
		}
		for (int col = 0; col < 9; col++) {
			addSlotToContainer(new Slot(inventory, col, 8 + col * 18, 142));
		}
	}

	@Override
	public void detectAndSendChanges() {
		super.detectAndSendChanges();
		int energy = tile.energyStorage.getEnergyStored();
		int processTime = Math.max(1, (int) Math.ceil(tile.getProcessTime));
		int inputAmount = tile.inputTank.getFluidAmount();
		int outputAmount = tile.outputTank.getFluidAmount();
		int inputId = fluidId(tile.inputTank.getFluid());
		int outputId = fluidId(tile.outputTank.getFluid());
		long removed = Math.max(0L, Math.min(Integer.MAX_VALUE, Math.round(tile.lastRemoved * 1000D)));

		for (int i = 0; i < crafters.size(); i++) {
			ICrafting crafter = (ICrafting) crafters.get(i);
			crafter.sendProgressBarUpdate(this, 0, tile.cookTime);
			crafter.sendProgressBarUpdate(this, 1, tile.cookTime >> 16);
			crafter.sendProgressBarUpdate(this, 2, energy);
			crafter.sendProgressBarUpdate(this, 3, energy >> 16);
			crafter.sendProgressBarUpdate(this, 4, processTime);
			crafter.sendProgressBarUpdate(this, 5, processTime >> 16);
			crafter.sendProgressBarUpdate(this, 6, inputAmount);
			crafter.sendProgressBarUpdate(this, 7, inputAmount >> 16);
			crafter.sendProgressBarUpdate(this, 8, outputAmount);
			crafter.sendProgressBarUpdate(this, 9, outputAmount >> 16);
			crafter.sendProgressBarUpdate(this, 12, (int) removed);
			crafter.sendProgressBarUpdate(this, 13, (int) (removed >> 16));
			crafter.sendProgressBarUpdate(this, 14, tile.flag ? 1 : 0);
			if (inputId != inputFluidId) crafter.sendProgressBarUpdate(this, 10, inputId);
			if (outputId != outputFluidId) crafter.sendProgressBarUpdate(this, 11, outputId);
		}
		lastEnergyLow = energy & 0xFFFF;
		lastTimeLow = processTime & 0xFFFF;
		lastInputLow = inputAmount & 0xFFFF;
		lastOutputLow = outputAmount & 0xFFFF;
		lastRemovedLow = (int) removed & 0xFFFF;
		inputFluidId = inputId;
		outputFluidId = outputId;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void updateProgressBar(int id, int value) {
		super.updateProgressBar(id, value);
		if (id == 0) lastCookLow = decodeShort(value);
		if (id == 1) tile.cookTime = lastCookLow | decodeShort(value) << 16;
		if (id == 2) lastEnergyLow = decodeShort(value);
		if (id == 3) tile.energy = lastEnergyLow | decodeShort(value) << 16;
		if (id == 4) lastTimeLow = decodeShort(value);
		if (id == 5) tile.getProcessTime = lastTimeLow | decodeShort(value) << 16;
		if (id == 6) lastInputLow = decodeShort(value);
		if (id == 7) tile.inputFluid = lastInputLow | decodeShort(value) << 16;
		if (id == 8) lastOutputLow = decodeShort(value);
		if (id == 9) tile.outputFluid = lastOutputLow | decodeShort(value) << 16;
		if (id == 10) inputFluidId = decodeFluidId(value);
		if (id == 11) outputFluidId = decodeFluidId(value);
		if (id == 12) lastRemovedLow = decodeShort(value);
		if (id == 13) tile.lastRemoved = (lastRemovedLow | decodeShort(value) << 16) / 1000D;
		if (id == 14) tile.flag = value != 0;

		if (id >= 6 && id <= 11) {
			tile.setSyncedFluidData(inputFluidId, tile.inputFluid, outputFluidId, tile.outputFluid);
		}
	}

	private int fluidId(FluidStack stack) {
		return stack == null || stack.getFluid() == null ? -1 : stack.getFluid().getID();
	}

	private int decodeFluidId(int value) {
		int id = decodeShort(value);
		return id == 0xFFFF ? -1 : id;
	}

	private int decodeShort(int value) {
		return value < 0 ? value + 65536 : value;
	}

	@Override
	public ItemStack transferStackInSlot(EntityPlayer player, int clickedSlot) {
		ItemStack result = null;
		Slot slot = (Slot) inventorySlots.get(clickedSlot);
		if (slot == null || !slot.getHasStack()) return null;

		ItemStack stack = slot.getStack();
		result = stack.copy();
		if (clickedSlot == 1) {
			if (!mergeItemStack(stack, 2, 38, true)) return null;
			slot.onSlotChange(stack, result);
		} else if (clickedSlot >= 2) {
			if (tile.isItemValidForSlot(0, stack)) {
				if (!mergeItemStack(stack, 0, 1, false)) return null;
			} else if (clickedSlot < 29) {
				if (!mergeItemStack(stack, 29, 38, false)) return null;
			} else if (!mergeItemStack(stack, 2, 29, false)) {
				return null;
			}
		} else {
			if (!mergeItemStack(stack, 2, 38, false)) return null;
		}

		if (stack.stackSize <= 0) slot.putStack(null);
		else slot.onSlotChanged();
		if (stack.stackSize == result.stackSize) return null;
		slot.onPickupFromSlot(player, stack);
		tile.markDirty();
		return result;
	}

	@Override
	public boolean canInteractWith(EntityPlayer player) {
		return tile.isUseableByPlayer(player);
	}
}
