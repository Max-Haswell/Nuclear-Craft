package nc.tile.multiblock;

import nc.block.NCBlocks;
import nc.crafting.multiblock.DecayPoolRecipes;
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
 * Мультиблок-пул распада (Decay Pool) из 2.19d.
 *
 * Сохраняет совместимые рецепты блоков 1.7.10, а также upstream item/fluid
 * источники Sr-90, Ru-106, Cs-137, Pm-147 и Eu-155. Жидкостные источники
 * проходят через отдельные входной и выходной баки; их времена жизни и
 * выработка берутся из upstream-формулы DecayPoolHeatSourceRecipes.
 */
public class TileDecayPoolMultiblock extends TileMultiblockMachine implements ISidedInventory {

	public static final int CAPACITY = 800000;
	public static final int SLOT_INPUT = 0;
	public static final int SLOT_OUTPUT_0 = 1;
	public static final int TANK_CAPACITY = 16000;
	/** Выработка за тик на ячейку для сохранённых legacy-рецептов. */
	public static final int GENERATION_PER_CELL = 120;
	/** Время legacy-рецепта, тиков. Upstream sources use their calculated lifetime. */
	public static final int BASE_TIME = 100;

	private ItemStack[] slots = new ItemStack[2];
	/** Жидкий продукт upstream-источников; базовый tank родителя служит входом. */
	public final FluidTank outputTank = new FluidTank(TANK_CAPACITY);
	public int cells;
	public int progress;
	public int processTime = BASE_TIME;
	/** Выработка за прошлый тик — для интерфейса. */
	public int generation;

	private boolean processingFluid;
	private ItemStack activeItemInput;
	private FluidStack activeFluidInput;
	private MultiblockCubeValidator.Result structure;
	private boolean active;

