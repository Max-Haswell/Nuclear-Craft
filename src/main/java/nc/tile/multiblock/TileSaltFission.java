package nc.tile.multiblock;

import nc.NuclearCraft;
import nc.block.NCBlocks;
import nc.multiblock.MultiblockCubeValidator;
import net.minecraft.block.Block;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;

/**
 * Солевой реактор (Molten Salt Reactor) — четвёртый мультиблок мода.
 *
 * В 2.19d топливо здесь жидкое: сосуды с расплавленной солью делятся на
 * ячейки, модератор вокруг них повышает эффективность, а нагреватели
 * забирают тепло в охлаждающую жидкость. Порт повторяет эту схему в
 * упрощённом виде, сохраняя все блоки корпуса:
 *
 *  - сосуды (saltFissionVessel) в полости — это «топливо»: каждый даёт
 *    фиксированную выработку тепла;
 *  - модератор рядом с сосудом повышает его вклад;
 *  - нагреватели превращают тепло в пар, который уходит в трубы;
 *  - без контроллера и корпуса структура не работает вовсе.
 */
public class TileSaltFission extends TileMultiblockMachine {

	public static final int CAPACITY = 2000000;
	public static final int TANK_CAPACITY = 32000;
	/** Ёмкость теплового контура реактора. */
	public static final long HEAT_CAPACITY = 4800000L;
	/** Сколько тепла даёт один сосуд за тик. */
	public static final long HEAT_PER_VESSEL = 400L;

	/** Сколько пара выдаётся в тик, mB. */
	public int steamOutput;
	/** Сколько сосудов и модераторов найдено в полости. */
	public int vessels;
	public int moderators;
	/** Vessel count with at least one adjacent moderator. */
	public int moderatedVessels;
	/** Нагреватели в полости и их суммарная скорость охлаждения. */
	public int heaters;
	public int heaterCooling;

	private MultiblockCubeValidator.Result structure;
	private boolean active;

	public TileSaltFission() {
		super(CAPACITY, 10000, TANK_CAPACITY, HEAT_CAPACITY);
	}

	public void updateEntity() {
		if (worldObj == null) return;
		if (!worldObj.isRemote && worldTicks() % 40 == 0) {
			scanStructure();
		}
		super.updateEntity();
		if (!worldObj.isRemote && active != isWorking()) {
			active = isWorking();
			nc.block.multiblock.BlockSaltFissionController.updateBlockState(active, worldObj, xCoord, yCoord, zCoord);
		}
		if (!worldObj.isRemote) {
			pushSteam();
			coolDown();
		}
	}

	private int worldTicks() {
		return (int) (worldObj.getTotalWorldTime() & 0x7FFFFFFF);
	}

	/** Корпус солевого реактора. */
	private static Block[] casings() {
		return new Block[] {
			NCBlocks.saltFissionFrame, NCBlocks.saltFissionWall, NCBlocks.saltFissionGlass,
			NCBlocks.saltFissionBeam, NCBlocks.saltFissionVent, NCBlocks.saltFissionDistributor,
			NCBlocks.saltFissionRetriever, NCBlocks.saltFissionComputerPort,
			NCBlocks.saltFissionRedstonePort, NCBlocks.saltFissionHeater, NCBlocks.saltFissionHeater2
		};
	}

	public boolean isWorking() {
		return isComplete() && vessels > 0;
	}

	public void scanStructure() {
		final int meta = getBlockMetadata();
		structure = MultiblockCubeValidator.validate(new MultiblockCubeValidator.Host() {
			public Block blockAt(int x, int y, int z) { return worldBlock(x, y, z, meta); }
			public int metaAt(int x, int y, int z) { return worldMeta(x, y, z, meta); }
			public boolean isCasing(Block block, int m) {
				Block[] list = casings();
				for (int i = 0; i < list.length; i++) if (block == list[i]) return true;
				return false;
			}
			public boolean isController(Block block, int m) {
				return block == NCBlocks.saltFissionControllerIdle || block == NCBlocks.saltFissionControllerActive;
			}
			public int maxLength() { return 32; }
		});
		complete = structure.complete ? 1 : 0;
		problem = structure.complete ? "" : structure.problem;
		if (structure.complete) {
			x0 = structure.x0; y0 = structure.y0; z0 = structure.z0;
			x1 = structure.x1; y1 = structure.y1; z1 = structure.z1;
		}
		countVessels();
	}

