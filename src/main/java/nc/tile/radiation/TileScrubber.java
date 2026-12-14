package nc.tile.radiation;

import cofh.api.energy.EnergyStorage;
import nc.NuclearCraft;
import nc.block.radiation.BlockScrubber;
import nc.crafting.machine.RadiationScrubberRecipes;
import nc.item.NCItems;
import nc.radiation.RadiationWorldData;
import nc.radiation.RadiationWorldDataHolder;
import nc.tile.machine.TileMachineBase;
import nc.util.NCDirty;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidContainerRegistry;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidHandler;

/**
 * Energy-driven 2.19d radiation scrubber adapted to the 1.7.10 machine API.
 *
 * One borax dust yields irradiated borax after its configured service life.
 * RadAway and slow RadAway are alternative fluid agents, producing ethanol
 * and redstone ethanol respectively. The stored chunk background is reduced
 * periodically while the machine is actively processing an agent.
 */
public class TileScrubber extends TileMachineBase implements IFluidHandler {

	/** How often the local world-radiation model applies a scrubber update. */
	public static final int PERIOD = 100;
	/** Refresh the surrounding obstruction estimate once per minute. */
	private static final int OCCLUSION_REFRESH_PERIOD = 1200;
	public static final int MAX_FUEL = 64;
	public static final int MAX_OUTPUT = 64;
	public static final int FLUID_TANK_CAPACITY = 4000;

	public final FluidTank inputTank = new FluidTank(FLUID_TANK_CAPACITY);
	public final FluidTank outputTank = new FluidTank(FLUID_TANK_CAPACITY);

	/** Mirrored amounts kept for progress-bar and legacy GUI compatibility. */
	public int inputFluid;
	public int outputFluid;
	/** Last radiation amount removed from this chunk, in the local background units. */
	public double lastRemoved;

	private int ticker;
	private int occlusionTicker;
	private int processingRecipe = -1;
	private int currentPower;
	private double currentEfficiency;
	/** Maximum configured fraction after surrounding opaque-block penalties. */
	private double scrubberFraction;
	private boolean hasComputedOcclusion;
	private boolean blockStateSwap;
	private long[] dirtyState;

	public TileScrubber() {
		super("radiation_scrubber", 250000, 1, 1, false, true, 1D, 1D, 100, 100, null);
		int configuredPower = 0;
		int[] powers = NuclearCraft.radiationScrubberPower;
		if (powers != null) {
			for (int i = 0; i < powers.length; i++) configuredPower = Math.max(configuredPower, powers[i]);
		}
		int capacity = Math.max(250000, configuredPower);
		energyStorage = new EnergyStorage(capacity, capacity);
		localizedName = "Radiation Scrubber";
	}

	@Override
	public void updateEntity() {
		if (worldObj == null || worldObj.isRemote) return;

		if (!hasComputedOcclusion || ++occlusionTicker >= OCCLUSION_REFRESH_PERIOD) {
			occlusionTicker = 0;
			refreshOcclusionFraction();
		}

		boolean working = canCook();
		if (working) {
			if (currentPower > 0) energyStorage.extractEnergy(currentPower, false);
			cookTime++;
			if (cookTime >= getProcessTime) finishProcess();
		} else if (processingRecipe < 0) {
			cookTime = 0;
		}

		if (!working) lastRemoved = 0D;
		if (++ticker >= PERIOD) {
			ticker = 0;
			if (flag && isChunkScrubbingLeader()) applyChunkScrubbing();
		}

		if (flag != flag1) {
			flag1 = flag;
			BlockScrubber.setActive(flag, worldObj, xCoord, yCoord, zCoord);
		}

		inputFluid = inputTank.getFluidAmount();
		outputFluid = outputTank.getFluidAmount();
		energy = energyStorage.getEnergyStored();
		dirtyState = NCDirty.update(this, dirtyState,
			energyStorage.getEnergyStored(), cookTime, fuelCount(), outputCount(),
			inputFluid, outputFluid, ticker, processingRecipe,
			Double.doubleToLongBits(scrubberFraction), Double.doubleToLongBits(lastRemoved));
	}

