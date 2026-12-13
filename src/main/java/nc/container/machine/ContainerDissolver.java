package nc.container.machine;

import nc.crafting.machine.DissolverRecipes;
import nc.tile.machine.TileDissolver;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.inventory.SlotFurnace;
import net.minecraft.item.ItemStack;

public class ContainerDissolver extends ContainerMachineFluidIn {
	
	public ContainerDissolver(InventoryPlayer inventory, TileDissolver tileentity) {
		super(inventory, tileentity, DissolverRecipes.instance());
		addSlotToContainer(new Slot(tileentity, 0, 53, 35));
		addSlotToContainer(new SlotFurnace(inventory.player, tileentity, 1, 108, 35));
		addUpgradeSlots(tileentity, 108, 55);
		for (int i = 0; i < 3; i++) {
			for (int j = 0; j < 9; j++) {
				addSlotToContainer(new Slot(inventory, j + i * 9 + 9, 8 + j * 18, 84 + i * 18));
			}
		}
		for (int i = 0; i < 9; i++) {
			addSlotToContainer(new Slot(inventory, i, 8 + i * 18, 142));
		}
	}

	@Override
	protected boolean validMachineInput(ItemStack stack) {
		return super.validMachineInput(stack) || DissolverRecipes.instance().isFluidItemInput(stack);
	}
}
