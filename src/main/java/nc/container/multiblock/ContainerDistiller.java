package nc.container.multiblock;

import nc.tile.multiblock.TileDistiller;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

/**
 * Контейнер дистиллера: вход, два выхода и инвентарь игрока.
 *
 * Прогресс разделения передаётся тем же способом, что у остальных машин
 * мода — через {@code sendProgressBarUpdate}, чтобы клиент не читал тайл
 * напрямую.
 */
public class ContainerDistiller extends Container {

	private final TileDistiller tile;
	private int lastProgress;
	private int lastTrays;
	private int lastSieves;
	private int lastReflux;
	private int lastReboiling;
	private int lastDistributors;
	private int lastOperationTime;

	public ContainerDistiller(InventoryPlayer inventory, TileDistiller tile) {
		this.tile = tile;
		addSlotToContainer(new Slot(tile, TileDistiller.SLOT_INPUT, 44, 35));
		addSlotToContainer(new Slot(tile, TileDistiller.SLOT_OUTPUT_0, 116, 26));
		addSlotToContainer(new Slot(tile, TileDistiller.SLOT_OUTPUT_1, 116, 45));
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
		crafting.sendProgressBarUpdate(this, 1, tile.trays);
		crafting.sendProgressBarUpdate(this, 2, tile.sieves);
		crafting.sendProgressBarUpdate(this, 3, tile.refluxUnits);
		crafting.sendProgressBarUpdate(this, 4, tile.reboilingUnits);
		crafting.sendProgressBarUpdate(this, 5, tile.liquidDistributors);
		crafting.sendProgressBarUpdate(this, 6, tile.operationTime);
	}

	public void detectAndSendChanges() {
		super.detectAndSendChanges();
		for (int i = 0; i < crafters.size(); i++) {
			ICrafting crafting = (ICrafting) crafters.get(i);
			if (lastProgress != tile.progress) crafting.sendProgressBarUpdate(this, 0, tile.progress);
			if (lastTrays != tile.trays) crafting.sendProgressBarUpdate(this, 1, tile.trays);
			if (lastSieves != tile.sieves) crafting.sendProgressBarUpdate(this, 2, tile.sieves);
			if (lastReflux != tile.refluxUnits) crafting.sendProgressBarUpdate(this, 3, tile.refluxUnits);
			if (lastReboiling != tile.reboilingUnits) crafting.sendProgressBarUpdate(this, 4, tile.reboilingUnits);
			if (lastDistributors != tile.liquidDistributors) crafting.sendProgressBarUpdate(this, 5, tile.liquidDistributors);
			if (lastOperationTime != tile.operationTime) crafting.sendProgressBarUpdate(this, 6, tile.operationTime);
		}
		lastProgress = tile.progress;
		lastTrays = tile.trays;
		lastSieves = tile.sieves;
		lastReflux = tile.refluxUnits;
		lastReboiling = tile.reboilingUnits;
		lastDistributors = tile.liquidDistributors;
		lastOperationTime = tile.operationTime;
	}

	public void updateProgressBar(int id, int value) {
		if (id == 0) tile.progress = value;
		if (id == 1) tile.trays = value;
		if (id == 2) tile.sieves = value;
		if (id == 3) tile.refluxUnits = value;
		if (id == 4) tile.reboilingUnits = value;
		if (id == 5) tile.liquidDistributors = value;
		if (id == 6) tile.operationTime = value;
	}

	public boolean canInteractWith(EntityPlayer player) {
		return tile.isUseableByPlayer(player);
	}

	public ItemStack transferStackInSlot(EntityPlayer player, int index) {
		ItemStack copy = null;
		Slot slot = (Slot) inventorySlots.get(index);
		if (slot == null || !slot.getHasStack()) return null;
		ItemStack stack = slot.getStack();
		copy = stack.copy();
		if (index < 3) {
			if (!mergeItemStack(stack, 3, inventorySlots.size(), true)) return null;
		} else if (!mergeItemStack(stack, 0, 1, false)) {
			return null;
		}
		if (stack.stackSize == 0) slot.putStack(null);
		else slot.onSlotChanged();
		return copy;
	}
}