	public TileDecayPoolMultiblock() {
		super(CAPACITY, 16000, TANK_CAPACITY);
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
	 * Item and fluid sources share one processing cycle. Legacy block recipes
	 * keep their short cell-scaled timing; upstream radioactive sources use
	 * the source-specific lifetime and heat rate from DecayPoolHeatSourceRecipes.
	 */
	@Override
	protected void tickMachine() {
		generation = 0;
		if (!isComplete() || cells <= 0) {
			resetProcess();
			return;
		}

		DecayPoolRecipes recipeBook = DecayPoolRecipes.instance();
		if (progress <= 0 && !beginProcess(recipeBook)) return;

		int heatPerTick;
		if (processingFluid) {
			FluidStack input = tank.getFluid();
			if (activeFluidInput == null || input == null || !activeFluidInput.isFluidEqual(input)
					|| input.amount < activeFluidInput.amount) {
				resetProcess();
				return;
			}
			DecayPoolRecipes.FluidDecayRecipe recipe = recipeBook.findFluidRecipe(input);
			if (recipe == null) {
				resetProcess();
				return;
			}
			processTime = recipe.lifetime();
			FluidStack output = recipe.output();
			if (outputTank.fill(output, false) < output.amount) return;
			heatPerTick = recipe.heatPerTick();
			generation = nc.util.MultiblockEnergy.roomFor(storage, heatPerTick);
			storage.receiveEnergy(generation, false);
			progress++;
			if (progress >= processTime) {
				FluidStack consumed = tank.drain(activeFluidInput.amount, false);
				if (consumed == null || consumed.amount < activeFluidInput.amount
						|| outputTank.fill(output, false) < output.amount) return;
				tank.drain(activeFluidInput.amount, true);
				outputTank.fill(output, true);
				syncFluidState();
				resetProcess();
			}
			return;
		}

		ItemStack input = slots[SLOT_INPUT];
		if (activeItemInput == null || input == null || !activeItemInput.isItemEqual(input)) {
			resetProcess();
			return;
		}
		ItemStack output = outputFor(input);
		if (output == null) {
			resetProcess();
			return;
		}
		// Pause rather than consume an input if the output slot fills mid-cycle.
		if (!canStore(output)) return;
		DecayPoolRecipes.DecayData decay = recipeBook.itemDecayData(input);
		processTime = decay == null ? BASE_TIME : decay.lifetime;
		heatPerTick = decay == null ? cells * GENERATION_PER_CELL : decay.heatPerTick;
		generation = nc.util.MultiblockEnergy.roomFor(storage, heatPerTick);
		storage.receiveEnergy(generation, false);
		progress++;
		if (progress >= processTime) {
			input.stackSize--;
			if (input.stackSize <= 0) slots[SLOT_INPUT] = null;
			store(output);
			resetProcess();
		}
	}

	private boolean beginProcess(DecayPoolRecipes recipeBook) {
		ItemStack input = slots[SLOT_INPUT];
		if (input != null) {
			ItemStack output = outputFor(input);
			if (output != null && canStore(output)) {
				processingFluid = false;
				activeItemInput = input.copy();
				activeItemInput.stackSize = 1;
				activeFluidInput = null;
				DecayPoolRecipes.DecayData decay = recipeBook.itemDecayData(input);
				processTime = decay == null ? BASE_TIME : decay.lifetime;
				return true;
			}
		}

		FluidStack stored = tank.getFluid();
		DecayPoolRecipes.FluidDecayRecipe fluidRecipe = recipeBook.findFluidRecipe(stored);
		if (fluidRecipe != null) {
			FluidStack output = fluidRecipe.output();
			if (outputTank.fill(output, false) >= output.amount) {
				processingFluid = true;
				activeItemInput = null;
				activeFluidInput = fluidRecipe.input();
				processTime = fluidRecipe.lifetime();
				return true;
			}
		}
		return false;
	}

	private void resetProcess() {
		progress = 0;
		processTime = BASE_TIME;
		processingFluid = false;
		activeItemInput = null;
		activeFluidInput = null;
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

	/** The Decay Pool is an energy source and accepts only registered sources. */
	@Override
	public int receiveEnergy(ForgeDirection from, int maxReceive, boolean simulate) {
		return 0;
	}

	@Override
	public boolean canFill(ForgeDirection from, Fluid fluid) {
		return DecayPoolRecipes.instance().acceptsFluid(fluid);
	}

	@Override
	public int fill(ForgeDirection from, FluidStack resource, boolean doFill) {
		if (resource == null || !canFill(from, resource.getFluid())) return 0;
		int filled = tank.fill(resource, doFill);
		if (doFill && filled > 0) syncFluidState();
		return filled;
	}

	@Override
	public boolean canDrain(ForgeDirection from, Fluid fluid) {
		return hasFluid(outputTank, fluid) || hasFluid(tank, fluid);
	}

	private boolean hasFluid(FluidTank source, Fluid fluid) {
		FluidStack stored = source.getFluid();
		return stored != null && (fluid == null || stored.getFluid() == fluid);
	}

	@Override
	public FluidStack drain(ForgeDirection from, int maxDrain, boolean doDrain) {
		if (maxDrain <= 0 || !canDrain(from, null)) return null;
		FluidTank source = outputTank.getFluid() != null ? outputTank : tank;
		FluidStack drained = source.drain(maxDrain, doDrain);
		if (doDrain && drained != null) syncFluidState();
		return drained;
	}

	@Override
	public FluidStack drain(ForgeDirection from, FluidStack resource, boolean doDrain) {
		if (resource == null || resource.getFluid() == null || resource.amount <= 0
				|| !canDrain(from, resource.getFluid())) return null;
		FluidTank source = hasFluid(outputTank, resource.getFluid()) ? outputTank : tank;
		FluidStack drained = source.drain(resource.amount, doDrain);
		if (doDrain && drained != null) syncFluidState();
		return drained;
	}

	@Override
	public FluidTankInfo[] getTankInfo(ForgeDirection from) {
		return new FluidTankInfo[] {tank.getInfo(), outputTank.getInfo()};
	}

	private void syncFluidState() {
		if (worldObj == null || worldObj.isRemote) return;
		markDirty();
		worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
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
		processingFluid = nbt.getBoolean("processingFluid");
		activeItemInput = nbt.hasKey("activeItemInput", 10)
			? ItemStack.loadItemStackFromNBT(nbt.getCompoundTag("activeItemInput")) : null;
		activeFluidInput = nbt.hasKey("activeFluidInput", 10)
			? FluidStack.loadFluidStackFromNBT(nbt.getCompoundTag("activeFluidInput")) : null;
		if (nbt.hasKey("outputTank", 10)) outputTank.readFromNBT(nbt.getCompoundTag("outputTank"));
		slots = new ItemStack[2];
		net.minecraft.nbt.NBTTagList list = nbt.getTagList("Items", 10);
		for (int i = 0; i < list.tagCount(); i++) {
			NBTTagCompound tag = list.getCompoundTagAt(i);
			int slot = tag.getByte("Slot") & 255;
			if (slot < slots.length) slots[slot] = ItemStack.loadItemStackFromNBT(tag);
		}
		// Older saves have no active-input marker; discard their partial cycle safely.
		if (progress > 0 && ((processingFluid && activeFluidInput == null)
				|| (!processingFluid && activeItemInput == null))) resetProcess();
	}

	@Override
	public void writeToNBT(NBTTagCompound nbt) {
		super.writeToNBT(nbt);
		nbt.setInteger("progress", progress);
		nbt.setInteger("cells", cells);
		nbt.setInteger("processTime", processTime);
		nbt.setBoolean("processingFluid", processingFluid);
		if (activeItemInput != null) {
			nbt.setTag("activeItemInput", activeItemInput.writeToNBT(new NBTTagCompound()));
		}
		if (activeFluidInput != null) {
			nbt.setTag("activeFluidInput", activeFluidInput.writeToNBT(new NBTTagCompound()));
		}
		NBTTagCompound outputFluid = new NBTTagCompound();
		outputTank.writeToNBT(outputFluid);
		nbt.setTag("outputTank", outputFluid);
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
