package nc.tile.multiblock;

import cofh.api.energy.EnergyStorage;
import cofh.api.energy.IEnergyHandler;
import nc.NuclearCraft;
import nc.tile.internal.heat.HeatBuffer;
import nc.util.NCDirty;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidHandler;

/**
 * Основа машины-мультиблока: энергия и один бак.
 *
 * Мультиблоки 2.19d (теплообменник, турбина) собираются из корпуса и внутри
 * работают с жидкостью и RF. Общая часть у них одна и та же: буфер энергии,
 * бак, приём жидкости и отправка энергии в соседние машины. Здесь она
 * вынесена, чтобы контроллер писал только свою механику.
 *
 * Здесь же лежит тепловой буфер. Тепло — отдельная величина: реактор и
 * теплообменник греют контур, турбина и конденсатор его охлаждают, а энергия
 * получается уже из разницы температур. Один буфер на всех наследуется от
 * апстримного {@code HeatBuffer}.
 *
 * Класс не знает, как проверяется структура — это дело контроллера и
 * {@link nc.multiblock.MultiblockValidator}.
 */
public abstract class TileMultiblockMachine extends TileEntity implements IEnergyHandler, IFluidHandler {
	
	public EnergyStorage storage;
	public FluidTank tank;
	/** Тепловой буфер: накопленное тепло и ёмкость контура. */
	public HeatBuffer heatBuffer;
	
	/** Признак сборки структуры: 1 — собрана. */
	public int complete;
	/** Ключ локализации ошибки сборки; перевод выполняется на клиенте. */
	public String problem = "";
	/** Границы структуры в мировых координатах. */
	public int x0, y0, z0, x1, y1, z1;
	
	/** Значения прошлого тика — чтобы не помечать блок изменённым зря. */
	protected long[] dirtyState;
	
	public TileMultiblockMachine(int energyCapacity, int energyTransfer, int tankCapacity) {
		this(energyCapacity, energyTransfer, tankCapacity, 0L);
	}

	public TileMultiblockMachine(int energyCapacity, int energyTransfer, int tankCapacity, long heatCapacity) {
		storage = new EnergyStorage(energyCapacity, energyTransfer);
		tank = new FluidTank(tankCapacity);
		heatBuffer = new HeatBuffer(heatCapacity);
	}
	
	public void updateEntity() {
		super.updateEntity();
		if (worldObj != null && !worldObj.isRemote) {
			tickMachine();
			pushEnergy();
		}
		dirtyState = NCDirty.update(this, dirtyState, storage.getEnergyStored(), tank.getFluidAmount(), complete,
			heatBuffer.getHeatStored(), heatBuffer.getHeatCapacity());
	}
	
	/** Механика конкретного мультиблока: расход жидкости, выработка. */
	protected abstract void tickMachine();
	
