package nc.crafting.machine;

import java.util.ArrayList;
import java.util.List;

import nc.crafting.NCRecipeHelper;
import nc.crafting.recipe.MachineRecipe;
import nc.crafting.recipe.RecipeInput;
import nc.crafting.recipe.RecipeOutput;
import net.minecraftforge.oredict.OreDictionary;

/** Рецепты генератора распада с временами по умолчанию из NuclearCraft 2.19d. */
public class DecayGeneratorRecipes extends NCRecipeHelper {

	/** Fallback для рецептов, которым отдельно не задано время. */
	public static final int DEFAULT_TICKS = 12000;

	// Значения decay_lifetime по умолчанию из NC 2.19d, переведённые в тики.
	private static final int THORIUM_TICKS = 74880;       // 62.4 * 1200
	private static final int URANIUM_TICKS = 24480;        // 20.4 * 1200
	private static final int THORIUM_230_TICKS = 43920;    // 36.6 * 1200
	private static final int URANIUM_238_TICKS = 47520;    // 39.6 * 1200
	private static final int NEPTUNIUM_237_TICKS = 42600;  // 35.5 * 1200
	private static final int PLUTONIUM_242_TICKS = 15360;  // 12.8 * 1200
	private static final int AMERICIUM_243_TICKS = 63360;  // 52.8 * 1200
	private static final int CURIUM_246_TICKS = 10200;     // 8.5 * 1200
	private static final int BERKELIUM_247_TICKS = 8640;   // 7.2 * 1200
	private static final int CALIFORNIUM_252_TICKS = 78240;// 65.2 * 1200

	private static final DecayGeneratorRecipes recipes = new DecayGeneratorRecipes();

	public DecayGeneratorRecipes() {
		super(1, 1);
	}

	public static final NCRecipeHelper instance() {
		return recipes;
	}

	@Override
	public void addRecipes() {
		// Апстрим распадается блоками радиоизотопов. В этом порте используются
		// соответствующие ore-dictionary блоки; Th-230 доступен как материал,
		// так как отдельного блока Th-230 здесь нет.
		decay("blockThorium", "blockLead", THORIUM_TICKS);
		decay("blockUranium", "blockUranium238", URANIUM_TICKS);
		// В 1.7.10 нет отдельного блока Th-230: используем upstream ore,
		// если его добавил другой мод, иначе — локальный материал Th230.
		String thorium230 = OreDictionary.getOres("blockThorium230").isEmpty() ? "Th230" : "blockThorium230";
		decay(thorium230, "blockLead", THORIUM_230_TICKS);
		decay("blockUranium238", thorium230, URANIUM_238_TICKS);
		String neptuniumOutput = OreDictionary.getOres("blockBismuth").isEmpty() ? "blockLead" : "blockBismuth";
		decay("blockNeptunium237", neptuniumOutput, NEPTUNIUM_237_TICKS);
		decay("blockPlutonium242", "blockUranium238", PLUTONIUM_242_TICKS);
		decay("blockAmericium243", "blockLead", AMERICIUM_243_TICKS);
		decay("blockCurium246", "blockPlutonium242", CURIUM_246_TICKS);
		decay("blockBerkelium247", "blockAmericium243", BERKELIUM_247_TICKS);
		decay("blockCalifornium252", "blockLead", CALIFORNIUM_252_TICKS);

		// Портовые расширения для лёгких блоков; в 2.19d их нет.
		decay("blockLithium", "blockBoron", 4000);
		decay("blockBoron", "blockGraphite", 4000);
	}

	/** Добавляет рецепт с индивидуальным временем, пропуская отсутствующие ore IDs. */
	private void decay(String input, String output, int ticks) {
		if (OreDictionary.getOres(input).isEmpty() || OreDictionary.getOres(output).isEmpty()) return;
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
