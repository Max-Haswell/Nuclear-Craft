package nc.gui.machine;

import nc.container.machine.ContainerAlloyFurnace;
import nc.tile.machine.TileAlloyFurnace;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;

import org.lwjgl.opengl.GL11;

public class GuiAlloyFurnace extends GuiContainer {
	
	public static final ResourceLocation texture = new ResourceLocation("nc:textures/gui/alloyFurnace.png");
	
	public TileAlloyFurnace furnace;
	
	public GuiAlloyFurnace(InventoryPlayer inventoryPlayer, TileAlloyFurnace entity) {
		super(new ContainerAlloyFurnace(inventoryPlayer, entity));
		this.furnace = entity;
		this.xSize = 176;
		this.ySize = 166;
	}
	
	public void drawGuiContainerForegroundLayer(int par1, int par2) {
		String name = StatCollector.translateToLocal("tile.alloyFurnaceIdle.name");
		this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
		this.fontRendererObj.drawString(furnace.energy + " RF", 28, this.ySize - 94, 4210752);
	}
	
	public void drawGuiContainerBackgroundLayer(float f, int i, int j) {
		GL11.glColor4f(1F, 1F, 1F, 1F);
		Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);
		
		int k = (int) Math.ceil(this.furnace.cookTime * 24 / this.furnace.getProcessTime);
		drawTexturedModalRect(guiLeft + 79, guiTop + 34, 176, 20, k + 1, 16);
		
		// Полоса энергии: рамка 8..24 по X и 6..80 по Y, спрайт заполнения
		// 16x82 лежит в правой части текстуры, начиная с (176, 40).
		// Заполняем 72 пиксела — столько остаётся внутри рамки по высоте.
		int e = furnace.energy * 72 / 250000;
		drawTexturedModalRect(guiLeft + 9, guiTop + 7 + 72 - e, 176, 40 + 82 - e, 16, e);
	}
}
