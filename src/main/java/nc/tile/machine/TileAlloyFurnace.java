package nc.tile.machine;

import nc.NuclearCraft;
import nc.block.machine.BlockAlloyFurnace;
import nc.crafting.machine.AlloyFurnaceRecipes;
import nc.crafting.recipe.MachineRecipe;
import nc.crafting.recipe.RecipeInput;
import nc.util.NCDirty;
import net.minecraft.item.ItemStack;

/**
 * Плавильная печь (Alloy Furnace) из NuclearCraft 2.19d.
 *
 * Сплавляет два предмета в один. В 2.19d машина работала на топливе; здесь,
 * как и остальные машины этого порта, она питается RF — иначе пришлось бы
 * дублировать топливную логику и слоты под топливо, а интерфейс разошёлся бы
 * с остальными машинами мода.
 *
 * Каркас общий ({@link TileMachineBase}): энергия, апгрейды, авто-вывод и
 * сохранение в NBT работают так же, как у соседей.
 */
public class TileAlloyFurnace extends TileMachineBase {
	
	public TileAlloyFurnace() {
		super("alloyFurnace", 250000, 2, 1, true, true, 200, 8000,
			NuclearCraft.alloyFurnaceSpeed, NuclearCraft.alloyFurnaceEfficiency, AlloyFurnaceRecipes.instance());
	}
	
	/** Значения предыдущего тика — чтобы не помечать блок изменённым зря. */
	protected long[] dirtyState;
	
	public void updateEntity() {
		super.updateEntity();
		if (flag != flag1) {
			flag1 = flag;
			BlockAlloyFurnace.updateBlockState(flag, worldObj, xCoord, yCoord, zCoord);
		}
		// Помечаем изменённым только при реальном изменении данных
		dirtyState = NCDirty.update(this, dirtyState, energyStorage.getEnergyStored(), cookTime);
	}
	
	/**
	 * Расход предметов по найденному рецепту, а не по перебору выходов.
	 *
	 * Каждый сплав записан в обоих порядках слотов (олово-медь и медь-олово),
	 * поэтому у двух рецептов одинаковый выход. Базовый {@code cookItem()}
	 * ищет вход по выходу и может взять «зеркальную» запись — тогда из слота
	 * списалось бы чужое количество. Здесь берётся именно тот рецепт, который
	 * совпал по содержимому слотов.
	 */
	@Override
	public void cookItem() {
		ItemStack[] input = inputs();
		MachineRecipe recipe = recipes.findRecipe(input);
		ItemStack[] output = getOutput(input);
		for (int j = 0; j < outputSize; j++) {
			if (output == null || output[j] == null) continue;
			if (this.slots[j + inputSize] == null) {
				this.slots[j + inputSize] = output[j].copy();
			} else if (this.slots[j + inputSize].isItemEqual(output[j])) {
				this.slots[j + inputSize].stackSize += output[j].stackSize;
			}
		}
		for (int i = 0; i < inputSize; i++) {
			int amount = 1;
			if (recipe != null && i < recipe.inputs().size()) {
				RecipeInput slot = recipe.inputs().get(i);
				if (slot.amount() > 0) amount = slot.amount();
			}
			this.slots[i].stackSize -= amount;
			if (this.slots[i].stackSize <= 0) this.slots[i] = null;
		}
	}
}
