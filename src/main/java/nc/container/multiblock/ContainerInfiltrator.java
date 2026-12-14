package nc.container.multiblock;

import nc.tile.multiblock.TileInfiltratorMultiblock;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

/** Контейнер инфильтратора: два входа, два выхода и инвентарь игрока. */
public class ContainerInfiltrator extends Container {

	private final TileInfiltratorMultiblock tile;
	private int lastProgress;
	private int lastChambers;
	private int lastHeating;
	private int lastPressure;
	private int lastEfficiency;
	private int lastProcessTime;
	private int clientProgressLow;
	private int clientProgressHigh;
	private int clientProcessTimeLow;
	private int clientProcessTimeHigh;

	public ContainerInfiltrator(InventoryPlayer inventory, TileInfiltratorMultiblock tile) {
		this.tile = tile;
		addSlotToContainer(new Slot(tile, TileInfiltratorMultiblock.SLOT_INPUT_0, 36, 26));
		addSlotToContainer(new Slot(tile, TileInfiltratorMultiblock.SLOT_INPUT_1, 36, 44));
		addSlotToContainer(new Slot(tile, TileInfiltratorMultiblock.SLOT_OUTPUT_0, 116, 26));
		addSlotToContainer(new Slot(tile, TileInfiltratorMultiblock.SLOT_OUTPUT_1, 116, 44));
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
		MultiblockProgressSync.sendInt(this, crafting, 0, 5, tile.progress);
		crafting.sendProgressBarUpdate(this, 1, tile.chambers);
		crafting.sendProgressBarUpdate(this, 2, tile.heatingUnits);
		crafting.sendProgressBarUpdate(this, 3, tile.pressurePercent);
		crafting.sendProgressBarUpdate(this, 4, tile.pressureEfficiencyPercent);
		MultiblockProgressSync.sendInt(this, crafting, 6, 7, tile.processTime);
	}

	public void detectAndSendChanges() {
		super.detectAndSendChanges();
		for (int i = 0; i < crafters.size(); i++) {
			ICrafting crafting = (ICrafting) crafters.get(i);
			if (lastProgress != tile.progress) MultiblockProgressSync.sendInt(this, crafting, 0, 5, tile.progress);
			if (lastChambers != tile.chambers) crafting.sendProgressBarUpdate(this, 1, tile.chambers);
			if (lastHeating != tile.heatingUnits) crafting.sendProgressBarUpdate(this, 2, tile.heatingUnits);
			if (lastPressure != tile.pressurePercent) crafting.sendProgressBarUpdate(this, 3, tile.pressurePercent);
			if (lastEfficiency != tile.pressureEfficiencyPercent) crafting.sendProgressBarUpdate(this, 4, tile.pressureEfficiencyPercent);
			if (lastProcessTime != tile.processTime) MultiblockProgressSync.sendInt(this, crafting, 6, 7, tile.processTime);
		}
		lastProgress = tile.progress;
		lastChambers = tile.chambers;
		lastHeating = tile.heatingUnits;
		lastPressure = tile.pressurePercent;
		lastEfficiency = tile.pressureEfficiencyPercent;
		lastProcessTime = tile.processTime;
	}

	public void updateProgressBar(int id, int value) {
		if (id == 0) {
			clientProgressLow = MultiblockProgressSync.part(value);
			tile.progress = MultiblockProgressSync.combine(clientProgressLow, clientProgressHigh);
		}
		if (id == 5) {
			clientProgressHigh = MultiblockProgressSync.part(value);
			tile.progress = MultiblockProgressSync.combine(clientProgressLow, clientProgressHigh);
		}
		if (id == 6) {
			clientProcessTimeLow = MultiblockProgressSync.part(value);
			tile.processTime = MultiblockProgressSync.combine(clientProcessTimeLow, clientProcessTimeHigh);
		}
		if (id == 7) {
			clientProcessTimeHigh = MultiblockProgressSync.part(value);
			tile.processTime = MultiblockProgressSync.combine(clientProcessTimeLow, clientProcessTimeHigh);
		}
		if (id == 1) tile.chambers = MultiblockProgressSync.part(value);
		if (id == 2) tile.heatingUnits = MultiblockProgressSync.part(value);
		if (id == 3) tile.pressurePercent = MultiblockProgressSync.part(value);
		if (id == 4) tile.pressureEfficiencyPercent = MultiblockProgressSync.part(value);
	}

	public boolean canInteractWith(EntityPlayer player) {
		return tile.isUseableByPlayer(player);
	}

	public ItemStack transferStackInSlot(EntityPlayer player, int index) {
		Slot slot = (Slot) inventorySlots.get(index);
		if (slot == null || !slot.getHasStack()) return null;
		ItemStack stack = slot.getStack();
		ItemStack copy = stack.copy();
		int machineSlots = 4;
		if (index < machineSlots) {
			if (!mergeItemStack(stack, machineSlots, inventorySlots.size(), true)) return null;
		} else if (!mergeItemStack(stack, 0, 2, false)) {
			return null;
		}
		if (stack.stackSize == 0) slot.putStack(null);
		else slot.onSlotChanged();
		return copy;
	}
}