	/** Called by the shared item-processor framework and by the server tick. */
	@Override
	public boolean canCook() {
		int recipe = findRecipe();
		if (recipe < 0) {
			processingRecipe = -1;
			cookTime = 0;
			currentPower = 0;
			currentEfficiency = 0D;
			getProcessTime = 1D;
			getEnergyRequired = 0D;
			flag = false;
			return false;
		}

		if (recipe != processingRecipe) {
			processingRecipe = recipe;
			cookTime = 0;
		}
		int duration = RadiationScrubberRecipes.processTime(recipe);
		currentPower = RadiationScrubberRecipes.processPower(recipe);
		currentEfficiency = RadiationScrubberRecipes.efficiency(recipe);
		getProcessTime = duration;
		getEnergyRequired = (double) duration * currentPower;

		if (!hasOutputRoom(recipe) || (currentPower > 0 && energyStorage.getEnergyStored() < currentPower)) {
			flag = false;
			return false;
		}
		flag = true;
		return true;
	}

	private int findRecipe() {
		// Keep a partially completed batch on the same agent while it is paused
		// for power or output space.
		if (processingRecipe >= 0 && inputMatches(processingRecipe)) return processingRecipe;

		boolean borax = RadiationScrubberRecipes.isBorax(slots[0]);
		FluidStack storedFluid = inputTank.getFluid();
		int fluidRecipe = storedFluid != null && storedFluid.amount >= RadiationScrubberRecipes.FLUID_AMOUNT
			? RadiationScrubberRecipes.fluidRecipe(storedFluid) : -1;
		if (borax && hasOutputRoom(RadiationScrubberRecipes.BORAX)) return RadiationScrubberRecipes.BORAX;
		if (fluidRecipe >= 0 && hasOutputRoom(fluidRecipe)) return fluidRecipe;
		if (borax) return RadiationScrubberRecipes.BORAX;
		return fluidRecipe;
	}

	private boolean inputMatches(int recipe) {
		if (recipe == RadiationScrubberRecipes.BORAX) {
			return RadiationScrubberRecipes.isBorax(slots[0]) && slots[0].stackSize > 0;
		}
		FluidStack stored = inputTank.getFluid();
		return RadiationScrubberRecipes.fluidRecipe(stored) == recipe
			&& stored.amount >= RadiationScrubberRecipes.FLUID_AMOUNT;
	}

	private boolean hasOutputRoom(int recipe) {
		if (recipe == RadiationScrubberRecipes.BORAX) {
			ItemStack stored = slots[1];
			if (stored == null) return true;
			return stored.getItem() == NCItems.compound && stored.getItemDamage() == 11
				&& stored.stackSize < Math.min(MAX_OUTPUT, stored.getMaxStackSize());
		}

		Fluid output = RadiationScrubberRecipes.outputFluid(recipe);
		if (output == null) return false;
		FluidStack stored = outputTank.getFluid();
		return stored == null || (stored.getFluid() == output
			&& stored.amount <= outputTank.getCapacity() - RadiationScrubberRecipes.FLUID_AMOUNT);
	}

	private void finishProcess() {
		int recipe = processingRecipe;
		if (recipe < 0 || !inputMatches(recipe) || !hasOutputRoom(recipe)) {
			processingRecipe = -1;
			cookTime = 0;
			flag = false;
			return;
		}

		if (recipe == RadiationScrubberRecipes.BORAX) {
			if (slots[1] == null) {
				slots[1] = new ItemStack(NCItems.compound, 1, 11);
			} else {
				slots[1].stackSize++;
			}
			slots[0].stackSize--;
			if (slots[0].stackSize <= 0) slots[0] = null;
		} else {
			inputTank.drain(RadiationScrubberRecipes.FLUID_AMOUNT, true);
			outputTank.fill(new FluidStack(RadiationScrubberRecipes.outputFluid(recipe),
				RadiationScrubberRecipes.FLUID_AMOUNT), true);
		}

		processingRecipe = -1;
		cookTime = 0;
		inputFluid = inputTank.getFluidAmount();
		outputFluid = outputTank.getFluidAmount();
		markChanged();
	}

