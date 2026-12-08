package nc.container.machine;

import nc.crafting.machine.ExtractorRecipes;
import nc.tile.machine.TileExtractor;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.inventory.SlotFurnace;

/**
 * Контейнер экстрактора: один вход, один выход, два слота апгрейдов и
 * инвентарь игрока.
 */
public class ContainerExtractor extends ContainerMachineBase {

	public ContainerExtractor(InventoryPlayer inventory, TileExtractor tile) {
		super(inventory, tile, ExtractorRecipes.instance());
		addSlotToContainer(new Slot(tile, 0, 50, 35));
		addSlotToContainer(new SlotFurnace(inventory.player, tile, 1, 110, 35));
		addSlotToContainer(new Slot(tile, 2, 8, 62));
		addSlotToContainer(new Slot(tile, 3, 26, 62));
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
