package nc.gui.multiblock;

import nc.container.multiblock.ContainerInfiltrator;
import nc.tile.multiblock.TileInfiltratorMultiblock;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;

/**
 * Интерфейс инфильтратора: камеры, нагреватели, давление и прогресс.
 * Раскладка общая с остальными мультиблоками порта.
 */
public class GuiInfiltrator extends GuiContainer {

	private static final ResourceLocation TEXTURE = new ResourceLocation("nc:textures/gui/heatExchanger.png");

	private final TileInfiltratorMultiblock tile;

	public GuiInfiltrator(InventoryPlayer inventory, TileInfiltratorMultiblock tile) {
		super(new ContainerInfiltrator(inventory, tile));
		this.tile = tile;
		this.xSize = 176;
		this.ySize = 166;
	}

	protected void drawGuiContainerBackgroundLayer(float partial, int mouseX, int mouseY) {
		mc.getTextureManager().bindTexture(TEXTURE);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);
		int width = tile.processTime <= 0 ? 0 : Math.max(0, Math.min(24, (int) (24F * tile.progress / tile.processTime)));
		drawTexturedModalRect(guiLeft + 66, guiTop + 35, 176, 0, width + 1, 16);
	}

	protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
		boolean built = tile.isComplete();
		int color = built ? -1 : 15597568;
		fontRendererObj.drawString(tile.getBlockType().getLocalizedName(), 8, 6, color);
		if (!built) {
			String problem = tile.problem == null || tile.problem.isEmpty()
				? "nc.multiblock.problem.casing" : tile.problem;
			fontRendererObj.drawString(StatCollector.translateToLocal(problem), 8, 18, 15597568);
			return;
		}
		fontRendererObj.drawString(StatCollector.translateToLocal("gui.infiltrator.chambers") + ": " + tile.chambers, 8, 18, color);
		fontRendererObj.drawString(StatCollector.translateToLocal("gui.infiltrator.heating") + ": " + tile.heatingUnits, 8, 30, color);
		// Заполнение бака и эффективность газа в нём — разные величины:
		// бак можно залить доверху плохим газом (азот 0,8) и наоборот.
		fontRendererObj.drawString(StatCollector.translateToLocal("gui.infiltrator.pressure") + ": " + tile.pressurePercent + "%", 8, 42, color);
		fontRendererObj.drawString(StatCollector.translateToLocal("gui.infiltrator.gas_efficiency") + ": " + tile.pressureEfficiencyPercent + "%", 8, 54, color);
		fontRendererObj.drawString(StatCollector.translateToLocal("gui.infiltrator.time") + ": " + tile.processTime, 8, 66, color);
		fontRendererObj.drawString(tile.storage.getEnergyStored() + " RF", 8, 78, color);
	}
}