	private void applyChunkScrubbing() {
		Chunk chunk = worldObj.getChunkFromBlockCoords(xCoord, zCoord);
		double effectiveScrubbers = 0D;
		for (Object value : chunk.chunkTileEntityMap.values()) {
			if (value instanceof TileScrubber) {
				TileScrubber scrubber = (TileScrubber) value;
				if (scrubber.flag) effectiveScrubbers += scrubber.getScrubberContribution();
			}
		}

		double fraction = RadiationScrubberRecipes.isNonLinear()
			? RadiationScrubberRecipes.nonLinearFraction(effectiveScrubbers)
			: Math.max(0D, Math.min(1D, effectiveScrubbers));
		RadiationWorldData data = RadiationWorldDataHolder.get(worldObj);
		int chunkX = xCoord >> 4;
		int chunkZ = zCoord >> 4;
		double level = data.get(chunkX, chunkZ);
		double removed = level <= 0D ? 0D : Math.min(level, level * fraction);
		if (removed > 0D && !Double.isNaN(removed) && !Double.isInfinite(removed)) {
			data.add(chunkX, chunkZ, -removed);
		}

		for (Object value : chunk.chunkTileEntityMap.values()) {
			if (value instanceof TileScrubber) {
				TileScrubber scrubber = (TileScrubber) value;
				if (scrubber.flag) {
					scrubber.lastRemoved = removed;
					NCDirty.mark(scrubber);
				}
			}
		}
	}

	private double getScrubberContribution() {
		if (!flag || currentEfficiency <= 0D) return 0D;
		double contribution = scrubberFraction * currentEfficiency;
		return Double.isNaN(contribution) || Double.isInfinite(contribution) ? 0D : Math.max(0D, contribution);
	}

	/** Use one loaded, active tile to apply the combined effect once per chunk step. */
	private boolean isChunkScrubbingLeader() {
		Chunk chunk = worldObj.getChunkFromBlockCoords(xCoord, zCoord);
		for (Object value : chunk.chunkTileEntityMap.values()) {
			if (!(value instanceof TileScrubber)) continue;
			TileScrubber other = (TileScrubber) value;
			if (!other.flag || other == this) continue;
			if (other.xCoord < xCoord || (other.xCoord == xCoord && other.yCoord < yCoord)
					|| (other.xCoord == xCoord && other.yCoord == yCoord && other.zCoord < zCoord)) return false;
		}
		return true;
	}

	/**
	 * Estimate the available scrubber environment. Opaque blocks above and
	 * around the machine reduce the rate with the same inverse-square penalty
	 * used by upstream; blocks below the machine are ignored so ordinary terrain
	 * does not disable a surface-placed scrubber.
	 */
	private void refreshOcclusionFraction() {
		double maximum = RadiationScrubberRecipes.maximumFraction();
		int radius = RadiationScrubberRecipes.searchRadius();
		double penalty = 0D;
		for (int dx = -radius; dx <= radius; dx++) {
			for (int dy = 0; dy <= radius; dy++) {
				for (int dz = -radius; dz <= radius; dz++) {
					int distanceSq = dx * dx + dy * dy + dz * dz;
					if (distanceSq == 0 || distanceSq >= radius * radius) continue;
					int x = xCoord + dx;
					int y = yCoord + dy;
					int z = zCoord + dz;
					if (!worldObj.blockExists(x, y, z) || worldObj.isAirBlock(x, y, z)) continue;
					Block block = worldObj.getBlock(x, y, z);
					Material material = block == null ? null : block.getMaterial();
					if (material == null || material == Material.leaves || !block.isOpaqueCube() || !material.isOpaque()) continue;
					penalty += maximum / (52D * distanceSq);
				}
			}
		}
		scrubberFraction = Math.max(0D, maximum - penalty);
		hasComputedOcclusion = true;
	}

