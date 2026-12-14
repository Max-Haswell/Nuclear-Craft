package nc.compat;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLInterModComms;
import cpw.mods.fml.common.FMLLog;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.registry.GameData;
import cpw.mods.fml.common.registry.GameRegistry;
import nc.NuclearCraft;
import nc.block.NCBlocks;
import nc.crafting.NCRecipeHelper;
import nc.crafting.machine.CrusherRecipes;
import nc.crafting.machine.CrusherRecipesOld;
import nc.crafting.machine.FactoryRecipes;
import nc.crafting.machine.RockCrusherRecipes;
import nc.crafting.recipe.MachineRecipe;
import nc.crafting.recipe.RecipeOutput;
import nc.item.NCItems;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.ShapedRecipes;
import net.minecraft.item.crafting.ShapelessRecipes;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.oredict.ShapelessOreRecipe;

/** Optional, reflection-free (with respect to Nexus) integration for Haswell Nexus on 1.7.10. */
public final class HaswellNexusCompat {

	private static final String NEXUS_MOD_ID = "haswellnexus";
	private static final String MEKANISM_MOD_ID = "Mekanism";
	private static final String EXPECTED_MATERIAL_REGISTRY_ID = "NuclearCraft:material";
	private static final String EXPECTED_ORE_REGISTRY_ID = "NuclearCraft:blockOre";
	private static final Object UNREADABLE_CRAFTING_INPUT = new Object();

	private static final Mapping[] MAPPINGS = {
		new Mapping("Copper", "oreCopper", "ingotCopper", "ore_copper", 0, 0, 15, 0, 0.6F),
		new Mapping("Tin", "oreTin", "ingotTin", "ore_tin", 1, 1, 16, 1, 0.6F),
		new Mapping("Lead", "oreLead", "ingotLead", "ore_lead", 2, 2, 17, 2, 0.8F),
		// Nexus has uranium ore, but no uranium ingot: keep NC's uranium ingot unchanged.
		new Mapping("Uranium", "oreUranium", "ingotUranium", "ore_uranium", 4, 4, 19, -1, 1.2F)
	};

	private static boolean initialized;
	private static boolean enabled;
	private static boolean sourceRegistryConfirmed;
	private static boolean tconstructInputsReady = true;
	private static boolean thermalExpansionLeadInputReady = true;

	private HaswellNexusCompat() {}

	/**
	 * Queue Nexus ore enrichment recipes while Forge is still accepting IMC
	 * messages. Called from NC's init phase after NC blocks and machine recipe sets
	 * exist; the full registry/recipe rewrite runs in load-complete after all mods finish postInit.
	 */
	public static void sendMekanismRecipes() {
		if (!Loader.isModLoaded(NEXUS_MOD_ID)) return;
		if (!Loader.isModLoaded(MEKANISM_MOD_ID)) {
			for (int i = 0; i < MAPPINGS.length; i++) MAPPINGS[i].mekanismReady = true;
			return;
		}

		for (int i = 0; i < MAPPINGS.length; i++) {
			Mapping mapping = MAPPINGS[i];
			if (mapping.mekanismReady) continue;
			Item ore = GameRegistry.findItem(NEXUS_MOD_ID, mapping.nexusOreName);
			if (ore == null) continue; // Keep this mapping unready; IMC must be sent during init.
			try {
				ItemStack input = new ItemStack(ore, 1, 0);
				ItemStack output = new ItemStack(NCItems.material, 2, mapping.ncDustMeta);
				NBTTagCompound message = new NBTTagCompound();
				message.setTag("input", input.writeToNBT(new NBTTagCompound()));
				message.setTag("output", output.writeToNBT(new NBTTagCompound()));
				FMLInterModComms.sendMessage(MEKANISM_MOD_ID, "EnrichmentChamberRecipe", message);
				mapping.mekanismReady = true;
			} catch (Throwable error) {
				FMLLog.getLogger().warn("[NuclearCraft] Не удалось добавить Nexus-руду {} в Enrichment Chamber Mekanism: {}",
					mapping.metal, error.toString());
			}
		}
	}

	/** Apply the integration once all mods have registered their items and recipes. */
	public static void init() {
		if (initialized) return;
		if (!Loader.isModLoaded(NEXUS_MOD_ID)) {
			initialized = true;
			return;
		}
		if (NCBlocks.blockOre == null || NCItems.material == null) {
			FMLLog.getLogger().warn("[NuclearCraft] Haswell Nexus найден, но NuclearCraft:material/blockOre не зарегистрированы; синхронизация пропущена.");
			return;
		}

		String materialId = GameData.getItemRegistry().getNameForObject(NCItems.material);
		String oreId = GameData.getItemRegistry().getNameForObject(Item.getItemFromBlock(NCBlocks.blockOre));
		sourceRegistryConfirmed = EXPECTED_MATERIAL_REGISTRY_ID.equals(materialId)
			&& EXPECTED_ORE_REGISTRY_ID.equals(oreId);
		if (!sourceRegistryConfirmed) {
			FMLLog.getLogger().warn("[NuclearCraft] Haswell Nexus: ожидались исходные registry ID {} и {}, получены {} и {}; интеграция отключена.",
				EXPECTED_MATERIAL_REGISTRY_ID, EXPECTED_ORE_REGISTRY_ID, materialId, oreId);
			initialized = true;
			return;
		}

		enabled = true;
		FMLLog.getLogger().info("[NuclearCraft] Haswell Nexus обнаружен; подтверждены источники {} и {}.", materialId, oreId);

		for (int i = 0; i < MAPPINGS.length; i++) {
			synchronizeMapping(MAPPINGS[i]);
		}

		synchronizeOptionalMetalInputs();
		for (int i = 0; i < MAPPINGS.length; i++) {
			auditMapping(MAPPINGS[i]);
		}
		initialized = true;
		refreshNEIIfPresent();
	}

