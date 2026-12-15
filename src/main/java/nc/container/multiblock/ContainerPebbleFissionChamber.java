package nc.container.multiblock;

import nc.tile.multiblock.TilePebbleFissionChamber;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

/** Fuel and spent-fuel slots plus the player's inventory. */
public class ContainerPebbleFissionChamber extends Container {

	private final TilePebbleFissionChamber chamber;

	public ContainerPebbleFissionChamber(InventoryPlayer inventory, TilePebbleFissionChamber chamber) {
		this.chamber = chamber;
		addSlotToContainer(new Slot(chamber, 0, 71, 35) {
			@Override
			public boolean isItemValid(ItemStack stack) {
				return chamber.isItemValidForSlot(0, stack);
			}
		});
		addSlotToContainer(new Slot(chamber, 1, 107, 35) {
			@Override
			public boolean isItemValid(ItemStack stack) {
				return chamber.isItemValidForSlot(1, stack);
			}
		});
		for (int row = 0; row < 3; row++) {
			for (int column = 0; column < 9; column++) {
				addSlotToContainer(new Slot(inventory, column + row * 9 + 9,
					8 + column * 18, 84 + row * 18));
			}
		}
		for (int column = 0; column < 9; column++) {
			addSlotToContainer(new Slot(inventory, column, 8 + column * 18, 142));
		}
	}

	@Override
	public ItemStack transferStackInSlot(EntityPlayer player, int index) {
		if (index < 0 || index >= inventorySlots.size()) return null;
		Slot slot = (Slot) inventorySlots.get(index);
		if (slot == null || !slot.getHasStack()) return null;
		ItemStack stack = slot.getStack();
		ItemStack original = stack.copy();
		if (index < 2) {
			if (!mergeItemStack(stack, 2, inventorySlots.size(), true)) return null;
		} else if (chamber.isItemValidForSlot(0, stack)) {
			if (!mergeItemStack(stack, 0, 1, false)) return null;
		} else {
			return null;
		}
		if (stack.stackSize == 0) slot.putStack(null);
		else slot.onSlotChanged();
		if (stack.stackSize == original.stackSize) return null;
		slot.onPickupFromSlot(player, stack);
		return original;
	}

	@Override
	public boolean canInteractWith(EntityPlayer player) {
		return chamber != null && chamber.isUseableByPlayer(player);
	}
}
