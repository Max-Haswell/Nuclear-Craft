package nc.tile.machine;

import java.util.ArrayList;
import java.util.List;

import nc.crafting.NCRecipeHelper;
import nc.crafting.recipe.FluidProcessRecipe;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidHandler;

/**
 * Shared fluid-tank and processing support for the multi-fluid 2.19d machines.
 * Existing item recipes remain available through {@link TileMachineBase}.
 */
public abstract class TileMachineFluidProcessor extends TileMachineBase implements IFluidHandler {
	public static final int DEFAULT_TANK_CAPACITY = 16000;

	public final FluidTank[] inputTanks;
	public final FluidTank[] outputTanks;
	/** First input tank retained as a convenience for machine GUIs. */
	public final FluidTank tank;
	public final List<FluidProcessRecipe> fluidRecipes;
	public final int[] inputFluid;
	public final int[] outputFluid;
	/** First input tank amount, retained for legacy GUI code. */
	public int fluid;

	protected TileMachineFluidProcessor(String localName, int energyMax, int inSize, int outSize,
			boolean usesUpgrades, boolean usesEnergy, double processTime, double energyRequired,
			int speedMod, int timeMod, NCRecipeHelper itemRecipes,
			int fluidInputCount, int fluidOutputCount, int tankCapacity,
			List<FluidProcessRecipe> processRecipes) {
		super(localName, energyMax, inSize, outSize, usesUpgrades, usesEnergy,
			processTime, energyRequired, speedMod, timeMod, itemRecipes);
		if (fluidInputCount < 1 || fluidOutputCount < 1 || tankCapacity < 1) {
			throw new IllegalArgumentException("A fluid processor needs input and output tanks");
		}
		inputTanks = createTanks(fluidInputCount, tankCapacity);
		outputTanks = createTanks(fluidOutputCount, tankCapacity);
		tank = inputTanks[0];
		inputFluid = new int[inputTanks.length];
		outputFluid = new int[outputTanks.length];
		fluidRecipes = processRecipes == null
			? new ArrayList<FluidProcessRecipe>()
			: new ArrayList<FluidProcessRecipe>(processRecipes);
	}

	private static FluidTank[] createTanks(int count, int capacity) {
		FluidTank[] tanks = new FluidTank[count];
		for (int i = 0; i < count; i++) tanks[i] = new FluidTank(capacity);
		return tanks;
	}

	@Override
	public void updateEntity() {
		super.updateEntity();
		updateFluidAmounts();
		// The base machine resets its default process time every client tick;
		// mirror the active liquid recipe so its progress display remains useful.
		FluidProcessRecipe recipe = findFluidRecipe();
		if (recipe != null) updateRecipeStats(recipe);
	}

	@Override
	public boolean canCook() {
		FluidProcessRecipe recipe = findFluidRecipe();
		if (recipe == null) return super.canCook();

		updateRecipeStats(recipe);
		if (!canOutput(recipe)) {
			flag = false;
			return false;
		}
		if (cookTime >= getProcessTime) {
			flag = true;
			return true;
		}
		if (!hasEnergyForRecipe()) {
			flag = false;
			return false;
		}
		flag = true;
		return true;
	}

	@Override
	public void cookItem() {
		FluidProcessRecipe recipe = findFluidRecipe();
		if (recipe == null) {
			super.cookItem();
			return;
		}

		int[] outputSlots = outputAssignments(recipe);
		if (outputSlots == null) return;
		FluidStack[] inputs = recipe.inputs();
		FluidStack[] outputs = recipe.outputs();
		for (int i = 0; i < inputs.length && i < inputTanks.length; i++) {
			if (inputs[i] != null) inputTanks[i].drain(inputs[i].amount, true);
		}
		for (int i = 0; i < outputs.length; i++) {
			if (outputs[i] != null && outputSlots[i] >= 0) outputTanks[outputSlots[i]].fill(outputs[i], true);
		}
		updateFluidState();
	}

	private FluidProcessRecipe findFluidRecipe() {
		FluidStack[] stored = new FluidStack[inputTanks.length];
		for (int i = 0; i < inputTanks.length; i++) stored[i] = inputTanks[i].getFluid();
		for (int i = 0; i < fluidRecipes.size(); i++) {
			FluidProcessRecipe recipe = fluidRecipes.get(i);
			if (recipe != null && recipe.matches(stored)) return recipe;
		}
		return null;
	}

