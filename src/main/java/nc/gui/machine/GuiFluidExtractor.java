package nc.gui.machine;

import nc.container.machine.ContainerFluidExtractor;
import nc.tile.machine.TileFluidExtractor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;

import org.lwjgl.opengl.GL11;

public class GuiFluidExtractor extends GuiContainer {
	
	// Раскладка совпадает с экстрактором гелия: слоты и бак на том же месте.
	public static final ResourceLocation texture = new ResourceLocation("nc:textures/gui/heliumExtractor.png");
	
	public TileFluidExtractor extractor;
	
	public GuiFluidExtractor(InventoryPlayer inventoryPlayer, TileFluidExtractor entity) {
		super(new ContainerFluidExtractor(inventoryPlayer, entity));
		this.extractor = entity;
		this.xSize = 176;
		this.ySize = 166;
	}
	
	public void drawGuiContainerForegroundLayer(int par1, int par2) {
		String name = StatCollector.translateToLocal("tile.fluidExtractorIdle.name");
		this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
		this.fontRendererObj.drawString(extractor.energy + " RF", 28, this.ySize - 94, 4210752);
		this.fontRendererObj.drawString(extractor.fluid + " mB", 149 - this.fontRendererObj.getStringWidth(extractor.fluid + " mB"), this.ySize - 94, 4210752);
	}
	
	public void drawGuiContainerBackgroundLayer(float f, int i, int j) {
		GL11.glColor4f(1F, 1F, 1F, 1F);
		Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);
		
		int k = (int) Math.ceil(this.extractor.cookTime * (23 + this.extractor.speedUpgrade / 3) / this.extractor.getProcessTime);
		drawTexturedModalRect(guiLeft + 76, guiTop + 34, 176, 14, k + 1, 16);
		
		int e = extractor.energy * 74 / 250000;
		drawTexturedModalRect(guiLeft + 8, guiTop + 6 + 74 - e, 176, 31 + 74 - e, 16, e);
		
		int fl = extractor.fluid * 74 / 16000;
		drawTexturedModalRect(guiLeft + 152, guiTop + 6 + 74 - fl, 192, 31 + 74 - fl, 16, fl);
	}
}