	/** Отправить накопленную энергию соседям. */
	protected void pushEnergy() {
		if (storage.getEnergyStored() <= 0) return;
		for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
			if (storage.getEnergyStored() <= 0) return;
			TileEntity tile = worldObj.getTileEntity(xCoord + side.offsetX, yCoord + side.offsetY, zCoord + side.offsetZ);
			if (tile == null || tile instanceof TileMultiblockMachine) continue;
			if (tile instanceof IEnergyHandler) {
				IEnergyHandler handler = (IEnergyHandler) tile;
				storage.extractEnergy(handler.receiveEnergy(side.getOpposite(), storage.getEnergyStored(), false), false);
			}
		}
	}
	
	/** Объём полости мультиблока — от него зависит производительность. */
	public int interiorVolume() {
		if (complete != 1) return 0;
		return Math.max(0, x1 - x0 - 1) * Math.max(0, y1 - y0 - 1) * Math.max(0, z1 - z0 - 1);
	}
	
	public boolean isComplete() {
		return complete == 1;
	}
	
	/** Признак сборки для GUI: клиент читает то, что пришло в пакете. */
	public boolean completeBoolean() {
		return complete == 1;
	}
	
	// --- жидкость ---------------------------------------------------------
	
	public int fill(ForgeDirection from, FluidStack resource, boolean doFill) {
		if (resource == null || !canFill(from, resource.getFluid())) return 0;
		return tank.fill(resource, doFill);
	}
	
	/** Какую жидкость принимает машина. По умолчанию — никакую. */
	public boolean canFill(ForgeDirection from, net.minecraftforge.fluids.Fluid fluid) {
		return false;
	}
	
	public FluidStack drain(ForgeDirection from, FluidStack resource, boolean doDrain) {
		return tank.drain(resource == null ? 0 : resource.amount, doDrain);
	}
	
	public FluidStack drain(ForgeDirection from, int maxDrain, boolean doDrain) {
		return tank.drain(maxDrain, doDrain);
	}
	
	public FluidTankInfo[] getTankInfo(ForgeDirection from) {
		return new FluidTankInfo[] { tank.getInfo() };
	}
	
	// --- энергия ----------------------------------------------------------
	
	public boolean canConnectEnergy(ForgeDirection from) {
		return true;
	}
	
	/** Мультиблок-машина энергию только отдаёт. */
	public int receiveEnergy(ForgeDirection from, int maxReceive, boolean simulate) {
		return 0;
	}
	
	public int extractEnergy(ForgeDirection from, int maxExtract, boolean simulate) {
		return storage.extractEnergy(maxExtract, simulate);
	}
	
	public int getEnergyStored(ForgeDirection from) {
		return storage.getEnergyStored();
	}
	
	public int getMaxEnergyStored(ForgeDirection from) {
		return storage.getMaxEnergyStored();
	}
	
	// --- сеть и сохранение ------------------------------------------------
	
	public void readFromNBT(NBTTagCompound nbt) {
		super.readFromNBT(nbt);
		storage.readFromNBT(nbt.getCompoundTag("storage"));
		tank.readFromNBT(nbt.getCompoundTag("tank"));
		heatBuffer.readAll(nbt);
		complete = nbt.getInteger("complete");
		problem = nbt.getString("problem");
		x0 = nbt.getInteger("x0"); y0 = nbt.getInteger("y0"); z0 = nbt.getInteger("z0");
		x1 = nbt.getInteger("x1"); y1 = nbt.getInteger("y1"); z1 = nbt.getInteger("z1");
	}
	
	public void writeToNBT(NBTTagCompound nbt) {
		super.writeToNBT(nbt);
		NBTTagCompound energy = new NBTTagCompound();
		storage.writeToNBT(energy);
		nbt.setTag("storage", energy);
		NBTTagCompound fluid = new NBTTagCompound();
		tank.writeToNBT(fluid);
		nbt.setTag("tank", fluid);
		heatBuffer.writeAll(nbt);
		nbt.setInteger("complete", complete);
		nbt.setString("problem", problem == null ? "" : problem);
		nbt.setInteger("x0", x0); nbt.setInteger("y0", y0); nbt.setInteger("z0", z0);
		nbt.setInteger("x1", x1); nbt.setInteger("y1", y1); nbt.setInteger("z1", z1);
	}
	
	public Packet getDescriptionPacket() {
		NBTTagCompound nbt = new NBTTagCompound();
		writeToNBT(nbt);
		return new S35PacketUpdateTileEntity(xCoord, yCoord, zCoord, 0, nbt);
	}
	
	public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity packet) {
		super.onDataPacket(net, packet);
		readFromNBT(packet.func_148857_g());
	}
	
	/** Проверка структуры: у каждого контроллера своя. */
	public abstract void scanStructure();
	
	/** Период полной проверки структуры, тиков. */
	protected int structureTick;
	
	/** Сколько тиков между проверками структуры (из конфига реактора). */
	protected int structurePeriod() {
		return Math.max(20, NuclearCraft.fissionUpdateRate);
	}
}
