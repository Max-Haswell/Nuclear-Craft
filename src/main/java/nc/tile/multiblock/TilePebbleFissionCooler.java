package nc.tile.multiblock;

import nc.NuclearCraft;
import nc.block.fluid.ProcessorFluids;
import nc.crafting.multiblock.ThermalCycleRecipes;
import nc.crafting.recipe.FluidProcessRecipe;
import nc.crafting.recipe.FluidRecipeHelper;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidHandler;

/** Gas-cooler component: transfers fission heat into a base gas to make `_hot` gas. */
public class TilePebbleFissionCooler extends TileEntity implements IFluidHandler {

	public static final int TANK_CAPACITY = 16000;
	private static final long HEAT_PER_MB = 1L;

	private final FluidTank inputTank = new FluidTank(TANK_CAPACITY);
	private final FluidTank outputTank = new FluidTank(TANK_CAPACITY);
	/** Old saved coolers had no coolant-specific metadata; keep them universal. */
	private boolean legacyUniversalCoolant;

	private boolean acceptsCoolantForVariant(Fluid coolant) {
		if (coolant == null) return false;
		if (legacyUniversalCoolant) return ThermalCycleRecipes.acceptsGasCoolerInput(coolant);
		if (worldObj == null) return false;
		int variant = worldObj.getBlockMetadata(xCoord, yCoord, zCoord);
		return variant >= 0 && variant < ProcessorFluids.GAS_COOLANTS.length
			&& FluidRecipeHelper.fluid(ProcessorFluids.GAS_COOLANTS[variant]) == coolant;
	}

	public boolean isLegacyUniversalCoolant() {
		return legacyUniversalCoolant;
	}

	public void setLegacyUniversalCoolant(boolean legacy) {
		legacyUniversalCoolant = legacy;
		markFluidChanged();
	}

	/**
	 * Process one bounded amount of coolant, limited by reactor heat, the
	 * configured fluid-specific cooling rate, and free output capacity.
	 * Returns the amount of fission heat transferred out of the reactor.
	 */
	public long processHeat(long availableHeat) {
		if (worldObj == null || worldObj.isRemote || availableHeat < HEAT_PER_MB
				|| inputTank.getFluidAmount() <= 0 || outputTank.getFluidAmount() >= outputTank.getCapacity()) return 0L;
		FluidStack stored = inputTank.getFluid();
		if (stored == null || !acceptsCoolantForVariant(stored.getFluid())) return 0L;
		FluidProcessRecipe recipe = ThermalCycleRecipes.findGasCoolerRecipe(stored);
		if (recipe == null) return 0L;
		FluidStack[] inputs = recipe.inputs();
		FluidStack[] outputs = recipe.outputs();
		if (inputs.length == 0 || outputs.length == 0 || inputs[0] == null || outputs[0] == null) return 0L;

		int rate = coolingRate(stored.getFluid());
		if (rate <= 0) return 0L;
		int inputPerBatch = inputs[0].amount;
		int outputPerBatch = outputs[0].amount;
		int heatLimitedOutput = (int) Math.min(Integer.MAX_VALUE, availableHeat / HEAT_PER_MB);
		// The configured cooling rate is input coolant mB/t, so scale the
		// recipe-operation limit by the input size, not the hot-gas output size.
		int operations = Math.min(stored.amount / inputPerBatch, rate / inputPerBatch);
		operations = Math.min(operations, heatLimitedOutput / outputPerBatch);
		operations = Math.min(operations, (outputTank.getCapacity() - outputTank.getFluidAmount()) / outputPerBatch);
		if (operations <= 0) return 0L;

		int consumed = operations * inputPerBatch;
		int produced = operations * outputPerBatch;
		FluidStack drained = inputTank.drain(consumed, true);
		if (drained == null || drained.amount != consumed) return 0L;
		int filled = outputTank.fill(new FluidStack(outputs[0].getFluid(), produced), true);
		if (filled != produced) {
			// Output capacity was reserved above; this guards against corrupt or
			// externally modified tank state without losing the coolant.
			if (filled > 0) outputTank.drain(filled, true);
			inputTank.fill(drained, true);
			return 0L;
		}
		markFluidChanged();
		return (long) produced * HEAT_PER_MB;
	}

	public int coolingRate(Fluid coolant) {
		if (coolant == null) return 0;
		for (int i = 0; i < ProcessorFluids.GAS_COOLANTS.length; i++) {
			if (FluidRecipeHelper.fluid(ProcessorFluids.GAS_COOLANTS[i]) == coolant) {
				int[] rates = NuclearCraft.pebbleFissionCoolerCoolingRates;
				return rates == null || i >= rates.length ? 0 : Math.max(0, rates[i]);
			}
		}
		return 0;
	}

