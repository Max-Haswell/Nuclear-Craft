package nc.container.machine;

import nc.crafting.machine.SupercoolerProcessorRecipes;
import nc.tile.machine.TileSupercoolerProcessor;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.Slot;
import net.minecraft.inventory.SlotFurnace;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** GUI-контейнер жидкостного процессора Supercooler. */
public class ContainerSupercoolerProcessor extends ContainerMachineBase {

	private int lastInputFluid = -1;
	private int lastOutputFluid = -1;
	private final TileSupercoolerProcessor supercooler;

	public ContainerSupercoolerProcessor(InventoryPlayer inventory, TileSupercoolerProcessor tileentity) {
		super(inventory, tileentity, SupercoolerProcessorRecipes.instance());
		supercooler = tileentity;
		// Slots 0/1 remain in the container index for the machine inventory;
		// the input slot is visually a fluid tank and never accepts items.
		addSlotToContainer(new Slot(tileentity, 0, 56, 35));
		addSlotToContainer(new SlotFurnace(inventory.player, tileentity, 1, 112, 31));
		if (tileentity.hasUpgrades) {
			addSlotToContainer(new Slot(tileentity, 2, 132, 64));
			addSlotToContainer(new Slot(tileentity, 3, 152, 64));
		}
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
	public void detectAndSendChanges() {
		super.detectAndSendChanges();
		for (int i = 0; i < crafters.size(); i++) {
			ICrafting crafter = (ICrafting) crafters.get(i);
			if (lastInputFluid != supercooler.inputFluid) {
				crafter.sendProgressBarUpdate(this, 300, supercooler.inputFluid);
				crafter.sendProgressBarUpdate(this, 301, supercooler.inputFluid >> 16);
			}
			if (lastOutputFluid != supercooler.outputFluid) {
				crafter.sendProgressBarUpdate(this, 302, supercooler.outputFluid);
				crafter.sendProgressBarUpdate(this, 303, supercooler.outputFluid >> 16);
			}
		}
		lastInputFluid = supercooler.inputFluid;
		lastOutputFluid = supercooler.outputFluid;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void updateProgressBar(int id, int value) {
		super.updateProgressBar(id, value);
		if (id == 300) lastInputFluid = upcastShort(value);
		if (id == 301) supercooler.inputFluid = lastInputFluid | value << 16;
		if (id == 302) lastOutputFluid = upcastShort(value);
		if (id == 303) supercooler.outputFluid = lastOutputFluid | value << 16;
	}
}
