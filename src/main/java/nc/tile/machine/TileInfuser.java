package nc.tile.machine;

import nc.NuclearCraft;
import nc.block.machine.BlockInfuser;
import nc.crafting.machine.InfuserRecipes;
import nc.crafting.machine.InfuserRecipes.FluidRecipe;
import nc.util.NCDirty;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTankInfo;

/** Жидкостный инфузер 2.19d с объёмом и жидкостью, заданными рецептом. */
public class TileInfuser extends TileMachineFluidIn {

	private final InfuserRecipes infuserRecipes;
	/** Значения предыдущего тика — чтобы не помечать блок изменённым зря. */
	protected long[] dirtyState;

	public TileInfuser() {
		super("infuser", 250000, 16000, 1, 1, true, true, 400, 16000,
			FluidRegistry.WATER, 1000, NuclearCraft.infuserSpeed, NuclearCraft.infuserEfficiency,
			InfuserRecipes.instance());
		infuserRecipes = InfuserRecipes.instance();
	}

	@Override
	public void updateEntity() {
		super.updateEntity();
		int currentFluid = tank.getFluidAmount();
		if (fluid != currentFluid) {
			fluid = currentFluid;
			if (worldObj != null && !worldObj.isRemote) worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
		}
		if (flag != flag1) {
			flag1 = flag;
			BlockInfuser.updateBlockState(flag, worldObj, xCoord, yCoord, zCoord);
		}
		dirtyState = NCDirty.update(this, dirtyState, energyStorage.getEnergyStored(), cookTime, currentFluid);
	}

	@Override
	public boolean canCook() {
		FluidRecipe recipe = infuserRecipes.findFluidRecipe(slots[0], tank.getFluid());
		if (recipe == null) {
			flag = false;
			return false;
		}

		FluidStack requiredFluid = recipe.input();
		fluidAmount = requiredFluid.amount;
		fluidType = requiredFluid.getFluid();
		if (tank.getFluidAmount() < fluidAmount) {
			flag = false;
			return false;
		}

		ItemStack output = recipe.output();
		ItemStack stored = slots[inputSize];
		if (stored != null && (!stored.isItemEqual(output)
				|| stored.stackSize + output.stackSize > stored.getMaxStackSize())) {
			flag = false;
			return false;
		}

		getProcessTime = Math.max(1D,
			Math.ceil(ProcessTime() * recipe.timeMultiplier() / speedUpgrade));
		getEnergyRequired = Math.ceil(speedUpgrade
			* (EnergyRequired() * recipe.powerMultiplier() / energyUpgrade));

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
		FluidRecipe recipe = infuserRecipes.findFluidRecipe(slots[0], tank.getFluid());
		if (recipe == null) return;
		ItemStack output = recipe.output();
		int outputSlot = inputSize;
		if (slots[outputSlot] == null) {
			slots[outputSlot] = output.copy();
		} else if (slots[outputSlot].isItemEqual(output)) {
			slots[outputSlot].stackSize += output.stackSize;
		}

		int consumed = recipe.itemAmount(slots[0]);
		slots[0].stackSize -= consumed;
		if (slots[0].stackSize <= 0) slots[0] = null;
	}

	@Override
	public boolean canFill(ForgeDirection from, Fluid fluid) {
		return infuserRecipes.isFluidInput(fluid);
	}

	@Override
	public int fill(ForgeDirection from, FluidStack resource, boolean doFill) {
		if (resource == null || !canFill(from, resource.getFluid())) return 0;
		int accepted = tank.fill(resource, doFill);
		if (doFill && accepted > 0) {
			fluid = tank.getFluidAmount();
			markDirty();
			if (worldObj != null && !worldObj.isRemote) worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
		}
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
	public boolean canDrain(ForgeDirection from, Fluid fluid) {
		return false;
	}

	@Override
	public FluidTankInfo[] getTankInfo(ForgeDirection from) {
		return new FluidTankInfo[] {tank.getInfo()};
	}

	@Override
	public void readFromNBT(NBTTagCompound nbt) {
		super.readFromNBT(nbt);
		fluid = tank.getFluidAmount();
	}
}
