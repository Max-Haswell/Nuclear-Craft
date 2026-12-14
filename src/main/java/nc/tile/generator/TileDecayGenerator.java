package nc.tile.generator;

import nc.block.generator.BlockDecayGenerator;
import nc.crafting.machine.DecayGeneratorRecipes;
import nc.crafting.recipe.MachineRecipe;
import nc.crafting.recipe.RecipeOutput;
import nc.util.NCDirty;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

/**
 * Inventory-based 1.7.10 adaptation of the 2.19d Decay Generator.
 *
 * Fuel-specific duration and RF/t come from the recipe/config arrays. The
 * input block decays into a separate output slot; a full energy buffer no
 * longer freezes radioactive decay, and cycle progress survives chunk unloads.
 */
public class TileDecayGenerator extends TileGeneratorInventory {

	/** Ticks remaining in the current decay cycle; 0 means no fuel is active. */
	public int decayTime;
	/** Full cycle duration for the GUI progress bar. */
	public int totalTime;
	/** Fuel identity captured when the current cycle starts. */
	public ItemStack current;

	/** Sub-RF/t output is carried forward so low-power isotopes average correctly. */
	private double fractionalPower;
	/** Previous tick state; mark the tile dirty only when persisted values change. */
	protected long[] dirtyState;

	public TileDecayGenerator() {
		super("decayGenerator", 40000, 2);
	}

	public void updateEntity() {
		super.updateEntity();
		if (worldObj == null) return;
		if (!worldObj.isRemote) {
			tickDecay();
			addEnergy();
		}
		energy = storage.getEnergyStored();
		if (flag != flag1) {
			flag1 = flag;
			BlockDecayGenerator.updateBlockState(flag, worldObj, xCoord, yCoord, zCoord);
		}
		dirtyState = NCDirty.update(this, dirtyState, storage.getEnergyStored(), decayTime, totalTime,
			slots[0] == null ? 0 : slots[0].stackSize, slots[1] == null ? 0 : slots[1].stackSize);
	}

	private void tickDecay() {
		if (slots[0] == null) {
			reset();
			return;
		}
		MachineRecipe recipe = recipeFor(slots[0]);
		if (recipe == null) {
			reset();
			return;
		}
		if (current == null || !current.isItemEqual(slots[0])) {
			current = slots[0].copy();
			current.stackSize = 1;
			totalTime = recipe.ticks() > 0 ? recipe.ticks() : DecayGeneratorRecipes.DEFAULT_TICKS;
			decayTime = totalTime;
		}

		// Unlike the upstream block-in-world conversion, this port has an item
		// output. Hold the last tick if that slot cannot accept the decay product.
		if (decayTime <= 1 && !canStoreRecipeOutput(recipe)) {
			flag = false;
			decayTime = 1;
			return;
		}

		// Decay continues even if the energy buffer is full. The generated RF
		// that cannot fit is discarded, as it is by the passive upstream unit.
		flag = true;
		storePower(DecayGeneratorRecipes.instance().powerFor(recipe));
		decayTime--;
		if (decayTime <= 0) decay(recipe);
	}

