package nc.tile.multiblock;

import nc.block.NCBlocks;
import nc.multiblock.MultiblockCubeValidator;
import net.minecraft.block.Block;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * Мультиблок-батарея из 2.19d.
 *
 * По устройству это «шина»: ячейки в полости задают ёмкость, а сама батарея
 * только принимает и отдаёт энергию — без выработки и без расхода топлива.
 * От энергохранилища отличается тем, что работает как буфер большого тока:
 * отдача на порядок выше ёмкости, потому что заряжается она заранее.
 *
 * Отличие от апстрима одно: там батарея — отдельный мультиблок со своей
 * логикой и портами, здесь — тот же корпус, что у остальных машин, чтобы не
 * тащить в порт всю систему портов.
 */
public class TileBatteryMultiblock extends TileMultiblockMachine {

	/** Ёмкость на ячейку и отдача на ячейку: отдача выше ёмкости в 40 раз. */
	public static final int CAPACITY_PER_CELL = 500000;
	public static final int TRANSFER_PER_CELL = 20000;
	public static final int MAX_CELLS = 64;

	public int cells;
	/** Сколько энергии отдано за прошлый тик — для интерфейса. */
	public int output;

	private MultiblockCubeValidator.Result structure;
	private boolean active;

	public TileBatteryMultiblock() {
		super(CAPACITY_PER_CELL * MAX_CELLS, TRANSFER_PER_CELL * MAX_CELLS, 0);
	}

	@Override
	public void updateEntity() {
		if (worldObj == null) return;
		if (!worldObj.isRemote && worldTicks() % 40 == 0) scanStructure();
		super.updateEntity();
		if (!worldObj.isRemote && active != isComplete()) {
			active = isComplete();
			nc.block.multiblock.BlockBatteryMultiblockController.updateBlockState(active, worldObj, xCoord, yCoord, zCoord);
		}
	}

	private int worldTicks() {
		return (int) (worldObj.getTotalWorldTime() & 0x7FFFFFFF);
	}

	/** Батарея ничего не вырабатывает: только хранит. */
	@Override
	protected void tickMachine() {
		output = lastOutput;
		lastOutput = 0;
	}

	private int lastOutput;

	private static Block[] casings() {
		return new Block[] {
			NCBlocks.batteryMultiblockFrame, NCBlocks.batteryMultiblockWall, NCBlocks.batteryMultiblockGlass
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
				return block == NCBlocks.batteryMultiblockControllerIdle
					|| block == NCBlocks.batteryMultiblockControllerActive;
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
		applyCapacity();
	}

	private void countCells() {
		cells = 0;
		if (complete != 1) return;
		int meta = getBlockMetadata();
		for (int x = 1; x <= x1 - 1; x++) {
			for (int y = y0 + 1; y <= y1 - 1; y++) {
				for (int z = z0 + 1; z <= z1 - 1; z++) {
					if (worldBlock(x, y, z, meta) == NCBlocks.batteryMultiblockCell) cells++;
				}
			}
		}
		if (cells > MAX_CELLS) cells = MAX_CELLS;
	}

	private void applyCapacity() {
		int capacity = Math.max(0, cells) * CAPACITY_PER_CELL;
		if (storage.getMaxEnergyStored() == capacity) return;
		storage = nc.util.MultiblockEnergy.resize(storage, capacity, Math.max(0, cells) * TRANSFER_PER_CELL);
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

	public int comparatorStrength() {
		return nc.util.MultiblockEnergy.comparatorStrength(storage);
	}

	@Override
	public int extractEnergy(ForgeDirection from, int maxExtract, boolean simulate) {
		int extracted = storage.extractEnergy(maxExtract, simulate);
		if (!simulate) lastOutput += extracted;
		return extracted;
	}

	/** Батарея не работает с жидкостями. */
	public boolean canFill(ForgeDirection from, net.minecraftforge.fluids.Fluid fluid) { return false; }

	/** Батарея не работает с жидкостями. */
	public boolean canDrain(ForgeDirection from, net.minecraftforge.fluids.Fluid fluid) { return false; }

	@Override
	public void readFromNBT(NBTTagCompound nbt) {
		super.readFromNBT(nbt);
		cells = nbt.getInteger("cells");
		output = nbt.getInteger("output");
		applyCapacity();
	}

	@Override
	public void writeToNBT(NBTTagCompound nbt) {
		super.writeToNBT(nbt);
		nbt.setInteger("cells", cells);
		nbt.setInteger("output", output);
	}
}
