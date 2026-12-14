package nc.gui.multiblock;

import nc.container.multiblock.ContainerHeatExchanger;
import nc.tile.multiblock.TileHeatExchanger;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.minecraftforge.fluids.Fluid;

import org.lwjgl.opengl.GL11;

/** Heat-exchanger status screen with localized input and product fluids. */
public class GuiHeatExchanger extends GuiContainer {

	private static final ResourceLocation BACKGROUND = new ResourceLocation("nc:textures/gui/multiblockPanel.png");

	private final TileHeatExchanger entity;
	private final ContainerHeatExchanger container;

	public GuiHeatExchanger(InventoryPlayer inventoryPlayer, TileHeatExchanger entity) {
		this(entity, new ContainerHeatExchanger(inventoryPlayer, entity));
	}

	private GuiHeatExchanger(TileHeatExchanger entity, ContainerHeatExchanger container) {
		super(container);
		this.entity = entity;
		this.container = container;
		this.xSize = 176;
		this.ySize = 166;
	}

	protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
		boolean built = entity.complete == 1;
		int statusColor = built ? -1 : 15597568;
		String title = built
			? (entity.x1 - entity.x0 - 1) + "x" + (entity.y1 - entity.y0 - 1) + "x" + (entity.z1 - entity.z0 - 1)
				+ " " + StatCollector.translateToLocal("gui.heatExchanger")
			: problemText(entity.problem);
		fontRendererObj.drawString(title, 8, 6, statusColor);

		fontRendererObj.drawString(container.lastGeneration + " RF/t", 8, 20, statusColor);
		drawRightAligned(StatCollector.translateToLocal("gui.heat") + ": " + container.lastHeat + "%", 148, 20,
			built ? 0xFFAA00 : statusColor);
		fluidLine("gui.input", container.inputFluid(), container.lastSteam, 32, statusColor);

		fontRendererObj.drawString(container.lastEnergy + " RF", 8, 48, statusColor);
		int efficiency = Math.max(0, 100 - container.lastHeat);
		drawRightAligned(StatCollector.translateToLocal("gui.efficiency") + ": " + efficiency + "%", 148, 48,
			built ? 0xFFAA00 : statusColor);
		fluidLine("gui.output", container.outputFluid(), container.lastCondensate, 60, statusColor);
		fontRendererObj.drawString(StatCollector.translateToLocal("container.inventory"), 8, 72, 0x404040);
	}

	private void fluidLine(String labelKey, Fluid fluid, int amount, int y, int color) {
		String prefix = StatCollector.translateToLocal(labelKey) + ": ";
		String suffix = " " + Math.max(0, amount) + " mB";
		String name = fluid == null ? "—" : fluid.getLocalizedName();
		int available = 140 - fontRendererObj.getStringWidth(prefix) - fontRendererObj.getStringWidth(suffix);
		String text = prefix + fontRendererObj.trimStringToWidth(name, Math.max(0, available)) + suffix;
		fontRendererObj.drawString(text, 8, y, color);
	}

	private void drawRightAligned(String text, int rightX, int y, int color) {
		int x = Math.max(8, rightX - fontRendererObj.getStringWidth(text));
		fontRendererObj.drawString(text, x, y, color);
	}

	/** Legacy worlds saved a translated English message instead of its key. */
	private String problemText(String problem) {
		if (problem == null || problem.length() == 0 || "Casing Incomplete".equals(problem)) {
			problem = "gui.casingIncomplete";
		} else if ("The casing is not closed".equals(problem)) {
			problem = "nc.multiblock.problem.casing";
		}
		return StatCollector.translateToLocal(problem);
	}

	protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		Minecraft.getMinecraft().getTextureManager().bindTexture(BACKGROUND);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);
		drawMeter(154, 20, 7, 44, container.lastSteam, TileHeatExchanger.TANK_CAPACITY, 0xFF579AD3);
		drawMeter(164, 20, 7, 44, container.lastEnergy, TileHeatExchanger.CAPACITY, 0xFFFFC04D);
	}

	/** Draw a small vertical fill gauge without relying on unrelated machine-slot artwork. */
	private void drawMeter(int x, int y, int width, int height, int value, int capacity, int fillColor) {
		int left = guiLeft + x;
		int top = guiTop + y;
		drawRect(left, top, left + width, top + height, 0xFF373737);
		drawRect(left + 1, top + 1, left + width - 1, top + height - 1, 0xFF9B9B9B);
		int innerHeight = height - 2;
		int fill = capacity <= 0 ? 0 : (int) Math.min(innerHeight,
			(long) innerHeight * Math.max(0, value) / capacity);
		if (fill > 0) {
			drawRect(left + 2, top + height - 1 - fill, left + width - 2, top + height - 1, fillColor);
		}
	}
}
