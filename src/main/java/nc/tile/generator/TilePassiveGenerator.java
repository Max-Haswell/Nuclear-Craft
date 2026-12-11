package nc.tile.generator;

import nc.util.NCDirty;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidHandler;

/**
 * Пассивный генератор из NuclearCraft 2.19d: сам производит ресурс, ничего не
 * требуя на входе.
 *
 * В 2.19d это один класс тайла с типом в конструкторе плюс три блока разной
 * плотности (обычный, компактный, плотный): плотность — обычный множитель
 * скорости ×1, ×8, ×64. Здесь так же: тип задаёт, что именно производится
 * (жидкость или предмет), а плотность — множитель.
 *
 * Ресурс складывается во внутренний буфер (бак для жидкостей, стопка для
 * предметов) и выталкивается в соседние трубы/инвентари, поэтому генератор
 * работает сам по себе, без интерфейса и электричества.
 */
public class TilePassiveGenerator extends TileEntity implements IFluidHandler {

	/** Что производит генератор. */
	public enum Type {
		/** Гелий — сборщик гелия. */
		HELIUM,
		/** Вода — источник воды. */
		WATER,
		/** Булыжник — генератор булыжника. */
		COBBLESTONE,
		/** Азот — сборщик азота. */
		NITROGEN,
		/** Аргон — сборщик аргона (газ давления инфильтратора). */
		ARGON,
		/** Неон — сборщик неона (газ давления инфильтратора). */
		NEON
	}

	/** Сколько тиков между порциями ресурса при плотности ×1. */
	public static final int BASE_PERIOD = 40;

	public final Type type;
	/** Множитель плотности: 1, 8 или 64. */
	public final int density;

	/** Буфер жидкости (гелий, вода). Для булыжника не используется. */
	public FluidTank tank;
	/** Буфер предметов (булыжник). */
	private ItemStack buffer;

	private int ticker;
	private long[] dirtyState;

	public TilePassiveGenerator(Type type, int density) {
		this.type = type;
		this.density = Math.max(1, density);
		if (type != Type.COBBLESTONE) {
			this.tank = new FluidTank(fluidBufferSize());
		}
	}

	private int fluidBufferSize() {
		return 4000 * density;
	}

	private Fluid producedFluid() {
		String name;
		if (type == Type.HELIUM) {
			// Гелий в порте зарегистрирован как «NuclearCraft.liquidHelium»
			// (класс FluidHelium), поэтому сначала пробуем короткое имя — его
			// может занять другой мод, — и только потом своё.
			Fluid helium = FluidRegistry.getFluid("helium");
			return helium != null ? helium : nc.NuclearCraft.liquidHelium;
		}
		if (type == Type.WATER) name = "water";
		else if (type == Type.ARGON) name = "argon";
		else if (type == Type.NEON) name = "neon";
		else name = "nitrogen";
		return FluidRegistry.getFluid(name);
	}

	/** Сколько единиц ресурса даёт один шаг при текущей плотности. */
	public int amountPerStep() {
		return density;
	}

	public int period() {
		return Math.max(1, BASE_PERIOD / density);
	}

	public void updateEntity() {
		if (worldObj == null || worldObj.isRemote) return;

		ticker++;
		if (ticker >= period()) {
			ticker = 0;
			produce();
		}
		pushOut();

		dirtyState = NCDirty.update(this, dirtyState,
			tank != null ? tank.getFluidAmount() : 0,
			buffer != null ? buffer.stackSize : 0);
	}

	/** Сделать одну порцию ресурса. */
	private void produce() {
		if (type == Type.COBBLESTONE) {
			int max = 64;
			if (buffer == null) {
				buffer = new ItemStack(Blocks.cobblestone, 0);
			}
			if (buffer.stackSize >= max) return;
			buffer.stackSize = Math.min(max, buffer.stackSize + amountPerStep());
			return;
		}

		Fluid fluid = producedFluid();
		if (fluid == null) return;
		if (tank.getFluidAmount() >= tank.getCapacity()) return;
		tank.fill(new FluidStack(fluid, amountPerStep()), true);
	}

