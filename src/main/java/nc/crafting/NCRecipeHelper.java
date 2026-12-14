package nc.crafting;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;

import cpw.mods.fml.common.registry.GameData;
import nc.NuclearCraft;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;
import nc.crafting.recipe.MachineRecipe;
import nc.crafting.recipe.RecipeInput;
import nc.crafting.recipe.RecipeOutput;

public abstract class NCRecipeHelper {

	public int outputSize, inputSize;

	/** add all your recipes here */
	public abstract void addRecipes();

	public NCRecipeHelper(int inputSize, int outputSize) {
		this.inputSize = inputSize;
		this.outputSize = outputSize;

		this.addRecipes();
		reportLater();
	}

	/**
	 * Рецепты в новом представлении. Старый API (Object[] -> Object[]) оставлен
	 * для совместимости, но внутри всё хранится как {@link MachineRecipe}.
	 */
	private final java.util.List<MachineRecipe> recipes = new java.util.ArrayList<MachineRecipe>();

	/**
	 * Legacy bonus-only recipes created by addChanceRecipe(). New recipes with
	 * mixed guaranteed/chance outputs keep all outputs together in MachineRecipe
	 * and are rolled by their MachineRecipe-aware machine implementation.
	 */
	private final java.util.List<MachineRecipe> chanceRecipes = new java.util.ArrayList<MachineRecipe>();
	
	/**
	 * Индекс «предмет -> рецепты, где он подходит как вход». Позволяет не
	 * перебирать все рецепты при каждом крафте.
	 */
	private final Map<ItemStack, java.util.List<MachineRecipe>> byInput = new HashMap<ItemStack, java.util.List<MachineRecipe>>();
	
	/** Для совместимости со старым кодом: рецепты в виде массивов. */
	private Map<Object[], Object[]> recipeList = new HashMap<Object[], Object[]>();

	/** get the full list of recipes */
	public Map<Object[], Object[]> getRecipes() {
		return this.recipeList;
	}

	/** Имя рецепта для сообщений в лог (задаётся наследниками для понятных предупреждений). */
	protected String recipeName() {
		return getClass().getSimpleName();
	}
	
	/**
	 * Сколько рецептов пропущено из-за отсутствующих руд — по набору рецептов.
	 *
	 * Отсутствие чужой руды (Thermal Expansion, Mekanism, Thaumcraft) — это не
	 * ошибка: мод просто не установлен. Раньше на каждый такой рецепт писалась
	 * отдельная строка WARN, и лог забивался десятками «пропущен: нет руды».
	 * Теперь пропуски считаются, а причина перечисляется одной строкой в конце,
	 * через {@link #logSkipped()}.
	 */
	private final java.util.List<String> skippedReasons = new java.util.ArrayList<String>();
	
	/** Сообщает о пропущенном рецепте: пустой вход/выход обычно значит, что не хватает предмета или руды. */
	private void warnSkipped(String why, Object... objects) {
		// Причину храним без подробностей: в отчёт попадают только имена руд,
		// по которым видно, чей это мод и что его просто нет в сборке.
		if (skippedReasons.size() < 256) {
			skippedReasons.add(why);
		}
	}
	
	// ---------------------------------------------------------------------
	// Отчёт о пропущенных рецептах.
	//
	// Наборы рецептов создаются лениво, при первом обращении к instance(),
	// поэтому часть из них инициализируется уже после preInit. Чтобы ничего
	// не потерять, наборы складываются в PENDING, а итог подводится в конце
	// postInit через logAllSkipped(). Набор, созданный позже, пишет свою
	// строку сам — см. reportLater().
	// ---------------------------------------------------------------------
	
	private static final java.util.List<NCRecipeHelper> PENDING = new java.util.ArrayList<NCRecipeHelper>();
	
	/** Лог мода: одна INFO-строка вместо WARN на каждый отсутствующий мод. */
	private static final org.apache.logging.log4j.Logger LOG = org.apache.logging.log4j.LogManager.getLogger("NuclearCraft");
	
