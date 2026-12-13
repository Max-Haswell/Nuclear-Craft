package nc.tile.machine;

import nc.NuclearCraft;
import nc.block.machine.BlockEnricher;
import nc.crafting.machine.EnricherRecipes;
import nc.crafting.machine.EnricherRecipes.EnricherRecipe;
import nc.util.NCDirty;
import net.minecraft.item.ItemStack;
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

/** Enricher: one dust/item plus a recipe-specific fluid input makes a fluid. */
public class TileEnricher extends TileMachineBase implements IFluidHandler {

	public static final int TANK_CAPACITY = 16000;

	public final FluidTank inputTank;
	public final FluidTank outputTank;
	public int inputFluid;
	public int outputFluid;

	private final EnricherRecipes enricherRecipes;
	protected long[] dirtyState;

	public TileEnricher() {
		// Upstream processor_time[15] = 600 ticks and processor_power[15] = 10 RF/t.
		super("enricher", 250000, 1, 0, true, true, 600, 6000,
			NuclearCraft.enricherSpeed, NuclearCraft.enricherEfficiency, EnricherRecipes.instance());
		inputTank = new FluidTank(TANK_CAPACITY);
		outputTank = new FluidTank(TANK_CAPACITY);
		enricherRecipes = EnricherRecipes.instance();
	}

	@Override
	public void updateEntity() {
		super.updateEntity();
		if (flag != flag1) {
			flag1 = flag;
			BlockEnricher.updateBlockState(flag, worldObj, xCoord, yCoord, zCoord);
		}
		inputFluid = inputTank.getFluidAmount();
		outputFluid = outputTank.getFluidAmount();
		if (worldObj.isRemote) {
			EnricherRecipe recipe = enricherRecipes.findRecipe(slots[0], inputTank.getFluid());
			if (recipe != null) {
				getProcessTime = Math.max(1D, Math.ceil(ProcessTime() * recipe.timeMultiplier() / speedUpgrade));
				getEnergyRequired = Math.ceil(speedUpgrade * (EnergyRequired() * recipe.powerMultiplier() / energyUpgrade));
			}
		}
		dirtyState = NCDirty.update(this, dirtyState, energyStorage.getEnergyStored(), cookTime,
			inputFluid, outputFluid, slots[0] == null ? 0 : slots[0].stackSize);
	}

	@Override
	public boolean canCook() {
		EnricherRecipe recipe = enricherRecipes.findRecipe(slots[0], inputTank.getFluid());
		if (recipe == null) {
			flag = false;
			return false;
		}

		FluidStack result = recipe.output();
		FluidStack stored = outputTank.getFluid();
		if (stored != null && !stored.isFluidEqual(result)) {
			flag = false;
			return false;
		}
		if (outputTank.getCapacity() - outputTank.getFluidAmount() < result.amount) {
			flag = false;
			return false;
		}

		getProcessTime = Math.max(1D, Math.ceil(ProcessTime() * recipe.timeMultiplier() / speedUpgrade));
		getEnergyRequired = Math.ceil(speedUpgrade * (EnergyRequired() * recipe.powerMultiplier() / energyUpgrade));
		if (cookTime >= getProcessTime) {
			flag = true;
			return true;
		}

		int energyPerTick = (int) Math.ceil(getEnergyRequired / getProcessTime);
		if (getEnergyRequired > energyStorage.getMaxEnergyStored() && cookTime <= 0
				&& energyStorage.getEnergyStored() < energyStorage.getMaxEnergyStored() - energyPerTick) {
			flag = false;
			return false;
		}
		if (getEnergyRequired < energyStorage.getMaxEnergyStored() && cookTime <= 0
				&& getEnergyRequired > energyStorage.getEnergyStored()) {
			flag = false;
			return false;
		}
		if (hasEnergy && energyStorage.getEnergyStored() < energyPerTick) {
			flag = false;
			return false;
		}
		flag = true;
		return true;
	}

