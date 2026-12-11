package nc.tile.multiblock;

import nc.NuclearCraft;
import nc.block.NCBlocks;
import nc.crafting.multiblock.InfiltratorRecipes;
import nc.multiblock.MultiblockCubeValidator;
import net.minecraft.block.Block;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidTank;

/**
 * Мультиблок-инфильтратор из 2.19d.
 *
 * В апстриме инфильтратор («пропитка») — большая машина, которая вдавливает
 * полимер в волокно под давлением: в полости стоят камеры давления, рядом с
 * ними — нагреватели, а давление создаёт газ из отдельного бака. Чем больше
 * камер и нагревателей и чем полнее бак, тем быстрее идёт операция.
 *
 * Порт сохраняет эти три множителя:
 *  - камеры давления (до удвоения скорости, +10 % на камеру);
 *  - нагреватели: каждый соседний с камерой даёт +5 % (не больше +50 %);
 *  - давление: без газа машина стоит, полный бак даёт полную скорость.
 *
 * Рецепты предметные, как у остальных машин порта: волокно + связующее →
 * композит. Жидкость (азот) не расходуется — она переносчик давления, как
 * сероводород у дистиллера.
 */
public class TileInfiltratorMultiblock extends TileMultiblockMachine implements ISidedInventory {

	public static final int CAPACITY = 500000;
	public static final int TANK_CAPACITY = 16000;
	public static final int SLOT_INPUT_0 = 0;
	public static final int SLOT_INPUT_1 = 1;
	public static final int SLOT_OUTPUT_0 = 2;
	public static final int SLOT_OUTPUT_1 = 3;

	private ItemStack[] slots = new ItemStack[4];
	/** Сколько камер давления найдено в полости. */
	public int chambers;
	/** Сколько нагревателей стоит вплотную к камерам. */
	public int heatingUnits;
	/** Доля заполнения бака давления, 0..100 (для интерфейса). */
	public int pressurePercent;
	/** Эффективность газа, который сейчас в баке (x100 для интерфейса и сети). */
	public int pressureEfficiencyPercent = 100;
	public int progress;
	public int processTime = 1600;

	/** Бак давления: газ не расходуется, но без него машина не работает. */
	public FluidTank pressureTank = new FluidTank(TANK_CAPACITY);

	private MultiblockCubeValidator.Result structure;
	private boolean active;

	public TileInfiltratorMultiblock() {
		super(CAPACITY, 4000, TANK_CAPACITY);
	}

	@Override
	public void updateEntity() {
		if (worldObj == null) return;
		if (!worldObj.isRemote && worldTicks() % 40 == 0) scanStructure();
		super.updateEntity();
		if (!worldObj.isRemote && active != isWorking()) {
			active = isWorking();
			nc.block.multiblock.BlockInfiltratorController.updateBlockState(active, worldObj, xCoord, yCoord, zCoord);
		}
	}

	private int worldTicks() {
		return (int) (worldObj.getTotalWorldTime() & 0x7FFFFFFF);
	}

