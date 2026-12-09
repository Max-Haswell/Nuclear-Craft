package nc.tile.other;

import nc.util.NCDirty;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidHandler;

/**
 * Активный жидкостный охладитель из NuclearCraft 2.19d.
 *
 * В отличие от пассивных реакторных охладителей, этот блок берёт теплоноситель
 * не из себя, а из внешнего бака: в него закачивают жидкость-хладагент, она
 * постепенно расходуется, а блок охлаждает реактор рядом. В 2.19d расход
 * задаётся множителем {@code machine_update_rate * active_cooler_max_rate / 20};
 * здесь частота обновления фиксированная (раз в 10 тиков), поэтому расход
 * считается от той же базовой скорости и периода раздачи.
 *
 * Блок работает и как бак: соседние активные охладители выравнивают уровень
 * жидкости между собой, поэтому цепочка охладителей расходуется равномерно.
 */
public class TileActiveCooler extends TileEntity implements IFluidHandler {

	/** Ёмкость собственного бака. */
	public static final int CAPACITY = 4000;
	/** Период раздачи/расхода в тиках. */
	public static final int PERIOD = 10;

	public FluidTank tank = new FluidTank(CAPACITY);

	/** Работает ли охладитель — включается, когда в баке есть жидкость. */
	public boolean isActive;

	private int tick;
	private long[] dirtyState;

	public TileActiveCooler() {
		super();
	}

	public void updateEntity() {
		if (worldObj == null || worldObj.isRemote) return;

		tick++;
		if (tick >= PERIOD) {
			tick = 0;
			spreadFluid();
			if (isActive && tank.getFluidAmount() > 0) tank.drain(Math.max(1, PERIOD / 2), true);
		}
		isActive = tank.getFluidAmount() > 0;

		dirtyState = NCDirty.update(this, dirtyState, tank.getFluidAmount(), isActive ? 1 : 0);
	}

	/** Выровнять уровень жидкости с соседними активными охладителями. */
	private void spreadFluid() {
		if (tank.getFluidAmount() <= 0) return;
		for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
			TileEntity tile = worldObj.getTileEntity(xCoord + side.offsetX, yCoord + side.offsetY, zCoord + side.offsetZ);
			if (!(tile instanceof TileActiveCooler)) continue;
			TileActiveCooler other = (TileActiveCooler) tile;
			int diff = tank.getFluidAmount() - other.tank.getFluidAmount();
			if (diff <= 1) continue;
			FluidStack half = tank.drain(diff / 2, false);
			if (half == null) continue;
			int accepted = other.tank.fill(half, true);
			if (accepted > 0) tank.drain(accepted, true);
		}
	}

	/**
	 * Снять тепло с соседнего теплообменника.
	 *
	 * Один милливедр хладагента забирает {@link #HEAT_PER_MB} тепла, но не
	 * больше, чем есть в баке и чем просит теплообменник. Расход — половина
	 * милливедра за вызов, то есть примерно 1 mB в секунду при вызове раз в
	 * тик: бак на 4000 mB работает около часа, что и задумано в апстриме.
	 *
	 * Возвращает, сколько тепла удалось снять. Вызывается теплообменником,
	 * поэтому сам тик охладителя остаётся прежним.
	 */
	public long coolHeat(long available) {
		if (worldObj == null || available <= 0 || tank.getFluidAmount() <= 0) return 0;
		long wanted = Math.min(available, HEAT_PER_MB);
		// Округляем вверх: даже за милливедр хладагента снимается полная порция.
		int used = (int) Math.ceil((double) wanted / (double) HEAT_PER_MB);
		FluidStack drained = tank.drain(Math.min(used, tank.getFluidAmount()), true);
		if (drained == null || drained.amount <= 0) return 0;
		return (long) drained.amount * HEAT_PER_MB;
	}

	/** Сколько тепла забирает милливедр хладагента. */
	public static final long HEAT_PER_MB = 4000L;

	// IFluidHandler

	public int fill(ForgeDirection from, FluidStack resource, boolean doFill) {
		return tank.fill(resource, doFill);
	}

	public FluidStack drain(ForgeDirection from, FluidStack resource, boolean doDrain) {
		if (resource == null || !resource.isFluidEqual(tank.getFluid())) return null;
		return tank.drain(resource.amount, doDrain);
	}

	public FluidStack drain(ForgeDirection from, int maxDrain, boolean doDrain) {
		return tank.drain(maxDrain, doDrain);
	}

	public boolean canFill(ForgeDirection from, Fluid fluid) {
		return true;
	}

	public boolean canDrain(ForgeDirection from, Fluid fluid) {
		return true;
	}

	public FluidTankInfo[] getTankInfo(ForgeDirection from) {
		return new FluidTankInfo[] { tank.getInfo() };
	}

	// NBT

	public void readFromNBT(NBTTagCompound nbt) {
		super.readFromNBT(nbt);
		tick = nbt.getInteger("tick");
		isActive = nbt.getBoolean("isActive");
		tank.readFromNBT(nbt.getCompoundTag("tank"));
	}

	public void writeToNBT(NBTTagCompound nbt) {
		super.writeToNBT(nbt);
		nbt.setInteger("tick", tick);
		nbt.setBoolean("isActive", isActive);
		NBTTagCompound tankTag = new NBTTagCompound();
		tank.writeToNBT(tankTag);
		nbt.setTag("tank", tankTag);
	}
}
