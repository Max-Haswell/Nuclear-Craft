package nc;

import ic2.api.recipe.RecipeInputOreDict;
import ic2.api.recipe.Recipes;
import nc.item.NCItems;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidRegistry;
import cpw.mods.fml.common.FMLLog;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.Optional.Method;

public final class IC2Recipes {
	
	public boolean IC2Loaded = false;
	public boolean TELoaded = false;
	
	public void hook() {
		if(Loader.isModLoaded("IC2")) IC2Loaded = true;
		if(IC2Loaded) addIC2Recipes();
	}
	
	@Method(modid = "IC2")
	public static void addIC2Recipes() {
		
		// Масс-фабрикатор. universalReactant уже зарегистрирован в словаре руд,
		// а оставшийся вызов с тем же ItemStack давал в IC2 исключение
		// «ambiguous recipe: [[1xitem.null@4] -> []]» — второй рецепт на тот же
		// вход. Поэтому регистрируем материал один раз, через словарь руд.
		try {
			RecipesHelp.addMFAmplifier("universalReactant", 1, 16000);
		} catch (Exception e) {
			FMLLog.getLogger().warn("[NuclearCraft] Не удалось добавить рецепт IC2 (addMFAmplifier): " + e.toString());
		}
		
		// Обогащение в канистре: вода -> кулдат IC2.
		// Дистиллированная вода есть не в каждой сборке IC2, поэтому её
		// наличие проверяется, а не берётся «на веру» (иначе NPE
		// «The fluid recipe input is null»).
		addCannerEnrich(FluidRegistry.WATER, 8);
		if (FluidRegistry.isFluidRegistered("distilledWater")) {
			addCannerEnrich(FluidRegistry.getFluid("distilledWater"), 1);
		}
		
		// Дробление в IC2: только то, что есть в сборке. Проверка через словарь
		// руд — иначе IC2 получает рецепт на несуществующий предмет.
		addMacerator("oreThorium", 2, 20);
		addMacerator("orePlutonium", 2, 33);
		addMacerator("oreLithium", 2, 44);
		addMacerator("oreBoron", 2, 45);
		addMacerator("ingotUranium", 1, 19);
		addMacerator("ingotThorium", 1, 20);
		addMacerator("ingotTough", 1, 22);
		addMacerator("ingotLithium", 1, 44);
		addMacerator("ingotBoron", 1, 45);
		addMacerator("ingotMagnesium", 1, 51);
		addMacerator("ingotUraniumOxide", 1, 54);
		addMacerator("ingotMagnesiumDiboride", 1, 72);
		
		// Compressor
		try {RecipesHelp.addCompressorRecipe(new ItemStack(NCItems.parts, 1, 0), NuclearCraft.workspace ? 4 : 8, new ItemStack(NCItems.parts, 1, 3));} catch(Exception e) { cpw.mods.fml.common.FMLLog.getLogger().warn("[NuclearCraft] Не удалось добавить рецепт IC2 (addCompressorRecipe): " + e.toString()); }
		try {RecipesHelp.addCompressorRecipe("ingotTough", 1, new ItemStack(NCItems.parts, 2, 0));} catch(Exception e) { cpw.mods.fml.common.FMLLog.getLogger().warn("[NuclearCraft] Не удалось добавить рецепт IC2 (addCompressorRecipe): " + e.toString()); }

		// Thermal Centrifuge: также только для существующих руд/пылей.
		addCentrifuge("ingotLithium", new ItemStack(NCItems.material, 1, 47), new ItemStack(NCItems.material, 1, 69));
		addCentrifuge("ingotBoron", new ItemStack(NCItems.material, 1, 49), new ItemStack(NCItems.material, 3, 70));
		addCentrifuge("dustLithium", new ItemStack(NCItems.material, 1, 47), new ItemStack(NCItems.material, 1, 69));
		addCentrifuge("dustBoron", new ItemStack(NCItems.material, 1, 49), new ItemStack(NCItems.material, 3, 70));
		try {RecipesHelp.addCentrifugeRecipe(new ItemStack(NCItems.fuel, 1, 41), 1, 1000, new ItemStack(NCItems.material, 1, 46));} catch(Exception e) { FMLLog.getLogger().warn("[NuclearCraft] Не удалось добавить рецепт IC2 (addCentrifugeRecipe): " + e.toString()); }
		try {RecipesHelp.addCentrifugeRecipe(new ItemStack(NCItems.fuel, 1, 42), 1, 1000, new ItemStack(NCItems.material, 1, 47));} catch(Exception e) { FMLLog.getLogger().warn("[NuclearCraft] Не удалось добавить рецепт IC2 (addCentrifugeRecipe): " + e.toString()); }
		try {RecipesHelp.addCentrifugeRecipe(new ItemStack(NCItems.fuel, 1, 43), 1, 1000, new ItemStack(NCItems.material, 1, 48));} catch(Exception e) { FMLLog.getLogger().warn("[NuclearCraft] Не удалось добавить рецепт IC2 (addCentrifugeRecipe): " + e.toString()); }
		try {RecipesHelp.addCentrifugeRecipe(new ItemStack(NCItems.fuel, 1, 44), 1, 1000, new ItemStack(NCItems.material, 1, 49));} catch(Exception e) { FMLLog.getLogger().warn("[NuclearCraft] Не удалось добавить рецепт IC2 (addCentrifugeRecipe): " + e.toString()); }
	}
	
