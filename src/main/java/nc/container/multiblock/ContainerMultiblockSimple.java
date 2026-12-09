package nc.container.multiblock;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;

/**
 * Пустой контейнер мультиблока: только инвентарь игрока.
 *
 * У турбины и солевого реактора нет предметных слотов — всё, с чем они
 * работают, лежит в корпусе блоками. Поэтому интерфейс показывает состояние
 * и инвентарь, а переносить предметы между слотом и машиной не нужно.
 */
public class ContainerMultiblockSimple extends Container {

	public ContainerMultiblockSimple(InventoryPlayer inventory) {
		for (int i = 0; i < 3; i++) {
			for (int j = 0; j < 9; j++) {
				addSlotToContainer(new Slot(inventory, j + i * 9 + 9, 8 + j * 18, 84 + i * 18));
			}
		}
		for (int i = 0; i < 9; i++) {
			addSlotToContainer(new Slot(inventory, i, 8 + i * 18, 142));
		}
	}

	public boolean canInteractWith(EntityPlayer player) {
		return true;
	}
}
