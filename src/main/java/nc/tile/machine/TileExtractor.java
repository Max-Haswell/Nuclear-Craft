package nc.tile.machine;

import nc.NuclearCraft;
import nc.block.machine.BlockExtractor;
import nc.crafting.machine.ExtractorRecipes;
import nc.crafting.machine.ExtractorRecipes.FluidOutputRecipe;
import nc.util.NCDirty;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

/** 2.19d Extractor with item and fluid outputs. */
public class TileExtractor extends TileMachineFluidOut {

	public static final int TANK_CAPACITY = 16000;
	protected long[] dirtyState;

	public TileExtractor() {
		super("extractor", 250000, TANK_CAPACITY, 1, 1, true, false, 2400, 24000,
			null, 0, NuclearCraft.extractorSpeed, NuclearCraft.extractorEfficiency, ExtractorRecipes.instance());
	}

	@Override
	public void updateEntity() {
		upgradeSpeed();
		upgradeEnergy();
		updateRecipeStats();

		if (!worldObj.isRemote) {
			if (canCook()) {
				cookTime++;
				energyStorage.extractEnergy((int) Math.ceil(getEnergyRequired / getProcessTime), false);
				if (cookTime >= getProcessTime) {
					FluidOutputRecipe recipe = currentFluidRecipe();
					FluidStack fluidOutput = recipe == null ? null : recipe.fluidOutput();
					cookTime = 0;
					cookItem();
					if (fluidOutput != null) tank.fill(fluidOutput, true);
					markDirty();
					worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
				}
			} else {
				cookTime = 0;
			}
		}

		if (flag != flag1) {
			flag1 = flag;
			BlockExtractor.updateBlockState(flag, worldObj, xCoord, yCoord, zCoord);
		}
		fluid = tank.getFluidAmount();
		dirtyState = NCDirty.update(this, dirtyState, energyStorage.getEnergyStored(), cookTime,
			tank.getFluidAmount(), slots[0] == null ? 0 : slots[0].stackSize,
			slots[1] == null ? 0 : slots[1].stackSize);
	}

	@Override
	public boolean canCook() {
		for (int i = 0; i < inputSize; i++) {
			if (slots[i] == null) {
				flag = false;
				return false;
			}
		}

		ItemStack[] output = getOutput(inputs());
		if (output == null || output.length != outputSize) {
			flag = false;
			return false;
		}
		for (int i = 0; i < outputSize; i++) {
			if (output[i] == null) {
				flag = false;
				return false;
			}
			ItemStack stored = slots[inputSize + i];
			if (stored != null && (!stored.isItemEqual(output[i])
					|| stored.stackSize + output[i].stackSize > stored.getMaxStackSize())) {
				flag = false;
				return false;
			}
		}

		FluidOutputRecipe recipe = currentFluidRecipe();
		FluidStack fluidOutput = recipe == null ? null : recipe.fluidOutput();
		if (fluidOutput != null) {
			FluidStack stored = tank.getFluid();
			if (stored != null && !stored.isFluidEqual(fluidOutput)) {
				flag = false;
				return false;
			}
			if (tank.getCapacity() - tank.getFluidAmount() < fluidOutput.amount) {
				flag = false;
				return false;
			}
		}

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

	private FluidOutputRecipe currentFluidRecipe() {
		return ExtractorRecipes.instance().findFluidOutputRecipe(inputs());
	}

	private void updateRecipeStats() {
		FluidOutputRecipe recipe = currentFluidRecipe();
		if (recipe == null) {
			// Legacy 1.7.10 cooler recovery stays fast and free, as it was before
			// the 2.19d Extractor recipes were added.
			hasEnergy = false;
			double legacyTime = 200D * (100D / speedMod);
			getProcessTime = Math.max(1D, Math.ceil(hasUpgrades ? legacyTime / speedUpgrade : legacyTime));
			getEnergyRequired = 0D;
			return;
		}

		hasEnergy = true;
		double processTime = ProcessTime() * recipe.timeMultiplier();
		getProcessTime = Math.max(1D, Math.ceil(hasUpgrades ? processTime / speedUpgrade : processTime));
		double requiredEnergy = EnergyRequired() * recipe.powerMultiplier();
		getEnergyRequired = Math.max(0D, Math.ceil(hasUpgrades
			? speedUpgrade * (requiredEnergy / energyUpgrade) : requiredEnergy));
	}
}