	private void markChanged() {
		NCDirty.mark(this);
		if (worldObj != null && !worldObj.isRemote) worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
	}

	/** Insert any Ore Dictionary dustBorax variant into the item input. */
	public int insertBorax(ItemStack source, boolean creative) {
		if (source == null || !RadiationScrubberRecipes.isBorax(source)) return 0;
		ItemStack stored = slots[0];
		if (stored != null && !stored.isItemEqual(source)) return 0;
		int limit = stored == null ? Math.min(source.getMaxStackSize(), MAX_FUEL)
			: Math.min(stored.getMaxStackSize(), MAX_FUEL) - stored.stackSize;
		int moved = Math.min(source.stackSize, Math.max(0, limit));
		if (moved <= 0) return 0;
		if (stored == null) {
			stored = source.copy();
			stored.stackSize = moved;
			slots[0] = stored;
		} else {
			stored.stackSize += moved;
		}
		if (!creative) source.stackSize -= moved;
		markChanged();
		return moved;
	}

	/** Legacy insertion helper retained for existing integrations. */
	public boolean addFuel(int amount) {
		if (amount <= 0 || amount > MAX_FUEL) return false;
		ItemStack stored = slots[0];
		if (stored != null && (stored.getItem() != NCItems.compound || stored.getItemDamage() != 7
				|| stored.stackSize + amount > MAX_FUEL)) return false;
		if (stored == null) slots[0] = new ItemStack(NCItems.compound, amount, 7);
		else stored.stackSize += amount;
		markChanged();
		return true;
	}

	public int fuelCount() {
		return slots == null || slots.length < 1 || slots[0] == null ? 0 : slots[0].stackSize;
	}

	public int outputCount() {
		return slots == null || slots.length < 2 || slots[1] == null ? 0 : slots[1].stackSize;
	}

	/** Remove the output stack, preserving the historic block-click API. */
	public ItemStack takeOutput() {
		if (slots[1] == null) return null;
		ItemStack result = slots[1].copy();
		slots[1] = null;
		markChanged();
		return result;
	}

	/** Restore any output left over after an older caller's inventory insertion. */
	public void restoreOutput(ItemStack stack) {
		if (stack == null || stack.stackSize <= 0) return;
		if (slots[1] == null) slots[1] = stack.copy();
		else if (slots[1].isItemEqual(stack)) slots[1].stackSize += stack.stackSize;
		markChanged();
	}

	public void setBlockStateSwap(boolean swapping) {
		blockStateSwap = swapping;
	}

	public boolean isBlockStateSwap() {
		return blockStateSwap;
	}

	public void dropContents() {
		if (worldObj == null || worldObj.isRemote) return;
		if (slots != null) {
			for (int i = 0; i < Math.min(2, slots.length); i++) {
				if (slots[i] != null) {
					spawnDrop(slots[i].copy());
					slots[i] = null;
				}
			}
		}
		dropRegisteredContainers(inputTank);
		dropRegisteredContainers(outputTank);
	}

	/** Drop as many registered fluid containers as the tank can fill. */
	private void dropRegisteredContainers(FluidTank tank) {
		FluidStack stored = tank.getFluid();
		while (stored != null && stored.amount > 0) {
			FluidContainerRegistry.FluidContainerData best = null;
			for (FluidContainerRegistry.FluidContainerData data : FluidContainerRegistry.getRegisteredFluidContainerData()) {
				if (data == null || data.fluid == null || data.fluid.amount <= 0
						|| data.fluid.amount > stored.amount || !stored.isFluidEqual(data.fluid)) continue;
				if (best == null || data.fluid.amount > best.fluid.amount) best = data;
			}
			if (best == null) break;

			ItemStack filled = best.filledContainer.copy();
			filled.stackSize = 1;
			spawnDrop(filled);
			tank.drain(best.fluid.amount, true);
			stored = tank.getFluid();
		}
	}

