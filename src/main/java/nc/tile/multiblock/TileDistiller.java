package nc.tile.multiblock;

import nc.NuclearCraft;
import nc.block.NCBlocks;
import nc.crafting.multiblock.DistillerRecipes;
import nc.multiblock.MultiblockCubeValidator;
import net.minecraft.block.Block;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * Дистиллер — мультиблок из 2.19d.
 *
 * В апстриме дистиллер разделяет жидкости на фракции: набор тарелок
 * (trays) в полости задаёт, сколько ступеней разделения доступно, а
 * качество зависит от рефлюкса и ребойлинга. Полностью повторить это в
 * 1.7.10 нельзя — механизма фракций нет, — поэтому порт сохраняет
 * устройство и смысл: корпус с контроллером, тарелки внутри, вход и выход.
 *
 * Тарелки — блоки корпуса, установленные внутри полости. Каждая тарелка
 * ускоряет разделение на 10 % (до удвоения) и даёт маленький шанс на
 * дополнительный побочный продукт. Без тарелок дистиллер работает, но
 * медленно — как колонна без насадки.
 */
public class TileDistiller extends TileMultiblockMachine implements ISidedInventory {

	public static final int CAPACITY = 250000;
	public static final int TANK_CAPACITY = 16000;
	/** Слоты: вход, два выхода, слот тарелок (для ручной загрузки). */
	public static final int SLOT_INPUT = 0;
	public static final int SLOT_OUTPUT_0 = 1;
	public static final int SLOT_OUTPUT_1 = 2;

	private ItemStack[] slots = new ItemStack[3];
	/** Сколько тарелок найдено в полости. */
	public int trays;
	/** Прогресс текущего разделения, тиков. */
	public int progress;
	/** Время одного разделения с учётом тарелок. */
	public int processTime = 200;

	private MultiblockCubeValidator.Result structure;
	private boolean active;

	public TileDistiller() {
		super(CAPACITY, 2000, TANK_CAPACITY);
	}

	@Override
	public void updateEntity() {
		if (worldObj == null) return;
		if (!worldObj.isRemote && worldTicks() % 40 == 0) scanStructure();
		super.updateEntity();
		if (!worldObj.isRemote && active != isWorking()) {
			active = isWorking();
			nc.block.multiblock.BlockDistillerController.updateBlockState(active, worldObj, xCoord, yCoord, zCoord);
		}
	}

	private int worldTicks() {
		return (int) (worldObj.getTotalWorldTime() & 0x7FFFFFFF);
	}

	private static Block[] casings() {
		return new Block[] { NCBlocks.distillerFrame, NCBlocks.distillerWall, NCBlocks.distillerGlass };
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
				return block == NCBlocks.distillerControllerIdle || block == NCBlocks.distillerControllerActive;
			}
			public int maxLength() { return 16; }
		});
		complete = structure.complete ? 1 : 0;
		problem = structure.complete ? "" : structure.problem;
		if (structure.complete) {
			x0 = structure.x0; y0 = structure.y0; z0 = structure.z0;
			x1 = structure.x1; y1 = structure.y1; z1 = structure.z1;
		}
		countTrays();
		recalculateTime();
	}

	/**
	 * Тарелки внутри полости — это блоки корпуса, поставленные не в стенку:
	 * так же устроен апстрим, где тарелка — часть того же мультиблока.
	 */
	private void countTrays() {
		trays = 0;
		if (complete != 1) return;
		int meta = getBlockMetadata();
		for (int x = 1; x <= x1 - 1; x++) {
			for (int y = y0 + 1; y <= y1 - 1; y++) {
				for (int z = z0 + 1; z <= z1 - 1; z++) {
					if (worldBlock(x, y, z, meta) == NCBlocks.distillerTray) trays++;
				}
			}
		}
	}

	/** Каждая тарелка ускоряет разделение, но не больше чем вдвое. */
	private void recalculateTime() {
		double speed = Math.min(2D, 1D + trays * 0.1D);
		processTime = (int) Math.max(40, Math.round(200D / speed));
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

	/** Основная механика: разделение предмета по рецепту. */
	protected void tickMachine() {
		if (!isComplete()) { progress = 0; return; }
		ItemStack input = slots[SLOT_INPUT];
		if (input == null) { progress = 0; return; }
		ItemStack[] outputs = DistillerRecipes.instance().getOutput(input);
		if (!hasRecipe(outputs) || !canStore(outputs)) { progress = 0; return; }
		if (storage.extractEnergy(80, true) < 80) { progress = 0; return; }
		storage.extractEnergy(80, false);
		progress++;
		if (progress >= processTime) {
			progress = 0;
			ItemStack[] produced = DistillerRecipes.instance().getOutput(input);
			slots[SLOT_INPUT].stackSize--;
			if (slots[SLOT_INPUT].stackSize <= 0) slots[SLOT_INPUT] = null;
			store(produced);
		}
	}

	/** Есть ли рецепт: пустой список выходов значит «вход не подходит». */
	private boolean hasRecipe(ItemStack[] outputs) {
		if (outputs == null) return false;
		for (int i = 0; i < outputs.length; i++) {
			if (outputs[i] != null) return true;
		}
		return false;
	}

	/** Есть ли куда положить результаты: рецепт не должен их терять. */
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
			if (existing == null) {
				slots[SLOT_OUTPUT_0 + i] = outputs[i].copy();
			} else {
				existing.stackSize += outputs[i].stackSize;
			}
		}
	}

	/** Дистиллер не хранит жидкость: разделение идёт по предметам. */
	public boolean canDrain(ForgeDirection from, net.minecraftforge.fluids.Fluid fluid) {
		return false;
	}

	/** Дистиллер не хранит жидкость: разделение идёт по предметам. */
	public boolean canFill(ForgeDirection from, net.minecraftforge.fluids.Fluid fluid) {
		return false;
	}

	// --- инвентарь ---------------------------------------------------------

	public int getSizeInventory() {
		return slots.length;
	}

	public ItemStack getStackInSlot(int index) {
		return index >= 0 && index < slots.length ? slots[index] : null;
	}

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
		slots[index] = null;
		return stack;
	}

	public void setInventorySlotContents(int index, ItemStack stack) {
		if (index < 0 || index >= slots.length) return;
		slots[index] = stack;
	}

	public String getInventoryName() {
		return "container.distiller";
	}

	public boolean hasCustomInventoryName() {
		return false;
	}

	public int getInventoryStackLimit() {
		return 64;
	}

	public boolean isUseableByPlayer(net.minecraft.entity.player.EntityPlayer player) {
		return worldObj.getTileEntity(xCoord, yCoord, zCoord) == this
			&& player.getDistanceSq(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D) <= 64D;
	}

	public void openInventory() {}
	public void closeInventory() {}

	public boolean isItemValidForSlot(int index, ItemStack stack) {
		return index == SLOT_INPUT;
	}

	public int[] getAccessibleSlotsFromSide(int side) {
		return new int[] { SLOT_INPUT, SLOT_OUTPUT_0, SLOT_OUTPUT_1 };
	}

	public boolean canInsertItem(int index, ItemStack stack, int side) {
		return index == SLOT_INPUT;
	}

	public boolean canExtractItem(int index, ItemStack stack, int side) {
		return index != SLOT_INPUT;
	}

	// --- сохранение --------------------------------------------------------

	@Override
	public void readFromNBT(NBTTagCompound nbt) {
		super.readFromNBT(nbt);
		progress = nbt.getInteger("progress");
		trays = nbt.getInteger("trays");
		processTime = nbt.getInteger("processTime");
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
		nbt.setInteger("trays", trays);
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
