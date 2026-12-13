package nc.gui.machine;

import nc.container.machine.ContainerExtractor;
import nc.tile.machine.TileExtractor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import org.lwjgl.opengl.GL11;

/** Extractor interface with RF, process progress, and fluid-tank meters. */
public class GuiExtractor extends GuiContainer {

	public static final ResourceLocation texture = new ResourceLocation("nc:textures/gui/heliumExtractor.png");
	public final TileExtractor extractor;

	public GuiExtractor(InventoryPlayer inventoryPlayer, TileExtractor entity) {
		super(new ContainerExtractor(inventoryPlayer, entity));
		extractor = entity;
		xSize = 176;
		ySize = 166;
	}

	@Override
	public void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
		String name = StatCollector.translateToLocal("tile.extractorIdle.name");
		fontRendererObj.drawString(name, xSize / 2 - fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
		fontRendererObj.drawString(extractor.energy + " RF", 28, ySize - 94, 4210752);
		String amount = extractor.fluid + " mB";
		fontRendererObj.drawString(amount, 149 - fontRendererObj.getStringWidth(amount), ySize - 94, 4210752);
	}

	@Override
	public void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
		GL11.glColor4f(1F, 1F, 1F, 1F);
		Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);

		int progress = (int) Math.ceil(extractor.cookTime * (23 + extractor.speedUpgrade / 3) / extractor.getProcessTime);
		drawTexturedModalRect(guiLeft + 76, guiTop + 34, 176, 14, Math.max(0, Math.min(24, progress + 1)), 16);

		int energy = extractor.energy * 74 / extractor.energyStorage.getMaxEnergyStored();
		drawTexturedModalRect(guiLeft + 8, guiTop + 80 - energy, 176, 105 - energy, 16, energy);

		int fluid = extractor.fluid * 74 / TileExtractor.TANK_CAPACITY;
		drawTexturedModalRect(guiLeft + 152, guiTop + 80 - fluid, 192, 105 - fluid, 16, fluid);
	}
}