	/**
	 * Рецепт обогащения воды в кулдат IC2.
	 *
	 * Жидкости проверяются по отдельности: если в сборке нет ни кулдата, ни
	 * указанной воды, рецепт молча не добавляется — это не ошибка мода.
	 */
	@Method(modid = "IC2")
	private static void addCannerEnrich(net.minecraftforge.fluids.Fluid water, int reactant) {
		// Без кулдата IC2 рецепту нечего выдать: молча пропускаем.
		if (water == null || !FluidRegistry.isFluidRegistered("ic2coolant")) return;
		try {
			Recipes.cannerEnrich.addRecipe(
				new net.minecraftforge.fluids.FluidStack(water, 1000),
				new RecipeInputOreDict("universalReactant", reactant),
				new net.minecraftforge.fluids.FluidStack(FluidRegistry.getFluid("ic2coolant"), 1000));
		} catch (Exception e) {
			FMLLog.getLogger().warn("[NuclearCraft] Не удалось добавить рецепт IC2 (cannerEnrich): " + e.toString());
		}
	}
	
	/**
	 * Рецепт дробилки IC2 с проверкой руды. Порядок параметров: имя руды,
	 * метаданные NCItems.material, количество.
	 */
	@Method(modid = "IC2")
	private static void addMacerator(String ore, int count, int meta) {
		if (net.minecraftforge.oredict.OreDictionary.getOres(ore).isEmpty()) return;
		try {
			RecipesHelp.addMaceratorRecipe(ore, 1, new ItemStack(NCItems.material, count, meta));
		} catch (Exception e) {
			FMLLog.getLogger().warn("[NuclearCraft] Не удалось добавить рецепт IC2 (addMaceratorRecipe): " + e.toString());
		}
	}
	
	/** Термоцентрифуга: рецепт только для руды, которая есть в словаре. */
	@Method(modid = "IC2")
	private static void addCentrifuge(String ore, ItemStack first, ItemStack second) {
		if (net.minecraftforge.oredict.OreDictionary.getOres(ore).isEmpty()) return;
		try {
			RecipesHelp.addCentrifugeRecipe(new RecipeInputOreDict(ore, 1), 250, first, second);
		} catch (Exception e) {
			FMLLog.getLogger().warn("[NuclearCraft] Не удалось добавить рецепт IC2 (addCentrifugeRecipe): " + e.toString());
		}
	}
}

