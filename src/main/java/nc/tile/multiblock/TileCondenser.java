package nc.tile.multiblock;

import nc.NuclearCraft;
import nc.block.NCBlocks;
import nc.crafting.multiblock.ThermalCycleRecipes;
import nc.crafting.recipe.FluidProcessRecipe;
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
 * Рецепты преобразуют exhaust steam и low-quality steam в condensate water
 * партиями 16:1 и 32:1; старые жидкости обычного/плотного пара по-прежнему
 * возвращают воду в отношении 20:1.
 *
 * Выход сохраняется в отдельном баке, чтобы конденсат можно было забрать
 * через `IFluidHandler`. Тепловой буфер и выработка RF остаются частью
 * упрощённой локальной модели мультиблока.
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

	/** Выходной бак для воды или зарегистрированного condensate water. */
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
		if (!isComplete()) return false;
		FluidProcessRecipe recipe = ThermalCycleRecipes.findCondenserRecipe(tank.getFluid());
		if (recipe == null) return false;
		FluidStack[] inputs = recipe.inputs();
		FluidStack[] outputs = recipe.outputs();
		if (inputs.length == 0 || outputs.length == 0 || inputs[0] == null || outputs[0] == null) return false;
		if (tank.getFluidAmount() < inputs[0].amount) return false;
		return waterTank.fill(new FluidStack(outputs[0].getFluid(), outputs[0].amount), false) >= outputs[0].amount;
	}

	/**
	 * Condense an exact exhaust-steam grade (or legacy steam) after reserving
	 * enough output space for the full recipe batch.
	 */
	protected void tickMachine() {
		steamUsage = 0;
		waterOutput = 0;
		if (!isComplete()) return;
		FluidProcessRecipe recipe = ThermalCycleRecipes.findCondenserRecipe(tank.getFluid());
		if (recipe == null) return;
		FluidStack[] inputs = recipe.inputs();
		FluidStack[] outputs = recipe.outputs();
		if (inputs.length == 0 || outputs.length == 0 || inputs[0] == null || outputs[0] == null) return;

		int inputPerBatch = inputs[0].amount;
		int outputPerBatch = outputs[0].amount;
		int operations = Math.min(tank.getFluidAmount(), steamPerTick()) / inputPerBatch;
		if (operations <= 0) return;
		int accepted = waterTank.fill(new FluidStack(outputs[0].getFluid(), operations * outputPerBatch), false);
		operations = Math.min(operations, accepted / outputPerBatch);
		if (operations <= 0) return;

		FluidStack drained = tank.drain(operations * inputPerBatch, true);
		if (drained == null || drained.amount < inputPerBatch) return;
		int completedBatches = drained.amount / inputPerBatch;
		int productAmount = completedBatches * outputPerBatch;
		if (productAmount <= 0) return;
		waterOutput = waterTank.fill(new FluidStack(outputs[0].getFluid(), productAmount), true);
		if (waterOutput <= 0) return;
		steamUsage = drained.amount;
		long generated = (long) steamUsage * 2L * tubeMultiplier() / 100L;
		storage.receiveEnergy((int) Math.min((long) Integer.MAX_VALUE, generated), false);
	}

	/**
	 * Принять тепло от соседней турбины.
	 *
	 * Теплоотвод отделён от продуктового бака: он не добавляет воду сверх
	 * жидкостного рецепта. Возвращает, сколько тепла удалось принять —
	 * турбина снимает ровно это количество.
	 */
	public long acceptHeat(long available) {
		if (worldObj == null) return 0;
		// Ноль — это обнуление счётчика за тик, а не попытка принять тепло.
		if (available <= 0) {
			heatBuffer.setHeatStored(0);
			return 0;
		}
		if (!isComplete()) return 0;
		// Столько тепла корпус рассеивает за тик: 40 единиц плюс по 4 за
		// каждый блок конденсационной трубы внутри.
		long limit = 40L + (long) tubes * 4L;
		long dissipated = Math.min(available, limit);
		// Буфер только для интерфейса: сколько тепла прошло за последний тик.
		heatBuffer.setHeatStored(Math.min(dissipated, heatBuffer.getHeatCapacity()));
		return dissipated;
	}

	/** Legacy value retained for integrations; recipe conversion no longer uses it. */
	@Deprecated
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

	/** Конденсатор принимает отработанный пар и legacy steam. */
	public boolean canFill(ForgeDirection from, Fluid fluid) {
		return ThermalCycleRecipes.acceptsCondenserInput(fluid)
			|| fluid == NuclearCraft.steam || fluid == NuclearCraft.denseSteam
			|| fluid == FluidRegistry.getFluid("steam") || fluid == FluidRegistry.getFluid("denseSteam");
	}

	/** Отдать конденсат из выходного бака. */
	public FluidStack drain(ForgeDirection from, int maxDrain, boolean doDrain) {
		FluidStack drained = waterTank.drain(maxDrain, doDrain);
		if (doDrain && drained != null) markDirty();
		return drained;
	}

	public FluidStack drain(ForgeDirection from, FluidStack resource, boolean doDrain) {
		if (resource == null || resource.getFluid() == null || waterTank.getFluid() == null
				|| waterTank.getFluid().getFluid() != resource.getFluid()) return null;
		FluidStack drained = waterTank.drain(resource.amount, doDrain);
		if (doDrain && drained != null) markDirty();
		return drained;
	}

	public boolean canDrain(ForgeDirection from, Fluid fluid) {
		return waterTank.getFluid() != null
			&& (fluid == null || waterTank.getFluid().getFluid() == fluid);
	}
}
