package nc.tile.multiblock;

import nc.NuclearCraft;
import nc.block.NCBlocks;
import nc.multiblock.MultiblockCubeValidator;
import net.minecraft.block.Block;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.FluidTankInfo;

/**
 * Конденсатор — пятый мультиблок мода и последний блок цепочки охлаждения.
 *
 * В 2.19d конденсатор собирается из контроллера, стены, стекла, рамы и
 * компьютерного порта, а внутри стоят конденсационные трубы трёх сортов.
 * Рецепт один: отработанный пар превращается в конденсат, причём каждая
 * труба задаёт свою проводимость.
 *
 * Порт переносит это без новых жидкостей: на вход идёт пар (обычный или
 * плотный), на выходе вода. Коэффициент пересчёта взят из апстрима — там на
 * 1000 mB пара приходится 50 mB конденсата, то есть 1/20. Энергии
 * конденсатор даёт меньше теплообменника, зато перерабатывает поток быстрее:
 * теплообменник греет, конденсатор просто возвращает воду в цикл.
 */
public class TileCondenser extends TileMultiblockMachine {

	public static final int CAPACITY = 1000000;
	public static final int TANK_CAPACITY = 32000;
	/**
	 * Ёмкость теплового буфера конденсатора.
	 *
	 * Конденсатор в цепочке — холодильник: он забирает тепло у турбины и
	 * рассеивает его, поэтому буфер маленький и почти всегда пустой. Он нужен
	 * лишь для того, чтобы показать в интерфейсе, сколько тепла пришло за тик.
	 */
	public static final long HEAT_CAPACITY = 32000L;

	/** Бак конденсата: вода, которую забирают трубы. */
	public FluidTank waterTank;
	/** Сколько пара сконденсировано в прошлом тике, mB. */
	public int steamUsage;
	/** Сколько конденсата получено в прошлом тике, mB. */
	public int waterOutput;
	/** Сколько конденсационных труб найдено в полости. */
	public int tubes;
	/** Проводимость труб в процентах: 100/150/200. */
	private int tubeBonus = 100;

	private MultiblockCubeValidator.Result structure;
	private boolean active;

	public TileCondenser() {
		super(CAPACITY, 5000, TANK_CAPACITY, HEAT_CAPACITY);
		waterTank = new FluidTank(TANK_CAPACITY);
	}

	public void updateEntity() {
		if (worldObj == null) return;
		if (!worldObj.isRemote && worldTicks() % 40 == 0) {
			scanStructure();
		}
		super.updateEntity();
		if (!worldObj.isRemote && active != isWorking()) {
			active = isWorking();
			nc.block.multiblock.BlockCondenserController.updateBlockState(active, worldObj, xCoord, yCoord, zCoord);
		}
		if (!worldObj.isRemote) {
			pushWater();
			// Буфер — счётчик «сколько тепла прошло за тик», к следующему
			// тику его нужно обнулить, иначе турбина будет снимать больше,
			// чем конденсатор рассеял.
			acceptHeat(0);
		}
	}

	private int worldTicks() {
		return (int) (worldObj.getTotalWorldTime() & 0x7FFFFFFF);
	}

