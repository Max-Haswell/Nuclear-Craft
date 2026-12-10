package nc.tile.multiblock;

import nc.block.NCBlocks;
import nc.crafting.multiblock.AssemblerMultiblockRecipes;
import nc.multiblock.MultiblockCubeValidator;
import net.minecraft.block.Block;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * Мультиблок-сборщик.
 *
 * Обычный сборщик порта делает один предмет за раз. Большая сборка нужна для
 * другого: внутри полости стоят «ядра» — блоки-ускорители, и каждое ядро
 * добавляет к выходу ещё один предмет за ту же операцию. Так один корпус
 * заменяет цепочку маленьких машин, а не просто ускоряет одну.
 *
 * Ядро ставится в полость; в стенке ядро не считается и корпус не образует —
 * стенка собирается только из рамы, стены и стекла. Время операции от ядер
 * не зависит: они дают количество, а не скорость, иначе большой корпус
 * обесценивал бы энергетические апгрейды машин.
 */
public class TileAssemblerMultiblock extends TileMultiblockMachine implements ISidedInventory {

	public static final int CAPACITY = 400000;
	public static final int TANK_CAPACITY = 0;
	public static final int SLOT_INPUT = 0;
	public static final int SLOT_OUTPUT_0 = 1;
	public static final int SLOT_OUTPUT_1 = 2;
	/** Сколько энергии уходит за тик работы. */
	public static final int ENERGY_PER_TICK = 100;
	/** Базовое время операции. */
	public static final int BASE_TIME = 120;
	/** Потолок прибавки к выходу: ядро даёт +1 предмет, но не больше чем 8. */
	public static final int MAX_CORE_OUTPUT = 8;

	private ItemStack[] slots = new ItemStack[3];
	/** Сколько ядер найдено в полости. */
	public int cores;
	public int progress;
	public int processTime = BASE_TIME;

	private MultiblockCubeValidator.Result structure;
	private boolean active;

	public TileAssemblerMultiblock() {
		super(CAPACITY, 2000, TANK_CAPACITY);
	}

	@Override
	public void updateEntity() {
		if (worldObj == null) return;
		if (!worldObj.isRemote && worldTicks() % 40 == 0) scanStructure();
		super.updateEntity();
		if (!worldObj.isRemote && active != isWorking()) {
			active = isWorking();
			nc.block.multiblock.BlockAssemblerMultiblockController.updateBlockState(active, worldObj, xCoord, yCoord, zCoord);
		}
	}

	private int worldTicks() {
		return (int) (worldObj.getTotalWorldTime() & 0x7FFFFFFF);
	}

	private static Block[] casings() {
		return new Block[] {
			NCBlocks.assemblerMultiblockFrame, NCBlocks.assemblerMultiblockWall, NCBlocks.assemblerMultiblockGlass, NCBlocks.assemblerMultiblockPort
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
				return block == NCBlocks.assemblerMultiblockControllerIdle
					|| block == NCBlocks.assemblerMultiblockControllerActive;
			}
			public int maxLength() { return 16; }
		});
		complete = structure.complete ? 1 : 0;
		problem = structure.complete ? "" : structure.problem;
		if (structure.complete) {
			x0 = structure.x0; y0 = structure.y0; z0 = structure.z0;
			x1 = structure.x1; y1 = structure.y1; z1 = structure.z1;
		}
		countCores();
	}

	private void countCores() {
		cores = 0;
		if (complete != 1) return;
		int meta = getBlockMetadata();
		for (int x = 1; x <= x1 - 1; x++) {
			for (int y = y0 + 1; y <= y1 - 1; y++) {
				for (int z = z0 + 1; z <= z1 - 1; z++) {
					if (worldBlock(x, y, z, meta) == NCBlocks.assemblerMultiblockCore) cores++;
				}
			}
		}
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

	public boolean isWorking() {
		return isComplete() && progress > 0;
	}

	/** Сколько экземпляров результата даёт операция при текущем числе ядер. */
	public int outputMultiplier() {
		return Math.max(1, Math.min(MAX_CORE_OUTPUT, 1 + cores));
	}

	protected void tickMachine() {
		if (!isComplete()) { progress = 0; return; }
		ItemStack input = slots[SLOT_INPUT];
		if (input == null) { progress = 0; return; }
		ItemStack[] outputs = scaledOutput(input);
		if (!hasRecipe(outputs) || !canStore(outputs)) { progress = 0; return; }
		if (storage.extractEnergy(ENERGY_PER_TICK, true) < ENERGY_PER_TICK) { progress = 0; return; }
		storage.extractEnergy(ENERGY_PER_TICK, false);
		progress++;
		if (progress >= processTime) {
			progress = 0;
			slots[SLOT_INPUT].stackSize--;
			if (slots[SLOT_INPUT].stackSize <= 0) slots[SLOT_INPUT] = null;
			store(outputs);
		}
	}

	/** Выход рецепта, умноженный на число ядер. */
	private ItemStack[] scaledOutput(ItemStack input) {
		ItemStack[] base = AssemblerMultiblockRecipes.instance().getOutput(input);
		if (base == null) return null;
		ItemStack[] scaled = new ItemStack[base.length];
		int multiplier = outputMultiplier();
		for (int i = 0; i < base.length; i++) {
			if (base[i] == null) continue;
			scaled[i] = base[i].copy();
			scaled[i].stackSize = Math.max(1, base[i].stackSize * multiplier);
		}
		return scaled;
	}

	private boolean hasRecipe(ItemStack[] outputs) {
		if (outputs == null) return false;
		for (int i = 0; i < outputs.length; i++) {
			if (outputs[i] != null) return true;
		}
		return false;
	}

	private boolean canStore(ItemStack[] outputs) {
		if (outputs == null) return false;
		for (int i = 0; i < outputs.length && i < 2; i++) {
			if (outputs[i] == null) continue;
			ItemStack existing = slots[SLOT_OUTPUT_0 + i];
			if (existing == null) continue;
			if (!existing.isItemEqual(outputs[i])) return false;
			if (existing.stackSize + outputs[i].stackSize > existing.getMaxStackSize()) return false;
		}
		return true;
	}

	private void store(ItemStack[] outputs) {
		if (outputs == null) return;
		for (int i = 0; i < outputs.length && i < 2; i++) {
			if (outputs[i] == null) continue;
			ItemStack existing = slots[SLOT_OUTPUT_0 + i];
			if (existing == null) slots[SLOT_OUTPUT_0 + i] = outputs[i].copy();
			else existing.stackSize += outputs[i].stackSize;
		}
	}

	/** Сборщик не работает с жидкостями. */
	public boolean canFill(ForgeDirection from, net.minecraftforge.fluids.Fluid fluid) {
		return false;
	}

	/** Сборщик не работает с жидкостями. */
	public boolean canDrain(ForgeDirection from, net.minecraftforge.fluids.Fluid fluid) {
		return false;
	}

	/**
	 * Машина-потребитель: база мультиблоков энергию только отдаёт, потому что
	 * реактор, турбина и конденсатор — генераторы. Дистиллеру, электролизёру
	 * и сборщику энергия нужна наоборот, поэтому приём включается здесь.
	 */
	@Override
	public int receiveEnergy(ForgeDirection from, int maxReceive, boolean simulate) {
		return storage.receiveEnergy(maxReceive, simulate);
	}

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

	public String getInventoryName() { return "container.assemblerMultiblock"; }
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
		cores = nbt.getInteger("cores");
		processTime = nbt.getInteger("processTime");
		if (processTime <= 0) processTime = BASE_TIME;
		slots = new ItemStack[3];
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
		nbt.setInteger("cores", cores);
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