	/** Итог уже подведён: наборы, созданные позже, отчитываются сами. */
	private static boolean reported = false;
	
	/** Запомнить набор для итогового отчёта (вызывается из конструктора). */
	protected void reportLater() {
		if (reported) {
			logOwnSkipReport();
		} else {
			PENDING.add(this);
		}
	}
	
	/** Есть ли у набора пропущенные рецепты (для тестов и отладки). */
	public boolean hasSkipped() {
		return !skippedReasons.isEmpty();
	}
	
	/** Сколько рецептов пропущено в этом наборе. */
	public int skippedCount() {
		return skippedReasons.size();
	}
	
	/** Одна строка по набору — для наборов, созданных после итогового отчёта. */
	private void logOwnSkipReport() {
		if (skippedReasons.isEmpty()) return;
		LOG.info("[NuclearCraft] {}: пропущено рецептов {} — нет соответствующих руд (мод не установлен).",
			recipeName(), skippedReasons.size());
		skippedReasons.clear();
	}
	
	private static boolean initialised = false;
	
	/**
	 * Создать все наборы рецептов машин до итогового отчёта.
	 *
	 * Наборы ленивые (static final instance), поэтому при первом обращении к
	 * ним они строятся в момент, когда OreDictionary уже заполнен чужими
	 * модами, но до postInit. Без этого вызова ни отчёт, ни рецепты не
	 * успевали появиться к открытию NEI.
	 */
	public static void initAll() {
		if (initialised) return;
		initialised = true;
		nc.crafting.machine.AlloyFurnaceRecipes.instance();
		nc.crafting.machine.AssemblerRecipes.instance();
		nc.crafting.machine.CollectorRecipes.instance();
		nc.crafting.machine.CoolerRecipes.instance();
		nc.crafting.machine.CrusherRecipes.instance();
		nc.crafting.machine.CrystallizerRecipes.instance();
		nc.crafting.machine.DecayGeneratorRecipes.instance();
		nc.crafting.machine.DissolverRecipes.instance();
		nc.crafting.machine.EnricherRecipes.instance();
		nc.crafting.machine.ElectrolyserRecipes.instance();
		nc.crafting.machine.FactoryRecipes.instance();
		nc.crafting.machine.FissionRecipes.instance();
		nc.crafting.machine.FluidExtractorRecipes.instance();
		nc.crafting.machine.FusionRecipes.instance();
		nc.crafting.machine.HastenerRecipes.instance();
		nc.crafting.machine.HeliumExtractorRecipes.instance();
		nc.crafting.machine.InfuserRecipes.instance();
		nc.crafting.machine.IoniserRecipes.instance();
		nc.crafting.machine.IrradiatorRecipes.instance();
		nc.crafting.machine.ManufactoryRecipes.instance();
		// Мультиблоки: дистиллер и электролизёр. Без этого вызова их наборы
		// рецептов оставались пустыми до первого открытия интерфейса.
		nc.crafting.multiblock.DistillerRecipes.instance();
		nc.crafting.multiblock.SolidFissionRecipes.instance();
		nc.crafting.multiblock.PebbleFissionRecipes.instance();
		nc.crafting.multiblock.ElectrolyserMultiblockRecipes.instance();
		nc.crafting.multiblock.AssemblerMultiblockRecipes.instance();
		nc.crafting.multiblock.DecayPoolRecipes.instance();
		nc.crafting.multiblock.InfiltratorRecipes.instance();
		nc.crafting.machine.MelterRecipes.instance();
		nc.crafting.machine.OxidiserRecipes.instance();
		nc.crafting.machine.PressurizerRecipes.instance();
		nc.crafting.machine.RecyclerRecipes.instance();
		nc.crafting.machine.RockCrusherRecipes.instance();
		nc.crafting.machine.SeparatorRecipes.instance();
		nc.crafting.machine.CentrifugeRecipes.instance();
		nc.crafting.machine.ChemicalReactorRecipes.instance();
		nc.crafting.machine.SaltMixerRecipes.instance();
		nc.crafting.machine.SupercoolerProcessorRecipes.instance();
		nc.crafting.machine.IngotFormerRecipes.instance();
		nc.crafting.machine.FuelReprocessorRecipes.instance();
		nc.crafting.machine.ExtractorRecipes.instance();
	}
	
