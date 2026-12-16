package nc;

import java.io.File;

import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;

/**
 * Чтение конфигов NuclearCraft (config/NuclearCraft/*.cfg).
 *
 * Значения складываются в статические поля {@link NuclearCraft}: так их видят
 * остальные классы мода, а разбор настроек вынесен из главного класса мода
 * и не мешает регистрации блоков и предметов.
 */
public final class NCConfig {
	
	private NCConfig() {}
	
	/** Читает все конфиги. Вызывается из {@link NuclearCraft#preInit}. */
	public static void load() {
	Configuration config = new Configuration(new File("config/NuclearCraft/NCConfig.cfg"));
	Configuration fissionConfig = new Configuration(new File("config/NuclearCraft/FissionConfig.cfg"));
	Configuration fusionConfig = new Configuration(new File("config/NuclearCraft/FusionConfig.cfg"));
	Configuration acceleratorConfig = new Configuration(new File("config/NuclearCraft/AcceleratorConfig.cfg"));
	Configuration toolConfig = new Configuration(new File("config/NuclearCraft/ToolConfig.cfg"));
	config.load();
	fissionConfig.load();
	fusionConfig.load();
	acceleratorConfig.load();
	toolConfig.load();
	
	NuclearCraft.workspace = config.getBoolean("If disabled, all crafting recipes will be vanilla crafting table recipes, and the Heavy Duty Workspace will be disabled", "!: Enable Heavy Duty Workspace", true, "");
	NuclearCraft.workspaceShiftClick = config.getBoolean("If enabled, shift clicking items in the Heavy Duty Workspace will move items into the crafting grid", "!: Enable Shift Click into Workspace Grid", false, "");
	NuclearCraft.nonTECoolerRecipes = config.getBoolean("Enable the vanilla crafting recipes for the advanced reactor coolers EVEN IF Thermal Expansion is not installed", "!: Force Vanilla Crafting of Coolers", false, "");
	
	NuclearCraft.oreGenCopper = config.getBoolean("Generation", "0.0: Copper Ore", true, "");
	NuclearCraft.oreSizeCopper = config.getInt("Chunk Size", "0.0: Copper Ore", 8, 1, 100, "");
	NuclearCraft.oreRarityCopper = config.getInt("Gen Rate", "0.0: Copper Ore", 12, 1, 100, "");
	NuclearCraft.oreMaxHeightCopper = config.getInt("Max Height", "0.0: Copper Ore", 60, 1, 255, "");
	NuclearCraft.oreGenTin = config.getBoolean("Generation", "0.1: Tin Ore", true, "");
	NuclearCraft.oreSizeTin = config.getInt("Chunk Size", "0.1: Tin Ore", 8, 1, 100, "");
	NuclearCraft.oreRarityTin = config.getInt("Gen Rate", "0.1: Tin Ore", 11, 1, 100, "");
	NuclearCraft.oreMaxHeightTin = config.getInt("Max Height", "0.1: Tin Ore", 60, 1, 255, "");
	NuclearCraft.oreGenLead = config.getBoolean("Generation", "0.2: Lead Ore", true, "");
	NuclearCraft.oreSizeLead = config.getInt("Chunk Size", "0.2: Lead Ore", 7, 1, 100, "");
	NuclearCraft.oreRarityLead = config.getInt("Gen Rate", "0.2: Lead Ore", 11, 1, 100, "");
	NuclearCraft.oreMaxHeightLead = config.getInt("Max Height", "0.2: Lead Ore", 40, 1, 255, "");
	NuclearCraft.oreGenSilver = config.getBoolean("Generation", "0.3: Silver Ore", true, "");
	NuclearCraft.oreSizeSilver = config.getInt("Chunk Size", "0.3: Silver Ore", 7, 1, 100, "");
	NuclearCraft.oreRaritySilver = config.getInt("Gen Rate", "0.3: Silver Ore", 10, 1, 100, "");
	NuclearCraft.oreMaxHeightSilver = config.getInt("Max Height", "0.3: Silver Ore", 40, 1, 255, "");
	NuclearCraft.oreGenUranium = config.getBoolean("Generation", "0.4: Uranium Ore", true, "");
	NuclearCraft.oreSizeUranium = config.getInt("Chunk Size", "0.4: Uranium Ore", 10, 1, 100, "");
	NuclearCraft.oreRarityUranium = config.getInt("Gen Rate", "0.4: Uranium Ore", 2, 1, 100, "");
	NuclearCraft.oreMaxHeightUranium = config.getInt("Max Height", "0.4: Uranium Ore", 36, 1, 255, "");
	NuclearCraft.oreGenThorium = config.getBoolean("Generation", "0.5: Thorium Ore", true, "");
	NuclearCraft.oreSizeThorium = config.getInt("Chunk Size", "0.5: Thorium Ore", 7, 1, 100, "");
	NuclearCraft.oreRarityThorium = config.getInt("Gen Rate", "0.5: Thorium Ore", 2, 1, 100, "");
	NuclearCraft.oreMaxHeightThorium = config.getInt("Max Height", "0.5: Thorium Ore", 36, 1, 255, "");
	NuclearCraft.oreGenLithium = config.getBoolean("Generation", "0.6: Lithium Ore", true, "");
	NuclearCraft.oreSizeLithium = config.getInt("Chunk Size", "0.6: Lithium Ore", 7, 1, 100, "");
	NuclearCraft.oreRarityLithium = config.getInt("Gen Rate", "0.6: Lithium Ore", 7, 1, 100, "");
	NuclearCraft.oreMaxHeightLithium = config.getInt("Max Height", "0.6: Lithium Ore", 32, 1, 255, "");
	NuclearCraft.oreGenBoron = config.getBoolean("Generation", "0.7: Boron Ore", true, "");
	NuclearCraft.oreSizeBoron = config.getInt("Chunk Size", "0.7: Boron Ore", 7, 1, 100, "");
	NuclearCraft.oreRarityBoron = config.getInt("Gen Rate", "0.7: Boron Ore", 7, 1, 100, "");
	NuclearCraft.oreMaxHeightBoron = config.getInt("Max Height", "0.7: Boron Ore", 24, 1, 255, "");
	NuclearCraft.oreGenMagnesium = config.getBoolean("Generation", "0.8: Magnesium Ore", true, "");
	NuclearCraft.oreSizeMagnesium = config.getInt("Chunk Size", "0.8: Magnesium Ore", 7, 1, 100, "");
	NuclearCraft.oreRarityMagnesium = config.getInt("Gen Rate", "0.8: Magnesium Ore", 7, 1, 100, "");
	NuclearCraft.oreMaxHeightMagnesium = config.getInt("Max Height", "0.8: Magnesium Ore", 24, 1, 255, "");
	// Per-ore harvest requirements from upstream ore_harvest_levels, ordered as
	// copper, tin, lead, thorium, uranium, boron, lithium, magnesium.
	NuclearCraft.oreHarvestLevels = partIntArray(config, "world_gen", "ore_harvest_levels",
		new int[] {1, 1, 1, 2, 2, 2, 2, 2}, 0, 15,
		"Pickaxe harvest levels in order: copper, tin, lead, thorium, uranium, boron, lithium, magnesium.");
	// Нижние границы генерации руд 2.19d (ore_min_height)
	nc.worldgen.OreHeightConfig.load(config);
	
	// Обновления и журнал
	NuclearCraft.updateCheckEnabled = config.getBoolean("Update Check", "0.9: General", true,
		"Проверять обновления после полного запуска сервера или после подключения клиента к игровому миру.");
	NuclearCraft.updateToken = config.getString("GitHub Token", "0.9: General", "",
		"Необязательный токен GitHub для проверки обновлений. Без него API GitHub тоже работает, но лимит 60 запросов в час на IP.");
	NuclearCraft.oreGenPlutonium = config.getBoolean("Generation", "0.9: Plutonium Ore", true, "");
	NuclearCraft.oreSizePlutonium = config.getInt("Chunk Size", "0.9: Plutonium Ore", 17, 1, 100, "");
	NuclearCraft.oreRarityPlutonium = config.getInt("Gen Rate", "0.9: Plutonium Ore", 1, 1, 100, "");
	NuclearCraft.oreMaxHeightPlutonium = config.getInt("Max Height", "0.9: Plutonium Ore", 255, 1, 255, "");
	
	NuclearCraft.liquidHeliumLakeGen = config.getInt("Liquid Helium Gen Rate in End", "0.10: World Gen", 0, 0, 10, "");

	NuclearCraft.electricCrusherCrushSpeed = config.getInt("Electic Crusher Speed Multiplier", "1.0: RF Machines", 100, 10, 1000, "");
	NuclearCraft.electricCrusherCrushEfficiency = config.getInt("Electic Crusher Efficiency Multiplier", "1.0: RF Machines", 100, 10, 1000, "");
	NuclearCraft.electricFurnaceSmeltSpeed = config.getInt("Electic Furnace Speed Multiplier", "1.0: RF Machines", 100, 10, 1000, "");
	NuclearCraft.electricFurnaceSmeltEfficiency = config.getInt("Electic Furnace Efficiency Multiplier", "1.0: RF Machines", 100, 10, 1000, "");
	NuclearCraft.separatorSpeed = config.getInt("Isotope Separator Speed Multiplier", "1.0: RF Machines", 100, 10, 1000, "");
	NuclearCraft.separatorEfficiency = config.getInt("Isotope Separator Efficiency Multiplier", "1.0: RF Machines", 100, 10, 1000, "");
	NuclearCraft.hastenerSpeed = config.getInt("Decay Hastener Speed Multiplier", "1.0: RF Machines", 100, 10, 1000, "");
	NuclearCraft.hastenerEfficiency = config.getInt("Decay Hastener Efficiency Multiplier", "1.0: RF Machines", 100, 10, 1000, "");
	// Melter (плавильня) — перенесена из NuclearCraft 2.19d
	NuclearCraft.melterSpeed = config.getInt("Melter Speed Multiplier", "1.0: RF Machines", 100, 10, 1000, "");
	NuclearCraft.melterEfficiency = config.getInt("Melter Efficiency Multiplier", "1.0: RF Machines", 100, 10, 1000, "");
	// Pressurizer (пресс)
	NuclearCraft.pressurizerSpeed = config.getInt("Pressurizer Speed Multiplier", "1.0: RF Machines", 100, 10, 1000, "");
	NuclearCraft.pressurizerEfficiency = config.getInt("Pressurizer Efficiency Multiplier", "1.0: RF Machines", 100, 10, 1000, "");
	// Crystallizer (кристаллизатор)
	NuclearCraft.crystallizerSpeed = config.getInt("Crystallizer Speed Multiplier", "1.0: RF Machines", 100, 10, 1000, "");
	NuclearCraft.crystallizerEfficiency = config.getInt("Crystallizer Efficiency Multiplier", "1.0: RF Machines", 100, 10, 1000, "");
	// Infuser (инфузер)
	NuclearCraft.infuserSpeed = config.getInt("Infuser Speed Multiplier", "1.0: RF Machines", 100, 10, 1000, "");
	NuclearCraft.infuserEfficiency = config.getInt("Infuser Efficiency Multiplier", "1.0: RF Machines", 100, 10, 1000, "");
	// Alloy Furnace (плавильная печь)
	NuclearCraft.alloyFurnaceSpeed = config.getInt("Alloy Furnace Speed Multiplier", "1.0: RF Machines", 100, 10, 1000, "");
	NuclearCraft.alloyFurnaceEfficiency = config.getInt("Alloy Furnace Efficiency Multiplier", "1.0: RF Machines", 100, 10, 1000, "");
	// Manufactory (мануфактура)
	NuclearCraft.manufactorySpeed = config.getInt("Manufactory Speed Multiplier", "1.0: RF Machines", 100, 10, 1000, "");
	NuclearCraft.manufactoryEfficiency = config.getInt("Manufactory Efficiency Multiplier", "1.0: RF Machines", 100, 10, 1000, "");
	NuclearCraft.manufactoryOreProcessing = config.getBoolean("Manufactory Ore Processing", "1.0: RF Machines", true,
		"Добавлять в мануфактуру рецепты переработки руд в две пыли по словарю руд.");
	NuclearCraft.manufactoryLogPlanks = config.getInt("Manufactory Planks per Log", "1.0: RF Machines", 6, 1, 64,
		"Количество досок, получаемых из бревна в мануфактуре.");
	NuclearCraft.manufactoryPlankSticks = config.getInt("Manufactory Sticks per Plank", "1.0: RF Machines", 4, 1, 64,
		"Количество палок, получаемых из доски в мануфактуре.");
	// Rock Crusher (дробилка камня)
	NuclearCraft.rockCrusherSpeed = config.getInt("Rock Crusher Speed Multiplier", "1.0: RF Machines", 100, 10, 1000, "");
	NuclearCraft.rockCrusherEfficiency = config.getInt("Rock Crusher Efficiency Multiplier", "1.0: RF Machines", 100, 10, 1000, "");
	NuclearCraft.rockCrusherAlternate = config.getBoolean("Rock Crusher Alternate Recipes", "1.0: RF Machines", false,
		"Использовать альтернативные рецепты гранита и андезита из upstream NuclearCraft.");
	NuclearCraft.centrifugeSpeed = config.getInt("Centrifuge Speed Multiplier", "1.0: RF Machines", 100, 10, 1000, "");
	NuclearCraft.centrifugeEfficiency = config.getInt("Centrifuge Efficiency Multiplier", "1.0: RF Machines", 100, 10, 1000, "");
	NuclearCraft.chemicalReactorSpeed = config.getInt("Chemical Reactor Speed Multiplier", "1.0: RF Machines", 100, 10, 1000, "");
	NuclearCraft.chemicalReactorEfficiency = config.getInt("Chemical Reactor Efficiency Multiplier", "1.0: RF Machines", 100, 10, 1000, "");
	NuclearCraft.saltMixerSpeed = config.getInt("Salt Mixer Speed Multiplier", "1.0: RF Machines", 100, 10, 1000, "");
	NuclearCraft.saltMixerEfficiency = config.getInt("Salt Mixer Efficiency Multiplier", "1.0: RF Machines", 100, 10, 1000, "");
	NuclearCraft.supercoolerProcessorSpeed = config.getInt("Supercooler Speed Multiplier", "1.0: RF Machines", 100, 10, 1000, "");
	NuclearCraft.supercoolerProcessorEfficiency = config.getInt("Supercooler Efficiency Multiplier", "1.0: RF Machines", 100, 10, 1000, "");
	NuclearCraft.enricherSpeed = config.getInt("Enricher Speed Multiplier", "1.0: RF Machines", 100, 10, 1000, "");
	NuclearCraft.enricherEfficiency = config.getInt("Enricher Efficiency Multiplier", "1.0: RF Machines", 100, 10, 1000, "");
	// Mirrors upstream default_processor_recipes_global and recipe toggles [15]/[16].
	NuclearCraft.defaultProcessorRecipesGlobal = config.getBoolean("Default Processor Recipes Global", "1.0: RF Machines", true,
		"Global switch for default recipes; currently gates Enricher and new 2.19d Extractor defaults.");
	NuclearCraft.defaultEnricherRecipes = config.getBoolean("Enricher Default Recipes", "1.0: RF Machines", true,
		"Register the built-in Enricher recipes (upstream default_processor_recipes[15]).");
	NuclearCraft.defaultExtractorRecipes = config.getBoolean("Extractor Default Recipes", "1.0: RF Machines", true,
		"Register the built-in Extractor recipes (upstream default_processor_recipes[16]).");
	NuclearCraft.oreDictPriorityEnabled = config.getBoolean("Ore Dictionary Priority Enabled", "2.1: Other", true,
		"Prefer selected mod IDs when a recipe needs one concrete Ore Dictionary stack.");
	NuclearCraft.oreDictPriority = config.getStringList("Ore Dictionary Priority", "2.1: Other",
		NuclearCraft.oreDictPriority,
		"Mod IDs, in preferred order, for concrete Ore Dictionary recipe stacks. Unlisted mods follow in registration order.");
	NuclearCraft.registerFluidItemBlocks = config.getBoolean("Register Fluid Item Blocks", "2.1: Other", true,
		"Register inventory ItemBlocks for fluid blocks. Set false to improve fluid ingredient handling; fluid blocks and buckets remain usable, but existing ItemBlock stacks may become invalid. Requires a full restart.");
	NuclearCraft.fuelReprocessorSpeed = config.getInt("Fuel Reprocessor Speed Multiplier", "1.0: RF Machines", 100, 10, 1000, "");
	NuclearCraft.fuelReprocessorEfficiency = config.getInt("Fuel Reprocessor Efficiency Multiplier", "1.0: RF Machines", 100, 10, 1000, "");
	NuclearCraft.extractorSpeed = config.getInt("Extractor Speed Multiplier", "1.0: RF Machines", 100, 10, 1000, "");
	NuclearCraft.extractorEfficiency = config.getInt("Extractor Efficiency Multiplier", "1.0: RF Machines", 100, 10, 1000, "");
	NuclearCraft.ingotFormerSpeed = config.getInt("Ingot Former Speed Multiplier", "1.0: RF Machines", 100, 10, 1000, "");
	NuclearCraft.ingotFormerEfficiency = config.getInt("Ingot Former Efficiency Multiplier", "1.0: RF Machines", 100, 10, 1000, "");
	// The legacy scalar remains as a compatibility scale: 20 means 100% of the
	// upstream per-isotope decay_power values; other values scale every fuel.
	NuclearCraft.decayGeneratorRF = config.getInt("Decay Generator RF/t", "1.1: RF Generators", 20, 1, 1000,
		"Compatibility base: 20 preserves the upstream per-isotope output; other values scale all decay powers relative to 20.");
	NuclearCraft.decayGeneratorLifetime = partDoubleArray(config, "1.1: RF Generators", "decay_lifetime",
		NuclearCraft.decayGeneratorLifetime, 1D, 16777215D,
		"Per-isotope decay duration in ticks: thorium, uranium, uranium-238, neptunium-237, plutonium-242, americium-243, curium-246, berkelium-247, californium-252.");
	NuclearCraft.decayGeneratorPower = partDoubleArray(config, "1.1: RF Generators", "decay_power",
		NuclearCraft.decayGeneratorPower, 0D, 32767D,
		"Per-isotope Decay Generator output in RF/t, in the same order as decay_lifetime.");
	// Fluid Extractor (жидкостный экстрактор)
	NuclearCraft.fluidExtractorSpeed = config.getInt("Fluid Extractor Speed Multiplier", "1.0: RF Machines", 100, 10, 1000, "");
	NuclearCraft.fluidExtractorEfficiency = config.getInt("Fluid Extractor Efficiency Multiplier", "1.0: RF Machines", 100, 10, 1000, "");
	// Dissolver (диссолвер)
	NuclearCraft.dissolverSpeed = config.getInt("Dissolver Speed Multiplier", "1.0: RF Machines", 100, 10, 1000, "");
	NuclearCraft.dissolverEfficiency = config.getInt("Dissolver Efficiency Multiplier", "1.0: RF Machines", 100, 10, 1000, "");
	// Radiation (радиация) — отключается этим переключателем; включена по умолчанию.
	NuclearCraft.radiationEnabled = config.getBoolean("Radiation Enabled", "2.0: Radiation", true, "Радиация: доза от предметов, блоков и фона чанка");
	NuclearCraft.radiationHurtThreshold = config.getInt("Radiation Hurt Threshold", "2.0: Radiation", 1000, 1, 1000000, "Доза в мкрад, после которой появляются эффекты");
	NuclearCraft.radiationLethalThreshold = config.getInt("Radiation Lethal Threshold", "2.0: Radiation", 100000, 1, 100000000, "Доза в мкрад, после которой начинается урон");
	NuclearCraft.radiationMeltdownContamination = config.getInt("Meltdown Contamination", "2.0: Radiation", 400, 0, 100000, "Фон чанка в мкрад/тик после аварии реактора");
	NuclearCraft.radiationRadXDuration = config.getInt("Rad-X Protection", "2.0: Radiation", 180, 0, 100000, "Сколько секунд Rad-X защищает от новой дозы");
	NuclearCraft.radiationEffects = config.getStringList("Radiation Effects", "2.0: Radiation",
		new String[] {"1000_confusion@1,hunger@1", "10000_weakness@2,hunger@2", "100000_weakness@3,wither@1"},
		"Эффекты по уровням дозы (мкрад): порог_эффект@уровень, несколько через запятую.\nИмена: weakness, hunger, confusion, poison, wither, regeneration, slowness, mining_fatigue, blindness — или числовой id зелья.");
	// Фоновые источники радиации: измерение, биом и структура (как в 2.19d)
	NuclearCraft.radiationWorlds = config.getStringList("Radiation Dimensions", "2.0: Radiation",
		new String[0],
		"Радиация измерения: id_доза, несколько через запятую. Пример: -1_0.5 для Нижнего мира.");
	NuclearCraft.radiationBiomes = config.getStringList("Radiation Biomes", "2.0: Radiation",
		new String[0],
		"Радиация биома: имя_доза, например minecraft:desert_0.1. Имя берётся из реестра биомов.");
	// Пределы фона: имя/id_доза. Если предел задан, суммарный фон в измерении
	// (или биоме) не поднимается выше него — как radiation_chunk_limit в 2.19d.
	NuclearCraft.radiationWorldLimits = config.getStringList("Radiation Dimension Limits", "2.0: Radiation",
		new String[0], "Предел фона по измерению: id_доза. Пример: -1_500.");
	NuclearCraft.radiationBiomeLimits = config.getStringList("Radiation Biome Limits", "2.0: Radiation",
		new String[0], "Предел фона по биому: имя_доза. Пример: minecraft:desert_50.");
	// getIntList в Configuration 1.7.10 нет: чёрный список задаём строками
	// и разбираем в RadBiomes — кривая строка просто пропускается.
	NuclearCraft.radiationBiomeDimsBlacklist = config.getStringList("Radiation Biomes Dimension Blacklist", "2.0: Radiation",
		new String[0], "Измерения, в которых радиация биомов не учитывается: по одному id в строке.");
	NuclearCraft.radiationStructures = config.getStringList("Radiation Structures", "2.0: Radiation",
		new String[] {"Mineshaft_0.00005", "Stronghold_0.001", "Fortress_0.0025"},
		"Радиация структур: имя_доза через запятую. Пример: Stronghold_0.001.\nИмя — как у файла данных структуры: Mineshaft, Stronghold, Fortress, Temple, Village, ScatteredFeature.");
	NuclearCraft.radiationCheckBlocks = config.getBoolean("Radiation From Blocks", "2.0: Radiation", true, "Учитывать дозу от радиоактивных блоков рядом с игроком");
	NuclearCraft.radiationCheckTileEntities = config.getBoolean("Radiation From Tile Entities", "2.0: Radiation",
		NuclearCraft.radiationCheckBlocks, "Учитывать дозу от работающих радиоактивных тайловых сущностей рядом с игроком");
	NuclearCraft.radiationShieldingItemBlacklist = config.getStringList("Radiation Shielding Item Blacklist", "2.0: Radiation",
		new String[] {"NuclearCraft:helm_hazmat", "NuclearCraft:chest_hazmat", "NuclearCraft:legs_hazmat", "NuclearCraft:boots_hazmat"},
		"Броня, которую нельзя обшить экраном: она уже защищает сама (химзащита, чужие скафандры).");
	NuclearCraft.radiationShieldingCustomStacks = config.getStringList("Radiation Shielding Custom Stacks", "2.0: Radiation",
		new String[0],
		"Чужая броня, которую всё же разрешено обшивать экраном: modid:name.");
	NuclearCraft.radiationShieldingDefaultRecipes = config.getBoolean("Radiation Shielding Default Recipes", "2.0: Radiation", true, "Включить крафт «броня + экран = обшитая броня»");
	NuclearCraft.radiationShieldingLevel = new double[] {
		config.get("2.0: Radiation", "Radiation Shielding Level Light", 0.10D, "Прибавка защиты лёгкого экрана (доля)").getDouble(0.10D),
		config.get("2.0: Radiation", "Radiation Shielding Level Medium", 0.25D, "Прибавка защиты среднего экрана (доля)").getDouble(0.25D),
		config.get("2.0: Radiation", "Radiation Shielding Level Heavy", 0.45D, "Прибавка защиты тяжёлого экрана (доля)").getDouble(0.45D)
	};
	NuclearCraft.radiationScrubberFraction = config.get("2.0: Radiation", "radiation_scrubber_fraction", 0.125D,
		"Доля фоновой радиации чанка, которую скруббер с эффективностью 100% удаляет за один шаг линейной очистки.", 0.001D, 1D).getDouble(0.125D);
	NuclearCraft.radiationScrubberRadius = config.getInt("radiation_scrubber_radius", "2.0: Radiation", 4, 1, 10,
		"Радиус поиска блоков, снижающих эффективность скруббера.");
	NuclearCraft.radiationScrubberNonLinear = config.getBoolean("radiation_scrubber_non_linear", "2.0: Radiation", true,
		"Использовать нелинейное сложение эффективности скрубберов в одном чанке.");
	NuclearCraft.radiationScrubberParam = scrubberDoubleArray(config, "radiation_scrubber_param",
		new double[] {2.14280951676725D, 3D, 4D, 2D}, 1D, 15D,
		"Четыре параметра нелинейного уравнения скруббера: a, b, c, d.");
	NuclearCraft.radiationScrubberTime = scrubberIntArray(config, "radiation_scrubber_time",
		new int[] {12000, 2400, 96000}, 1, Integer.MAX_VALUE,
		"Время обработки одного агента в тиках: бура, RadAway, медленный RadAway.");
	NuclearCraft.radiationScrubberPower = scrubberIntArray(config, "radiation_scrubber_power",
		new int[] {200, 40, 20}, 0, Integer.MAX_VALUE,
		"Энергия скруббера в RF/т: бура, RadAway, медленный RadAway.");
	NuclearCraft.radiationScrubberEfficiency = scrubberDoubleArray(config, "radiation_scrubber_efficiency",
		new double[] {1D, 5D, 0.25D}, 0D, 255D,
		"Множитель эффективности агента: бура, RadAway, медленный RadAway.");
	// Инфильтратор (большая машина 2.19d): числа как в апстриме.
	NuclearCraft.infiltratorTime = config.getInt("Infiltrator Process Time", "1.0: RF Machines", 1600, 20, 128000, "Базовое время операции инфильтратора, тиков");
	NuclearCraft.infiltratorPower = config.getInt("Infiltrator Process Power", "1.0: RF Machines", 320, 1, 128000, "Расход энергии инфильтратора, RF/т");
	NuclearCraft.infiltratorPressureFluids = config.getStringList("Infiltrator Pressure Fluids", "1.0: RF Machines",
		new String[] {"nitrogen@0.8", "argon@0.9", "neon@0.9", "helium@1.0", "liquidHelium@1.0"},
		"Газы давления инфильтратора: имя_жидкости@эффективность, по одному в строке.\nПорядок и числа — как machine_infiltrator_pressure_fluid_efficiency в 2.19d.");
	NuclearCraft.electrolyserSpeed = config.getInt("Electrolyser Speed Multiplier", "1.0: RF Machines", 100, 10, 1000, "");
	NuclearCraft.electrolyserEfficiency = config.getInt("Electrolyser Efficiency Multiplier", "1.0: RF Machines", 100, 10, 1000, "");
	// Part-value arrays used by the port multiblocks; electrode tiers are a local mapping.
	nc.util.MachineParts.DIAPHRAGM_EFFICIENCY = partDoubleArray(config, "1.0: RF Machines",
		"Electrolyser Diaphragm Efficiencies", nc.util.MachineParts.DEFAULT_DIAPHRAGM_EFFICIENCY, 0D, 255D,
		"Efficiencies by material: sintered steel, polyethersulfone, Zirfon.");
	nc.util.MachineParts.DIAPHRAGM_CONTACT_FACTOR = partDoubleArray(config, "1.0: RF Machines",
		"Electrolyser Diaphragm Contact Factors", nc.util.MachineParts.DEFAULT_DIAPHRAGM_CONTACT_FACTOR, 0D, 255D,
		"Electrode-contact power factors by material: sintered steel, polyethersulfone, Zirfon.");
	nc.util.MachineParts.SIEVE_EFFICIENCY = partDoubleArray(config, "1.0: RF Machines",
		"Distiller Sieve Efficiencies", nc.util.MachineParts.DEFAULT_SIEVE_EFFICIENCY, 0D, 255D,
		"Efficiencies by material: steel, polytetrafluoroethene, Hastelloy.");
	nc.util.MachineParts.CATHODE_EFFICIENCY = partDoubleArray(config, "1.0: RF Machines",
		"Multiblock Electrolyser Cathode Efficiencies", nc.util.MachineParts.DEFAULT_CATHODE_EFFICIENCY, 0D, 255D,
		"Efficiencies by metadata: iron, steel, zirconium.");
	nc.util.MachineParts.ANODE_EFFICIENCY = partDoubleArray(config, "1.0: RF Machines",
		"Multiblock Electrolyser Anode Efficiencies", nc.util.MachineParts.DEFAULT_ANODE_EFFICIENCY, 0D, 255D,
		"Efficiencies by metadata: copper, tin, tin-silver.");
	NuclearCraft.oxidiserSpeed = config.getInt("Oxidiser Speed Multiplier", "1.0: RF Machines", 100, 10, 1000, "");
	NuclearCraft.oxidiserEfficiency = config.getInt("Oxidiser Efficiency Multiplier", "1.0: RF Machines", 100, 10, 1000, "");
	NuclearCraft.ioniserSpeed = config.getInt("Ioniser Speed Multiplier", "1.0: RF Machines", 100, 10, 1000, "");
	NuclearCraft.ioniserEfficiency = config.getInt("Ioniser Efficiency Multiplier", "1.0: RF Machines", 100, 10, 1000, "");
	NuclearCraft.irradiatorSpeed = config.getInt("Neutron Irradiator Speed Multiplier", "1.0: RF Machines", 100, 10, 1000, "");
	NuclearCraft.irradiatorEfficiency = config.getInt("Neutron Irradiator Efficiency Multiplier", "1.0: RF Machines", 100, 10, 1000, "");
	// Отдельные ключи Factory наследуют прежнее общее значение Manufactory,
	// если пользователь ещё не настроил эти машины по отдельности.
	NuclearCraft.factorySpeed = config.getInt("Factory Speed Multiplier", "1.0: RF Machines", NuclearCraft.manufactorySpeed, 10, 1000,
		"Скорость Factory; по умолчанию используется прежнее общее значение Manufactory.");
	NuclearCraft.factoryEfficiency = config.getInt("Factory Efficiency Multiplier", "1.0: RF Machines", NuclearCraft.manufactoryEfficiency, 10, 1000,
		"Энергоэффективность Factory; по умолчанию используется прежнее общее значение Manufactory.");
	// Cooler отделён от процессора Supercooler; старое значение переносится
	// как начальное, сохраняя настройку существующих сборок.
	NuclearCraft.coolerSpeed = config.getInt("Cooler Speed Multiplier", "1.0: RF Machines", NuclearCraft.supercoolerProcessorSpeed, 10, 1000,
		"Скорость Cooler; по умолчанию используется прежнее общее значение Supercooler.");
	NuclearCraft.coolerEfficiency = config.getInt("Cooler Efficiency Multiplier", "1.0: RF Machines", NuclearCraft.supercoolerProcessorEfficiency, 10, 1000,
		"Энергоэффективность Cooler; по умолчанию используется прежнее общее значение Supercooler.");
	NuclearCraft.heliumExtractorSpeed = config.getInt("Helium Extractor Speed Multiplier", "1.0: RF Machines", 100, 10, 1000, "");
	NuclearCraft.heliumExtractorEfficiency = config.getInt("Helium Extractor Efficiency Multiplier", "1.0: RF Machines", 100, 10, 1000, "");
	NuclearCraft.assemblerSpeed = config.getInt("Assembler Speed Multiplier", "1.0: RF Machines", 100, 10, 1000, "");
	NuclearCraft.assemblerEfficiency = config.getInt("Assembler Efficiency Multiplier", "1.0: RF Machines", 100, 10, 1000, "");
	NuclearCraft.recyclerSpeed = config.getInt("Fuel Recycler Speed Multiplier", "1.0: RF Machines", 100, 10, 1000, "");
	NuclearCraft.recyclerEfficiency = config.getInt("Fuel Recycler Efficiency Multiplier", "1.0: RF Machines", 100, 10, 1000, "");
	NuclearCraft.reactionGeneratorRF = config.getInt("Reaction Generator RF/t", "1.1: RF Generators", 100, 10, 1000, "");
	NuclearCraft.reactionGeneratorEfficiency = config.getInt("Reaction Generator Efficiency Multiplier", "1.1: RF Generators", 100, 10, 1000, "");
	NuclearCraft.RTGRF = config.getInt("Plutonium RTG RF/t", "1.1: RF Generators", 100, 1, 1000, "");
	NuclearCraft.AmRTGRF = config.getInt("Americium RTG RF/t", "1.1: RF Generators", 40, 1, 1000, "");
	NuclearCraft.CfRTGRF = config.getInt("Californium RTG RF/t", "1.1: RF Generators", 500, 1, 1000, "");
	NuclearCraft.WRTGRF = config.getInt("WRTG RF/t", "1.1: RF Generators", 5, 1, 1000, "");
	NuclearCraft.solarRF = config.getInt("Solar Panel RF/t", "1.1: RF Generators", 10, 1, 1000, "");
	NuclearCraft.nuclearFurnaceCookSpeed = config.getInt("Nuclear Furnace Speed Multiplier", "1.2: Non-RF Machines", 100, 10, 1000, "");
	NuclearCraft.nuclearFurnaceCookEfficiency = config.getInt("Nuclear Furnace Fuel Usage Multiplier", "1.2: Non-RF Machines", 100, 10, 1000, "");
	NuclearCraft.metalFurnaceCookSpeed = config.getInt("Metal Furnace Speed Multiplier", "1.2: Non-RF Machines", 100, 10, 1000, "");
	NuclearCraft.metalFurnaceCookEfficiency = config.getInt("Metal Furnace Fuel Usage Multiplier", "1.2: Non-RF Machines", 100, 10, 1000, "");
	NuclearCraft.crusherCrushSpeed = config.getInt("Crusher Speed Multiplier", "1.2: Non-RF Machines", 100, 10, 1000, "");
	NuclearCraft.crusherCrushEfficiency = config.getInt("Crusher Fuel Usage Multiplier", "1.2: Non-RF Machines", 100, 10, 1000, "");
	NuclearCraft.collectorSpeed = config.getInt("Helium Collector Speed Multiplier", "1.2: Non-RF Machines", 100, 10, 1000, "");
	NuclearCraft.lithiumIonRF = config.getInt("Lithium Ion Battery RF", "1.3: RF Storage", 10000000, 1, 100000000, "");
	NuclearCraft.voltaicPileRF = config.getInt("Voltaic Pile RF", "1.3: RF Storage", 1000000, 1, 100000000, "");
	
	NuclearCraft.steamDecompressRate = config.getInt("Steam Decompressor Rate", "1.4: Steam Manipulators", 2, 1, 100, "");
	NuclearCraft.steamRFUsageRate = config.getInt("Steam Generator Usage Rate", "1.4: Steam Manipulators", 2000, 1, 100000, "");
	
	NuclearCraft.explosionRadius = config.getInt("General Explosion Radius Modifier", "1.5: Explosions", 100, 10, 1000, "");
	
	NuclearCraft.enableNuclearMonster = config.getBoolean("Enable Nuclear Monsters Spawning", "2.0: Mobs", true, "");
	NuclearCraft.feralGhoulEnabled = new boolean[] {
		config.getBoolean("Enable Feral Ghoul Spawning", "2.0: Mobs", true, "Обычный гуль появляется в обычных биомах"),
		config.getBoolean("Enable Glowing Ghoul Spawning", "2.0: Mobs", true, "Светящийся гуль появляется только там, где есть фон радиации")
	};
	NuclearCraft.enablePaul = config.getBoolean("Enable Paul", "2.0: Mobs", false, "Спавнить моба Пауль. По умолчанию выключено.");
	NuclearCraft.enableBrian = config.getBoolean("Enable Brian", "2.0: Mobs", false, "Спавнить моба Брайан. По умолчанию выключено.");
	NuclearCraft.enableNukes = config.getBoolean("Enable Nuclear and Antimatter Weapons", "2.1: Other", true, "");
	NuclearCraft.enableEMP = config.getBoolean("Enable EMP Weapon", "2.1: Other", true, "");
	NuclearCraft.enableLoot = config.getBoolean("Enable Loot in Generated Chests", "2.1: Other", true, "");
	NuclearCraft.lootModifier = config.getInt("Dungeon Loot Frequency", "2.1: Other", 2, 0, 10, "");
	NuclearCraft.extraDrops = config.getBoolean("Enable Extra Mob and Ore Drops", "2.1: Other", true, "");
	
	NuclearCraft.fissionUpdateRate = fissionConfig.getInt("Number of ticks per update of Fission Reactors", "!: Update Rate", 20, 1, 1000, "");
	NuclearCraft.fissionComparatorHeat = fissionConfig.getInt("The heat at which the comparator will emit a full redstone signal", "!: Comparator Heat", 250000, 1, 1000000, "");
	NuclearCraft.fissionMaxLength = fissionConfig.getInt("Fission Reactor Maximum Interior Length", "0: General", 25, 1, 100, "");
	NuclearCraft.fissionRF = fissionConfig.getInt("Fission Reactor RF Production Multiplier", "0: General", 100, 10, 1000, "");
	NuclearCraft.fissionSteam = fissionConfig.getInt("Fission Reactor Steam Production Multiplier", "0: General", 100, 10, 1000, "");
	NuclearCraft.fissionEfficiency = fissionConfig.getInt("Fission Reactor Fuel Efficiency Multiplier", "0: General", 100, 10, 1000, "");
	NuclearCraft.fissionHeat = fissionConfig.getInt("Fission Reactor Heat Production Multiplier", "0: General", 100, 10, 1000, "");
	NuclearCraft.nuclearMeltdowns = fissionConfig.getBoolean("Enable Fission Reactor Meltdowns", "0: General", true, "");
	NuclearCraft.alternateCasing = fissionConfig.getBoolean("Use Alternate Casing Texture", "0: General", false, "");

	NuclearCraft.solidFissionFuelTimeMultiplier = fissionConfig.getInt("Solid Fission Fuel Lifetime Multiplier (%)", "6: Solid Fuel Fission", 100, 10, 1000, "Higher values slow fuel depletion.");
	NuclearCraft.solidFissionHeatMultiplier = fissionConfig.getInt("Solid Fission Heat Production Multiplier (%)", "6: Solid Fuel Fission", 100, 0, 1000, "");
	NuclearCraft.solidFissionEfficiencyMultiplier = fissionConfig.getInt("Solid Fission Fuel Efficiency Multiplier (%)", "6: Solid Fuel Fission", 100, 0, 1000, "");
	NuclearCraft.solidFissionFuelRadiationMultiplier = fissionConfig.getInt("Solid Fission Fuel Radiation Multiplier (%)", "6: Solid Fuel Fission", 100, 0, 1000, "Scales the active radiation emitted by fissioning solid fuel cells.");
	NuclearCraft.solidFissionRFMultiplier = fissionConfig.getInt("Solid Fission RF Production Multiplier (%)", "6: Solid Fuel Fission", 100, 0, 1000, "");
	NuclearCraft.solidFissionSteamMultiplier = fissionConfig.getInt("Solid Fission Steam Production Multiplier (%)", "6: Solid Fuel Fission", 100, 0, 1000, "");
	NuclearCraft.solidFissionModeratorHeatMultiplier = fissionConfig.getInt("Solid Fission Moderator Heat Multiplier (%)", "6: Solid Fuel Fission", 200, 100, 400, "");
	NuclearCraft.solidFissionActiveModeratorFluxMultiplier = fissionConfig.getInt("Redstone-Active Moderator Flux Multiplier (%)", "6: Solid Fuel Fission", 200, 100, 1000, "");
	NuclearCraft.solidFissionActiveModeratorEfficiencyBonus = fissionConfig.getInt("Redstone-Active Moderator Efficiency Bonus (%)", "6: Solid Fuel Fission", 10, 0, 100, "");
	NuclearCraft.solidFissionShieldHeatPerFlux = partDoubleArray(fissionConfig, "6: Solid Fuel Fission", "Neutron Shield Heat Per Flux",
		new double[] {5D, 10D}, 0D, 32767D,
		"Heat generated per neutron-flux unit by Boron-Silver, Gadolinium-Samarium shields, respectively.");
	NuclearCraft.solidFissionShieldEfficiency = partDoubleArray(fissionConfig, "6: Solid Fuel Fission", "Neutron Shield Efficiencies",
		new double[] {0.5D, 0.75D}, 0D, 255D,
		"Efficiency multipliers for Boron-Silver, Gadolinium-Samarium shields, respectively.");
	NuclearCraft.solidFissionMaxLength = fissionConfig.getInt("Solid Fission Maximum Structure Edge Length", "6: Solid Fuel Fission", 32, 3, 32, "");
	NuclearCraft.solidFissionNeutronReach = fissionConfig.getInt("Solid Fission Neutron Reach", "6: Solid Fuel Fission", 4, 1, 32, "");
	NuclearCraft.solidFissionDecayMechanics = fissionConfig.getBoolean("Solid Fission Decay Mechanics", "6: Solid Fuel Fission", false, "");
	NuclearCraft.solidFissionDecayBuildUpTime = fissionConfig.getInt("Solid Fission Decay Build-up Time (ticks)", "6: Solid Fuel Fission", 24000, 1, Integer.MAX_VALUE, "");
	NuclearCraft.pebbleFissionMaxLength = fissionConfig.getInt("Pebble Fission Maximum Structure Edge Length", "8: Pebble Fuel Fission", 32, 3, 32, "");
	NuclearCraft.pebbleFissionFuelTime = partIntArray(fissionConfig, "8: Pebble Fuel Fission", "Pebble Fuel Burn Times",
		new int[] {2166, 2166, 1066, 1066, 2000, 2000, 14400, 2666, 2666, 4800, 4800, 1972, 1972,
			4572, 4572, 3164, 3164, 4354, 3014, 1476, 1476, 1500, 1500, 2420, 2420, 2150, 2150},
		1, Integer.MAX_VALUE,
		"Fuel burn times: legacy Bk/Cf indexes 0-5, then TBU, U-233/U-235, Np-236, Pu-239/Pu-241, mixed, Am-242 and Cm-243/245/247 TRISO profiles.");
	NuclearCraft.pebbleFissionFuelHeat = partIntArray(fissionConfig, "8: Pebble Fuel Fission", "Pebble Fuel Heat Generation",
		new int[] {266, 798, 540, 1620, 288, 864, 40, 216, 648, 120, 360, 292, 876, 126, 378, 182, 546,
			132, 192, 390, 1170, 384, 1152, 238, 714, 268, 804}, 0, 32767,
		"Heat per tick for the 27 TRISO profiles in local fuel-item order; Bk/Cf remain indexes 0-5.");
	NuclearCraft.pebbleFissionFuelEfficiency = partDoubleArray(fissionConfig, "8: Pebble Fuel Fission", "Pebble Fuel Efficiencies",
		new double[] {1.65D, 1.70D, 1.75D, 1.80D, 1.80D, 1.85D, 1.25D, 1.10D, 1.15D, 1.00D, 1.05D,
			1.10D, 1.15D, 1.20D, 1.25D, 1.25D, 1.30D, 1.05D, 1.15D, 1.35D, 1.40D, 1.45D, 1.50D,
			1.50D, 1.55D, 1.55D, 1.60D}, 0D, 32767D,
		"Fuel efficiencies for the 27 TRISO profiles in local fuel-item order; Bk/Cf remain indexes 0-5.");
	NuclearCraft.pebbleFissionFuelCriticality = partIntArray(fissionConfig, "8: Pebble Fuel Fission", "Pebble Fuel Criticality",
		new int[] {62, 31, 51, 25, 60, 30, 199, 66, 33, 87, 43, 60, 30, 84, 42, 71, 35, 80, 68, 55, 27,
			56, 28, 64, 32, 61, 30}, 1, 32767,
		"Criticality thresholds for the 27 TRISO profiles in local fuel-item order; Bk/Cf remain indexes 0-5.");
	NuclearCraft.pebbleFissionFuelIntrinsicFlux = partIntArray(fissionConfig, "8: Pebble Fuel Fission", "Pebble Fuel Intrinsic Flux",
		new int[] {10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10,
			10, 10, 10, 10, 10, 10}, 0, 32767,
		"Intrinsic neutron flux for the 27 TRISO profiles in local fuel-item order; Bk/Cf remain indexes 0-5.");
	NuclearCraft.pebbleFissionFuelDecayFactor = partDoubleArray(fissionConfig, "8: Pebble Fuel Fission", "Pebble Fuel Decay Factors",
		new double[] {0.09D, 0.09D, 0.10D, 0.10D, 0.10D, 0.10D, 0.04D, 0.065D, 0.065D, 0.065D, 0.065D,
			0.07D, 0.07D, 0.075D, 0.075D, 0.075D, 0.075D, 0.075D, 0.075D, 0.08D, 0.08D, 0.085D,
			0.085D, 0.085D, 0.085D, 0.085D, 0.085D}, 0D, 1D,
		"Decay factors for the 27 TRISO profiles in local fuel-item order; Bk/Cf remain indexes 0-5.");
	NuclearCraft.pebbleFissionFuelSelfPriming = partBooleanArray(fissionConfig, "8: Pebble Fuel Fission", "Pebble Fuel Self-Priming",
		new boolean[] {false, false, true, true, true, true, false, false, false, false, false, false, false, false,
			false, false, false, false, false, false, false, false, false, false, false, false, false},
		"Self-priming flags for the 27 TRISO profiles in local fuel-item order; Bk/Cf remain indexes 0-5.");
	NuclearCraft.pebbleFissionFuelRadiation = partDoubleArray(fissionConfig, "8: Pebble Fuel Fission", "Pebble Fuel Radiation",
		NuclearCraft.pebbleFissionFuelRadiation, 0D, 1000D,
		"Active radiation per tick for the 27 TRISO profiles in local fuel-item order; Bk/Cf remain indexes 0-5.");
	NuclearCraft.pebbleFissionCoolerCoolingRates = partIntArray(fissionConfig, "8: Pebble Fuel Fission", "Pebble Gas Cooler Cooling Rates",
		new int[] {60, 110, 125, 115, 75, 100, 120, 105, 85, 80, 65, 95, 70, 50, 55, 90}, 0, 32767,
		"Maximum input coolant rate (mB/t) per Pebble gas cooler for oxygen, hydrogen, helium, nitrogen, fluorine, methane, carbon dioxide, carbon monoxide, ethene, ethyne, fluoromethane, ammonia, diborane, sulfur dioxide, sulfur trioxide and sulfur hexafluoride.");
	NuclearCraft.pebbleFissionCoolingEfficiencyLeniency = fissionConfig.getInt("Pebble Fuel Cooling Efficiency Leniency",
		"8: Pebble Fuel Fission", 10, 0, 32767,
		"Cooling allowance added to the upstream Pebble Fission undercooling calculation before fuel burn speed increases.");
	nc.util.MachineParts.FISSION_MODERATOR_FLUX = partIntArray(fissionConfig, "6: Solid Fuel Fission",
		"Solid Fission Moderator Flux Factors", nc.util.MachineParts.DEFAULT_FISSION_MODERATOR_FLUX, 0, 32767,
		"Flux contribution by moderator: graphite, beryllium, heavy water.");
	nc.util.MachineParts.FISSION_MODERATOR_EFFICIENCY = partDoubleArray(fissionConfig, "6: Solid Fuel Fission",
		"Solid Fission Moderator Efficiencies", nc.util.MachineParts.DEFAULT_FISSION_MODERATOR_EFFICIENCY, 0D, 255D,
		"Efficiency by moderator: graphite, beryllium, heavy water.");
	nc.util.MachineParts.HEATER_COOLING = partIntArray(fissionConfig, "7: Salt Fuel Fission",
		"Salt Fission Heater Cooling Rates", nc.util.MachineParts.DEFAULT_HEATER_COOLING, 0, 32767,
		"Cooling rates by upstream variant index; index 5 is nether brick and index 6 is glowstone.");

	NuclearCraft.baseRFLEU = fissionConfig.getInt("LEU Base Power", "1: Fission Fuel Base Power/Steam Production", 200, 20, 2000, "");
	NuclearCraft.baseRFHEU = fissionConfig.getInt("HEU Base Power", "1: Fission Fuel Base Power/Steam Production", 800, 80, 8000, "");
	NuclearCraft.baseRFLEP = fissionConfig.getInt("LEP Base Power", "1: Fission Fuel Base Power/Steam Production", 400, 40, 4000, "");
	NuclearCraft.baseRFHEP = fissionConfig.getInt("HEP Base Power", "1: Fission Fuel Base Power/Steam Production", 1600, 160, 16000, "");
	NuclearCraft.baseRFMOX = fissionConfig.getInt("MOX Base Power", "1: Fission Fuel Base Power/Steam Production", 500, 50, 5000, "");
	NuclearCraft.baseRFTBU = fissionConfig.getInt("TBU Base Power", "1: Fission Fuel Base Power/Steam Production", 100, 10, 1000, "");
	NuclearCraft.baseRFLEUOx = fissionConfig.getInt("LEU-Ox Base Power", "1: Fission Fuel Base Power/Steam Production", 300, 30, 3000, "");
	NuclearCraft.baseRFHEUOx = fissionConfig.getInt("HEU-Ox Base Power", "1: Fission Fuel Base Power/Steam Production", 1200, 120, 12000, "");
	NuclearCraft.baseRFLEPOx = fissionConfig.getInt("LEP-Ox Base Power", "1: Fission Fuel Base Power/Steam Production", 600, 60, 6000, "");
	NuclearCraft.baseRFHEPOx = fissionConfig.getInt("HEP-Ox Base Power", "1: Fission Fuel Base Power/Steam Production", 2400, 240, 24000, "");
	NuclearCraft.baseRFTBUOx = fissionConfig.getInt("TBU-Ox Base Power", "1: Fission Fuel Base Power/Steam Production", 150, 15, 1500, "");
	
	NuclearCraft.baseRFLEN = fissionConfig.getInt("LEN Base Power", "1: Fission Fuel Base Power/Steam Production", 150, 15, 1500, "");
	NuclearCraft.baseRFHEN = fissionConfig.getInt("HEN Base Power", "1: Fission Fuel Base Power/Steam Production", 600, 60, 6000, "");
	NuclearCraft.baseRFLEA = fissionConfig.getInt("LEA Base Power", "1: Fission Fuel Base Power/Steam Production", 300, 30, 3000, "");
	NuclearCraft.baseRFHEA = fissionConfig.getInt("HEA Base Power", "1: Fission Fuel Base Power/Steam Production", 1200, 120, 12000, "");
	NuclearCraft.baseRFLEC = fissionConfig.getInt("LEC Base Power", "1: Fission Fuel Base Power/Steam Production", 500, 50, 5000, "");
	NuclearCraft.baseRFHEC = fissionConfig.getInt("HEC Base Power", "1: Fission Fuel Base Power/Steam Production", 2000, 200, 20000, "");
	NuclearCraft.baseRFLENOx = fissionConfig.getInt("LEN-Ox Base Power", "1: Fission Fuel Base Power/Steam Production", 225, 22, 2250, "");
	NuclearCraft.baseRFHENOx = fissionConfig.getInt("HEN-Ox Base Power", "1: Fission Fuel Base Power/Steam Production", 900, 90, 9000, "");
	NuclearCraft.baseRFLEAOx = fissionConfig.getInt("LEA-Ox Base Power", "1: Fission Fuel Base Power/Steam Production", 450, 45, 4500, "");
	NuclearCraft.baseRFHEAOx = fissionConfig.getInt("HEA-Ox Base Power", "1: Fission Fuel Base Power/Steam Production", 1800, 180, 18000, "");
	NuclearCraft.baseRFLECOx = fissionConfig.getInt("LEC-Ox Base Power", "1: Fission Fuel Base Power/Steam Production", 750, 75, 7500, "");
	NuclearCraft.baseRFHECOx = fissionConfig.getInt("HEC-Ox Base Power", "1: Fission Fuel Base Power/Steam Production", 3000, 300, 30000, "");
	
	NuclearCraft.baseFuelLEU = fissionConfig.getInt("LEU Usage Rate", "2: Fission Fuel Usage Rate", 25000, 2500, 250000, "");
	NuclearCraft.baseFuelHEU = fissionConfig.getInt("HEU Usage Rate", "2: Fission Fuel Usage Rate", 25000, 2500, 250000, "");
	NuclearCraft.baseFuelLEP = fissionConfig.getInt("LEP Usage Rate", "2: Fission Fuel Usage Rate", 50000, 5000, 500000, "");
	NuclearCraft.baseFuelHEP = fissionConfig.getInt("HEP Usage Rate", "2: Fission Fuel Usage Rate", 50000, 5000, 500000, "");
	NuclearCraft.baseFuelMOX = fissionConfig.getInt("MOX Usage Rate", "2: Fission Fuel Usage Rate", 37500, 3750, 375000, "");
	NuclearCraft.baseFuelTBU = fissionConfig.getInt("TBU Usage Rate", "2: Fission Fuel Usage Rate", 12500, 1250, 125000, "");
	NuclearCraft.baseFuelLEUOx = fissionConfig.getInt("LEU-Ox Usage Rate", "2: Fission Fuel Usage Rate", 25000, 2500, 250000, "");
	NuclearCraft.baseFuelHEUOx = fissionConfig.getInt("HEU-Ox Usage Rate", "2: Fission Fuel Usage Rate", 25000, 2500, 250000, "");
	NuclearCraft.baseFuelLEPOx = fissionConfig.getInt("LEP-Ox Usage Rate", "2: Fission Fuel Usage Rate", 50000, 5000, 500000, "");
	NuclearCraft.baseFuelHEPOx = fissionConfig.getInt("HEP-Ox Usage Rate", "2: Fission Fuel Usage Rate", 50000, 5000, 500000, "");
	NuclearCraft.baseFuelTBUOx = fissionConfig.getInt("TBU-Ox Usage Rate", "2: Fission Fuel Usage Rate", 12500, 1250, 125000, "");
	
	NuclearCraft.baseFuelLEN = fissionConfig.getInt("LEN Usage Rate", "2: Fission Fuel Usage Rate", 12500, 1250, 125000, "");
	NuclearCraft.baseFuelHEN = fissionConfig.getInt("HEN Usage Rate", "2: Fission Fuel Usage Rate", 12500, 1250, 125000, "");
	NuclearCraft.baseFuelLEA = fissionConfig.getInt("LEA Usage Rate", "2: Fission Fuel Usage Rate", 25000, 2500, 250000, "");
	NuclearCraft.baseFuelHEA = fissionConfig.getInt("HEA Usage Rate", "2: Fission Fuel Usage Rate", 25000, 2500, 250000, "");
	NuclearCraft.baseFuelLEC = fissionConfig.getInt("LEC Usage Rate", "2: Fission Fuel Usage Rate", 37500, 3750, 375000, "");
	NuclearCraft.baseFuelHEC = fissionConfig.getInt("HEC Usage Rate", "2: Fission Fuel Usage Rate", 37500, 3750, 375000, "");
	NuclearCraft.baseFuelLENOx = fissionConfig.getInt("LEN-Ox Usage Rate", "2: Fission Fuel Usage Rate", 12500, 1250, 125000, "");
	NuclearCraft.baseFuelHENOx = fissionConfig.getInt("HEN-Ox Usage Rate", "2: Fission Fuel Usage Rate", 12500, 1250, 125000, "");
	NuclearCraft.baseFuelLEAOx = fissionConfig.getInt("LEA-Ox Usage Rate", "2: Fission Fuel Usage Rate", 25000, 2500, 250000, "");
	NuclearCraft.baseFuelHEAOx = fissionConfig.getInt("HEA-Ox Usage Rate", "2: Fission Fuel Usage Rate", 25000, 2500, 250000, "");
	NuclearCraft.baseFuelLECOx = fissionConfig.getInt("LEC-Ox Usage Rate", "2: Fission Fuel Usage Rate", 37500, 3750, 375000, "");
	NuclearCraft.baseFuelHECOx = fissionConfig.getInt("HEC-Ox Usage Rate", "2: Fission Fuel Usage Rate", 37500, 3750, 375000, "");
	
	NuclearCraft.baseHeatLEU = fissionConfig.getInt("LEU Base Heat", "3: Fission Fuel Base Heat", 80, 8, 800, "");
	NuclearCraft.baseHeatHEU = fissionConfig.getInt("HEU Base Heat", "3: Fission Fuel Base Heat", 640, 64, 6400, "");
	NuclearCraft.baseHeatLEP = fissionConfig.getInt("LEP Base Heat", "3: Fission Fuel Base Heat", 200, 20, 2000, "");
	NuclearCraft.baseHeatHEP = fissionConfig.getInt("HEP Base Heat", "3: Fission Fuel Base Heat", 1600, 160, 16000, "");
	NuclearCraft.baseHeatMOX = fissionConfig.getInt("MOX Base Heat", "3: Fission Fuel Base Heat", 240, 24, 2400, "");
	NuclearCraft.baseHeatTBU = fissionConfig.getInt("TBU Base Heat", "3: Fission Fuel Base Heat", 20, 2, 200, "");
	NuclearCraft.baseHeatLEUOx = fissionConfig.getInt("LEU-Ox Base Heat", "3: Fission Fuel Base Heat", 100, 10, 1000, "");
	NuclearCraft.baseHeatHEUOx = fissionConfig.getInt("HEU-Ox Base Heat", "3: Fission Fuel Base Heat", 800, 80, 8000, "");
	NuclearCraft.baseHeatLEPOx = fissionConfig.getInt("LEP-Ox Base Heat", "3: Fission Fuel Base Heat", 250, 25, 2500, "");
	NuclearCraft.baseHeatHEPOx = fissionConfig.getInt("HEP-Ox Base Heat", "3: Fission Fuel Base Heat", 2000, 200, 20000, "");
	NuclearCraft.baseHeatTBUOx = fissionConfig.getInt("TBU-Ox Base Heat", "3: Fission Fuel Base Heat", 25, 2, 250, "");
	
	NuclearCraft.baseHeatLEN = fissionConfig.getInt("LEN Base Heat", "3: Fission Fuel Base Heat", 40, 4, 400, "");
	NuclearCraft.baseHeatHEN = fissionConfig.getInt("HEN Base Heat", "3: Fission Fuel Base Heat", 320, 32, 3200, "");
	NuclearCraft.baseHeatLEA = fissionConfig.getInt("LEA Base Heat", "3: Fission Fuel Base Heat", 120, 12, 1200, "");
	NuclearCraft.baseHeatHEA = fissionConfig.getInt("HEA Base Heat", "3: Fission Fuel Base Heat", 960, 96, 9600, "");
	NuclearCraft.baseHeatLEC = fissionConfig.getInt("LEC Base Heat", "3: Fission Fuel Base Heat", 300, 30, 3000, "");
	NuclearCraft.baseHeatHEC = fissionConfig.getInt("HEC Base Heat", "3: Fission Fuel Base Heat", 2400, 240, 24000, "");
	NuclearCraft.baseHeatLENOx = fissionConfig.getInt("LEN-Ox Base Heat", "3: Fission Fuel Base Heat", 50, 5, 500, "");
	NuclearCraft.baseHeatHENOx = fissionConfig.getInt("HEN-Ox Base Heat", "3: Fission Fuel Base Heat", 400, 40, 4000, "");
	NuclearCraft.baseHeatLEAOx = fissionConfig.getInt("LEA-Ox Base Heat", "3: Fission Fuel Base Heat", 150, 15, 1500, "");
	NuclearCraft.baseHeatHEAOx = fissionConfig.getInt("HEA-Ox Base Heat", "3: Fission Fuel Base Heat", 1200, 120, 12000, "");
	NuclearCraft.baseHeatLECOx = fissionConfig.getInt("LEC-Ox Base Heat", "3: Fission Fuel Base Heat", 375, 37, 3750, "");
	NuclearCraft.baseHeatHECOx = fissionConfig.getInt("HEC-Ox Base Heat", "3: Fission Fuel Base Heat", 3000, 300, 30000, "");
	
	NuclearCraft.standardCool = fissionConfig.getInt("Standard Cooler", "5: Cooler Base Cooling Rates (H/t)", 30, 1, 250, "");
	NuclearCraft.waterCool = fissionConfig.getInt("Water Cooler", "5: Cooler Base Cooling Rates (H/t)", 30, 1, 250, "");
	NuclearCraft.cryotheumCool = fissionConfig.getInt("Cryotheum Cooler", "5: Cooler Base Cooling Rates (H/t)", 80, 1, 250, "");
	NuclearCraft.redstoneCool = fissionConfig.getInt("Redstone Cooler", "5: Cooler Base Cooling Rates (H/t)", 80, 1, 250, "");
	NuclearCraft.enderiumCool = fissionConfig.getInt("Enderium Cooler", "5: Cooler Base Cooling Rates (H/t)", 80, 1, 250, "");
	NuclearCraft.glowstoneCool = fissionConfig.getInt("Glowstone Cooler", "5: Cooler Base Cooling Rates (H/t)", 80, 1, 250, "");
	NuclearCraft.heliumCool = fissionConfig.getInt("Liquid Helium Cooler", "5: Cooler Base Cooling Rates (H/t)", 125, 1, 250, "");
	NuclearCraft.coolantCool = fissionConfig.getInt("IC2 Coolant Cooler", "5: Cooler Base Cooling Rates (H/t)", 80, 1, 250, "");
	NuclearCraft.quartzCool = fissionConfig.getInt("Quartz Cooler", "5: Cooler Base Cooling Rates (H/t)", 60, 1, 250, "");
	NuclearCraft.goldCool = fissionConfig.getInt("Gold Cooler", "5: Cooler Base Cooling Rates (H/t)", 80, 1, 250, "");
	NuclearCraft.lapisCool = fissionConfig.getInt("Lapis Cooler", "5: Cooler Base Cooling Rates (H/t)", 80, 1, 250, "");
	NuclearCraft.diamondCool = fissionConfig.getInt("Diamond Cooler", "5: Cooler Base Cooling Rates (H/t)", 100, 1, 250, "");
	NuclearCraft.ironCool = fissionConfig.getInt("Iron Cooler", "5: Cooler Base Cooling Rates (H/t)", 55, 1, 250, "");
	NuclearCraft.emeraldCool = fissionConfig.getInt("Emerald Cooler", "5: Cooler Base Cooling Rates (H/t)", 105, 1, 250, "");
	NuclearCraft.copperCool = fissionConfig.getInt("Copper Cooler", "5: Cooler Base Cooling Rates (H/t)", 55, 1, 250, "");
	NuclearCraft.tinCool = fissionConfig.getInt("Tin Cooler", "5: Cooler Base Cooling Rates (H/t)", 80, 1, 250, "");
	NuclearCraft.magnesiumCool = fissionConfig.getInt("Magnesium Cooler", "5: Cooler Base Cooling Rates (H/t)", 75, 1, 250, "");
	
	NuclearCraft.fusionUpdateRate = fusionConfig.getInt("Number of ticks per update of Fusion Reactors", "!: Update Rate", 20, 1, 1000, "");
	NuclearCraft.fusionSounds = fusionConfig.getBoolean("Enable Fusion Reactor Sound Effects", "!: Sounds", true, "");
	NuclearCraft.fusionEfficiencyConverge = fusionConfig.getBoolean("Make Fusion Reactors' efficiencies converge towards 100% - this would mean comparators would not be needed", "!: Efficiency Converge", false, "");
	NuclearCraft.fusionComparatorEfficiency = fusionConfig.getInt("The efficiency at which the comparator will emit a full redstone signal", "!: Comparator Efficiency", 90, 1, 100, "");
	NuclearCraft.fusionMaxRadius = fusionConfig.getInt("Fusion Reactor Maximum Radius - Defined as Number of Fusion Connectors Between the Control Chunk and a Central Inner Electromagnet", "0: General", 25, 1, 100, "");
	NuclearCraft.fusionRF = fusionConfig.getInt("Fusion Reactor RF Production Multiplier", "0: General", 100, 10, 1000, "");
	NuclearCraft.fusionSteam = fusionConfig.getInt("Fusion Reactor Steam Production Multiplier", "0: General", 100, 10, 1000, "");
	NuclearCraft.fusionEfficiency = fusionConfig.getInt("Fusion Reactor Fuel Efficiency Multiplier", "0: General", 100, 10, 1000, "");
	NuclearCraft.fusionHeat = fusionConfig.getInt("Fusion Reactor Heat Production Multiplier", "0: General", 100, 10, 1000, "");
	NuclearCraft.electromagnetRF = fusionConfig.getInt("Electromagnet RF/t Requirement", "0: General", 50, 0, 1000, "");
	NuclearCraft.fusionMeltdowns = fusionConfig.getBoolean("Enable Fusion Reactor Overheating", "0: General", true, "");
	
	NuclearCraft.baseRFHH = fusionConfig.getInt("HH Base Power", "1: Fusion Combo Base Power", 320, 32, 3200, "");
	NuclearCraft.baseRFHD = fusionConfig.getInt("HD Base Power", "1: Fusion Combo Base Power", 240, 24, 2400, "");
	NuclearCraft.baseRFHT = fusionConfig.getInt("HT Base Power", "1: Fusion Combo Base Power", 80, 8, 800, "");
	NuclearCraft.baseRFHHe = fusionConfig.getInt("HHe Base Power", "1: Fusion Combo Base Power", 80, 8, 800, "");
	NuclearCraft.baseRFHB = fusionConfig.getInt("HB Base Power", "1: Fusion Combo Base Power", 320, 32, 3200, "");
	NuclearCraft.baseRFHLi6 = fusionConfig.getInt("HLi6 Base Power", "1: Fusion Combo Base Power", 120, 12, 1200, "");
	NuclearCraft.baseRFHLi7 = fusionConfig.getInt("HLi7 Base Power", "1: Fusion Combo Base Power", 480, 48, 4800, "");
	NuclearCraft.baseRFDD = fusionConfig.getInt("DD Base Power", "1: Fusion Combo Base Power", 560, 56, 5600, "");
	NuclearCraft.baseRFDT = fusionConfig.getInt("DT Base Power", "1: Fusion Combo Base Power", 800, 80, 8000, "");
	NuclearCraft.baseRFDHe = fusionConfig.getInt("DHe Base Power", "1: Fusion Combo Base Power", 640, 64, 6400, "");
	NuclearCraft.baseRFDB = fusionConfig.getInt("DB Base Power", "1: Fusion Combo Base Power", 80, 8, 800, "");
	NuclearCraft.baseRFDLi6 = fusionConfig.getInt("DLi6 Base Power", "1: Fusion Combo Base Power", 600, 60, 6000, "");
	NuclearCraft.baseRFDLi7 = fusionConfig.getInt("DLi7 Base Power", "1: Fusion Combo Base Power", 40, 4, 400, "");
	NuclearCraft.baseRFTT = fusionConfig.getInt("TT Base Power", "1: Fusion Combo Base Power", 240, 24, 2400, "");
	NuclearCraft.baseRFTHe = fusionConfig.getInt("THe Base Power", "1: Fusion Combo Base Power", 160, 16, 1600, "");
	NuclearCraft.baseRFTB = fusionConfig.getInt("TB Base Power", "1: Fusion Combo Base Power", 40, 4, 400, "");
	NuclearCraft.baseRFTLi6 = fusionConfig.getInt("TLi6 Base Power", "1: Fusion Combo Base Power", 20, 2, 200, "");
	NuclearCraft.baseRFTLi7 = fusionConfig.getInt("TLi7 Base Power", "1: Fusion Combo Base Power", 40, 4, 400, "");
	NuclearCraft.baseRFHeHe = fusionConfig.getInt("HeHe Base Power", "1: Fusion Combo Base Power", 480, 48, 4800, "");
	NuclearCraft.baseRFHeB = fusionConfig.getInt("HeB Base Power", "1: Fusion Combo Base Power", 20, 2, 200, "");
	NuclearCraft.baseRFHeLi6 = fusionConfig.getInt("HeLi6 Base Power", "1: Fusion Combo Base Power", 560, 56, 5600, "");
	NuclearCraft.baseRFHeLi7 = fusionConfig.getInt("HeLi7 Base Power", "1: Fusion Combo Base Power", 120, 12, 1200, "");
	NuclearCraft.baseRFBB = fusionConfig.getInt("BB Base Power", "1: Fusion Combo Base Power", 40, 4, 400, "");
	NuclearCraft.baseRFBLi6 = fusionConfig.getInt("BLi6 Base Power", "1: Fusion Combo Base Power", 20, 2, 200, "");
	NuclearCraft.baseRFBLi7 = fusionConfig.getInt("BLi7 Base Power", "1: Fusion Combo Base Power", 20, 2, 200, "");
	NuclearCraft.baseRFLi6Li6 = fusionConfig.getInt("Li6Li6 Base Power", "1: Fusion Combo Base Power", 20, 2, 200, "");
	NuclearCraft.baseRFLi6Li7 = fusionConfig.getInt("Li6Li7 Base Power", "1: Fusion Combo Base Power", 20, 2, 200, "");
	NuclearCraft.baseRFLi7Li7 = fusionConfig.getInt("Li7Li7 Base Power", "1: Fusion Combo Base Power", 20, 2, 200, "");
	
	NuclearCraft.baseFuelHH = fusionConfig.getInt("HH Base Fuel Usage Rate", "2: Fusion Combo Base Fuel Usage Rate", 800, 80, 8000, "");
	NuclearCraft.baseFuelHD = fusionConfig.getInt("HD Base Fuel Usage Rate", "2: Fusion Combo Base Fuel Usage Rate", 480, 48, 4800, "");
	NuclearCraft.baseFuelHT = fusionConfig.getInt("HT Base Fuel Usage Rate", "2: Fusion Combo Base Fuel Usage Rate", 320, 32, 3200, "");
	NuclearCraft.baseFuelHHe = fusionConfig.getInt("HHe Base Fuel Usage Rate", "2: Fusion Combo Base Fuel Usage Rate", 320, 32, 3200, "");
	NuclearCraft.baseFuelHB = fusionConfig.getInt("HB Base Fuel Usage Rate", "2: Fusion Combo Base Fuel Usage Rate", 80, 8, 800, "");
	NuclearCraft.baseFuelHLi6 = fusionConfig.getInt("HLi6 Base Fuel Usage Rate", "2: Fusion Combo Base Fuel Usage Rate", 80, 8, 800, "");
	NuclearCraft.baseFuelHLi7 = fusionConfig.getInt("HLi7 Base Fuel Usage Rate", "2: Fusion Combo Base Fuel Usage Rate", 160, 16, 1600, "");
	NuclearCraft.baseFuelDD = fusionConfig.getInt("DD Base Fuel Usage Rate", "2: Fusion Combo Base Fuel Usage Rate", 320, 32, 3200, "");
	NuclearCraft.baseFuelDT = fusionConfig.getInt("DT Base Fuel Usage Rate", "2: Fusion Combo Base Fuel Usage Rate", 640, 64, 6400, "");
	NuclearCraft.baseFuelDHe = fusionConfig.getInt("DHe Base Fuel Usage Rate", "2: Fusion Combo Base Fuel Usage Rate", 200, 20, 2000, "");
	NuclearCraft.baseFuelDB = fusionConfig.getInt("DB Base Fuel Usage Rate", "2: Fusion Combo Base Fuel Usage Rate", 80, 8, 800, "");
	NuclearCraft.baseFuelDLi6 = fusionConfig.getInt("DLi6 Base Fuel Usage Rate", "2: Fusion Combo Base Fuel Usage Rate", 200, 20, 2000, "");
	NuclearCraft.baseFuelDLi7 = fusionConfig.getInt("DLi7 Base Fuel Usage Rate", "2: Fusion Combo Base Fuel Usage Rate", 40, 4, 400, "");
	NuclearCraft.baseFuelTT = fusionConfig.getInt("TT Base Fuel Usage Rate", "2: Fusion Combo Base Fuel Usage Rate", 120, 12, 1200, "");
	NuclearCraft.baseFuelTHe = fusionConfig.getInt("THe Base Fuel Usage Rate", "2: Fusion Combo Base Fuel Usage Rate", 80, 8, 800, "");
	NuclearCraft.baseFuelTB = fusionConfig.getInt("TB Base Fuel Usage Rate", "2: Fusion Combo Base Fuel Usage Rate", 80, 8, 800, "");
	NuclearCraft.baseFuelTLi6 = fusionConfig.getInt("TLi6 Base Fuel Usage Rate", "2: Fusion Combo Base Fuel Usage Rate", 16, 1, 160, "");
	NuclearCraft.baseFuelTLi7 = fusionConfig.getInt("TLi7 Base Fuel Usage Rate", "2: Fusion Combo Base Fuel Usage Rate", 32, 3, 320, "");
	NuclearCraft.baseFuelHeHe = fusionConfig.getInt("HeHe Base Fuel Usage Rate", "2: Fusion Combo Base Fuel Usage Rate", 120, 12, 1200, "");
	NuclearCraft.baseFuelHeB = fusionConfig.getInt("HeB Base Fuel Usage Rate", "2: Fusion Combo Base Fuel Usage Rate", 40, 4, 400, "");
	NuclearCraft.baseFuelHeLi6 = fusionConfig.getInt("HeLi6 Base Fuel Usage Rate", "2: Fusion Combo Base Fuel Usage Rate", 160, 16, 1600, "");
	NuclearCraft.baseFuelHeLi7 = fusionConfig.getInt("HeLi7 Base Fuel Usage Rate", "2: Fusion Combo Base Fuel Usage Rate", 80, 8, 800, "");
	NuclearCraft.baseFuelBB = fusionConfig.getInt("BB Base Fuel Usage Rate", "2: Fusion Combo Base Fuel Usage Rate", 40, 4, 400, "");
	NuclearCraft.baseFuelBLi6 = fusionConfig.getInt("BLi6 Base Fuel Usage Rate", "2: Fusion Combo Base Fuel Usage Rate", 40, 4, 400, "");
	NuclearCraft.baseFuelBLi7 = fusionConfig.getInt("BLi7 Base Fuel Usage Rate", "2: Fusion Combo Base Fuel Usage Rate", 20, 2, 200, "");
	NuclearCraft.baseFuelLi6Li6 = fusionConfig.getInt("Li6Li6 Base Fuel Usage Rate", "2: Fusion Combo Base Fuel Usage Rate", 20, 2, 200, "");
	NuclearCraft.baseFuelLi6Li7 = fusionConfig.getInt("Li6Li7 Base Fuel Usage Rate", "2: Fusion Combo Base Fuel Usage Rate", 40, 4, 400, "");
	NuclearCraft.baseFuelLi7Li7 = fusionConfig.getInt("Li7Li7 Base Fuel Usage Rate", "2: Fusion Combo Base Fuel Usage Rate", 20, 2, 200, "");
	
	NuclearCraft.heatHH = fusionConfig.getInt("HH Heat Variable", "3: Fusion Combo Heat Variable", 2140, 500, 20000, "");
	NuclearCraft.heatHD = fusionConfig.getInt("HD Heat Variable", "3: Fusion Combo Heat Variable", 1380, 500, 20000, "");
	NuclearCraft.heatHT = fusionConfig.getInt("HT Heat Variable", "3: Fusion Combo Heat Variable", 4700, 500, 20000, "");
	NuclearCraft.heatHHe = fusionConfig.getInt("HHe Heat Variable", "3: Fusion Combo Heat Variable", 4820, 500, 20000, "");
	NuclearCraft.heatHB = fusionConfig.getInt("HB Heat Variable", "3: Fusion Combo Heat Variable", 5660, 500, 20000, "");
	NuclearCraft.heatHLi6 = fusionConfig.getInt("HLi6 Heat Variable", "3: Fusion Combo Heat Variable", 4550, 500, 20000, "");
	NuclearCraft.heatHLi7 = fusionConfig.getInt("HLi7 Heat Variable", "3: Fusion Combo Heat Variable", 4640, 500, 20000, "");
	NuclearCraft.heatDD = fusionConfig.getInt("DD Heat Variable", "3: Fusion Combo Heat Variable", 4780, 500, 20000, "");
	NuclearCraft.heatDT = fusionConfig.getInt("DT Heat Variable", "3: Fusion Combo Heat Variable", 670, 500, 20000, "");
	NuclearCraft.heatDHe = fusionConfig.getInt("DHe Heat Variable", "3: Fusion Combo Heat Variable", 2370, 500, 20000, "");
	NuclearCraft.heatDB = fusionConfig.getInt("DB Heat Variable", "3: Fusion Combo Heat Variable", 5955, 500, 20000, "");
	NuclearCraft.heatDLi6 = fusionConfig.getInt("DLi6 Heat Variable", "3: Fusion Combo Heat Variable", 5335, 500, 20000, "");
	NuclearCraft.heatDLi7 = fusionConfig.getInt("DLi7 Heat Variable", "3: Fusion Combo Heat Variable", 7345, 500, 20000, "");
	NuclearCraft.heatTT = fusionConfig.getInt("TT Heat Variable", "3: Fusion Combo Heat Variable", 3875, 500, 20000, "");
	NuclearCraft.heatTHe = fusionConfig.getInt("THe Heat Variable", "3: Fusion Combo Heat Variable", 5070, 500, 20000, "");
	NuclearCraft.heatTB = fusionConfig.getInt("TB Heat Variable", "3: Fusion Combo Heat Variable", 7810, 500, 20000, "");
	NuclearCraft.heatTLi6 = fusionConfig.getInt("TLi6 Heat Variable", "3: Fusion Combo Heat Variable", 7510, 500, 20000, "");
	NuclearCraft.heatTLi7 = fusionConfig.getInt("TLi7 Heat Variable", "3: Fusion Combo Heat Variable", 8060, 500, 20000, "");
	NuclearCraft.heatHeHe = fusionConfig.getInt("HeHe Heat Variable", "3: Fusion Combo Heat Variable", 6800, 500, 20000, "");
	NuclearCraft.heatHeB = fusionConfig.getInt("HeB Heat Variable", "3: Fusion Combo Heat Variable", 8060, 500, 20000, "");
	NuclearCraft.heatHeLi6 = fusionConfig.getInt("HeLi6 Heat Variable", "3: Fusion Combo Heat Variable", 8800, 500, 20000, "");
	NuclearCraft.heatHeLi7 = fusionConfig.getInt("HeLi7 Heat Variable", "3: Fusion Combo Heat Variable", 12500, 500, 20000, "");
	NuclearCraft.heatBB = fusionConfig.getInt("BB Heat Variable", "3: Fusion Combo Heat Variable", 8500, 500, 20000, "");
	NuclearCraft.heatBLi6 = fusionConfig.getInt("BLi6 Heat Variable", "3: Fusion Combo Heat Variable", 9200, 500, 20000, "");
	NuclearCraft.heatBLi7 = fusionConfig.getInt("BLi7 Heat Variable", "3: Fusion Combo Heat Variable", 13000, 500, 20000, "");
	NuclearCraft.heatLi6Li6 = fusionConfig.getInt("Li6Li6 Heat Variable", "3: Fusion Combo Heat Variable", 12000, 500, 20000, "");
	NuclearCraft.heatLi6Li7 = fusionConfig.getInt("Li6Li7 Heat Variable", "3: Fusion Combo Heat Variable", 11000, 500, 20000, "");
	NuclearCraft.heatLi7Li7 = fusionConfig.getInt("Li7Li7 Heat Variable", "3: Fusion Combo Heat Variable", 14000, 500, 20000, "");
	
	NuclearCraft.acceleratorUpdateRate = acceleratorConfig.getInt("Number of ticks per update of Particle Accelerators", "!: Update Rate", 20, 1, 1000, "");
	NuclearCraft.EMUpdateRate = acceleratorConfig.getInt("Number of ticks per update of Electromagnet and Supercooler Tile Entities", "!: Update Rate", 100, 1, 1000, "");
	NuclearCraft.acceleratorSounds = acceleratorConfig.getBoolean("Enable Particle Accelerator Sound Effects", "!: Sounds", true, "");
	NuclearCraft.ringMaxSize = acceleratorConfig.getInt("Maximum Ring Size", "0: General", 200, 20, 2000, "");
	NuclearCraft.colliderRF = acceleratorConfig.getInt("Collider RF Requirement Multiplier", "0: General", 100, 10, 1000, "");
	NuclearCraft.colliderProduction = acceleratorConfig.getInt("Collider Production Multiplier", "0: General", 100, 10, 1000, "");
	NuclearCraft.synchrotronRF = acceleratorConfig.getInt("Synchrotron RF Requirement Multiplier", "0: General", 100, 10, 1000, "");
	NuclearCraft.synchrotronProduction = acceleratorConfig.getInt("Synchrotron Production Multiplier", "0: General", 100, 10, 1000, "");
	NuclearCraft.superElectromagnetRF = acceleratorConfig.getInt("Superconducting Electromagnet RF/t Requirement", "0: General", 500, 0, 10000, "");
	NuclearCraft.electromagnetHe = acceleratorConfig.getInt("Electromagnet Supercooler Liquid Helium mB/s Requirement", "0: General", 1, 0, 100, "");
	NuclearCraft.acceleratorProduction = acceleratorConfig.getInt("Synchrotron Production Multiplier", "0: General", 100, 10, 1000, "");
	
	NuclearCraft.bronzeHarvestLevel = toolConfig.getInt("Bronze Harvest Level", "0: Bronze", 2, 0, 10, "");
	NuclearCraft.bronzeDurability = toolConfig.getInt("Bronze Durability", "0: Bronze", 300, 1, 32767, "");
	NuclearCraft.bronzeSpeed = toolConfig.getInt("Bronze Speed", "0: Bronze", 7, 1, 50, "");
	NuclearCraft.bronzeDamage = toolConfig.getInt("Bronze Damage", "0: Bronze", 2, 0, 25, "");
	
	NuclearCraft.toughHarvestLevel = toolConfig.getInt("Tough Alloy Harvest Level", "1: Tough", 4, 0, 10, "");
	NuclearCraft.toughDurability = toolConfig.getInt("Tough Alloy Durability", "1: Tough", 3000, 1, 32767, "");
	NuclearCraft.toughSpeed = toolConfig.getInt("Tough Alloy Speed", "1: Tough", 16, 1, 50, "");
	NuclearCraft.toughDamage = toolConfig.getInt("Tough Alloy Damage", "1: Tough", 12, 0, 25, "");
	
	NuclearCraft.tPHarvestLevel = toolConfig.getInt("Tough Alloy Paxel Harvest Level", "2: Tough Paxel", 4, 0, 10, "");
	NuclearCraft.tPDurability = toolConfig.getInt("Tough Alloy Paxel Durability", "2: Tough Paxel", 15000, 1, 32767, "");
	NuclearCraft.tPSpeed = toolConfig.getInt("Tough Alloy Paxel Speed", "2: Tough Paxel", 16, 1, 50, "");
	NuclearCraft.tPDamage = toolConfig.getInt("Tough Alloy Paxel Damage", "2: Tough Paxel", 14, 0, 25, "");
	
	NuclearCraft.dUHarvestLevel = toolConfig.getInt("DU Harvest Level", "3: DU", 8, 0, 10, "");
	NuclearCraft.dUDurability = toolConfig.getInt("DU Durability", "3: DU", 6400, 1, 32767, "");
	NuclearCraft.dUSpeed = toolConfig.getInt("DU Speed", "3: DU", 25, 1, 50, "");
	NuclearCraft.dUDamage = toolConfig.getInt("DU Damage", "3: DU", 18, 0, 25, "");
	
	NuclearCraft.dUPHarvestLevel = toolConfig.getInt("DU Paxel Harvest Level", "4: DU Paxel", 8, 0, 10, "");
	NuclearCraft.dUPDurability = toolConfig.getInt("DU Paxel Durability", "4: DU Paxel", 32000, 1, 32767, "");
	NuclearCraft.dUPSpeed = toolConfig.getInt("DU Paxel Speed", "4: DU Paxel", 25, 1, 50, "");
	NuclearCraft.dUPDamage = toolConfig.getInt("DU Paxel Damage", "4: DU Paxel", 20, 0, 25, "");
	
	NuclearCraft.boronHarvestLevel = toolConfig.getInt("Boron Harvest Level", "5: Boron", 2, 0, 10, "");
	NuclearCraft.boronDurability = toolConfig.getInt("Boron Durability", "5: Boron", 1000, 1, 32767, "");
	NuclearCraft.boronSpeed = toolConfig.getInt("Boron Speed", "5: Boron", 8, 1, 50, "");
	NuclearCraft.boronDamage = toolConfig.getInt("Boron Damage", "5: Boron", 3, 0, 25, "");

	NuclearCraft.hardCarbonHarvestLevel = toolConfig.getInt("Hard Carbon Harvest Level", "6: Hard Carbon", 4, 0, 10, "");
	NuclearCraft.hardCarbonDurability = toolConfig.getInt("Hard Carbon Durability", "6: Hard Carbon", 5000, 1, 32767, "");
	NuclearCraft.hardCarbonSpeed = toolConfig.getInt("Hard Carbon Speed", "6: Hard Carbon", 18, 1, 50, "");
	NuclearCraft.hardCarbonDamage = toolConfig.getInt("Hard Carbon Damage", "6: Hard Carbon", 10, 0, 25, "");

	NuclearCraft.boronNitrideHarvestLevel = toolConfig.getInt("Boron Nitride Harvest Level", "7: Boron Nitride", 5, 0, 10, "");
	NuclearCraft.boronNitrideDurability = toolConfig.getInt("Boron Nitride Durability", "7: Boron Nitride", 8000, 1, 32767, "");
	NuclearCraft.boronNitrideSpeed = toolConfig.getInt("Boron Nitride Speed", "7: Boron Nitride", 22, 1, 50, "");
	NuclearCraft.boronNitrideDamage = toolConfig.getInt("Boron Nitride Damage", "7: Boron Nitride", 14, 0, 25, "");
	
	config.save();
	fissionConfig.save();
	fusionConfig.save();
	acceleratorConfig.save();
	toolConfig.save();
	}

