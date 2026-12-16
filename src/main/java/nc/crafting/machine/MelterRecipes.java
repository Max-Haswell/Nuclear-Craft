package nc.crafting.machine;

import java.util.ArrayList;

import nc.crafting.NCRecipeHelper;
import net.minecraft.item.ItemStack;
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
		// Пыль -> слиток для всех материалов, у которых оба префикса
		// зарегистрированы в Ore Dictionary (включая металлы из других модов).
		addMetalDustSmeltingRecipes();
		
		// Руда -> два слитка для всех пар oreX/ingotX из Ore Dictionary;
		// включая железо, золото и совместимые руды других модов.
		addMetalOreSmeltingRecipes();
	}
	
	private void addMetalDustSmeltingRecipes() {
		// In this 1.7.10 item-only recipe model, the generic pass can add a
		// Barium Oxide dust-to-ingot pair only when another mod supplies both
		// Ore Dictionary entries; NuclearCraft registers no such item itself.
		ArrayList<ItemStack> seenInputs = new ArrayList<ItemStack>();
		ArrayList<ItemStack> seenOutputs = new ArrayList<ItemStack>();
		for (String oreName : OreDictionary.getOreNames()) {
			if (!oreName.startsWith("ingot") || oreName.length() <= "ingot".length()) continue;
			String metal = oreName.substring("ingot".length());
			String dustName = "dust" + metal;
			ArrayList<ItemStack> dust = OreDictionary.getOres(dustName);
			ArrayList<ItemStack> ingot = OreDictionary.getOres(oreName);
			if (dust.isEmpty() || ingot.isEmpty()) continue;
			if (seenPair(dust.get(0), ingot.get(0), seenInputs, seenOutputs)) continue;
			seenInputs.add(dust.get(0).copy());
			seenOutputs.add(ingot.get(0).copy());
			dustToIngot(metal);
		}
	}

	private void addMetalOreSmeltingRecipes() {
		ArrayList<ItemStack> seenInputs = new ArrayList<ItemStack>();
		ArrayList<ItemStack> seenOutputs = new ArrayList<ItemStack>();
		for (String oreName : OreDictionary.getOreNames()) {
			if (!oreName.startsWith("ore") || oreName.length() <= "ore".length()) continue;
			String metal = oreName.substring("ore".length());
			String ingotName = "ingot" + metal;
			ArrayList<ItemStack> ore = OreDictionary.getOres(oreName);
			ArrayList<ItemStack> ingot = OreDictionary.getOres(ingotName);
			if (ore.isEmpty() || ingot.isEmpty()) continue;
			if (seenPair(ore.get(0), ingot.get(0), seenInputs, seenOutputs)) continue;
			seenInputs.add(ore.get(0).copy());
			seenOutputs.add(ingot.get(0).copy());
			oreToIngot(metal);
		}
	}

	private boolean seenPair(ItemStack input, ItemStack output, ArrayList<ItemStack> inputs,
			ArrayList<ItemStack> outputs) {
		for (int i = 0; i < inputs.size(); i++) {
			if (sameType(inputs.get(i), input) && sameType(outputs.get(i), output)) return true;
		}
		return false;
	}

	private boolean sameType(ItemStack first, ItemStack second) {
		return first.getItem() == second.getItem() && first.getItemDamage() == second.getItemDamage();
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