	/** Пересчитать сосуды и модераторы внутри корпуса. */
	private void countVessels() {
		vessels = 0;
		moderators = 0;
		moderatedVessels = 0;
		heaters = 0;
		heaterCooling = 0;
		if (complete != 1) return;
		int meta = getBlockMetadata();
		for (int x = 1; x <= x1 - 1; x++) {
			for (int y = y0 + 1; y <= y1 - 1; y++) {
				for (int z = z0 + 1; z <= z1 - 1; z++) {
					Block block = worldBlock(x, y, z, meta);
					if (block == NCBlocks.saltFissionVessel) {
						vessels++;
						if (hasAdjacentModerator(x, y, z, meta)) moderatedVessels++;
					} else if (block == NCBlocks.saltFissionModerator) moderators++;
					else if (block == NCBlocks.saltFissionHeater || block == NCBlocks.saltFissionHeater2) {
						heaters++;
						heaterCooling += (int) nc.util.MachineParts.heaterCooling(block, worldMeta(x, y, z, meta));
					}
				}
			}
		}
	}

	/** A moderator contributes to the vessel it touches, not to a global count. */
	private boolean hasAdjacentModerator(int x, int y, int z, int meta) {
		for (ForgeDirection direction : ForgeDirection.VALID_DIRECTIONS) {
			if (worldBlock(x + direction.offsetX, y + direction.offsetY, z + direction.offsetZ, meta)
					== NCBlocks.saltFissionModerator) return true;
		}
		return false;
	}

	private Block worldBlock(int x, int y, int z, int meta) {
		return worldObj.getBlock(worldX(x, z, meta), yCoord + y, worldZ(x, z, meta));
	}

	private int worldMeta(int x, int y, int z, int meta) {
		return worldObj.getBlockMetadata(worldX(x, z, meta), yCoord + y, worldZ(x, z, meta));
	}

	private int worldX(int x, int z, int meta) {
		if (meta == 4) return xCoord + x;
		if (meta == 2) return xCoord - z;
		if (meta == 5) return xCoord - x;
		if (meta == 3) return xCoord + z;
		return xCoord;
	}

	private int worldZ(int x, int z, int meta) {
		if (meta == 4) return zCoord + z;
		if (meta == 2) return zCoord + x;
		if (meta == 5) return zCoord - z;
		if (meta == 3) return zCoord - x;
		return zCoord;
	}

	/**
	 * Тепло сосудов превращается в пар. Модератор удваивает вклад соседнего
	 * сосуда, но не больше чем по одному множителю на сосуд.
	 */
	protected void tickMachine() {
		steamOutput = 0;
		if (!isComplete() || vessels <= 0) return;
		double bonus = 1D + (double) moderatedVessels / (double) vessels;
		// Сосуды греют контур. Расплавленная соль держит тепло, поэтому
		// мощность пара зависит от температуры: пока контур не остыл за счёт
		// теплообменника, реактор почти не парит.
		heatBuffer.addHeat((long) Math.round(vessels * HEAT_PER_VESSEL * bonus), false);
		double efficiency = 0.25D + 0.75D * heatBuffer.getTemperature();
		// 20 mB пара в тик с сосуда, с поправкой на модератор и нагрев.
		steamOutput = (int) Math.round(vessels * 20D * bonus * efficiency);
		// Нагреватели из 2.19d: их суммарная скорость охлаждения даёт
		// добавочный пар — material задаёт цифру, как fission_heater_cooling_rate.
		steamOutput += Math.round(heaterCooling * 0.2F * efficiency);
		if (steamOutput <= 0) return;
		if (tank.getFluidAmount() + steamOutput > tank.getCapacity()) {
			steamOutput = Math.max(0, tank.getCapacity() - tank.getFluidAmount());
		}
		if (steamOutput > 0) {
			tank.fill(new FluidStack(NuclearCraft.steam, steamOutput), true);
		}
		// Тепло — это и есть энергия: часть уходит прямо в буфер, остальное
		// забирает пар и теплообменник. Чем горячее контур, тем больше снимается.
		storage.receiveEnergy((int) Math.round(vessels * 10 * efficiency), false);
	}

