package nc.tile.multiblock;

import nc.NuclearCraft;
import nc.block.NCBlocks;
import nc.multiblock.MultiblockHostAdapter;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;

/**
 * Теплообменник — второй мультиблок мода.
 *
 * В 2.19d теплообменник стоит в цепочке охлаждения: пар из реактора входит
 * в корпус и там конденсируется, отдавая тепло, а тепло превращается в RF.
 * У нас пар — настоящий флюид, поэтому схема переносится почти дословно:
 *
 *  - в бак контроллера заливают пар (обычный или плотный из декомпрессора);
 *  - пока структура собрана, пар расходуется и отдаёт тепло в теплоноситель;
 *  - тепло превращается в RF только пока теплоноситель не остыл: чем горячее
 *    контур, тем меньше снимаемая мощность, а перегрев вообще её обнуляет;
 *  - чем больше полость внутри корпуса, тем больше пара теплообменник
 *    успевает сконденсировать, поэтому объём полости — это мощность.
 *
 * Структура проверяется общим ядром ({@link MultiblockHostAdapter}):
 * корпус из блоков реактора, контроллер — этот блок. От реактора
 * теплообменник отличается только блоком оболочки и набором контроллеров,
 * поэтому обход куба у них один и тот же код.
 */
public class TileHeatExchanger extends TileMultiblockMachine {
	
	/** Буфер энергии: 5 000 000 RF, как у большого мультиблока. */
	public static final int CAPACITY = 5000000;
	public static final int TANK_CAPACITY = 32000;
	/**
	 * Ёмкость теплового контура. В апстриме она зависит от собранной
	 * структуры; здесь фиксированная и подобрана так, чтобы полностью
	 * пустой контур прогревался примерно за полминуты работы на полной
	 * подаче пара.
	 */
	public static final long HEAT_CAPACITY = 2400000L;
	/** Сколько тепла даёт одно милливедро пара. */
	public static final long HEAT_PER_MB = 2L;
	
	/** Второй бак — конденсат: пар входит, вода выходит. */
	public net.minecraftforge.fluids.FluidTank waterTank;
	
	/** Сколько пара сконденсировано в прошлом тике, mB. */
	public int steamUsage;
	/** Сколько RF выдаётся в тик. */
	public int generation;
	
	private MultiblockHostAdapter host;
	private boolean active;
	/** Steam heat not yet claimed by a neighbouring fission reactor. */
	private long removableHeat;
	
	public TileHeatExchanger() {
		super(CAPACITY, 20000, TANK_CAPACITY, HEAT_CAPACITY);
		waterTank = new net.minecraftforge.fluids.FluidTank(TANK_CAPACITY);
	}
	
	/** Период проверки структуры: как у реактора, чтобы не сканировать каждый тик. */
	public void updateEntity() {
		if (worldObj == null) return;
		if (!worldObj.isRemote) {
			if (structureTick++ % structurePeriod() == 0) {
				scanStructure();
			}
		}
		super.updateEntity();
		if (!worldObj.isRemote) {
			coolDown();
			pushWater();
		}
		if (!worldObj.isRemote && active != isWorking()) {
			active = isWorking();
			nc.block.multiblock.BlockHeatExchanger.updateBlockState(active, worldObj, xCoord, yCoord, zCoord);
		}
	}
	
	/**
	 * Блоки, из которых можно собрать корпус.
	 *
	 * Список собирается на месте, а не лежит в статическом поле: статический
	 * массив захватил бы ссылки на блоки в момент загрузки класса тайла, а
	 * это может случиться до их регистрации.
	 */
	private static net.minecraft.block.Block[] casings() {
		return new net.minecraft.block.Block[] {
			NCBlocks.heatExchangerFrame, NCBlocks.heatExchangerWall,
			NCBlocks.heatExchangerGlass, NCBlocks.heatExchangerVent
		};
	}

	/** Работает, если структура собрана, есть пар и хватает места для конденсата. */
	public boolean isWorking() {
		return isComplete() && tank.getFluidAmount() > 0
			&& waterTank.fill(new net.minecraftforge.fluids.FluidStack(net.minecraftforge.fluids.FluidRegistry.WATER, 1), false) > 0;
	}
	
	/** Полная проверка структуры мультиблока. */
	public void scanStructure() {
		if (host == null) {
			// Корпус теплообменника собирается из рамы, стены, стекла и
			// вентиляции — любой из этих блоков годится в любую точку корпуса.
			host = new MultiblockHostAdapter(worldObj, xCoord, yCoord, zCoord, getBlockMetadata(),
				NCBlocks.heatExchangerFrame, casings(),
				new net.minecraft.block.Block[] {NCBlocks.heatExchangerIdle, NCBlocks.heatExchangerActive});
		}
		boolean built = host.validate();
		complete = built ? 1 : 0;
		// Persist the localization key, not the server's locale-specific text.
		problem = built ? "" : host.problem();
		if (built) {
			x0 = host.x0(); y0 = host.y0(); z0 = host.z0();
			x1 = host.x1(); y1 = host.y1(); z1 = host.z1();
		}
	}
	
