package nc.container.machine;

import nc.crafting.machine.FuelReprocessorRecipes;
import nc.tile.machine.TileFuelReprocessor;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.inventory.SlotFurnace;

/** Fuel reprocessor container: one input, eight outputs, two upgrades and player inventory. */
public class ContainerFuelReprocessor extends ContainerMachineBase {

	private static final int[][] OUTPUT_POSITIONS = {
		{116, 17}, {134, 35}, {116, 53}, {152, 35},
		{134, 17}, {152, 17}, {134, 53}, {152, 53}
	};

	public ContainerFuelReprocessor(InventoryPlayer inventory, TileFuelReprocessor tile) {
		super(inventory, tile, FuelReprocessorRecipes.instance());
		addSlotToContainer(new Slot(tile, 0, 44, 35));
		for (int i = 0; i < OUTPUT_POSITIONS.length; i++) {
			addSlotToContainer(new SlotFurnace(inventory.player, tile, i + 1,
				OUTPUT_POSITIONS[i][0], OUTPUT_POSITIONS[i][1]));
		}
		addSlotToContainer(new ContainerMachineBase.UpgradeSlot(tile, 9, 80, 62));
		addSlotToContainer(new ContainerMachineBase.UpgradeSlot(tile, 10, 98, 62));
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