	/**
	 * Итог по всем наборам: сколько рецептов пропущено и в скольких наборах.
	 * Пишется на уровне INFO, потому что отсутствие чужих руд (Thermal
	 * Expansion, Mekanism, Thaumcraft, Big Reactors и т.п.) — штатная
	 * ситуация, а не ошибка мода.
	 */
	public static void logAllSkipped() {
		reported = true;
		int sets = 0, total = 0;
		for (int i = 0; i < PENDING.size(); i++) {
			NCRecipeHelper helper = PENDING.get(i);
			if (helper.hasSkipped()) {
				sets++;
				total += helper.skippedCount();
				helper.skippedReasons.clear();
			}
		}
		PENDING.clear();
		if (total == 0) return;
		LOG.info("[NuclearCraft] Пропущено рецептов {} в наборах {}: руды соответствующих модов не найдены "
			+ "(это нормально, если такие моды не установлены).", total, sets);
	}
	
	/** makes sure each item/block is an itemstack */
	public void addRecipe(Object... objects) {
		Object[] stack = new Object[objects.length];
		if(objects.length>this.inputSize+this.outputSize){
			warnSkipped("слишком много предметов (" + objects.length + " > " + (inputSize + outputSize) + ")", objects);
			return;
		}
		for (int i = 0; i < objects.length; i++) {
			if (objects[i] == null) {
				warnSkipped("пустой предмет в позиции " + i, objects);
				return;
			}
			if (objects[i] instanceof String) {
				if (i < inputSize) {
					if (OreDictionary.getOres(((String) objects[i])).size() > 0) {
						stack[i] = new OreStack((String)objects[i],1);
					} else {
						warnSkipped("нет руды \"" + objects[i] + "\" (вход " + i + ")", objects);
						return;
					}
				} else if (!(i - inputSize > outputSize)) {
					ArrayList<ItemStack> ores = prioritisedOres((String) objects[i]);
					if (ores.size() > 0) {
						stack[i] = ores.get(0).copy();
					} else {
						warnSkipped("нет руды \"" + objects[i] + "\" (выход " + i + ")", objects);
						return;
					}
				}
			} else if (objects[i] instanceof OreStack) {
				if (i < inputSize) {
					if (OreDictionary.getOres(((OreStack) objects[i]).oreString).size() > 0) {
						stack[i] = objects[i];
					} else {
						warnSkipped("нет руды \"" + ((OreStack) objects[i]).oreString + "\" (вход " + i + ")", objects);
						return;
					}
				} else if (!(i - inputSize > outputSize)) {
					OreStack ore = (OreStack) objects[i];
					ArrayList<ItemStack> ores = prioritisedOres(ore.oreString);
					if (ores.size() > 0) {
						ItemStack output = ores.get(0).copy();
						output.stackSize = ore.stackSize;
						stack[i] = output;
					} else {
					warnSkipped("нет руды \"" + ore.oreString + "\" (выход " + i + ")", objects);
					return;
				}
				}
			} else if (objects[i] instanceof ItemStack[]) {
				for (int s = 0; s < ((ItemStack[]) objects[i]).length; s++) {   // было i++ — счётчик не менялся
					if (((ItemStack[]) objects[i])[s] == null) {
						warnSkipped("пустой вариант предмета " + s + " в позиции " + i, objects);
						return;
					}
				}
				stack[i] = objects[i];
			} else {
				stack[i] = fixedStack(objects[i]);
			}
		}
		addFinal(stack);
	}

	/** separates the recipe into an input and output list */
	private void addFinal(Object[] stacks) {
		Object[] input = new Object[inputSize], output = new Object[outputSize];

		for (int i = 0; i < stacks.length; i++) {
			if (i < inputSize) {
				input[i] = stacks[i];
			} else if (!(i - inputSize > outputSize)) {
				output[i - inputSize] = stacks[i];
			} else {
				throw new RuntimeException("Recipe is too big!");
			}
		}
		addRecipe(input, output);
	}