	private static Block[] casings() {
		return new Block[] {
			NCBlocks.infiltratorFrame, NCBlocks.infiltratorWall, NCBlocks.infiltratorGlass, NCBlocks.infiltratorPort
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
				return block == NCBlocks.infiltratorControllerIdle || block == NCBlocks.infiltratorControllerActive;
			}
			public int maxLength() { return 16; }
		});
		complete = structure.complete ? 1 : 0;
		problem = structure.complete ? "" : structure.problem;
		if (structure.complete) {
			x0 = structure.x0; y0 = structure.y0; z0 = structure.z0;
			x1 = structure.x1; y1 = structure.y1; z1 = structure.z1;
		}
		countParts();
		recalculateTime();
	}

	/**
	 * Камеры давления стоят в полости, нагреватели — тоже, но считаются
	 * только те, что касаются камеры хотя бы одной гранью: так же считает
	 * апстримный {@code InfiltratorLogic.isMachineWhole}.
	 */
	private void countParts() {
		chambers = 0;
		heatingUnits = 0;
		if (complete != 1) return;
		int meta = getBlockMetadata();
		for (int x = 1; x <= x1 - 1; x++) {
			for (int y = y0 + 1; y <= y1 - 1; y++) {
				for (int z = z0 + 1; z <= z1 - 1; z++) {
					Block block = worldBlock(x, y, z, meta);
					if (block == NCBlocks.infiltratorPressureChamber) {
						chambers++;
					} else if (block == NCBlocks.infiltratorHeatingUnit && touchesChamber(x, y, z, meta)) {
						// Нагреватель работает только вплотную к камере — как в апстриме.
						heatingUnits++;
					}
				}
			}
		}
	}

	private boolean touchesChamber(int x, int y, int z, int meta) {
		return worldBlock(x + 1, y, z, meta) == NCBlocks.infiltratorPressureChamber
			|| worldBlock(x - 1, y, z, meta) == NCBlocks.infiltratorPressureChamber
			|| worldBlock(x, y + 1, z, meta) == NCBlocks.infiltratorPressureChamber
			|| worldBlock(x, y - 1, z, meta) == NCBlocks.infiltratorPressureChamber
			|| worldBlock(x, y, z + 1, meta) == NCBlocks.infiltratorPressureChamber
			|| worldBlock(x, y, z - 1, meta) == NCBlocks.infiltratorPressureChamber;
	}

	/**
	 * Множитель скорости: камеры, нагрев и давление.
	 *
	 * Давление в апстриме — {@code baseSpeedMultiplier *
	 * pressureFluidEfficiency * (1 + heatingBonus) * reservoirLevelFraction},
	 * то есть произведение заполнения бака на эффективность газа (азот 0,8,
	 * аргон и неон 0,9, гелий 1,0). Здесь так же: без газа или с пустым
	 * баком машина стоит, половина бака даёт половину скорости.
	 */
	public double speedMultiplier() {
		double chamberBonus = 1D + Math.min(1D, chambers * 0.1D);
		double heatingBonus = 1D + Math.min(0.5D, heatingUnits * 0.05D);
		double pressure = pressureFraction() * pressureEfficiency();
		return chamberBonus * heatingBonus * pressure;
	}

	/**
	 * Эффективность газа в баке; без газа — 0, то есть машина стоит.
	 * Считается по конфигу каждый раз, а не по кэшу: кэш
	 * {@link #pressureEfficiencyPercent} нужен только интерфейсу и сети и
	 * может отставать на тик.
	 */
	public double pressureEfficiency() {
		return gasEfficiency(pressureTank.getFluid() == null ? null : pressureTank.getFluid().getFluid());
	}

	/**
	 * Имя жидкости в общем виде: нижний регистр, без префикса мода, без
	 * подчёркиваний. Так «NuclearCraft.liquidHelium» из реестра порта и
	 * «liquid_helium» из чужого конфига совпадают с записью «liquidHelium».
	 */
	private static String normalize(String name) {
		if (name == null) return null;
		String out = name.trim().toLowerCase(java.util.Locale.ENGLISH).replace("_", "");
		if (out.startsWith("nuclearcraft.")) out = out.substring("nuclearcraft.".length());
		return out;
	}

	/** Разбор строки конфига «имя@эффективность». */
	private static String[] splitGas(String entry) {
		return entry == null ? null : entry.trim().split("@");
	}

	/** Эффективность газа по имени жидкости (доля единицы) или 0, если газ не подходит. */
	public static double gasEfficiency(Fluid fluid) {
		if (fluid == null) return 0D;
		return gasEfficiency(fluid.getName());
	}

	/** То же по имени жидкости — газы приходят и из конфига, и из NBT. */
	public static double gasEfficiency(String name) {
		name = normalize(name);
		if (name == null) return 0D;
		String[] list = NuclearCraft.infiltratorPressureFluids;
		if (list == null) return 0D;
		for (int i = 0; i < list.length; i++) {
			String[] parts = splitGas(list[i]);
			if (parts == null || parts.length < 2) continue;
			if (!name.equals(normalize(parts[0]))) continue;
			try {
				return Double.parseDouble(parts[1]);
			} catch (NumberFormatException e) {
				return 0D;
			}
		}
		return 0D;
	}

	private double pressureFraction() {
		if (TANK_CAPACITY <= 0) return 0D;
		return Math.min(1D, pressureTank.getFluidAmount() / (double) TANK_CAPACITY);
	}

	/** Есть ли в баке газ давления: без него операция не начинается. */
	public boolean hasPressure() {
		return pressureTank.getFluidAmount() > 0;
	}

	private void recalculateTime() {
		int base = Math.max(20, NuclearCraft.infiltratorTime);
		double speed = Math.max(0.05D, speedMultiplier());
		processTime = (int) Math.max(20, Math.round(base / speed));
	}

	private int energyPerTick() {
		return Math.max(1, NuclearCraft.infiltratorPower);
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

	@Override
	protected void tickMachine() {
		pressurePercent = (int) Math.round(100D * pressureFraction());
		Fluid gas = pressureTank.getFluid() == null ? null : pressureTank.getFluid().getFluid();
		pressureEfficiencyPercent = (int) Math.round(100D * gasEfficiency(gas));
		if (!isComplete() || !hasPressure() || pressureEfficiencyPercent <= 0) { progress = 0; return; }

		ItemStack in0 = slots[SLOT_INPUT_0];
		ItemStack in1 = slots[SLOT_INPUT_1];
		if (in0 == null || in1 == null) { progress = 0; return; }
		ItemStack[] outputs = InfiltratorRecipes.instance().getOutput(in0, in1);
		if (!hasRecipe(outputs) || !canStore(outputs)) { progress = 0; return; }
		int energy = energyPerTick();
		if (storage.extractEnergy(energy, true) < energy) { progress = 0; return; }
		storage.extractEnergy(energy, false);
		progress++;
		if (progress >= processTime) {
			progress = 0;
			consume(SLOT_INPUT_0);
			consume(SLOT_INPUT_1);
			store(InfiltratorRecipes.instance().getOutput(in0, in1));
		}
	}

	private void consume(int slot) {
		if (slots[slot] == null) return;
		slots[slot].stackSize--;
		if (slots[slot].stackSize <= 0) slots[slot] = null;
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

	// --- жидкости: только газ давления -------------------------------------

	/** Давление создаёт любой газ из списка конфига (по умолчанию азот, аргон, неон и гелий). */
	public boolean canFill(ForgeDirection from, Fluid fluid) {
		return gasEfficiency(fluid) > 0D;
	}

	public boolean canDrain(ForgeDirection from, Fluid fluid) {
		return false;
	}

	@Override
	public int fill(ForgeDirection from, net.minecraftforge.fluids.FluidStack resource, boolean doFill) {
		if (resource == null || !canFill(from, resource.getFluid())) return 0;
		int filled = pressureTank.fill(resource, doFill);
		// Газ задаёт множитель скорости, поэтому время операции меняется
		// сразу после заливки, не дожидаясь следующей проверки корпуса.
		if (filled > 0 && doFill) recalculateTime();
		return filled;
	}

	@Override
	public net.minecraftforge.fluids.FluidTankInfo[] getTankInfo(ForgeDirection from) {
		return new net.minecraftforge.fluids.FluidTankInfo[] { tank.getInfo(), pressureTank.getInfo() };
	}

	/** Инфильтратор — потребитель: энергию принимает. */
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

	public String getInventoryName() { return "container.infiltrator"; }
	public boolean hasCustomInventoryName() { return false; }
	public int getInventoryStackLimit() { return 64; }

	public boolean isUseableByPlayer(net.minecraft.entity.player.EntityPlayer player) {
		return worldObj.getTileEntity(xCoord, yCoord, zCoord) == this
			&& player.getDistanceSq(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D) <= 64D;
	}

	public void openInventory() {}
	public void closeInventory() {}

	public boolean isItemValidForSlot(int index, ItemStack stack) {
		return index == SLOT_INPUT_0 || index == SLOT_INPUT_1;
	}

	public int[] getAccessibleSlotsFromSide(int side) {
		int[] all = new int[slots.length];
		for (int i = 0; i < all.length; i++) all[i] = i;
		return all;
	}

	public boolean canInsertItem(int index, ItemStack stack, int side) { return isItemValidForSlot(index, stack); }
	public boolean canExtractItem(int index, ItemStack stack, int side) { return index >= SLOT_OUTPUT_0; }

	// --- сохранение --------------------------------------------------------

	@Override
	public void readFromNBT(NBTTagCompound nbt) {
		super.readFromNBT(nbt);
		progress = nbt.getInteger("progress");
		chambers = nbt.getInteger("chambers");
		heatingUnits = nbt.getInteger("heatingUnits");
		processTime = nbt.getInteger("processTime");
		if (processTime <= 0) processTime = Math.max(20, NuclearCraft.infiltratorTime);
		if (nbt.hasKey("pressureTank")) pressureTank.readFromNBT(nbt.getCompoundTag("pressureTank"));
		slots = new ItemStack[4];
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
		nbt.setInteger("chambers", chambers);
		nbt.setInteger("heatingUnits", heatingUnits);
		nbt.setInteger("processTime", processTime);
		NBTTagCompound pressure = new NBTTagCompound();
		pressureTank.writeToNBT(pressure);
		nbt.setTag("pressureTank", pressure);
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
