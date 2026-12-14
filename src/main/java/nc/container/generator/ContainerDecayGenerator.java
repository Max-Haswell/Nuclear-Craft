package nc.container.generator;

import nc.tile.generator.TileDecayGenerator;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Inventory container with separate fuel and decay-product slots. */
public class ContainerDecayGenerator extends Container {

	private final TileDecayGenerator entity;
	public int lastEnergy;
	public int lastDecay;
	public int lastTotal;

	public ContainerDecayGenerator(InventoryPlayer inventory, final TileDecayGenerator entity) {
		this.entity = entity;
		this.addSlotToContainer(new Slot(entity, 0, 56, 35) {
			@Override
			public boolean isItemValid(ItemStack stack) {
				return entity.isItemValidForSlot(0, stack);
			}
		});
		this.addSlotToContainer(new Slot(entity, 1, 104, 35) {
			@Override
			public boolean isItemValid(ItemStack stack) {
				return false;
			}
		});
		for (int i = 0; i < 3; i++) {
			for (int j = 0; j < 9; j++) {
				this.addSlotToContainer(new Slot(inventory, j + i * 9 + 9, 8 + j * 18, 84 + i * 18));
			}
		}
		for (int i = 0; i < 9; i++) {
			this.addSlotToContainer(new Slot(inventory, i, 8 + i * 18, 142));
		}
	}

	@Override
	public void detectAndSendChanges() {
		super.detectAndSendChanges();
		for (int i = 0; i < this.crafters.size(); ++i) {
			ICrafting icrafting = (ICrafting) this.crafters.get(i);
			icrafting.sendProgressBarUpdate(this, 1, this.entity.energy);
			icrafting.sendProgressBarUpdate(this, 2, this.entity.decayTime);
			icrafting.sendProgressBarUpdate(this, 3, this.entity.totalTime);
			icrafting.sendProgressBarUpdate(this, 4, this.entity.energy >> 16);
			icrafting.sendProgressBarUpdate(this, 5, this.entity.decayTime >> 16);
			icrafting.sendProgressBarUpdate(this, 6, this.entity.totalTime >> 16);
		}
	}

	@SideOnly(Side.CLIENT)
	@Override
	public void updateProgressBar(int slot, int value) {
		if (slot == 1) this.lastEnergy = this.upcastShort(value);
		if (slot == 2) this.lastDecay = this.upcastShort(value);
		if (slot == 3) this.lastTotal = this.upcastShort(value);
		if (slot == 4) this.entity.energy = this.lastEnergy | value << 16;
		if (slot == 5) this.entity.decayTime = this.lastDecay | value << 16;
		if (slot == 6) this.entity.totalTime = this.lastTotal | value << 16;
	}

	private int upcastShort(int input) {
		if (input < 0) input += 65536;
		return input;
	}

	@Override
	public ItemStack transferStackInSlot(EntityPlayer player, int clickedSlotNumber) {
		ItemStack itemstack = null;
		if (clickedSlotNumber < 0 || clickedSlotNumber >= this.inventorySlots.size()) return null;
		Slot slot = (Slot) this.inventorySlots.get(clickedSlotNumber);
		if (slot != null && slot.getHasStack()) {
			ItemStack itemstack1 = slot.getStack();
			itemstack = itemstack1.copy();
			if (clickedSlotNumber < 2) {
				if (!mergeItemStack(itemstack1, 2, 38, true)) return null;
			} else {
				if (!mergeItemStack(itemstack1, 0, 1, false)) return null;
			}
			if (itemstack1.stackSize == 0) {
				slot.putStack((ItemStack) null);
			} else {
				slot.onSlotChanged();
			}
			if (itemstack1.stackSize == itemstack.stackSize) return null;
			slot.onPickupFromSlot(player, itemstack1);
		}
		return itemstack;
	}

	@Override
	public boolean canInteractWith(EntityPlayer player) {
		return entity.isUseableByPlayer(player);
	}
}
