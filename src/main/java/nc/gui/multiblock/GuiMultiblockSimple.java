package nc.gui.multiblock;

import nc.container.multiblock.ContainerMultiblockSimple;
import nc.tile.multiblock.TileCondenser;
import nc.tile.multiblock.TileMultiblockMachine;
import nc.tile.multiblock.TilePebbleFission;
import nc.tile.multiblock.TileSaltFission;
import nc.tile.multiblock.TileSolidFission;
import nc.tile.multiblock.TileTurbine;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.minecraftforge.fluids.Fluid;

import java.util.Locale;

/**
 * Простой интерфейс мультиблока: состояние, объём полости, энергия и нагрев.
 *
 * Текстура — та же, что у теплообменника: у турбины, солевого реактора и
 * конденсатора раскладка такая же (инвентарь снизу, показатели сверху),
 * отличаются только подписи и набор строк.
 *
 * Нагрев контура показывается у всех трёх: у реактора он задаёт выработку
 * пара, у турбины — мощность ротора, у конденсатора — сколько тепла он
 * рассеял за последний тик.
 */
public class GuiMultiblockSimple extends GuiContainer {

	private static final ResourceLocation TEXTURE = new ResourceLocation("nc:textures/gui/multiblockPanel.png");

	private final TileEntity tile;
	private final ContainerMultiblockSimple container;

	public GuiMultiblockSimple(InventoryPlayer inventory, TileEntity tile) {
		this(tile, new ContainerMultiblockSimple(inventory, tile));
	}

	private GuiMultiblockSimple(TileEntity tile, ContainerMultiblockSimple container) {
		super(container);
		this.tile = tile;
		this.container = container;
		this.xSize = 176;
		this.ySize = 166;
	}

