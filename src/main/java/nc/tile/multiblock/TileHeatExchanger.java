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
 *  - пока структура собрана, пар расходуется и превращается в энергию;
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
	
	/** Второй бак — конденсат: пар входит, вода выходит. */
	public net.minecraftforge.fluids.FluidTank waterTank;
	
	/** Сколько пара сконденсировано в прошлом тике, mB. */
	public int steamUsage;
	/** Сколько RF выдаётся в тик. */
	public int generation;
	
	private MultiblockHostAdapter host;
	private boolean active;
	
	public TileHeatExchanger() {
		super(CAPACITY, 20000, TANK_CAPACITY);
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
			pushWater();
		}
		if (!worldObj.isRemote && active != isWorking()) {
			active = isWorking();
			nc.block.multiblock.BlockHeatExchanger.updateBlockState(active, worldObj, xCoord, yCoord, zCoord);
		}
	}
	
	/** Работает, если структура собрана и в баке есть пар. */
	public boolean isWorking() {
		return isComplete() && tank.getFluidAmount() > 0;
	}
	
	/** Полная проверка структуры мультиблока. */
	public void scanStructure() {
		if (host == null) {
			host = new MultiblockHostAdapter(worldObj, xCoord, yCoord, zCoord, getBlockMetadata(),
				NCBlocks.reactorBlock, new net.minecraft.block.Block[] {NCBlocks.heatExchangerIdle, NCBlocks.heatExchangerActive});
		}
		boolean built = host.validate();
		complete = built ? 1 : 0;
		problem = built ? "" : net.minecraft.util.StatCollector.translateToLocal(host.problem());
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
		if (!isComplete() || tank.getFluidAmount() <= 0) return;
		int limit = Math.min(tank.getFluidAmount(), steamPerTick());
		if (limit <= 0) return;
		net.minecraftforge.fluids.FluidStack drained = tank.drain(limit, true);
		if (drained == null || drained.amount <= 0) return;
		steamUsage = drained.amount;
		// 4 RF с милливедра: теплообменник выгоднее паровой турбины по топливу,
		// но требует собранного корпуса и потому дороже на старте.
		generation = drained.amount * 4;
		storage.receiveEnergy(generation, false);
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
		return TANK_CAPACITY * 4;
	}
	
	/** Теплообменник принимает пар — обычный и плотный. */
	public int fill(ForgeDirection from, net.minecraftforge.fluids.FluidStack resource, boolean doFill) {
		if (resource == null || !canFill(from, resource.getFluid())) return 0;
		return tank.fill(resource, doFill);
	}
	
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
