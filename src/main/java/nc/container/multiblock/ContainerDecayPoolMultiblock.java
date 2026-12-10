package nc.container.multiblock;

import nc.tile.multiblock.TileDecayPoolMultiblock;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

/** Контейнер пула распада: вход, выход и инвентарь игрока. */
public class ContainerDecayPoolMultiblock extends Container {

	private final TileDecayPoolMultiblock tile;
	private int lastProgress;
	private int lastCells;

	public ContainerDecayPoolMultiblock(InventoryPlayer inventory, TileDecayPoolMultiblock tile) {
		this.tile = tile;
		addSlotToContainer(new Slot(tile, TileDecayPoolMultiblock.SLOT_INPUT, 44, 35));
		addSlotToContainer(new Slot(tile, TileDecayPoolMultiblock.SLOT_OUTPUT_0, 116, 35));
		for (int i = 0; i < 3; i++) {
			for (int j = 0; j < 9; j++) {
				addSlotToContainer(new Slot(inventory, j + i * 9 + 9, 8 + j * 18, 84 + i * 18));
			}
		}
		for (int i = 0; i < 9; i++) {
			addSlotToContainer(new Slot(inventory, i, 8 + i * 18, 142));
		}
	}

	public void addCraftingToCrafters(ICrafting crafting) {
		super.addCraftingToCrafters(crafting);
		crafting.sendProgressBarUpdate(this, 0, tile.progress);
		crafting.sendProgressBarUpdate(this, 1, tile.cells);
	}

	public void detectAndSendChanges() {
		super.detectAndSendChanges();
		for (int i = 0; i < crafters.size(); i++) {
			ICrafting crafting = (ICrafting) crafters.get(i);
			if (lastProgress != tile.progress) crafting.sendProgressBarUpdate(this, 0, tile.progress);
			if (lastCells != tile.cells) crafting.sendProgressBarUpdate(this, 1, tile.cells);
		}
		lastProgress = tile.progress;
		lastCells = tile.cells;
	}

	public void updateProgressBar(int id, int value) {
		if (id == 0) tile.progress = value;
		if (id == 1) tile.cells = value;
	}

	public boolean canInteractWith(EntityPlayer player) {
		return tile.isUseableByPlayer(player);
	}

	public ItemStack transferStackInSlot(EntityPlayer player, int index) {
		Slot slot = (Slot) inventorySlots.get(index);
		if (slot == null || !slot.getHasStack()) return null;
		ItemStack stack = slot.getStack();
		ItemStack copy = stack.copy();
		if (index < 2) {
			if (!mergeItemStack(stack, 2, inventorySlots.size(), true)) return null;
		} else if (!mergeItemStack(stack, 0, 1, false)) {
			return null;
		}
		if (stack.stackSize == 0) slot.putStack(null);
		else slot.onSlotChanged();
		return copy;
	}
}
