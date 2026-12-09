package nc.gui.multiblock;

import nc.container.multiblock.ContainerMultiblockSimple;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;

/**
 * Простой интерфейс мультиблока: состояние, объём полости и энергия.
 *
 * Текстура — та же, что у теплообменника: у турбины и солевого реактора
 * раскладка такая же (инвентарь снизу, показатели сверху), отличаются только
 * подписи.
 */
public class GuiMultiblockSimple extends GuiContainer {

	private static final ResourceLocation TEXTURE = new ResourceLocation("nc:textures/gui/heatExchanger.png");

	private final TileEntity tile;

	public GuiMultiblockSimple(ContainerMultiblockSimple container) {
		this(container, null);
	}

	public GuiMultiblockSimple(ContainerMultiblockSimple container, TileEntity tile) {
		super(container);
		this.tile = tile;
	}

	protected void drawGuiContainerBackgroundLayer(float partial, int mouseX, int mouseY) {
		mc.getTextureManager().bindTexture(TEXTURE);
		int x = guiLeft;
		int y = guiTop;
		drawTexturedModalRect(x, y, 0, 0, xSize, ySize);
	}

	protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
		String title = tile == null ? "" : tile.getBlockType().getLocalizedName();
		fontRendererObj.drawString(title, 8, 6, 0x404040);
		fontRendererObj.drawString(StatCollector.translateToLocal("container.inventory"), 8, ySize - 96 + 2, 0x404040);
	}
}