	@Override
	public void cookItem() {
		EnricherRecipe recipe = enricherRecipes.findRecipe(slots[0], inputTank.getFluid());
		if (recipe == null || slots[0] == null) return;

		FluidStack requiredInput = recipe.input();
		FluidStack drained = inputTank.drain(requiredInput.amount, true);
		if (drained == null || drained.amount < requiredInput.amount) return;

		FluidStack result = recipe.output();
		outputTank.fill(result, true);
		slots[0].stackSize -= recipe.itemAmount();
		if (slots[0].stackSize <= 0) slots[0] = null;
		updateFluidState();
	}

	@Override
	public boolean isItemValidForSlot(int slot, ItemStack stack) {
		if (stack == null) return false;
		if (slot == inputSize) return isSpeedUpgrade(stack);
		if (slot == inputSize + 1) return isEnergyUpgrade(stack);
		return slot == 0 && enricherRecipes.isItemInput(stack);
	}

	@Override
	public int fill(ForgeDirection from, FluidStack resource, boolean doFill) {
		if (resource == null || resource.getFluid() == null || !canFill(from, resource.getFluid())) return 0;
		int accepted = inputTank.fill(resource, doFill);
		if (doFill && accepted > 0) updateFluidState();
		return accepted;
	}

	@Override
	public FluidStack drain(ForgeDirection from, FluidStack resource, boolean doDrain) {
		if (resource == null || outputTank.getFluid() == null || !outputTank.getFluid().isFluidEqual(resource)) return null;
		FluidStack drained = outputTank.drain(resource.amount, doDrain);
		if (doDrain && drained != null) updateFluidState();
		return drained;
	}

	@Override
	public FluidStack drain(ForgeDirection from, int maxDrain, boolean doDrain) {
		FluidStack drained = outputTank.drain(maxDrain, doDrain);
		if (doDrain && drained != null) updateFluidState();
		return drained;
	}

	@Override
	public boolean canFill(ForgeDirection from, Fluid fluid) {
		return enricherRecipes.isFluidInput(fluid);
	}

	@Override
	public boolean canDrain(ForgeDirection from, Fluid fluid) {
		return outputTank.getFluid() != null && outputTank.getFluid().getFluid() == fluid;
	}

	@Override
	public FluidTankInfo[] getTankInfo(ForgeDirection from) {
		return new FluidTankInfo[] {inputTank.getInfo(), outputTank.getInfo()};
	}

	private void updateFluidState() {
		inputFluid = inputTank.getFluidAmount();
		outputFluid = outputTank.getFluidAmount();
		markDirty();
		if (worldObj != null && !worldObj.isRemote) worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
	}

	@Override
	public void readFromNBT(NBTTagCompound nbt) {
		super.readFromNBT(nbt);
		readFluid(nbt);
	}

	@Override
	public void writeToNBT(NBTTagCompound nbt) {
		super.writeToNBT(nbt);
		writeFluid(nbt);
	}

	private void readFluid(NBTTagCompound nbt) {
		if (nbt.hasKey("inputTank")) inputTank.readFromNBT(nbt.getCompoundTag("inputTank"));
		if (nbt.hasKey("outputTank")) outputTank.readFromNBT(nbt.getCompoundTag("outputTank"));
		inputFluid = inputTank.getFluidAmount();
		outputFluid = outputTank.getFluidAmount();
	}

	private void writeFluid(NBTTagCompound nbt) {
		NBTTagCompound input = new NBTTagCompound();
		NBTTagCompound output = new NBTTagCompound();
		inputTank.writeToNBT(input);
		outputTank.writeToNBT(output);
		nbt.setTag("inputTank", input);
		nbt.setTag("outputTank", output);
	}

	@Override
	public Packet getDescriptionPacket() {
		NBTTagCompound nbt = new NBTTagCompound();
		nbt.setInteger("Energy", energyStorage.getEnergyStored());
		energy = energyStorage.getEnergyStored();
		writeSides(nbt);
		writeEnergy(nbt);
		writeFluid(nbt);
		return new S35PacketUpdateTileEntity(xCoord, yCoord, zCoord, 0, nbt);
	}

	@Override
	public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity packet) {
		super.onDataPacket(net, packet);
		readFluid(packet.func_148857_g());
	}
}