	/** Тепло контура в процентах от ёмкости — для интерфейса. */
	public int heatPercent() {
		return (int) Math.round(heatBuffer.getTemperature() * 100D);
	}

	/**
	 * Остывание контура.
	 *
	 * Тепло снимает теплообменник — именно в него реактор гонит пар через
	 * трубы. Поэтому остывание считается только при соседнем
	 * теплообменнике; без него контур остаётся горячим, и мощность падает
	 * до четверти — как в апстриме, где реактору нужен замкнутый контур.
	 */
	protected void coolDown() {
		long stored = heatBuffer.getHeatStored();
		if (stored <= 0) return;
		long taken = 0;
		for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
			net.minecraft.tileentity.TileEntity tile = worldObj.getTileEntity(
				xCoord + side.offsetX, yCoord + side.offsetY, zCoord + side.offsetZ);
			if (tile instanceof nc.tile.multiblock.TileHeatExchanger) {
				// Теплообменник забирает тепло в обмен на свой пар — берём
				// столько, сколько он реально может обработать.
				taken += ((nc.tile.multiblock.TileHeatExchanger) tile).removeHeat(stored - taken);
			} else if (tile instanceof nc.tile.other.TileActiveCooler) {
				taken += ((nc.tile.other.TileActiveCooler) tile).coolHeat(stored - taken);
			}
			if (taken >= stored) break;
		}
		heatBuffer.removeHeat(taken, false);
		// Соль держит тепло: без контура оно уходит очень медленно.
		heatBuffer.removeHeat(Math.max(1L, heatBuffer.getHeatStored() / 8000L), false);
	}

	/** Отдать пар соседним трубам и бакам. */
	private void pushSteam() {
		if (tank.getFluidAmount() <= 0) return;
		for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
			if (tank.getFluidAmount() <= 0) return;
			net.minecraft.tileentity.TileEntity tile = worldObj.getTileEntity(
				xCoord + side.offsetX, yCoord + side.offsetY, zCoord + side.offsetZ);
			if (!(tile instanceof net.minecraftforge.fluids.IFluidHandler)) continue;
			net.minecraftforge.fluids.IFluidHandler handler = (net.minecraftforge.fluids.IFluidHandler) tile;
			FluidStack offer = tank.drain(tank.getFluidAmount(), false);
			if (offer == null) return;
			int accepted = handler.fill(side.getOpposite(), offer, true);
			if (accepted > 0) tank.drain(accepted, true);
		}
	}

	public FluidStack drain(ForgeDirection from, int maxDrain, boolean doDrain) {
		return tank.drain(maxDrain, doDrain);
	}

	public FluidStack drain(ForgeDirection from, FluidStack resource, boolean doDrain) {
		if (resource == null || tank.getFluid() == null) return null;
		if (resource.getFluid() != tank.getFluid().getFluid()) return null;
		return tank.drain(resource.amount, doDrain);
	}

	public boolean canDrain(ForgeDirection from, Fluid fluid) {
		return tank.getFluid() != null && tank.getFluid().getFluid() == fluid;
	}

	public boolean canFill(ForgeDirection from, Fluid fluid) {
		return false;
	}

	public int fill(ForgeDirection from, FluidStack resource, boolean doFill) {
		return 0;
	}
}