	private static int[] partIntArray(Configuration config, String category, String name, int[] defaults,
			int minimum, int maximum, String comment) {
		Property property = config.get(category, name, defaults, comment);
		int[] result = defaults.clone();
		try {
			int[] current = property.getIntList();
			if (current != null) {
				for (int i = 0; i < Math.min(current.length, result.length); i++) {
					result[i] = Math.max(minimum, Math.min(maximum, current[i]));
				}
			}
		} catch (RuntimeException exception) {
			// Keep the complete built-in array if a hand-edited value is invalid.
		}
		property.set(result);
		return result;
	}

	private static double[] partDoubleArray(Configuration config, String category, String name, double[] defaults,
			double minimum, double maximum, String comment) {
		Property property = config.get(category, name, defaults, comment);
		double[] result = defaults.clone();
		try {
			double[] current = property.getDoubleList();
			if (current != null) {
				for (int i = 0; i < Math.min(current.length, result.length); i++) {
					double value = current[i];
					if (Double.isNaN(value) || Double.isInfinite(value)) continue;
					result[i] = Math.max(minimum, Math.min(maximum, value));
				}
			}
		} catch (RuntimeException exception) {
			// Keep the complete built-in array if a hand-edited value is invalid.
		}
		property.set(result);
		return result;
	}

