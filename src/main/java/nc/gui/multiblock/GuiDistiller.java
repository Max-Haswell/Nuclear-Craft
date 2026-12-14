package nc.gui.multiblock;

import nc.container.multiblock.ContainerDistiller;
import nc.tile.multiblock.TileDistiller;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;

/**
 * Интерфейс дистиллера: прогресс разделения, число тарелок и состояние
 * корпуса. Текстура — общая с остальными мультиблоками: раскладка та же.
 */
public class GuiDistiller extends GuiContainer {

	private static final ResourceLocation TEXTURE = new ResourceLocation("nc:textures/gui/heatExchanger.png");

	private final TileDistiller tile;

	public GuiDistiller(InventoryPlayer inventory, TileDistiller tile) {
		super(new ContainerDistiller(inventory, tile));
		this.tile = tile;
		this.xSize = 176;
		this.ySize = 166;
	}

	protected void drawGuiContainerBackgroundLayer(float partial, int mouseX, int mouseY) {
		mc.getTextureManager().bindTexture(TEXTURE);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);
		int width = tile.operationTime <= 0 ? 0 : Math.max(0, Math.min(24, (int) (24F * tile.progress / tile.operationTime)));
		drawTexturedModalRect(guiLeft + 66, guiTop + 35, 176, 0, width + 1, 16);
	}

	protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
		boolean built = tile.isComplete();
		int color = built ? -1 : 15597568;
		fontRendererObj.drawString(tile.getBlockType().getLocalizedName(), 8, 6, color);
		if (!built) {
			// Текст проблемы уже лежит ключом локализации — переводим как есть.
			String problem = tile.problem == null || tile.problem.isEmpty()
				? "nc.multiblock.problem.casing" : tile.problem;
			fontRendererObj.drawString(StatCollector.translateToLocal(problem), 8, 20, 15597568);
			return;
		}
		fontRendererObj.drawString(StatCollector.translateToLocal("gui.distiller.trays") + ": " + tile.trays, 8, 20, color);
		fontRendererObj.drawString(StatCollector.translateToLocal("gui.distiller.sieves") + ": " + tile.sieves, 8, 26, color);
		fontRendererObj.drawString(StatCollector.translateToLocal("gui.distiller.time") + ": "
			+ tile.operationTime + " " + StatCollector.translateToLocal("gui.ticks"), 8, 32, color);
		fontRendererObj.drawString(StatCollector.translateToLocal("gui.distiller.column") + ": "
			+ tile.refluxUnits + " / " + tile.reboilingUnits + " / " + tile.liquidDistributors, 8, 38, color);
		fontRendererObj.drawString(StatCollector.translateToLocal("gui.distiller.catalyst") + ": "
			+ fluidName(tile.catalystTank), 8, 44, color);
		// Жидкостная часть: вход, выход и переносчик. Показываем всегда, чтобы
		// было видно, почему колонна стоит: нет воды, нет сероводорода или
		// некуда сливать готовую фракцию.
		fontRendererObj.drawString(StatCollector.translateToLocal("gui.distiller.input") + ": "
			+ fluidName(tile.tank) + " " + tile.tank.getFluidAmount() + " mB", 8, 56, color);
		fontRendererObj.drawString(StatCollector.translateToLocal("gui.distiller.output") + ": "
			+ fluidName(tile.outputTank) + " " + tile.outputTank.getFluidAmount() + " mB", 8, 68, color);
		fontRendererObj.drawString(tile.storage.getEnergyStored() + " RF", 8, 80, color);
	}

	/** Имя жидкости для строки интерфейса: «—», если бак пуст. */
	private String fluidName(net.minecraftforge.fluids.FluidTank tank) {
		return tank.getFluid() == null ? "—" : tank.getFluid().getFluid().getLocalizedName();
	}
}
