package nc.container.machine;

import nc.crafting.machine.FuelReprocessorRecipes;
import nc.tile.machine.TileFuelReprocessor;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.inventory.SlotFurnace;

/**
 * Контейнер репроцессора отработавшего топлива: один вход, четыре выхода,
 * два слота апгрейдов и инвентарь игрока.
 */
public class ContainerFuelReprocessor extends ContainerMachineBase {

	public ContainerFuelReprocessor(InventoryPlayer inventory, TileFuelReprocessor tile) {
		super(inventory, tile, FuelReprocessorRecipes.instance());
		addSlotToContainer(new Slot(tile, 0, 44, 35));
		addSlotToContainer(new SlotFurnace(inventory.player, tile, 1, 116, 17));
		addSlotToContainer(new SlotFurnace(inventory.player, tile, 2, 134, 35));
		addSlotToContainer(new SlotFurnace(inventory.player, tile, 3, 116, 53));
		addSlotToContainer(new SlotFurnace(inventory.player, tile, 4, 152, 35));
		addSlotToContainer(new Slot(tile, 5, 8, 62));
		addSlotToContainer(new Slot(tile, 6, 26, 62));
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