	/** turns blocks/items into ItemStacks */
	private ItemStack fixedStack(Object obj) {
		if (obj instanceof ItemStack) {
			return ((ItemStack) obj).copy();
		} else if (obj instanceof Item) {
			return new ItemStack((Item) obj, 1);
		} else {
			if (!(obj instanceof Block)) {
				throw new RuntimeException("Invalid Recipe!");
			}
			return new ItemStack((Block) obj, 1);
		}
	}

	/** adds the two input and output lists */
	private void addRecipe(Object[] input, Object[] output) {
		recipeList.put(convertToArrays(input), output);
		addMachineRecipe(input, output);
	}
	
	/**
	 * Переводит старые массивы во входы/выходы нового вида и кладёт рецепт
	 * в индекс. Пустые позиции (null) становятся «необязательными входами».
	 */
	private void addMachineRecipe(Object[] input, Object[] output) {
		java.util.List<RecipeInput> ins = new java.util.ArrayList<RecipeInput>();
		for (int i = 0; i < input.length; i++) {
			ins.add(toInput(input[i]));
		}
		java.util.List<RecipeOutput> outs = new java.util.ArrayList<RecipeOutput>();
		for (int i = 0; i < output.length; i++) {
			RecipeOutput o = toOutput(output[i]);
			if (o != null) outs.add(o);
		}
		MachineRecipe recipe = new MachineRecipe(ins, outs, 0);
		recipes.add(recipe);
		for (int i = 0; i < ins.size(); i++) {
			RecipeInput in = ins.get(i);
			if (in.isEmpty()) continue;
			for (ItemStack variant : in.variants()) {
				if (variant == null) continue;
				ItemStack key = keyOf(variant);
				java.util.List<MachineRecipe> list = byInput.get(key);
				if (list == null) {
					list = new java.util.ArrayList<MachineRecipe>();
					byInput.put(key, list);
				}
				if (!list.contains(recipe)) list.add(recipe);
			}
		}
	}
	
	/** Ключ индекса: предмет + метаданные, без количества. */
	private static ItemStack keyOf(ItemStack stack) {
		ItemStack key = stack.copy();
		key.stackSize = 1;
		return key;
	}
	
	protected RecipeInput toInput(Object obj) {
		if (obj == null) return RecipeInput.empty();
		if (obj instanceof ItemStack[]) {
			ItemStack[] arr = (ItemStack[]) obj;
			return RecipeInput.of(arr);
		}
		if (obj instanceof ItemStack) return RecipeInput.of((ItemStack) obj);
		if (obj instanceof OreStack) {
			OreStack ore = (OreStack) obj;
			ItemStack[] arr = oreVariants(ore);
			return arr.length == 0 ? RecipeInput.empty() : RecipeInput.of(arr);
		}
		return RecipeInput.empty();
	}
	
	protected RecipeOutput toOutput(Object obj) {
		if (obj == null) return null;
		if (obj instanceof ItemStack) return RecipeOutput.of((ItemStack) obj);
		if (obj instanceof OreStack) {
			ItemStack[] arr = oreVariants((OreStack) obj);
			return arr.length == 0 ? null : RecipeOutput.of(arr[0]);
		}
		return null;
	}
	
