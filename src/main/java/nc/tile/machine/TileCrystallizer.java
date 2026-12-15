package nc.tile.machine;

import nc.NuclearCraft;
import nc.block.machine.BlockCrystallizer;
import nc.crafting.machine.CrystallizerRecipes;
import nc.crafting.machine.CrystallizerRecipes.FluidRecipe;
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

/**
 * Crystallizer processor. Keeps the legacy item-input recipes and also accepts
 * the 2.19d solution recipes through a dedicated fluid input tank.
 */
public class TileCrystallizer extends TileMachineBase implements IFluidHandler {

	public static final int TANK_CAPACITY = 16000;

	public final FluidTank inputTank;
	public int inputFluid;

	private final CrystallizerRecipes crystallizerRecipes;
	protected long[] dirtyState;

	public TileCrystallizer() {
		super("crystallizer", 250000, 1, 1, true, true, 400, 16000,
			NuclearCraft.crystallizerSpeed, NuclearCraft.crystallizerEfficiency, CrystallizerRecipes.instance());
		inputTank = new FluidTank(TANK_CAPACITY);
		crystallizerRecipes = CrystallizerRecipes.instance();
	}

	@Override
	public void updateEntity() {
		super.updateEntity();
		if (flag != flag1) {
			flag1 = flag;
			BlockCrystallizer.updateBlockState(flag, worldObj, xCoord, yCoord, zCoord);
		}
		inputFluid = inputTank.getFluidAmount();
		if (worldObj.isRemote) {
			FluidRecipe recipe = crystallizerRecipes.findFluidRecipe(inputTank.getFluid());
			if (recipe != null) {
				getProcessTime = Math.max(1D, Math.ceil(ProcessTime() * recipe.timeMultiplier() / speedUpgrade));
				getEnergyRequired = Math.ceil(speedUpgrade * (EnergyRequired() * recipe.powerMultiplier() / energyUpgrade));
			}
		}
		dirtyState = NCDirty.update(this, dirtyState, energyStorage.getEnergyStored(), cookTime,
			inputFluid, slots[0] == null ? 0 : slots[0].stackSize,
			slots[1] == null ? 0 : slots[1].stackSize);
	}

	@Override
	public boolean canCook() {
		FluidRecipe fluidRecipe = crystallizerRecipes.findFluidRecipe(inputTank.getFluid());
		if (fluidRecipe != null) return canCookFluidRecipe(fluidRecipe);
		return super.canCook();
	}

	/** Radiation emitted only while the corresponding fluid recipe is running. */
	public double activeRecipeRadiation() {
		if (worldObj == null || worldObj.isRemote || !flag) return 0D;
		FluidRecipe recipe = crystallizerRecipes.findFluidRecipe(inputTank.getFluid());
		return recipe == null ? 0D : recipe.radiation() * speedUpgrade;
	}

	private boolean canCookFluidRecipe(FluidRecipe recipe) {
		ItemStack result = recipe.output();
		ItemStack stored = slots[inputSize];
		if (stored != null && (!stored.isItemEqual(result)
				|| stored.stackSize + result.stackSize > stored.getMaxStackSize())) {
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
		FluidRecipe recipe = crystallizerRecipes.findFluidRecipe(inputTank.getFluid());
		if (recipe == null) {
			super.cookItem();
			return;
		}

		FluidStack required = recipe.input();
		FluidStack drained = inputTank.drain(required.amount, true);
		if (drained == null || drained.amount < required.amount) return;
		ItemStack result = recipe.output();
		if (slots[inputSize] == null) slots[inputSize] = result.copy();
		else if (slots[inputSize].isItemEqual(result)) slots[inputSize].stackSize += result.stackSize;
		updateFluidState();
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
		return null;
	}

	@Override
	public FluidStack drain(ForgeDirection from, int maxDrain, boolean doDrain) {
		return null;
	}

	@Override
	public boolean canFill(ForgeDirection from, Fluid fluid) {
		return crystallizerRecipes.isFluidInput(fluid);
	}

	@Override
	public boolean canDrain(ForgeDirection from, Fluid fluid) {
		return false;
	}

	@Override
	public FluidTankInfo[] getTankInfo(ForgeDirection from) {
		return new FluidTankInfo[] {inputTank.getInfo()};
	}

	private void updateFluidState() {
		inputFluid = inputTank.getFluidAmount();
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
		inputFluid = inputTank.getFluidAmount();
	}

	private void writeFluid(NBTTagCompound nbt) {
		NBTTagCompound input = new NBTTagCompound();
		inputTank.writeToNBT(input);
		nbt.setTag("inputTank", input);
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
