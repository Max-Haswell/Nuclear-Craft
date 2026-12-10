package nc.radiation;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;
import cpw.mods.fml.common.registry.GameData;

/**
 * Рецепт обшива брони экраном: часть брони + экран радиационной защиты.
 *
 * В 2.19d такой рецепт генерируется отдельно для каждого предмета брони
 * ({@code CraftingRecipeHandler.addShapelessArmorUpgradeRecipe}), потому что
 * в 1.12.2 можно взять стойкость из капабилити предмета. В 1.7.10
 * генерировать десятки рецептов незачем — достаточно одного: он сам отличает
 * броню от не-брони и смотрит на сам предмет, а результат получается копией
 * входа с записанной в NBT стойкостью уровня экрана.
 *
 * Экран в сетке — отдельный метаданные предмета {@code radShielding};
 * уровень 0/1/2 даёт стойкость из {@link RadArmor#SHIELDING_LEVEL}.
 */
public class RadArmorRecipe implements IRecipe {

	@Override
	public boolean matches(InventoryCrafting grid, World world) {
		ItemStack armor = null;
		ItemStack shield = null;
		int size = grid.getSizeInventory();
		for (int i = 0; i < size; i++) {
			ItemStack stack = grid.getStackInSlot(i);
			if (stack == null) continue;
			if (stack.getItem() instanceof nc.item.ItemRadShielding) {
				if (shield != null) return false;
				shield = stack;
			}
			else if (RadArmor.isArmor(stack.getItem()) && !RadArmor.BLACKLIST.contains(stack.getItem())) {
				if (armor != null) return false;
				armor = stack;
			}
			else {
				// Третий предмет в сетке — рецепт не наш.
				return false;
			}
		}
		return armor != null && shield != null && isShieldable(armor);
	}

	/**
	 * Броня nc обшивается по умолчанию, чужая — только по белому списку.
	 *
	 * Отдельно проверяется включённость стандартных рецептов: если их
	 * выключили в конфиге, работают только предметы из белого списка.
	 */
	private static boolean isShieldable(ItemStack armor) {
		if (RadArmor.CUSTOM.contains(armor.getItem())) return true;
		if (!RadArmor.DEFAULT_RECIPES) return false;
		// Предметы этого мода узнаются по имени в реестре, а не по классу:
		// броня nc собрана из нескольких классов (химзащита, бор, ду).
		String name = GameData.getItemRegistry().getNameForObject(armor.getItem());
		return name != null && name.startsWith("NuclearCraft:");
	}

	@Override
	public ItemStack getCraftingResult(InventoryCrafting grid) {
		ItemStack armor = null;
		ItemStack shield = null;
		for (int i = 0; i < grid.getSizeInventory(); i++) {
			ItemStack stack = grid.getStackInSlot(i);
			if (stack == null) continue;
			if (stack.getItem() instanceof nc.item.ItemRadShielding) shield = stack;
			else armor = stack;
		}
		if (armor == null || shield == null) return null;
		int level = Math.max(0, Math.min(RadArmor.SHIELDING_LEVEL.length - 1,
			shield.getItemDamage()));
		// Обшив не должен стирать прежнюю стойкость: берём лучшую из двух.
		double previous = armor.hasTagCompound() && armor.getTagCompound().hasKey(RadArmor.NBT_KEY)
			? armor.getTagCompound().getDouble(RadArmor.NBT_KEY) : 0D;
		double resistance = Math.max(previous, RadArmor.SHIELDING_LEVEL[level]);
		return RadArmor.armorWithRadResistance(armor, resistance);
	}

	@Override
	public int getRecipeSize() {
		return 2;
	}

	@Override
	public ItemStack getRecipeOutput() {
		return null;
	}
}
