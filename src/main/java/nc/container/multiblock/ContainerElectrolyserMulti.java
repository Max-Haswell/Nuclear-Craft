package nc.container.multiblock;

import nc.tile.multiblock.TileElectrolyserMultiblock;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

/** Контейнер мультиблок-электролизёра: вход, четыре выхода и инвентарь. */
public class ContainerElectrolyserMulti extends Container {

	private final TileElectrolyserMultiblock tile;
	private int lastProgress;
	private int lastElectrodes;
	private int lastDiaphragms;
	private int lastCathodes;
	private int lastAnodes;
	private int lastElectrodeEfficiency;
	private int lastOperationTime;
	private int clientProgressLow;
	private int clientProgressHigh;
	private int clientOperationTimeLow;
	private int clientOperationTimeHigh;

	public ContainerElectrolyserMulti(InventoryPlayer inventory, TileElectrolyserMultiblock tile) {
		this.tile = tile;
		addSlotToContainer(new Slot(tile, TileElectrolyserMultiblock.SLOT_INPUT, 26, 35));
		for (int i = 0; i < 4; i++) {
			addSlotToContainer(new Slot(tile, TileElectrolyserMultiblock.SLOT_OUTPUT_0 + i,
				98 + (i % 2) * 20, 26 + (i / 2) * 19));
		}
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
		MultiblockProgressSync.sendInt(this, crafting, 0, 6, tile.progress);
		crafting.sendProgressBarUpdate(this, 1, tile.electrodes);
		crafting.sendProgressBarUpdate(this, 2, tile.diaphragms);
		crafting.sendProgressBarUpdate(this, 3, tile.cathodes);
		crafting.sendProgressBarUpdate(this, 4, tile.anodes);
		crafting.sendProgressBarUpdate(this, 5, tile.electrodeEfficiencyPercent);
		MultiblockProgressSync.sendInt(this, crafting, 7, 8, tile.operationTime);
	}

	public void detectAndSendChanges() {
		super.detectAndSendChanges();
		for (int i = 0; i < crafters.size(); i++) {
			ICrafting crafting = (ICrafting) crafters.get(i);
			if (lastProgress != tile.progress) MultiblockProgressSync.sendInt(this, crafting, 0, 6, tile.progress);
			if (lastElectrodes != tile.electrodes) crafting.sendProgressBarUpdate(this, 1, tile.electrodes);
			if (lastDiaphragms != tile.diaphragms) crafting.sendProgressBarUpdate(this, 2, tile.diaphragms);
			if (lastCathodes != tile.cathodes) crafting.sendProgressBarUpdate(this, 3, tile.cathodes);
			if (lastAnodes != tile.anodes) crafting.sendProgressBarUpdate(this, 4, tile.anodes);
			if (lastElectrodeEfficiency != tile.electrodeEfficiencyPercent) crafting.sendProgressBarUpdate(this, 5, tile.electrodeEfficiencyPercent);
			if (lastOperationTime != tile.operationTime) MultiblockProgressSync.sendInt(this, crafting, 7, 8, tile.operationTime);
		}
		lastProgress = tile.progress;
		lastElectrodes = tile.electrodes;
		lastDiaphragms = tile.diaphragms;
		lastCathodes = tile.cathodes;
		lastAnodes = tile.anodes;
		lastElectrodeEfficiency = tile.electrodeEfficiencyPercent;
		lastOperationTime = tile.operationTime;
	}

	public void updateProgressBar(int id, int value) {
		if (id == 0) {
			clientProgressLow = MultiblockProgressSync.part(value);
			tile.progress = MultiblockProgressSync.combine(clientProgressLow, clientProgressHigh);
		}
		if (id == 6) {
			clientProgressHigh = MultiblockProgressSync.part(value);
			tile.progress = MultiblockProgressSync.combine(clientProgressLow, clientProgressHigh);
		}
		if (id == 7) {
			clientOperationTimeLow = MultiblockProgressSync.part(value);
			tile.operationTime = MultiblockProgressSync.combine(clientOperationTimeLow, clientOperationTimeHigh);
		}
		if (id == 8) {
			clientOperationTimeHigh = MultiblockProgressSync.part(value);
			tile.operationTime = MultiblockProgressSync.combine(clientOperationTimeLow, clientOperationTimeHigh);
		}
		if (id == 1) tile.electrodes = MultiblockProgressSync.part(value);
		if (id == 2) tile.diaphragms = MultiblockProgressSync.part(value);
		if (id == 3) tile.cathodes = MultiblockProgressSync.part(value);
		if (id == 4) tile.anodes = MultiblockProgressSync.part(value);
		if (id == 5) tile.electrodeEfficiencyPercent = MultiblockProgressSync.part(value);
	}

	public boolean canInteractWith(EntityPlayer player) {
		return tile.isUseableByPlayer(player);
	}

	public ItemStack transferStackInSlot(EntityPlayer player, int index) {
		Slot slot = (Slot) inventorySlots.get(index);
		if (slot == null || !slot.getHasStack()) return null;
		ItemStack stack = slot.getStack();
		ItemStack copy = stack.copy();
		int machineSlots = 5;
		if (index < machineSlots) {
			if (!mergeItemStack(stack, machineSlots, inventorySlots.size(), true)) return null;
		} else if (!mergeItemStack(stack, 0, 1, false)) {
			return null;
		}
		if (stack.stackSize == 0) slot.putStack(null);
		else slot.onSlotChanged();
		return copy;
	}
}