	/**
	 * Конденсация пара. Объём полости задаёт предел: маленький корпус
	 * физически не успевает забрать тепло из большого потока.
	 */
	protected void tickMachine() {
		generation = 0;
		steamUsage = 0;
		removableHeat = 0L;
		if (!isComplete() || tank.getFluidAmount() <= 0) return;
		int limit = Math.min(tank.getFluidAmount(), steamPerTick());
		if (limit <= 0) return;
		// Do not consume steam unless the matching amount of condensate fits.
		// Simulating the fill also rejects a stale/non-water output tank safely.
		limit = Math.min(limit, waterTank.fill(
			new net.minecraftforge.fluids.FluidStack(net.minecraftforge.fluids.FluidRegistry.WATER, limit), false));
		if (limit <= 0) return;
		net.minecraftforge.fluids.FluidStack drained = tank.drain(limit, true);
		if (drained == null || drained.amount <= 0) return;
		steamUsage = drained.amount;
		// Пар отдаёт тепло контуру. Нагретый контур вырабатывает меньше:
		// КПД падает линейно до нуля у предела ёмкости — это перенос
		// апстримной зависимости мощности от температуры теплоносителя.
		removableHeat = heatBuffer.addHeat((long) drained.amount * HEAT_PER_MB, false);
		double efficiency = 1D - heatBuffer.getTemperature();
		// 4 RF с милливедра при холодном контуре; теплообменник выгоднее
		// паровой турбины по топливу, но требует собранного корпуса.
		generation = (int) Math.round(drained.amount * 4D * tubeMultiplier() / 100D * efficiency);
		if (generation > 0) storage.receiveEnergy(generation, false);
		// Сконденсированный пар становится водой: та же тысяча милливедер,
		// что вошла паром, выходит конденсатом.
		waterTank.fill(new net.minecraftforge.fluids.FluidStack(
			net.minecraftforge.fluids.FluidRegistry.WATER, drained.amount), true);
	}
	
