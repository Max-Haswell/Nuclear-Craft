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
		
		// Macerator
		try {RecipesHelp.addMaceratorRecipe("oreThorium", 1, new ItemStack(NCItems.material, 2, 20));} catch(Exception e) { cpw.mods.fml.common.FMLLog.getLogger().warn("[NuclearCraft] Не удалось добавить рецепт IC2 (addMaceratorRecipe): " + e.toString()); }
		try {RecipesHelp.addMaceratorRecipe("orePlutonium", 1, new ItemStack(NCItems.material, 2, 33));} catch(Exception e) { cpw.mods.fml.common.FMLLog.getLogger().warn("[NuclearCraft] Не удалось добавить рецепт IC2 (addMaceratorRecipe): " + e.toString()); }
		try {RecipesHelp.addMaceratorRecipe("oreLithium", 1, new ItemStack(NCItems.material, 2, 44));} catch(Exception e) { cpw.mods.fml.common.FMLLog.getLogger().warn("[NuclearCraft] Не удалось добавить рецепт IC2 (addMaceratorRecipe): " + e.toString()); }
		try {RecipesHelp.addMaceratorRecipe("oreBoron", 1, new ItemStack(NCItems.material, 2, 45));} catch(Exception e) { cpw.mods.fml.common.FMLLog.getLogger().warn("[NuclearCraft] Не удалось добавить рецепт IC2 (addMaceratorRecipe): " + e.toString()); }
		try {RecipesHelp.addMaceratorRecipe("ingotUranium", 1, new ItemStack(NCItems.material, 1, 19));} catch(Exception e) { cpw.mods.fml.common.FMLLog.getLogger().warn("[NuclearCraft] Не удалось добавить рецепт IC2 (addMaceratorRecipe): " + e.toString()); }
		try {RecipesHelp.addMaceratorRecipe("ingotThorium", 1, new ItemStack(NCItems.material, 1, 20));} catch(Exception e) { cpw.mods.fml.common.FMLLog.getLogger().warn("[NuclearCraft] Не удалось добавить рецепт IC2 (addMaceratorRecipe): " + e.toString()); }
		try {RecipesHelp.addMaceratorRecipe("ingotTough", 1, new ItemStack(NCItems.material, 1, 22));} catch(Exception e) { cpw.mods.fml.common.FMLLog.getLogger().warn("[NuclearCraft] Не удалось добавить рецепт IC2 (addMaceratorRecipe): " + e.toString()); }
		try {RecipesHelp.addMaceratorRecipe("ingotLithium", 1, new ItemStack(NCItems.material, 1, 44));} catch(Exception e) { cpw.mods.fml.common.FMLLog.getLogger().warn("[NuclearCraft] Не удалось добавить рецепт IC2 (addMaceratorRecipe): " + e.toString()); }
		try {RecipesHelp.addMaceratorRecipe("ingotBoron", 1, new ItemStack(NCItems.material, 1, 45));} catch(Exception e) { cpw.mods.fml.common.FMLLog.getLogger().warn("[NuclearCraft] Не удалось добавить рецепт IC2 (addMaceratorRecipe): " + e.toString()); }
		try {RecipesHelp.addMaceratorRecipe("ingotMagnesium", 1, new ItemStack(NCItems.material, 1, 51));} catch(Exception e) { cpw.mods.fml.common.FMLLog.getLogger().warn("[NuclearCraft] Не удалось добавить рецепт IC2 (addMaceratorRecipe): " + e.toString()); }
		try {RecipesHelp.addMaceratorRecipe("ingotUraniumOxide", 1, new ItemStack(NCItems.material, 1, 54));} catch(Exception e) { cpw.mods.fml.common.FMLLog.getLogger().warn("[NuclearCraft] Не удалось добавить рецепт IC2 (addMaceratorRecipe): " + e.toString()); }
		try {RecipesHelp.addMaceratorRecipe("ingotMagnesiumDiboride", 1, new ItemStack(NCItems.material, 1, 72));} catch(Exception e) { cpw.mods.fml.common.FMLLog.getLogger().warn("[NuclearCraft] Не удалось добавить рецепт IC2 (addMaceratorRecipe): " + e.toString()); }
		
		// Compressor
		try {RecipesHelp.addCompressorRecipe(new ItemStack(NCItems.parts, 1, 0), NuclearCraft.workspace ? 4 : 8, new ItemStack(NCItems.parts, 1, 3));} catch(Exception e) { cpw.mods.fml.common.FMLLog.getLogger().warn("[NuclearCraft] Не удалось добавить рецепт IC2 (addCompressorRecipe): " + e.toString()); }
		try {RecipesHelp.addCompressorRecipe("ingotTough", 1, new ItemStack(NCItems.parts, 2, 0));} catch(Exception e) { cpw.mods.fml.common.FMLLog.getLogger().warn("[NuclearCraft] Не удалось добавить рецепт IC2 (addCompressorRecipe): " + e.toString()); }

		// Thermal Centrifuge
		try {RecipesHelp.addCentrifugeRecipe(new RecipeInputOreDict("ingotLithium", 1), 250, new ItemStack(NCItems.material, 1, 47), new ItemStack(NCItems.material, 1, 69));} catch(Exception e) { cpw.mods.fml.common.FMLLog.getLogger().warn("[NuclearCraft] Не удалось добавить рецепт IC2 (addCentrifugeRecipe): " + e.toString()); }
	   	try {RecipesHelp.addCentrifugeRecipe(new RecipeInputOreDict("ingotBoron", 1), 250, new ItemStack(NCItems.material, 1, 49), new ItemStack(NCItems.material, 3, 70));} catch(Exception e) { cpw.mods.fml.common.FMLLog.getLogger().warn("[NuclearCraft] Не удалось добавить рецепт IC2 (addCentrifugeRecipe): " + e.toString()); }
	   	try {RecipesHelp.addCentrifugeRecipe(new RecipeInputOreDict("dustLithium", 1), 250, new ItemStack(NCItems.material, 1, 47), new ItemStack(NCItems.material, 1, 69));} catch(Exception e) { cpw.mods.fml.common.FMLLog.getLogger().warn("[NuclearCraft] Не удалось добавить рецепт IC2 (addCentrifugeRecipe): " + e.toString()); }
	   	try {RecipesHelp.addCentrifugeRecipe(new RecipeInputOreDict("dustBoron", 1), 250, new ItemStack(NCItems.material, 1, 49), new ItemStack(NCItems.material, 3, 70));} catch(Exception e) { cpw.mods.fml.common.FMLLog.getLogger().warn("[NuclearCraft] Не удалось добавить рецепт IC2 (addCentrifugeRecipe): " + e.toString()); }
    
	   	try {RecipesHelp.addCentrifugeRecipe(new ItemStack(NCItems.fuel, 1, 41), 1, 1000, new ItemStack(NCItems.material, 1, 46));} catch(Exception e) { cpw.mods.fml.common.FMLLog.getLogger().warn("[NuclearCraft] Не удалось добавить рецепт IC2 (addCentrifugeRecipe): " + e.toString()); }
	   	try {RecipesHelp.addCentrifugeRecipe(new ItemStack(NCItems.fuel, 1, 42), 1, 1000, new ItemStack(NCItems.material, 1, 47));} catch(Exception e) { cpw.mods.fml.common.FMLLog.getLogger().warn("[NuclearCraft] Не удалось добавить рецепт IC2 (addCentrifugeRecipe): " + e.toString()); }
	   	try {RecipesHelp.addCentrifugeRecipe(new ItemStack(NCItems.fuel, 1, 43), 1, 1000, new ItemStack(NCItems.material, 1, 48));} catch(Exception e) { cpw.mods.fml.common.FMLLog.getLogger().warn("[NuclearCraft] Не удалось добавить рецепт IC2 (addCentrifugeRecipe): " + e.toString()); }
	   	try {RecipesHelp.addCentrifugeRecipe(new ItemStack(NCItems.fuel, 1, 44), 1, 1000, new ItemStack(NCItems.material, 1, 49));} catch(Exception e) { cpw.mods.fml.common.FMLLog.getLogger().warn("[NuclearCraft] Не удалось добавить рецепт IC2 (addCentrifugeRecipe): " + e.toString()); }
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
}

