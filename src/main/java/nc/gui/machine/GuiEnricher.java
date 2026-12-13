package nc.gui.machine;

import java.util.ArrayList;
import java.util.List;

import nc.container.machine.ContainerEnricher;
import nc.block.fluid.EnricherFluids;
import nc.tile.machine.TileEnricher;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.minecraftforge.fluids.FluidStack;
import org.lwjgl.opengl.GL11;

/** Enricher GUI showing the item slot, both recipe-specific fluid tanks and RF. */
public class GuiEnricher extends GuiContainer {

	private static final ResourceLocation TEXTURE = new ResourceLocation("nc:textures/gui/enricher.png");
	private final TileEnricher tile;

	public GuiEnricher(InventoryPlayer inventory, TileEnricher tile) {
		super(new ContainerEnricher(inventory, tile));
		this.tile = tile;
		xSize = 176;
		ySize = 166;
	}

	@Override
	protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
		String name = StatCollector.translateToLocal("tile.enricherIdle.name");
		fontRendererObj.drawString(name, xSize / 2 - fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
		String inputAmount = tile.inputFluid + " mB";
		String outputAmount = tile.outputFluid + " mB";
		fontRendererObj.drawString(inputAmount, 74 - fontRendererObj.getStringWidth(inputAmount) / 2, 59, 4210752);
		fontRendererObj.drawString(outputAmount, 134 - fontRendererObj.getStringWidth(outputAmount) / 2, 59, 4210752);
		fontRendererObj.drawString(tile.energy + " RF", 27, ySize - 94, 4210752);
	}

	@Override
	protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
		GL11.glColor4f(1F, 1F, 1F, 1F);
		Minecraft.getMinecraft().getTextureManager().bindTexture(TEXTURE);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);

		// The upstream GUI dedicates a small square to the fluid input and a
		// larger square to the fluid product. Draw the tank contents inside those
		// frames, keeping their borders and icons visible.
		drawTank(tile.inputTank.getFluid(), tile.inputFluid, guiLeft + 67, guiTop + 36, 14, 14);
		drawTank(tile.outputTank.getFluid(), tile.outputFluid, guiLeft + 124, guiTop + 32, 20, 22);

		double processTime = Math.max(1D, tile.getProcessTime);
		int progress = Math.max(0, Math.min(34, (int) Math.ceil(tile.cookTime * 34D / processTime)));
		if (progress > 0) drawRect(guiLeft + 84, guiTop + 42, guiLeft + 84 + progress, guiTop + 46, 0xFF8B8B8B);

		int maxEnergy = Math.max(1, tile.energyStorage.getMaxEnergyStored());
		int energy = Math.max(0, Math.min(72, tile.energy * 72 / maxEnergy));
		if (energy > 0) drawRect(guiLeft + 9, guiTop + 7 + 72 - energy,
			guiLeft + 22, guiTop + 7 + 72, 0xFFCA3333);
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		super.drawScreen(mouseX, mouseY, partialTicks);
		int x = mouseX - guiLeft;
		int y = mouseY - guiTop;
		FluidStack hovered = null;
		int amount = 0;
		if (x >= 65 && x < 84 && y >= 34 && y < 53) {
			hovered = tile.inputTank.getFluid();
			amount = tile.inputFluid;
		} else if (x >= 121 && x < 148 && y >= 28 && y < 57) {
			hovered = tile.outputTank.getFluid();
			amount = tile.outputFluid;
		}
		if (hovered != null) {
			List<String> tooltip = new ArrayList<String>();
			tooltip.add(hovered.getFluid().getLocalizedName());
			tooltip.add(amount + " mB");
			drawHoveringText(tooltip, mouseX, mouseY, fontRendererObj);
		}
	}

	private void drawTank(FluidStack fluid, int amount, int x, int y, int width, int height) {
		if (fluid == null || amount <= 0) return;
		int filled = Math.max(1, Math.min(height,
			(int) ((long) amount * height / TileEnricher.TANK_CAPACITY)));
		int color = 0xFF000000 | EnricherFluids.color(fluid.getFluid());
		drawRect(x, y + height - filled, x + width, y + height, color);
	}
}
