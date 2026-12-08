package nc.gui.machine;

import nc.container.machine.ContainerManufactory;
import nc.tile.machine.TileManufactory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;

import org.lwjgl.opengl.GL11;

public class GuiManufactory extends GuiContainer {
	
	// Раскладка слотов совпадает с хастенером, поэтому его текстура подходит
	// как есть: вход, выход, два слота апгрейдов и полоса энергии.
	public static final ResourceLocation texture = new ResourceLocation("nc:textures/gui/hastener.png");
	
	public TileManufactory manufactory;
	
	public GuiManufactory(InventoryPlayer inventoryPlayer, TileManufactory entity) {
		super(new ContainerManufactory(inventoryPlayer, entity));
		this.manufactory = entity;
		this.xSize = 176;
		this.ySize = 166;
	}
	
	public void drawGuiContainerForegroundLayer(int par1, int par2) {
		String name = StatCollector.translateToLocal("tile.manufactoryIdle.name");
		this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
		this.fontRendererObj.drawString(manufactory.energy + " RF", 28, this.ySize - 94, 4210752);
	}
	
	public void drawGuiContainerBackgroundLayer(float f, int i, int j) {
		GL11.glColor4f(1F, 1F, 1F, 1F);
		Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);
		
		int k = (int) Math.ceil(this.manufactory.cookTime * 24 / this.manufactory.getProcessTime);
		drawTexturedModalRect(guiLeft + 79, guiTop + 34, 176, 14, k + 1, 16);
		
		int e = manufactory.energy * 74 / 250000;
		drawTexturedModalRect(guiLeft + 8, guiTop + 6 + 74 - e, 176, 31 + 74 - e, 16, e);
	}
}