	private static void synchronizeMapping(Mapping mapping) {
		mapping.nexusOre = GameRegistry.findItem(NEXUS_MOD_ID, mapping.nexusOreName);
		if (mapping.nexusOre == null) {
			FMLLog.getLogger().warn("[NuclearCraft] Haswell Nexus: не найден предмет {}:{}; старый вариант остаётся без изменений.",
				NEXUS_MOD_ID, mapping.nexusOreName);
			return;
		}
		if (mapping.nexusIngotMeta >= 0) {
			mapping.nexusIngot = GameRegistry.findItem(NEXUS_MOD_ID, "ingot");
			if (mapping.nexusIngot == null) {
				FMLLog.getLogger().warn("[NuclearCraft] Haswell Nexus: не найден предмет {}:ingot; руда {} продолжит перерабатываться, старый слиток останется видимым.",
					NEXUS_MOD_ID, mapping.metal);
			}
		}

		mapping.nexusOreStack = new ItemStack(mapping.nexusOre, 1, 0);
		registerOreDictionaryVariant(mapping.oreDictionaryName, mapping.nexusOreStack);
		NCRecipeHelper.addOreDictionaryInputVariant(mapping.oreDictionaryName, mapping.nexusOreStack);
		ItemStack oldOre = new ItemStack(NCBlocks.blockOre, 1, mapping.ncOreMeta);
		mapping.craftingOreInputsReady = synchronizeCraftingInputs(
			mapping.oreDictionaryName, oldOre, mapping.nexusOreStack);

		ItemStack dust = new ItemStack(NCItems.material, 2, mapping.ncDustMeta);
		CrusherRecipesOld.smelting().registerOreDictionaryRecipe(mapping.oreDictionaryName, dust);

		boolean hasNexusIngot = mapping.nexusIngotMeta >= 0 && mapping.nexusIngot != null;
		if (hasNexusIngot) {
			mapping.nexusIngotStack = new ItemStack(mapping.nexusIngot, 1, mapping.nexusIngotMeta);
			registerOreDictionaryVariant(mapping.ingotDictionaryName, mapping.nexusIngotStack);
			NCRecipeHelper.addOreDictionaryInputVariant(mapping.ingotDictionaryName, mapping.nexusIngotStack);
			mapping.craftingIngotInputsReady = synchronizeCraftingInputs(mapping.ingotDictionaryName,
				new ItemStack(NCItems.material, 1, mapping.ncIngotMeta), mapping.nexusIngotStack);
		}
		CrusherRecipesOld.smelting().registerOreDictionaryRecipe(mapping.ingotDictionaryName,
			new ItemStack(NCItems.material, 1, mapping.ncDustMeta));

		ItemStack smeltingOutput = hasNexusIngot
			? mapping.nexusIngotStack
			: new ItemStack(NCItems.material, 1, mapping.ncIngotMeta);
		mapping.nexusOreSmeltingReady = ensureNexusOreSmelting(mapping, smeltingOutput);

		if (!hasNexusIngot) {
			// Uranium, or a Nexus build without its ingot item: preserve NC output.
			mapping.ncSmeltingOutputsReady = verifyUnchangedNuclearCraftOreSmelting(mapping);
			return;
		}

		ItemStack oldIngot = new ItemStack(NCItems.material, 1, mapping.ncIngotMeta);
		remapCraftingOutputs(oldIngot, mapping.nexusIngotStack);
		mapping.craftingOutputsReady = !hasCraftingOutput(oldIngot);
		mapping.ncSmeltingOutputsReady = remapNuclearCraftSmeltingOutputs(mapping, mapping.nexusIngotStack);
		NCRecipeHelper.replaceMachineOutputStack(oldIngot, mapping.nexusIngotStack);
		NCRecipeHelper.replaceMachineOreDictionaryOutputs(mapping.ingotDictionaryName, mapping.nexusIngotStack);
	}

	private static void synchronizeOptionalMetalInputs() {
		ItemStack[] nexusIngots = new ItemStack[3];
		boolean allIngotsAvailable = true;
		for (int i = 0; i < MAPPINGS.length; i++) {
			Mapping mapping = MAPPINGS[i];
			if (mapping.nexusIngotMeta >= 0) {
				if (mapping.nexusIngot == null) allIngotsAvailable = false;
				else nexusIngots[mapping.nexusIngotMeta] = mapping.nexusIngotStack;
			}
		}

		if (Loader.isModLoaded("TConstruct")) {
			tconstructInputsReady = allIngotsAvailable && TConstructCompat.addHaswellNexusIngots(nexusIngots);
			for (int i = 0; i < MAPPINGS.length; i++) {
				if (MAPPINGS[i].nexusIngotMeta >= 0) MAPPINGS[i].tconstructInputReady = tconstructInputsReady;
			}
		}

		Mapping lead = mappingForOreMeta(2);
		if (lead != null && NuclearCraft.TEHook != null && NuclearCraft.TEHook.TELoaded) {
			if (lead.nexusIngotStack != null) {
				thermalExpansionLeadInputReady = registerThermalExpansionLeadInput(lead.nexusIngotStack);
			} else {
				thermalExpansionLeadInputReady = false;
			}
			lead.thermalExpansionInputReady = thermalExpansionLeadInputReady;
		}
	}

	/** Add both Nexus and legacy stacks to recipes using the corresponding ore group. */
	private static boolean synchronizeCraftingInputs(String oreName, ItemStack legacy, ItemStack preferred) {
		if (oreName == null || legacy == null || preferred == null
				|| legacy.getItem() == null || preferred.getItem() == null) return false;
		List<IRecipe> recipes = CraftingManager.getInstance().getRecipeList();
		boolean complete = true;
		for (int i = 0; i < recipes.size(); i++) {
			IRecipe recipe = recipes.get(i);
			if (recipe == null) continue;
			Object inputs = craftingInputs(recipe);
			if (inputs == UNREADABLE_CRAFTING_INPUT || inputs == null) {
				// Keep synchronizing inspectable recipes, but never hide legacy items if any input is unknown.
				complete = false;
				continue;
			}

			if (isForgeOreRecipe(recipe, 0)) {
				if (!synchronizeCraftingInputContainer(inputs, oreName, legacy, preferred)) complete = false;
				continue;
			}

			boolean hasLegacy = craftingInputsContain(inputs, legacy);
			boolean hasPreferred = craftingInputsContain(inputs, preferred);
			if (hasLegacy && hasPreferred) {
				if (craftingInputContainerAcceptsBoth(inputs, oreName, legacy, preferred)) continue;
				// A vanilla recipe may use the two variants in separate slots. Its
				// matcher must alias each ingredient independently, not globally.
				if (!supportsVanillaInputAliases(recipe)) {
					complete = false;
					continue;
				}
				if (hasAnyInputMapping(recipe, legacy, preferred, 0)) continue;
				try {
					recipes.set(i, new MappedInputRecipe(recipe, legacy, preferred, true));
				} catch (Throwable error) {
					complete = false;
				}
				continue;
			}
			if (!hasLegacy && !(hasPreferred && matchesOreName(preferred, oreName))) continue;
			boolean preferredToLegacy = hasLegacy;
			if (hasInputMapping(recipe, legacy, preferred, preferredToLegacy, 0)) continue;
			try {
				recipes.set(i, new MappedInputRecipe(recipe, legacy, preferred, preferredToLegacy));
			} catch (Throwable error) {
				complete = false;
			}
		}
		return complete && craftingInputsAcceptVariant(oreName, legacy, preferred);
	}

	private static Object craftingInputs(IRecipe recipe) {
		return craftingInputs(recipe, 0);
	}

	private static Object craftingInputs(IRecipe recipe, int depth) {
		if (recipe == null) return null;
		if (depth > 8) return UNREADABLE_CRAFTING_INPUT;
		if (recipe instanceof MappedOutputRecipe) {
			return craftingInputs(((MappedOutputRecipe) recipe).delegate, depth + 1);
		}
		if (recipe instanceof MappedInputRecipe) {
			return craftingInputs(((MappedInputRecipe) recipe).delegate, depth + 1);
		}
		if (recipe instanceof ShapedRecipes) return ((ShapedRecipes) recipe).recipeItems;
		if (recipe instanceof ShapelessRecipes) return ((ShapelessRecipes) recipe).recipeItems;
		try {
			if (recipe instanceof ShapedOreRecipe) return ((ShapedOreRecipe) recipe).getInput();
			if (recipe instanceof ShapelessOreRecipe) return ((ShapelessOreRecipe) recipe).getInput();
			Method accessor = recipe.getClass().getMethod("getInput");
			Object inputs = accessor.invoke(recipe);
			if (inputs instanceof Object[] || inputs instanceof List<?>) return inputs;
		} catch (NoSuchMethodException ignored) {
			// Some recipe wrappers expose their original IRecipe only through a delegate field.
		} catch (Throwable ignored) {
			return UNREADABLE_CRAFTING_INPUT;
		}
		for (Class<?> type = recipe.getClass(); type != null; type = type.getSuperclass()) {
			Field[] fields = type.getDeclaredFields();
			for (int i = 0; i < fields.length; i++) {
				Field field = fields[i];
				String name = field.getName().toLowerCase(java.util.Locale.ROOT);
				if (java.lang.reflect.Modifier.isStatic(field.getModifiers())
						|| !(name.equals("input") || name.equals("inputs") || name.equals("ingredients")
							|| name.equals("recipeitems") || name.equals("ingredientlist"))) continue;
				try {
					field.setAccessible(true);
					Object inputs = field.get(recipe);
					if (inputs instanceof ItemStack || inputs instanceof Object[] || inputs instanceof List<?>) return inputs;
				} catch (Throwable ignored) {
					return UNREADABLE_CRAFTING_INPUT;
				}
			}
		}
		for (Class<?> type = recipe.getClass(); type != null; type = type.getSuperclass()) {
			Field[] fields = type.getDeclaredFields();
			for (int i = 0; i < fields.length; i++) {
				Field field = fields[i];
				if (!"delegate".equals(field.getName()) || !IRecipe.class.isAssignableFrom(field.getType())) continue;
				try {
					field.setAccessible(true);
					Object delegate = field.get(recipe);
					if (delegate instanceof IRecipe && delegate != recipe) {
						return craftingInputs((IRecipe) delegate, depth + 1);
					}
				} catch (Throwable ignored) {
					return UNREADABLE_CRAFTING_INPUT;
				}
			}
		}
		return null;
	}

