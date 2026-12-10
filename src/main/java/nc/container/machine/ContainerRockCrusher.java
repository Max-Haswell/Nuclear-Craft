package nc.container.machine;

import nc.crafting.machine.RockCrusherRecipes;
import nc.tile.machine.TileRockCrusher;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.inventory.SlotFurnace;

/**
 * Слоты дробилки камня. Раскладка взята у электролизёра: один вход слева,
 * до четырёх выходов справа и два слота апгрейдов сверху. Своя текстура не
 * нужна — фон полностью совпадает, а новый рисунок пришлось бы рисовать с нуля.
 */
public class ContainerRockCrusher extends ContainerMachineBase {
	
	public ContainerRockCrusher(InventoryPlayer inventory, TileRockCrusher tileentity) {
		super(inventory, tileentity, RockCrusherRecipes.instance());
		addSlotToContainer(new Slot(tileentity, 0, 41, 43));
		addSlotToContainer(new SlotFurnace(inventory.player, tileentity, 1, 130, 33));
		addSlotToContainer(new SlotFurnace(inventory.player, tileentity, 2, 150, 33));
		addSlotToContainer(new SlotFurnace(inventory.player, tileentity, 3, 130, 53));
		addSlotToContainer(new Slot(tileentity, 4, 31, 20));
		addSlotToContainer(new Slot(tileentity, 5, 51, 20));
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
