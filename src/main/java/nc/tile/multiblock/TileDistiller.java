package nc.tile.multiblock;

import nc.block.NCBlocks;
import nc.crafting.multiblock.DistillerRecipes;
import nc.crafting.recipe.FluidProcessRecipe;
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
	/** Ситовые сборки над тарелками: их эффективность входит в скорость. */
	public int sieves;
	/** Узлы колонны из 2.19d: дефлегматор, кипятильник, распределитель жидкости. */
	public int refluxUnits;
	public int reboilingUnits;
	public int liquidDistributors;
	/** Доли узлов от площади полости, в процентах (для интерфейса). */
	public int refluxPercent;
	public int reboilingPercent;
	/** Прогресс текущего разделения, тиков. */
	public int progress;
	/** Время одного разделения с учётом тарелок. */
	public int processTime = 200;
	/** Duration of the currently selected item or liquid operation. */
	public int operationTime = 200;

	/** Основной продукт: вода, обогащённая по изотопам, или предварительно нагретая вода. */
	public net.minecraftforge.fluids.FluidTank outputTank = new net.minecraftforge.fluids.FluidTank(TANK_CAPACITY);
	/** Второй вход: сероводородный переносчик или его обеднённая форма. */
	public net.minecraftforge.fluids.FluidTank catalystTank = new net.minecraftforge.fluids.FluidTank(TANK_CAPACITY);
	/** Побочный поток upstream-рецепта: depleted H2S либо регенерированный H2S. */
	public net.minecraftforge.fluids.FluidTank byproductTank = new net.minecraftforge.fluids.FluidTank(TANK_CAPACITY);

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
		return new Block[] { NCBlocks.distillerFrame, NCBlocks.distillerWall, NCBlocks.distillerGlass, NCBlocks.distillerPort };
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
		sieves = 0;
		refluxUnits = 0;
		reboilingUnits = 0;
		liquidDistributors = 0;
		if (complete != 1) return;
		int meta = getBlockMetadata();
		for (int x = 1; x <= x1 - 1; x++) {
			for (int y = y0 + 1; y <= y1 - 1; y++) {
				for (int z = z0 + 1; z <= z1 - 1; z++) {
					Block block = worldBlock(x, y, z, meta);
					if (block == NCBlocks.distillerTray) trays++;
					else if (block == NCBlocks.distillerRefluxUnit) refluxUnits++;
					else if (block == NCBlocks.distillerReboilingUnit) reboilingUnits++;
					else if (block == NCBlocks.distillerLiquidDistributor) liquidDistributors++;
				}
			}
		}
	}

	/**
	 * Каждая тарелка ускоряет разделение, но не больше чем вдвое. Ситовые
	 * сборки из 2.19d добавляют множитель эффективности: в апстриме тарелка
	 * без сборки над ней не даёт ожидаемого разделения, здесь сборка просто
	 * добавляет к скорости свой коэффициент (0,8 / 0,9 / 1,0).
	 */
	private void recalculateTime() {
		double speed = Math.min(2D, 1D + trays * 0.1D);
		speed *= nc.util.MachineParts.bestSieveEfficiency(sieveCounts());
		// Узлы колонны: в апстриме доля узлов на площадь полости даёт бонус
		// (1 + refluxUnitBonus) * (1 + reboilingUnitBonus) *
		// (1 + liquidDistributorBonus). Здесь те же доли — плюс к скорости.
		int area = interiorArea();
		refluxPercent = area <= 0 ? 0 : (int) Math.round(100D * refluxUnits / area);
		reboilingPercent = area <= 0 ? 0 : (int) Math.round(100D * reboilingUnits / area);
		if (area > 0) {
			speed *= 1D + (double) refluxUnits / area;
			speed *= 1D + (double) reboilingUnits / area;
			speed *= 1D + (double) liquidDistributors / (area * (1D + trays));
		}
		processTime = nc.util.MachineParts.operationTime(200, speed, 40);
		operationTime = processTime;
	}

	/** Площадь полости: произведение сторон без стенок. */
	private int interiorArea() {
		if (complete != 1) return 0;
		int width = Math.abs(x1 - x0) - 1;
		int depth = Math.abs(z1 - z0) - 1;
		return Math.max(0, width) * Math.max(0, depth);
	}

	/** Сколько ситовых сборок каждого вида стоит в полости. */
	private int[] sieveCounts() {
		int[] counts = new int[3];
		if (complete != 1) return counts;
		int meta = getBlockMetadata();
		for (int x = 1; x <= x1 - 1; x++) {
			for (int y = y0 + 1; y <= y1 - 1; y++) {
				for (int z = z0 + 1; z <= z1 - 1; z++) {
					int index = nc.util.MachineParts.sieveIndex(worldBlock(x, y, z, meta));
					if (index >= 0) {
						counts[index]++;
						sieves++;
					}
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
		return isComplete() && (progress > 0 || distilling());
	}

	/** Основная механика: разделение предмета по рецепту. */
	protected void tickMachine() {
		if (!isComplete() || processTime == Integer.MAX_VALUE) {
			progress = 0;
			operationTime = processTime;
			return;
		}
		ItemStack input = slots[SLOT_INPUT];
		if (input == null) {
			// Предметного входа нет — работает жидкостная часть.
			tickFluid();
			return;
		}
		operationTime = processTime;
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

	/** The fluid handler exposes stored fluids so inputs can be emptied when switching recipes. */
	@Override
	public boolean canDrain(ForgeDirection from, net.minecraftforge.fluids.Fluid fluid) {
		return hasFluid(outputTank, fluid) || hasFluid(byproductTank, fluid)
			|| hasFluid(tank, fluid) || hasFluid(catalystTank, fluid);
	}

	private boolean hasFluid(net.minecraftforge.fluids.FluidTank source, net.minecraftforge.fluids.Fluid fluid) {
		return source.getFluid() != null && (fluid == null || source.getFluid().getFluid() == fluid);
	}

	private net.minecraftforge.fluids.FluidStack drainFluid(net.minecraftforge.fluids.FluidTank source,
			net.minecraftforge.fluids.Fluid fluid, int amount, boolean doDrain) {
		return hasFluid(source, fluid) ? source.drain(amount, doDrain) : null;
	}

	/** Приём определяется таблицей рецептов: вода в основной бак, H2S — во второй. */
	@Override
	public boolean canFill(ForgeDirection from, net.minecraftforge.fluids.Fluid fluid) {
		return DistillerRecipes.instance().acceptsFluid(0, fluid)
			|| DistillerRecipes.instance().acceptsFluid(1, fluid);
	}

	@Override
	public int fill(ForgeDirection from, net.minecraftforge.fluids.FluidStack resource, boolean doFill) {
		if (resource == null || resource.getFluid() == null) return 0;
		int filled;
		if (DistillerRecipes.instance().acceptsFluid(1, resource.getFluid())) {
			filled = catalystTank.fill(resource, doFill);
		} else if (DistillerRecipes.instance().acceptsFluid(0, resource.getFluid())) {
			filled = tank.fill(resource, doFill);
		} else {
			return 0;
		}
		if (doFill && filled > 0) updateFluidState();
		return filled;
	}

	@Override
	public net.minecraftforge.fluids.FluidStack drain(ForgeDirection from, int maxDrain, boolean doDrain) {
		net.minecraftforge.fluids.FluidStack drained = drainFluid(outputTank, null, maxDrain, doDrain);
		if (drained == null) drained = drainFluid(byproductTank, null, maxDrain, doDrain);
		if (drained == null) drained = drainFluid(tank, null, maxDrain, doDrain);
		if (drained == null) drained = drainFluid(catalystTank, null, maxDrain, doDrain);
		if (doDrain && drained != null) updateFluidState();
		return drained;
	}

	@Override
	public net.minecraftforge.fluids.FluidStack drain(ForgeDirection from, net.minecraftforge.fluids.FluidStack resource, boolean doDrain) {
		if (resource == null || resource.getFluid() == null || resource.amount <= 0) return null;
		net.minecraftforge.fluids.FluidStack drained = drainFluid(outputTank, resource.getFluid(), resource.amount, doDrain);
		if (drained == null) drained = drainFluid(byproductTank, resource.getFluid(), resource.amount, doDrain);
		if (drained == null) drained = drainFluid(tank, resource.getFluid(), resource.amount, doDrain);
		if (drained == null) drained = drainFluid(catalystTank, resource.getFluid(), resource.amount, doDrain);
		if (doDrain && drained != null) updateFluidState();
		return drained;
	}

	@Override
	public net.minecraftforge.fluids.FluidTankInfo[] getTankInfo(ForgeDirection from) {
		return new net.minecraftforge.fluids.FluidTankInfo[] {
			// Keep the original tank ordering stable for existing fluid-handler integrations.
			tank.getInfo(), outputTank.getInfo(), catalystTank.getInfo(), byproductTank.getInfo()
		};
	}

	private void updateFluidState() {
		markDirty();
		if (worldObj != null && !worldObj.isRemote) worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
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

	// --- жидкостная часть (рецепты дистиллера из 2.19d) --------------------

	/** Объём одной операции, как в апстриме: 250 mB. */
	public static final int FLUID_AMOUNT = 250;
	/** Энергия за тик жидкостной операции. */
	public static final int FLUID_ENERGY_PER_TICK = 60;

	/** Match both upstream input tanks: water fraction and sulfur side-stream. */
	private FluidProcessRecipe fluidRecipe() {
		return DistillerRecipes.instance().findFluidRecipe(
			new net.minecraftforge.fluids.FluidStack[] {tank.getFluid(), catalystTank.getFluid()});
	}

	/** Есть ли чем заняться жидкостной части. */
	public boolean distilling() {
		return isComplete() && fluidRecipe() != null;
	}

	private boolean canStoreFluids(FluidProcessRecipe recipe) {
		net.minecraftforge.fluids.FluidStack[] outputs = recipe.outputs();
		for (int i = 0; i < outputs.length; i++) {
			if (outputs[i] == null) continue;
			net.minecraftforge.fluids.FluidTank target = i == 0 ? outputTank : byproductTank;
			if (target.fill(outputs[i], false) < outputs[i].amount) return false;
		}
		return true;
	}

	private void tickFluid() {
		FluidProcessRecipe recipe = fluidRecipe();
		if (recipe == null) { progress = 0; operationTime = processTime; return; }
		int recipeTime = (int) Math.max(1D, Math.ceil(processTime * recipe.timeMultiplier()));
		operationTime = recipeTime;
		if (!canStoreFluids(recipe)) { progress = 0; return; }
		int energyPerTick = (int) Math.max(1D, Math.ceil(FLUID_ENERGY_PER_TICK * recipe.powerMultiplier()));
		if (storage.extractEnergy(energyPerTick, true) < energyPerTick) { progress = 0; return; }
		storage.extractEnergy(energyPerTick, false);
		progress++;
		if (progress >= recipeTime) {
			progress = 0;
			net.minecraftforge.fluids.FluidStack[] inputs = recipe.inputs();
			for (int i = 0; i < inputs.length; i++) {
				if (inputs[i] == null) continue;
				if (i == 0) tank.drain(inputs[i].amount, true);
				else if (i == 1) catalystTank.drain(inputs[i].amount, true);
			}
			net.minecraftforge.fluids.FluidStack[] outputs = recipe.outputs();
			for (int i = 0; i < outputs.length; i++) {
				if (outputs[i] == null) continue;
				if (i == 0) outputTank.fill(outputs[i], true);
				else byproductTank.fill(outputs[i], true);
			}
			updateFluidState();
		}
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
		sieves = nbt.getInteger("sieves");
		refluxUnits = nbt.getInteger("refluxUnits");
		reboilingUnits = nbt.getInteger("reboilingUnits");
		liquidDistributors = nbt.getInteger("liquidDistributors");
		processTime = nbt.getInteger("processTime");
		if (processTime <= 0) processTime = 200;
		operationTime = nbt.hasKey("operationTime") ? nbt.getInteger("operationTime") : processTime;
		if (operationTime <= 0) operationTime = processTime;
		// Второй вход и оба выхода хранятся отдельно; базовый класс сохраняет tank.
		if (nbt.hasKey("outputTank")) outputTank.readFromNBT(nbt.getCompoundTag("outputTank"));
		if (nbt.hasKey("catalystTank")) catalystTank.readFromNBT(nbt.getCompoundTag("catalystTank"));
		if (nbt.hasKey("byproductTank")) byproductTank.readFromNBT(nbt.getCompoundTag("byproductTank"));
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
		nbt.setInteger("sieves", sieves);
		nbt.setInteger("refluxUnits", refluxUnits);
		nbt.setInteger("reboilingUnits", reboilingUnits);
		nbt.setInteger("liquidDistributors", liquidDistributors);
		nbt.setInteger("processTime", processTime);
		nbt.setInteger("operationTime", operationTime);
		NBTTagCompound output = new NBTTagCompound();
		outputTank.writeToNBT(output);
		nbt.setTag("outputTank", output);
		NBTTagCompound catalyst = new NBTTagCompound();
		catalystTank.writeToNBT(catalyst);
		nbt.setTag("catalystTank", catalyst);
		NBTTagCompound byproduct = new NBTTagCompound();
		byproductTank.writeToNBT(byproduct);
		nbt.setTag("byproductTank", byproduct);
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
