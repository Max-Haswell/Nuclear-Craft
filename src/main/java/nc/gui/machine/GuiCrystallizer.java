package nc.gui.machine;

import java.util.ArrayList;
import java.util.List;

import nc.block.fluid.EnricherFluids;
import nc.container.machine.ContainerCrystallizer;
import nc.tile.machine.TileCrystallizer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.minecraftforge.fluids.FluidStack;

import org.lwjgl.opengl.GL11;

public class GuiCrystallizer extends GuiContainer {

	// The existing furnace layout leaves a slim unused strip at the upper right
	// for the new fluid-input gauge; all item and upgrade slots stay in place.
	public static final ResourceLocation texture = new ResourceLocation("nc:textures/gui/hastener.png");

	public TileCrystallizer crystallizer;

	public GuiCrystallizer(InventoryPlayer inventoryPlayer, TileCrystallizer entity) {
		super(new ContainerCrystallizer(inventoryPlayer, entity));
		this.crystallizer = entity;
		this.xSize = 176;
		this.ySize = 166;
	}

	@Override
	public void drawGuiContainerForegroundLayer(int par1, int par2) {
		String name = StatCollector.translateToLocal("tile.crystallizerIdle.name");
		this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
		this.fontRendererObj.drawString(crystallizer.energy + " RF", 28, this.ySize - 94, 4210752);
		String amount = crystallizer.inputFluid + " mB";
		this.fontRendererObj.drawString(amount, 149 - this.fontRendererObj.getStringWidth(amount), this.ySize - 94, 4210752);
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		super.drawScreen(mouseX, mouseY, partialTicks);
		int x = mouseX - guiLeft;
		int y = mouseY - guiTop;
		if (x >= 164 && x < 172 && y >= 6 && y < 42) {
			FluidStack stored = crystallizer.inputTank.getFluid();
			if (stored != null) {
				List<String> tooltip = new ArrayList<String>();
				tooltip.add(stored.getFluid().getLocalizedName());
				tooltip.add(crystallizer.inputFluid + " mB");
				drawHoveringText(tooltip, mouseX, mouseY, fontRendererObj);
			}
		}
	}

	@Override
	public void drawGuiContainerBackgroundLayer(float f, int i, int j) {
		GL11.glColor4f(1F, 1F, 1F, 1F);
		Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);

		int progress = (int) Math.ceil(crystallizer.cookTime * (23 + crystallizer.speedUpgrade / 3)
			/ crystallizer.getProcessTime);
		drawTexturedModalRect(guiLeft + 79, guiTop + 34, 176, 14, progress + 1, 16);

		int energy = crystallizer.energy * 74 / 250000;
		drawTexturedModalRect(guiLeft + 8, guiTop + 6 + 74 - energy, 176, 31 + 74 - energy, 16, energy);

		drawFluidGauge();
	}

	private void drawFluidGauge() {
		int left = guiLeft + 164;
		int top = guiTop + 6;
		int bottom = guiTop + 42;
		drawRect(left, top, left + 8, bottom, 0xFF303030);
		int fill = crystallizer.inputFluid * (bottom - top - 2) / TileCrystallizer.TANK_CAPACITY;
		if (fill <= 0) return;

		FluidStack stored = crystallizer.inputTank.getFluid();
		int color = stored == null ? 0xFF4B91CC : 0xFF000000 | EnricherFluids.color(stored.getFluid());
		drawRect(left + 1, bottom - 1 - fill, left + 7, bottom - 1, color);
	}
}
