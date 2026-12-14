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
	private int lastEnergy;
	private int clientEnergyHigh;
	private int clientEnergyLow;
	private int clientProgressLow;
	private int clientProgressHigh;
	private int clientProcessTimeLow;
	private int clientProcessTimeHigh;
	private int clientGenerationLow;
	private int clientGenerationHigh;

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
		MultiblockProgressSync.sendInt(this, crafting, 0, 7, tile.progress);
		crafting.sendProgressBarUpdate(this, 1, tile.cells);
		MultiblockProgressSync.sendInt(this, crafting, 2, 8, tile.processTime);
		MultiblockProgressSync.sendInt(this, crafting, 3, 9, tile.generation);
		crafting.sendProgressBarUpdate(this, 6, tile.waterProcessProgress);
		MultiblockProgressSync.sendInt(this, crafting, 5, 4, tile.storage.getEnergyStored());
	}

	public void detectAndSendChanges() {
		super.detectAndSendChanges();
		int energy = tile.storage.getEnergyStored();
		for (int i = 0; i < crafters.size(); i++) {
			ICrafting crafting = (ICrafting) crafters.get(i);
			if (lastProgress != tile.progress) MultiblockProgressSync.sendInt(this, crafting, 0, 7, tile.progress);
			if (lastCells != tile.cells) crafting.sendProgressBarUpdate(this, 1, tile.cells);
			if (lastProcessTime != tile.processTime) MultiblockProgressSync.sendInt(this, crafting, 2, 8, tile.processTime);
			if (lastGeneration != tile.generation) MultiblockProgressSync.sendInt(this, crafting, 3, 9, tile.generation);
			if (lastWaterProcessProgress != tile.waterProcessProgress) crafting.sendProgressBarUpdate(this, 6, tile.waterProcessProgress);
			if (lastEnergy != energy) MultiblockProgressSync.sendInt(this, crafting, 5, 4, energy);
		}
		lastProgress = tile.progress;
		lastCells = tile.cells;
		lastProcessTime = tile.processTime;
		lastGeneration = tile.generation;
		lastWaterProcessProgress = tile.waterProcessProgress;
		lastEnergy = energy;
	}

	public void updateProgressBar(int id, int value) {
		if (id == 0) {
			clientProgressLow = MultiblockProgressSync.part(value);
			tile.progress = MultiblockProgressSync.combine(clientProgressLow, clientProgressHigh);
		}
		if (id == 7) {
			clientProgressHigh = MultiblockProgressSync.part(value);
			tile.progress = MultiblockProgressSync.combine(clientProgressLow, clientProgressHigh);
		}
		if (id == 1) tile.cells = MultiblockProgressSync.part(value);
		if (id == 2) {
			clientProcessTimeLow = MultiblockProgressSync.part(value);
			tile.processTime = MultiblockProgressSync.combine(clientProcessTimeLow, clientProcessTimeHigh);
		}
		if (id == 8) {
			clientProcessTimeHigh = MultiblockProgressSync.part(value);
			tile.processTime = MultiblockProgressSync.combine(clientProcessTimeLow, clientProcessTimeHigh);
		}
		if (id == 3) {
			clientGenerationLow = MultiblockProgressSync.part(value);
			tile.generation = MultiblockProgressSync.combine(clientGenerationLow, clientGenerationHigh);
		}
		if (id == 9) {
			clientGenerationHigh = MultiblockProgressSync.part(value);
			tile.generation = MultiblockProgressSync.combine(clientGenerationLow, clientGenerationHigh);
		}
		if (id == 6) tile.waterProcessProgress = MultiblockProgressSync.part(value);
		if (id == 4) {
			clientEnergyHigh = MultiblockProgressSync.part(value);
			updateClientEnergy();
		}
		if (id == 5) {
			clientEnergyLow = MultiblockProgressSync.part(value);
			updateClientEnergy();
		}
	}

	private void updateClientEnergy() {
		tile.storage.setEnergyStored(MultiblockProgressSync.combine(clientEnergyLow, clientEnergyHigh));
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
