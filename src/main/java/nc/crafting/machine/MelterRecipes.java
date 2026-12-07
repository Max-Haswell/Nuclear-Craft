package nc.crafting.machine;

import nc.crafting.NCRecipeHelper;
import net.minecraftforge.oredict.OreDictionary;

/**
 * Рецепты плавильни.
 *
 * В NuclearCraft 2.19d плавильня выдаёт жидкости: руда и пыль превращаются
 * в расплавленный металл. В 1.7.10 у нас предметный каркас машин, поэтому
 * плавильня перерабатывает пыль руды в слиток с тем же металлом, а руду —
 * сразу в два слитка. Побочный продукт здесь один и честный: с шансом 20%
 * из расплава выходит ещё один слиток сверх обычного.
 *
 * Это первый потребитель шансовых рецептов, добавленных в пункте 1.
 */
public class MelterRecipes extends NCRecipeHelper {
	
	private static final MelterRecipes recipes = new MelterRecipes();
	
	public MelterRecipes() {
		super(1, 1);
	}
	
	public static final NCRecipeHelper instance() {
		return recipes;
	}
	
	public void addRecipes() {
		// Пыль -> слиток
		dustToIngot("Iron");
		dustToIngot("Gold");
		dustToIngot("Copper");
		dustToIngot("Tin");
		dustToIngot("Lead");
		dustToIngot("Silver");
		dustToIngot("Bronze");
		dustToIngot("Uranium");
		dustToIngot("Thorium");
		dustToIngot("Boron");
		dustToIngot("Lithium");
		dustToIngot("Magnesium");
		
		// Руда -> два слитка: плавильня плавит руду целиком, без дробилки
		oreToIngot("Copper");
		oreToIngot("Tin");
		oreToIngot("Lead");
		oreToIngot("Silver");
		oreToIngot("Uranium");
		oreToIngot("Thorium");
		oreToIngot("Boron");
		oreToIngot("Lithium");
		oreToIngot("Magnesium");
	}
	
	/** Пыль металла плавится в один слиток. */
	private void dustToIngot(String type) {
		addRecipe(oreStack("dust" + type, 1), oreStack("ingot" + type, 1));
		bonusIngot("dust" + type, "ingot" + type);
	}
	
	/** Руда плавится сразу в два слитка — но только если есть такая руда. */
	private void oreToIngot(String type) {
		addRecipe(oreStack("ore" + type, 1), oreStack("ingot" + type, 2));
		bonusIngot("ore" + type, "ingot" + type);
	}
	
	/**
	 * Побочный выход: с вероятностью 20% из расплава выходит ещё один слиток.
	 * Рецепт не попадает в обычный поиск, поэтому основной результат остаётся
	 * детерминированным, а лишний слиток начисляет сама машина.
	 */
	private void bonusIngot(String input, String output) {
		// Пустой вход в шансовом рецепте подошёл бы к любому предмету,
		// поэтому рецепт добавляем только при наличии обеих записей.
		if (OreDictionary.getOres(input).isEmpty()) return;
		if (OreDictionary.getOres(output).isEmpty()) return;
		addChanceRecipe(0.2F,
			new Object[] {oreStack(input, 1)},
			new Object[] {oreStack(output, 1)});
	}
}