	private static boolean isForgeOreRecipe(IRecipe recipe, int depth) {
		if (recipe == null || depth > 8) return false;
		if (recipe instanceof ShapedOreRecipe || recipe instanceof ShapelessOreRecipe) return true;
		if (recipe instanceof MappedOutputRecipe) {
			return isForgeOreRecipe(((MappedOutputRecipe) recipe).delegate, depth + 1);
		}
		if (recipe instanceof MappedInputRecipe) {
			return isForgeOreRecipe(((MappedInputRecipe) recipe).delegate, depth + 1);
		}
		for (Class<?> type = recipe.getClass(); type != null; type = type.getSuperclass()) {
			Field[] fields = type.getDeclaredFields();
			for (int i = 0; i < fields.length; i++) {
				Field field = fields[i];
				if (!"delegate".equals(field.getName()) || !IRecipe.class.isAssignableFrom(field.getType())) continue;
				try {
					field.setAccessible(true);
					Object delegate = field.get(recipe);
					return delegate instanceof IRecipe
						&& isForgeOreRecipe((IRecipe) delegate, depth + 1);
				} catch (Throwable ignored) {
					return false;
				}
			}
		}
		return false;
	}

	private static boolean synchronizeCraftingInputContainer(Object inputs, String oreName,
			ItemStack legacy, ItemStack preferred) {
		if (inputs instanceof Object[]) {
			Object[] slots = (Object[]) inputs;
			for (int i = 0; i < slots.length; i++) {
				Object replacement = extendCraftingIngredient(slots[i], oreName, legacy, preferred);
				if (replacement != slots[i]) slots[i] = replacement;
			}
			return true;
		}
		if (inputs instanceof List<?>) {
			List<?> slots = (List<?>) inputs;
			for (int i = 0; i < slots.size(); i++) {
				Object current = slots.get(i);
				Object replacement = extendCraftingIngredient(current, oreName, legacy, preferred);
				if (replacement == current) continue;
				try {
					@SuppressWarnings("unchecked")
					List<Object> mutableSlots = (List<Object>) slots;
					mutableSlots.set(i, replacement);
				} catch (Throwable error) {
					return false;
				}
			}
			return true;
		}
		return false;
	}

	private static Object extendCraftingIngredient(Object ingredient, String oreName,
			ItemStack legacy, ItemStack preferred) {
		if (ingredient instanceof String) {
			if (!oreName.equals(ingredient)) return ingredient;
			ArrayList<Object> alternatives = new ArrayList<Object>(OreDictionary.getOres(oreName));
			addAlternative(alternatives, legacy, 1);
			addAlternative(alternatives, preferred, 1);
			return alternatives;
		}
		if (ingredient instanceof ItemStack) {
			ItemStack stack = (ItemStack) ingredient;
			if (!matchesIngredient(stack, legacy) && !matchesIngredient(stack, preferred)
					&& !matchesOreName(stack, oreName)) return ingredient;
			ArrayList<Object> alternatives = new ArrayList<Object>();
			alternatives.add(stack.copy());
			addAlternative(alternatives, legacy, stack.stackSize);
			addAlternative(alternatives, preferred, stack.stackSize);
			return alternatives;
		}
		if (ingredient instanceof List<?>) {
			return extendCraftingAlternatives((List<?>) ingredient, oreName, legacy, preferred);
		}
		return ingredient;
	}

	private static Object extendCraftingAlternatives(List<?> candidates, String oreName,
			ItemStack legacy, ItemStack preferred) {
		boolean relevant = containsStack(candidates, legacy) || containsStack(candidates, preferred)
			|| containsOreNameStack(candidates, oreName);
		if (!relevant || (containsStack(candidates, legacy) && containsStack(candidates, preferred))) return candidates;
		ArrayList<Object> alternatives = new ArrayList<Object>(candidates);
		int amount = 1;
		ItemStack existing = matchingIngredientStack(candidates, legacy);
		if (existing == null) existing = matchingIngredientStack(candidates, preferred);
		if (existing == null) existing = firstOreNameStack(candidates, oreName);
		if (existing != null && existing.stackSize > 0) amount = existing.stackSize;
		addAlternative(alternatives, legacy, amount);
		addAlternative(alternatives, preferred, amount);
		return alternatives;
	}

	private static void addAlternative(List<Object> alternatives, ItemStack stack, int amount) {
		if (stack == null || stack.getItem() == null || containsStack(alternatives, stack)) return;
		ItemStack copy = stack.copy();
		copy.stackSize = amount;
		alternatives.add(copy);
	}

	private static boolean containsStack(List<?> candidates, ItemStack target) {
		return matchingIngredientStack(candidates, target) != null;
	}

	private static ItemStack matchingIngredientStack(Object ingredient, ItemStack target) {
		if (ingredient instanceof ItemStack) {
			ItemStack stack = (ItemStack) ingredient;
			return matchesIngredient(stack, target) ? stack : null;
		}
		if (ingredient instanceof List<?>) {
			List<?> alternatives = (List<?>) ingredient;
			for (int i = 0; i < alternatives.size(); i++) {
				Object candidate = alternatives.get(i);
				if (candidate instanceof ItemStack && matchesIngredient((ItemStack) candidate, target)) {
					return (ItemStack) candidate;
				}
			}
		}
		return null;
	}

	private static boolean containsOreNameStack(List<?> candidates, String oreName) {
		return firstOreNameStack(candidates, oreName) != null;
	}

	private static ItemStack firstOreNameStack(List<?> candidates, String oreName) {
		for (int i = 0; i < candidates.size(); i++) {
			Object candidate = candidates.get(i);
			if (candidate instanceof ItemStack && matchesOreName((ItemStack) candidate, oreName)) {
				return (ItemStack) candidate;
			}
		}
		return null;
	}

	private static boolean craftingInputsContain(Object inputs, ItemStack target) {
		if (inputs instanceof ItemStack) return matchesIngredient((ItemStack) inputs, target);
		if (inputs instanceof Object[]) {
			Object[] slots = (Object[]) inputs;
			for (int i = 0; i < slots.length; i++) {
				if (craftingInputsContain(slots[i], target)) return true;
			}
		}
		if (inputs instanceof List<?>) {
			List<?> slots = (List<?>) inputs;
			for (int i = 0; i < slots.size(); i++) {
				if (craftingInputsContain(slots.get(i), target)) return true;
			}
		}
		if (inputs instanceof String) return matchesOreName(target, (String) inputs);
		return false;
	}