	/** Отдать накопленное соседям: жидкость — в баки, предметы — в инвентари. */
	private void pushOut() {
		for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
			TileEntity tile = worldObj.getTileEntity(xCoord + side.offsetX, yCoord + side.offsetY, zCoord + side.offsetZ);
			if (tile == null) continue;

			if (tank != null && tank.getFluidAmount() > 0) {
				if (tile instanceof IFluidHandler) {
					IFluidHandler handler = (IFluidHandler) tile;
					FluidStack offer = tank.drain(tank.getFluidAmount(), false);
					if (offer != null && offer.amount > 0) {
						int accepted = handler.fill(side.getOpposite(), offer, true);
						if (accepted > 0) tank.drain(accepted, true);
					}
				}
			}

			if (buffer != null && buffer.stackSize > 0 && tile instanceof IInventory) {
				IInventory inventory = (IInventory) tile;
				for (int i = 0; i < inventory.getSizeInventory() && buffer.stackSize > 0; i++) {
					ItemStack stack = inventory.getStackInSlot(i);
					if (stack == null) {
						inventory.setInventorySlotContents(i, buffer.copy());
						buffer = null;
						return;
					}
					if (stack.isItemEqual(buffer) && stack.stackSize < stack.getMaxStackSize()
						&& stack.stackSize < inventory.getInventoryStackLimit()) {
						int space = Math.min(stack.getMaxStackSize(), inventory.getInventoryStackLimit()) - stack.stackSize;
						int move = Math.min(space, buffer.stackSize);
						stack.stackSize += move;
						buffer.stackSize -= move;
						inventory.markDirty();
						if (buffer.stackSize <= 0) {
							buffer = null;
							return;
						}
					}
				}
			}
		}

		// Буфер полон, а трубы/сундуки не забирают — выкидываем предмет на землю.
		if (buffer != null && buffer.stackSize >= 64 && worldObj.getTotalWorldTime() % 100 == 0) {
			EntityItem item = new EntityItem(worldObj, xCoord + 0.5D, yCoord + 1.0D, zCoord + 0.5D, buffer.copy());
			worldObj.spawnEntityInWorld(item);
			buffer = null;
		}
	}

	// IFluidHandler: наружу отдаём только то, что накопили (вход не нужен).

	public int fill(ForgeDirection from, FluidStack resource, boolean doFill) {
		return 0;
	}

	public FluidStack drain(ForgeDirection from, FluidStack resource, boolean doDrain) {
		if (resource == null || tank == null) return null;
		if (!resource.isFluidEqual(tank.getFluid())) return null;
		return tank.drain(resource.amount, doDrain);
	}

	public FluidStack drain(ForgeDirection from, int maxDrain, boolean doDrain) {
		return tank == null ? null : tank.drain(maxDrain, doDrain);
	}

	public boolean canFill(ForgeDirection from, Fluid fluid) {
		return false;
	}

	public boolean canDrain(ForgeDirection from, Fluid fluid) {
		return true;
	}

	public FluidTankInfo[] getTankInfo(ForgeDirection from) {
		return tank == null ? new FluidTankInfo[0] : new FluidTankInfo[] { tank.getInfo() };
	}

	public boolean hasCustomInventoryName() {
		return false;
	}

	public void readFromNBT(NBTTagCompound nbt) {
		super.readFromNBT(nbt);
		ticker = nbt.getInteger("ticker");
		if (tank != null) tank.readFromNBT(nbt.getCompoundTag("tank"));
		if (nbt.hasKey("buffer")) {
			buffer = ItemStack.loadItemStackFromNBT(nbt.getCompoundTag("buffer"));
		}
	}

	public void writeToNBT(NBTTagCompound nbt) {
		super.writeToNBT(nbt);
		nbt.setInteger("ticker", ticker);
		if (tank != null) {
			NBTTagCompound tag = new NBTTagCompound();
			tank.writeToNBT(tag);
			nbt.setTag("tank", tag);
		}
		if (buffer != null) {
			NBTTagCompound tag = new NBTTagCompound();
			buffer.writeToNBT(tag);
			nbt.setTag("buffer", tag);
		}
	}
}
