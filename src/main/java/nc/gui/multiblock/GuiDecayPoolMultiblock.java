package nc.gui.multiblock;

import nc.container.multiblock.ContainerDecayPoolMultiblock;
import nc.tile.multiblock.TileDecayPoolMultiblock;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;

/** Интерфейс пула распада: прогресс, ячейки, выработка, энергия и жидкие баки. */
public class GuiDecayPoolMultiblock extends GuiContainer {

	private static final ResourceLocation TEXTURE = new ResourceLocation("nc:textures/gui/heatExchanger.png");

	private final TileDecayPoolMultiblock tile;

	public GuiDecayPoolMultiblock(InventoryPlayer inventory, TileDecayPoolMultiblock tile) {
		super(new ContainerDecayPoolMultiblock(inventory, tile));
		this.tile = tile;
		this.xSize = 176;
		this.ySize = 166;
	}

	protected void drawGuiContainerBackgroundLayer(float partial, int mouseX, int mouseY) {
		mc.getTextureManager().bindTexture(TEXTURE);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);
		int width = tile.processTime <= 0 ? 0 : Math.max(0, Math.min(24, (int) (24F * tile.progress / tile.processTime)));
		drawTexturedModalRect(guiLeft + 66, guiTop + 35, 176, 0, width + 1, 16);
	}

	protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
		boolean built = tile.isComplete();
		int color = built ? -1 : 15597568;
		fontRendererObj.drawString(tile.getBlockType().getLocalizedName(), 8, 6, color);
		if (!built) {
			String problem = tile.problem == null || tile.problem.isEmpty()
				? "nc.multiblock.problem.casing" : tile.problem;
			fontRendererObj.drawString(StatCollector.translateToLocal(problem), 8, 20, 15597568);
			return;
		}
		fontRendererObj.drawString(StatCollector.translateToLocal("gui.decayPool.cells") + ": " + tile.cells, 8, 20, color);
		fontRendererObj.drawString(StatCollector.translateToLocal("gui.decayPool.generation") + ": " + tile.generation + " RF/t", 8, 32, color);
		fontRendererObj.drawString(StatCollector.translateToLocal("gui.decayPool.preheat") + ": "
			+ tile.waterInputTank.getFluidAmount() + " -> " + tile.waterOutputTank.getFluidAmount()
			+ " mB (" + tile.waterProcessProgress + "/32)", 8, 44, color);
		fontRendererObj.drawString(tile.storage.getEnergyStored() + " RF", 8, 56, color);
		fontRendererObj.drawString(StatCollector.translateToLocal("gui.decayPool.input") + ": "
			+ fluidName(tile.tank) + " " + tile.tank.getFluidAmount() + " mB", 8, 68, color);
		fontRendererObj.drawString(StatCollector.translateToLocal("gui.decayPool.output") + ": "
			+ fluidName(tile.outputTank) + " " + tile.outputTank.getFluidAmount() + " mB", 8, 80, color);
	}

	private String fluidName(net.minecraftforge.fluids.FluidTank tank) {
		return tank.getFluid() == null ? "—" : tank.getFluid().getFluid().getLocalizedName();
	}
}
