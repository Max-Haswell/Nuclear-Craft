package nc.tile.machine;

import nc.NuclearCraft;
import nc.block.machine.BlockDissolver;
import nc.crafting.machine.DissolverRecipes;
import nc.crafting.machine.DissolverRecipes.DissolverFluidRecipe;
import nc.util.NCDirty;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.FluidTankInfo;

/** Dissolver: item + recipe fluid input -> a real fluid product. */
public class TileDissolver extends TileMachineFluidIn {
	public static final int OUTPUT_TANK_CAPACITY = 16000;

	public final FluidTank outputTank;
	public int outputFluid;
	private final DissolverRecipes dissolverRecipes;
	protected long[] dirtyState;

	public TileDissolver() {
		super("dissolver", 250000, 16000, 1, 1, true, true, 400, 16000,
			FluidRegistry.WATER, 1000, NuclearCraft.dissolverSpeed,
			NuclearCraft.dissolverEfficiency, DissolverRecipes.instance());
		outputTank = new FluidTank(OUTPUT_TANK_CAPACITY);
		dissolverRecipes = DissolverRecipes.instance();
	}

	@Override
	public void updateEntity() {
		super.updateEntity();
		if (flag != flag1) {
			flag1 = flag;
			BlockDissolver.updateBlockState(flag, worldObj, xCoord, yCoord, zCoord);
		}
		fluid = tank.getFluidAmount();
		outputFluid = outputTank.getFluidAmount();
		dirtyState = NCDirty.update(this, dirtyState, energyStorage.getEnergyStored(), cookTime,
			tank.getFluidAmount(), outputFluid, slots[0] == null ? 0 : slots[0].stackSize);
	}

	@Override
	public boolean canCook() {
		DissolverFluidRecipe recipe = itemFluidRecipe();
		if (recipe == null) {
			fluidType = FluidRegistry.WATER;
			fluidAmount = 1000;
			return super.canCook();
		}

		FluidStack requiredInput = recipe.input();
		fluidType = requiredInput.getFluid();
		fluidAmount = requiredInput.amount;
		FluidStack storedInput = tank.getFluid();
		if (storedInput == null || !requiredInput.isFluidEqual(storedInput)
				|| storedInput.amount < requiredInput.amount) {
			flag = false;
			return false;
		}

		FluidStack result = recipe.output();
		FluidStack storedOutput = outputTank.getFluid();
		if (storedOutput != null && !storedOutput.isFluidEqual(result)) {
			flag = false;
			return false;
		}
		if (outputTank.getCapacity() - outputTank.getFluidAmount() < result.amount) {
			flag = false;
			return false;
		}

		updateRecipeStats(recipe);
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
		DissolverFluidRecipe recipe = itemFluidRecipe();
		if (recipe == null) {
			super.cookItem();
			return;
		}
		ItemStack input = slots[0];
		if (input == null || input.stackSize < recipe.itemAmount()) return;
		FluidStack result = recipe.output();
		if (outputTank.fill(result, true) != result.amount) return;
		input.stackSize -= recipe.itemAmount();
		if (input.stackSize <= 0) slots[0] = null;
		outputFluid = outputTank.getFluidAmount();
		markFluidState();
	}

	private DissolverFluidRecipe itemFluidRecipe() {
		return dissolverRecipes.findFluidRecipe(slots == null || slots.length == 0 ? null : slots[0]);
	}

	private void updateRecipeStats(DissolverFluidRecipe recipe) {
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

	@Override
	public boolean canFill(ForgeDirection from, Fluid fluid) {
		return fluid == FluidRegistry.WATER || dissolverRecipes.isFluidInput(fluid);
	}

	@Override
	public FluidStack drain(ForgeDirection from, FluidStack resource, boolean doDrain) {
		if (resource == null || outputTank.getFluid() == null || !outputTank.getFluid().isFluidEqual(resource)) return null;
		FluidStack drained = outputTank.drain(resource.amount, doDrain);
		if (doDrain && drained != null) markFluidState();
		return drained;
	}

	@Override
	public FluidStack drain(ForgeDirection from, int maxDrain, boolean doDrain) {
		FluidStack drained = outputTank.drain(maxDrain, doDrain);
		if (doDrain && drained != null) markFluidState();
		return drained;
	}

	@Override
	public boolean canDrain(ForgeDirection from, Fluid fluid) {
		return fluid != null && outputTank.getFluid() != null && outputTank.getFluid().getFluid() == fluid;
	}

	@Override
	public FluidTankInfo[] getTankInfo(ForgeDirection from) {
		return new FluidTankInfo[] {tank.getInfo(), outputTank.getInfo()};
	}

	private void markFluidState() {
		fluid = tank.getFluidAmount();
		outputFluid = outputTank.getFluidAmount();
		markDirty();
		if (worldObj != null && !worldObj.isRemote) worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
	}

	@Override
	public void readFromNBT(NBTTagCompound nbt) {
		super.readFromNBT(nbt);
		if (nbt.hasKey("outputTank")) outputTank.readFromNBT(nbt.getCompoundTag("outputTank"));
		outputFluid = outputTank.getFluidAmount();
	}

	@Override
	public void writeToNBT(NBTTagCompound nbt) {
		super.writeToNBT(nbt);
		NBTTagCompound output = new NBTTagCompound();
		outputTank.writeToNBT(output);
		nbt.setTag("outputTank", output);
	}
}
