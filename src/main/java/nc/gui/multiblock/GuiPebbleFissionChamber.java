package nc.gui.multiblock;

import nc.container.multiblock.ContainerPebbleFissionChamber;
import nc.tile.multiblock.TilePebbleFissionChamber;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;

/** Fuel inventory screen for one Pebble Fission chamber. */
public class GuiPebbleFissionChamber extends GuiContainer {

	private static final ResourceLocation TEXTURE = new ResourceLocation("nc:textures/gui/multiblockPanel.png");

	public GuiPebbleFissionChamber(InventoryPlayer inventory, TilePebbleFissionChamber chamber) {
		super(new ContainerPebbleFissionChamber(inventory, chamber));
		xSize = 176;
		ySize = 166;
	}

	@Override
	protected void drawGuiContainerBackgroundLayer(float partial, int mouseX, int mouseY) {
		mc.getTextureManager().bindTexture(TEXTURE);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);
	}

	@Override
	protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
		fontRendererObj.drawString(StatCollector.translateToLocal("container.pebble_fission_chamber"), 8, 6, 0x404040);
		fontRendererObj.drawString(StatCollector.translateToLocal("gui.pebble_fission_chamber.fuel"), 8, 24, 0x404040);
		fontRendererObj.drawString(StatCollector.translateToLocal("gui.pebble_fission_chamber.output"), 103, 24, 0x404040);
		fontRendererObj.drawString(StatCollector.translateToLocal("container.inventory"), 8, ySize - 96 + 2, 0x404040);
	}
}
