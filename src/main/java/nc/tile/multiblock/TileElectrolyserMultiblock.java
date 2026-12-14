package nc.tile.multiblock;

import nc.block.NCBlocks;
import nc.crafting.multiblock.ElectrolyserMultiblockRecipes;
import nc.multiblock.MultiblockCubeValidator;
import net.minecraft.block.Block;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.FluidTankInfo;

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
	/** Normalized upstream diaphragm-contact contribution to RF/t. */
	private double diaphragmPowerMultiplier = 1D;
	public int progress;
	public int processTime = 160;
	/** Duration of the current operation, including low-fluid-level penalties. */
	public int operationTime = 160;
	/** Второй входной бак upstream: раствор-электролит для выбранной группы рецепта. */
	private final FluidTank electrolyteTank = new FluidTank(TANK_CAPACITY);
	/** Четыре раздельных выхода позволяют не смешивать продукты электролиза. */
	public final FluidTank[] fluidOutputTanks = new FluidTank[] {
		new FluidTank(TANK_CAPACITY), new FluidTank(TANK_CAPACITY),
		new FluidTank(TANK_CAPACITY), new FluidTank(TANK_CAPACITY)
	};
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
		diaphragmPowerMultiplier = contactPowerMultiplier();
		processTime = nc.util.MachineParts.operationTime(160, speed, 40);
		operationTime = processTime;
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

	/**
	 * Upstream contact factors add to the electrolyser's power multiplier for
	 * each diaphragm touching a cathode/anode in the horizontal chamber plane.
	 * Normalize by electrode count so empty/legacy layouts retain their base RF/t.
	 */
	private double contactPowerMultiplier() {
		if (complete != 1) return 1D;
		int meta = getBlockMetadata();
		int electrodeCount = 0;
		double contactTotal = 0D;
		int[] dx = {-1, 1, 0, 0};
		int[] dz = {0, 0, -1, 1};
		for (int x = 1; x <= x1 - 1; x++) {
			for (int y = y0 + 1; y <= y1 - 1; y++) {
				for (int z = z0 + 1; z <= z1 - 1; z++) {
					Block block = worldBlock(x, y, z, meta);
					if (block != NCBlocks.electrolyserCathode && block != NCBlocks.electrolyserAnode) continue;
					electrodeCount++;
					for (int direction = 0; direction < dx.length; direction++) {
						int nx = x + dx[direction];
						int nz = z + dz[direction];
						if (nx < 1 || nx > x1 - 1 || nz < z0 + 1 || nz > z1 - 1) continue;
						int diaphragm = nc.util.MachineParts.diaphragmIndex(worldBlock(nx, y, nz, meta));
						if (diaphragm >= 0) contactTotal += nc.util.MachineParts.diaphragmContactFactor(diaphragm);
					}
				}
			}
		}
		return electrodeCount == 0 ? 1D : 1D + contactTotal / electrodeCount;
	}

	private int energyCost(double multiplier) {
		double energy = ENERGY_PER_TICK * multiplier;
		if (Double.isNaN(energy) || energy <= 0D) return 1;
		if (Double.isInfinite(energy) || energy >= Integer.MAX_VALUE) return Integer.MAX_VALUE;
		return Math.max(1, (int) Math.ceil(energy));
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
		if (!isComplete() || processTime == Integer.MAX_VALUE) {
			progress = 0;
			operationTime = processTime;
			return;
		}
		ItemStack input = slots[SLOT_INPUT];
		if (input == null) {
			tickFluid();
			return;
		}
		operationTime = processTime;
		ItemStack[] outputs = ElectrolyserMultiblockRecipes.instance().getOutput(input);
		if (!hasRecipe(outputs) || !canStore(outputs)) { progress = 0; return; }
		int energyPerTick = energyCost(diaphragmPowerMultiplier);
		if (storage.extractEnergy(energyPerTick, true) < energyPerTick) { progress = 0; return; }
		storage.extractEnergy(energyPerTick, false);
		progress++;
		if (progress >= processTime) {
			progress = 0;
			slots[SLOT_INPUT].stackSize--;
			if (slots[SLOT_INPUT].stackSize <= 0) slots[SLOT_INPUT] = null;
			store(electrolyse(outputs));
		}
	}

	/** Process one of the exact upstream liquid recipes when the item slot is empty. */
	private void tickFluid() {
		ElectrolyserMultiblockRecipes recipes = ElectrolyserMultiblockRecipes.instance();
		ElectrolyserMultiblockRecipes.FluidRecipe recipe = recipes.findFluidRecipe(tank.getFluid());
		if (recipe == null) { progress = 0; operationTime = processTime; return; }

		double electrolyteEfficiency = recipes.electrolyteEfficiency(recipe.electrolyteGroup(), electrolyteTank.getFluid());
		double electrolyteLevel = electrolyteTank.getFluidAmount() / (double) electrolyteTank.getCapacity();
		double speedMultiplier = electrolyteEfficiency * electrolyteLevel;
		if (speedMultiplier <= 0D) { progress = 0; operationTime = processTime; return; }
		// Upstream scales speed and power with reservoir fill, while the
		// electrolyte itself is reusable and is not drained by each recipe.
		int recipeTime = (int) Math.max(1D, Math.ceil(processTime * recipe.timeMultiplier() / speedMultiplier));
		operationTime = recipeTime;
		FluidStack[] products = recipe.outputs();
		int[] outputSlots = fluidOutputAssignments(products);
		if (outputSlots == null) { progress = 0; return; }
		int energyPerTick = energyCost(recipe.powerMultiplier() * electrolyteLevel * diaphragmPowerMultiplier);
		if (storage.extractEnergy(energyPerTick, true) < energyPerTick) { progress = 0; return; }
		storage.extractEnergy(energyPerTick, false);
		progress++;
		if (progress >= recipeTime) {
			progress = 0;
			tank.drain(recipe.input().amount, true);
			for (int i = 0; i < products.length; i++) {
				if (products[i] != null && outputSlots[i] >= 0) fluidOutputTanks[outputSlots[i]].fill(products[i], true);
			}
			markFluidState();
		}
	}

	/** Reserve enough non-mixing output capacity for every product before processing. */
	private int[] fluidOutputAssignments(FluidStack[] products) {
		if (products == null) return null;
		int[] assignment = new int[products.length];
		int[] reserved = new int[fluidOutputTanks.length];
		Fluid[] reservedFluids = new Fluid[fluidOutputTanks.length];
		for (int i = 0; i < assignment.length; i++) assignment[i] = -1;
		for (int i = 0; i < fluidOutputTanks.length; i++) {
			FluidStack present = fluidOutputTanks[i].getFluid();
			if (present != null) reservedFluids[i] = present.getFluid();
		}
		for (int p = 0; p < products.length; p++) {
			FluidStack product = products[p];
			if (product == null) continue;
			int target = findOutputTank(product, reserved, reservedFluids, true);
			if (target < 0) target = findOutputTank(product, reserved, reservedFluids, false);
			if (target < 0) return null;
			assignment[p] = target;
			reserved[target] += product.amount;
			reservedFluids[target] = product.getFluid();
		}
		return assignment;
	}

	private int findOutputTank(FluidStack product, int[] reserved, Fluid[] reservedFluids, boolean matchingOnly) {
		for (int i = 0; i < fluidOutputTanks.length; i++) {
			FluidStack present = fluidOutputTanks[i].getFluid();
			boolean empty = present == null && reservedFluids[i] == null;
			boolean matching = reservedFluids[i] == product.getFluid();
			if (matchingOnly ? !matching : !empty) continue;
			if (fluidOutputTanks[i].getCapacity() - fluidOutputTanks[i].getFluidAmount() - reserved[i] >= product.amount) return i;
		}
		return -1;
	}

	private void markFluidState() {
		markDirty();
		if (worldObj != null && !worldObj.isRemote) worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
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

	// --- liquid inputs and separated fluid outputs --------------------------

	@Override
	public boolean canFill(ForgeDirection from, Fluid fluid) {
		return ElectrolyserMultiblockRecipes.instance().acceptsMainFluid(fluid)
			|| ElectrolyserMultiblockRecipes.instance().acceptsElectrolyte(fluid);
	}

	@Override
	public int fill(ForgeDirection from, FluidStack resource, boolean doFill) {
		if (resource == null || resource.getFluid() == null) return 0;
		int filled;
		ElectrolyserMultiblockRecipes recipes = ElectrolyserMultiblockRecipes.instance();
		if (recipes.acceptsElectrolyte(resource.getFluid())) {
			filled = electrolyteTank.fill(resource, doFill);
		} else if (recipes.acceptsMainFluid(resource.getFluid())) {
			filled = tank.fill(resource, doFill);
		} else {
			return 0;
		}
		if (doFill && filled > 0) markFluidState();
		return filled;
	}

	@Override
	public boolean canDrain(ForgeDirection from, Fluid fluid) {
		if (hasFluid(tank, fluid) || hasFluid(electrolyteTank, fluid)) return true;
		for (int i = 0; i < fluidOutputTanks.length; i++) {
			if (hasFluid(fluidOutputTanks[i], fluid)) return true;
		}
		return false;
	}

	private boolean hasFluid(FluidTank source, Fluid fluid) {
		return source.getFluid() != null && (fluid == null || source.getFluid().getFluid() == fluid);
	}

	private FluidStack drainFluid(FluidTank source, Fluid fluid, int amount, boolean doDrain) {
		return hasFluid(source, fluid) ? source.drain(amount, doDrain) : null;
	}

	@Override
	public FluidStack drain(ForgeDirection from, FluidStack resource, boolean doDrain) {
		if (resource == null || resource.getFluid() == null || resource.amount <= 0) return null;
		FluidStack drained = null;
		for (int i = 0; i < fluidOutputTanks.length && drained == null; i++) {
			drained = drainFluid(fluidOutputTanks[i], resource.getFluid(), resource.amount, doDrain);
		}
		if (drained == null) drained = drainFluid(tank, resource.getFluid(), resource.amount, doDrain);
		if (drained == null) drained = drainFluid(electrolyteTank, resource.getFluid(), resource.amount, doDrain);
		if (doDrain && drained != null) markFluidState();
		return drained;
	}

	@Override
	public FluidStack drain(ForgeDirection from, int maxDrain, boolean doDrain) {
		FluidStack drained = null;
		for (int i = 0; i < fluidOutputTanks.length && drained == null; i++) {
			drained = drainFluid(fluidOutputTanks[i], null, maxDrain, doDrain);
		}
		if (drained == null) drained = drainFluid(tank, null, maxDrain, doDrain);
		if (drained == null) drained = drainFluid(electrolyteTank, null, maxDrain, doDrain);
		if (doDrain && drained != null) markFluidState();
		return drained;
	}

	@Override
	public FluidTankInfo[] getTankInfo(ForgeDirection from) {
		FluidTankInfo[] info = new FluidTankInfo[2 + fluidOutputTanks.length];
		info[0] = tank.getInfo();
		info[1] = electrolyteTank.getInfo();
		for (int i = 0; i < fluidOutputTanks.length; i++) info[2 + i] = fluidOutputTanks[i].getInfo();
		return info;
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
		if (processTime <= 0) processTime = 160;
		operationTime = nbt.hasKey("operationTime") ? nbt.getInteger("operationTime") : processTime;
		if (operationTime <= 0) operationTime = processTime;
		if (nbt.hasKey("electrolyteTank")) electrolyteTank.readFromNBT(nbt.getCompoundTag("electrolyteTank"));
		for (int i = 0; i < fluidOutputTanks.length; i++) {
			String key = "electrolyserOutputTank" + i;
			if (nbt.hasKey(key)) fluidOutputTanks[i].readFromNBT(nbt.getCompoundTag(key));
		}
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
		nbt.setInteger("operationTime", operationTime);
		NBTTagCompound electrolyte = new NBTTagCompound();
		electrolyteTank.writeToNBT(electrolyte);
		nbt.setTag("electrolyteTank", electrolyte);
		for (int i = 0; i < fluidOutputTanks.length; i++) {
			NBTTagCompound output = new NBTTagCompound();
			fluidOutputTanks[i].writeToNBT(output);
			nbt.setTag("electrolyserOutputTank" + i, output);
		}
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
