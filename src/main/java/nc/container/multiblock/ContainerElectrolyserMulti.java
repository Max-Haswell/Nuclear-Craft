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
		crafting.sendProgressBarUpdate(this, 0, tile.progress);
		crafting.sendProgressBarUpdate(this, 1, tile.electrodes);
		crafting.sendProgressBarUpdate(this, 2, tile.diaphragms);
		crafting.sendProgressBarUpdate(this, 3, tile.cathodes);
		crafting.sendProgressBarUpdate(this, 4, tile.anodes);
		crafting.sendProgressBarUpdate(this, 5, tile.electrodeEfficiencyPercent);
	}

	public void detectAndSendChanges() {
		super.detectAndSendChanges();
		for (int i = 0; i < crafters.size(); i++) {
			ICrafting crafting = (ICrafting) crafters.get(i);
			if (lastProgress != tile.progress) crafting.sendProgressBarUpdate(this, 0, tile.progress);
			if (lastElectrodes != tile.electrodes) crafting.sendProgressBarUpdate(this, 1, tile.electrodes);
			if (lastDiaphragms != tile.diaphragms) crafting.sendProgressBarUpdate(this, 2, tile.diaphragms);
			if (lastCathodes != tile.cathodes) crafting.sendProgressBarUpdate(this, 3, tile.cathodes);
			if (lastAnodes != tile.anodes) crafting.sendProgressBarUpdate(this, 4, tile.anodes);
			if (lastElectrodeEfficiency != tile.electrodeEfficiencyPercent) crafting.sendProgressBarUpdate(this, 5, tile.electrodeEfficiencyPercent);
		}
		lastProgress = tile.progress;
		lastElectrodes = tile.electrodes;
		lastDiaphragms = tile.diaphragms;
		lastCathodes = tile.cathodes;
		lastAnodes = tile.anodes;
		lastElectrodeEfficiency = tile.electrodeEfficiencyPercent;
	}

	public void updateProgressBar(int id, int value) {
		if (id == 0) tile.progress = value;
		if (id == 1) tile.electrodes = value;
		if (id == 2) tile.diaphragms = value;
		if (id == 3) tile.cathodes = value;
		if (id == 4) tile.anodes = value;
		if (id == 5) tile.electrodeEfficiencyPercent = value;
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