	private static boolean matchesOreName(ItemStack stack, String oreName) {
		if (stack == null || oreName == null) return false;
		int[] oreIds = OreDictionary.getOreIDs(stack);
		for (int i = 0; i < oreIds.length; i++) {
			if (oreName.equals(OreDictionary.getOreName(oreIds[i]))) return true;
		}
		return false;
	}

	private static boolean craftingInputContainerAcceptsBoth(Object inputs, String oreName,
			ItemStack legacy, ItemStack preferred) {
		if (inputs instanceof Object[]) {
			Object[] slots = (Object[]) inputs;
			for (int i = 0; i < slots.length; i++) {
				if (!craftingIngredientAcceptsBoth(slots[i], oreName, legacy, preferred)) return false;
			}
		}
		if (inputs instanceof List<?>) {
			List<?> slots = (List<?>) inputs;
			for (int i = 0; i < slots.size(); i++) {
				if (!craftingIngredientAcceptsBoth(slots.get(i), oreName, legacy, preferred)) return false;
			}
		}
		return true;
	}

	private static boolean craftingIngredientAcceptsBoth(Object ingredient, String oreName,
			ItemStack legacy, ItemStack preferred) {
		if (ingredient instanceof ItemStack) {
			ItemStack stack = (ItemStack) ingredient;
			if (!matchesIngredient(stack, legacy) && !matchesIngredient(stack, preferred)
					&& !matchesOreName(stack, oreName)) return true;
			return matchesIngredient(stack, legacy) && matchesIngredient(stack, preferred);
		}
		if (ingredient instanceof List<?>) {
			List<?> candidates = (List<?>) ingredient;
			boolean relevant = containsStack(candidates, legacy) || containsStack(candidates, preferred)
				|| containsOreNameStack(candidates, oreName);
			return !relevant || (containsStack(candidates, legacy) && containsStack(candidates, preferred));
		}
		if (ingredient instanceof String && oreName.equals(ingredient)) {
			return containsOreDictionaryVariant(oreName, legacy) && containsOreDictionaryVariant(oreName, preferred);
		}
		return true;
	}

	private static boolean hasInputMapping(IRecipe recipe, ItemStack legacy, ItemStack preferred,
			boolean preferredToLegacy, int depth) {
		if (recipe == null || depth > 8) return false;
		if (recipe instanceof MappedInputRecipe) {
			MappedInputRecipe mapped = (MappedInputRecipe) recipe;
			if (sameType(mapped.legacyInput, legacy) && sameType(mapped.preferredInput, preferred)
					&& mapped.preferredToLegacy == preferredToLegacy) return true;
			return hasInputMapping(mapped.delegate, legacy, preferred, preferredToLegacy, depth + 1);
		}
		if (recipe instanceof MappedOutputRecipe) {
			return hasInputMapping(((MappedOutputRecipe) recipe).delegate, legacy, preferred,
				preferredToLegacy, depth + 1);
		}
		for (Class<?> type = recipe.getClass(); type != null; type = type.getSuperclass()) {
			Field[] fields = type.getDeclaredFields();
			for (int i = 0; i < fields.length; i++) {
				Field field = fields[i];
				if (!"delegate".equals(field.getName()) || !IRecipe.class.isAssignableFrom(field.getType())) continue;
				try {
					field.setAccessible(true);
					Object delegate = field.get(recipe);
					return delegate instanceof IRecipe
						&& hasInputMapping((IRecipe) delegate, legacy, preferred, preferredToLegacy, depth + 1);
				} catch (Throwable ignored) {
					return false;
				}
			}
		}
		return false;
	}

	private static boolean hasAnyInputMapping(IRecipe recipe, ItemStack legacy, ItemStack preferred, int depth) {
		if (recipe == null || depth > 8) return false;
		if (recipe instanceof MappedInputRecipe) {
			MappedInputRecipe mapped = (MappedInputRecipe) recipe;
			if (sameType(mapped.legacyInput, legacy) && sameType(mapped.preferredInput, preferred)) return true;
			return hasAnyInputMapping(mapped.delegate, legacy, preferred, depth + 1);
		}
		if (recipe instanceof MappedOutputRecipe) {
			return hasAnyInputMapping(((MappedOutputRecipe) recipe).delegate, legacy, preferred, depth + 1);
		}
		for (Class<?> type = recipe.getClass(); type != null; type = type.getSuperclass()) {
			Field[] fields = type.getDeclaredFields();
			for (int i = 0; i < fields.length; i++) {
				Field field = fields[i];
				if (!"delegate".equals(field.getName()) || !IRecipe.class.isAssignableFrom(field.getType())) continue;
				try {
					field.setAccessible(true);
					Object delegate = field.get(recipe);
					return delegate instanceof IRecipe
						&& hasAnyInputMapping((IRecipe) delegate, legacy, preferred, depth + 1);
				} catch (Throwable ignored) {
					return false;
				}
			}
		}
		return false;
	}

	private static boolean supportsVanillaInputAliases(IRecipe recipe) {
		IRecipe vanilla = findVanillaRecipe(recipe, 0);
		return vanilla != null && (vanilla.getClass() == ShapedRecipes.class
			|| vanilla.getClass() == ShapelessRecipes.class);
	}

	private static IRecipe findVanillaRecipe(IRecipe recipe, int depth) {
		if (recipe == null || depth > 8) return null;
		if (recipe.getClass() == ShapedRecipes.class || recipe.getClass() == ShapelessRecipes.class) return recipe;
		if (recipe instanceof MappedInputRecipe) return findVanillaRecipe(((MappedInputRecipe) recipe).delegate, depth + 1);
		if (recipe instanceof MappedOutputRecipe) return findVanillaRecipe(((MappedOutputRecipe) recipe).delegate, depth + 1);
		for (Class<?> type = recipe.getClass(); type != null; type = type.getSuperclass()) {
			Field[] fields = type.getDeclaredFields();
			for (int i = 0; i < fields.length; i++) {
				Field field = fields[i];
				if (!"delegate".equals(field.getName()) || !IRecipe.class.isAssignableFrom(field.getType())) continue;
				try {
					field.setAccessible(true);
					Object delegate = field.get(recipe);
					return delegate instanceof IRecipe ? findVanillaRecipe((IRecipe) delegate, depth + 1) : null;
				} catch (Throwable ignored) {
					return null;
				}
			}
		}
		return null;
	}

	private static void collectInputMappings(IRecipe recipe, List<MappedInputRecipe> mappings, int depth) {
		if (recipe == null || depth > 8) return;
		if (recipe instanceof MappedInputRecipe) {
			mappings.add((MappedInputRecipe) recipe);
			collectInputMappings(((MappedInputRecipe) recipe).delegate, mappings, depth + 1);
			return;
		}
		if (recipe instanceof MappedOutputRecipe) {
			collectInputMappings(((MappedOutputRecipe) recipe).delegate, mappings, depth + 1);
			return;
		}
		for (Class<?> type = recipe.getClass(); type != null; type = type.getSuperclass()) {
			Field[] fields = type.getDeclaredFields();
			for (int i = 0; i < fields.length; i++) {
				Field field = fields[i];
				if (!"delegate".equals(field.getName()) || !IRecipe.class.isAssignableFrom(field.getType())) continue;
				try {
					field.setAccessible(true);
					Object delegate = field.get(recipe);
					if (delegate instanceof IRecipe) collectInputMappings((IRecipe) delegate, mappings, depth + 1);
				} catch (Throwable ignored) {
					// Any mappings already collected remain usable; inaccessible wrappers are handled fail-closed elsewhere.
				}
				return;
			}
		}
	}

