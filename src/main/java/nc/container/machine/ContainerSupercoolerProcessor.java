package nc.container.machine;

import nc.crafting.machine.SupercoolerProcessorRecipes;
import nc.tile.machine.TileSupercoolerProcessor;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.inventory.SlotFurnace;

public class ContainerSupercoolerProcessor extends ContainerMachineBase {
	
	public ContainerSupercoolerProcessor(InventoryPlayer inventory, TileSupercoolerProcessor tileentity) {
		super(inventory, tileentity, SupercoolerProcessorRecipes.instance());
		addSlotToContainer(new Slot(tileentity, 0, 41, 43));
		addSlotToContainer(new SlotFurnace(inventory.player, tileentity, 1, 130, 33));
		addSlotToContainer(new Slot(tileentity, 2, 31, 20));
		addSlotToContainer(new Slot(tileentity, 3, 51, 20));
		addUpgradeSlots(tileentity, 51, 40);
		for (int i = 0; i < 3; i++) {
			for (int j = 0; j < 9; j++) {
				addSlotToContainer(new Slot(inventory, j + i * 9 + 9, 8 + j * 18, 84 + i * 18));
			}
		}
		for (int i = 0; i < 9; i++) {
			addSlotToContainer(new Slot(inventory, i, 8 + i * 18, 142));
		}
	}
}
