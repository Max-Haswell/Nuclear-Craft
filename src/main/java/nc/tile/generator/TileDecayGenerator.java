package nc.tile.generator;

import nc.NuclearCraft;
import nc.block.generator.BlockDecayGenerator;
import nc.crafting.machine.DecayGeneratorRecipes;
import nc.crafting.recipe.MachineRecipe;
import nc.util.NCDirty;
import net.minecraft.item.ItemStack;

/**
 * Генератор распада (Decay Generator) из NuclearCraft 2.19d.
 *
 * В 2.19d он ставится на блок топлива и медленно превращает его в продукт
 * распада, всё это время отдавая RF. В 1.7.10 блоков-«топливо под машиной»
 * нет, поэтому генератор работает с собственным слотом: положил блок тория —
 * через время он станет блоком свинца, а машина тем временем выдаёт энергию.
 *
 * Длительность превращения хранится в самом рецепте
 * ({@link MachineRecipe#ticks()}), поэтому у разных топлив она разная.
 */
public class TileDecayGenerator extends TileGeneratorInventory {
	
	/** Сколько тиков осталось до распада; 0 — ждём топливо. */
	public int decayTime;
	/** Полная длительность цикла — нужна для полоски в GUI. */
	public int totalTime;
	/** Топливо, для которого сейчас идёт распад. */
	public ItemStack current;
	
	public TileDecayGenerator() {
		super("decayGenerator", 40000, 1);
	}
	
	/** Значения предыдущего тика — чтобы не помечать блок изменённым зря. */
	protected long[] dirtyState;
	
	public void updateEntity() {
		super.updateEntity();
		if (!worldObj.isRemote) {
			tickDecay();
			addEnergy();
		}
		if (flag != flag1) {
			flag1 = flag;
			BlockDecayGenerator.updateBlockState(flag, worldObj, xCoord, yCoord, zCoord);
		}
		dirtyState = NCDirty.update(this, dirtyState, storage.getEnergyStored(), decayTime);
	}
	
	private void tickDecay() {
		if (slots[0] == null) {
			reset();
			return;
		}
		if (current == null || !current.isItemEqual(slots[0])) {
			MachineRecipe recipe = recipeFor(slots[0]);
			if (recipe == null) {
				reset();
				return;
			}
			current = slots[0].copy();
			current.stackSize = 1;
			totalTime = recipe.ticks() > 0 ? recipe.ticks() : DecayGeneratorRecipes.DEFAULT_TICKS;
			decayTime = totalTime;
		}
		if (storage.getEnergyStored() >= storage.getMaxEnergyStored()) {
			flag = false;
			return;
		}
		flag = true;
		storage.receiveEnergy(power(), false);
		decayTime--;
		if (decayTime <= 0) {
			decay();
		}
	}
	
	/** Мощность генератора читается из конфига. */
	public int power() {
		return Math.max(1, NuclearCraft.decayGeneratorRF);
	}
	
	private MachineRecipe recipeFor(ItemStack stack) {
		if (stack == null) return null;
		return DecayGeneratorRecipes.instance().findRecipe(new ItemStack[] {stack});
	}
	
	/** Блок топлива превращается в продукт распада. */
	private void decay() {
		MachineRecipe recipe = recipeFor(slots[0]);
		ItemStack product = null;
		if (recipe != null) {
			ItemStack[] out = recipe.results(worldObj.rand);
			if (out.length > 0) product = out[0];
		}
		slots[0].stackSize--;
		if (slots[0].stackSize <= 0) slots[0] = null;
		if (product == null) {
			reset();
			return;
		}
		if (slots[0] == null) {
			slots[0] = product.copy();
			reset();
		} else if (slots[0].isItemEqual(product) && slots[0].stackSize < slots[0].getMaxStackSize()) {
			slots[0].stackSize += product.stackSize;
			reset();
		} else {
			// Продукт не влезает в слот — отдаём его в мир рядом с машиной,
			// чтобы распад не пропадал впустую.
			net.minecraft.entity.item.EntityItem drop = new net.minecraft.entity.item.EntityItem(worldObj,
				xCoord + 0.5D, yCoord + 0.7D, zCoord + 0.5D, product.copy());
			worldObj.spawnEntityInWorld(drop);
			reset();
		}
	}
	
	public boolean isItemValidForSlot(int slot, ItemStack stack) {
		return slot == 0 && recipeFor(stack) != null;
	}
	
	public boolean canExtractItem(int slot, ItemStack stack, int side) {
		return false;
	}
	
	private void reset() {
		decayTime = 0;
		totalTime = 0;
		current = null;
		flag = false;
	}
}
