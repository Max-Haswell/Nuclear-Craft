package nc.container.turbine;

import nc.tile.turbine.TileTurbine;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.Slot;

/**
 * Контейнер турбины: своих слотов у контроллера нет, поэтому в интерфейсе
 * только инвентарь игрока и три числа — обороты, длина вала и выработка.
 *
 * Энергию синхронизировать не нужно: {@code TileContinuousBase} сам шлёт
 * состояние хранилища в пакете описания блока.
 */
public class ContainerTurbine extends Container {
	
	private TileTurbine entity;
	public int lastRpm;
	public int lastSteam;
	public int lastBlades;
	public int lastGeneration;
	
	public ContainerTurbine(InventoryPlayer inventory, TileTurbine entity) {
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
			ICrafting icrafting = (ICrafting) this.crafters.get(i);
			icrafting.sendProgressBarUpdate(this, 1, this.entity.rpm);
			icrafting.sendProgressBarUpdate(this, 2, this.entity.blades);
			icrafting.sendProgressBarUpdate(this, 3, this.entity.generation);
			icrafting.sendProgressBarUpdate(this, 4, this.entity.tank.getFluidAmount());
		}
	}
	
	public void updateProgressBar(int slot, int value) {
		if (slot == 1) { this.lastRpm = value; }
		if (slot == 2) { this.lastBlades = value; }
		if (slot == 3) { this.lastGeneration = value; }
		if (slot == 4) { this.lastSteam = value; }
	}
	
	/** Турбина — не инвентарь, поэтому близость проверяем сами. */
	public boolean canInteractWith(EntityPlayer player) {
		return player.getDistanceSq(entity.xCoord + 0.5D, entity.yCoord + 0.5D, entity.zCoord + 0.5D) <= 64D;
	}
}
