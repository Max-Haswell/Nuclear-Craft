package nc.gui.machine;

import nc.container.machine.ContainerRockCrusher;
import nc.tile.machine.TileRockCrusher;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;

import org.lwjgl.opengl.GL11;

public class GuiRockCrusher extends GuiContainer {
	
	// Раскладка совпадает с электролизёром, поэтому его текстура подходит как есть.
	public static final ResourceLocation texture = new ResourceLocation("nc:textures/gui/electrolyser.png");
	
	public TileRockCrusher crusher;
	
	public GuiRockCrusher(InventoryPlayer inventoryPlayer, TileRockCrusher entity) {
		super(new ContainerRockCrusher(inventoryPlayer, entity));
		this.crusher = entity;
		this.xSize = 176;
		this.ySize = 174;
	}
	
	public void drawGuiContainerForegroundLayer(int par1, int par2) {
		String name = StatCollector.translateToLocal("tile.rockCrusherIdle.name");
		this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
		this.fontRendererObj.drawString(crusher.energy + " RF", 28, this.ySize - 94, 4210752);
	}
	
	public void drawGuiContainerBackgroundLayer(float f, int i, int j) {
		GL11.glColor4f(1F, 1F, 1F, 1F);
		Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);
		
		int e = crusher.energy * 82 / 250000;
		drawTexturedModalRect(guiLeft + 8, guiTop + 6 + 82 - e, 176, 3 + 82 - e, 16, e);
		
		int k = (int) Math.ceil(this.crusher.cookTime * 70 / this.crusher.getProcessTime);
		drawTexturedModalRect(guiLeft + 59, guiTop + 32, 3, 174, k, 38);
	}
}
