package nc.gui.radiation;

import java.util.ArrayList;
import java.util.List;

import nc.block.fluid.EnricherFluids;
import nc.container.radiation.ContainerScrubber;
import nc.tile.radiation.TileScrubber;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.minecraftforge.fluids.FluidStack;
import org.lwjgl.opengl.GL11;

/** Scrubber inventory, RF bar, fluid tanks and process progress. */
public class GuiScrubber extends GuiContainer {

	private static final ResourceLocation TEXTURE = new ResourceLocation("nc:textures/gui/radiationScrubber.png");
	private final TileScrubber tile;

	public GuiScrubber(InventoryPlayer inventory, TileScrubber tile) {
		super(new ContainerScrubber(inventory, tile));
		this.tile = tile;
		xSize = 176;
		ySize = 166;
	}

	@Override
	protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
		String title = StatCollector.translateToLocal("tile.scrubber.name");
		fontRendererObj.drawString(title, xSize / 2 - fontRendererObj.getStringWidth(title) / 2, 6, 4210752);

		String status = StatCollector.translateToLocal(tile.flag ? "gui.scrubber.working" : "gui.scrubber.idle");
		fontRendererObj.drawString(status, 29, 64, 4210752);
		String energy = tile.energy + " RF";
		fontRendererObj.drawString(energy, 29, 73, 4210752);
	}

	@Override
	protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
		GL11.glColor4f(1F, 1F, 1F, 1F);
		Minecraft.getMinecraft().getTextureManager().bindTexture(TEXTURE);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);

		int maxEnergy = Math.max(1, tile.energyStorage.getMaxEnergyStored());
		int energyHeight = (int) Math.max(0L, Math.min(74L, (long) tile.energy * 74L / maxEnergy));
		if (energyHeight > 0) {
			drawRect(guiLeft + 9, guiTop + 7 + 74 - energyHeight,
				guiLeft + 21, guiTop + 7 + 74, 0xFFB34A4A);
		}

		drawTank(tile.inputTank.getFluid(), tile.inputFluid, guiLeft + 52, guiTop + 33, 14, 14);
		drawTank(tile.outputTank.getFluid(), tile.outputFluid, guiLeft + 138, guiTop + 33, 17, 18);

		int duration = Math.max(1, (int) Math.ceil(tile.getProcessTime));
		int progress = Math.max(0, Math.min(31, (int) (tile.cookTime * 31L / duration)));
		if (progress > 0) drawRect(guiLeft + 73, guiTop + 38, guiLeft + 73 + progress, guiTop + 45, 0xFF56A98C);
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		super.drawScreen(mouseX, mouseY, partialTicks);
		int x = mouseX - guiLeft;
		int y = mouseY - guiTop;
		List<String> tooltip = null;

		if (x >= 7 && x < 24 && y >= 6 && y < 81) {
			tooltip = new ArrayList<String>();
			tooltip.add(tile.energy + " / " + tile.energyStorage.getMaxEnergyStored() + " RF");
		} else if (x >= 49 && x < 70 && y >= 29 && y < 52) {
			tooltip = fluidTooltip(tile.inputTank.getFluid(), tile.inputFluid);
		} else if (x >= 135 && x < 158 && y >= 29 && y < 56) {
			tooltip = fluidTooltip(tile.outputTank.getFluid(), tile.outputFluid);
		} else if (x >= 72 && x < 106 && y >= 32 && y < 51) {
			tooltip = new ArrayList<String>();
			tooltip.add(tile.cookTime + " / " + (int) Math.ceil(tile.getProcessTime) + " t");
			tooltip.add(StatCollector.translateToLocal(tile.flag ? "gui.scrubber.working" : "gui.scrubber.idle"));
		}

		if (tooltip != null && !tooltip.isEmpty()) drawHoveringText(tooltip, mouseX, mouseY, fontRendererObj);
	}

	private List<String> fluidTooltip(FluidStack stack, int amount) {
		if (stack == null || stack.getFluid() == null || amount <= 0) return null;
		List<String> tooltip = new ArrayList<String>();
		tooltip.add(stack.getFluid().getLocalizedName());
		tooltip.add(amount + " mB");
		return tooltip;
	}

	private void drawTank(FluidStack stack, int amount, int x, int y, int width, int height) {
		if (stack == null || stack.getFluid() == null || amount <= 0) return;
		int filled = Math.max(1, Math.min(height,
			(int) ((long) amount * height / TileScrubber.FLUID_TANK_CAPACITY)));
		int color = 0xFF000000 | EnricherFluids.color(stack.getFluid());
		drawRect(x, y + height - filled, x + width, y + height, color);
	}
}
