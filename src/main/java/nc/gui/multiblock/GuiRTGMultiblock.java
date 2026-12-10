package nc.gui.multiblock;

import nc.container.multiblock.ContainerMultiblockSimple;
import nc.tile.multiblock.TileRTGMultiblock;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;

/** Интерфейс мультиблока РИТЭГ: число генераторов, выработка и заряд пула. */
public class GuiRTGMultiblock extends GuiContainer {

	private static final ResourceLocation TEXTURE = new ResourceLocation("nc:textures/gui/heatExchanger.png");

	private final TileRTGMultiblock tile;

	public GuiRTGMultiblock(InventoryPlayer inventory, TileRTGMultiblock tile) {
		super(new ContainerMultiblockSimple(inventory));
		this.tile = tile;
		this.xSize = 176;
		this.ySize = 166;
	}

	protected void drawGuiContainerBackgroundLayer(float partial, int mouseX, int mouseY) {
		mc.getTextureManager().bindTexture(TEXTURE);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);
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
		fontRendererObj.drawString(StatCollector.translateToLocal("gui.rtg.rtgs") + ": " + tile.rtgs, 8, 20, color);
		fontRendererObj.drawString(StatCollector.translateToLocal("gui.rtg.generation") + ": " + tile.generation + " RF/t", 8, 32, color);
		fontRendererObj.drawString(StatCollector.translateToLocal("gui.rtg.stored") + ": "
			+ tile.storage.getEnergyStored() + " / " + tile.storage.getMaxEnergyStored() + " RF", 8, 44, color);
	}
}