	protected void drawGuiContainerBackgroundLayer(float partial, int mouseX, int mouseY) {
		mc.getTextureManager().bindTexture(TEXTURE);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);
	}

	protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
		boolean built = isBuilt();
		int color = built ? -1 : 15597568;
		String title = tile == null ? ""
			: (built ? sizeString() + " " : "") + tile.getBlockType().getLocalizedName();
		fontRendererObj.drawString(title, 8, 6, color);

		if (tile instanceof TilePebbleFission) {
			TilePebbleFission reactor = (TilePebbleFission) tile;
			line(StatCollector.translateToLocal("gui.pebble_fission.chambers") + ": " + reactor.cells, 8, 20, color);
			line(StatCollector.translateToLocal("gui.pebble_fission.critical") + ": " + reactor.criticalFuelCells, 95, 20, color);
			line(StatCollector.translateToLocal("gui.pebble_fission.flux") + ": " + reactor.totalNeutronFlux, 8, 29, color);
			line(StatCollector.translateToLocal("gui.pebble_fission.temperature") + ": " + reactor.heatPercent() + "%", 95, 29, color);
			line(StatCollector.translateToLocal("gui.pebble_fission.burn") + ": " + reactor.fuelBurnPercent + "%", 8, 38, color);
			line(StatCollector.translateToLocal("gui.pebble_fission.heat_output") + ": " + reactor.heatPerTick + " H/t", 8, 47, color);
			fluidLine("gui.input", container.inputFluid(), container.inputAmount(), 56, color);
			fluidLine("gui.output", container.outputFluid(), container.outputAmount(), 65, color);
			line(StatCollector.translateToLocal("gui.solid_fission.sources_short") + ": " + reactor.sources + " "
				+ StatCollector.translateToLocal("gui.solid_fission.shields_short") + ": " + reactor.shields, 95, 38, color);
		} else if (tile instanceof TileSolidFission) {
			TileSolidFission reactor = (TileSolidFission) tile;
			line(StatCollector.translateToLocal("gui.solid_fission.cells") + ": " + reactor.cells, 8, 20, color);
			line(StatCollector.translateToLocal("gui.solid_fission.critical") + ": " + reactor.criticalFuelCells, 95, 20, color);
			line(StatCollector.translateToLocal("gui.solid_fission.flux_short") + ": " + reactor.totalNeutronFlux, 8, 29, color);
			String meanMultipliers = StatCollector.translateToLocal("gui.solid_fission.mean_heat_short")
				+ String.format(Locale.ROOT, "%.2f", reactor.meanHeatMultiplier) + " "
				+ StatCollector.translateToLocal("gui.solid_fission.mean_efficiency_short")
				+ String.format(Locale.ROOT, "%.2f", reactor.meanEfficiency);
			line(meanMultipliers, 89, 29, color);
			line(StatCollector.translateToLocal("gui.solid_fission.moderators") + ": " + reactor.moderators, 8, 38, color);
			line(StatCollector.translateToLocal("gui.solid_fission.sources_short") + ": " + reactor.sources + " "
				+ StatCollector.translateToLocal("gui.solid_fission.shields_short") + ": " + reactor.shields, 95, 38, color);
			line(StatCollector.translateToLocal("gui.solid_fission.reflectors") + ": " + reactor.reflectors, 8, 47, color);
			line(StatCollector.translateToLocal("gui.solid_fission.heat") + ": " + reactor.heatPercent() + "%", 95, 47, color);
			line(StatCollector.translateToLocal("gui.solid_fission.power") + ": " + reactor.generation + " RF/t", 8, 56, color);
			line(StatCollector.translateToLocal("gui.solid_fission.burn") + ": " + reactor.fuelBurnPercent + "%", 95, 56, color);
			line(StatCollector.translateToLocal("gui.solid_fission.steam_output") + ": " + reactor.steamOutput + " mB/t", 8, 64, color);
			line(StatCollector.translateToLocal("gui.solid_fission.tank") + ": " + reactor.tank.getFluidAmount(), 95, 64, color);
		} else if (tile instanceof TileSaltFission) {
			TileSaltFission reactor = (TileSaltFission) tile;
			line(StatCollector.translateToLocal("gui.vessels") + ": " + reactor.vessels
				+ " / " + StatCollector.translateToLocal("gui.moderators") + " " + reactor.moderators, 20, color);
			line(StatCollector.translateToLocal("gui.heaters") + ": " + reactor.heaters
				+ " (" + reactor.heaterCooling + ")", 28, color);
			line(StatCollector.translateToLocal("gui.steamOutput") + ": " + reactor.steamOutput + " mB/t", 40, color);
			line(StatCollector.translateToLocal("gui.steamStored") + ": " + reactor.tank.getFluidAmount() + " mB", 52, color);
			heatLine(reactor, 64);
			line(reactor.storage.getEnergyStored() + " RF", 76, color);
		} else if (tile instanceof TileTurbine) {
			TileTurbine turbine = (TileTurbine) tile;
			line(turbine.generation + " RF/t, " + turbine.rpm + " " + StatCollector.translateToLocal("gui.rpm"), 20, color);
			line(StatCollector.translateToLocal("gui.rotor") + ": " + turbine.rotorParts(), 30, color);
			fluidLine("gui.input", container.inputFluid(), container.inputAmount(), 40, color);
			fluidLine("gui.output", container.outputFluid(), container.outputAmount(), 50, color);
			heatLine(turbine, 60);
		} else if (tile instanceof TileCondenser) {
			TileCondenser condenser = (TileCondenser) tile;
			fluidLine("gui.input", container.inputFluid(), container.inputAmount(), 20, color);
			line(StatCollector.translateToLocal("gui.tubes") + ": " + condenser.tubes, 32, color);
			heatLine(condenser, 44);
			fluidLine("gui.output", container.outputFluid(), container.outputAmount(), 56, color);
		} else if (tile instanceof TileMultiblockMachine) {
			line(((TileMultiblockMachine) tile).storage.getEnergyStored() + " RF", 20, color);
		}

		fontRendererObj.drawString(StatCollector.translateToLocal("container.inventory"), 8, ySize - 96 + 2, 0x404040);
	}

	private void line(String text, int y, int color) {
		line(text, 8, y, color);
	}

	private void line(String text, int x, int y, int color) {
		fontRendererObj.drawString(text, x, y, color);
	}

	private void fluidLine(String labelKey, Fluid fluid, int amount, int y, int color) {
		String prefix = StatCollector.translateToLocal(labelKey) + ": ";
		String suffix = " " + Math.max(0, amount) + " mB";
		String name = fluid == null ? "—" : fluid.getLocalizedName();
		int available = xSize - 16 - fontRendererObj.getStringWidth(prefix) - fontRendererObj.getStringWidth(suffix);
		line(prefix + fontRendererObj.trimStringToWidth(name, Math.max(0, available)) + suffix, 8, y, color);
	}

	private void heatLine(TileMultiblockMachine machine, int y) {
		fontRendererObj.drawString(StatCollector.translateToLocal("gui.heat") + ": "
			+ Math.round(machine.heatBuffer.getTemperature() * 100D) + "%", 8, y, 0xFFAA00);
	}

	private boolean isBuilt() {
		return tile instanceof TileMultiblockMachine && ((TileMultiblockMachine) tile).completeBoolean();
	}

	private String sizeString() {
		if (!(tile instanceof TileMultiblockMachine)) return "";
		TileMultiblockMachine machine = (TileMultiblockMachine) tile;
		return (machine.x1 - machine.x0 - 1) + "x" + (machine.y1 - machine.y0 - 1) + "x" + (machine.z1 - machine.z0 - 1);
	}
}
