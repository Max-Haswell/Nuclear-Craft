package nc.gui.generator;

import nc.container.generator.ContainerDecayGenerator;
import nc.tile.generator.TileDecayGenerator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;

import org.lwjgl.opengl.GL11;

/**
 * Экран генератора распада. Текстура взята у генератора реакции: сетка
 * слотов и полоса энергии у них одинаковые.
 */
public class GuiDecayGenerator extends GuiContainer {
	
	public static final ResourceLocation bground = new ResourceLocation("nc:textures/gui/reactionGenerator.png");
	
	public TileDecayGenerator entity;
	
	public GuiDecayGenerator(InventoryPlayer inventoryPlayer, TileDecayGenerator entity) {
		super(new ContainerDecayGenerator(inventoryPlayer, entity));
		this.entity = entity;
		this.xSize = 176;
		this.ySize = 166;
	}
	
	public void drawGuiContainerForegroundLayer(int par1, int par2) {
		String name = StatCollector.translateToLocal("tile.decayGeneratorIdle.name");
		this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
		String power = this.entity.energy + " RF";
		this.fontRendererObj.drawString(power, this.xSize / 2 - this.fontRendererObj.getStringWidth(power) / 2, 60, -1);
		if (this.entity.totalTime > 0) {
			String left = (100 - this.entity.decayTime * 100 / this.entity.totalTime) + "%";
			this.fontRendererObj.drawString(left, 69 - this.fontRendererObj.getStringWidth(left) / 2, 46, 4210752);
		}
	}
	
	protected void drawGuiContainerBackgroundLayer(float var1, int var2, int var3) {
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		Minecraft.getMinecraft().getTextureManager().bindTexture(bground);
		this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
		int k = this.entity.energy * 64 / 40000;
		this.drawTexturedModalRect(this.guiLeft + 56, this.guiTop + 57, 176, 153, k, 23);
		if (this.entity.totalTime > 0) {
			int done = (this.entity.totalTime - this.entity.decayTime) * 74 / this.entity.totalTime;
			this.drawTexturedModalRect(this.guiLeft + 8, this.guiTop + 6 + 74 - done, 176, 3 + 74 - done, 44, done);
		}
	}
}
