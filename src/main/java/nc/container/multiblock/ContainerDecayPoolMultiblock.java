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
	private int lastProcessTime;
	private int lastGeneration;
	private int lastWaterProcessProgress;
	private int lastEnergyHigh;
	private int lastEnergyLow;
	private int clientEnergyHigh;
	private int clientEnergyLow;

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
		crafting.sendProgressBarUpdate(this, 2, tile.processTime);
		crafting.sendProgressBarUpdate(this, 3, tile.generation);
		crafting.sendProgressBarUpdate(this, 6, tile.waterProcessProgress);
		crafting.sendProgressBarUpdate(this, 4, (tile.storage.getEnergyStored() >>> 16) & 0xFFFF);
		crafting.sendProgressBarUpdate(this, 5, tile.storage.getEnergyStored() & 0xFFFF);
	}

	public void detectAndSendChanges() {
		super.detectAndSendChanges();
		int energy = tile.storage.getEnergyStored();
		int energyHigh = (energy >>> 16) & 0xFFFF;
		int energyLow = energy & 0xFFFF;
		for (int i = 0; i < crafters.size(); i++) {
			ICrafting crafting = (ICrafting) crafters.get(i);
			if (lastProgress != tile.progress) crafting.sendProgressBarUpdate(this, 0, tile.progress);
			if (lastCells != tile.cells) crafting.sendProgressBarUpdate(this, 1, tile.cells);
			if (lastProcessTime != tile.processTime) crafting.sendProgressBarUpdate(this, 2, tile.processTime);
			if (lastGeneration != tile.generation) crafting.sendProgressBarUpdate(this, 3, tile.generation);
			if (lastWaterProcessProgress != tile.waterProcessProgress) crafting.sendProgressBarUpdate(this, 6, tile.waterProcessProgress);
			if (lastEnergyHigh != energyHigh) crafting.sendProgressBarUpdate(this, 4, energyHigh);
			if (lastEnergyLow != energyLow) crafting.sendProgressBarUpdate(this, 5, energyLow);
		}
		lastProgress = tile.progress;
		lastCells = tile.cells;
		lastProcessTime = tile.processTime;
		lastGeneration = tile.generation;
		lastWaterProcessProgress = tile.waterProcessProgress;
		lastEnergyHigh = energyHigh;
		lastEnergyLow = energyLow;
	}

	public void updateProgressBar(int id, int value) {
		if (id == 0) tile.progress = value;
		if (id == 1) tile.cells = value;
		if (id == 2) tile.processTime = value;
		if (id == 3) tile.generation = value;
		if (id == 6) tile.waterProcessProgress = value;
		if (id == 4) {
			clientEnergyHigh = value & 0xFFFF;
			updateClientEnergy();
		}
		if (id == 5) {
			clientEnergyLow = value & 0xFFFF;
			updateClientEnergy();
		}
	}

	private void updateClientEnergy() {
		tile.storage.setEnergyStored((clientEnergyHigh << 16) | clientEnergyLow);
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
