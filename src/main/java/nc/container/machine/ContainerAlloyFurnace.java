package nc.container.machine;

import nc.crafting.machine.AlloyFurnaceRecipes;
import nc.tile.machine.TileAlloyFurnace;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.inventory.SlotFurnace;

public class ContainerAlloyFurnace extends ContainerMachineBase {
	
	public ContainerAlloyFurnace(InventoryPlayer inventory, TileAlloyFurnace tileentity) {
		super(inventory, tileentity, AlloyFurnaceRecipes.instance());
		addSlotToContainer(new Slot(tileentity, 0, 56, 17));
		addSlotToContainer(new Slot(tileentity, 1, 56, 53));
		addSlotToContainer(new SlotFurnace(inventory.player, tileentity, 2, 116, 35));
		addSlotToContainer(new Slot(tileentity, 3, 132, 64));
		addSlotToContainer(new Slot(tileentity, 4, 152, 64));
		addUpgradeSlots(tileentity, 152, 84);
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
