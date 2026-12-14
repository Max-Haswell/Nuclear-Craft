package nc.gui.multiblock;

import nc.container.multiblock.ContainerElectrolyserMulti;
import nc.tile.multiblock.TileElectrolyserMultiblock;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;

/** Интерфейс мультиблок-электролизёра: прогресс, электроды, энергия. */
public class GuiElectrolyserMulti extends GuiContainer {

	private static final ResourceLocation TEXTURE = new ResourceLocation("nc:textures/gui/heatExchanger.png");

	private final TileElectrolyserMultiblock tile;

	public GuiElectrolyserMulti(InventoryPlayer inventory, TileElectrolyserMultiblock tile) {
		super(new ContainerElectrolyserMulti(inventory, tile));
		this.tile = tile;
		this.xSize = 176;
		this.ySize = 166;
	}

	protected void drawGuiContainerBackgroundLayer(float partial, int mouseX, int mouseY) {
		mc.getTextureManager().bindTexture(TEXTURE);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);
		int width = tile.operationTime <= 0 ? 0 : Math.max(0, Math.min(24, (int) (24F * tile.progress / tile.operationTime)));
		drawTexturedModalRect(guiLeft + 56, guiTop + 35, 176, 0, width + 1, 16);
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
		fontRendererObj.drawString(StatCollector.translateToLocal("gui.electrolyser.electrodes") + ": " + tile.electrodes, 8, 20, color);
		fontRendererObj.drawString(StatCollector.translateToLocal("gui.electrolyser.diaphragms") + ": " + tile.diaphragms, 8, 44, color);
		fontRendererObj.drawString(StatCollector.translateToLocal("gui.distiller.time") + ": " + tile.operationTime + " "
			+ StatCollector.translateToLocal("gui.ticks"), 8, 32, color);
		fontRendererObj.drawString(StatCollector.translateToLocal("gui.electrolyser.cathodes") + ": " + tile.cathodes, 8, 56, color);
		fontRendererObj.drawString(StatCollector.translateToLocal("gui.electrolyser.anodes") + ": " + tile.anodes, 8, 68, color);
		fontRendererObj.drawString(StatCollector.translateToLocal("gui.electrolyser.electrode_efficiency") + ": "
			+ tile.electrodeEfficiencyPercent + "%", 8, 80, color);
		fontRendererObj.drawString(tile.storage.getEnergyStored() + " RF", 8, 92, color);
	}
}
