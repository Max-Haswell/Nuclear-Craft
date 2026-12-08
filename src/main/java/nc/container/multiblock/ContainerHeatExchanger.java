package nc.container.multiblock;

import nc.tile.multiblock.TileHeatExchanger;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.Slot;

/**
 * Контейнер теплообменника.
 *
 * Слотов у мультиблока нет — внутри корпуса работают жидкости, а не игрок,
 * поэтому в интерфейсе только инвентарь и три числа: выработка, пар и
 * энергия. Полные значения собираются из двух коротких половин.
 */
public class ContainerHeatExchanger extends Container {
	
	private TileHeatExchanger entity;
	public int lastGeneration;
	public int lastSteam;
	public int lastEnergy;
	
	public ContainerHeatExchanger(InventoryPlayer inventory, TileHeatExchanger entity) {
		this.entity = entity;
		for (int i = 0; i < 3; i++) {
			for (int j = 0; j < 9; j++) {
				this.addSlotToContainer(new Slot(inventory, j + i * 9 + 9, 8 + j * 18, 84 + i * 18));
			}
		}
		for (int i = 0; i < 9; i++) {
			this.addSlotToContainer(new Slot(inventory, i, 8 + i * 18, 142));
		}
	}
	
	public void detectAndSendChanges() {
		super.detectAndSendChanges();
		for (int i = 0; i < this.crafters.size(); ++i) {
			ICrafting crafting = (ICrafting) this.crafters.get(i);
			crafting.sendProgressBarUpdate(this, 1, this.entity.generation);
			crafting.sendProgressBarUpdate(this, 2, this.entity.tank.getFluidAmount());
			crafting.sendProgressBarUpdate(this, 3, this.entity.storage.getEnergyStored());
			crafting.sendProgressBarUpdate(this, 4, this.entity.tank.getFluidAmount() >> 16);
			crafting.sendProgressBarUpdate(this, 5, this.entity.storage.getEnergyStored() >> 16);
		}
	}
	
	public void updateProgressBar(int slot, int value) {
		if (slot == 1) this.lastGeneration = upcast(value);
		if (slot == 2) this.lastSteam = upcast(value);
		if (slot == 3) this.lastEnergy = upcast(value);
		if (slot == 4) this.lastSteam |= value << 16;
		if (slot == 5) this.lastEnergy |= value << 16;
	}
	
	private int upcast(int input) {
		return input < 0 ? input + 65536 : input;
	}
	
	public boolean canInteractWith(EntityPlayer player) {
		return player.getDistanceSq(entity.xCoord + 0.5D, entity.yCoord + 0.5D, entity.zCoord + 0.5D) <= 64D;
	}
}