	private void spawnDrop(ItemStack stack) {
		EntityItem entity = new EntityItem(worldObj, xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D, stack);
		entity.delayBeforeCanPickup = 10;
		worldObj.spawnEntityInWorld(entity);
	}

	@Override
	public boolean isItemValidForSlot(int slot, ItemStack stack) {
		return slot == 0 && RadiationScrubberRecipes.isBorax(stack);
	}

	@Override
	public void setInventorySlotContents(int slot, ItemStack stack) {
		if (slot < 0 || slot >= getSizeInventory()) return;
		if (slot == 0 && stack != null && !RadiationScrubberRecipes.isBorax(stack)) return;
		if (slot == 1 && stack != null) return;
		super.setInventorySlotContents(slot, stack);
		markChanged();
	}

	@Override
	public ItemStack decrStackSize(int slot, int amount) {
		ItemStack result = super.decrStackSize(slot, amount);
		if (result != null) markChanged();
		return result;
	}

	@Override
	public ItemStack getStackInSlotOnClosing(int slot) {
		ItemStack result = super.getStackInSlotOnClosing(slot);
		if (result != null) markChanged();
		return result;
	}

	@Override
	public int fill(ForgeDirection from, FluidStack resource, boolean doFill) {
		if (resource == null || !canFill(from, resource.getFluid())) return 0;
		int accepted = inputTank.fill(resource, doFill);
		if (doFill && accepted > 0) {
			inputFluid = inputTank.getFluidAmount();
			markChanged();
		}
		return accepted;
	}

	@Override
	public FluidStack drain(ForgeDirection from, FluidStack resource, boolean doDrain) {
		if (resource == null || !canDrain(from, resource.getFluid())) return null;
		FluidStack stored = outputTank.getFluid();
		if (stored == null || !stored.isFluidEqual(resource)) return null;
		FluidStack drained = outputTank.drain(resource.amount, doDrain);
		if (doDrain && drained != null) {
			outputFluid = outputTank.getFluidAmount();
			markChanged();
		}
		return drained;
	}

	@Override
	public FluidStack drain(ForgeDirection from, int maxDrain, boolean doDrain) {
		FluidStack drained = outputTank.drain(maxDrain, doDrain);
		if (doDrain && drained != null) {
			outputFluid = outputTank.getFluidAmount();
			markChanged();
		}
		return drained;
	}

	@Override
	public boolean canFill(ForgeDirection from, Fluid fluid) {
		return fluid != null && (fluid == RadiationScrubberRecipes.inputFluid(RadiationScrubberRecipes.RADAWAY)
			|| fluid == RadiationScrubberRecipes.inputFluid(RadiationScrubberRecipes.RADAWAY_SLOW));
	}

	@Override
	public boolean canDrain(ForgeDirection from, Fluid fluid) {
		FluidStack stored = outputTank.getFluid();
		return fluid != null && stored != null && stored.getFluid() == fluid;
	}

	@Override
	public FluidTankInfo[] getTankInfo(ForgeDirection from) {
		return new FluidTankInfo[] {inputTank.getInfo(), outputTank.getInfo()};
	}

	/** Client-side fluid tank update sent by the scrubber container. */
	public void setSyncedFluidData(int inputFluidId, int inputAmount, int outputFluidId, int outputAmount) {
		Fluid input = inputFluidId < 0 ? null : FluidRegistry.getFluid(inputFluidId);
		Fluid output = outputFluidId < 0 ? null : FluidRegistry.getFluid(outputFluidId);
		inputTank.setFluid(input == null || inputAmount <= 0 ? null : new FluidStack(input, inputAmount));
		outputTank.setFluid(output == null || outputAmount <= 0 ? null : new FluidStack(output, outputAmount));
		inputFluid = Math.max(0, inputAmount);
		outputFluid = Math.max(0, outputAmount);
	}