	private static boolean matchesIngredient(ItemStack ingredient, ItemStack target) {
		return ingredient != null && target != null && ingredient.getItem() == target.getItem()
			&& (ingredient.getItemDamage() == OreDictionary.WILDCARD_VALUE
				|| ingredient.getItemDamage() == target.getItemDamage());
	}

	private static boolean matchesVanillaRecipeWithAliases(IRecipe recipe, InventoryCrafting inventory,
			List<MappedInputRecipe> mappings) {
		if (recipe.getClass() == ShapedRecipes.class) {
			ShapedRecipes shaped = (ShapedRecipes) recipe;
			int gridWidth = craftingGridWidth(inventory);
			int gridHeight = craftingGridHeight(inventory);
			if (gridWidth <= 0 || gridHeight <= 0) return false;
			for (int offsetX = 0; offsetX <= gridWidth - shaped.recipeWidth; offsetX++) {
				for (int offsetY = 0; offsetY <= gridHeight - shaped.recipeHeight; offsetY++) {
					if (matchesShapedAliasLayout(shaped, inventory, gridWidth, gridHeight,
							offsetX, offsetY, false, mappings)
							|| matchesShapedAliasLayout(shaped, inventory, gridWidth, gridHeight,
								offsetX, offsetY, true, mappings)) return true;
				}
			}
			return false;
		}
		if (recipe.getClass() == ShapelessRecipes.class) {
			return matchesShapelessAliases((ShapelessRecipes) recipe, inventory, mappings);
		}
		return false;
	}

	/** InventoryCrafting in 1.7.10 exposes its size but not its dimensions. */
	private static int craftingGridWidth(InventoryCrafting inventory) {
		if (inventory == null) return 0;
		int size = inventory.getSizeInventory();
		if (size <= 0) return 0;
		int width = (int) Math.sqrt(size);
		// The supported crafting grids are square (2x2, 3x3, or the NC 5x5 table).
		// For a non-square third-party grid, keep the wrapper's storage size exact
		// and let the vanilla shaped matcher fail closed rather than guess a layout.
		return width * width == size ? width : size;
	}

	private static int craftingGridHeight(InventoryCrafting inventory) {
		if (inventory == null) return 0;
		int size = inventory.getSizeInventory();
		int width = craftingGridWidth(inventory);
		return size <= 0 || width <= 0 ? 0 : size / width;
	}

	private static boolean matchesShapedAliasLayout(ShapedRecipes recipe, InventoryCrafting inventory,
			int gridWidth, int gridHeight, int offsetX, int offsetY, boolean mirrored,
			List<MappedInputRecipe> mappings) {
		for (int x = 0; x < gridWidth; x++) {
			for (int y = 0; y < gridHeight; y++) {
				int recipeX = x - offsetX;
				int recipeY = y - offsetY;
				ItemStack expected = null;
				if (recipeX >= 0 && recipeY >= 0 && recipeX < recipe.recipeWidth && recipeY < recipe.recipeHeight) {
					int ingredientX = mirrored ? recipe.recipeWidth - recipeX - 1 : recipeX;
					expected = recipe.recipeItems[ingredientX + recipeY * recipe.recipeWidth];
				}
				ItemStack actual = inventory.getStackInRowAndColumn(x, y);
				if (expected == null) {
					if (actual != null) return false;
				} else if (!craftingStackMatchesIngredient(actual, expected, mappings)) {
					return false;
				}
			}
		}
		return true;
	}

	private static boolean matchesShapelessAliases(ShapelessRecipes recipe, InventoryCrafting inventory,
			List<MappedInputRecipe> mappings) {
		List<ItemStack> ingredients = recipe.recipeItems;
		int ingredientCount = ingredients.size();
		int[] stackSlots = new int[inventory.getSizeInventory()];
		int stackCount = 0;
		for (int slot = 0; slot < inventory.getSizeInventory(); slot++) {
			if (inventory.getStackInSlot(slot) != null) stackSlots[stackCount++] = slot;
		}
		if (stackCount != ingredientCount) return false;
		int[] matchedStackForIngredient = new int[ingredientCount];
		for (int i = 0; i < matchedStackForIngredient.length; i++) matchedStackForIngredient[i] = -1;
		for (int stack = 0; stack < stackCount; stack++) {
			if (!assignShapelessIngredient(stack, stackSlots, inventory, ingredients,
					matchedStackForIngredient, new boolean[ingredientCount], mappings)) return false;
		}
		return true;
	}

	private static boolean assignShapelessIngredient(int stackIndex, int[] stackSlots,
			InventoryCrafting inventory, List<ItemStack> ingredients, int[] matchedStackForIngredient,
			boolean[] visitedIngredients, List<MappedInputRecipe> mappings) {
		ItemStack actual = inventory.getStackInSlot(stackSlots[stackIndex]);
		for (int ingredient = 0; ingredient < ingredients.size(); ingredient++) {
			if (visitedIngredients[ingredient]
					|| !craftingStackMatchesIngredient(actual, ingredients.get(ingredient), mappings)) continue;
			visitedIngredients[ingredient] = true;
			if (matchedStackForIngredient[ingredient] < 0
					|| assignShapelessIngredient(matchedStackForIngredient[ingredient], stackSlots,
						inventory, ingredients, matchedStackForIngredient, visitedIngredients, mappings)) {
				matchedStackForIngredient[ingredient] = stackIndex;
				return true;
			}
		}
		return false;
	}

	private static boolean craftingStackMatchesIngredient(ItemStack actual, ItemStack expected,
			List<MappedInputRecipe> mappings) {
		if (actual == null || expected == null) return false;
		if (actual.getItem() == expected.getItem() && actual.getItemDamage() == expected.getItemDamage()) return true;
		for (int i = 0; i < mappings.size(); i++) {
			MappedInputRecipe mapping = mappings.get(i);
			if ((sameType(expected, mapping.legacyInput) && sameType(actual, mapping.preferredInput))
					|| (sameType(expected, mapping.preferredInput) && sameType(actual, mapping.legacyInput))) return true;
		}
		return false;
	}

	private static boolean craftingInputsAcceptVariant(String oreName, ItemStack legacy, ItemStack preferred) {
		List<IRecipe> recipes = CraftingManager.getInstance().getRecipeList();
		for (int i = 0; i < recipes.size(); i++) {
			IRecipe recipe = recipes.get(i);
			if (recipe == null) continue;
			Object inputs = craftingInputs(recipe);
			if (inputs == UNREADABLE_CRAFTING_INPUT || inputs == null) return false;
			if (isForgeOreRecipe(recipe, 0)) {
				if (!craftingInputContainerAcceptsBoth(inputs, oreName, legacy, preferred)) return false;
				continue;
			}
			boolean hasLegacy = craftingInputsContain(inputs, legacy);
			boolean hasPreferred = craftingInputsContain(inputs, preferred);
			if (hasLegacy && hasPreferred) {
				if (!craftingInputContainerAcceptsBoth(inputs, oreName, legacy, preferred)
						&& !hasAnyInputMapping(recipe, legacy, preferred, 0)) return false;
			} else if (hasLegacy && !hasInputMapping(recipe, legacy, preferred, true, 0)) {
				return false;
			} else if (hasPreferred && matchesOreName(preferred, oreName)
					&& !hasInputMapping(recipe, legacy, preferred, false, 0)) {
				return false;
			}
		}
		return true;
	}

	/** Invoke the optional TE bridge reflectively so its @Optional method can be stripped safely. */
	private static boolean registerThermalExpansionLeadInput(ItemStack nexusLead) {
		try {
			Class<?> recipes = Class.forName("nc.TERecipes");
			Method method = recipes.getMethod("addHaswellNexusLeadRecipe", ItemStack.class);
			return Boolean.TRUE.equals(method.invoke(null, nexusLead));
		} catch (Throwable error) {
			FMLLog.getLogger().warn("[NuclearCraft] Не удалось подтвердить рецепт Thermal Expansion для Nexus-свинца: {}",
				error.toString());
			return false;
		}
	}