	private void updateRecipeStats(FluidProcessRecipe recipe) {
		double baseTime = ProcessTime() * recipe.timeMultiplier();
		getProcessTime = Math.max(1D, Math.ceil(hasUpgrades ? baseTime / speedUpgrade : baseTime));
		double baseEnergy = EnergyRequired() * recipe.powerMultiplier();
		getEnergyRequired = Math.max(0D, Math.ceil(hasUpgrades
			? speedUpgrade * (baseEnergy / energyUpgrade) : baseEnergy));
	}

	private boolean hasEnergyForRecipe() {
		int energyPerTick = (int) Math.ceil(getEnergyRequired / Math.max(1D, getProcessTime));
		if (getEnergyRequired > energyStorage.getMaxEnergyStored() && cookTime <= 0
				&& energyStorage.getEnergyStored() < energyStorage.getMaxEnergyStored() - energyPerTick) return false;
		if (getEnergyRequired < energyStorage.getMaxEnergyStored() && cookTime <= 0
				&& getEnergyRequired > energyStorage.getEnergyStored()) return false;
		return !hasEnergy || energyStorage.getEnergyStored() >= energyPerTick;
	}

	private boolean canOutput(FluidProcessRecipe recipe) {
		return outputAssignments(recipe) != null;
	}

	/** Reserve compatible output tanks before starting, including duplicate products. */
	private int[] outputAssignments(FluidProcessRecipe recipe) {
		FluidStack[] products = recipe.outputs();
		int[] assignment = new int[products.length];
		int[] reserved = new int[outputTanks.length];
		Fluid[] reservedFluid = new Fluid[outputTanks.length];
		for (int i = 0; i < outputTanks.length; i++) {
			FluidStack present = outputTanks[i].getFluid();
			if (present != null) reservedFluid[i] = present.getFluid();
		}
		for (int i = 0; i < products.length; i++) {
			FluidStack product = products[i];
			assignment[i] = -1;
			if (product == null) continue;
			int target = findOutputTank(product, reserved, reservedFluid, true);
			if (target < 0) target = findOutputTank(product, reserved, reservedFluid, false);
			if (target < 0) return null;
			assignment[i] = target;
			reserved[target] += product.amount;
			reservedFluid[target] = product.getFluid();
		}
		return assignment;
	}

	private int findOutputTank(FluidStack product, int[] reserved, Fluid[] reservedFluid, boolean matchingOnly) {
		for (int i = 0; i < outputTanks.length; i++) {
			FluidStack present = outputTanks[i].getFluid();
			boolean empty = present == null && reservedFluid[i] == null;
			boolean matching = reservedFluid[i] == product.getFluid();
			if (matchingOnly ? !matching : !empty) continue;
			if (outputTanks[i].getCapacity() - outputTanks[i].getFluidAmount() - reserved[i] >= product.amount) return i;
		}
		return -1;
	}

	private int findInputTank(Fluid fluid) {
		if (fluid == null) return -1;
		for (int i = 0; i < inputTanks.length; i++) {
			FluidStack stored = inputTanks[i].getFluid();
			if (stored != null && stored.getFluid() == fluid && acceptsInput(i, fluid)) return i;
		}
		for (int i = 0; i < inputTanks.length; i++) {
			if (inputTanks[i].getFluid() == null && acceptsInput(i, fluid)) return i;
		}
		return -1;
	}

	private boolean acceptsInput(int tankIndex, Fluid fluid) {
		for (int i = 0; i < fluidRecipes.size(); i++) {
			FluidProcessRecipe recipe = fluidRecipes.get(i);
			if (recipe != null && recipe.acceptsInput(tankIndex, fluid)) return true;
		}
		return false;
	}

	@Override
	public int fill(ForgeDirection from, FluidStack resource, boolean doFill) {
		if (resource == null || resource.getFluid() == null) return 0;
		int tankIndex = findInputTank(resource.getFluid());
		if (tankIndex < 0) return 0;
		int filled = inputTanks[tankIndex].fill(resource, doFill);
		if (doFill && filled > 0) updateFluidState();
		return filled;
	}

