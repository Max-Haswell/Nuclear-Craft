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
	
	/** Самый долгий цикл распада: четыреста секунд. */
	public static final int DEFAULT_TICKS = 8000;
	
	private static final DecayGeneratorRecipes recipes = new DecayGeneratorRecipes();
	
	public DecayGeneratorRecipes() {
		super(1, 1);
	}
	
	public static final NCRecipeHelper instance() {
		return recipes;
	}
	
	public void addRecipes() {
		// Самый долгий распад: торий превращается в свинец
		decay("blockThorium", "blockLead", 8000);
		// Дальше по цепочке — всё быстрее
		decay("blockUranium", "blockLead", 7000);
		decay("blockU238", "blockThorium", 6000);
		decay("blockPu239", "blockU235", 5000);
		decay("blockU235", "blockLead", 5000);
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