	/** Отдать конденсат соседним трубам и бакам. */
	private void pushWater() {
		if (waterTank.getFluidAmount() <= 0) return;
		for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
			if (waterTank.getFluidAmount() <= 0) return;
			net.minecraft.tileentity.TileEntity tile = worldObj.getTileEntity(
				xCoord + side.offsetX, yCoord + side.offsetY, zCoord + side.offsetZ);
			if (!(tile instanceof net.minecraftforge.fluids.IFluidHandler)) continue;
			net.minecraftforge.fluids.IFluidHandler handler = (net.minecraftforge.fluids.IFluidHandler) tile;
			net.minecraftforge.fluids.FluidStack offer = waterTank.drain(waterTank.getFluidAmount(), false);
			if (offer == null) return;
			int accepted = handler.fill(side.getOpposite(), offer, true);
			if (accepted > 0) waterTank.drain(accepted, true);
		}
	}
	
	/** Расход пара в тик: 50 mB на каждый блок объёма полости, но не больше бака. */
	public int steamPerTick() {
		return Math.max(50, interiorVolume() * 50);
	}
	
	public int maxGeneration() {
		return TANK_CAPACITY * 4 * tubeMultiplier() / 100;
	}

	/**
	 * Снять тепло с соседнего солевого реактора.
	 *
	 * Теплообменник в цепочке охлаждения работает как «холодильник»: он
	 * забирает тепло контура реактора и отдаёт его пару, который приходит в
	 * его бак. Возвращает, сколько тепла удалось снять; реактор вычитает
	 * ровно это количество.
	 *
	 * Снимается только тепло реально обработанного пара, которое поместилось
	 * в тепловой буфер. Несколько соседних реакторов делят один бюджет: одно
	 * и то же количество пара нельзя зачесть для охлаждения повторно.
	 */
	public long removeHeat(long available) {
		if (worldObj == null || !isComplete() || available <= 0 || steamUsage <= 0 || removableHeat <= 0) return 0;
		long removed = Math.min(available, removableHeat);
		removableHeat -= removed;
		return removed;
	}

	/** Тепло контура в процентах от ёмкости — для интерфейса. */
	public int heatPercent() {
		return (int) Math.round(heatBuffer.getTemperature() * 100D);
	}

	/** Сколько RF/т даёт контур при текущем нагреве. */
	public int efficiencyPercent() {
		return (int) Math.round((1D - heatBuffer.getTemperature()) * 100D);
	}

	/**
	 * Охлаждение контура соседними активными охладителями и конденсатором.
	 *
	 * В апстриме тепло снимает отдельный активный охладитель, который
	 * качает хладагент через теплообменник. Здесь тот же блок работает
	 * проще: если он стоит вплотную к контроллеру и в нём есть хладагент,
	 * он забирает часть тепла контура за тик.
	 */
	protected void coolDown() {
		if (heatBuffer.isEmpty()) {
			removableHeat = 0L;
			return;
		}
		long removed = 0;
		for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
			net.minecraft.tileentity.TileEntity tile = worldObj.getTileEntity(
				xCoord + side.offsetX, yCoord + side.offsetY, zCoord + side.offsetZ);
			if (tile instanceof nc.tile.other.TileActiveCooler) {
				removed += ((nc.tile.other.TileActiveCooler) tile).coolHeat(heatBuffer.getHeatStored());
			}
		}
		if (removed > 0) dissipateBufferedHeat(removed);
		// Даже без охладителя контур понемногу остывает сам: иначе один
		// неудачный прогрев выключал бы теплообменник навсегда.
		dissipateBufferedHeat(Math.max(1L, heatBuffer.getHeatStored() / 2000L));
	}

	/** Remove stored heat and invalidate the same amount of cooling credit. */
	private void dissipateBufferedHeat(long amount) {
		long dissipated = heatBuffer.removeHeat(amount, false);
		removableHeat = Math.max(0L, removableHeat - dissipated);
	}

	/**
	 * Во сколько процентов от базовой теплоотдачи работает корпус: считается
	 * по самой «слабой» трубе внутри полости. Пустой корпус — меди на 100%.
	 *
	 * Это упрощение апстрима: там проводимость трубы считается по каждой
	 * ячейке теплообменника отдельно, а у нас трубы — обычные блоки полости,
	 * и общий множитель даёт ту же разницу между медью, твёрдым углеродом и
	 * термопроводящим сплавом.
	 */
	public int tubeMultiplier() {
		if (complete != 1) return 100;
		int best = 100;
		int found = 0;
		for (int y = y0 + 1; y <= y1 - 1; y++) {
			for (int z = z0 + 1; z <= z1 - 1; z++) {
				for (int x = x0 + 1; x <= x1 - 1; x++) {
					int wx = worldX(x, z);
					int wz = worldZ(x, z);
					net.minecraft.block.Block block = worldObj.getBlock(wx, yCoord + y, wz);
					if (block == NCBlocks.heatExchangerTube) {
						found++;
						int meta = worldObj.getBlockMetadata(wx, yCoord + y, wz);
						best = Math.max(best, (int) Math.round(nc.block.multiblock.BlockHeatExchangerTube.conductivity(meta) * 100D));
					}
				}
			}
		}
		return found > 0 ? best : 100;
	}

	/**
	 * Перевод локальной координаты мультиблока в мировую по X.
	 *
	 * Границы структуры (x0..z1) — локальные, как их вернул обходчик: ось X
	 * мультиблока всегда смотрит от контроллера наружу, а поворот задаётся
	 * метаданными блока-контроллера. Формулы те же, что в
	 * {@link nc.multiblock.MultiblockHostAdapter#blockAt}.
	 */
	private int worldX(int x, int z) {
		int meta = getBlockMetadata();
		if (meta == 4) return xCoord + x;
		if (meta == 2) return xCoord - z;
		if (meta == 5) return xCoord - x;
		if (meta == 3) return xCoord + z;
		return xCoord;
	}

	/** То же для мировой Z. */
	private int worldZ(int x, int z) {
		int meta = getBlockMetadata();
		if (meta == 4) return zCoord + z;
		if (meta == 2) return zCoord + x;
		if (meta == 5) return zCoord - z;
		if (meta == 3) return zCoord - x;
		return zCoord;
	}
	
	/** Теплообменник принимает пар — обычный и плотный. */
	public net.minecraftforge.fluids.FluidTankInfo[] getTankInfo(ForgeDirection from) {
		return new net.minecraftforge.fluids.FluidTankInfo[] { tank.getInfo(), waterTank.getInfo() };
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
	
	public boolean canFill(ForgeDirection from, Fluid fluid) {
		return fluid == NuclearCraft.steam || fluid == NuclearCraft.denseSteam
			|| fluid == FluidRegistry.getFluid("steam") || fluid == FluidRegistry.getFluid("denseSteam");
	}
	
	/** Отработанный пар наружу не отдаём: он конденсируется внутри. */
	public net.minecraftforge.fluids.FluidStack drain(ForgeDirection from, int maxDrain, boolean doDrain) {
		return null;
	}
	
	public net.minecraftforge.fluids.FluidStack drain(ForgeDirection from, net.minecraftforge.fluids.FluidStack resource, boolean doDrain) {
		return null;
	}
	
	public boolean canDrain(ForgeDirection from, Fluid fluid) {
		return false;
	}
}
