package nc.crafting.machine;

import java.util.ArrayList;
import java.util.List;

import nc.crafting.NCRecipeHelper;
import nc.crafting.recipe.MachineRecipe;
import nc.crafting.recipe.RecipeInput;
import nc.crafting.recipe.RecipeOutput;
import net.minecraftforge.oredict.OreDictionary;

/**
 * Рецепты генератора распада (Decay Generator).
 *
 * В NuclearCraft 2.19d генератор стоит на блоке топлива и медленно превращает
 * его в следующий элемент, отдавая при этом RF: торий распадается в свинец,
 * уран — в уран-238 и так далее. Цепочка распада длинная, поэтому время
 * превращения задаётся у самого рецепта — ровно для этого в новой системе
 * рецептов и появилось поле {@code ticks}.
 */
public class DecayGeneratorRecipes extends NCRecipeHelper {
	
	/**
	 * Время распада по умолчанию — как у апстрима (12000 тиков, десять
	 * минут). В 2.19d оно ещё умножается на радиацию изотопа, здесь взято
	 * само базовое значение.
	 */
	public static final int DEFAULT_TICKS = 12000;
	
	private static final DecayGeneratorRecipes recipes = new DecayGeneratorRecipes();
	
	public DecayGeneratorRecipes() {
		super(1, 1);
	}
	
	public static final NCRecipeHelper instance() {
		return recipes;
	}
	
	public void addRecipes() {
		// Цепочка из DecayGeneratorRecipes 2.19d: торий -> свинец,
		// уран -> уран-238, уран-238 -> радий (в порте радия нет, поэтому
		// свинец), нептуний-237 -> висмут (его тоже нет — свинец),
		// плутоний-242 -> уран-238, америций-243 -> свинец,
		// кюрий-246 -> плутоний-242, берклий-247 -> америций-243,
		// калифорний-252 -> свинец.
		//
		// В апстриме распадаются блоки топлива, здесь блоков изотопов нет:
		// у урана и тория есть блоки, у остальных — только предметы из
		// словаря руд, поэтому цепочка продолжается ими.
		decay("blockThorium", "blockLead", DEFAULT_TICKS);
		decay("blockUranium", "U238", DEFAULT_TICKS);
		decay("U238", "blockLead", DEFAULT_TICKS);
		decay("Np237", "blockLead", DEFAULT_TICKS);
		decay("Pu242", "U238", DEFAULT_TICKS);
		decay("Am243", "blockLead", DEFAULT_TICKS);
		decay("Cm246", "Pu242", DEFAULT_TICKS);
		decay("Bk247", "Am243", DEFAULT_TICKS);
		decay("Cf252", "blockLead", DEFAULT_TICKS);
		// Лёгкие элементы: литий и бор тоже распадаются, но быстрее.
		decay("blockLithium", "blockBoron", 4000);
		decay("blockBoron", "blockGraphite", 4000);
	}
	
	/**
	 * Рецепт распада с собственным временем. Пропускается, если нужных
	 * записей нет в словаре руд — так чужие сборки без нужных модов
	 * не ломают загрузку.
	 */
	private void decay(String input, String output, int ticks) {
		if (OreDictionary.getOres(input).isEmpty()) return;
		if (OreDictionary.getOres(output).isEmpty()) return;
		RecipeInput in = toInput(oreStack(input, 1));
		if (in.isEmpty()) return;
		RecipeOutput out = toOutput(oreStack(output, 1));
		if (out == null) return;
		List<RecipeInput> ins = new ArrayList<RecipeInput>();
		ins.add(in);
		List<RecipeOutput> outs = new ArrayList<RecipeOutput>();
		outs.add(out);
		addRecipe(new MachineRecipe(ins, outs, ticks));
	}
}