	private static void auditMapping(Mapping mapping) {
		if (mapping.nexusOreStack == null) return;
		ItemStack dust = new ItemStack(NCItems.material, 2, mapping.ncDustMeta);
		ItemStack expectedIngot = mapping.nexusIngotStack != null
			? mapping.nexusIngotStack : new ItemStack(NCItems.material, 1, mapping.ncIngotMeta);

		boolean oreDictionaryReady = containsOreDictionaryVariant(mapping.oreDictionaryName, mapping.nexusOreStack);
		boolean oreInputsReady = NCRecipeHelper.areOreDictionaryInputsSynchronized(
			mapping.oreDictionaryName, mapping.nexusOreStack);
		boolean crusherReady = hasMachineRecipeOutput(CrusherRecipes.instance(), mapping.nexusOreStack, dust);
		boolean rockCrusherReady = hasMachineRecipeOutput(RockCrusherRecipes.instance(),
			mapping.nexusOreStack, dust);
		boolean legacyCrusherReady = sameTypeAndAmount(
			CrusherRecipesOld.smelting().getSmeltingResult(mapping.nexusOreStack), dust);
		boolean factoryOreReady = hasMachineRecipeOutput(FactoryRecipes.instance(), mapping.nexusOreStack,
			withAmount(expectedIngot, 2));
		boolean mekanismReady = !Loader.isModLoaded(MEKANISM_MOD_ID) || mapping.mekanismReady;

		mapping.oreSynchronized = oreDictionaryReady && oreInputsReady && crusherReady
			&& rockCrusherReady && legacyCrusherReady && factoryOreReady
			&& mapping.nexusOreSmeltingReady && mapping.craftingOreInputsReady && mekanismReady;
		if (mapping.nexusIngotMeta >= 0 && mapping.nexusIngotStack == null) mapping.oreSynchronized = false;

		if (mapping.nexusIngotMeta >= 0 && mapping.nexusIngotStack != null) {
			ItemStack oldIngot = new ItemStack(NCItems.material, 1, mapping.ncIngotMeta);
			boolean ingotDictionaryReady = containsOreDictionaryVariant(mapping.ingotDictionaryName,
				mapping.nexusIngotStack);
			boolean ingotInputsReady = NCRecipeHelper.areOreDictionaryInputsSynchronized(
				mapping.ingotDictionaryName, mapping.nexusIngotStack);
			boolean crusherIngotReady = hasMachineRecipeOutput(CrusherRecipes.instance(),
				mapping.nexusIngotStack, new ItemStack(NCItems.material, 1, mapping.ncDustMeta));
			boolean legacyCrusherIngotReady = sameTypeAndAmount(
				CrusherRecipesOld.smelting().getSmeltingResult(mapping.nexusIngotStack),
				new ItemStack(NCItems.material, 1, mapping.ncDustMeta));
			int factoryIngotAmount = mapping.ncOreMeta == 0 ? 2 : 1;
			int factoryPartMeta = mapping.ncOreMeta == 0 ? 12 : mapping.ncOreMeta == 1 ? 6 : 14;
			boolean factoryIngotReady = hasMachineRecipeOutput(FactoryRecipes.instance(),
				withAmount(mapping.nexusIngotStack, factoryIngotAmount),
				new ItemStack(NCItems.parts, 1, factoryPartMeta));
			boolean oldOutputsGone = !hasCraftingOutput(oldIngot)
				&& !hasFurnaceOutput(oldIngot) && !NCRecipeHelper.hasMachineOutput(oldIngot);
			boolean optionalInputsReady = mapping.tconstructInputReady && mapping.thermalExpansionInputReady;

			mapping.ingotSynchronized = mapping.ncSmeltingOutputsReady && mapping.nexusOreSmeltingReady
				&& ingotDictionaryReady && ingotInputsReady && crusherIngotReady && legacyCrusherIngotReady
				&& factoryIngotReady && oldOutputsGone && mapping.craftingOutputsReady
				&& mapping.craftingIngotInputsReady && optionalInputsReady;
			mapping.oreSynchronized = mapping.oreSynchronized && mapping.ingotSynchronized;
		}

		if (mapping.oreSynchronized) {
			FMLLog.getLogger().info("[NuclearCraft] Haswell Nexus {}: руда синхронизирована; metadata {} можно скрыть в NEI.",
				mapping.metal, mapping.ncOreMeta);
		} else {
			FMLLog.getLogger().warn("[NuclearCraft] Haswell Nexus {}: синхронизация неполная; старый вариант metadata {} остаётся видимым в NEI.",
				mapping.metal, mapping.ncOreMeta);
		}
		if (mapping.nexusIngotMeta >= 0) {
			if (mapping.ingotSynchronized) {
				FMLLog.getLogger().info("[NuclearCraft] Haswell Nexus {} ingot: старые выходы заменены, metadata {} можно скрыть в NEI.",
					mapping.metal, mapping.ncIngotMeta);
			} else {
				FMLLog.getLogger().warn("[NuclearCraft] Haswell Nexus {} ingot: синхронизация неполная; NuclearCraft:material metadata {} остаётся видимым в NEI.",
					mapping.metal, mapping.ncIngotMeta);
			}
		}
	}

	private static boolean ensureNexusOreSmelting(Mapping mapping, ItemStack output) {
		if (mapping.nexusOreStack == null || output == null) return false;
		ItemStack current = FurnaceRecipes.smelting().getSmeltingResult(mapping.nexusOreStack);
		if (current != null) return sameTypeAndAmount(current, output);

		// Do not replace an existing Nexus recipe. Add only the equivalent NC
		// smelting route when the item has no furnace recipe at all.
		GameRegistry.addSmelting(mapping.nexusOreStack.copy(), output.copy(), mapping.smeltingExperience);
		return sameTypeAndAmount(FurnaceRecipes.smelting().getSmeltingResult(mapping.nexusOreStack), output);
	}

	private static boolean verifyUnchangedNuclearCraftOreSmelting(Mapping mapping) {
		ItemStack oldOre = new ItemStack(NCBlocks.blockOre, 1, mapping.ncOreMeta);
		ItemStack oldIngot = new ItemStack(NCItems.material, 1, mapping.ncIngotMeta);
		return sameTypeAndAmount(FurnaceRecipes.smelting().getSmeltingResult(oldOre), oldIngot);
	}

	private static boolean remapNuclearCraftSmeltingOutputs(Mapping mapping, ItemStack replacement) {
		ItemStack oldIngot = new ItemStack(NCItems.material, 1, mapping.ncIngotMeta);
		ItemStack oldOre = new ItemStack(NCBlocks.blockOre, 1, mapping.ncOreMeta);
		ItemStack oldDust = new ItemStack(NCItems.material, 1, mapping.ncDustMeta);
		boolean oreResult = replaceSmeltingOutput(oldOre, oldIngot, replacement);
		boolean dustResult = replaceSmeltingOutput(oldDust, oldIngot, replacement);
		return oreResult && dustResult;
	}

