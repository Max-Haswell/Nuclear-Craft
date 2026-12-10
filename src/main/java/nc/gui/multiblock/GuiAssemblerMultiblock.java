package nc.gui.multiblock;

import nc.container.multiblock.ContainerAssemblerMultiblock;
import nc.tile.multiblock.TileAssemblerMultiblock;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;

/** Интерфейс мультиблок-сборщика: прогресс, ядра, выход. */
public class GuiAssemblerMultiblock extends GuiContainer {

	private static final ResourceLocation TEXTURE = new ResourceLocation("nc:textures/gui/heatExchanger.png");

	private final TileAssemblerMultiblock tile;

	public GuiAssemblerMultiblock(InventoryPlayer inventory, TileAssemblerMultiblock tile) {
		super(new ContainerAssemblerMultiblock(inventory, tile));
		this.tile = tile;
		this.xSize = 176;
		this.ySize = 166;
	}

	protected void drawGuiContainerBackgroundLayer(float partial, int mouseX, int mouseY) {
		mc.getTextureManager().bindTexture(TEXTURE);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);
		int width = tile.processTime <= 0 ? 0 : (int) (24F * tile.progress / tile.processTime);
		drawTexturedModalRect(guiLeft + 66, guiTop + 35, 176, 0, width + 1, 16);
	}

	protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
		boolean built = tile.isComplete();
		int color = built ? -1 : 15597568;
		fontRendererObj.drawString(tile.getBlockType().getLocalizedName(), 8, 6, color);
		if (!built) {
			String problem = tile.problem == null || tile.problem.isEmpty()
				? "nc.multiblock.problem.casing" : tile.problem;
			fontRendererObj.drawString(StatCollector.translateToLocal(problem), 8, 20, 15597568);
			return;
		}
		fontRendererObj.drawString(StatCollector.translateToLocal("gui.assembler.cores") + ": " + tile.cores
			+ " (x" + tile.outputMultiplier() + ")", 8, 20, color);
		fontRendererObj.drawString(StatCollector.translateToLocal("gui.distiller.time") + ": " + tile.processTime + " "
			+ StatCollector.translateToLocal("gui.ticks"), 8, 32, color);
		fontRendererObj.drawString(tile.storage.getEnergyStored() + " RF", 8, 56, color);
	}
}
