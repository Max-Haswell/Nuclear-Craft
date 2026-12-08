package nc.crafting.machine;

import nc.crafting.NCRecipeHelper;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

/**
 * Рецепты химического реактора (Chemical Reactor) из 2.19d.
 *
 * Апстрим соединяет две жидкости (бор + водород в диборан, азот + водород в
 * аммиак). В предметном каркасе порта реактор соединяет два предмета в два:
 * основной продукт и остаток реакции. Второй выход заполняется всегда —
 * таково требование каркаса, поэтому остаток выбран осмысленно (пустая тара,
 * вода, побочная соль), а не «заглушка».
 */
public class ChemicalReactorRecipes extends NCRecipeHelper {
	
	private static final ChemicalReactorRecipes recipes = new ChemicalReactorRecipes();
	
	public ChemicalReactorRecipes() {
		super(2, 2);
	}
	
	public static final NCRecipeHelper instance() {
		return recipes;
	}
	
	public void addRecipes() {
		// Уголь + сера -> порох + зола (угольная пыль)
		addRecipe(new ItemStack(Items.coal, 1, 0), oreStack("dustSulphur", 1),
			new ItemStack(Items.gunpowder, 1), oreStack("dustCoal", 1));
		// Уголь + селитра -> двойная порция пороха
		addRecipe(new ItemStack(Items.coal, 1, 0), oreStack("dustSaltpeter", 1),
			new ItemStack(Items.gunpowder, 2), oreStack("dustCoal", 1));
		// Песок + уголь -> стекло + шлак
		addRecipe(new ItemStack(Blocks.sand, 1), new ItemStack(Items.coal, 1, 1),
			new ItemStack(Blocks.glass, 1), oreStack("dustObsidian", 1));
		// Снег + обсидиановая пыль -> обсидиан + вода
		addRecipe(new ItemStack(Items.snowball, 1), oreStack("dustObsidian", 1),
			new ItemStack(Blocks.obsidian, 1), new ItemStack(Items.water_bucket, 1));
		// Бор + графит -> карбид бора + угольная пыль
		addRecipe(oreStack("dustBoron", 1), oreStack("dustGraphite", 1),
			oreStack("dustBoronCarbide", 1), oreStack("dustCoal", 1));
	}
}
