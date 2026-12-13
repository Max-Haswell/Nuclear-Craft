package nc.gui.machine;

import nc.container.machine.ContainerChemicalReactor;
import nc.tile.machine.TileChemicalReactor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;

import org.lwjgl.opengl.GL11;

public class GuiChemicalReactor extends GuiContainer {
	
	// Электролизёр уже имеет нужную раскладку (вход слева, четыре выхода
	// справа, апгрейды сверху), поэтому его текстура годится как есть.
	public static final ResourceLocation texture = new ResourceLocation("nc:textures/gui/electrolyser.png");
	
	public TileChemicalReactor tile;
	
	public GuiChemicalReactor(InventoryPlayer inventoryPlayer, TileChemicalReactor entity) {
		super(new ContainerChemicalReactor(inventoryPlayer, entity));
		this.tile = entity;
		this.xSize = 176;
		this.ySize = 174;
	}
	
	public void drawGuiContainerForegroundLayer(int par1, int par2) {
		String name = StatCollector.translateToLocal("tile.chemicalReactorIdle.name");
		this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
		this.fontRendererObj.drawString(tile.energy + " RF", 28, this.ySize - 94, 4210752);
		String input = StatCollector.translateToLocal("nc.gui.fluid_in");
		String output = StatCollector.translateToLocal("nc.gui.fluid_out");
		String fluids = input + " " + tile.inputFluid[0] + "/" + tile.inputFluid[1] + "  " + output + " "
			+ tile.outputFluid[0] + "/" + tile.outputFluid[1] + " mB";
		this.fontRendererObj.drawString(fluids, 4, 76, 4210752);
	}
	
	public void drawGuiContainerBackgroundLayer(float f, int i, int j) {
		GL11.glColor4f(1F, 1F, 1F, 1F);
		Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);
		
		int k = (int) Math.ceil(this.tile.cookTime * 24 / this.tile.getProcessTime);
		drawTexturedModalRect(guiLeft + 79, guiTop + 34, 176, 14, k + 1, 16);
		
		int e = tile.energy * 74 / 250000;
		drawTexturedModalRect(guiLeft + 8, guiTop + 6 + 74 - e, 176, 31 + 74 - e, 16, e);
	}
}
