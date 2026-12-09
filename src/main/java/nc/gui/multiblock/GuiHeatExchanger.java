package nc.gui.multiblock;

import nc.container.multiblock.ContainerHeatExchanger;
import nc.tile.multiblock.TileHeatExchanger;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;

import org.lwjgl.opengl.GL11;

/**
 * Экран теплообменника.
 *
 * Как у реактора: пока структура не собрана, вместо размеров показывается
 * причина, а полоски энергии и пара гаснут. Когда корпус собран, видно
 * размер полости, запас пара и выработку.
 */
public class GuiHeatExchanger extends GuiContainer {
	
	public static final ResourceLocation bground = new ResourceLocation("nc:textures/gui/heatExchanger.png");
	
	public TileHeatExchanger entity;
	
	public GuiHeatExchanger(InventoryPlayer inventoryPlayer, TileHeatExchanger entity) {
		super(new ContainerHeatExchanger(inventoryPlayer, entity));
		this.entity = entity;
		this.xSize = 176;
		this.ySize = 166;
	}
	
	public void drawGuiContainerForegroundLayer(int par1, int par2) {
		boolean built = this.entity.complete == 1;
		String title = built
			? (this.entity.x1 - this.entity.x0 - 1) + "x" + (this.entity.y1 - this.entity.y0 - 1) + "x" + (this.entity.z1 - this.entity.z0 - 1) + " " + StatCollector.translateToLocal("gui.heatExchanger")
			: this.entity.problem;
		this.fontRendererObj.drawString(title, 8, 6, built ? -1 : 15597568);
		String power = this.entity.generation + " RF/t";
		this.fontRendererObj.drawString(power, 8, 20, built ? -1 : 15597568);
		String steam = this.entity.tank.getFluidAmount() + " / " + TileHeatExchanger.TANK_CAPACITY + " mB";
		this.fontRendererObj.drawString(steam, 8, 32, built ? -1 : 15597568);
		String energy = this.entity.storage.getEnergyStored() + " RF";
		this.fontRendererObj.drawString(energy, 8, 44, built ? -1 : 15597568);
		String water = StatCollector.translateToLocal("gui.condensate") + ": " + this.entity.waterTank.getFluidAmount() + " mB";
		this.fontRendererObj.drawString(water, 8, 56, built ? -1 : 15597568);
		// Нагрев контура: с ним связан КПД, поэтому строка важнее запаса пара.
		String heat = StatCollector.translateToLocal("gui.heat") + ": " + this.entity.heatPercent() + "%"
			+ " (" + StatCollector.translateToLocal("gui.efficiency") + " " + this.entity.efficiencyPercent() + "%)";
		this.fontRendererObj.drawString(heat, 8, 68, built ? 0xFFAA00 : 15597568);
	}
	
	protected void drawGuiContainerBackgroundLayer(float var1, int var2, int var3) {
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		Minecraft.getMinecraft().getTextureManager().bindTexture(bground);
		this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
		// Полоски гаснут, пока корпус не собран: так видно, что прогресса нет.
		int dim = this.entity.completeBoolean() ? 0 : 60;
		int steam = this.entity.tank.getFluidAmount() * 60 / TileHeatExchanger.TANK_CAPACITY;
		if (!this.entity.completeBoolean()) steam = 0;
		this.drawTexturedModalRect(this.guiLeft + 8, this.guiTop + 6 + 60 - steam, 176, 3 + 60 - steam + dim, 16, steam);
		int energy = this.entity.storage.getEnergyStored() * 60 / TileHeatExchanger.CAPACITY;
		if (!this.entity.completeBoolean()) energy = 0;
		this.drawTexturedModalRect(this.guiLeft + 176 - 24, this.guiTop + 6 + 60 - energy, 176, 3 + 60 - energy + dim, 16, energy);
	}
}
