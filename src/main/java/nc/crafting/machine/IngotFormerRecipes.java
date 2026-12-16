package nc.crafting.machine;

import java.util.ArrayList;

import nc.crafting.NCRecipeHelper;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

/**
 * Рецепты формовщика слитков (Ingot Former) из 2.19d.
 *
 * В апстриме это жидкостной пресс: расплав заливается в форму и остывает в
 * слиток. В предметном каркасе 1.7.10 машина формует слитки из пыли и
 * разбирает совместимые блоки обратно на девять слитков.
 *
 * Машина замыкает цепочку между дробилкой, плавильней и хранением металлов,
 * а правила для чужих материалов берёт из Ore Dictionary.
 */
public class IngotFormerRecipes extends NCRecipeHelper {
	
	private static final IngotFormerRecipes recipes = new IngotFormerRecipes();
	
	public IngotFormerRecipes() {
		super(1, 1);
	}
	
	public static final NCRecipeHelper instance() {
		return recipes;
	}
	
	public void addRecipes() {
		// Пыль -> слиток для каждого материала, поддерживаемого словарём руд.
		addIngotFormingRecipes();
		
		// Девять слитков графита превращаются в угольный блок.
		addRecipe(oreStack("ingotGraphite", 9), new ItemStack(Blocks.coal_block, 1));
		addRecipe(new ItemStack(Blocks.glass, 1), new ItemStack(Blocks.sand, 1));
		addRecipe(new ItemStack(Items.clay_ball, 1), new ItemStack(Items.brick, 1));
		addBlockUnpackingRecipes();
	}

	private void addIngotFormingRecipes() {
		// Barium Oxide stays external-only: this scan will form an ingot from
		// dustBariumOxide only when another mod registers both Ore Dictionary entries.
		ArrayList<ItemStack> seenInputs = new ArrayList<ItemStack>();
		ArrayList<ItemStack> seenOutputs = new ArrayList<ItemStack>();
		for (String oreName : OreDictionary.getOreNames()) {
			if (!oreName.startsWith("ingot") || oreName.length() <= "ingot".length()) continue;
			String dustName = "dust" + oreName.substring("ingot".length());
			ArrayList<ItemStack> dust = OreDictionary.getOres(dustName);
			ArrayList<ItemStack> ingot = OreDictionary.getOres(oreName);
			if (dust.isEmpty() || ingot.isEmpty()
					|| seenPair(dust.get(0), ingot.get(0), seenInputs, seenOutputs)) continue;
			seenInputs.add(dust.get(0).copy());
			seenOutputs.add(ingot.get(0).copy());
			addRecipe(oreStack(dustName, 1), oreStack(oreName, 1));
		}
	}

	/** A block input unpacks into nine matching ingots when both entries exist. */
	private void addBlockUnpackingRecipes() {
		ArrayList<ItemStack> seenInputs = new ArrayList<ItemStack>();
		ArrayList<ItemStack> seenOutputs = new ArrayList<ItemStack>();
		for (String oreName : OreDictionary.getOreNames()) {
			if (!oreName.startsWith("block") || oreName.length() <= "block".length()) continue;
			String ingotName = "ingot" + oreName.substring("block".length());
			ArrayList<ItemStack> block = OreDictionary.getOres(oreName);
			ArrayList<ItemStack> ingot = OreDictionary.getOres(ingotName);
			if (block.isEmpty() || ingot.isEmpty()
					|| seenPair(block.get(0), ingot.get(0), seenInputs, seenOutputs)) continue;
			seenInputs.add(block.get(0).copy());
			seenOutputs.add(ingot.get(0).copy());
			addRecipe(oreName, oreStack(ingotName, 9));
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
}
