package nc.gui.machine;

import nc.container.machine.ContainerFuelReprocessor;
import nc.tile.machine.TileFuelReprocessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;

import org.lwjgl.opengl.GL11;

/**
 * Интерфейс репроцессора отработавшего топлива.
 *
 * Рисуется на стандартной текстуре машины: содержимое — только шкала энергии
 * и индикатор процесса, поэтому отдельный фон не нужен.
 */
public class GuiFuelReprocessor extends GuiContainer {

	public static final ResourceLocation texture = new ResourceLocation("nc:textures/gui/hastener.png");

	public TileFuelReprocessor reprocessor;

	public GuiFuelReprocessor(InventoryPlayer inventoryPlayer, TileFuelReprocessor entity) {
		super(new ContainerFuelReprocessor(inventoryPlayer, entity));
		this.reprocessor = entity;
		this.xSize = 176;
		this.ySize = 166;
	}

	@Override
	public void drawGuiContainerForegroundLayer(int par1, int par2) {
		String name = StatCollector.translateToLocal("tile.fuelReprocessorIdle.name");
		this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
		this.fontRendererObj.drawString(reprocessor.energy + " RF", 28, this.ySize - 94, 4210752);
	}

	@Override
	public void drawGuiContainerBackgroundLayer(float f, int i, int j) {
		GL11.glColor4f(1F, 1F, 1F, 1F);
		Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);

		int k = (int) Math.ceil(this.reprocessor.cookTime * (23 + this.reprocessor.speedUpgrade / 3) / this.reprocessor.getProcessTime);
		drawTexturedModalRect(guiLeft + 79, guiTop + 34, 176, 14, k + 1, 16);

		int e = reprocessor.energy * 74 / 250000;
		drawTexturedModalRect(guiLeft + 8, guiTop + 6 + 74 - e, 176, 31 + 74 - e, 16, e);
	}
}
