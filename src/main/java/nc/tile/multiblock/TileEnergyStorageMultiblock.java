package nc.tile.multiblock;

import nc.block.NCBlocks;
import nc.multiblock.MultiblockCubeValidator;
import net.minecraft.block.Block;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * Мультиблок-энергохранилище.
 *
 * В апстриме несколько блоков-хранилищ объединяются в пул: ёмкость
 * складывается, а заряд распределяется между блоками поровну. Здесь то же
 * самое, но пулом служит корпус: каждая батарея внутри полости добавляет
 * свою ёмкость к общей, а заряд хранится одним числом на контроллере.
 *
 * Так проще и надёжнее, чем хранить заряд в каждом блоке: при поломке
 * корпуса ничего не «теряется» между тайлами, а интерфейс показывает одну
 * цифру.
 */
public class TileEnergyStorageMultiblock extends TileMultiblockMachine {

	/** Ёмкость и пропускная способность на одну батарею в полости. */
	public static final int CAPACITY_PER_CELL = 1000000;
	public static final int TRANSFER_PER_CELL = 8000;
	/** Потолок: 64 батареи в полости — 64 млн RF. */
	public static final int MAX_CELLS = 64;

	/** Сколько батарей найдено в полости. */
	public int cells;
	/** Заряд пула (хранится отдельно от базового storage: ёмкость меняется). */
	private int stored;

	private MultiblockCubeValidator.Result structure;
	private boolean active;

	public TileEnergyStorageMultiblock() {
		super(CAPACITY_PER_CELL * MAX_CELLS, TRANSFER_PER_CELL * MAX_CELLS, 0);
	}

	@Override
	public void updateEntity() {
		if (worldObj == null) return;
		if (!worldObj.isRemote && worldTicks() % 40 == 0) scanStructure();
		super.updateEntity();
		if (!worldObj.isRemote && active != isWorking()) {
			active = isWorking();
			nc.block.multiblock.BlockEnergyStorageMultiblockController.updateBlockState(active, worldObj, xCoord, yCoord, zCoord);
		}
	}

	private int worldTicks() {
		return (int) (worldObj.getTotalWorldTime() & 0x7FFFFFFF);
	}

	/** Хранилище всегда «работает», если корпус собран: у него нет цикла. */
	@Override
	protected void tickMachine() {
		if (!isComplete()) return;
		applyPool();
	}

	/** Ёмкость пула = число батарей; заряд переносим, чтобы он не терялся. */
	private void applyPool() {
		int capacity = Math.max(0, cells) * CAPACITY_PER_CELL;
		if (storage.getMaxEnergyStored() != capacity) {
			int keep = Math.min(stored, capacity);
			storage = new cofh.api.energy.EnergyStorage(capacity, Math.max(0, cells) * TRANSFER_PER_CELL);
			storage.setEnergyStored(keep);
			stored = keep;
		}
	}

	private boolean isWorking() {
		return isComplete();
	}

	private static Block[] casings() {
		return new Block[] {
			NCBlocks.storageMultiblockFrame, NCBlocks.storageMultiblockWall, NCBlocks.storageMultiblockGlass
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
				return block == NCBlocks.storageMultiblockControllerIdle
					|| block == NCBlocks.storageMultiblockControllerActive;
			}
			public int maxLength() { return 16; }
		});
		complete = structure.complete ? 1 : 0;
		problem = structure.complete ? "" : structure.problem;
		if (structure.complete) {
			x0 = structure.x0; y0 = structure.y0; z0 = structure.z0;
			x1 = structure.x1; y1 = structure.y1; z1 = structure.z1;
		}
		countCells();
	}

	private void countCells() {
		cells = 0;
		if (complete != 1) return;
		int meta = getBlockMetadata();
		for (int x = 1; x <= x1 - 1; x++) {
			for (int y = y0 + 1; y <= y1 - 1; y++) {
				for (int z = z0 + 1; z <= z1 - 1; z++) {
					if (worldBlock(x, y, z, meta) == NCBlocks.storageMultiblockCell) cells++;
				}
			}
		}
		if (cells > MAX_CELLS) cells = MAX_CELLS;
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

	// --- энергия: хранилище принимает и отдаёт, в отличие от генераторов ---

	@Override
	public int receiveEnergy(ForgeDirection from, int maxReceive, boolean simulate) {
		int accepted = storage.receiveEnergy(maxReceive, simulate);
		if (!simulate) stored = storage.getEnergyStored();
		return accepted;
	}

	@Override
	public int extractEnergy(ForgeDirection from, int maxExtract, boolean simulate) {
		int extracted = storage.extractEnergy(maxExtract, simulate);
		if (!simulate) stored = storage.getEnergyStored();
		return extracted;
	}

	/** Хранилище не «толкает» энергию само: иначе оно бы разряжалось вхолостую. */
	@Override
	protected void pushEnergy() {}

	/** Хранилище не работает с жидкостями. */
	public boolean canFill(ForgeDirection from, net.minecraftforge.fluids.Fluid fluid) { return false; }

	/** Хранилище не работает с жидкостями. */
	public boolean canDrain(ForgeDirection from, net.minecraftforge.fluids.Fluid fluid) { return false; }

	@Override
	public void readFromNBT(NBTTagCompound nbt) {
		super.readFromNBT(nbt);
		cells = nbt.getInteger("cells");
		stored = nbt.getInteger("stored");
		applyPool();
		if (stored > 0) storage.setEnergyStored(Math.min(stored, storage.getMaxEnergyStored()));
	}

	@Override
	public void writeToNBT(NBTTagCompound nbt) {
		super.writeToNBT(nbt);
		nbt.setInteger("cells", cells);
		nbt.setInteger("stored", storage.getEnergyStored());
	}
}
