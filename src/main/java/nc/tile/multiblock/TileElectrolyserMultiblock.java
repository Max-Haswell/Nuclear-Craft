package nc.tile.multiblock;

import nc.NuclearCraft;
import nc.block.NCBlocks;
import nc.crafting.multiblock.ElectrolyserMultiblockRecipes;
import nc.multiblock.MultiblockCubeValidator;
import net.minecraft.block.Block;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;

/**
 * Мультиблок-электролизёр — машина из 2.19d.
 *
 * Отличается от обычного электролизёра не скоростью, а электродами:
 * внутри полости ставятся электроды из разных материалов, и чем их больше,
 * тем больше выход и тем «глубже» реакция. В апстриме электрод — часть
 * того же мультиблока, здесь — блок корпуса, поставленный в полость.
 *
 * Формула выхода взята из апстрима: базовый выход рецепта умножается на
 * (1 + электроды / 8), но не более чем вдвое — иначе большой корпус
 * обесценивал бы обычную машину.
 */
public class TileElectrolyserMultiblock extends TileMultiblockMachine implements ISidedInventory {

	public static final int CAPACITY = 1000000;
	public static final int TANK_CAPACITY = 32000;
	public static final int SLOT_INPUT = 0;
	public static final int SLOT_OUTPUT_0 = 1;
	public static final int SLOT_OUTPUT_1 = 2;
	public static final int SLOT_OUTPUT_2 = 3;
	public static final int SLOT_OUTPUT_3 = 4;

	private ItemStack[] slots = new ItemStack[5];
	public int electrodes;
	/** Диафрагмы в полости: их эффективность входит в скорость. */
	public int diaphragms;
	/** Катоды и аноды в полости: их эффективность перемножается в скорости. */
	public int cathodes;
	public int anodes;
	/** Множитель лучшей пары катод+анод, в процентах (для интерфейса). */
	public int electrodeEfficiencyPercent = 100;
	public int progress;
	public int processTime = 160;
	/** Сколько энергии уходит за тик работы. */
	public static final int ENERGY_PER_TICK = 120;

	private MultiblockCubeValidator.Result structure;
	private boolean active;

	public TileElectrolyserMultiblock() {
		super(CAPACITY, 4000, TANK_CAPACITY);
	}

	@Override
	public void updateEntity() {
		if (worldObj == null) return;
		if (!worldObj.isRemote && worldTicks() % 40 == 0) scanStructure();
		super.updateEntity();
		if (!worldObj.isRemote && active != isWorking()) {
			active = isWorking();
			nc.block.multiblock.BlockElectrolyserController.updateBlockState(active, worldObj, xCoord, yCoord, zCoord);
		}
	}

	private int worldTicks() {
		return (int) (worldObj.getTotalWorldTime() & 0x7FFFFFFF);
	}

