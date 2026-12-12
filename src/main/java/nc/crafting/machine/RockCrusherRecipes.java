package nc.crafting.machine;

import java.util.ArrayList;

import nc.crafting.NCRecipeHelper;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

/**
 * Рецепты дробилки камня (Rock Crusher) из NuclearCraft 2.19d.
 *
 * В 2.19d она дробит гранит, диорит и андезит в пыль редких металлов —
 * родиохрозит, флюорит, бериллий — бросая шанс на каждый побочный выход.
 * Половины этих элементов в 1.7.10 нет, да и самих пород в ванильном мире
 * тоже нет.
 *
 * Поэтому принцип сохранён (камень дробится в основной продукт плюс два
 * побочных с шансом), а выходы взяты из того, что в 1.7.10 существует:
 *  - камень -> булыжник, иногда пыль родиохрозита (этот минерал в моде есть);
 *  - булыжник -> гравий, иногда кварц и обсидиан;
 *  - гравий -> песок, иногда кварц и уголь;
 *  - песок -> два песка, часто кварц и совсем редко алмаз;
 *  - обсидиан -> гравий, часто пыль обсидиана.
 *
 * Руды мода дробятся иначе, чем в обычной дробилке: две пыли сразу и шанс
 * на самородок. Так у машины есть своя роль — она не заменяет дробилку,
 * а дополняет её.
 */
public class RockCrusherRecipes extends NCRecipeHelper {
	
	private static final RockCrusherRecipes recipes = new RockCrusherRecipes();
	
	public RockCrusherRecipes() {
		super(1, 3);
	}
	
	public static final NCRecipeHelper instance() {
		return recipes;
	}
	
	public void addRecipes() {
		// --- обычные породы ---
		crush(new ItemStack(Blocks.stone, 1), new ItemStack(Blocks.cobblestone, 1),
			"dustRhodochrosite", 1, 0.30F, "dustQuartz", 1, 0.15F);
		crush(new ItemStack(Blocks.cobblestone, 1), new ItemStack(Blocks.gravel, 1),
			"dustQuartz", 1, 0.20F, "dustObsidian", 1, 0.05F);
		crush(new ItemStack(Blocks.gravel, 1), new ItemStack(Blocks.sand, 1),
			"dustQuartz", 1, 0.35F, "dustCoal", 1, 0.05F);
		crush(new ItemStack(Blocks.sand, 1), new ItemStack(Blocks.sand, 2),
			"dustQuartz", 1, 0.50F, "dustDiamond", 1, 0.02F);
		// Замена отсутствующего в 1.7.10 Soulless Sandstone из 2.19d:
		// обычный песчаник даёт песок и редкие баритовые/кварцевые пыли.
		crush(new ItemStack(Blocks.sandstone, 1), new ItemStack(Blocks.sand, 4),
			"dustBarite", 1, 0.10F, "dustQuartz", 1, 0.10F);
		crush(new ItemStack(Blocks.obsidian, 1), new ItemStack(Blocks.gravel, 2),
			"dustObsidian", 1, 0.60F, "dustDiamond", 1, 0.10F);
		
		// --- руды мода: две пыли сразу и шанс на третью ---
		ore("Copper");
		ore("Tin");
		ore("Lead");
		ore("Silver");
		ore("Uranium");
		ore("Thorium");
		ore("Boron");
		ore("Lithium");
		ore("Magnesium");
	}
	
	/**
	 * Один рецепт с двумя шансовыми побочными выходами.
	 *
	 * Гарантированный выход и вероятности разнесены намеренно: машина сначала
	 * проверяет, поместится ли основной результат, и только потом бросает
	 * шансы. Иначе неудачный бросок мог бы «съесть» основной крафт.
	 */
	private void crush(ItemStack input, ItemStack output, String bonus1, int amount1, float chance1,
			String bonus2, int amount2, float chance2) {
		addRecipe(input, output);
		addBonus(chance1, input, bonus1, amount1);
		addBonus(chance2, input, bonus2, amount2);
	}
	
	/** Шансовый побочный продукт; если такой пыли в сборке нет — пропускаем. */
	private void addBonus(float chance, ItemStack input, String ore, int amount) {
		ItemStack bonus = oreItem(ore, amount);
		if (bonus == null) return;
		addChanceRecipe(chance, new Object[] {input}, new Object[] {bonus});
	}
	
	/** Руда мода: гарантированно две пыли, с шансом 50% — ещё одна. */
	private void ore(String type) {
		ArrayList<ItemStack> ores = OreDictionary.getOres("ore" + type);
		ArrayList<ItemStack> dust = OreDictionary.getOres("dust" + type);
		if (ores.isEmpty() || dust.isEmpty()) return;
		ItemStack input = ores.get(0).copy();
		ItemStack first = dust.get(0).copy();
		first.stackSize = 2;
		addRecipe(input, first);
		ItemStack second = dust.get(0).copy();
		second.stackSize = 1;
		addChanceRecipe(0.5F, new Object[] {input}, new Object[] {second});
	}
	
	/** Предмет по имени в словаре руд; если его нет — null. */
	private ItemStack oreItem(String ore, int amount) {
		ArrayList<ItemStack> ores = OreDictionary.getOres(ore);
		if (ores.isEmpty()) return null;
		ItemStack stack = ores.get(0).copy();
		stack.stackSize = amount;
		return stack;
	}
}