	/**
	 * Ore Dictionary entries in configured mod-preference order. The Forge
	 * registration order remains the fallback for unlisted mods.
	 */
	private static ArrayList<ItemStack> prioritisedOres(String oreName) {
		ArrayList<ItemStack> ores = OreDictionary.getOres(oreName);
		String[] priority = NuclearCraft.oreDictPriority;
		if (!NuclearCraft.oreDictPriorityEnabled || priority == null || priority.length == 0 || ores.size() < 2) {
			return ores;
		}

		ArrayList<ItemStack> ordered = new ArrayList<ItemStack>(ores.size());
		for (int i = 0; i < priority.length; i++) {
			if (priority[i] == null) continue;
			String preferredMod = priority[i].trim().toLowerCase(Locale.ROOT);
			if (preferredMod.length() == 0) continue;
			for (int j = 0; j < ores.size(); j++) {
				ItemStack stack = ores.get(j);
				if (stack != null && preferredMod.equals(itemModId(stack)) && !ordered.contains(stack)) {
					ordered.add(stack);
				}
			}
		}
		if (ordered.isEmpty()) return ores;
		for (int i = 0; i < ores.size(); i++) {
			ItemStack stack = ores.get(i);
			if (stack != null && !ordered.contains(stack)) ordered.add(stack);
		}
		return ordered;
	}

	private static String itemModId(ItemStack stack) {
		if (stack == null || stack.getItem() == null) return "";
		String registryName = GameData.getItemRegistry().getNameForObject(stack.getItem());
		if (registryName == null) return "";
		int separator = registryName.indexOf(':');
		return separator < 1 ? "" : registryName.substring(0, separator).toLowerCase(Locale.ROOT);
	}

	/** Все варианты предмета для ore dictionary записи. */
	private static ItemStack[] oreVariants(OreStack ore) {
		ArrayList<ItemStack> ores = prioritisedOres(ore.oreString);
		ItemStack[] arr = new ItemStack[ores.size()];
		for (int i = 0; i < ores.size(); i++) {
			if (ores.get(i) == null) continue;
			arr[i] = ores.get(i).copy();
			arr[i].stackSize = ore.stackSize;
		}
		return arr;
	}
	
	/** Поиск рецепта по входам через индекс, а не перебором всех записей. */
	public MachineRecipe findRecipe(ItemStack... input) {
		if (input == null || input.length == 0) return null;
		java.util.List<MachineRecipe> candidates = null;
		for (int i = 0; i < input.length; i++) {
			if (input[i] == null) continue;
			java.util.List<MachineRecipe> list = indexedRecipesFor(input[i]);
			if (list == null) return null;
			if (candidates == null) {
				candidates = list;
			} else {
				java.util.List<MachineRecipe> both = new java.util.ArrayList<MachineRecipe>();
				for (MachineRecipe r : candidates) if (list.contains(r)) both.add(r);
				candidates = both;
			}
			if (candidates.isEmpty()) return null;
		}
		if (candidates == null) return null;
		for (MachineRecipe r : candidates) {
			if (r.matches(input)) return r;
		}
		return null;
	}

	/** Include wildcard-metadata recipe keys in the fast lookup for a concrete item. */
	private java.util.List<MachineRecipe> indexedRecipesFor(ItemStack stack) {
		ItemStack key = keyOf(stack);
		java.util.List<MachineRecipe> exact = byInput.get(key);
		ItemStack wildcardKey = key.copy();
		wildcardKey.setItemDamage(OreDictionary.WILDCARD_VALUE);
		java.util.List<MachineRecipe> wildcard = byInput.get(wildcardKey);
		if (exact == null) return wildcard;
		if (wildcard == null || wildcard == exact) return exact;

		java.util.List<MachineRecipe> combined = new java.util.ArrayList<MachineRecipe>(exact);
		for (MachineRecipe recipe : wildcard) {
			if (!combined.contains(recipe)) combined.add(recipe);
		}
		return combined;
	}
	
	/**
	 * Добавить рецепт с шансовым выходом: побочный продукт выпадает не всегда.
	 * Например, «дробить руду -> пыль, с 25% ещё и самородок».
	 */
	public void addChanceRecipe(float chance, Object[] inputs, Object[] outputs) {
		java.util.List<RecipeInput> ins = new java.util.ArrayList<RecipeInput>();
		for (int i = 0; i < inputs.length; i++) ins.add(toInput(inputs[i]));
		java.util.List<RecipeOutput> outs = new java.util.ArrayList<RecipeOutput>();
		for (int i = 0; i < outputs.length; i++) {
			Object o = outputs[i];
			if (o instanceof ItemStack) {
				outs.add(RecipeOutput.chance((ItemStack) o, ((ItemStack) o).stackSize, chance));
			} else if (o instanceof OreStack) {
				ItemStack[] arr = oreVariants((OreStack) o);
				if (arr.length > 0) outs.add(RecipeOutput.chance(arr[0], arr[0].stackSize, chance));
			}
		}
		MachineRecipe recipe = new MachineRecipe(ins, outs, 0);
		recipes.add(recipe);
		chanceRecipes.add(recipe);
		indexRecipe(recipe);
	}
	