	private static boolean replaceSmeltingOutput(ItemStack input, ItemStack oldOutput, ItemStack replacement) {
		Map<ItemStack, ItemStack> smelting = FurnaceRecipes.smelting().getSmeltingList();
		boolean found = false;
		boolean complete = true;
		for (Map.Entry<ItemStack, ItemStack> entry : smelting.entrySet()) {
			if (!sameType(entry.getKey(), input)) continue;
			found = true;
			ItemStack current = entry.getValue();
			if (sameType(current, replacement)) {
				if (current.stackSize != replacement.stackSize) complete = false;
			} else if (sameType(current, oldOutput)) {
				entry.setValue(copyWithAmount(replacement, current.stackSize, current));
			} else {
				complete = false;
			}
		}
		return found && complete && sameTypeAndAmount(
			FurnaceRecipes.smelting().getSmeltingResult(input), replacement);
	}

	private static int remapCraftingOutputs(ItemStack oldOutput, ItemStack replacement) {
		List<IRecipe> recipes = CraftingManager.getInstance().getRecipeList();
		int changed = 0;
		for (int i = 0; i < recipes.size(); i++) {
			IRecipe recipe = recipes.get(i);
			if (recipe == null) continue;
			ItemStack current;
			try {
				current = recipe.getRecipeOutput();
			} catch (Throwable ignored) {
				continue;
			}
			if (!sameType(current, oldOutput)) continue;
			ItemStack mapped = copyWithAmount(replacement, current.stackSize, current);
			if (!replaceOutputField(recipe, current, oldOutput, mapped)) {
				try {
					recipes.set(i, new MappedOutputRecipe(recipe, oldOutput, replacement));
				} catch (Throwable error) {
					FMLLog.getLogger().warn("[NuclearCraft] Не удалось заменить crafting output {}: {}",
						oldOutput, error.toString());
				}
			}
			changed++;
		}
		return changed;
	}

	private static boolean replaceOutputField(IRecipe recipe, ItemStack exposedOutput, ItemStack oldOutput,
			ItemStack replacement) {
		if (recipe instanceof MappedInputRecipe) {
			return replaceOutputField(((MappedInputRecipe) recipe).delegate, exposedOutput, oldOutput, replacement);
		}
		if (recipe instanceof MappedOutputRecipe) {
			return replaceOutputField(((MappedOutputRecipe) recipe).delegate, exposedOutput, oldOutput, replacement);
		}
		for (int pass = 0; pass < 2; pass++) {
			for (Class<?> type = recipe.getClass(); type != null; type = type.getSuperclass()) {
				Field[] fields = type.getDeclaredFields();
				for (int i = 0; i < fields.length; i++) {
					Field field = fields[i];
					if (!ItemStack.class.isAssignableFrom(field.getType())) continue;
					String name = field.getName().toLowerCase(java.util.Locale.ROOT);
					boolean namedOutput = name.indexOf("output") >= 0 || name.indexOf("result") >= 0;
					if (pass == 0 && !namedOutput) continue;
					try {
						field.setAccessible(true);
						Object value = field.get(recipe);
						if (!(value instanceof ItemStack)) continue;
						ItemStack stored = (ItemStack) value;
						if (!sameType(stored, oldOutput)) continue;
						if (pass == 1 && stored != exposedOutput) continue;
						field.set(recipe, replacement);
						ItemStack after = recipe.getRecipeOutput();
						if (sameTypeAndAmount(after, replacement)) return true;
						field.set(recipe, stored);
					} catch (Throwable ignored) {
						// Try another output field or use the IRecipe wrapper fallback.
					}
				}
			}
		}
		return false;
	}

	private static boolean hasCraftingOutput(ItemStack output) {
		List<IRecipe> recipes = CraftingManager.getInstance().getRecipeList();
		for (int i = 0; i < recipes.size(); i++) {
			IRecipe recipe = recipes.get(i);
			if (recipe == null) continue;
			try {
				if (sameType(recipe.getRecipeOutput(), output)) return true;
			} catch (Throwable ignored) {
				// Fail closed: an inaccessible recipe might still produce the old stack.
				return true;
			}
		}
		return false;
	}

	private static boolean hasFurnaceOutput(ItemStack output) {
		for (ItemStack result : FurnaceRecipes.smelting().getSmeltingList().values()) {
			if (sameType(result, output)) return true;
		}
		return false;
	}

	private static boolean hasMachineRecipeOutput(NCRecipeHelper helper, ItemStack input, ItemStack expected) {
		if (helper == null || input == null || expected == null) return false;
		MachineRecipe recipe = helper.findRecipe(input);
		if (recipe == null) return false;
		List<RecipeOutput> outputs = recipe.outputs();
		for (int i = 0; i < outputs.size(); i++) {
			RecipeOutput output = outputs.get(i);
			if (output == null) continue;
			ItemStack stack = output.stack();
			if (stack == null || !(output.chance() >= 1F)) continue;
			stack.stackSize = output.amount();
			if (sameTypeAndAmount(stack, expected)) return true;
		}
		return false;
	}

	private static boolean containsOreDictionaryVariant(String oreName, ItemStack target) {
		if (oreName == null || target == null) return false;
		ArrayList<ItemStack> ores = OreDictionary.getOres(oreName);
		for (int i = 0; i < ores.size(); i++) {
			ItemStack registered = ores.get(i);
			if (registered != null && registered.getItem() == target.getItem()
					&& (registered.getItemDamage() == OreDictionary.WILDCARD_VALUE
						|| registered.getItemDamage() == target.getItemDamage())) return true;
		}
		return false;
	}

	private static void registerOreDictionaryVariant(String oreName, ItemStack stack) {
		if (containsOreDictionaryVariant(oreName, stack)) return;
		OreDictionary.registerOre(oreName, stack.copy());
	}

	private static ItemStack withAmount(ItemStack stack, int amount) {
		if (stack == null) return null;
		ItemStack copy = stack.copy();
		copy.stackSize = amount;
		return copy;
	}

	private static ItemStack copyWithAmount(ItemStack template, int amount, ItemStack oldStack) {
		ItemStack copy = template.copy();
		copy.stackSize = amount;
		if (oldStack != null && oldStack.hasTagCompound()) {
			copy.setTagCompound((NBTTagCompound) oldStack.getTagCompound().copy());
		}
		return copy;
	}

	private static boolean sameType(ItemStack first, ItemStack second) {
		return first != null && second != null && first.getItem() == second.getItem()
			&& first.getItemDamage() == second.getItemDamage();
	}

	private static boolean sameTypeAndAmount(ItemStack first, ItemStack second) {
		return sameType(first, second) && first.stackSize == second.stackSize;
	}

	private static Mapping mappingForOreMeta(int metadata) {
		for (int i = 0; i < MAPPINGS.length; i++) {
			if (MAPPINGS[i].ncOreMeta == metadata) return MAPPINGS[i];
		}
		return null;
	}

	private static Mapping mappingForIngotMeta(int metadata) {
		for (int i = 0; i < MAPPINGS.length; i++) {
			if (MAPPINGS[i].nexusIngotMeta == metadata) return MAPPINGS[i];
		}
		return null;
	}

	/** NEI calls these per exact metadata; uranium ingot deliberately has no mapping. */
	public static boolean shouldHideOldOre(int metadata) {
		if (!initialized || !enabled || !sourceRegistryConfirmed) return false;
		Mapping mapping = mappingForOreMeta(metadata);
		if (mapping == null || !mapping.oreSynchronized || mapping.nexusOreStack == null) return false;
		if (mapping.nexusIngotMeta >= 0 && !shouldHideOldIngot(mapping.ncIngotMeta)) return false;
		ItemStack oldOre = new ItemStack(NCBlocks.blockOre, 1, mapping.ncOreMeta);
		return containsOreDictionaryVariant(mapping.oreDictionaryName, mapping.nexusOreStack)
			&& NCRecipeHelper.areOreDictionaryInputsSynchronized(mapping.oreDictionaryName, mapping.nexusOreStack)
			&& !hasCraftingOutput(oldOre) && !hasFurnaceOutput(oldOre) && !NCRecipeHelper.hasMachineOutput(oldOre)
			&& sameTypeAndAmount(FurnaceRecipes.smelting().getSmeltingResult(mapping.nexusOreStack),
				mapping.nexusIngotMeta >= 0 ? mapping.nexusIngotStack
					: new ItemStack(NCItems.material, 1, mapping.ncIngotMeta));
	}

