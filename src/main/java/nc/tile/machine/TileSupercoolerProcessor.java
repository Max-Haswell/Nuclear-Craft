package nc.tile.machine;

import nc.NuclearCraft;
import nc.block.machine.BlockSupercoolerProcessor;
import nc.crafting.machine.SupercoolerProcessorRecipes;
import nc.crafting.machine.SupercoolerProcessorRecipes.FluidRecipe;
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

/** Жидкостный процессор Supercooler из NuclearCraft 2.19d. */
public class TileSupercoolerProcessor extends TileMachineBase implements IFluidHandler {

	public static final int TANK_CAPACITY = 16000;

	public final FluidTank inputTank;
	public final FluidTank outputTank;
	/** Объёмы для клиентского GUI; сами fluid stacks синхронизируются NBT-пакетом. */
	public int inputFluid;
	public int outputFluid;

	private final SupercoolerProcessorRecipes fluidRecipes;
	protected long[] dirtyState;

	public TileSupercoolerProcessor() {
		super("supercooler", 250000, 1, 1, true, true, 200, 8000,
			NuclearCraft.supercoolerProcessorSpeed, NuclearCraft.supercoolerProcessorEfficiency,
			SupercoolerProcessorRecipes.instance());
		inputTank = new FluidTank(TANK_CAPACITY);
		outputTank = new FluidTank(TANK_CAPACITY);
		fluidRecipes = SupercoolerProcessorRecipes.instance();
	}

	@Override
	public void updateEntity() {
		super.updateEntity();
		if (flag != flag1) {
			flag1 = flag;
			BlockSupercoolerProcessor.updateBlockState(flag, worldObj, xCoord, yCoord, zCoord);
		}
		inputFluid = inputTank.getFluidAmount();
		outputFluid = outputTank.getFluidAmount();
		// TileMachineBase resets the default duration every client tick; restore
		// the active recipe duration locally so the progress bar stays accurate.
		if (worldObj.isRemote) {
			FluidRecipe recipe = fluidRecipes.findFluidRecipe(inputTank.getFluid());
			if (recipe != null) {
				getProcessTime = Math.max(1D, Math.ceil(ProcessTime() * recipe.timeMultiplier() / speedUpgrade));
			}
		}
		dirtyState = NCDirty.update(this, dirtyState, energyStorage.getEnergyStored(), cookTime,
			inputFluid, outputFluid, slots[1] == null ? 0 : slots[1].stackSize);
	}

	@Override
	public boolean canCook() {
		FluidRecipe currentRecipe = fluidRecipes.findFluidRecipe(inputTank.getFluid());
		if (currentRecipe == null) {
			flag = false;
			return false;
		}

		FluidStack requiredInput = currentRecipe.input();
		if (inputTank.getFluidAmount() < requiredInput.amount) {
			flag = false;
			return false;
		}

		FluidStack fluidResult = currentRecipe.fluidOutput();
		if (fluidResult != null) {
			FluidStack stored = outputTank.getFluid();
			if (stored != null && !stored.isFluidEqual(fluidResult)) {
				flag = false;
				return false;
			}
			if (outputTank.getCapacity() - outputTank.getFluidAmount() < fluidResult.amount) {
				flag = false;
				return false;
			}
		} else {
			ItemStack itemResult = currentRecipe.itemOutput();
			ItemStack stored = slots[inputSize];
			if (itemResult == null) {
				flag = false;
				return false;
			}
			if (stored != null && (!stored.isItemEqual(itemResult)
					|| stored.stackSize + itemResult.stackSize > stored.getMaxStackSize())) {
				flag = false;
				return false;
			}
		}

		getProcessTime = Math.max(1D, Math.ceil(ProcessTime() * currentRecipe.timeMultiplier() / speedUpgrade));
		getEnergyRequired = Math.ceil(speedUpgrade * (EnergyRequired() * currentRecipe.powerMultiplier() / energyUpgrade));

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
		FluidRecipe recipe = fluidRecipes.findFluidRecipe(inputTank.getFluid());
		if (recipe == null) return;
		FluidStack requiredInput = recipe.input();
		if (inputTank.drain(requiredInput.amount, true) == null) return;

		FluidStack fluidResult = recipe.fluidOutput();
		if (fluidResult != null) {
			outputTank.fill(fluidResult, true);
		} else {
			ItemStack itemResult = recipe.itemOutput();
			if (itemResult != null) {
				int outputSlot = inputSize;
				if (slots[outputSlot] == null) slots[outputSlot] = itemResult.copy();
				else if (slots[outputSlot].isItemEqual(itemResult)) slots[outputSlot].stackSize += itemResult.stackSize;
			}
		}
		updateFluidState();
	}

	/** Жидкости идут через баки; предметные слоты нужны только для льда и апгрейдов. */
	@Override
	public boolean isItemValidForSlot(int slot, ItemStack stack) {
		if (stack == null) return false;
		if (slot == inputSize + outputSize) return TileMachineBase.isSpeedUpgrade(stack);
		if (slot == inputSize + outputSize + 1) return TileMachineBase.isEnergyUpgrade(stack);
		return false;
	}

	@Override
	public int fill(ForgeDirection from, FluidStack resource, boolean doFill) {
		if (resource == null || !canFill(from, resource.getFluid())) return 0;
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
		return fluidRecipes.isFluidInput(fluid);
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
