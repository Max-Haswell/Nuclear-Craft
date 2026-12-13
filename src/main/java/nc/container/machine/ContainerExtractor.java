package nc.container.machine;

import nc.crafting.machine.ExtractorRecipes;
import nc.tile.machine.TileExtractor;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.inventory.SlotFurnace;

/** Extractor container with one item input/output and two upgrade slots. */
public class ContainerExtractor extends ContainerMachineFluidOut {

	public ContainerExtractor(InventoryPlayer inventory, TileExtractor tile) {
		super(inventory, tile, ExtractorRecipes.instance());
		addSlotToContainer(new Slot(tile, 0, 53, 35));
		addSlotToContainer(new SlotFurnace(inventory.player, tile, 1, 108, 35));
		addUpgradeSlots(tile, 108, 55);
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