	public static boolean shouldHideOldIngot(int metadata) {
		if (!initialized || !enabled || !sourceRegistryConfirmed) return false;
		Mapping mapping = mappingForIngotMeta(metadata);
		if (mapping == null || !mapping.ingotSynchronized || mapping.nexusIngotStack == null) return false;
		ItemStack oldIngot = new ItemStack(NCItems.material, 1, mapping.ncIngotMeta);
		return !hasCraftingOutput(oldIngot) && !hasFurnaceOutput(oldIngot)
			&& !NCRecipeHelper.hasMachineOutput(oldIngot)
			&& containsOreDictionaryVariant(mapping.ingotDictionaryName, mapping.nexusIngotStack)
			&& NCRecipeHelper.areOreDictionaryInputsSynchronized(mapping.ingotDictionaryName, mapping.nexusIngotStack);
	}

	private static void refreshNEIIfPresent() {
		if (!Loader.isModLoaded("NotEnoughItems") || !FMLCommonHandler.instance().getSide().isClient()) return;
		try {
			Class<?> integration = Class.forName("nc.crafting.nei.HaswellNexusNEI");
			integration.getMethod("hideSyncedOldItems").invoke(null);
		} catch (ClassNotFoundException ignored) {
			// NEI is optional.
		} catch (Throwable error) {
			FMLLog.getLogger().warn("[NuclearCraft] Не удалось обновить точечные NEI-фильтры Nexus: {}", error.toString());
		}
	}

	private static final class MappedInputRecipe implements IRecipe {
		private final IRecipe delegate;
		private final ItemStack legacyInput;
		private final ItemStack preferredInput;
		private final boolean preferredToLegacy;

		private MappedInputRecipe(IRecipe delegate, ItemStack legacyInput, ItemStack preferredInput,
				boolean preferredToLegacy) {
			this.delegate = delegate;
			this.legacyInput = legacyInput.copy();
			this.preferredInput = preferredInput.copy();
			this.preferredToLegacy = preferredToLegacy;
		}

		@Override
		public boolean matches(InventoryCrafting inventory, net.minecraft.world.World world) {
			if (delegate.matches(inventory, world)) return true;
			IRecipe vanilla = findVanillaRecipe(delegate, 0);
			if (vanilla != null) {
				List<MappedInputRecipe> mappings = new ArrayList<MappedInputRecipe>();
				collectInputMappings(this, mappings, 0);
				return matchesVanillaRecipeWithAliases(vanilla, inventory, mappings);
			}
			return delegate.matches(new MappedInventoryCrafting(
				inventory, legacyInput, preferredInput, preferredToLegacy), world);
		}

		@Override
		public ItemStack getCraftingResult(InventoryCrafting inventory) {
			if (findVanillaRecipe(delegate, 0) != null) return delegate.getCraftingResult(inventory);
			return delegate.getCraftingResult(new MappedInventoryCrafting(
				inventory, legacyInput, preferredInput, preferredToLegacy));
		}

		@Override
		public int getRecipeSize() {
			return delegate.getRecipeSize();
		}

		@Override
		public ItemStack getRecipeOutput() {
			return delegate.getRecipeOutput();
		}
	}

	private static final class MappedInventoryCrafting extends InventoryCrafting {
		private final InventoryCrafting delegate;
		private final ItemStack legacyInput;
		private final ItemStack preferredInput;
		private final boolean preferredToLegacy;

		private MappedInventoryCrafting(InventoryCrafting delegate, ItemStack legacyInput,
				ItemStack preferredInput, boolean preferredToLegacy) {
			super(null, delegate.getWidth(), delegate.getSizeInventory() / delegate.getWidth());
			this.delegate = delegate;
			this.legacyInput = legacyInput;
			this.preferredInput = preferredInput;
			this.preferredToLegacy = preferredToLegacy;
		}

		@Override
		public ItemStack getStackInSlot(int index) {
			return mapInputStack(delegate.getStackInSlot(index));
		}

		@Override
		public ItemStack getStackInRowAndColumn(int row, int column) {
			return mapInputStack(delegate.getStackInRowAndColumn(row, column));
		}

		private ItemStack mapInputStack(ItemStack stack) {
			ItemStack from = preferredToLegacy ? preferredInput : legacyInput;
			if (!matchesIngredient(stack, from)) return stack;
			ItemStack mapped = (preferredToLegacy ? legacyInput : preferredInput).copy();
			mapped.stackSize = stack.stackSize;
			return mapped;
		}
	}

	private static final class MappedOutputRecipe implements IRecipe {
		private final IRecipe delegate;
		private final ItemStack oldOutput;
		private final ItemStack replacement;

		private MappedOutputRecipe(IRecipe delegate, ItemStack oldOutput, ItemStack replacement) {
			this.delegate = delegate;
			this.oldOutput = oldOutput.copy();
			this.replacement = replacement.copy();
		}

		@Override
		public boolean matches(net.minecraft.inventory.InventoryCrafting inventory, net.minecraft.world.World world) {
			return delegate.matches(inventory, world);
		}

		@Override
		public ItemStack getCraftingResult(net.minecraft.inventory.InventoryCrafting inventory) {
			ItemStack output = delegate.getCraftingResult(inventory);
			return sameType(output, oldOutput) ? copyWithAmount(replacement, output.stackSize, output) : output;
		}

		@Override
		public int getRecipeSize() {
			return delegate.getRecipeSize();
		}

		@Override
		public ItemStack getRecipeOutput() {
			ItemStack output = delegate.getRecipeOutput();
			return sameType(output, oldOutput) ? copyWithAmount(replacement, output.stackSize, output) : output;
		}
	}

	private static final class Mapping {
		private final String metal;
		private final String oreDictionaryName;
		private final String ingotDictionaryName;
		private final String nexusOreName;
		private final int ncOreMeta;
		private final int ncIngotMeta;
		private final int ncDustMeta;
		private final int nexusIngotMeta;
		private final float smeltingExperience;
		private Item nexusOre;
		private Item nexusIngot;
		private ItemStack nexusOreStack;
		private ItemStack nexusIngotStack;
		private boolean mekanismReady;
		private boolean nexusOreSmeltingReady;
		private boolean ncSmeltingOutputsReady;
		private boolean craftingOreInputsReady;
		private boolean craftingIngotInputsReady;
		private boolean craftingOutputsReady;
		private boolean tconstructInputReady = true;
		private boolean thermalExpansionInputReady = true;
		private boolean oreSynchronized;
		private boolean ingotSynchronized;

		private Mapping(String metal, String oreDictionaryName, String ingotDictionaryName,
				String nexusOreName, int ncOreMeta, int ncIngotMeta, int ncDustMeta,
				int nexusIngotMeta, float smeltingExperience) {
			this.metal = metal;
			this.oreDictionaryName = oreDictionaryName;
			this.ingotDictionaryName = ingotDictionaryName;
			this.nexusOreName = nexusOreName;
			this.ncOreMeta = ncOreMeta;
			this.ncIngotMeta = ncIngotMeta;
			this.ncDustMeta = ncDustMeta;
			this.nexusIngotMeta = nexusIngotMeta;
			this.smeltingExperience = smeltingExperience;
		}
	}
}
