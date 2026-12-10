package nc.tile.multiblock;

import nc.block.NCBlocks;
import nc.crafting.multiblock.DecayPoolRecipes;
import nc.multiblock.MultiblockCubeValidator;
import net.minecraft.block.Block;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * Мультиблок-пул распада (Decay Pool) из 2.19d.
 *
 * В апстриме это несколько блоков распада в одном корпусе: они складывают
 * выработку, а тепло уходит в охлаждающую жидкость. Порт сохраняет смысл:
 * ячейки в полости дают выработку, вход — материал, который «распадается» в
 * продукт по цепочке генератора распада.
 *
 * Отличие от одиночного генератора распада: пул обрабатывает пачку за раз
 * (по числу ячеек) и не требует отдельного блока топлива под собой. Тепло
 * не моделируется — в порте нет теплоносителя пула, но выработка считается
 * по числу ячеек, а не по времени.
 */
public class TileDecayPoolMultiblock extends TileMultiblockMachine implements ISidedInventory {

	public static final int CAPACITY = 800000;
	public static final int SLOT_INPUT = 0;
	public static final int SLOT_OUTPUT_0 = 1;
	/** Выработка за тик на одну ячейку. */
	public static final int GENERATION_PER_CELL = 120;
	/** Время «распада» одной пачки, тиков. */
	public static final int BASE_TIME = 100;

	private ItemStack[] slots = new ItemStack[2];
	public int cells;
	public int progress;
	public int processTime = BASE_TIME;
	/** Выработка за прошлый тик — для интерфейса. */
	public int generation;

	private MultiblockCubeValidator.Result structure;
	private boolean active;

	public TileDecayPoolMultiblock() {
		super(CAPACITY, 16000, 0);
	}

	@Override
	public void updateEntity() {
		if (worldObj == null) return;
		if (!worldObj.isRemote && worldTicks() % 40 == 0) scanStructure();
		super.updateEntity();
		if (!worldObj.isRemote && active != isWorking()) {
			active = isWorking();
			nc.block.multiblock.BlockDecayPoolMultiblockController.updateBlockState(active, worldObj, xCoord, yCoord, zCoord);
		}
	}

	private int worldTicks() {
		return (int) (worldObj.getTotalWorldTime() & 0x7FFFFFFF);
	}

	private boolean isWorking() {
		return isComplete() && cells > 0 && progress > 0;
	}

