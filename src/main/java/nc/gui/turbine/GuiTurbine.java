package nc.gui.turbine;

import nc.container.turbine.ContainerTurbine;
import nc.tile.turbine.TileTurbine;
import nc.turbine.TurbineShaft;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;

import org.lwjgl.opengl.GL11;

/**
 * Экран турбины. Показывает выработку, обороты и длину вала, а полоска
 * энергии растёт вместе с буфером.
 */
public class GuiTurbine extends GuiContainer {
	
	public static final ResourceLocation bground = new ResourceLocation("nc:textures/gui/reactionGenerator.png");
	
	public TileTurbine entity;
	
	public GuiTurbine(InventoryPlayer inventoryPlayer, TileTurbine entity) {
		super(new ContainerTurbine(inventoryPlayer, entity));
		this.entity = entity;
		this.xSize = 176;
		this.ySize = 166;
	}
	
	public void drawGuiContainerForegroundLayer(int par1, int par2) {
		String name = StatCollector.translateToLocal("tile.turbineIdle.name");
		this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
		String power = this.entity.generation + " RF/t";
		this.fontRendererObj.drawString(power, this.xSize / 2 - this.fontRendererObj.getStringWidth(power) / 2, 46, -1);
		String speed = this.entity.rpm + " RPM";
		this.fontRendererObj.drawString(speed, this.xSize / 2 - this.fontRendererObj.getStringWidth(speed) / 2, 62, 4210752);
		String blades = this.entity.blades + "/" + TurbineShaft.MAX_LENGTH;
		this.fontRendererObj.drawString(blades, this.xSize - 26 - this.fontRendererObj.getStringWidth(blades), 20, 4210752);
		String steam = this.entity.tank.getFluidAmount() + " mB";
		this.fontRendererObj.drawString(steam, 28, 22, 4210752);
	}
	
	protected void drawGuiContainerBackgroundLayer(float var1, int var2, int var3) {
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		Minecraft.getMinecraft().getTextureManager().bindTexture(bground);
		this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
		int k = this.entity.storage.getEnergyStored() * 64 / TileTurbine.CAPACITY;
		this.drawTexturedModalRect(this.guiLeft + 56, this.guiTop + 57, 176, 153, k, 23);
		// Уровень пара в баке: полоска той же текстуры, но выше.
		int steam = this.entity.tank.getFluidAmount() * 50 / TileTurbine.TANK_CAPACITY;
		if (steam > 0) {
			this.drawTexturedModalRect(this.guiLeft + 8, this.guiTop + 22 + 50 - steam, 176, 3 + 74 - steam, 10, steam);
		}
	}
}