	@Override
	public void readFromNBT(NBTTagCompound nbt) {
		super.readFromNBT(nbt);
		if (nbt.hasKey("inputTank")) inputTank.readFromNBT(nbt.getCompoundTag("inputTank"));
		if (nbt.hasKey("outputTank")) outputTank.readFromNBT(nbt.getCompoundTag("outputTank"));
		inputFluid = inputTank.getFluidAmount();
		outputFluid = outputTank.getFluidAmount();

		ticker = Math.max(0, Math.min(PERIOD - 1, nbt.getInteger("ticker")));
		occlusionTicker = Math.max(0, Math.min(OCCLUSION_REFRESH_PERIOD - 1, nbt.getInteger("occlusionTicker")));
		if (nbt.hasKey("scrubberCookTime")) cookTime = Math.max(0, nbt.getInteger("scrubberCookTime"));
		processingRecipe = nbt.hasKey("processingRecipe") ? nbt.getInteger("processingRecipe") : -1;
		if (processingRecipe < 0 || processingRecipe >= RadiationScrubberRecipes.RECIPE_COUNT) {
			processingRecipe = -1;
			cookTime = 0;
		}
		lastRemoved = nbt.getDouble("lastRemoved");
		if (Double.isNaN(lastRemoved) || Double.isInfinite(lastRemoved) || lastRemoved < 0D) lastRemoved = 0D;
		scrubberFraction = nbt.getDouble("scrubberFraction");
		if (Double.isNaN(scrubberFraction) || Double.isInfinite(scrubberFraction) || scrubberFraction < 0D) {
			scrubberFraction = 0D;
			hasComputedOcclusion = false;
		} else {
			hasComputedOcclusion = nbt.hasKey("scrubberFraction");
		}

		// Migrate the older internal counters/product stack into ordinary
		// processor slots when loading a pre-processor scrubber save.
		if (!nbt.hasKey("Items") && slots != null && slots.length >= 2) {
			int oldFuel = Math.max(0, Math.min(MAX_FUEL, nbt.getInteger("fuel")));
			if (oldFuel > 0 && slots[0] == null) slots[0] = new ItemStack(NCItems.compound, oldFuel, 7);
			if (slots[1] == null && nbt.hasKey("irradiatedBorax")) {
				slots[1] = ItemStack.loadItemStackFromNBT(nbt.getCompoundTag("irradiatedBorax"));
			}
		}
	}

	@Override
	public void writeToNBT(NBTTagCompound nbt) {
		super.writeToNBT(nbt);
		NBTTagCompound input = new NBTTagCompound();
		NBTTagCompound output = new NBTTagCompound();
		inputTank.writeToNBT(input);
		outputTank.writeToNBT(output);
		nbt.setTag("inputTank", input);
		nbt.setTag("outputTank", output);
		nbt.setInteger("scrubberCookTime", cookTime);
		nbt.setInteger("processingRecipe", processingRecipe);
		nbt.setInteger("ticker", ticker);
		nbt.setInteger("occlusionTicker", occlusionTicker);
		nbt.setDouble("lastRemoved", lastRemoved);
		nbt.setDouble("scrubberFraction", scrubberFraction);

		// Keep the old keys readable by older versions while new worlds use the
		// standard inventory slots above.
		nbt.setInteger("fuel", fuelCount());
		if (slots != null && slots.length > 1 && slots[1] != null) {
			NBTTagCompound oldOutput = new NBTTagCompound();
			slots[1].writeToNBT(oldOutput);
			nbt.setTag("irradiatedBorax", oldOutput);
		} else {
			nbt.removeTag("irradiatedBorax");
		}
	}

	@Override
	public Packet getDescriptionPacket() {
		NBTTagCompound nbt = new NBTTagCompound();
		writeToNBT(nbt);
		nbt.setInteger("Energy", energyStorage.getEnergyStored());
		return new S35PacketUpdateTileEntity(xCoord, yCoord, zCoord, 0, nbt);
	}

	@Override
	public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity packet) {
		super.onDataPacket(net, packet);
		readFromNBT(packet.func_148857_g());
		energy = energyStorage.getEnergyStored();
	}
}
