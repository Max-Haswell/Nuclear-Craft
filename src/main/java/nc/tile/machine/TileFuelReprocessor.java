package nc.tile.machine;

import java.util.Random;

import nc.NuclearCraft;
import nc.block.machine.BlockFuelReprocessor;
import nc.crafting.machine.FuelReprocessorRecipes;
import nc.crafting.recipe.MachineRecipe;
import nc.crafting.recipe.RecipeOutput;
import nc.util.NCDirty;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

/**
 * Eight-output spent-fuel reprocessor ported from NuclearCraft 2.19d.
 *
 * The base machine still owns RF, upgrade and tick handling. This tile supplies
 * capacity-aware output checks and rolls the two per-item waste streams before
 * consuming one depleted fuel cell.
 */
public class TileFuelReprocessor extends TileMachineBase {

	public TileFuelReprocessor() {
		super("fuelReprocessor", 250000, 1, 8, true, true, 300, 12000,
			NuclearCraft.fuelReprocessorSpeed, NuclearCraft.fuelReprocessorEfficiency, FuelReprocessorRecipes.instance());
	}

	@Override
	public boolean canCook() {
		for (int i = 0; i < inputSize; i++) {
			if (slots[i] == null) {
				flag = false;
				return false;
			}
		}

		MachineRecipe recipe = recipes.findRecipe(inputs());
		if (recipe == null || recipe.outputs().size() != outputSize || !canFitOutputs(recipe)) {
			flag = false;
			return false;
		}
		if (cookTime >= getProcessTime) {
			flag = true;
			return true;
		}
		if (!hasEnoughEnergy()) {
			flag = false;
			return false;
		}
		flag = true;
		return true;
	}

	/** Check each maximum possible result in its corresponding output slot. */
	private boolean canFitOutputs(MachineRecipe recipe) {
		for (int i = 0; i < outputSize; i++) {
			RecipeOutput output = recipe.outputs().get(i);
			if (output == null || output.chance() <= 0F || output.amount() <= 0) continue;
			ItemStack result = output.stack();
			if (result == null) continue;
			result.stackSize = output.amount();
			int slotLimit = Math.min(getInventoryStackLimit(), result.getMaxStackSize());
			if (result.stackSize > slotLimit) return false;

			ItemStack current = slots[inputSize + i];
			if (current != null && (!current.isItemEqual(result)
					|| !ItemStack.areItemStackTagsEqual(current, result)
					|| current.stackSize > slotLimit - result.stackSize)) {
				return false;
			}
		}
		return true;
	}

	/** Match TileMachineBase's per-tick energy gate for this custom output path. */
	private boolean hasEnoughEnergy() {
		int energyPerTick = (int) Math.ceil(getEnergyRequired / Math.max(1D, getProcessTime));
		if (getEnergyRequired > energyStorage.getMaxEnergyStored() && cookTime <= 0
				&& energyStorage.getEnergyStored() < energyStorage.getMaxEnergyStored() - energyPerTick) return false;
		if (getEnergyRequired < energyStorage.getMaxEnergyStored() && cookTime <= 0
				&& getEnergyRequired > energyStorage.getEnergyStored()) return false;
		if (hasEnergy && energyStorage.getEnergyStored() < energyPerTick) return false;
		return !hasEnergy || energyStorage.getEnergyStored() > 0;
	}

	@Override
	public void cookItem() {
		if (worldObj == null || worldObj.isRemote) return;
		MachineRecipe recipe = recipes.findRecipe(inputs());
		if (recipe == null || recipe.outputs().size() != outputSize || !canFitOutputs(recipe)) return;

		Random random = worldObj.rand == null ? new Random() : worldObj.rand;
		for (int i = 0; i < outputSize; i++) {
			RecipeOutput output = recipe.outputs().get(i);
			if (output == null || output.stack() == null) continue;
			ItemStack result = output.roll(random);
			if (result == null) continue;
			int slot = inputSize + i;
			if (slots[slot] == null) {
				slots[slot] = result.copy();
			} else {
				slots[slot].stackSize += result.stackSize;
			}
		}

		for (int i = 0; i < inputSize; i++) {
			if (slots[i] == null) continue;
			slots[i].stackSize -= 1;
			if (slots[i].stackSize <= 0) slots[i] = null;
		}
		markDirty();
	}

	/** Move the two legacy upgrade slots behind the eight output slots in old saves. */
	@Override
	public void readFromNBT(NBTTagCompound nbt) {
		NBTTagCompound data = (NBTTagCompound) nbt.copy();
		if (!data.hasKey("fuelReprocessorOutputSlots")) {
			NBTTagList savedItems = data.getTagList("Items", 10);
			NBTTagList migratedItems = new NBTTagList();
			for (int i = 0; i < savedItems.tagCount(); i++) {
				NBTTagCompound item = (NBTTagCompound) savedItems.getCompoundTagAt(i).copy();
				int slot = item.getByte("Slot");
				if (slot == 5) item.setByte("Slot", (byte) 9);
				else if (slot == 6) item.setByte("Slot", (byte) 10);
				migratedItems.appendTag(item);
			}
			data.setTag("Items", migratedItems);
		}
		super.readFromNBT(data);
	}

	@Override
	public void writeToNBT(NBTTagCompound nbt) {
		super.writeToNBT(nbt);
		nbt.setInteger("fuelReprocessorOutputSlots", outputSize);
	}

	/** Previous-tick state, to avoid marking the tile dirty without changes. */
	protected long[] dirtyState;

	@Override
	public void updateEntity() {
		super.updateEntity();
		if (flag != flag1) {
			flag1 = flag;
			BlockFuelReprocessor.updateBlockState(flag, worldObj, xCoord, yCoord, zCoord);
		}
		dirtyState = NCDirty.update(this, dirtyState, energyStorage.getEnergyStored(), cookTime);
	}
}
