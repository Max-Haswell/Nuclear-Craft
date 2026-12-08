package nc.tile.turbine;

import cofh.api.energy.EnergyStorage;
import nc.NuclearCraft;
import nc.block.NCBlocks;
import nc.block.turbine.BlockTurbine;
import nc.tile.generator.TileContinuousBase;
import nc.turbine.TurbineShaft;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidHandler;

/**
 * Контроллер турбины.
 *
 * В 2.19d турбина — мультиблок, который крутится от пара: пар входит в
 * корпус, ротор крутится, на выходе RF. Здесь та же схема в масштабе одной
 * машины: контроллер принимает пар в бак, считает вал лопаток над собой и
 * переводит пар в энергию.
 *
 * Чем длиннее вал, тем больше пара турбина успевает прогнать за тик, поэтому
 * мощность растёт вместе с ним. Без лопаток пар не расходуется — ротору
 * нечем крутиться.
 */
public class TileTurbine extends TileContinuousBase implements IFluidHandler {
	
	/** Бак под пар: 16 000 mB, как у парового генератора мода. */
	public FluidTank tank;
	
	/** Сколько RF/т турбина выдаёт сейчас. */
	public int generation;
	/** Обороты в минуту — для интерфейса. */
	public int rpm;
	/** Сколько блоков лопаток в валу сейчас. */
	public int blades;
	/** Пар, израсходованный в прошлом тике: нужно для интерфейса и NEI. */
	public int steamUsage;
	/** Тик последнего пересчёта вала. */
	private int lastScan;
	/** Работала ли турбина в прошлом тике — чтобы не трогать блок зря. */
	private boolean active;
	
	public static final int CAPACITY = 1000000;
	public static final int TANK_CAPACITY = 16000;
	
	public TileTurbine() {
		super("turbine", 0);
		// Свой буфер: мощность зависит от вала, поэтому её нельзя задать в super.
		storage = new EnergyStorage(CAPACITY, 20000);
		tank = new FluidTank(TANK_CAPACITY);
	}
	
	public void updateEntity() {
		if (worldObj == null) return;
		if (!worldObj.isRemote && (++lastScan % 20 == 0 || blades <= 0)) {
			scanShaft();
		}
		super.updateEntity();
		if (!worldObj.isRemote && active != isSpinning()) {
			active = isSpinning();
			BlockTurbine.updateBlockState(active, worldObj, xCoord, yCoord, zCoord);
		}
	}
	
	/** Пересчёт вала: длина колонны лопаток, обороты и расход пара. */
	private void scanShaft() {
		blades = TurbineShaft.bladeCount(worldObj, xCoord, yCoord, zCoord, NCBlocks.turbineBlade);
		rpm = TurbineShaft.rpm(blades);
		generation = TurbineShaft.power(blades);
	}
	
	/** Крутится ли ротор прямо сейчас. */
	public boolean isSpinning() {
		return blades > 0 && tank.getFluidAmount() > 0;
	}
	
	/**
	 * Пар -> энергия. Расход ограничен длиной вала, поэтому короткий вал
	 * «захлёбывается» паром, а длинный прокачивает его на полную.
	 */
	public void energy() {
		steamUsage = 0;
		if (blades <= 0 || tank.getFluidAmount() <= 0) return;
		int available = Math.min(tank.getFluidAmount(), TurbineShaft.steamPerTick(blades));
		if (available <= 0) return;
		FluidStack drained = tank.drain(available, true);
		if (drained == null || drained.amount <= 0) return;
		steamUsage = drained.amount;
		// 2 RF с милливедра пара на лопатку, но с убывающей отдачей.
		storage.receiveEnergy(drained.amount * TurbineShaft.rfPerMillibucket(blades), false);
	}
	
	public int maxGeneration() {
		return TurbineShaft.power(TurbineShaft.MAX_LENGTH);
	}
	
	/** Турбина принимает только пар — обычный и плотный из декомпрессора. */
	public int fill(ForgeDirection from, FluidStack resource, boolean doFill) {
		if (resource == null || !canFill(from, resource.getFluid())) return 0;
		return tank.fill(resource, doFill);
	}
	
	public FluidStack drain(ForgeDirection from, FluidStack resource, boolean doDrain) {
		return null;
	}
	
	public FluidStack drain(ForgeDirection from, int maxDrain, boolean doDrain) {
		return null;
	}
	
	public boolean canFill(ForgeDirection from, Fluid fluid) {
		return fluid == NuclearCraft.steam || fluid == FluidRegistry.getFluid("steam");
	}
	
	public boolean canDrain(ForgeDirection from, Fluid fluid) {
		return false;
	}
	
	public FluidTankInfo[] getTankInfo(ForgeDirection from) {
		return new FluidTankInfo[] { tank.getInfo() };
	}
	
	public void readFromNBT(NBTTagCompound nbt) {
		super.readFromNBT(nbt);
		tank.readFromNBT(nbt.getCompoundTag("tank"));
	}
	
	public void writeToNBT(NBTTagCompound nbt) {
		super.writeToNBT(nbt);
		NBTTagCompound fluidTag = new NBTTagCompound();
		tank.writeToNBT(fluidTag);
		nbt.setTag("tank", fluidTag);
	}
}
