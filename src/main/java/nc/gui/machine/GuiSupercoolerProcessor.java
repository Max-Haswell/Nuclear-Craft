package nc.gui.machine;

import nc.NuclearCraft;
import nc.container.machine.ContainerSupercoolerProcessor;
import nc.tile.machine.TileSupercoolerProcessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import org.lwjgl.opengl.GL11;

/** Интерфейс Supercooler с отдельными баками входа и выхода. */
public class GuiSupercoolerProcessor extends GuiContainer {

	public static final ResourceLocation texture = new ResourceLocation("nc:textures/gui/hastener.png");
	public TileSupercoolerProcessor tile;

	public GuiSupercoolerProcessor(InventoryPlayer inventoryPlayer, TileSupercoolerProcessor entity) {
		super(new ContainerSupercoolerProcessor(inventoryPlayer, entity));
		tile = entity;
		xSize = 176;
		ySize = 166;
	}

	@Override
	protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
		String name = StatCollector.translateToLocal("tile.supercoolerProcessorIdle.name");
		fontRendererObj.drawString(name, xSize / 2 - fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
		fontRendererObj.drawString(tile.energy + " RF", 28, ySize - 94, 4210752);
		drawFluidAmount(tile.inputFluid, 64, 53);
		drawFluidAmount(tile.outputFluid, 124, 56);
	}

	private void drawFluidAmount(int amount, int centerX, int y) {
		String label = amount + " mB";
		fontRendererObj.drawString(label, centerX - fontRendererObj.getStringWidth(label) / 2, y, 4210752);
	}

	@Override
	protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
		GL11.glColor4f(1F, 1F, 1F, 1F);
		Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);

		double processTime = Math.max(1D, tile.getProcessTime);
		int progress = Math.max(0, Math.min(24, (int) Math.ceil(tile.cookTime * 24D / processTime)));
		if (progress > 0) drawTexturedModalRect(guiLeft + 79, guiTop + 34, 176, 14, progress, 16);

		int energy = Math.max(0, Math.min(74, tile.energy * 74 / 250000));
		if (energy > 0) {
			drawTexturedModalRect(guiLeft + 8, guiTop + 6 + 74 - energy, 176, 31 + 74 - energy, 16, energy);
		}

	}

	/** Called from the foreground layer, whose origin is the GUI's top-left. */
	private void drawTank(FluidStack fluid, int amount, int x, int y, int width, int height) {
		if (fluid == null || amount <= 0) return;
		int innerWidth = width - 2;
		int innerHeight = height - 2;
		int filled = Math.max(1, Math.min(innerHeight,
			(int) ((long) amount * innerHeight / TileSupercoolerProcessor.TANK_CAPACITY)));
		drawRect(x + 1, y + 1 + innerHeight - filled,
			x + 1 + innerWidth, y + 1 + innerHeight, fluidColor(fluid));
	}

	private int fluidColor(FluidStack fluid) {
		if (fluid == null || fluid.getFluid() == null) return 0xFF808080;
		if (fluid.getFluid() == NuclearCraft.helium) return 0xFFC57B81;
		if (fluid.getFluid() == NuclearCraft.nitrogen) return 0xFF7CC37B;
		if (fluid.getFluid() == NuclearCraft.liquidHelium) return 0xFF9BD7E8;
		if (fluid.getFluid() == NuclearCraft.liquidNitrogen) return 0xFF31C23A;
		if (fluid.getFluid() == FluidRegistry.getFluid("water")) return 0xFF3F76E4;
		if (fluid.getFluid() == FluidRegistry.getFluid("ice")) return 0xFFB7E9F7;
		return 0xFF808080;
	}
}
