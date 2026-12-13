package nc.container.machine;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import nc.crafting.machine.EnricherRecipes;
import nc.tile.machine.TileEnricher;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.Slot;

/** GUI container for the Enricher's item slot, fluid tanks and upgrades. */
public class ContainerEnricher extends ContainerMachineBase {

	private int lastInputFluid = -1;
	private int lastOutputFluid = -1;
	private final TileEnricher enricher;

	public ContainerEnricher(InventoryPlayer inventory, TileEnricher tile) {
		super(inventory, tile, EnricherRecipes.instance());
		enricher = tile;
		addSlotToContainer(new Slot(tile, 0, 46, 35));
		addSlotToContainer(new UpgradeSlot(tile, 1, 132, 64));
		addSlotToContainer(new UpgradeSlot(tile, 2, 152, 64));
		for (int row = 0; row < 3; row++) {
			for (int col = 0; col < 9; col++) {
				addSlotToContainer(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
			}
		}
		for (int col = 0; col < 9; col++) {
			addSlotToContainer(new Slot(inventory, col, 8 + col * 18, 142));
		}
	}

	@Override
	public void detectAndSendChanges() {
		super.detectAndSendChanges();
		for (int i = 0; i < crafters.size(); i++) {
			ICrafting crafter = (ICrafting) crafters.get(i);
			if (lastInputFluid != enricher.inputFluid) {
				crafter.sendProgressBarUpdate(this, 300, enricher.inputFluid);
				crafter.sendProgressBarUpdate(this, 301, enricher.inputFluid >> 16);
			}
			if (lastOutputFluid != enricher.outputFluid) {
				crafter.sendProgressBarUpdate(this, 302, enricher.outputFluid);
				crafter.sendProgressBarUpdate(this, 303, enricher.outputFluid >> 16);
			}
		}
		lastInputFluid = enricher.inputFluid;
		lastOutputFluid = enricher.outputFluid;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void updateProgressBar(int id, int value) {
		super.updateProgressBar(id, value);
		if (id == 300) lastInputFluid = upcastShort(value);
		if (id == 301) enricher.inputFluid = lastInputFluid | value << 16;
		if (id == 302) lastOutputFluid = upcastShort(value);
		if (id == 303) enricher.outputFluid = lastOutputFluid | value << 16;
	}
}
