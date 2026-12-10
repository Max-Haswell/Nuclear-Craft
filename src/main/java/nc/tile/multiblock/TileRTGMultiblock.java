package nc.tile.multiblock;

import nc.NuclearCraft;
import nc.block.NCBlocks;
import nc.multiblock.MultiblockCubeValidator;
import net.minecraft.block.Block;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * Мультиблок РИТЭГ (RTG) из 2.19d.
 *
 * В апстриме это не одна батарея, а «пул»: несколько радиоизотопных
 * генераторов в одном корпусе складывают выработку, а энергия хранится
 * общим буфером. Порт повторяет эту схему буквально — блоки RTG внутри
 * полости дают выработку, корпус-контроллер держит общий заряд.
 *
 * Отличие от энергохранилища: пул не принимает энергию снаружи, а только
 * отдаёт; и выработка есть только пока в полости стоят RTG. Пустой корпус —
 * просто большой бак без источника.
 */
public class TileRTGMultiblock extends TileMultiblockMachine {

	/** Ёмкость буфера и выработка на один RTG в полости. */
	public static final int CAPACITY_PER_RTG = 200000;
	public static final int GENERATION_PER_RTG = 40;
	public static final int MAX_RTGS = 64;

	/** Сколько RTG найдено в полости. */
	public int rtgs;
	/** Сколько энергии выдано за последний тик — для интерфейса. */
	public int generation;

	private MultiblockCubeValidator.Result structure;
	private boolean active;

	public TileRTGMultiblock() {
		super(CAPACITY_PER_RTG * MAX_RTGS, GENERATION_PER_RTG * MAX_RTGS, 0);
	}

	@Override
	public void updateEntity() {
		if (worldObj == null) return;
		if (!worldObj.isRemote && worldTicks() % 40 == 0) scanStructure();
		super.updateEntity();
		if (!worldObj.isRemote && active != isWorking()) {
			active = isWorking();
			nc.block.multiblock.BlockRTGMultiblockController.updateBlockState(active, worldObj, xCoord, yCoord, zCoord);
		}
	}

	private int worldTicks() {
		return (int) (worldObj.getTotalWorldTime() & 0x7FFFFFFF);
	}

	@Override
	protected void tickMachine() {
		if (!isComplete() || rtgs <= 0) { generation = 0; return; }
		// Выработка ограничена свободным местом буфера: иначе «переполнение»
		// съедало бы топливо впустую.
		generation = nc.util.MultiblockEnergy.roomFor(storage, rtgs * GENERATION_PER_RTG);
		storage.receiveEnergy(generation, false);
	}

	private boolean isWorking() {
		return isComplete() && rtgs > 0;
	}

	private static Block[] casings() {
		return new Block[] {
			NCBlocks.rtgMultiblockFrame, NCBlocks.rtgMultiblockWall, NCBlocks.rtgMultiblockGlass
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
				return block == NCBlocks.rtgMultiblockControllerIdle
					|| block == NCBlocks.rtgMultiblockControllerActive;
			}
			public int maxLength() { return 16; }
		});
		complete = structure.complete ? 1 : 0;
		problem = structure.complete ? "" : structure.problem;
		if (structure.complete) {
			x0 = structure.x0; y0 = structure.y0; z0 = structure.z0;
			x1 = structure.x1; y1 = structure.y1; z1 = structure.z1;
		}
		countRtgs();
		applyCapacity();
	}

	private void countRtgs() {
		rtgs = 0;
		if (complete != 1) return;
		int meta = getBlockMetadata();
		for (int x = 1; x <= x1 - 1; x++) {
			for (int y = y0 + 1; y <= y1 - 1; y++) {
				for (int z = z0 + 1; z <= z1 - 1; z++) {
					Block block = worldBlock(x, y, z, meta);
					// Внутри полости годится и мультиблочный блок RTG, и
					// обычная RTG-батарея мода — вторую удобнее переносить.
					if (block == NCBlocks.rtgMultiblockRtgs || block == NCBlocks.RTG) rtgs++;
				}
			}
		}
		if (rtgs > MAX_RTGS) rtgs = MAX_RTGS;
	}

	/** Ёмкость пула растёт с числом RTG; заряд переносим, чтобы не терялся. */
	private void applyCapacity() {
		int capacity = Math.max(0, rtgs) * CAPACITY_PER_RTG;
		if (storage.getMaxEnergyStored() == capacity) return;
		storage = nc.util.MultiblockEnergy.resize(storage, capacity, Math.max(0, rtgs) * GENERATION_PER_RTG);
	}

	private Block worldBlock(int x, int y, int z, int meta) {
		return worldObj.getBlock(worldX(x, z, meta), yCoord + y, worldZ(x, z, meta));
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

	/** Сила сигнала компаратора: 0..15 по доле заряда. */
	public int comparatorStrength() {
		return nc.util.MultiblockEnergy.comparatorStrength(storage);
	}

	/** РИТЭГ энергию только отдаёт: снаружи её не заливают. */
	@Override
	public int receiveEnergy(ForgeDirection from, int maxReceive, boolean simulate) {
		return 0;
	}

	/** РИТЭГ не работает с жидкостями. */
	public boolean canFill(ForgeDirection from, net.minecraftforge.fluids.Fluid fluid) { return false; }

	/** РИТЭГ не работает с жидкостями. */
	public boolean canDrain(ForgeDirection from, net.minecraftforge.fluids.Fluid fluid) { return false; }

	@Override
	public void readFromNBT(NBTTagCompound nbt) {
		super.readFromNBT(nbt);
		rtgs = nbt.getInteger("rtgs");
		generation = nbt.getInteger("generation");
		applyCapacity();
	}

	@Override
	public void writeToNBT(NBTTagCompound nbt) {
		super.writeToNBT(nbt);
		nbt.setInteger("rtgs", rtgs);
		nbt.setInteger("generation", generation);
	}
}