	private void storePower(double rate) {
		if (Double.isNaN(rate) || Double.isInfinite(rate) || rate <= 0D) return;
		double accumulated = fractionalPower + rate;
		if (Double.isNaN(accumulated) || Double.isInfinite(accumulated)) {
			fractionalPower = 0D;
			return;
		}
		int whole = accumulated >= Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) Math.floor(accumulated);
		fractionalPower = accumulated - whole;
		if (whole > 0) storage.receiveEnergy(whole, false);
	}

	private boolean canStoreRecipeOutput(MachineRecipe recipe) {
		for (RecipeOutput output : recipe.outputs()) {
			if (output.chance() <= 0F || output.stack() == null) continue;
			ItemStack product = output.stack();
			product.stackSize = output.amount();
			if (canAutoFeed(product)) continue;
			if (!canStoreOutput(product)) return false;
		}
		return true;
	}

	/** Continue a decay chain in-place when the last input becomes its next fuel. */
	private boolean canAutoFeed(ItemStack product) {
		return product != null && slots[0] != null && slots[0].stackSize == 1
			&& slots[1] == null && recipeFor(product) != null;
	}

	private boolean canStoreOutput(ItemStack product) {
		if (product == null || product.stackSize <= 0) return true;
		ItemStack existing = slots[1];
		if (existing == null) return product.stackSize <= Math.min(getInventoryStackLimit(), product.getMaxStackSize());
		return existing.isItemEqual(product) && ItemStack.areItemStackTagsEqual(existing, product)
			&& existing.stackSize + product.stackSize <= Math.min(getInventoryStackLimit(), existing.getMaxStackSize());
	}

	/** Legacy accessor retained for integrations that used the old fixed rate. */
	public int power() {
		MachineRecipe recipe = slots[0] == null ? null : recipeFor(slots[0]);
		double rate = DecayGeneratorRecipes.instance().powerFor(recipe);
		return rate >= Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) Math.round(Math.max(0D, rate));
	}

	private MachineRecipe recipeFor(ItemStack stack) {
		if (stack == null) return null;
		return DecayGeneratorRecipes.instance().findRecipe(new ItemStack[] {stack});
	}

	private void decay(MachineRecipe recipe) {
		if (slots[0] == null || recipe == null) {
			reset();
			return;
		}
		ItemStack[] products = recipe.results(worldObj.rand);
		ItemStack product = products.length > 0 ? products[0] : null;
		boolean autoFeed = canAutoFeed(product);
		if (product != null && !autoFeed && !canStoreOutput(product)) {
			decayTime = 1;
			return;
		}

		slots[0].stackSize--;
		if (slots[0].stackSize <= 0) slots[0] = null;
		if (product != null) {
			if (autoFeed) slots[0] = product.copy();
			else if (slots[1] == null) slots[1] = product.copy();
			else slots[1].stackSize += product.stackSize;
		}
		markDirty();
		reset();
	}

	public boolean isItemValidForSlot(int slot, ItemStack stack) {
		return slot == 0 && recipeFor(stack) != null;
	}

	public boolean canExtractItem(int slot, ItemStack stack, int side) {
		return slot == 1;
	}

	@Override
	public void readFromNBT(NBTTagCompound nbt) {
		super.readFromNBT(nbt);
		energy = storage.getEnergyStored();
		if (slots != null && slots.length > 0 && slots[0] != null
				&& nbt.hasKey("DecayTime", 3) && nbt.hasKey("DecayTotalTime", 3)) {
			MachineRecipe recipe = recipeFor(slots[0]);
			int savedTotal = nbt.getInteger("DecayTotalTime");
			int savedRemaining = nbt.getInteger("DecayTime");
			if (recipe != null && savedTotal > 0 && savedRemaining > 0 && savedRemaining <= savedTotal) {
				totalTime = savedTotal;
				decayTime = savedRemaining;
				current = slots[0].copy();
				current.stackSize = 1;
				double remainder = nbt.getDouble("DecayPowerRemainder");
				fractionalPower = !Double.isNaN(remainder) && !Double.isInfinite(remainder)
					&& remainder >= 0D && remainder < 1D ? remainder : 0D;
				return;
			}
		}
		reset();
	}

	@Override
	public void writeToNBT(NBTTagCompound nbt) {
		super.writeToNBT(nbt);
		nbt.setInteger("DecayTime", decayTime);
		nbt.setInteger("DecayTotalTime", totalTime);
		nbt.setDouble("DecayPowerRemainder", fractionalPower);
	}

	private void reset() {
		decayTime = 0;
		totalTime = 0;
		current = null;
		fractionalPower = 0D;
		flag = false;
	}
}