	/**
	 * Прокрутить шансовые выходы для набора входов. Возвращает только то,
	 * что реально выпало; для каждой подходящей записи бросок свой.
	 */
	public java.util.List<ItemStack> rollChanceOutputs(java.util.Random random, ItemStack... input) {
		java.util.List<ItemStack> out = new java.util.ArrayList<ItemStack>();
		for (MachineRecipe recipe : chanceRecipes) {
			if (!recipe.matches(input)) continue;
			ItemStack[] rolled = recipe.results(random);
			for (int i = 0; i < rolled.length; i++) {
				if (rolled[i] != null) out.add(rolled[i]);
			}
		}
		return out;
	}
	
	/**
	 * Добавить обычный рецепт в новом виде: полный контроль над входами
	 * (пустые позиции, шансы) и выходами.
	 */
	public void addRecipe(MachineRecipe recipe) {
		if (recipe == null) return;
		// Keep the legacy recipe map usable by containers/integrations that query
		// validInput() or getRecipes(). Chance outputs are not representable there,
		// so only guaranteed outputs are mirrored; chance-aware machines use the
		// MachineRecipe directly.
		Object[] legacyInputs = new Object[inputSize];
		for (int i = 0; i < recipe.inputs().size() && i < inputSize; i++) {
			RecipeInput input = recipe.inputs().get(i);
			if (input.isEmpty()) continue;
			ItemStack[] variants = input.variants();
			ItemStack[] copies = new ItemStack[variants.length];
			for (int j = 0; j < variants.length; j++) {
				if (variants[j] == null) continue;
				copies[j] = variants[j].copy();
				copies[j].stackSize = input.amount();
			}
			legacyInputs[i] = copies;
		}
		Object[] legacyOutputs = new Object[outputSize];
		for (int i = 0; i < recipe.outputs().size() && i < outputSize; i++) {
			RecipeOutput output = recipe.outputs().get(i);
			if (output.chance() < 1F) continue;
			ItemStack stack = output.stack();
			if (stack == null) continue;
			stack.stackSize = output.amount();
			legacyOutputs[i] = stack;
		}
		recipeList.put(legacyInputs, legacyOutputs);
		recipes.add(recipe);
		indexRecipe(recipe);
	}
	
	private void indexRecipe(MachineRecipe recipe) {
		for (RecipeInput in : recipe.inputs()) {
			if (in.isEmpty()) continue;
			for (ItemStack variant : in.variants()) {
				if (variant == null) continue;
				ItemStack key = keyOf(variant);
				java.util.List<MachineRecipe> list = byInput.get(key);
				if (list == null) {
					list = new java.util.ArrayList<MachineRecipe>();
					byInput.put(key, list);
				}
				if (!list.contains(recipe)) list.add(recipe);
			}
		}
	}
	
	/** Результаты рецепта с учётом шансов (для машин). */
	public ItemStack[] getOutputWithChance(java.util.Random random, ItemStack... input) {
		MachineRecipe recipe = findRecipe(input);
		if (recipe == null) return new ItemStack[outputSize];
		return recipe.results(random);
	}
	
	/** Все рецепты в новом представлении (для NEI, JEI, отладки). */
	public java.util.List<MachineRecipe> recipes() {
		return java.util.Collections.unmodifiableList(recipes);
	}

	/**
	 * 
	 * @param output
	 *            output stack you wish to find
	 * @param input
	 *            full list of inputs
	 * @return
	 */
	public ItemStack getOutput(int output, ItemStack... input) {
		return getOutput(input)[output];
	}

