package nc.gui.machine;

import nc.container.machine.ContainerExtractor;
import nc.tile.machine.TileExtractor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;

import org.lwjgl.opengl.GL11;

/**
 * Интерфейс экстрактора. Энергии машина не требует, поэтому шкала показывает
 * только ход процесса.
 */
public class GuiExtractor extends GuiContainer {

	public static final ResourceLocation texture = new ResourceLocation("nc:textures/gui/hastener.png");

	public TileExtractor extractor;

	public GuiExtractor(InventoryPlayer inventoryPlayer, TileExtractor entity) {
		super(new ContainerExtractor(inventoryPlayer, entity));
		this.extractor = entity;
		this.xSize = 176;
		this.ySize = 166;
	}

	@Override
	public void drawGuiContainerForegroundLayer(int par1, int par2) {
		String name = StatCollector.translateToLocal("tile.extractorIdle.name");
		this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
	}

	@Override
	public void drawGuiContainerBackgroundLayer(float f, int i, int j) {
		GL11.glColor4f(1F, 1F, 1F, 1F);
		Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);

		int k = (int) Math.ceil(this.extractor.cookTime * (23 + this.extractor.speedUpgrade / 3) / this.extractor.getProcessTime);
		drawTexturedModalRect(guiLeft + 79, guiTop + 34, 176, 14, k + 1, 16);
	}
}