	private static boolean[] partBooleanArray(Configuration config, String category, String name, boolean[] defaults,
			String comment) {
		Property property = config.get(category, name, defaults, comment);
		boolean[] result = defaults.clone();
		try {
			boolean[] current = property.getBooleanList();
			if (current != null) {
				for (int i = 0; i < Math.min(current.length, result.length); i++) result[i] = current[i];
			}
		} catch (RuntimeException exception) {
			// Keep the complete built-in array if a hand-edited value is invalid.
		}
		property.set(result);
		return result;
	}

	private static int[] scrubberIntArray(Configuration config, String name, int[] defaults,
			int minimum, int maximum, String comment) {
		Property property = config.get("2.0: Radiation", name, defaults, comment);
		int[] current = property.getIntList();
		int[] result = defaults.clone();
		if (current != null) {
			for (int i = 0; i < Math.min(current.length, result.length); i++) {
				result[i] = Math.max(minimum, Math.min(maximum, current[i]));
			}
		}
		property.set(result);
		return result;
	}

	private static double[] scrubberDoubleArray(Configuration config, String name, double[] defaults,
			double minimum, double maximum, String comment) {
		Property property = config.get("2.0: Radiation", name, defaults, comment);
		double[] current = null;
		try {
			current = property.getDoubleList();
		} catch (RuntimeException exception) {
			// Invalid hand-edited values fall back to the built-in defaults.
		}
		double[] result = defaults.clone();
		if (current != null) {
			for (int i = 0; i < Math.min(current.length, result.length); i++) {
				double value = current[i];
				if (Double.isNaN(value) || Double.isInfinite(value)) continue;
				result[i] = Math.max(minimum, Math.min(maximum, value));
			}
		}
		property.set(result);
		return result;
	}
}
