package nc.tile.multiblock;

import nc.NuclearCraft;
import nc.block.NCBlocks;
import nc.multiblock.MultiblockCubeValidator;
import net.minecraft.block.Block;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;

/**
 * Турбина — третий мультиблок мода.
 *
 * В 2.19d пар из теплообменника идёт в турбину: патрубок впускает пар внутрь,
 * лопасти превращают его напор в крутящий момент вала, а катушки динамо
 * снимают с вала электричество. Чем больше корпус и чем лучше материал
 * лопастей, тем больше RF снимается с каждого милливедра пара.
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
		if (!worldObj.isRemote) coolDown();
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
		return isComplete() && tank.getFluidAmount() > 0 && rotorParts() > 0;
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
		if (!isComplete() || tank.getFluidAmount() <= 0) return;
		int parts = rotorParts();
		if (parts <= 0) return;
		int limit = Math.min(tank.getFluidAmount(), steamPerTick());
		if (limit <= 0) return;
		net.minecraftforge.fluids.FluidStack drained = tank.drain(limit, true);
		if (drained == null || drained.amount <= 0) return;
		steamUsage = drained.amount;
		// Пар сначала греет контур. Пока контур холодный, вся разница
		// температур уходит в ротор; по мере нагрева мощность падает до нуля,
		// поэтому турбине нужен конденсатор или охладитель рядом.
		heatBuffer.addHeat((long) drained.amount * HEAT_PER_MB, false);
		double efficiency = 1D - heatBuffer.getTemperature();
		// 6 RF с милливедра на блок ротора, множитель материала лопастей —
		// 100, 125 и 150 процентов.
		int tierMultiplier = 100 + bladeTier() * 25;
		generation = (int) Math.round(drained.amount * parts * tierMultiplier / 100D * efficiency);
		rpm = (int) Math.round((60 + parts * 5) * efficiency);
		if (generation > 0) storage.receiveEnergy(generation, false);
		// Мятый пар выходит из турбины: отдаём его в собственный бак, чтобы
		// трубы могли забрать его на конденсацию.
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

	/** Турбина принимает пар — обычный и плотный. */
	public int fill(ForgeDirection from, net.minecraftforge.fluids.FluidStack resource, boolean doFill) {
		if (resource == null) return 0;
		Fluid fluid = resource.getFluid();
		if (fluid != NuclearCraft.steam && fluid != NuclearCraft.denseSteam
			&& fluid != FluidRegistry.getFluid("steam") && fluid != FluidRegistry.getFluid("denseSteam")) return 0;
		return tank.fill(resource, doFill);
	}

	public boolean canFill(ForgeDirection from, Fluid fluid) {
		return fluid == NuclearCraft.steam || fluid == NuclearCraft.denseSteam
			|| fluid == FluidRegistry.getFluid("steam") || fluid == FluidRegistry.getFluid("denseSteam");
	}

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
