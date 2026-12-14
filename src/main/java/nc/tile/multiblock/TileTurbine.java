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
 * Турбина — третий мультиблок мода.
 *
 * Турбина расширяет паровые и горячие газовые теплоносители по каталогу
 * {@link ThermalCycleRecipes}; продукт расширения хранится отдельно и
 * передаётся соседним `IFluidHandler`. Лопасти превращают поток в крутящий
 * момент, а катушки динамо снимают с вала электричество. Чем больше корпус
 * и лучше материал лопастей, тем больше RF получается из потока.
 *
 * Упрощения порта, не меняющие смысла:
 *  - лопасти и катушки — обычные блоки полости; их количество внутри
 *    корпуса напрямую умножает выработку;
 *  - вал ротора обязателен: без него турбина не вращается;
 *  - структура проверяется общим обходом куба
 *    ({@link MultiblockCubeValidator}), как у теплообменника.
 */
public class TileTurbine extends TileMultiblockMachine {

	/** Буфер энергии турбины. */
	public static final int CAPACITY = 5000000;
	public static final int TANK_CAPACITY = 64000;
	/** Ёмкость теплового контура турбины. */
	public static final long HEAT_CAPACITY = 1200000L;
	/** Сколько тепла даёт милливедр пара. */
	public static final long HEAT_PER_MB = 3L;

	/** Сколько пара проходит в тик, mB. */
	public int steamUsage;
	/** Выработка прошлого тика, RF. */
	public int generation;
	/** Скорость вращения, об/мин — только для интерфейса. */
	public int rpm;
	/** Exhaust steam/gas produced by the turbine; never mixed with its input. */
	public final FluidTank exhaustTank = new FluidTank(TANK_CAPACITY);

	private MultiblockCubeValidator.Result structure;
	private boolean active;

	public TileTurbine() {
		super(CAPACITY, 20000, TANK_CAPACITY, HEAT_CAPACITY);
	}

	public void updateEntity() {
		if (worldObj == null) return;
		if (!worldObj.isRemote && worldTicks() % 40 == 0) {
			scanStructure();
		}
		super.updateEntity();
		if (!worldObj.isRemote) {
			coolDown();
			pushExhaust();
		}
		if (!worldObj.isRemote && active != isWorking()) {
			active = isWorking();
			nc.block.multiblock.BlockTurbineMulti.updateBlockState(active, worldObj, xCoord, yCoord, zCoord);
		}
	}

	private int worldTicks() {
		return (int) (worldObj.getTotalWorldTime() & 0x7FFFFFFF);
	}

	/** Корпус турбины: рама, стена, стекло и патрубки. */
	private static Block[] casings() {
		return new Block[] {
			NCBlocks.turbineFrame, NCBlocks.turbineWall, NCBlocks.turbineGlass,
			NCBlocks.turbineInlet, NCBlocks.turbineOutlet, NCBlocks.turbineCoilConnector
		};
	}

	public boolean isWorking() {
		if (!isComplete() || rotorParts() <= 0) return false;
		FluidProcessRecipe recipe = ThermalCycleRecipes.findTurbineRecipe(tank.getFluid());
		if (recipe == null) return false;
		FluidStack[] inputs = recipe.inputs();
		FluidStack[] outputs = recipe.outputs();
		if (inputs.length == 0 || outputs.length == 0 || inputs[0] == null || outputs[0] == null) return false;
		if (tank.getFluidAmount() < inputs[0].amount) return false;
		return exhaustTank.fill(new FluidStack(outputs[0].getFluid(), outputs[0].amount), false) >= outputs[0].amount;
	}