	@Override
	public FluidStack drain(ForgeDirection from, FluidStack resource, boolean doDrain) {
		if (resource == null || resource.getFluid() == null) return null;
		for (int i = 0; i < outputTanks.length; i++) {
			FluidStack stored = outputTanks[i].getFluid();
			if (stored != null && stored.isFluidEqual(resource)) {
				FluidStack drained = outputTanks[i].drain(resource.amount, doDrain);
				if (doDrain && drained != null) updateFluidState();
				return drained;
			}
		}
		return null;
	}

	@Override
	public FluidStack drain(ForgeDirection from, int maxDrain, boolean doDrain) {
		for (int i = 0; i < outputTanks.length; i++) {
			if (outputTanks[i].getFluid() != null) {
				FluidStack drained = outputTanks[i].drain(maxDrain, doDrain);
				if (doDrain && drained != null) updateFluidState();
				return drained;
			}
		}
		return null;
	}

	@Override
	public boolean canFill(ForgeDirection from, Fluid fluid) {
		return findInputTank(fluid) >= 0;
	}

	@Override
	public boolean canDrain(ForgeDirection from, Fluid fluid) {
		if (fluid == null) return false;
		for (int i = 0; i < outputTanks.length; i++) {
			FluidStack stored = outputTanks[i].getFluid();
			if (stored != null && stored.getFluid() == fluid) return true;
		}
		return false;
	}

	@Override
	public FluidTankInfo[] getTankInfo(ForgeDirection from) {
		FluidTankInfo[] info = new FluidTankInfo[inputTanks.length + outputTanks.length];
		for (int i = 0; i < inputTanks.length; i++) info[i] = inputTanks[i].getInfo();
		for (int i = 0; i < outputTanks.length; i++) info[inputTanks.length + i] = outputTanks[i].getInfo();
		return info;
	}

	protected void updateFluidState() {
		updateFluidAmounts();
		markDirty();
		if (worldObj != null && !worldObj.isRemote) worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
	}

	private void updateFluidAmounts() {
		for (int i = 0; i < inputTanks.length; i++) inputFluid[i] = inputTanks[i].getFluidAmount();
		for (int i = 0; i < outputTanks.length; i++) outputFluid[i] = outputTanks[i].getFluidAmount();
		fluid = inputTanks.length == 0 ? 0 : inputTanks[0].getFluidAmount();
	}

	@Override
	public void readFromNBT(NBTTagCompound nbt) {
		super.readFromNBT(nbt);
		readTanks(nbt);
	}

	@Override
	public void writeToNBT(NBTTagCompound nbt) {
		super.writeToNBT(nbt);
		writeTanks(nbt);
	}

	private void readTanks(NBTTagCompound nbt) {
		for (int i = 0; i < inputTanks.length; i++) {
			String key = "fluidInput" + i;
			if (nbt.hasKey(key)) inputTanks[i].readFromNBT(nbt.getCompoundTag(key));
		}
		for (int i = 0; i < outputTanks.length; i++) {
			String key = "fluidOutput" + i;
			if (nbt.hasKey(key)) outputTanks[i].readFromNBT(nbt.getCompoundTag(key));
		}
		updateFluidAmounts();
	}

	private void writeTanks(NBTTagCompound nbt) {
		for (int i = 0; i < inputTanks.length; i++) {
			NBTTagCompound fluidTag = new NBTTagCompound();
			inputTanks[i].writeToNBT(fluidTag);
			nbt.setTag("fluidInput" + i, fluidTag);
		}
		for (int i = 0; i < outputTanks.length; i++) {
			NBTTagCompound fluidTag = new NBTTagCompound();
			outputTanks[i].writeToNBT(fluidTag);
			nbt.setTag("fluidOutput" + i, fluidTag);
		}
	}

	@Override
	public Packet getDescriptionPacket() {
		NBTTagCompound nbt = new NBTTagCompound();
		nbt.setInteger("Energy", energyStorage.getEnergyStored());
		energy = energyStorage.getEnergyStored();
		writeSides(nbt);
		writeEnergy(nbt);
		writeTanks(nbt);
		return new S35PacketUpdateTileEntity(xCoord, yCoord, zCoord, 0, nbt);
	}

	@Override
	public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity packet) {
		super.onDataPacket(net, packet);
		readTanks(packet.func_148857_g());
	}
}