	private static Block[] casings() {
		return new Block[] {
			NCBlocks.decayPoolMultiblockFrame, NCBlocks.decayPoolMultiblockWall, NCBlocks.decayPoolMultiblockGlass, NCBlocks.decayPoolMultiblockPort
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
				return block == NCBlocks.decayPoolMultiblockControllerIdle
					|| block == NCBlocks.decayPoolMultiblockControllerActive;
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
					if (worldBlock(x, y, z, meta) == NCBlocks.decayPoolMultiblockCell) cells++;
				}
			}
		}
		if (cells > 64) cells = 64;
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

	/**
	 * Механика: пока идёт «распад», пул вырабатывает энергию; по окончании
	 * цикла вход превращается в продукт. Выработка есть и во время цикла, и
	 * между циклами её нет — иначе пул был бы вечным двигателем.
	 */
	@Override
	protected void tickMachine() {
		generation = 0;
		if (!isComplete() || cells <= 0) { progress = 0; return; }
		ItemStack input = slots[SLOT_INPUT];
		if (progress <= 0 && (input == null || !canStore(outputFor(input)))) { return; }
		// Энергия на операцию не тратится: пул сам является источником.
		progress++;
		generation = nc.util.MultiblockEnergy.roomFor(storage, cells * GENERATION_PER_CELL);
		storage.receiveEnergy(generation, false);
		if (progress >= processTime) {
			progress = 0;
			ItemStack output = outputFor(input);
			slots[SLOT_INPUT].stackSize--;
			if (slots[SLOT_INPUT].stackSize <= 0) slots[SLOT_INPUT] = null;
			if (output != null) store(output);
		}
	}

	private ItemStack outputFor(ItemStack input) {
		if (input == null) return null;
		ItemStack[] outputs = DecayPoolRecipes.instance().getOutput(input);
		if (outputs == null) return null;
		for (int i = 0; i < outputs.length; i++) {
			if (outputs[i] != null) return outputs[i];
		}
		return null;
	}

	private boolean canStore(ItemStack output) {
		if (output == null) return false;
		ItemStack existing = slots[SLOT_OUTPUT_0];
		if (existing == null) return true;
		return existing.isItemEqual(output) && existing.stackSize + output.stackSize <= existing.getMaxStackSize();
	}

	private void store(ItemStack output) {
		ItemStack existing = slots[SLOT_OUTPUT_0];
		if (existing == null) slots[SLOT_OUTPUT_0] = output.copy();
		else existing.stackSize += output.stackSize;
	}

	/** Пул энергию только отдаёт. */
	@Override
	public int receiveEnergy(ForgeDirection from, int maxReceive, boolean simulate) {
		return 0;
	}

	/** Пул не работает с жидкостями (теплоноситель не моделируется). */
	public boolean canFill(ForgeDirection from, net.minecraftforge.fluids.Fluid fluid) { return false; }

	/** Пул не работает с жидкостями (теплоноситель не моделируется). */
	public boolean canDrain(ForgeDirection from, net.minecraftforge.fluids.Fluid fluid) { return false; }

	// --- инвентарь ---------------------------------------------------------

	public int getSizeInventory() { return slots.length; }
	public ItemStack getStackInSlot(int index) { return index >= 0 && index < slots.length ? slots[index] : null; }

	public ItemStack decrStackSize(int index, int amount) {
		if (index < 0 || index >= slots.length || slots[index] == null) return null;
		ItemStack stack;
		if (slots[index].stackSize <= amount) {
			stack = slots[index];
			slots[index] = null;
		} else {
			stack = slots[index].splitStack(amount);
			if (slots[index].stackSize <= 0) slots[index] = null;
		}
		return stack;
	}

	public ItemStack getStackInSlotOnClosing(int index) {
		ItemStack stack = getStackInSlot(index);
		if (index >= 0 && index < slots.length) slots[index] = null;
		return stack;
	}

	public void setInventorySlotContents(int index, ItemStack stack) {
		if (index >= 0 && index < slots.length) slots[index] = stack;
	}

	public String getInventoryName() { return "container.decayPoolMultiblock"; }
	public boolean hasCustomInventoryName() { return false; }
	public int getInventoryStackLimit() { return 64; }

	public boolean isUseableByPlayer(net.minecraft.entity.player.EntityPlayer player) {
		return worldObj.getTileEntity(xCoord, yCoord, zCoord) == this
			&& player.getDistanceSq(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D) <= 64D;
	}

	public void openInventory() {}
	public void closeInventory() {}
	public boolean isItemValidForSlot(int index, ItemStack stack) { return index == SLOT_INPUT; }

	public int[] getAccessibleSlotsFromSide(int side) {
		int[] all = new int[slots.length];
		for (int i = 0; i < all.length; i++) all[i] = i;
		return all;
	}

	public boolean canInsertItem(int index, ItemStack stack, int side) { return index == SLOT_INPUT; }
	public boolean canExtractItem(int index, ItemStack stack, int side) { return index != SLOT_INPUT; }

	@Override
	public void readFromNBT(NBTTagCompound nbt) {
		super.readFromNBT(nbt);
		progress = nbt.getInteger("progress");
		cells = nbt.getInteger("cells");
		processTime = nbt.getInteger("processTime");
		if (processTime <= 0) processTime = BASE_TIME;
		slots = new ItemStack[2];
		net.minecraft.nbt.NBTTagList list = nbt.getTagList("Items", 10);
		for (int i = 0; i < list.tagCount(); i++) {
			NBTTagCompound tag = list.getCompoundTagAt(i);
			int slot = tag.getByte("Slot") & 255;
			if (slot < slots.length) slots[slot] = ItemStack.loadItemStackFromNBT(tag);
		}
	}

	@Override
	public void writeToNBT(NBTTagCompound nbt) {
		super.writeToNBT(nbt);
		nbt.setInteger("progress", progress);
		nbt.setInteger("cells", cells);
		nbt.setInteger("processTime", processTime);
		net.minecraft.nbt.NBTTagList list = new net.minecraft.nbt.NBTTagList();
		for (int i = 0; i < slots.length; i++) {
			if (slots[i] == null) continue;
			NBTTagCompound tag = new NBTTagCompound();
			tag.setByte("Slot", (byte) i);
			slots[i].writeToNBT(tag);
			list.appendTag(tag);
		}
		nbt.setTag("Items", list);
	}
}