	/** Полная проверка структуры. */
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
				return block == NCBlocks.turbineIdle || block == NCBlocks.turbineActive;
			}
			public int maxLength() { return 32; }
		});
		complete = structure.complete ? 1 : 0;
		problem = structure.complete ? "" : structure.problem;
		if (structure.complete) {
			x0 = structure.x0; y0 = structure.y0; z0 = structure.z0;
			x1 = structure.x1; y1 = structure.y1; z1 = structure.z1;
		}
	}

	/** Мировые координаты по локальным с учётом поворота контроллера. */
	private Block worldBlock(int x, int y, int z, int meta) {
		int wx = worldX(x, z, meta), wz = worldZ(x, z, meta);
		return worldObj.getBlock(wx, yCoord + y, wz);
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

	/** Сколько блоков лопастей и катушек стоит в полости. */
	public int rotorParts() {
		if (complete != 1) return 0;
		int meta = getBlockMetadata();
		int count = 0;
		for (int x = 1; x <= x1 - 1; x++) {
			for (int y = y0 + 1; y <= y1 - 1; y++) {
				for (int z = z0 + 1; z <= z1 - 1; z++) {
					Block block = worldBlock(x, y, z, meta);
					if (block == NCBlocks.turbineRotorBlades || block == NCBlocks.turbineDynamoCoil
						|| block == NCBlocks.turbineRotorStator) count++;
				}
			}
		}
		return count;
	}

	/** Лучший материал лопастей в полости: 0 — сталь, 1 — экстрим, 2 — SiC-SiC. */
	public int bladeTier() {
		if (complete != 1) return 0;
		int meta = getBlockMetadata();
		int best = 0;
		for (int x = 1; x <= x1 - 1; x++) {
			for (int y = y0 + 1; y <= y1 - 1; y++) {
				for (int z = z0 + 1; z <= z1 - 1; z++) {
					if (worldBlock(x, y, z, meta) == NCBlocks.turbineRotorBlades) {
						best = Math.max(best, worldMeta(x, y, z, meta));
					}
				}
			}
		}
		return best;
	}

	/** Расход пара: 50 mB на блок полости, но не меньше 50. */
	public int steamPerTick() {
		return Math.max(50, interiorVolume() * 50);
	}

	protected void tickMachine() {
		generation = 0;
		steamUsage = 0;
		rpm = 0;
		if (!isComplete()) return;
		int parts = rotorParts();
		if (parts <= 0) return;
		FluidProcessRecipe recipe = ThermalCycleRecipes.findTurbineRecipe(tank.getFluid());
		if (recipe == null) return;
		FluidStack[] inputs = recipe.inputs();
		FluidStack[] outputs = recipe.outputs();
		if (inputs.length == 0 || outputs.length == 0 || inputs[0] == null || outputs[0] == null) return;

		int inputPerBatch = inputs[0].amount;
		int outputPerBatch = outputs[0].amount;
		int operations = Math.min(tank.getFluidAmount(), steamPerTick()) / inputPerBatch;
		if (operations <= 0) return;
		int accepted = exhaustTank.fill(new FluidStack(outputs[0].getFluid(), operations * outputPerBatch), false);
		operations = Math.min(operations, accepted / outputPerBatch);
		if (operations <= 0) return;

		FluidStack drained = tank.drain(operations * inputPerBatch, true);
		if (drained == null || drained.amount < inputPerBatch) return;
		int completedBatches = drained.amount / inputPerBatch;
		int exhaustAmount = completedBatches * outputPerBatch;
		if (exhaustAmount <= 0 || exhaustTank.fill(new FluidStack(outputs[0].getFluid(), exhaustAmount), true) <= 0) return;
		steamUsage = drained.amount;
		// Вращение и мощность сохраняют локальную модель ротора; продукты
		// расширения теперь следуют точным upstream-отношениям по mB.
		heatBuffer.addHeat((long) drained.amount * HEAT_PER_MB, false);
		double efficiency = 1D - heatBuffer.getTemperature();
		int tierMultiplier = 100 + bladeTier() * 25;
		long generated = Math.max(0L, Math.round(drained.amount * (double) parts * tierMultiplier / 100D * efficiency));
		generation = (int) Math.min((long) Integer.MAX_VALUE, generated);
		rpm = (int) Math.max(0L, Math.round((60 + parts * 5) * efficiency));
		if (generation > 0) storage.receiveEnergy(generation, false);
	}

	/** Тепло контура в процентах от ёмкости — для интерфейса. */
	public int heatPercent() {
		return (int) Math.round(heatBuffer.getTemperature() * 100D);
	}

	/**
	 * Остывание контура.
	 *
	 * Турбина отдаёт остаточное тепло конденсатору, если тот стоит вплотную:
	 * иначе контур нагрелся бы до предела и ротор встал. Без конденсатора
	 * тепло уходит в воздух, но в двадцать раз медленнее.
	 */
	protected void coolDown() {
		long stored = heatBuffer.getHeatStored();
		if (stored <= 0) return;
		long taken = 0;
		for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
			net.minecraft.tileentity.TileEntity tile = worldObj.getTileEntity(
				xCoord + side.offsetX, yCoord + side.offsetY, zCoord + side.offsetZ);
			if (tile instanceof nc.tile.multiblock.TileCondenser) {
				taken += ((nc.tile.multiblock.TileCondenser) tile).acceptHeat(stored - taken);
			} else if (tile instanceof nc.tile.other.TileActiveCooler) {
				taken += ((nc.tile.other.TileActiveCooler) tile).coolHeat(stored - taken);
			}
			if (taken >= stored) break;
		}
		heatBuffer.removeHeat(taken, false);
		heatBuffer.removeHeat(Math.max(1L, heatBuffer.getHeatStored() / 4000L), false);
	}

	/** Push exhaust steam/gas to an adjacent condenser, exchanger or pipe. */
	private void pushExhaust() {
		if (exhaustTank.getFluidAmount() <= 0) return;
		for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
			if (exhaustTank.getFluidAmount() <= 0) return;
			net.minecraft.tileentity.TileEntity tile = worldObj.getTileEntity(
				xCoord + side.offsetX, yCoord + side.offsetY, zCoord + side.offsetZ);
			if (!(tile instanceof net.minecraftforge.fluids.IFluidHandler)) continue;
			net.minecraftforge.fluids.IFluidHandler handler = (net.minecraftforge.fluids.IFluidHandler) tile;
			FluidStack offer = exhaustTank.drain(exhaustTank.getFluidAmount(), false);
			if (offer == null) return;
			int accepted = handler.fill(side.getOpposite(), offer, true);
			if (accepted > 0) exhaustTank.drain(accepted, true);
		}
	}

	/** The turbine accepts only fluids with a registered expansion recipe. */
	public int fill(ForgeDirection from, FluidStack resource, boolean doFill) {
		if (resource == null || !canFill(from, resource.getFluid())) return 0;
		return tank.fill(resource, doFill);
	}

	public boolean canFill(ForgeDirection from, Fluid fluid) {
		return ThermalCycleRecipes.acceptsTurbineInput(fluid)
			|| fluid == NuclearCraft.steam || fluid == NuclearCraft.denseSteam
			|| fluid == FluidRegistry.getFluid("steam") || fluid == FluidRegistry.getFluid("denseSteam");
	}

	public FluidStack drain(ForgeDirection from, int maxDrain, boolean doDrain) {
		FluidStack drained = exhaustTank.drain(maxDrain, doDrain);
		if (doDrain && drained != null) markDirty();
		return drained;
	}

	public FluidStack drain(ForgeDirection from, FluidStack resource, boolean doDrain) {
		if (resource == null || resource.getFluid() == null || exhaustTank.getFluid() == null
				|| exhaustTank.getFluid().getFluid() != resource.getFluid()) return null;
		FluidStack drained = exhaustTank.drain(resource.amount, doDrain);
		if (doDrain && drained != null) markDirty();
		return drained;
	}

	public boolean canDrain(ForgeDirection from, Fluid fluid) {
		return exhaustTank.getFluid() != null
			&& (fluid == null || exhaustTank.getFluid().getFluid() == fluid);
	}

	public FluidTankInfo[] getTankInfo(ForgeDirection from) {
		return new FluidTankInfo[] {tank.getInfo(), exhaustTank.getInfo()};
	}

	public void readFromNBT(net.minecraft.nbt.NBTTagCompound nbt) {
		super.readFromNBT(nbt);
		exhaustTank.readFromNBT(nbt.getCompoundTag("exhaustTank"));
	}

	public void writeToNBT(net.minecraft.nbt.NBTTagCompound nbt) {
		super.writeToNBT(nbt);
		net.minecraft.nbt.NBTTagCompound exhaust = new net.minecraft.nbt.NBTTagCompound();
		exhaustTank.writeToNBT(exhaust);
		nbt.setTag("exhaustTank", exhaust);
	}
}