	/**
	 * 
	 * @param input
	 *            full list of inputs
	 * @return full list of output stacks
	 */
	public ItemStack[] getOutput(ItemStack... input) {
		if (input.length != inputSize) {
			return new ItemStack[outputSize];
		}
		for (int i = 0; i < input.length; i++) {
			if (input[i] == null) {
				return new ItemStack[outputSize];
			}
		}
		Iterator<?> iterator = this.recipeList.entrySet().iterator();

		Map.Entry<?, ?> entry;
		do {
			if (!iterator.hasNext()) {
				return new ItemStack[outputSize];
			}

			entry = (Map.Entry<?, ?>) iterator.next();
		} while (!checkInput(input, (Object[]) entry.getKey()));

		return convertOutput((Object[]) entry.getValue());
	}

	public int getInputSize(int input, ItemStack... output) {
		Object[] inputs = this.getInput(output);
		if (inputs == null) {
			return 1;
		}
		return this.getInputSize(inputs)[input];
	}

	/**
	 * gets the full list of inputs from list of outputs
	 * 
	 * @param input
	 *            stack to check
	 * @return
	 */
	public Object[] getInput(ItemStack... output) {

		if (output.length != outputSize) {
			return new Object[inputSize];
		}
		for (int i = 0; i < output.length; i++) {
			if (output[i] == null) {
				return new Object[inputSize];
			}
		}
		Iterator<?> iterator = this.recipeList.entrySet().iterator();

		Map.Entry<?, ?> entry;
		do {
			if (!iterator.hasNext()) {
				return new Object[inputSize];
			}

			entry = (Map.Entry<?, ?>) iterator.next();
		} while (!checkOutput(output, (Object[]) entry.getValue()));

		return (Object[]) entry.getKey();
	}

	/**
	 * fixed check if the stack is used in any recipe ignoring its stack size
	 * 
	 * @param input
	 *            stack to check
	 * @return validity
	 */
	public boolean validInput(ItemStack input) {
		if (input == null) {
			return false;
		}
		Iterator<?> iterator = this.recipeList.entrySet().iterator();

		Map.Entry<?, ?> entry;
		do {
			if (!iterator.hasNext()) {
				return false;
			}

			entry = (Map.Entry<?, ?>) iterator.next();
		} while (containsStack(input, (Object[]) entry.getKey(), false) == -1);

		return true;
	}

	/**
	 * fixed check if the stack is used in any recipe ignoring its stack size
	 * 
	 * @param output
	 *            stack to check
	 * @return validity
	 */
	public boolean validOutput(ItemStack output) {
		if (output == null) {
			return false;
		}
		Iterator<?> iterator = this.recipeList.entrySet().iterator();

		Map.Entry<?, ?> entry;
		do {
			if (!iterator.hasNext()) {
				return false;
			}

			entry = (Map.Entry<?, ?>) iterator.next();
		} while (containsStack(output, (Object[]) entry.getKey(), false) == -1);

		return true;
	}

	/** fixed */
	private ItemStack[] convertOutput(Object[] output) {
		ItemStack[] stack = new ItemStack[output.length];
		for (int i = 0; i < output.length; i++) {
			if (output[i] instanceof ItemStack) {
				stack[i] = (ItemStack) output[i];
			}else if (output[i] instanceof OreStack) {
				ArrayList<ItemStack> ore = OreDictionary
						.getOres(((OreStack) output[i]).oreString);
				stack[i] = new ItemStack(ore.get(0).getItem(),
						((OreStack) output[i]).stackSize, ore.get(0)
								.getItemDamage());
			}
		}
		return stack;
	}

	private int[] getInputSize(Object[] input) {
		int[] sizes = new int[input.length];
		for (int i = 0; i < input.length; i++) {
			if (input[i] instanceof ItemStack) {
				sizes[i] = ((ItemStack) input[i]).stackSize;
			} else if (input[i] instanceof ItemStack[]) {
				sizes[i] = ((ItemStack[]) input[i])[0].stackSize;
			}
		}
		return sizes;
	}