	/** Rated cooling counted by the fuel-lifetime model when one recipe can run. */
	public int availableCooling() {
		if (worldObj == null || worldObj.isRemote) return 0;
		FluidStack stored = inputTank.getFluid();
		if (stored == null || stored.amount <= 0 || !acceptsCoolantForVariant(stored.getFluid())) return 0;
		FluidProcessRecipe recipe = ThermalCycleRecipes.findGasCoolerRecipe(stored);
		if (recipe == null) return 0;
		FluidStack[] inputs = recipe.inputs();
		FluidStack[] outputs = recipe.outputs();
		if (inputs.length == 0 || outputs.length == 0 || inputs[0] == null || outputs[0] == null
				|| stored.amount < inputs[0].amount) return 0;
		FluidStack output = outputTank.getFluid();
		if (output != null && !output.isFluidEqual(outputs[0])) return 0;
		if (outputTank.getCapacity() - outputTank.getFluidAmount() < outputs[0].amount) return 0;
		return coolingRate(stored.getFluid());
	}

	private void markFluidChanged() {
		markDirty();
		if (worldObj != null && !worldObj.isRemote) worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
	}

	@Override
	public int fill(ForgeDirection from, FluidStack resource, boolean doFill) {
		if (resource == null || resource.getFluid() == null || resource.amount <= 0
				|| !canFill(from, resource.getFluid())) return 0;
		int filled = inputTank.fill(resource, doFill);
		if (doFill && filled > 0) markFluidChanged();
		return filled;
	}

	@Override
	public FluidStack drain(ForgeDirection from, FluidStack resource, boolean doDrain) {
		if (resource == null || resource.getFluid() == null || resource.amount <= 0
				|| outputTank.getFluid() == null || !outputTank.getFluid().isFluidEqual(resource)) return null;
		FluidStack drained = outputTank.drain(resource.amount, doDrain);
		if (doDrain && drained != null) markFluidChanged();
		return drained;
	}

	@Override
	public FluidStack drain(ForgeDirection from, int maxDrain, boolean doDrain) {
		if (outputTank.getFluid() == null || maxDrain <= 0) return null;
		FluidStack drained = outputTank.drain(maxDrain, doDrain);
		if (doDrain && drained != null) markFluidChanged();
		return drained;
	}

	@Override
	public boolean canFill(ForgeDirection from, Fluid fluid) {
		return fluid != null && ThermalCycleRecipes.acceptsGasCoolerInput(fluid)
			&& acceptsCoolantForVariant(fluid);
	}

	@Override
	public boolean canDrain(ForgeDirection from, Fluid fluid) {
		return outputTank.getFluid() != null
			&& (fluid == null || outputTank.getFluid().getFluid() == fluid);
	}

	@Override
	public FluidTankInfo[] getTankInfo(ForgeDirection from) {
		return new FluidTankInfo[] {inputTank.getInfo(), outputTank.getInfo()};
	}

	@Override
	public void readFromNBT(NBTTagCompound nbt) {
		super.readFromNBT(nbt);
		inputTank.readFromNBT(nbt.getCompoundTag("coolantInput"));
		outputTank.readFromNBT(nbt.getCompoundTag("coolantHot"));
		legacyUniversalCoolant = nbt.hasKey("legacyUniversalCoolant")
			? nbt.getBoolean("legacyUniversalCoolant") : true;
	}

	@Override
	public void writeToNBT(NBTTagCompound nbt) {
		super.writeToNBT(nbt);
		nbt.setBoolean("legacyUniversalCoolant", legacyUniversalCoolant);
		NBTTagCompound input = new NBTTagCompound();
		NBTTagCompound output = new NBTTagCompound();
		inputTank.writeToNBT(input);
		outputTank.writeToNBT(output);
		nbt.setTag("coolantInput", input);
		nbt.setTag("coolantHot", output);
	}

	@Override
	public Packet getDescriptionPacket() {
		NBTTagCompound nbt = new NBTTagCompound();
		writeToNBT(nbt);
		return new S35PacketUpdateTileEntity(xCoord, yCoord, zCoord, 0, nbt);
	}

	@Override
	public void onDataPacket(NetworkManager network, S35PacketUpdateTileEntity packet) {
		super.onDataPacket(network, packet);
		readFromNBT(packet.func_148857_g());
	}
}
