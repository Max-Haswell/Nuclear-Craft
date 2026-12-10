package nc.gui.multiblock;

import nc.container.multiblock.ContainerMultiblockSimple;
import nc.tile.multiblock.TileEnergyStorageMultiblock;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;

/** Интерфейс мультиблок-энергохранилища: заряд, ёмкость и число батарей. */
public class GuiEnergyStorageMultiblock extends GuiContainer {

	private static final ResourceLocation TEXTURE = new ResourceLocation("nc:textures/gui/heatExchanger.png");

	private final TileEnergyStorageMultiblock tile;

	public GuiEnergyStorageMultiblock(InventoryPlayer inventory, TileEnergyStorageMultiblock tile) {
		super(new ContainerMultiblockSimple(inventory));
		this.tile = tile;
		this.xSize = 176;
		this.ySize = 166;
	}

	protected void drawGuiContainerBackgroundLayer(float partial, int mouseX, int mouseY) {
		mc.getTextureManager().bindTexture(TEXTURE);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);
		// Полоска заряда: высота 50, снизу вверх.
		int max = Math.max(1, tile.storage.getMaxEnergyStored());
		int filled = (int) (50F * tile.storage.getEnergyStored() / max);
		drawTexturedModalRect(guiLeft + 152, guiTop + 18 + (50 - filled), 176, 50 - filled, 12, filled);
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
		fontRendererObj.drawString(StatCollector.translateToLocal("gui.storage.cells") + ": " + tile.cells, 8, 20, color);
		fontRendererObj.drawString(StatCollector.translateToLocal("gui.storage.stored") + ": "
			+ tile.storage.getEnergyStored() + " / " + tile.storage.getMaxEnergyStored() + " RF", 8, 32, color);
		fontRendererObj.drawString(StatCollector.translateToLocal("gui.storage.transfer") + ": "
			+ (tile.cells * TileEnergyStorageMultiblock.TRANSFER_PER_CELL) + " RF/t", 8, 44, color);
	}
}