	private boolean checkInput(ItemStack[] input, Object[] key) {

		if (input.length != key.length && input.length == inputSize) {
			return false;
		}
		for (int i = 0; i < key.length; i++) {
			if (key[i] instanceof ItemStack) {
				if (!equalStack(input[i], (ItemStack) key[i], true)) {
					return false;
				}
			} else if (key[i] instanceof ItemStack[]) {
				if (containsStack(input[i], (ItemStack[]) key[i], true) == -1) {
					return false;
				}
			}
		}
		return true;
	}

	/** fixed */
	private boolean checkOutput(ItemStack[] output, Object[] key) {
		if (output.length != key.length && output.length == inputSize) {
			return false;
		}
		for (int i = 0; i < output.length; i++) {
			if (key[i] instanceof ItemStack) {
				if (!equalStack(output[i], ((ItemStack) key[i]), true)) {
					return false;
				}
			} else if (key[i] instanceof ItemStack[]) {
				if (containsStack(output[i], (ItemStack[]) key[i], true) == -1) {
					return false;
				}
			}
		}
		return true;
	}

	public int containsStack(ItemStack stack, Object[] key, boolean checkSize) {
		for (int i = 0; i < key.length; i++) {
			if (key[i] != null) {
				if (key[i] instanceof ItemStack) {
					if (equalStack(stack, ((ItemStack) key[i]), checkSize)) {
						return i;
					}
				} else if (key[i] instanceof ItemStack[]) {
					for (int s = 0; s < ((ItemStack[]) key[i]).length; s++) {
						if (((ItemStack[]) key[i])[s] != null
								&& ((ItemStack[]) key[i])[s] instanceof ItemStack) {
							if (equalStack(stack, ((ItemStack[]) key[i])[s],
									checkSize)) {
								return i;
							}
						}
					}
				}
			}
		}
		return -1;
	}

	private boolean equalStack(ItemStack stack, ItemStack key, boolean checkSize) {
		//System.out.print(stack.stackSize >= stack.stackSize);
		return stack.getItem() == key.getItem()
				&& (key.getItemDamage() == OreDictionary.WILDCARD_VALUE
					|| stack.getItemDamage() == key.getItemDamage())
				&& (!checkSize || key.stackSize <= stack.stackSize);
	}

	@SuppressWarnings("unused")
	private int findStackSize(ItemStack stack, Object[] key, int pos) {
		if (key[pos] != null) {
			if (key[pos] instanceof ItemStack) {
				if (equalStack(stack, ((ItemStack) key[pos]), false)) {
					return ((ItemStack) key[pos]).stackSize;
				}
			} else if (key[pos] instanceof ItemStack[]) {
				return findStackSize(stack, (ItemStack[]) key[pos], pos);

			}
		}
		return -1;
	}

	private Object[] convertToArrays(Object[] object) {
		Object[] stack = new Object[object.length];
		for (int i = 0; i < object.length; i++) {
			if (object[i] instanceof ItemStack) {
				stack[i] = (ItemStack) object[i];
			} else if (object[i] instanceof ItemStack[]) {
				stack[i] = (ItemStack[])object[i];
			} else if (object[i] instanceof OreStack) {
				OreStack oreStack = (OreStack) object[i];
				ArrayList<ItemStack> ore = prioritisedOres(oreStack.oreString);
				ItemStack[] ores = new ItemStack[ore.size()];
				for (int o = 0; o < ore.size(); o++) {
					if (ore.get(o) == null) continue;
					ores[o] = ore.get(o).copy();
					ores[o].stackSize = oreStack.stackSize;
				}
				stack[i] = ores;
			}
		}
		return stack;
	}

	public OreStack oreStack(String oreString, int stackSize) {
		return new OreStack(oreString, stackSize);
	}

	private static class OreStack extends Object {
		public String oreString;
		public int stackSize;

		public OreStack(String oreString, int stackSize) {
			this.oreString = oreString;
			this.stackSize = stackSize;
		}
	}
}