	private static Block[] casings() {
		return new Block[] { NCBlocks.electrolyserFrame, NCBlocks.electrolyserWall, NCBlocks.electrolyserGlass, NCBlocks.electrolyserPort };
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
				return block == NCBlocks.electrolyserControllerIdle || block == NCBlocks.electrolyserControllerActive;
			}
			public int maxLength() { return 16; }
		});
		complete = structure.complete ? 1 : 0;
		problem = structure.complete ? "" : structure.problem;
		if (structure.complete) {
			x0 = structure.x0; y0 = structure.y0; z0 = structure.z0;
			x1 = structure.x1; y1 = structure.y1; z1 = structure.z1;
		}
		countElectrodes();
		recalculateTime();
	}

	private void countElectrodes() {
		electrodes = 0;
		diaphragms = 0;
		cathodes = 0;
		anodes = 0;
		if (complete != 1) return;
		int meta = getBlockMetadata();
		for (int x = 1; x <= x1 - 1; x++) {
			for (int y = y0 + 1; y <= y1 - 1; y++) {
				for (int z = z0 + 1; z <= z1 - 1; z++) {
					Block block = worldBlock(x, y, z, meta);
					if (block == NCBlocks.electrolyserElectrode) electrodes++;
					else if (block == NCBlocks.electrolyserCathode) cathodes++;
					else if (block == NCBlocks.electrolyserAnode) anodes++;
					else if (nc.util.MachineParts.diaphragmIndex(block) >= 0) diaphragms++;
				}
			}
		}
	}

	/**
	 * Электроды дают до удвоения выхода, диафрагма из 2.19d добавляет
	 * множитель эффективности (0,8 / 0,9 / 1,0): в апстриме без диафрагмы
	 * катоды и аноды оказываются в одной камере и электролиз не идёт.
	 */
	private void recalculateTime() {
		double speed = Math.min(2D, 1D + electrodes * 0.125D);
		speed *= nc.util.MachineParts.bestDiaphragmEfficiency(diaphragmCounts());
		// Катоды и аноды из 2.19d: их эффективности перемножаются, как
		// cathodeEfficiency * anodeEfficiency в ElectrolyzerLogic.
		double electrodesBonus = cathodeEfficiency() * anodeEfficiency();
		electrodeEfficiencyPercent = (int) Math.round(100D * electrodesBonus);
		speed *= electrodesBonus;
		processTime = (int) Math.max(40, Math.round(160D / speed));
	}

	/** Лучший катод полости (1,0, если катодов нет). */
	private double cathodeEfficiency() {
		int[] counts = new int[3];
		if (complete != 1) return 1D;
		int meta = getBlockMetadata();
		for (int x = 1; x <= x1 - 1; x++) {
			for (int y = y0 + 1; y <= y1 - 1; y++) {
				for (int z = z0 + 1; z <= z1 - 1; z++) {
					if (worldBlock(x, y, z, meta) == NCBlocks.electrolyserCathode) {
						counts[Math.min(2, Math.max(0, worldMeta(x, y, z, meta)))]++;
					}
				}
			}
		}
		return nc.util.MachineParts.bestCathodeEfficiency(counts);
	}

	/** Лучший анод полости (1,0, если анодов нет). */
	private double anodeEfficiency() {
		int[] counts = new int[3];
		if (complete != 1) return 1D;
		int meta = getBlockMetadata();
		for (int x = 1; x <= x1 - 1; x++) {
			for (int y = y0 + 1; y <= y1 - 1; y++) {
				for (int z = z0 + 1; z <= z1 - 1; z++) {
					if (worldBlock(x, y, z, meta) == NCBlocks.electrolyserAnode) {
						counts[Math.min(2, Math.max(0, worldMeta(x, y, z, meta)))]++;
					}
				}
			}
		}
		return nc.util.MachineParts.bestAnodeEfficiency(counts);
	}

	private int[] diaphragmCounts() {
		int[] counts = new int[3];
		if (complete != 1) return counts;
		int meta = getBlockMetadata();
		for (int x = 1; x <= x1 - 1; x++) {
			for (int y = y0 + 1; y <= y1 - 1; y++) {
				for (int z = z0 + 1; z <= z1 - 1; z++) {
					int index = nc.util.MachineParts.diaphragmIndex(worldBlock(x, y, z, meta));
					if (index >= 0) counts[index]++;
				}
			}
		}
		return counts;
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

	protected void tickMachine() {
		if (!isComplete()) { progress = 0; return; }
		ItemStack input = slots[SLOT_INPUT];
		if (input == null) { progress = 0; return; }
		ItemStack[] outputs = ElectrolyserMultiblockRecipes.instance().getOutput(input);
		if (!hasRecipe(outputs) || !canStore(outputs)) { progress = 0; return; }
		if (storage.extractEnergy(ENERGY_PER_TICK, true) < ENERGY_PER_TICK) { progress = 0; return; }
		storage.extractEnergy(ENERGY_PER_TICK, false);
		progress++;
		if (progress >= processTime) {
			progress = 0;
			slots[SLOT_INPUT].stackSize--;
			if (slots[SLOT_INPUT].stackSize <= 0) slots[SLOT_INPUT] = null;
			store(electrolyse(outputs));
		}
	}

	/**
	 * Выход с учётом электродов: каждый электрод добавляет восьмую часть
	 * базового выхода, потолок — двойной выход.
	 */
	private ItemStack[] electrolyse(ItemStack[] outputs) {
		double bonus = 1D + Math.min(1D, electrodes / 8D);
		ItemStack[] result = new ItemStack[outputs.length];
		for (int i = 0; i < outputs.length; i++) {
			if (outputs[i] == null) continue;
			result[i] = outputs[i].copy();
			result[i].stackSize = (int) Math.max(1, Math.floor(outputs[i].stackSize * bonus));
		}
		return result;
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
		for (int i = 0; i < outputs.length && i < 4; i++) {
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
		for (int i = 0; i < outputs.length && i < 4; i++) {
			if (outputs[i] == null) continue;
			ItemStack existing = slots[SLOT_OUTPUT_0 + i];
			if (existing == null) slots[SLOT_OUTPUT_0 + i] = outputs[i].copy();
			else existing.stackSize += outputs[i].stackSize;
		}
	}

	// --- жидкость: электролизёр только принимает воду -----------------------

	public boolean canFill(ForgeDirection from, Fluid fluid) {
		return fluid != null && fluid == FluidRegistry.WATER;
	}

	public boolean canDrain(ForgeDirection from, Fluid fluid) {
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
		slots[index] = null;
		return stack;
	}

	public void setInventorySlotContents(int index, ItemStack stack) {
		if (index >= 0 && index < slots.length) slots[index] = stack;
	}

	public String getInventoryName() { return "container.electrolyserMultiblock"; }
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
		electrodes = nbt.getInteger("electrodes");
		diaphragms = nbt.getInteger("diaphragms");
		cathodes = nbt.getInteger("cathodes");
		anodes = nbt.getInteger("anodes");
		processTime = nbt.getInteger("processTime");
		slots = new ItemStack[5];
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
		nbt.setInteger("electrodes", electrodes);
		nbt.setInteger("diaphragms", diaphragms);
		nbt.setInteger("cathodes", cathodes);
		nbt.setInteger("anodes", anodes);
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
