package nc.container.machine;

import nc.crafting.machine.SaltMixerRecipes;
import nc.tile.machine.TileSaltMixer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.inventory.SlotFurnace;

public class ContainerSaltMixer extends ContainerMachineBase {
	
	public ContainerSaltMixer(InventoryPlayer inventory, TileSaltMixer tileentity) {
		super(inventory, tileentity, SaltMixerRecipes.instance());
		addSlotToContainer(new Slot(tileentity, 0, 41, 43));
		addSlotToContainer(new Slot(tileentity, 1, 61, 43));
		addSlotToContainer(new SlotFurnace(inventory.player, tileentity, 2, 130, 33));
		addSlotToContainer(new Slot(tileentity, 3, 31, 20));
		addSlotToContainer(new Slot(tileentity, 4, 51, 20));
		addUpgradeSlots(tileentity, 51, 40);
		for (int i = 0; i < 3; i++) {
			for (int j = 0; j < 9; j++) {
				addSlotToContainer(new Slot(inventory, j + i * 9 + 9, 8 + j * 18, 92 + i * 18));
			}
		}
		for (int i = 0; i < 9; i++) {
			addSlotToContainer(new Slot(inventory, i, 8 + i * 18, 150));
		}
	}
}