	/** Корпус конденсатора: рама, стена, стекло и компьютерный порт. */
	private static Block[] casings() {
		return new Block[] {
			NCBlocks.condenserFrame, NCBlocks.condenserWall,
			NCBlocks.condenserGlass, NCBlocks.condenserComputerPort
		};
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
				return block == NCBlocks.condenserControllerIdle || block == NCBlocks.condenserControllerActive;
			}
			public int maxLength() { return 32; }
		});
		complete = structure.complete ? 1 : 0;
		problem = structure.complete ? "" : structure.problem;
		if (structure.complete) {
			x0 = structure.x0; y0 = structure.y0; z0 = structure.z0;
			x1 = structure.x1; y1 = structure.y1; z1 = structure.z1;
		}
		countTubes();
	}

	/** Пересчитать конденсационные трубы в полости и взять лучшую проводимость. */
	private void countTubes() {
		tubes = 0;
		int best = 0;
		if (complete != 1) { tubeBonus = 100; return; }
		int meta = getBlockMetadata();
		for (int x = 1; x <= x1 - 1; x++) {
			for (int y = y0 + 1; y <= y1 - 1; y++) {
				for (int z = z0 + 1; z <= z1 - 1; z++) {
					Block block = worldBlock(x, y, z, meta);
					if (block == NCBlocks.condenserTubeCopper) { tubes++; best = Math.max(best, 100); }
					else if (block == NCBlocks.condenserTubeHardCarbon) { tubes++; best = Math.max(best, 150); }
					else if (block == NCBlocks.condenserTubeThermoconducting) { tubes++; best = Math.max(best, 200); }
				}
			}
		}
		tubeBonus = best == 0 ? 100 : best;
	}

	private Block worldBlock(int x, int y, int z, int meta) {
		return worldObj.getBlock(worldX(x, z, meta), yCoord + y, worldZ(x, z, meta));
	}

	private int worldMeta(int x, int y, int z, int meta) {
		return worldObj.getBlockMetadata(worldX(x, z, meta), yCoord + y, worldZ(x, z, meta));
	}

	public boolean isWorking() {
		return isComplete() && tank.getFluidAmount() > 0
			&& waterTank.fill(new FluidStack(FluidRegistry.WATER, 1), false) > 0;
	}

	/**
	 * Конденсация. Расход пара ограничен объёмом полости: чем больше корпус,
	 * тем больше труб успевает остудить поток.
	 */
	protected void tickMachine() {
		steamUsage = 0;
		waterOutput = 0;
		if (!isComplete() || tank.getFluidAmount() <= 0) return;
		int limit = Math.min(tank.getFluidAmount(), steamPerTick());
		if (limit <= 0) return;
		// Reserve condensate space before draining steam. The output is one
		// mB per 20 mB of steam (rounded down, with a one-mB minimum).
		int requestedWater = Math.max(1, limit / 20);
		int acceptedWater = waterTank.fill(new FluidStack(FluidRegistry.WATER, requestedWater), false);
		if (acceptedWater <= 0) return;
		if (acceptedWater < requestedWater) {
			long steamCapacity = ((long) acceptedWater + 1L) * 20L - 1L;
			limit = (int) Math.min((long) limit, steamCapacity);
		}
		if (limit <= 0) return;
		FluidStack drained = tank.drain(limit, true);
		if (drained == null || drained.amount <= 0) return;
		steamUsage = drained.amount;
		// 1/20 от пара — конденсат, как в рецепте апстрима.
		waterOutput = Math.max(1, steamUsage / 20);
		waterOutput = waterTank.fill(new FluidStack(FluidRegistry.WATER, waterOutput), true);
		// Конденсатор отдаёт немного энергии за перекачку воды.
		storage.receiveEnergy(steamUsage * 2 * tubeMultiplier() / 100, false);
	}

	/**
	 * Принять тепло от соседней турбины.
	 *
	 * Конденсатор рассеивает тепло с водой: на каждый милливедр конденсата
	 * уходит {@link #HEAT_DISSIPATION} единиц тепла. Возвращает, сколько
	 * тепла удалось принять — турбина снимает ровно это количество.
	 */
	public long acceptHeat(long available) {
		if (worldObj == null) return 0;
		// Ноль — это обнуление счётчика за тик, а не попытка принять тепло.
		if (available <= 0) {
			heatBuffer.setHeatStored(0);
			return 0;
		}
		// Столько тепла корпус рассеивает за тик: 40 единиц плюс по 4 за
		// каждый блок конденсационной трубы внутри.
		long limit = 40L + (long) tubes * 4L;
		long wanted = Math.min(available, limit);
		// Тепло уносит конденсат: один милливедр на HEAT_DISSIPATION единиц.
		int water = (int) Math.ceil((double) wanted / (double) HEAT_DISSIPATION);
		int accepted = water > 0 ? waterTank.fill(new FluidStack(FluidRegistry.WATER, water), true) : 0;
		// Если конденсат не помещается, остаток уходит в воздух — вдвое хуже.
		long dissipated = accepted > 0 ? Math.min(wanted, (long) accepted * HEAT_DISSIPATION) : wanted / 2L;
		// Буфер только для интерфейса: сколько тепла прошло за последний тик.
		heatBuffer.setHeatStored(Math.min(dissipated, heatBuffer.getHeatCapacity()));
		return dissipated;
	}

	/** Сколько тепла уносит милливедр конденсата. */
	public static final long HEAT_DISSIPATION = 20L;

	/** Отдать конденсат соседям. */
	private void pushWater() {
		if (waterTank.getFluidAmount() <= 0) return;
		for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
			if (waterTank.getFluidAmount() <= 0) return;
			net.minecraft.tileentity.TileEntity tile = worldObj.getTileEntity(
				xCoord + side.offsetX, yCoord + side.offsetY, zCoord + side.offsetZ);
			if (!(tile instanceof net.minecraftforge.fluids.IFluidHandler)) continue;
			net.minecraftforge.fluids.IFluidHandler handler = (net.minecraftforge.fluids.IFluidHandler) tile;
			FluidStack offer = waterTank.drain(waterTank.getFluidAmount(), false);
			if (offer == null) return;
			int taken = handler.fill(side.getOpposite(), offer, true);
			if (taken > 0) waterTank.drain(taken, true);
		}
	}

	/** Расход пара: 100 mB на блок полости, но не меньше 100. */
	public int steamPerTick() {
		return Math.max(100, interiorVolume() * 100);
	}

	/** Проводимость труб, посчитанная при последней проверке структуры. */
	public int tubeMultiplier() {
		return tubeBonus;
	}

	/** Перевод локальных координат в мировые — как в теплообменнике. */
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

	public FluidTankInfo[] getTankInfo(ForgeDirection from) {
		return new FluidTankInfo[] { tank.getInfo(), waterTank.getInfo() };
	}

	public void readFromNBT(net.minecraft.nbt.NBTTagCompound nbt) {
		super.readFromNBT(nbt);
		waterTank.readFromNBT(nbt.getCompoundTag("waterTank"));
	}

	public void writeToNBT(net.minecraft.nbt.NBTTagCompound nbt) {
		super.writeToNBT(nbt);
		net.minecraft.nbt.NBTTagCompound water = new net.minecraft.nbt.NBTTagCompound();
		waterTank.writeToNBT(water);
		nbt.setTag("waterTank", water);
	}

	/** Конденсатор принимает пар и ничего, кроме пара. */
	public boolean canFill(ForgeDirection from, Fluid fluid) {
		return fluid == NuclearCraft.steam || fluid == NuclearCraft.denseSteam
			|| fluid == FluidRegistry.getFluid("steam") || fluid == FluidRegistry.getFluid("denseSteam");
	}

	/** Наружу пар не отдаём: он конденсируется внутри. */
	public FluidStack drain(ForgeDirection from, int maxDrain, boolean doDrain) {
		return null;
	}

	public FluidStack drain(ForgeDirection from, FluidStack resource, boolean doDrain) {
		return null;
	}

	public boolean canDrain(ForgeDirection from, Fluid fluid) {
		return false;
	}
}
