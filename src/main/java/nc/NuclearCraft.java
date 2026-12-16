package nc;

import nc.block.NCBlocks;
import nc.entity.EntityAntimatterBombPrimed;
import nc.entity.EntityBrian;
import nc.entity.EntityBullet;
import nc.entity.EntityEMPPrimed;
import nc.entity.EntityNuclearGrenade;
import nc.entity.EntityNuclearMonster;
import nc.entity.FeralGhoulType;
import nc.entity.EntityNukePrimed;
import nc.entity.EntityPaul;
import nc.gui.GuiHandler;
import nc.handler.AnvilRepairHandler;
import nc.handler.BlockDropHandler;
import nc.handler.EntityDropHandler;
import nc.handler.EntityHandler;
import nc.handler.FuelHandler;
import nc.item.NCItems;
import nc.packet.PacketHandler;
import nc.proxy.CommonProxy;
import nc.tile.accelerator.TileSuperElectromagnet;
import nc.tile.accelerator.TileSupercooler;
import nc.tile.accelerator.TileSynchrotron;
import nc.tile.crafting.TileNuclearWorkspace;
import nc.tile.generator.TileAmRTG;
import nc.tile.generator.TileCfRTG;
import nc.tile.generator.TileDenseSteamDecompressor;
import nc.tile.generator.TileElectromagnet;
import nc.tile.generator.TileFissionReactor;
import nc.tile.generator.TileFissionReactorSteam;
import nc.tile.generator.TileFusionReactor;
import nc.tile.generator.TileFusionReactorBlock;
import nc.tile.generator.TileFusionReactorBlockTop;
import nc.tile.generator.TileFusionReactorSteam;
import nc.tile.generator.TileFusionReactorSteamBlock;
import nc.tile.generator.TileFusionReactorSteamBlockTop;
import nc.tile.generator.TileRTG;
import nc.tile.generator.TileReactionGenerator;
import nc.tile.generator.TileSolarPanel;
import nc.tile.generator.TileSteamDecompressor;
import nc.tile.generator.TileSteamGenerator;
import nc.tile.generator.TileWRTG;
import nc.tile.machine.TileAssembler;
import nc.tile.machine.TileCollector;
import nc.tile.machine.TileCooler;
import nc.tile.machine.TileCrusher;
import nc.tile.machine.TileElectricCrusher;
import nc.tile.machine.TileElectricFurnace;
import nc.tile.machine.TileElectrolyser;
import nc.tile.machine.TileFactory;
import nc.tile.machine.TileFurnace;
import nc.tile.machine.TileHastener;
import nc.tile.machine.TileAlloyFurnace;
import nc.tile.machine.TileManufactory;
import nc.tile.machine.TileMelter;
import nc.tile.machine.TileRockCrusher;
import nc.tile.machine.TileCrystallizer;
import nc.tile.generator.TileDecayGenerator;
import nc.tile.machine.TileDissolver;
import nc.tile.machine.TileFluidExtractor;
import nc.tile.machine.TileInfuser;
import nc.tile.machine.TilePressurizer;
import nc.tile.machine.TileHeliumExtractor;
import nc.tile.machine.TileIoniser;
import nc.tile.machine.TileIrradiator;
import nc.tile.machine.TileNuclearFurnace;
import nc.tile.machine.TileOxidiser;
import nc.tile.machine.TileRecycler;
import nc.tile.machine.TileSeparator;
import nc.tile.other.TileTubing1;
import nc.tile.other.TileTubing2;
import nc.tile.quantum.TileSimpleQuantum;
import nc.tile.storage.TileLithiumIonBattery;
import nc.tile.storage.TileVoltaicPile;
import nc.util.Achievements;
import nc.worldgen.OreGen;
import net.minecraft.block.Block;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.material.MaterialLiquid;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.stats.Achievement;
import net.minecraft.util.DamageSource;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.oredict.ShapelessOreRecipe;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.Mod.EventHandler;
import cpw.mods.fml.common.event.FMLServerStartingEvent;
import cpw.mods.fml.common.event.FMLServerStartedEvent;
import cpw.mods.fml.common.Mod.Instance;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLInterModComms;
import cpw.mods.fml.common.event.FMLLoadCompleteEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.common.registry.GameRegistry;

@Mod(modid = NuclearCraft.modid, version = NuclearCraft.version, dependencies = "after:haswellnexus")

public class NuclearCraft {
	public static final String modid = "NuclearCraft";
	public static final String version = NCBuildVersion.VERSION;
	
	public static final CreativeTabs tabNC = new CreativeTabs("tabNC") {
		// Creative Tab Shown Item
		public Item getTabIconItem() {
			return Item.getItemFromBlock(NCBlocks.fusionReactor);
		}
	};
	
	// Mod Checker
	public static boolean isIC2Loaded;
	public static boolean isTELoaded;
	
	// Mod Hooks
	public static IC2Recipes IC2Hook;
	public static TERecipes TEHook;
	
	@Instance(modid)
	public static NuclearCraft instance;
	
	public static final int guiIdNuclearFurnace = 0;
	public static final int guiIdFurnace = 1;
	public static final int guiIdCrusher = 2;
	public static final int guiIdElectricCrusher = 3;
	public static final int guiIdElectricFurnace = 4;
	public static final int guiIdReactionGenerator = 5;
	public static final int guiIdSeparator = 6;
	public static final int guiIdHastener = 7;
	public static final int guiIdFissionReactorGraphite = 8;
	public static final int guiIdNuclearWorkspace = 9;
	public static final int guiIdCollector = 10;
	public static final int guiIdFusionReactor = 11;
	public static final int guiIdElectrolyser = 12;
	public static final int guiIdOxidiser = 13;
	public static final int guiIdIoniser = 14;
	public static final int guiIdIrradiator = 15;
	public static final int guiIdCooler = 16;
	public static final int guiIdFactory = 17;
	public static final int guiIdHeliumExtractor = 18;
	public static final int guiIdSynchrotron = 19;
	public static final int guiIdAssembler = 20;
	public static final int guiIdFissionReactorSteam = 21;
	public static final int guiIdFusionReactorSteam = 22;
	public static final int guiIdRecycler = 23;
	public static final int guiIdMelter = 24;
	public static final int guiIdPressurizer = 25;
	public static final int guiIdCrystallizer = 26;
	public static final int guiIdInfuser = 27;
	public static final int guiIdDecayGenerator = 28;
	public static final int guiIdFluidExtractor = 29;
	public static final int guiIdDissolver = 30;
	public static final int guiIdTurbine = 31;
	public static final int guiIdHeatExchanger = 32;
	public static final int guiIdAlloyFurnace = 33;
	public static final int guiIdManufactory = 34;
	public static final int guiIdRockCrusher = 35;
	public static final int guiIdCentrifuge = 36;
	public static final int guiIdChemicalReactor = 37;
	public static final int guiIdSaltMixer = 38;
	public static final int guiIdSupercoolerProcessor = 39;
	public static final int guiIdIngotFormer = 40;
	public static final int guiIdFuelReprocessor = 41;
	public static final int guiIdExtractor = 42;
	public static final int guiIdDistiller = 43;
	public static final int guiIdElectrolyserMulti = 44;
	public static final int guiIdAssemblerMultiblock = 45;
	public static final int guiIdEnergyStorageMultiblock = 46;
	public static final int guiIdRTGMultiblock = 47;
	public static final int guiIdBatteryMultiblock = 48;
	public static final int guiIdDecayPoolMultiblock = 49;
	public static final int guiIdInfiltrator = 50;
	public static final int guiIdQuantumComputer = 51;
	public static final int guiIdEnricher = 52;
	public static final int guiIdRadiationScrubber = 53;
	public static final int guiIdPebbleFissionChamber = 54;
	
	// Config File
	public static boolean workspace;
	public static boolean workspaceShiftClick;
	public static boolean nonTECoolerRecipes;
	
	public static int EMUpdateRate;
	public static int fissionUpdateRate;
	public static int fissionComparatorHeat;
	public static int fusionUpdateRate;
	public static int acceleratorUpdateRate;
	
	public static boolean oreGenCopper;
	public static int oreSizeCopper;
	public static int oreRarityCopper;
	public static int oreMaxHeightCopper;
	public static boolean oreGenTin;
	public static int oreSizeTin;
	public static int oreRarityTin;
	public static int oreMaxHeightTin;
	public static boolean oreGenLead;
	public static int oreSizeLead;
	public static int oreRarityLead;
	public static int oreMaxHeightLead;
	public static boolean oreGenSilver;
	public static int oreSizeSilver;
	public static int oreRaritySilver;
	public static int oreMaxHeightSilver;
	public static boolean oreGenUranium;
	public static int oreSizeUranium;
	public static int oreRarityUranium;
	public static int oreMaxHeightUranium;
	public static boolean oreGenThorium;
	public static int oreSizeThorium;
	public static int oreRarityThorium;
	public static int oreMaxHeightThorium;
	public static boolean oreGenLithium;
	public static int oreSizeLithium;
	public static int oreRarityLithium;
	public static int oreMaxHeightLithium;
	public static boolean oreGenBoron;
	public static int oreSizeBoron;
	public static int oreRarityBoron;
	public static int oreMaxHeightBoron;
	public static boolean oreGenMagnesium;
	public static int oreSizeMagnesium;
	public static int oreRarityMagnesium;
	public static int oreMaxHeightMagnesium;
	/** Harvest tiers ordered as upstream OreType: Cu, Sn, Pb, Th, U, B, Li, Mg. */
	public static int[] oreHarvestLevels = new int[] {1, 1, 1, 2, 2, 2, 2, 2};
	public static boolean oreGenPlutonium;
	public static int oreSizePlutonium;
	public static int oreRarityPlutonium;
	public static int oreMaxHeightPlutonium;
	
	public static int liquidHeliumLakeGen;
	
	public static int nuclearFurnaceCookSpeed;
	public static int nuclearFurnaceCookEfficiency;
	public static int metalFurnaceCookSpeed;
	public static int metalFurnaceCookEfficiency;
	public static int crusherCrushSpeed;
	public static int crusherCrushEfficiency;
	public static int electricCrusherCrushSpeed;
	public static int electricCrusherCrushEfficiency;
	public static int electricFurnaceSmeltSpeed;
	public static int electricFurnaceSmeltEfficiency;
	public static int separatorSpeed;
	public static int separatorEfficiency;
	public static int hastenerSpeed;
	public static int hastenerEfficiency;
	public static int melterSpeed;
	public static int melterEfficiency;
	public static int pressurizerSpeed;
	public static int pressurizerEfficiency;
	public static int crystallizerSpeed;
	public static int crystallizerEfficiency;
	public static int infuserSpeed;
	public static int infuserEfficiency;
	// Alloy Furnace (плавильная печь)
	public static int alloyFurnaceSpeed;
	public static int alloyFurnaceEfficiency;
	// Manufactory (мануфактура) и Rock Crusher (дробилка камня)
	public static int manufactorySpeed;
	public static int manufactoryEfficiency;
	public static boolean manufactoryOreProcessing;
	public static int manufactoryLogPlanks;
	public static int manufactoryPlankSticks;
	public static int rockCrusherSpeed;
	public static boolean rockCrusherAlternate;
	public static int centrifugeSpeed;
	public static int centrifugeEfficiency;
	public static int chemicalReactorSpeed;
	public static int chemicalReactorEfficiency;
	public static int saltMixerSpeed;
	public static int saltMixerEfficiency;
	public static int fuelReprocessorSpeed;
	public static int fuelReprocessorEfficiency;
	public static int extractorSpeed;
	public static int extractorEfficiency;
	public static int supercoolerProcessorSpeed;
	public static int supercoolerProcessorEfficiency;
	public static int enricherSpeed;
	public static int enricherEfficiency;
	public static boolean defaultProcessorRecipesGlobal;
	public static boolean defaultEnricherRecipes;
	public static boolean defaultExtractorRecipes;
	/** Prefer concrete Ore Dictionary stacks from these mod IDs when building recipes. */
	public static boolean oreDictPriorityEnabled = true;
	public static String[] oreDictPriority = new String[] {"minecraft", "thermalfoundation", "techreborn", "nuclearcraft",
		"qmd", "trinity", "immersiveengineering", "mekanism", "ic2", "appliedenergistics2",
		"refinedstorage", "actuallyadditions", "libvulpes", "advancedrocketry", "thaumcraft", "biomesoplenty"};
	public static int ingotFormerSpeed;
	public static int ingotFormerEfficiency;
	public static int rockCrusherEfficiency;
	/** Legacy global scale: 20 RF/t preserves the upstream per-isotope decay_power defaults. */
	public static int decayGeneratorRF;
	/** Per-isotope decay lifetimes, in ticks, in upstream fuel order. */
	public static double[] decayGeneratorLifetime = new double[] {
		165260D, 136120D, 145415D, 19740D, 6360D, 1680D, 1545D, 1265D, 645D
	};
	/** Per-isotope decay power, in RF/t, in upstream fuel order. */
	public static double[] decayGeneratorPower = new double[] {
		1.45D, 1.75D, 1.65D, 12.15D, 37.75D, 142.8D, 155.1D, 190.1D, 370.7D
	};
	public static int fluidExtractorSpeed;
	public static int fluidExtractorEfficiency;
	public static int dissolverSpeed;
	public static int dissolverEfficiency;
	
	// Radiation (радиация): пороги дозы в мкрад
	public static boolean radiationEnabled;
	public static int radiationHurtThreshold;
	public static int radiationLethalThreshold;
	public static int radiationMeltdownContamination;
	public static int radiationRadXDuration;
	/** Строки «порог_эффект@уровень» для последствий облучения. */
	public static String[] radiationEffects;

	/** Проверять обновления на GitHub при запуске. */
	public static boolean updateCheckEnabled;
	/** Радиация измерений и биомов: строки вида id_доза и имя_доза. */
	public static String[] radiationWorlds;
	public static String[] radiationBiomes;
	/** Измерения, в которых радиация биомов не учитывается. */
	public static String[] radiationBiomeDimsBlacklist;
	/** Пределы фона по измерению и биому. */
	public static String[] radiationWorldLimits;
	public static String[] radiationBiomeLimits;
	/** Радиация структур: имя_доза. */
	public static String[] radiationStructures;
	/** Регистрировать ItemBlock для жидкостей; при отключении сами блоки и вёдра остаются доступны. */
	public static boolean registerFluidItemBlocks = true;
	/** Учитывать радиоактивные блоки рядом с игроком. */
	public static boolean radiationCheckBlocks;
	/** Учитывать активные tile-entity источники радиации рядом с игроком. */
	public static boolean radiationCheckTileEntities;
	/** Radiation scrubber mechanics and per-agent recipe tuning from upstream 2.19d. */
	public static double radiationScrubberFraction = 0.125D;
	public static int radiationScrubberRadius = 4;
	public static boolean radiationScrubberNonLinear = true;
	public static double[] radiationScrubberParam = new double[] {2.14280951676725D, 3D, 4D, 2D};
	public static int[] radiationScrubberTime = new int[] {12000, 2400, 96000};
	public static int[] radiationScrubberPower = new int[] {200, 40, 20};
	public static double[] radiationScrubberEfficiency = new double[] {1D, 5D, 0.25D};
	/** Обшив брони экраном: исключения, белый список, вкл/выкл и уровни. */
	public static String[] radiationShieldingItemBlacklist;
	public static String[] radiationShieldingCustomStacks;
	public static boolean radiationShieldingDefaultRecipes;
	public static double[] radiationShieldingLevel;

	/** Необязательный токен GitHub: API разрешает 60 запросов в час без него. */
	public static String updateToken;
	public static int collectorSpeed;
	/** Инфильтратор: базовое время операции и расход энергии. */
	public static int infiltratorTime;
	public static int infiltratorPower;
	/** Газы давления инфильтратора: имя_жидкости@эффективность. */
	public static String[] infiltratorPressureFluids;
	public static int electrolyserSpeed;
	public static int electrolyserEfficiency;
	public static int oxidiserSpeed;
	public static int oxidiserEfficiency;
	public static int ioniserSpeed;
	public static int ioniserEfficiency;
	public static int irradiatorSpeed;
	public static int irradiatorEfficiency;
	public static int coolerSpeed;
	public static int coolerEfficiency;
	public static int factorySpeed;
	public static int factoryEfficiency;
	public static int heliumExtractorSpeed;
	public static int heliumExtractorEfficiency;
	public static int assemblerSpeed;
	public static int assemblerEfficiency;
	public static int recyclerSpeed;
	public static int recyclerEfficiency;
	public static int reactionGeneratorRF;
	public static int reactionGeneratorEfficiency;
	public static int RTGRF;
	public static int AmRTGRF;
	public static int CfRTGRF;
	public static int WRTGRF;
	public static int solarRF;
	public static int lithiumIonRF;
	public static int voltaicPileRF;
	public static int steamDecompressRate;
	public static int steamRFUsageRate;
	public static int explosionRadius;
	
	public static boolean enablePaul;
	public static boolean enableBrian;
	public static boolean enableNuclearMonster;
	/** Спавн гулей по видам: 0 — обычный, 1 — светящийся. */
	public static boolean[] feralGhoulEnabled;
	public static boolean enableNukes;
	public static boolean enableEMP;
	public static boolean enableLoot;
	public static int lootModifier;
	public static boolean extraDrops;
	
	public static int fissionMaxLength;
	public static int fissionRF;
	public static int fissionSteam;
	public static int fissionEfficiency;
	public static int fissionHeat;
	public static boolean nuclearMeltdowns;
	public static boolean alternateCasing;

	// Solid Fuel Fission settings; percentages use 100 as the default.
	public static int solidFissionFuelTimeMultiplier = 100;
	public static int solidFissionHeatMultiplier = 100;
	public static int solidFissionEfficiencyMultiplier = 100;
	public static int solidFissionFuelRadiationMultiplier = 100;
	public static int solidFissionRFMultiplier = 100;
	public static int solidFissionSteamMultiplier = 100;
	public static int solidFissionModeratorHeatMultiplier = 200;
	public static int solidFissionActiveModeratorFluxMultiplier = 200;
	public static int solidFissionActiveModeratorEfficiencyBonus = 10;
	/** Shield variants are ordered boron-silver, then gadolinium-samarium. */
	public static double[] solidFissionShieldHeatPerFlux = new double[] {5D, 10D};
	public static double[] solidFissionShieldEfficiency = new double[] {0.5D, 0.75D};
	public static int solidFissionMaxLength = 32;
	public static int solidFissionNeutronReach = 4;
	public static boolean solidFissionDecayMechanics = false;
	public static int solidFissionDecayBuildUpTime = 24000;

	// Local config order keeps the six existing Bk/Cf profiles at indexes 0-5;
	// the 21 upstream 2o.9.7 profiles follow without moving player settings.
	public static int[] pebbleFissionFuelTime = new int[] {
		2166, 2166, 1066, 1066, 2000, 2000,
		14400, 2666, 2666, 4800, 4800, 1972, 1972, 4572, 4572, 3164, 3164, 4354,
		3014, 1476, 1476, 1500, 1500, 2420, 2420, 2150, 2150};
	public static int[] pebbleFissionFuelHeat = new int[] {
		266, 798, 540, 1620, 288, 864,
		40, 216, 648, 120, 360, 292, 876, 126, 378, 182, 546, 132, 192, 390, 1170,
		384, 1152, 238, 714, 268, 804};
	public static double[] pebbleFissionFuelEfficiency = new double[] {
		1.65D, 1.70D, 1.75D, 1.80D, 1.80D, 1.85D,
		1.25D, 1.10D, 1.15D, 1.00D, 1.05D, 1.10D, 1.15D, 1.20D, 1.25D, 1.25D,
		1.30D, 1.05D, 1.15D, 1.35D, 1.40D, 1.45D, 1.50D, 1.50D, 1.55D, 1.55D,
		1.60D};
	public static int[] pebbleFissionFuelCriticality = new int[] {
		62, 31, 51, 25, 60, 30,
		199, 66, 33, 87, 43, 60, 30, 84, 42, 71, 35, 80, 68, 55, 27, 56, 28, 64,
		32, 61, 30};
	public static int[] pebbleFissionFuelIntrinsicFlux = new int[] {
		10, 10, 10, 10, 10, 10,
		10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10,
		10, 10, 10};
	public static double[] pebbleFissionFuelDecayFactor = new double[] {
		0.09D, 0.09D, 0.10D, 0.10D, 0.10D, 0.10D,
		0.04D, 0.065D, 0.065D, 0.065D, 0.065D, 0.07D, 0.07D, 0.075D, 0.075D,
		0.075D, 0.075D, 0.075D, 0.075D, 0.08D, 0.08D, 0.085D, 0.085D, 0.085D,
		0.085D, 0.085D, 0.085D};
	public static boolean[] pebbleFissionFuelSelfPriming = new boolean[] {
		false, false, true, true, true, true,
		false, false, false, false, false, false, false, false, false, false, false,
		false, false, false, false, false, false, false, false, false, false};
	// Added-profile defaults are derived from this port's isotope and fission-waste
	// radiation scale. The six existing player-facing defaults remain unchanged.
	public static double[] pebbleFissionFuelRadiation =
		nc.radiation.RadiationSources.defaultPebbleFissionFuelRadiation();
	public static int[] pebbleFissionCoolerCoolingRates = new int[] {60, 110, 125, 115, 75, 100, 120, 105, 85, 80, 65, 95, 70, 50, 55, 90};
	public static int pebbleFissionCoolingEfficiencyLeniency = 10;
	public static int pebbleFissionMaxLength = 32;

	public static int baseRFLEU;
	public static int baseRFHEU;
	public static int baseRFLEP;
	public static int baseRFHEP;
	public static int baseRFMOX;
	public static int baseRFTBU;
	public static int baseRFLEUOx;
	public static int baseRFHEUOx;
	public static int baseRFLEPOx;
	public static int baseRFHEPOx;
	public static int baseRFTBUOx;
	public static int baseRFLEN;
	public static int baseRFHEN;
	public static int baseRFLEA;
	public static int baseRFHEA;
	public static int baseRFLEC;
	public static int baseRFHEC;
	public static int baseRFLENOx;
	public static int baseRFHENOx;
	public static int baseRFLEAOx;
	public static int baseRFHEAOx;
	public static int baseRFLECOx;
	public static int baseRFHECOx;
	
	public static int baseFuelLEU;
	public static int baseFuelHEU;
	public static int baseFuelLEP;
	public static int baseFuelHEP;
	public static int baseFuelMOX;
	public static int baseFuelTBU;
	public static int baseFuelLEUOx;
	public static int baseFuelHEUOx;
	public static int baseFuelLEPOx;
	public static int baseFuelHEPOx;
	public static int baseFuelTBUOx;
	public static int baseFuelLEN;
	public static int baseFuelHEN;
	public static int baseFuelLEA;
	public static int baseFuelHEA;
	public static int baseFuelLEC;
	public static int baseFuelHEC;
	public static int baseFuelLENOx;
	public static int baseFuelHENOx;
	public static int baseFuelLEAOx;
	public static int baseFuelHEAOx;
	public static int baseFuelLECOx;
	public static int baseFuelHECOx;
	
	public static int baseHeatLEU;
	public static int baseHeatHEU;
	public static int baseHeatLEP;
	public static int baseHeatHEP;
	public static int baseHeatMOX;
	public static int baseHeatTBU;
	public static int baseHeatLEUOx;
	public static int baseHeatHEUOx;
	public static int baseHeatLEPOx;
	public static int baseHeatHEPOx;
	public static int baseHeatTBUOx;
	public static int baseHeatLEN;
	public static int baseHeatHEN;
	public static int baseHeatLEA;
	public static int baseHeatHEA;
	public static int baseHeatLEC;
	public static int baseHeatHEC;
	public static int baseHeatLENOx;
	public static int baseHeatHENOx;
	public static int baseHeatLEAOx;
	public static int baseHeatHEAOx;
	public static int baseHeatLECOx;
	public static int baseHeatHECOx;
	
	public static int standardCool;
	public static int waterCool;
	public static int cryotheumCool;
	public static int redstoneCool;
	public static int enderiumCool;
	public static int glowstoneCool;
	public static int heliumCool;
	public static int coolantCool;
	public static int quartzCool;
	public static int goldCool;
	public static int lapisCool;
	public static int diamondCool;
	public static int ironCool;
	public static int emeraldCool;
	public static int copperCool;
	public static int tinCool;
	public static int magnesiumCool;
	
	public static int fusionMaxRadius;
	public static int fusionRF;
	public static int fusionSteam;
	public static int fusionEfficiency;
	public static int fusionHeat;
	public static int electromagnetRF;
	public static boolean fusionMeltdowns;
	public static boolean fusionEfficiencyConverge;
	public static int fusionComparatorEfficiency;
	public static boolean fusionSounds;
	
	public static int baseRFHH;
	public static int baseRFHD;
	public static int baseRFHT;
	public static int baseRFHHe;
	public static int baseRFHB;
	public static int baseRFHLi6;
	public static int baseRFHLi7;
	public static int baseRFDD;
	public static int baseRFDT;
	public static int baseRFDHe;
	public static int baseRFDB;
	public static int baseRFDLi6;
	public static int baseRFDLi7;
	public static int baseRFTT;
	public static int baseRFTHe;
	public static int baseRFTB;
	public static int baseRFTLi6;
	public static int baseRFTLi7;
	public static int baseRFHeHe;
	public static int baseRFHeB;
	public static int baseRFHeLi6;
	public static int baseRFHeLi7;	
	public static int baseRFBB;
	public static int baseRFBLi6;
	public static int baseRFBLi7;	
	public static int baseRFLi6Li6;
	public static int baseRFLi6Li7;
	public static int baseRFLi7Li7;
	
	public static int baseFuelHH;
	public static int baseFuelHD;
	public static int baseFuelHT;
	public static int baseFuelHHe;
	public static int baseFuelHB;
	public static int baseFuelHLi6;
	public static int baseFuelHLi7;
	public static int baseFuelDD;
	public static int baseFuelDT;
	public static int baseFuelDHe;
	public static int baseFuelDB;
	public static int baseFuelDLi6;
	public static int baseFuelDLi7;
	public static int baseFuelTT;
	public static int baseFuelTHe;
	public static int baseFuelTB;
	public static int baseFuelTLi6;
	public static int baseFuelTLi7;
	public static int baseFuelHeHe;
	public static int baseFuelHeB;
	public static int baseFuelHeLi6;
	public static int baseFuelHeLi7;	
	public static int baseFuelBB;
	public static int baseFuelBLi6;
	public static int baseFuelBLi7;	
	public static int baseFuelLi6Li6;
	public static int baseFuelLi6Li7;
	public static int baseFuelLi7Li7;
	
	public static int heatHH;
	public static int heatHD;
	public static int heatHT;
	public static int heatHHe;
	public static int heatHB;
	public static int heatHLi6;
	public static int heatHLi7;
	public static int heatDD;
	public static int heatDT;
	public static int heatDHe;
	public static int heatDB;
	public static int heatDLi6;
	public static int heatDLi7;
	public static int heatTT;
	public static int heatTHe;
	public static int heatTB;
	public static int heatTLi6;
	public static int heatTLi7;
	public static int heatHeHe;
	public static int heatHeB;
	public static int heatHeLi6;
	public static int heatHeLi7;	
	public static int heatBB;
	public static int heatBLi6;
	public static int heatBLi7;	
	public static int heatLi6Li6;
	public static int heatLi6Li7;
	public static int heatLi7Li7;
	
	public static int ringMaxSize;
	public static int colliderRF;
	public static int colliderProduction;
	public static int synchrotronRF;
	public static int synchrotronProduction;
	public static int superElectromagnetRF;
	public static int electromagnetHe;
	public static int acceleratorProduction;
	public static boolean acceleratorSounds;
	
	public static int bronzeHarvestLevel;
	public static int bronzeDurability;
	public static int bronzeSpeed;
	public static int bronzeDamage;
	
	public static int toughHarvestLevel;
	public static int toughDurability;
	public static int toughSpeed;
	public static int toughDamage;
	
	public static int tPHarvestLevel;
	public static int tPDurability;
	public static int tPSpeed;
	public static int tPDamage;
	
	public static int dUHarvestLevel;
	public static int dUDurability;
	public static int dUSpeed;
	public static int dUDamage;
	
	public static int dUPHarvestLevel;
	public static int dUPDurability;
	public static int dUPSpeed;
	public static int dUPDamage;
	
	public static int boronHarvestLevel;
	public static int boronDurability;
	public static int boronSpeed;
	public static int boronDamage;
	
	// Твёрдый углерод: инструменты и броня 2.19d
	public static int hardCarbonHarvestLevel;
	public static int hardCarbonDurability;
	public static int hardCarbonSpeed;
	public static int hardCarbonDamage;
	
	// Нитрид бора: инструменты и броня 2.19d
	public static int boronNitrideHarvestLevel;
	public static int boronNitrideDurability;
	public static int boronNitrideSpeed;
	public static int boronNitrideDamage;
	
	//Armor
	public static int toughHelmID;
	public static int toughChestID;
	public static int toughLegsID;
	public static int toughBootsID;
	
	public static int boronHelmID;
	public static int boronChestID;
	public static int boronLegsID;
	public static int boronBootsID;
	
	public static int bronzeHelmID;
	public static int bronzeChestID;
	public static int bronzeLegsID;
	public static int bronzeBootsID;
	
	public static int dUHelmID;
	public static int dUChestID;
	public static int dULegsID;
	public static int dUBootsID;
	
	public static int hazmatHelmID;
	public static int hazmatChestID;
	public static int hazmatLegsID;
	public static int hazmatBootsID;
	
	public static Fluid liquidHelium;
	/** Гелий-газ и жидкий азот 2.19d, используемые процессором суперохлаждения. */
	public static Fluid helium;
	public static Fluid liquidNitrogen;
	public static Fluid fusionPlasma;
	public static Fluid steam;
	public static Fluid denseSteam;
	public static Fluid superdenseSteam;
	public static Fluid nitrogen;
	
	// Жидкости 2.19d: кислоты, расплавы, хладагенты и газы
	public static Fluid acid;
	public static Fluid corrosiveAcid;
	public static Fluid chocolate;
	public static Fluid unsweetenedChocolate;
	public static Fluid coolant;
	public static Fluid hotCoolant;
	public static Fluid corium;
	public static Fluid cryotheum;
	public static Fluid fissionFuel;
	public static Fluid flammable;
	public static Fluid glowstone;
	public static Fluid hotGas;
	public static Fluid molten;
	public static Fluid saltSolution;
	/** Тяжёлая вода и её ступени — для дистиллера из 2.19d. */
	public static Fluid heavyWater;
	public static Fluid lightWater;
	public static Fluid semiHeavyWater;
	/** Сероводород и его «отработанная» форма. */
	public static Fluid hydrogenSulfide;
	public static Fluid depletedHydrogenSulfide;
	public static Fluid sugar;
	/** Серная кислота и её соединения: перенос жидкостей 2.19d, которых не было. */
	public static Fluid sulfuricAcid;
	public static Fluid sulfurDioxide;
	public static Fluid sulfurTrioxide;
	public static Fluid oleum;
	public static Fluid hydrofluoricAcid;
	/** Сульфаты и бисульфаты в виде растворов. */
	public static Fluid ironSulfate;
	public static Fluid copperSulfate;
	public static Fluid sodiumSulfate;
	public static Fluid potassiumSulfate;
	/** Газы давления инфильтратора 2.19d. */
	public static Fluid argon;
	public static Fluid neon;
	
	@SidedProxy(clientSide = "nc.proxy.ClientProxy", serverSide = "nc.proxy.CommonProxy")
	public static CommonProxy NCProxy;
	
	public static final Material liquidhelium = (new MaterialLiquid(MapColor.redColor));
	public static DamageSource heliumfreeze = (new DamageSource("heliumfreeze")).setDamageBypassesArmor();
	public static final Material fusionplasma = (new MaterialLiquid(MapColor.purpleColor));
	public static DamageSource plasmaburn = (new DamageSource("plasmaburn")).setDamageBypassesArmor();
	public static final Material steamMaterial = (new MaterialLiquid(MapColor.grayColor));
	public static final Material gasMaterial = (new MaterialLiquid(MapColor.greenColor));
	public static DamageSource steamburn = (new DamageSource("steamburn")).setDamageBypassesArmor();
	
	public static Achievements achievements;
	
	public static Achievement nuclearFurnaceAchievement;
	public static Achievement dominosAchievement;
	public static Achievement fishAndRicecakeAchievement;
	public static Achievement heavyDutyWorkspaceAchievement;
	public static Achievement nukeAchievement;
	public static Achievement toolAchievement;
	public static Achievement reactionGeneratorAchievement;
	public static Achievement fissionControllerAchievement;
	public static Achievement RTGAchievement;
	public static Achievement fusionReactorAchievement;
	public static Achievement factoryAchievement;
	public static Achievement separatorAchievement;
	public static Achievement pistolAchievement;
	public static Achievement solarAchievement;
	public static Achievement oxidiserAchievement;
	public static Achievement synchrotronAchievement;
	public static Achievement antimatterBombAchievement;
	public static Achievement portableEnderChestAchievement;
	
	public static SimpleNetworkWrapper network;
	
	@EventHandler
	public void preInit(FMLPreInitializationEvent event) {	
		//config
		NCConfig.load();

		// Измерение «ядерная пустошь»: биом нужен уже в preInit, иначе
		// генератор чанков не сможет его назначить.
		nc.world.NCWorlds.preInit(event);

		// Настройки взрывов (config/Events/NuclearCraft.cfg)
		nc.util.NCExplosionConfig.load();
		
		// Совместимость с EventHelper: в лог пишем, найден ли мод и что включено
		System.out.println(nc.compat.EventHelperCompat.statusLine());
		
		// Recipes
		
		// Материалы инструментов и брони из ToolConfig.cfg читаются здесь и передаются
		// в регистрацию: сами классы регистрации не зависят от главного класса мода.
		NCRegistry.Materials materials = new NCRegistry.Materials();
		materials.bronzeHarvestLevel = bronzeHarvestLevel; materials.bronzeDurability = bronzeDurability;
		materials.bronzeSpeed = bronzeSpeed; materials.bronzeDamage = bronzeDamage;
		materials.toughHarvestLevel = toughHarvestLevel; materials.toughDurability = toughDurability;
		materials.toughSpeed = toughSpeed; materials.toughDamage = toughDamage;
		materials.tPHarvestLevel = tPHarvestLevel; materials.tPDurability = tPDurability;
		materials.tPSpeed = tPSpeed; materials.tPDamage = tPDamage;
		materials.dUHarvestLevel = dUHarvestLevel; materials.dUDurability = dUDurability;
		materials.dUSpeed = dUSpeed; materials.dUDamage = dUDamage;
		materials.dUPHarvestLevel = dUPHarvestLevel; materials.dUPDurability = dUPDurability;
		materials.dUPSpeed = dUPSpeed; materials.dUPDamage = dUPDamage;
		materials.boronHarvestLevel = boronHarvestLevel; materials.boronDurability = boronDurability;
		materials.boronSpeed = boronSpeed; materials.boronDamage = boronDamage;
		materials.hardCarbonHarvestLevel = hardCarbonHarvestLevel; materials.hardCarbonDurability = hardCarbonDurability;
		materials.hardCarbonSpeed = hardCarbonSpeed; materials.hardCarbonDamage = hardCarbonDamage;
		materials.boronNitrideHarvestLevel = boronNitrideHarvestLevel; materials.boronNitrideDurability = boronNitrideDurability;
		materials.boronNitrideSpeed = boronNitrideSpeed; materials.boronNitrideDamage = boronNitrideDamage;
		
		NCRegistry.register(materials);
		
		// Gui Handler
		@SuppressWarnings("unused")
		GuiHandler guiHandler = new GuiHandler();
		
		// Proxy
		NCProxy.registerRenderThings();
		NCProxy.registerSounds();
		NCProxy.registerTileEntitySpecialRenderer();
		
		// Packets
		PacketHandler.init();
		
		// Entities
		EntityHandler.registerMonsters(EntityNuclearMonster.class, "NuclearMonster");
		EntityHandler.registerPaul(EntityPaul.class, "Paul");
		EntityHandler.registerBrian(EntityBrian.class, "Brian");
		EntityHandler.registerNuke(EntityNukePrimed.class, "NukePrimed");
		EntityHandler.registerEMP(EntityEMPPrimed.class, "EMPPrimed");
		EntityHandler.registerAntimatterBomb(EntityAntimatterBombPrimed.class, "AntimatterBombPrimed");
		EntityHandler.registerNuclearGrenade(EntityNuclearGrenade.class, "NuclearGrenade");
		EntityHandler.registerFeralGhoul(nc.entity.EntityFeralGhoul.class, FeralGhoulType.STANDARD.name,
			feralGhoulEnabled[FeralGhoulType.STANDARD.id]);
		EntityHandler.registerFeralGhoul(nc.entity.EntityFeralGhoul.Glowing.class, FeralGhoulType.GLOWING.name,
			feralGhoulEnabled[FeralGhoulType.GLOWING.id]);
		EntityHandler.registerEntityBullet(EntityBullet.class, "EntityBullet");
				
		// Fuel Handler	
		GameRegistry.registerFuelHandler(new FuelHandler());
			
		// Random Chest Loot
		NCLoot.addLoot(enableLoot, lootModifier);
		
		// World Generation Registry
		GameRegistry.registerWorldGenerator(new OreGen(), 1);
		
		// Inter Mod Comms - Mekanism
		NBTTagCompound copperOreEnrichment = new NBTTagCompound();
		copperOreEnrichment.setTag("input", new ItemStack(NCBlocks.blockOre, 1, 0).writeToNBT(new NBTTagCompound()));
		copperOreEnrichment.setTag("output", new ItemStack(NCItems.material, 2, 15).writeToNBT(new NBTTagCompound()));
		FMLInterModComms.sendMessage("Mekanism", "EnrichmentChamberRecipe", copperOreEnrichment);
		
		NBTTagCompound tinOreEnrichment = new NBTTagCompound();
		tinOreEnrichment.setTag("input", new ItemStack(NCBlocks.blockOre, 1, 1).writeToNBT(new NBTTagCompound()));
		tinOreEnrichment.setTag("output", new ItemStack(NCItems.material, 2, 16).writeToNBT(new NBTTagCompound()));
		FMLInterModComms.sendMessage("Mekanism", "EnrichmentChamberRecipe", tinOreEnrichment);
		
		NBTTagCompound leadOreEnrichment = new NBTTagCompound();
		leadOreEnrichment.setTag("input", new ItemStack(NCBlocks.blockOre, 1, 2).writeToNBT(new NBTTagCompound()));
		leadOreEnrichment.setTag("output", new ItemStack(NCItems.material, 2, 17).writeToNBT(new NBTTagCompound()));
		FMLInterModComms.sendMessage("Mekanism", "EnrichmentChamberRecipe", leadOreEnrichment);
		
		NBTTagCompound silverOreEnrichment = new NBTTagCompound();
		silverOreEnrichment.setTag("input", new ItemStack(NCBlocks.blockOre, 1, 3).writeToNBT(new NBTTagCompound()));
		silverOreEnrichment.setTag("output", new ItemStack(NCItems.material, 2, 18).writeToNBT(new NBTTagCompound()));
		FMLInterModComms.sendMessage("Mekanism", "EnrichmentChamberRecipe", silverOreEnrichment);
		
		NBTTagCompound uraniumOreEnrichment = new NBTTagCompound();
		uraniumOreEnrichment.setTag("input", new ItemStack(NCBlocks.blockOre, 1, 4).writeToNBT(new NBTTagCompound()));
		uraniumOreEnrichment.setTag("output", new ItemStack(NCItems.material, 2, 19).writeToNBT(new NBTTagCompound()));
		FMLInterModComms.sendMessage("Mekanism", "EnrichmentChamberRecipe", uraniumOreEnrichment);
		
		NBTTagCompound thoriumOreEnrichment = new NBTTagCompound();
		thoriumOreEnrichment.setTag("input", new ItemStack(NCBlocks.blockOre, 1, 5).writeToNBT(new NBTTagCompound()));
		thoriumOreEnrichment.setTag("output", new ItemStack(NCItems.material, 2, 20).writeToNBT(new NBTTagCompound()));
		FMLInterModComms.sendMessage("Mekanism", "EnrichmentChamberRecipe", thoriumOreEnrichment);
		
		NBTTagCompound plutoniumOreEnrichment = new NBTTagCompound();
		plutoniumOreEnrichment.setTag("input", new ItemStack(NCBlocks.blockOre, 1, 6).writeToNBT(new NBTTagCompound()));
		plutoniumOreEnrichment.setTag("output", new ItemStack(NCItems.material, 2, 33).writeToNBT(new NBTTagCompound()));
		FMLInterModComms.sendMessage("Mekanism", "EnrichmentChamberRecipe", plutoniumOreEnrichment);
		
		NBTTagCompound lithiumOreEnrichment = new NBTTagCompound();
		lithiumOreEnrichment.setTag("input", new ItemStack(NCBlocks.blockOre, 1, 7).writeToNBT(new NBTTagCompound()));
		lithiumOreEnrichment.setTag("output", new ItemStack(NCItems.material, 2, 44).writeToNBT(new NBTTagCompound()));
		FMLInterModComms.sendMessage("Mekanism", "EnrichmentChamberRecipe", lithiumOreEnrichment);
		
		NBTTagCompound boronOreEnrichment = new NBTTagCompound();
		boronOreEnrichment.setTag("input", new ItemStack(NCBlocks.blockOre, 1, 8).writeToNBT(new NBTTagCompound()));
		boronOreEnrichment.setTag("output", new ItemStack(NCItems.material, 2, 45).writeToNBT(new NBTTagCompound()));
		FMLInterModComms.sendMessage("Mekanism", "EnrichmentChamberRecipe", boronOreEnrichment);
		
		NBTTagCompound magnesiumOreEnrichment = new NBTTagCompound();
		magnesiumOreEnrichment.setTag("input", new ItemStack(NCBlocks.blockOre, 1, 9).writeToNBT(new NBTTagCompound()));
		magnesiumOreEnrichment.setTag("output", new ItemStack(NCItems.material, 2, 51).writeToNBT(new NBTTagCompound()));
		FMLInterModComms.sendMessage("Mekanism", "EnrichmentChamberRecipe", magnesiumOreEnrichment);
		
		NBTTagCompound basicPlatingEnrichment = new NBTTagCompound();
		basicPlatingEnrichment.setTag("input", new ItemStack(NCItems.parts, workspace ? 4 : 8, 0).writeToNBT(new NBTTagCompound()));
		basicPlatingEnrichment.setTag("output", new ItemStack(NCItems.parts, 1, 3).writeToNBT(new NBTTagCompound()));
		FMLInterModComms.sendMessage("Mekanism", "EnrichmentChamberRecipe", basicPlatingEnrichment);
		
		NBTTagCompound ingotToPlatingEnrichment = new NBTTagCompound();
		ingotToPlatingEnrichment.setTag("input", new ItemStack(NCItems.material, 1, 7).writeToNBT(new NBTTagCompound()));
		ingotToPlatingEnrichment.setTag("output", new ItemStack(NCItems.parts, 2, 0).writeToNBT(new NBTTagCompound()));
		FMLInterModComms.sendMessage("Mekanism", "EnrichmentChamberRecipe", ingotToPlatingEnrichment);
		
		NBTTagCompound uraniumIngotCrushing = new NBTTagCompound();
		uraniumIngotCrushing.setTag("input", new ItemStack(NCItems.material, 1, 4).writeToNBT(new NBTTagCompound()));
		uraniumIngotCrushing.setTag("output", new ItemStack(NCItems.material, 1, 19).writeToNBT(new NBTTagCompound()));
		FMLInterModComms.sendMessage("Mekanism", "CrusherRecipe", uraniumIngotCrushing);
		
		NBTTagCompound thoriumIngotCrushing = new NBTTagCompound();
		thoriumIngotCrushing.setTag("input", new ItemStack(NCItems.material, 1, 5).writeToNBT(new NBTTagCompound()));
		thoriumIngotCrushing.setTag("output", new ItemStack(NCItems.material, 1, 20).writeToNBT(new NBTTagCompound()));
		FMLInterModComms.sendMessage("Mekanism", "CrusherRecipe", thoriumIngotCrushing);
		
		NBTTagCompound uraniumIngotOxideCrushing = new NBTTagCompound();
		uraniumIngotOxideCrushing.setTag("input", new ItemStack(NCItems.material, 1, 53).writeToNBT(new NBTTagCompound()));
		uraniumIngotOxideCrushing.setTag("output", new ItemStack(NCItems.material, 1, 54).writeToNBT(new NBTTagCompound()));
		FMLInterModComms.sendMessage("Mekanism", "CrusherRecipe", uraniumIngotOxideCrushing);
		
		NBTTagCompound thoriumIngotOxideCrushing = new NBTTagCompound();
		thoriumIngotOxideCrushing.setTag("input", new ItemStack(NCItems.material, 1, 126).writeToNBT(new NBTTagCompound()));
		thoriumIngotOxideCrushing.setTag("output", new ItemStack(NCItems.material, 1, 127).writeToNBT(new NBTTagCompound()));
		FMLInterModComms.sendMessage("Mekanism", "CrusherRecipe", thoriumIngotOxideCrushing);
		
		NBTTagCompound bronzeIngotCrushing = new NBTTagCompound();
		bronzeIngotCrushing.setTag("input", new ItemStack(NCItems.material, 1, 6).writeToNBT(new NBTTagCompound()));
		bronzeIngotCrushing.setTag("output", new ItemStack(NCItems.material, 1, 21).writeToNBT(new NBTTagCompound()));
		FMLInterModComms.sendMessage("Mekanism", "CrusherRecipe", bronzeIngotCrushing);
		
		NBTTagCompound toughIngotCrushing = new NBTTagCompound();
		toughIngotCrushing.setTag("input", new ItemStack(NCItems.material, 1, 7).writeToNBT(new NBTTagCompound()));
		toughIngotCrushing.setTag("output", new ItemStack(NCItems.material, 1, 22).writeToNBT(new NBTTagCompound()));
		FMLInterModComms.sendMessage("Mekanism", "CrusherRecipe", toughIngotCrushing);
		
		NBTTagCompound lithiumIngotCrushing = new NBTTagCompound();
		lithiumIngotCrushing.setTag("input", new ItemStack(NCItems.material, 1, 42).writeToNBT(new NBTTagCompound()));
		lithiumIngotCrushing.setTag("output", new ItemStack(NCItems.material, 1, 44).writeToNBT(new NBTTagCompound()));
		FMLInterModComms.sendMessage("Mekanism", "CrusherRecipe", lithiumIngotCrushing);
		
		NBTTagCompound boronIngotCrushing = new NBTTagCompound();
		boronIngotCrushing.setTag("input", new ItemStack(NCItems.material, 1, 43).writeToNBT(new NBTTagCompound()));
		boronIngotCrushing.setTag("output", new ItemStack(NCItems.material, 1, 45).writeToNBT(new NBTTagCompound()));
		FMLInterModComms.sendMessage("Mekanism", "CrusherRecipe", boronIngotCrushing);
		
		NBTTagCompound magnesiumIngotCrushing = new NBTTagCompound();
		magnesiumIngotCrushing.setTag("input", new ItemStack(NCItems.material, 1, 50).writeToNBT(new NBTTagCompound()));
		magnesiumIngotCrushing.setTag("output", new ItemStack(NCItems.material, 1, 51).writeToNBT(new NBTTagCompound()));
		FMLInterModComms.sendMessage("Mekanism", "CrusherRecipe", magnesiumIngotCrushing);
		
		NBTTagCompound mgbIngotCrushing = new NBTTagCompound();
		mgbIngotCrushing.setTag("input", new ItemStack(NCItems.material, 1, 71).writeToNBT(new NBTTagCompound()));
		mgbIngotCrushing.setTag("output", new ItemStack(NCItems.material, 1, 72).writeToNBT(new NBTTagCompound()));
		FMLInterModComms.sendMessage("Mekanism", "CrusherRecipe", mgbIngotCrushing);
		
		NBTTagCompound rCrushing = new NBTTagCompound();
		rCrushing.setTag("input", new ItemStack(NCItems.material, 1, 73).writeToNBT(new NBTTagCompound()));
		rCrushing.setTag("output", new ItemStack(NCItems.material, 1, 74).writeToNBT(new NBTTagCompound()));
		FMLInterModComms.sendMessage("Mekanism", "CrusherRecipe", rCrushing);
		
		NBTTagCompound graphiteIngotCrushing = new NBTTagCompound();
		graphiteIngotCrushing.setTag("input", new ItemStack(NCItems.material, 1, 76).writeToNBT(new NBTTagCompound()));
		graphiteIngotCrushing.setTag("output", new ItemStack(NCItems.material, 1, 77).writeToNBT(new NBTTagCompound()));
		FMLInterModComms.sendMessage("Mekanism", "CrusherRecipe", graphiteIngotCrushing);
		
		NBTTagCompound hardCarbonIngotCrushing = new NBTTagCompound();
		hardCarbonIngotCrushing.setTag("input", new ItemStack(NCItems.material, 1, 78).writeToNBT(new NBTTagCompound()));
		hardCarbonIngotCrushing.setTag("output", new ItemStack(NCItems.material, 1, 79).writeToNBT(new NBTTagCompound()));
		FMLInterModComms.sendMessage("Mekanism", "CrusherRecipe", hardCarbonIngotCrushing);
		
		NBTTagCompound LiMnO2IngotCrushing = new NBTTagCompound();
		LiMnO2IngotCrushing.setTag("input", new ItemStack(NCItems.material, 1, 80).writeToNBT(new NBTTagCompound()));
		LiMnO2IngotCrushing.setTag("output", new ItemStack(NCItems.material, 1, 81).writeToNBT(new NBTTagCompound()));
		FMLInterModComms.sendMessage("Mekanism", "CrusherRecipe", LiMnO2IngotCrushing);
		
		
		// Inter Mod Comms - AE2
		FMLInterModComms.sendMessage("appliedenergistics2", "whitelist-spatial", TileNuclearFurnace.class.getCanonicalName());
		FMLInterModComms.sendMessage("appliedenergistics2", "whitelist-spatial", TileFurnace.class.getCanonicalName());
		FMLInterModComms.sendMessage("appliedenergistics2", "whitelist-spatial", TileCrusher.class.getCanonicalName());
		FMLInterModComms.sendMessage("appliedenergistics2", "whitelist-spatial", TileElectricCrusher.class.getCanonicalName());
		FMLInterModComms.sendMessage("appliedenergistics2", "whitelist-spatial", TileElectricFurnace.class.getCanonicalName());
		FMLInterModComms.sendMessage("appliedenergistics2", "whitelist-spatial", TileReactionGenerator.class.getCanonicalName());
		FMLInterModComms.sendMessage("appliedenergistics2", "whitelist-spatial", TileSeparator.class.getCanonicalName());
		FMLInterModComms.sendMessage("appliedenergistics2", "whitelist-spatial", TileHastener.class.getCanonicalName());
		FMLInterModComms.sendMessage("appliedenergistics2", "whitelist-spatial", TileMelter.class.getCanonicalName());
		FMLInterModComms.sendMessage("appliedenergistics2", "whitelist-spatial", TileAlloyFurnace.class.getCanonicalName());
		FMLInterModComms.sendMessage("appliedenergistics2", "whitelist-spatial", TileManufactory.class.getCanonicalName());
		FMLInterModComms.sendMessage("appliedenergistics2", "whitelist-spatial", TileRockCrusher.class.getCanonicalName());
		FMLInterModComms.sendMessage("appliedenergistics2", "whitelist-spatial", TilePressurizer.class.getCanonicalName());
		FMLInterModComms.sendMessage("appliedenergistics2", "whitelist-spatial", TileCrystallizer.class.getCanonicalName());
		FMLInterModComms.sendMessage("appliedenergistics2", "whitelist-spatial", TileInfuser.class.getCanonicalName());
		FMLInterModComms.sendMessage("appliedenergistics2", "whitelist-spatial", TileDecayGenerator.class.getCanonicalName());
		FMLInterModComms.sendMessage("appliedenergistics2", "whitelist-spatial", TileFluidExtractor.class.getCanonicalName());
		FMLInterModComms.sendMessage("appliedenergistics2", "whitelist-spatial", TileDissolver.class.getCanonicalName());
		FMLInterModComms.sendMessage("appliedenergistics2", "whitelist-spatial", TileCollector.class.getCanonicalName());
		FMLInterModComms.sendMessage("appliedenergistics2", "whitelist-spatial", TileFissionReactor.class.getCanonicalName());
		FMLInterModComms.sendMessage("appliedenergistics2", "whitelist-spatial", TileFissionReactorSteam.class.getCanonicalName());
		FMLInterModComms.sendMessage("appliedenergistics2", "whitelist-spatial", TileNuclearWorkspace.class.getCanonicalName());
		FMLInterModComms.sendMessage("appliedenergistics2", "whitelist-spatial", TileFusionReactor.class.getCanonicalName());
		FMLInterModComms.sendMessage("appliedenergistics2", "whitelist-spatial", TileFusionReactorSteam.class.getCanonicalName());
		FMLInterModComms.sendMessage("appliedenergistics2", "whitelist-spatial", TileTubing1.class.getCanonicalName());
		FMLInterModComms.sendMessage("appliedenergistics2", "whitelist-spatial", TileTubing2.class.getCanonicalName());
		FMLInterModComms.sendMessage("appliedenergistics2", "whitelist-spatial", TileRTG.class.getCanonicalName());
		FMLInterModComms.sendMessage("appliedenergistics2", "whitelist-spatial", TileAmRTG.class.getCanonicalName());
		FMLInterModComms.sendMessage("appliedenergistics2", "whitelist-spatial", TileCfRTG.class.getCanonicalName());
		FMLInterModComms.sendMessage("appliedenergistics2", "whitelist-spatial", TileWRTG.class.getCanonicalName());
		FMLInterModComms.sendMessage("appliedenergistics2", "whitelist-spatial", TileSteamGenerator.class.getCanonicalName());
		FMLInterModComms.sendMessage("appliedenergistics2", "whitelist-spatial", TileSteamDecompressor.class.getCanonicalName());
		FMLInterModComms.sendMessage("appliedenergistics2", "whitelist-spatial", TileDenseSteamDecompressor.class.getCanonicalName());
		FMLInterModComms.sendMessage("appliedenergistics2", "whitelist-spatial", TileFusionReactorBlock.class.getCanonicalName());
		FMLInterModComms.sendMessage("appliedenergistics2", "whitelist-spatial", TileFusionReactorBlockTop.class.getCanonicalName());
		FMLInterModComms.sendMessage("appliedenergistics2", "whitelist-spatial", TileFusionReactorSteamBlock.class.getCanonicalName());
		FMLInterModComms.sendMessage("appliedenergistics2", "whitelist-spatial", TileFusionReactorSteamBlockTop.class.getCanonicalName());
		FMLInterModComms.sendMessage("appliedenergistics2", "whitelist-spatial", TileElectrolyser.class.getCanonicalName());
		FMLInterModComms.sendMessage("appliedenergistics2", "whitelist-spatial", TileOxidiser.class.getCanonicalName());
		FMLInterModComms.sendMessage("appliedenergistics2", "whitelist-spatial", TileIoniser.class.getCanonicalName());
		FMLInterModComms.sendMessage("appliedenergistics2", "whitelist-spatial", TileIrradiator.class.getCanonicalName());
		FMLInterModComms.sendMessage("appliedenergistics2", "whitelist-spatial", TileCooler.class.getCanonicalName());
		FMLInterModComms.sendMessage("appliedenergistics2", "whitelist-spatial", TileFactory.class.getCanonicalName());
		FMLInterModComms.sendMessage("appliedenergistics2", "whitelist-spatial", TileAssembler.class.getCanonicalName());
		FMLInterModComms.sendMessage("appliedenergistics2", "whitelist-spatial", TileHeliumExtractor.class.getCanonicalName());
		FMLInterModComms.sendMessage("appliedenergistics2", "whitelist-spatial", TileRecycler.class.getCanonicalName());
		FMLInterModComms.sendMessage("appliedenergistics2", "whitelist-spatial", TileSolarPanel.class.getCanonicalName());
		
		FMLInterModComms.sendMessage("appliedenergistics2", "whitelist-spatial", TileElectromagnet.class.getCanonicalName());
		FMLInterModComms.sendMessage("appliedenergistics2", "whitelist-spatial", TileSuperElectromagnet.class.getCanonicalName());
		FMLInterModComms.sendMessage("appliedenergistics2", "whitelist-spatial", TileSupercooler.class.getCanonicalName());
		FMLInterModComms.sendMessage("appliedenergistics2", "whitelist-spatial", TileSynchrotron.class.getCanonicalName());
		
		FMLInterModComms.sendMessage("appliedenergistics2", "whitelist-spatial", TileLithiumIonBattery.class.getCanonicalName());
		FMLInterModComms.sendMessage("appliedenergistics2", "whitelist-spatial", TileVoltaicPile.class.getCanonicalName());
		
		FMLInterModComms.sendMessage("appliedenergistics2", "whitelist-spatial", TileSimpleQuantum.class.getCanonicalName());
	}
	
	@EventHandler
	public void init(FMLInitializationEvent event) {
		// Измерение пустоши регистрируем после блоков и биома.
		nc.world.NCWorlds.init();
		// Описания больших машин — для отчёта и единой точки настройки.
		nc.multiblock.large.LargeMachineInit.init();

		// Обработчик событий пустоши: слабость от долгого пребывания.
		FMLCommonHandler.instance().bus().register(new nc.world.WastelandEventHandler());

		// Ores Ore Dictionary
		OreDictionary.registerOre("oreUranium", new ItemStack(NCBlocks.blockOre, 1, 4));
		OreDictionary.registerOre("oreCopper", new ItemStack(NCBlocks.blockOre, 1, 0));
		OreDictionary.registerOre("oreTin", new ItemStack(NCBlocks.blockOre, 1, 1));
		OreDictionary.registerOre("oreLead", new ItemStack(NCBlocks.blockOre, 1, 2));
		OreDictionary.registerOre("oreSilver", new ItemStack(NCBlocks.blockOre, 1, 3));
		OreDictionary.registerOre("oreThorium", new ItemStack(NCBlocks.blockOre, 1, 5));
		OreDictionary.registerOre("orePlutonium", new ItemStack(NCBlocks.blockOre, 1, 6));
		OreDictionary.registerOre("oreLithium", new ItemStack(NCBlocks.blockOre, 1, 7));
		OreDictionary.registerOre("oreBoron", new ItemStack(NCBlocks.blockOre, 1, 8));
		OreDictionary.registerOre("oreMagnesium", new ItemStack(NCBlocks.blockOre, 1, 9));
		
		// Items Ore Dictionary
		OreDictionary.registerOre("ingotUranium", new ItemStack(NCItems.material, 1, 4));
		OreDictionary.registerOre("ingotCopper", new ItemStack(NCItems.material, 1, 0));
		OreDictionary.registerOre("ingotTin", new ItemStack(NCItems.material, 1, 1));
		OreDictionary.registerOre("ingotLead", new ItemStack(NCItems.material, 1, 2));
		OreDictionary.registerOre("ingotSilver", new ItemStack(NCItems.material, 1, 3));
		OreDictionary.registerOre("ingotBronze", new ItemStack(NCItems.material, 1, 6));
		OreDictionary.registerOre("ingotThorium", new ItemStack(NCItems.material, 1, 5));
		OreDictionary.registerOre("ingotLithium", new ItemStack(NCItems.material, 1, 42));
		OreDictionary.registerOre("ingotBoron", new ItemStack(NCItems.material, 1, 43));
		OreDictionary.registerOre("ingotTough", new ItemStack(NCItems.material, 1, 7));
		// Пыль и самоцветы, перенесённые из 2.19d
		OreDictionary.registerOre("dustBeryllium", new ItemStack(NCItems.material, 1, 132));
		OreDictionary.registerOre("dustZirconium", new ItemStack(NCItems.material, 1, 133));
		OreDictionary.registerOre("dustManganese", new ItemStack(NCItems.material, 1, 134));
		OreDictionary.registerOre("dustAluminum", new ItemStack(NCItems.material, 1, 135));
		OreDictionary.registerOre("dustAluminium", new ItemStack(NCItems.material, 1, 135));
		OreDictionary.registerOre("gemFluorite", new ItemStack(NCItems.material, 1, 136));
		OreDictionary.registerOre("gemVilliaumite", new ItemStack(NCItems.material, 1, 137));
		OreDictionary.registerOre("gemCarobbiite", new ItemStack(NCItems.material, 1, 138));
		OreDictionary.registerOre("gemBoronNitride", new ItemStack(NCItems.material, 1, 139));
		OreDictionary.registerOre("gemBoronArsenide", new ItemStack(NCItems.material, 1, 140));
		OreDictionary.registerOre("itemSilicon", new ItemStack(NCItems.material, 1, 141));
		OreDictionary.registerOre("gemSilicon", new ItemStack(NCItems.material, 1, 141));
		OreDictionary.registerOre("dustFluorite", new ItemStack(NCItems.material, 1, 142));
		OreDictionary.registerOre("dustVilliaumite", new ItemStack(NCItems.material, 1, 143));
		OreDictionary.registerOre("dustCarobbiite", new ItemStack(NCItems.material, 1, 144));
		OreDictionary.registerOre("dustBoronNitride", new ItemStack(NCItems.material, 1, 145));
		OreDictionary.registerOre("dustArsenic", new ItemStack(NCItems.material, 1, 146));
		OreDictionary.registerOre("dustSulfur", new ItemStack(NCItems.material, 1, 147));
		OreDictionary.registerOre("dustEndStone", new ItemStack(NCItems.material, 1, 148));
		// Alias spelling used by older NuclearCraft and other mods.
		OreDictionary.registerOre("dustEndstone", new ItemStack(NCItems.material, 1, 148));
		OreDictionary.registerOre("dustRhodochrosite", new ItemStack(NCItems.material, 1, 149));
		OreDictionary.registerOre("dustBarite", new ItemStack(NCItems.material, 1, 152));
		OreDictionary.registerOre("dustNichromite", new ItemStack(NCItems.material, 1, 153));
		OreDictionary.registerOre("dustDysprholminite", new ItemStack(NCItems.material, 1, 154));
		// Пыль деления 2.19d (FissionDustType)
		OreDictionary.registerOre("dustBismuth", new ItemStack(NCItems.fissionDust, 1, 0));
		OreDictionary.registerOre("dustRadium", new ItemStack(NCItems.fissionDust, 1, 1));
		OreDictionary.registerOre("dustPolonium", new ItemStack(NCItems.fissionDust, 1, 2));
		OreDictionary.registerOre("dustTBP", new ItemStack(NCItems.fissionDust, 1, 3));
		OreDictionary.registerOre("dustProtactinium233", new ItemStack(NCItems.fissionDust, 1, 4));
		OreDictionary.registerOre("dustStrontium90", new ItemStack(NCItems.fissionDust, 1, 5));
		OreDictionary.registerOre("dustMolybdenum", new ItemStack(NCItems.fissionDust, 1, 6));
		OreDictionary.registerOre("dustRuthenium106", new ItemStack(NCItems.fissionDust, 1, 7));
		OreDictionary.registerOre("dustCesium137", new ItemStack(NCItems.fissionDust, 1, 8));
		OreDictionary.registerOre("dustCaesium137", new ItemStack(NCItems.fissionDust, 1, 8));
		OreDictionary.registerOre("dustPromethium147", new ItemStack(NCItems.fissionDust, 1, 9));
		OreDictionary.registerOre("dustEuropium155", new ItemStack(NCItems.fissionDust, 1, 10));
		// Сплавы 2.19d
		OreDictionary.registerOre("ingotSteel", new ItemStack(NCItems.alloy, 1, 3));
		OreDictionary.registerOre("ingotFerroboron", new ItemStack(NCItems.alloy, 1, 4));
		OreDictionary.registerOre("ingotShibuichi", new ItemStack(NCItems.alloy, 1, 5));
		OreDictionary.registerOre("ingotTinSilver", new ItemStack(NCItems.alloy, 1, 6));
		OreDictionary.registerOre("ingotLeadPlatinum", new ItemStack(NCItems.alloy, 1, 7));
		OreDictionary.registerOre("ingotExtreme", new ItemStack(NCItems.alloy, 1, 8));
		OreDictionary.registerOre("ingotZircaloy", new ItemStack(NCItems.alloy, 1, 9));
		OreDictionary.registerOre("ingotHSLASteel", new ItemStack(NCItems.alloy, 1, 10));
		OreDictionary.registerOre("ingotZirconiumMolybdenum", new ItemStack(NCItems.alloy, 1, 11));
		OreDictionary.registerOre("ingotHastelloy", new ItemStack(NCItems.alloy, 1, 12));
		OreDictionary.registerOre("ingotSamarium", new ItemStack(NCItems.alloy, 1, 13));
		// Соединения 2.19d
		OreDictionary.registerOre("dustCalciumSulfate", new ItemStack(NCItems.compound, 1, 0));
		OreDictionary.registerOre("dustCrystalBinder", new ItemStack(NCItems.compound, 1, 1));
		OreDictionary.registerOre("dustEnergeticBlend", new ItemStack(NCItems.compound, 1, 2));
		OreDictionary.registerOre("dustSodiumFluoride", new ItemStack(NCItems.compound, 1, 3));
		OreDictionary.registerOre("dustPotassiumFluoride", new ItemStack(NCItems.compound, 1, 4));
		OreDictionary.registerOre("dustSodiumHydroxide", new ItemStack(NCItems.compound, 1, 5));
		OreDictionary.registerOre("dustPotassiumHydroxide", new ItemStack(NCItems.compound, 1, 6));
		OreDictionary.registerOre("dustBorax", new ItemStack(NCItems.compound, 1, 7));
		OreDictionary.registerOre("dustDimensionalBlend", new ItemStack(NCItems.compound, 1, 8));
		// Name used by the 1.12.2 Enricher recipe.
		OreDictionary.registerOre("dustDimensional", new ItemStack(NCItems.compound, 1, 8));
		OreDictionary.registerOre("dustCMnBlend", new ItemStack(NCItems.compound, 1, 9));
		OreDictionary.registerOre("dustAlugentum", new ItemStack(NCItems.compound, 1, 10));
		OreDictionary.registerOre("dustIrradiatedBorax", new ItemStack(NCItems.compound, 1, 11));
		// Семь соединений, перенесённых в конец массива метаданных.
		OreDictionary.registerOre("dustAmmoniumSulfate", new ItemStack(NCItems.compound, 1, 13));
		OreDictionary.registerOre("dustAmmoniumBisulfate", new ItemStack(NCItems.compound, 1, 14));
		OreDictionary.registerOre("dustAmmoniumPersulfate", new ItemStack(NCItems.compound, 1, 15));
		OreDictionary.registerOre("dustHydroquinone", new ItemStack(NCItems.compound, 1, 16));
		OreDictionary.registerOre("dustSodiumHydroquinone", new ItemStack(NCItems.compound, 1, 17));
		OreDictionary.registerOre("dustPotassiumHydroquinone", new ItemStack(NCItems.compound, 1, 18));
		OreDictionary.registerOre("dustBariumSulfide", new ItemStack(NCItems.compound, 1, 19));
		// Детали машин 2.19d
		OreDictionary.registerOre("servo", new ItemStack(NCItems.parts, 1, 21));
		OreDictionary.registerOre("motor", new ItemStack(NCItems.parts, 1, 22));
		OreDictionary.registerOre("actuator", new ItemStack(NCItems.parts, 1, 23));
		OreDictionary.registerOre("chassis", new ItemStack(NCItems.parts, 1, 24));
		OreDictionary.registerOre("frameSteel", new ItemStack(NCItems.parts, 1, 25));
		// Совместимость с именем словаря руд, используемым upstream-крафтами.
		OreDictionary.registerOre("steelFrame", new ItemStack(NCItems.parts, 1, 25));
		OreDictionary.registerOre("fiberSiliconCarbide", new ItemStack(NCItems.parts, 1, 26));
		OreDictionary.registerOre("plateElite", new ItemStack(NCItems.parts, 1, 27));
		// Dedicated 2.19d material used by the TRISO fuel Assembler chain.
		OreDictionary.registerOre("ingotPyrolyticCarbon", new ItemStack(NCItems.parts, 1, 28));

		// Слитки, перенесённые из 2.19d: бериллий, цирконий, марганец, алюминий
		OreDictionary.registerOre("ingotBeryllium", new ItemStack(NCItems.material, 1, 128));
		OreDictionary.registerOre("ingotZirconium", new ItemStack(NCItems.material, 1, 129));
		OreDictionary.registerOre("ingotManganese", new ItemStack(NCItems.material, 1, 130));
		// Алюминий в сборках 1.7.10 пишут и как Aluminium, и как Aluminum
		OreDictionary.registerOre("ingotAluminum", new ItemStack(NCItems.material, 1, 131));
		OreDictionary.registerOre("ingotAluminium", new ItemStack(NCItems.material, 1, 131));
		// Блоки металлов: тот же словарь, что у ванильных «blockXxx»
		OreDictionary.registerOre("blockBeryllium", new ItemStack(NCBlocks.blockBlock, 1, 11));
		OreDictionary.registerOre("blockZirconium", new ItemStack(NCBlocks.blockBlock, 1, 12));
		OreDictionary.registerOre("blockManganese", new ItemStack(NCBlocks.blockBlock, 1, 13));
		OreDictionary.registerOre("blockAluminum", new ItemStack(NCBlocks.blockBlock, 1, 14));
		OreDictionary.registerOre("blockAluminium", new ItemStack(NCBlocks.blockBlock, 1, 14));
		// These blocks use a separate two-entry block; metadata 7-14 is occupied.
		OreDictionary.registerOre("blockHolmium", new ItemStack(NCBlocks.rareEarthBlock, 1, 0));
		OreDictionary.registerOre("blockDysprosium", new ItemStack(NCBlocks.rareEarthBlock, 1, 1));
		OreDictionary.registerOre("ingotMagnesium", new ItemStack(NCItems.material, 1, 50));
		OreDictionary.registerOre("ingotUraniumOxide", new ItemStack(NCItems.material, 1, 53));
		OreDictionary.registerOre("ingotThoriumOxide", new ItemStack(NCItems.material, 1, 126));
		OreDictionary.registerOre("ingotMagnesiumDiboride", new ItemStack(NCItems.material, 1, 71));
		OreDictionary.registerOre("gemRhodochrosite", new ItemStack(NCItems.material, 1, 73));
		OreDictionary.registerOre("ingotGraphite", new ItemStack(NCItems.material, 1, 76));
		OreDictionary.registerOre("ingotHardCarbon", new ItemStack(NCItems.material, 1, 78));
		OreDictionary.registerOre("ingotLithiumManganeseDioxide", new ItemStack(NCItems.material, 1, 80));
		// Remaining 2.19d ingot variants, including stable decay products and
		// the oxide outputs used by the Infuser's oxygen recipes.
		OreDictionary.registerOre("ingotZirconia", new ItemStack(NCItems.material, 1, 155));
		OreDictionary.registerOre("ingotPalladium", new ItemStack(NCItems.material, 1, 156));
		OreDictionary.registerOre("ingotTinOxide", new ItemStack(NCItems.material, 1, 157));
		OreDictionary.registerOre("ingotNickelOxide", new ItemStack(NCItems.material, 1, 158));
		OreDictionary.registerOre("ingotCobaltOxide", new ItemStack(NCItems.material, 1, 159));
		OreDictionary.registerOre("ingotRutheniumOxide", new ItemStack(NCItems.material, 1, 160));
		OreDictionary.registerOre("ingotIridiumOxide", new ItemStack(NCItems.material, 1, 161));
		OreDictionary.registerOre("ingotHolmium", new ItemStack(NCItems.material, 1, 162));
		OreDictionary.registerOre("ingotDysprosium", new ItemStack(NCItems.material, 1, 163));
		OreDictionary.registerOre("ingotGadolinium", new ItemStack(NCItems.material, 1, 164));
		OreDictionary.registerOre("ingotManganeseOxide", new ItemStack(NCItems.material, 1, 175));
		OreDictionary.registerOre("ingotManganeseDioxide", new ItemStack(NCItems.material, 1, 176));
		
		// Dusts Ore Dictionary
		OreDictionary.registerOre("dustIron", new ItemStack(NCItems.material, 1, 8));
		OreDictionary.registerOre("dustGold", new ItemStack(NCItems.material, 1, 9));
		OreDictionary.registerOre("dustLapis", new ItemStack(NCItems.material, 1, 10));
		OreDictionary.registerOre("dustDiamond", new ItemStack(NCItems.material, 1, 11));
		OreDictionary.registerOre("dustEmerald", new ItemStack(NCItems.material, 1, 12));
		OreDictionary.registerOre("dustQuartz", new ItemStack(NCItems.material, 1, 13));
		OreDictionary.registerOre("dustCoal", new ItemStack(NCItems.material, 1, 14));
		OreDictionary.registerOre("dustCopper", new ItemStack(NCItems.material, 1, 15));
		OreDictionary.registerOre("dustLead", new ItemStack(NCItems.material, 1, 17));
		OreDictionary.registerOre("dustTinyLead", new ItemStack(NCItems.material, 1, 23));
		OreDictionary.registerOre("dustTin", new ItemStack(NCItems.material, 1, 16));
		OreDictionary.registerOre("dustSilver", new ItemStack(NCItems.material, 1, 18));
		OreDictionary.registerOre("dustUranium", new ItemStack(NCItems.material, 1, 19));
		OreDictionary.registerOre("dustThorium", new ItemStack(NCItems.material, 1, 20));
		OreDictionary.registerOre("dustBronze", new ItemStack(NCItems.material, 1, 21));
		OreDictionary.registerOre("dustLithium", new ItemStack(NCItems.material, 1, 44));
		OreDictionary.registerOre("dustBoron", new ItemStack(NCItems.material, 1, 45));
		OreDictionary.registerOre("dustTough", new ItemStack(NCItems.material, 1, 22));
		OreDictionary.registerOre("dustMagnesium", new ItemStack(NCItems.material, 1, 51));
		OreDictionary.registerOre("dustObsidian", new ItemStack(NCItems.material, 1, 52));
		OreDictionary.registerOre("dustUraniumOxide", new ItemStack(NCItems.material, 1, 54));
		OreDictionary.registerOre("dustThoriumOxide", new ItemStack(NCItems.material, 1, 127));
		OreDictionary.registerOre("dustMagnesiumDiboride", new ItemStack(NCItems.material, 1, 72));
		OreDictionary.registerOre("dustManganeseOxide", new ItemStack(NCItems.material, 1, 74));
		OreDictionary.registerOre("dustManganeseDioxide", new ItemStack(NCItems.material, 1, 75));
		OreDictionary.registerOre("dustGraphite", new ItemStack(NCItems.material, 1, 77));
		OreDictionary.registerOre("dustHardCarbon", new ItemStack(NCItems.material, 1, 79));
		OreDictionary.registerOre("dustLithiumManganeseDioxide", new ItemStack(NCItems.material, 1, 81));
		// Dust counterparts of the remaining 2.19d ingots.
		OreDictionary.registerOre("dustZirconia", new ItemStack(NCItems.material, 1, 165));
		OreDictionary.registerOre("dustPalladium", new ItemStack(NCItems.material, 1, 166));
		OreDictionary.registerOre("dustTinOxide", new ItemStack(NCItems.material, 1, 167));
		OreDictionary.registerOre("dustNickelOxide", new ItemStack(NCItems.material, 1, 168));
		OreDictionary.registerOre("dustCobaltOxide", new ItemStack(NCItems.material, 1, 169));
		OreDictionary.registerOre("dustRutheniumOxide", new ItemStack(NCItems.material, 1, 170));
		OreDictionary.registerOre("dustIridiumOxide", new ItemStack(NCItems.material, 1, 171));
		OreDictionary.registerOre("dustHolmium", new ItemStack(NCItems.material, 1, 172));
		OreDictionary.registerOre("dustDysprosium", new ItemStack(NCItems.material, 1, 173));
		OreDictionary.registerOre("dustGadolinium", new ItemStack(NCItems.material, 1, 174));
		
		// Blocks Ore Dictionary
		OreDictionary.registerOre("blockUranium", new ItemStack(NCBlocks.blockBlock, 1, 4));
		OreDictionary.registerOre("blockCopper", new ItemStack(NCBlocks.blockBlock, 1, 0));
		OreDictionary.registerOre("blockTin", new ItemStack(NCBlocks.blockBlock, 1, 1));
		OreDictionary.registerOre("blockLead", new ItemStack(NCBlocks.blockBlock, 1, 2));
		OreDictionary.registerOre("blockSilver", new ItemStack(NCBlocks.blockBlock, 1, 3));
		OreDictionary.registerOre("blockBronze", new ItemStack(NCBlocks.blockBlock, 1, 6));
		OreDictionary.registerOre("blockThorium", new ItemStack(NCBlocks.blockBlock, 1, 5));
		OreDictionary.registerOre("blockTough", new ItemStack(NCBlocks.blockBlock, 1, 7));
		OreDictionary.registerOre("blockLithium", new ItemStack(NCBlocks.blockBlock, 1, 8));
		OreDictionary.registerOre("blockBoron", new ItemStack(NCBlocks.blockBlock, 1, 9));
		OreDictionary.registerOre("blockMagnesium", new ItemStack(NCBlocks.blockBlock, 1, 10));
		OreDictionary.registerOre("blockGraphite", new ItemStack(NCBlocks.graphiteBlock));
		// Dense blocks of radioisotopes used by the upstream fission fuel chain.
		String[] fertileBlockOreNames = {"blockUranium238", "blockNeptunium237", "blockPlutonium242",
			"blockAmericium243", "blockCurium246", "blockBerkelium247", "blockCalifornium252"};
		for (int i = 0; i < fertileBlockOreNames.length; i++) {
			OreDictionary.registerOre(fertileBlockOreNames[i], new ItemStack(NCBlocks.fertileIsotope, 1, i));
		}
		OreDictionary.registerOre("corium", new ItemStack(NCItems.bucketCorium));
		OreDictionary.registerOre("solidifiedCorium", new ItemStack(NCBlocks.solidifiedCorium));
		OreDictionary.registerOre("blockDistributorBuffer", new ItemStack(NCBlocks.distributorBuffer));
		OreDictionary.registerOre("blockDistributorInlet", new ItemStack(NCBlocks.distributorInlet));
		OreDictionary.registerOre("blockDistributorOutlet", new ItemStack(NCBlocks.distributorOutlet));
		
		// Parts Ore Dictionary
		OreDictionary.registerOre("plateBasic", new ItemStack(NCItems.parts, 1, 0));
		OreDictionary.registerOre("plateIron", new ItemStack(NCItems.parts, 1, 1));
		OreDictionary.registerOre("plateReinforced", new ItemStack(NCItems.parts, 1, 3));
		OreDictionary.registerOre("universalReactant", new ItemStack(NCItems.parts, 1, 4));
		OreDictionary.registerOre("plateTin", new ItemStack(NCItems.parts, 1, 6));
		OreDictionary.registerOre("plateDU", new ItemStack(NCItems.parts, 1, 8));
		OreDictionary.registerOre("plateAdvanced", new ItemStack(NCItems.parts, 1, 9));
		OreDictionary.registerOre("plateLead", new ItemStack(NCItems.parts, 1, 14));
		// Copper wiring is the 1.7.10 equivalent of the upstream copper solenoid.
		OreDictionary.registerOre("solenoidCopper", new ItemStack(NCItems.parts, 1, 12));
		
		// Fission Fuel Materials Ore Dictionary
		OreDictionary.registerOre("U238", new ItemStack(NCItems.material, 1, 24));
		OreDictionary.registerOre("U238Base", new ItemStack(NCItems.material, 1, 24));
		OreDictionary.registerOre("U238", new ItemStack(NCItems.material, 1, 55));
		OreDictionary.registerOre("U238Oxide", new ItemStack(NCItems.material, 1, 55));
		OreDictionary.registerOre("tinyU238", new ItemStack(NCItems.material, 1, 25));
		OreDictionary.registerOre("tinyU238Base", new ItemStack(NCItems.material, 1, 25));
		OreDictionary.registerOre("tinyU238", new ItemStack(NCItems.material, 1, 56));
		OreDictionary.registerOre("tinyU238Oxide", new ItemStack(NCItems.material, 1, 56));
		
		OreDictionary.registerOre("U235", new ItemStack(NCItems.material, 1, 26));
		OreDictionary.registerOre("U235Base", new ItemStack(NCItems.material, 1, 26));
		OreDictionary.registerOre("U235", new ItemStack(NCItems.material, 1, 57));
		OreDictionary.registerOre("U235Oxide", new ItemStack(NCItems.material, 1, 57));
		OreDictionary.registerOre("tinyU235", new ItemStack(NCItems.material, 1, 27));
		OreDictionary.registerOre("tinyU235Base", new ItemStack(NCItems.material, 1, 27));
		OreDictionary.registerOre("tinyU235", new ItemStack(NCItems.material, 1, 58));
		OreDictionary.registerOre("tinyU235Oxide", new ItemStack(NCItems.material, 1, 58));
		
		OreDictionary.registerOre("U233", new ItemStack(NCItems.material, 1, 28));
		OreDictionary.registerOre("U233Base", new ItemStack(NCItems.material, 1, 28));
		OreDictionary.registerOre("U233", new ItemStack(NCItems.material, 1, 59));
		OreDictionary.registerOre("U233Oxide", new ItemStack(NCItems.material, 1, 59));
		OreDictionary.registerOre("tinyU233", new ItemStack(NCItems.material, 1, 29));
		OreDictionary.registerOre("tinyU233Base", new ItemStack(NCItems.material, 1, 29));
		OreDictionary.registerOre("tinyU233", new ItemStack(NCItems.material, 1, 60));
		OreDictionary.registerOre("tinyU233Oxide", new ItemStack(NCItems.material, 1, 60));
		
		OreDictionary.registerOre("Pu238", new ItemStack(NCItems.material, 1, 30));
		OreDictionary.registerOre("Pu238Base", new ItemStack(NCItems.material, 1, 30));
		OreDictionary.registerOre("Pu238", new ItemStack(NCItems.material, 1, 61));
		OreDictionary.registerOre("Pu238Oxide", new ItemStack(NCItems.material, 1, 61));
		OreDictionary.registerOre("tinyPu238", new ItemStack(NCItems.material, 1, 31));
		OreDictionary.registerOre("tinyPu238Base", new ItemStack(NCItems.material, 1, 31));
		OreDictionary.registerOre("tinyPu238", new ItemStack(NCItems.material, 1, 62));
		OreDictionary.registerOre("tinyPu238Oxide", new ItemStack(NCItems.material, 1, 62));
		
		OreDictionary.registerOre("Pu239", new ItemStack(NCItems.material, 1, 32));
		OreDictionary.registerOre("Pu239Base", new ItemStack(NCItems.material, 1, 32));
		OreDictionary.registerOre("Pu239", new ItemStack(NCItems.material, 1, 63));
		OreDictionary.registerOre("Pu239Oxide", new ItemStack(NCItems.material, 1, 63));
		OreDictionary.registerOre("tinyPu239", new ItemStack(NCItems.material, 1, 33));
		OreDictionary.registerOre("tinyPu239Base", new ItemStack(NCItems.material, 1, 33));
		OreDictionary.registerOre("tinyPu239", new ItemStack(NCItems.material, 1, 64));
		OreDictionary.registerOre("tinyPu239Oxide", new ItemStack(NCItems.material, 1, 64));
		
		OreDictionary.registerOre("Pu242", new ItemStack(NCItems.material, 1, 34));
		OreDictionary.registerOre("Pu242Base", new ItemStack(NCItems.material, 1, 34));
		OreDictionary.registerOre("Pu242", new ItemStack(NCItems.material, 1, 65));
		OreDictionary.registerOre("Pu242Oxide", new ItemStack(NCItems.material, 1, 65));
		OreDictionary.registerOre("tinyPu242", new ItemStack(NCItems.material, 1, 35));
		OreDictionary.registerOre("tinyPu242Base", new ItemStack(NCItems.material, 1, 35));
		OreDictionary.registerOre("tinyPu242", new ItemStack(NCItems.material, 1, 66));
		OreDictionary.registerOre("tinyPu242Oxide", new ItemStack(NCItems.material, 1, 66));
		
		OreDictionary.registerOre("Pu241", new ItemStack(NCItems.material, 1, 36));
		OreDictionary.registerOre("Pu241Base", new ItemStack(NCItems.material, 1, 36));
		OreDictionary.registerOre("Pu241", new ItemStack(NCItems.material, 1, 67));
		OreDictionary.registerOre("Pu241Oxide", new ItemStack(NCItems.material, 1, 67));
		OreDictionary.registerOre("tinyPu241", new ItemStack(NCItems.material, 1, 37));
		OreDictionary.registerOre("tinyPu241Base", new ItemStack(NCItems.material, 1, 37));
		OreDictionary.registerOre("tinyPu241", new ItemStack(NCItems.material, 1, 68));
		OreDictionary.registerOre("tinyPu241Oxide", new ItemStack(NCItems.material, 1, 68));
		
		OreDictionary.registerOre("Th232", new ItemStack(NCItems.material, 1, 38));
		OreDictionary.registerOre("Th232Base", new ItemStack(NCItems.material, 1, 38));
		OreDictionary.registerOre("Th232", new ItemStack(NCItems.material, 1, 82));
		OreDictionary.registerOre("Th232Oxide", new ItemStack(NCItems.material, 1, 82));
		OreDictionary.registerOre("tinyTh232", new ItemStack(NCItems.material, 1, 39));
		OreDictionary.registerOre("tinyTh232Base", new ItemStack(NCItems.material, 1, 39));
		OreDictionary.registerOre("tinyTh232", new ItemStack(NCItems.material, 1, 83));
		OreDictionary.registerOre("tinyTh232Oxide", new ItemStack(NCItems.material, 1, 83));
		
		OreDictionary.registerOre("Th230", new ItemStack(NCItems.material, 1, 40));
		OreDictionary.registerOre("Th230Base", new ItemStack(NCItems.material, 1, 40));
		OreDictionary.registerOre("Th230", new ItemStack(NCItems.material, 1, 84));
		OreDictionary.registerOre("Th230Oxide", new ItemStack(NCItems.material, 1, 84));
		OreDictionary.registerOre("tinyTh230", new ItemStack(NCItems.material, 1, 41));
		OreDictionary.registerOre("tinyTh230Base", new ItemStack(NCItems.material, 1, 41));
		OreDictionary.registerOre("tinyTh230", new ItemStack(NCItems.material, 1, 85));
		OreDictionary.registerOre("tinyTh230Oxide", new ItemStack(NCItems.material, 1, 85));
		
		OreDictionary.registerOre("Np236", new ItemStack(NCItems.material, 1, 86));
		OreDictionary.registerOre("Np236Base", new ItemStack(NCItems.material, 1, 86));
		OreDictionary.registerOre("Np236", new ItemStack(NCItems.material, 1, 104));
		OreDictionary.registerOre("Np236Oxide", new ItemStack(NCItems.material, 1, 104));
		OreDictionary.registerOre("tinyNp236", new ItemStack(NCItems.material, 1, 87));
		OreDictionary.registerOre("tinyNp236Base", new ItemStack(NCItems.material, 1, 87));
		OreDictionary.registerOre("tinyNp236", new ItemStack(NCItems.material, 1, 105));
		OreDictionary.registerOre("tinyNp236Oxide", new ItemStack(NCItems.material, 1, 105));
		
		OreDictionary.registerOre("Np237", new ItemStack(NCItems.material, 1, 88));
		OreDictionary.registerOre("Np237Base", new ItemStack(NCItems.material, 1, 88));
		OreDictionary.registerOre("Np237", new ItemStack(NCItems.material, 1, 106));
		OreDictionary.registerOre("Np237Oxide", new ItemStack(NCItems.material, 1, 106));
		OreDictionary.registerOre("tinyNp237", new ItemStack(NCItems.material, 1, 89));
		OreDictionary.registerOre("tinyNp237Base", new ItemStack(NCItems.material, 1, 89));
		OreDictionary.registerOre("tinyNp237", new ItemStack(NCItems.material, 1, 107));
		OreDictionary.registerOre("tinyNp237Oxide", new ItemStack(NCItems.material, 1, 107));
		
		OreDictionary.registerOre("Am241", new ItemStack(NCItems.material, 1, 90));
		OreDictionary.registerOre("Am241Base", new ItemStack(NCItems.material, 1, 90));
		OreDictionary.registerOre("Am241", new ItemStack(NCItems.material, 1, 108));
		OreDictionary.registerOre("Am241Oxide", new ItemStack(NCItems.material, 1, 108));
		OreDictionary.registerOre("tinyAm241", new ItemStack(NCItems.material, 1, 91));
		OreDictionary.registerOre("tinyAm241Base", new ItemStack(NCItems.material, 1, 91));
		OreDictionary.registerOre("tinyAm241", new ItemStack(NCItems.material, 1, 109));
		OreDictionary.registerOre("tinyAm241Oxide", new ItemStack(NCItems.material, 1, 109));
		
		OreDictionary.registerOre("Am242", new ItemStack(NCItems.material, 1, 92));
		OreDictionary.registerOre("Am242Base", new ItemStack(NCItems.material, 1, 92));
		OreDictionary.registerOre("Am242", new ItemStack(NCItems.material, 1, 110));
		OreDictionary.registerOre("Am242Oxide", new ItemStack(NCItems.material, 1, 110));
		OreDictionary.registerOre("tinyAm242", new ItemStack(NCItems.material, 1, 93));
		OreDictionary.registerOre("tinyAm242Base", new ItemStack(NCItems.material, 1, 93));
		OreDictionary.registerOre("tinyAm242", new ItemStack(NCItems.material, 1, 111));
		OreDictionary.registerOre("tinyAm242Oxide", new ItemStack(NCItems.material, 1, 111));
		
		OreDictionary.registerOre("Am243", new ItemStack(NCItems.material, 1, 94));
		OreDictionary.registerOre("Am243Base", new ItemStack(NCItems.material, 1, 94));
		OreDictionary.registerOre("Am243", new ItemStack(NCItems.material, 1, 112));
		OreDictionary.registerOre("Am243Oxide", new ItemStack(NCItems.material, 1, 112));
		OreDictionary.registerOre("tinyAm243", new ItemStack(NCItems.material, 1, 95));
		OreDictionary.registerOre("tinyAm243Base", new ItemStack(NCItems.material, 1, 95));
		OreDictionary.registerOre("tinyAm243", new ItemStack(NCItems.material, 1, 113));
		OreDictionary.registerOre("tinyAm243Oxide", new ItemStack(NCItems.material, 1, 113));
		
		OreDictionary.registerOre("Cm243", new ItemStack(NCItems.material, 1, 96));
		OreDictionary.registerOre("Cm243Base", new ItemStack(NCItems.material, 1, 96));
		OreDictionary.registerOre("Cm243", new ItemStack(NCItems.material, 1, 114));
		OreDictionary.registerOre("Cm243Oxide", new ItemStack(NCItems.material, 1, 114));
		OreDictionary.registerOre("tinyCm243", new ItemStack(NCItems.material, 1, 97));
		OreDictionary.registerOre("tinyCm243Base", new ItemStack(NCItems.material, 1, 97));
		OreDictionary.registerOre("tinyCm243", new ItemStack(NCItems.material, 1, 115));
		OreDictionary.registerOre("tinyCm243Oxide", new ItemStack(NCItems.material, 1, 115));
		
		OreDictionary.registerOre("Cm245", new ItemStack(NCItems.material, 1, 98));
		OreDictionary.registerOre("Cm245Base", new ItemStack(NCItems.material, 1, 98));
		OreDictionary.registerOre("Cm245", new ItemStack(NCItems.material, 1, 116));
		OreDictionary.registerOre("Cm245Oxide", new ItemStack(NCItems.material, 1, 116));
		OreDictionary.registerOre("tinyCm245", new ItemStack(NCItems.material, 1, 99));
		OreDictionary.registerOre("tinyCm245Base", new ItemStack(NCItems.material, 1, 99));
		OreDictionary.registerOre("tinyCm245", new ItemStack(NCItems.material, 1, 117));
		OreDictionary.registerOre("tinyCm245Oxide", new ItemStack(NCItems.material, 1, 117));
		
		OreDictionary.registerOre("Cm246", new ItemStack(NCItems.material, 1, 100));
		OreDictionary.registerOre("Cm246Base", new ItemStack(NCItems.material, 1, 100));
		OreDictionary.registerOre("Cm246", new ItemStack(NCItems.material, 1, 118));
		OreDictionary.registerOre("Cm246Oxide", new ItemStack(NCItems.material, 1, 118));
		OreDictionary.registerOre("tinyCm246", new ItemStack(NCItems.material, 1, 101));
		OreDictionary.registerOre("tinyCm246Base", new ItemStack(NCItems.material, 1, 101));
		OreDictionary.registerOre("tinyCm246", new ItemStack(NCItems.material, 1, 119));
		OreDictionary.registerOre("tinyCm246Oxide", new ItemStack(NCItems.material, 1, 119));
		
		OreDictionary.registerOre("Cm247", new ItemStack(NCItems.material, 1, 102));
		OreDictionary.registerOre("Cm247Base", new ItemStack(NCItems.material, 1, 102));
		OreDictionary.registerOre("Cm247", new ItemStack(NCItems.material, 1, 120));
		OreDictionary.registerOre("Cm247Oxide", new ItemStack(NCItems.material, 1, 120));
		OreDictionary.registerOre("tinyCm247", new ItemStack(NCItems.material, 1, 103));
		OreDictionary.registerOre("tinyCm247Base", new ItemStack(NCItems.material, 1, 103));
		OreDictionary.registerOre("tinyCm247", new ItemStack(NCItems.material, 1, 121));
		OreDictionary.registerOre("tinyCm247Oxide", new ItemStack(NCItems.material, 1, 121));
		
		// Cf-250 base and compound Ore Dictionary entries are registered once in NCRegistry.
		OreDictionary.registerOre("tinyCf250", new ItemStack(NCItems.material, 1, 123));
		OreDictionary.registerOre("tinyCf250Base", new ItemStack(NCItems.material, 1, 123));
		OreDictionary.registerOre("tinyCf250", new ItemStack(NCItems.material, 1, 125));
		OreDictionary.registerOre("tinyCf250Oxide", new ItemStack(NCItems.material, 1, 125));
		// Bk/Cf isotope Ores are registered in NCRegistry before vanilla recipe
		// construction; machine recipes are initialized later in init().
		
		// Lithium and Boron Isotopes
		OreDictionary.registerOre("Li6", new ItemStack(NCItems.material, 1, 46));
		OreDictionary.registerOre("tinyLi6", new ItemStack(NCItems.material, 1, 69));
		OreDictionary.registerOre("Li7", new ItemStack(NCItems.material, 1, 47));
		OreDictionary.registerOre("B10", new ItemStack(NCItems.material, 1, 48));
		OreDictionary.registerOre("tinyB10", new ItemStack(NCItems.material, 1, 70));
		OreDictionary.registerOre("B11", new ItemStack(NCItems.material, 1, 49));
		
		// Fission Fuels Ore Dictionary
		OreDictionary.registerOre("LEU235", new ItemStack(NCItems.fuel, 1, 0));
		OreDictionary.registerOre("LEU235Oxide", new ItemStack(NCItems.fuel, 1, 51));
		OreDictionary.registerOre("LEU235Cell", new ItemStack(NCItems.fuel, 1, 11));
		OreDictionary.registerOre("LEU235CellOxide", new ItemStack(NCItems.fuel, 1, 59));
		OreDictionary.registerOre("dLEU235Cell", new ItemStack(NCItems.fuel, 1, 22));
		OreDictionary.registerOre("dLEU235CellOxide", new ItemStack(NCItems.fuel, 1, 67));
		
		OreDictionary.registerOre("HEU235", new ItemStack(NCItems.fuel, 1, 1));
		OreDictionary.registerOre("HEU235Oxide", new ItemStack(NCItems.fuel, 1, 52));
		OreDictionary.registerOre("HEU235Cell", new ItemStack(NCItems.fuel, 1, 12));
		OreDictionary.registerOre("HEU235CellOxide", new ItemStack(NCItems.fuel, 1, 60));
		OreDictionary.registerOre("dHEU235Cell", new ItemStack(NCItems.fuel, 1, 23));
		OreDictionary.registerOre("dHEU235CellOxide", new ItemStack(NCItems.fuel, 1, 68));
		
		OreDictionary.registerOre("LEP239", new ItemStack(NCItems.fuel, 1, 2));
		OreDictionary.registerOre("LEP239Oxide", new ItemStack(NCItems.fuel, 1, 53));
		OreDictionary.registerOre("LEP239Cell", new ItemStack(NCItems.fuel, 1, 13));
		OreDictionary.registerOre("LEP239CellOxide", new ItemStack(NCItems.fuel, 1, 61));
		OreDictionary.registerOre("dLEP239Cell", new ItemStack(NCItems.fuel, 1, 24));
		OreDictionary.registerOre("dLEP239CellOxide", new ItemStack(NCItems.fuel, 1, 69));
		
		OreDictionary.registerOre("HEP239", new ItemStack(NCItems.fuel, 1, 3));
		OreDictionary.registerOre("HEP239Oxide", new ItemStack(NCItems.fuel, 1, 54));
		OreDictionary.registerOre("HEP239Cell", new ItemStack(NCItems.fuel, 1, 14));
		OreDictionary.registerOre("HEP239CellOxide", new ItemStack(NCItems.fuel, 1, 62));
		OreDictionary.registerOre("dHEP239Cell", new ItemStack(NCItems.fuel, 1, 25));
		OreDictionary.registerOre("dHEP239CellOxide", new ItemStack(NCItems.fuel, 1, 70));
		
		OreDictionary.registerOre("MOX239", new ItemStack(NCItems.fuel, 1, 4));
		OreDictionary.registerOre("MOX239Cell", new ItemStack(NCItems.fuel, 1, 15));
		OreDictionary.registerOre("dMOX239Cell", new ItemStack(NCItems.fuel, 1, 26));
		
		OreDictionary.registerOre("TBU", new ItemStack(NCItems.fuel, 1, 5));
		OreDictionary.registerOre("TBUOxide", new ItemStack(NCItems.fuel, 1, 76));
		OreDictionary.registerOre("TBUCell", new ItemStack(NCItems.fuel, 1, 16));
		OreDictionary.registerOre("TBUCellOxide", new ItemStack(NCItems.fuel, 1, 77));
		OreDictionary.registerOre("dTBUCell", new ItemStack(NCItems.fuel, 1, 27));
		OreDictionary.registerOre("dTBUCellOxide", new ItemStack(NCItems.fuel, 1, 78));
		
		OreDictionary.registerOre("LEU233", new ItemStack(NCItems.fuel, 1, 6));
		OreDictionary.registerOre("LEU233Oxide", new ItemStack(NCItems.fuel, 1, 55));
		OreDictionary.registerOre("LEU233Cell", new ItemStack(NCItems.fuel, 1, 17));
		OreDictionary.registerOre("LEU233CellOxide", new ItemStack(NCItems.fuel, 1, 63));
		OreDictionary.registerOre("dLEU233Cell", new ItemStack(NCItems.fuel, 1, 28));
		OreDictionary.registerOre("dLEU233CellOxide", new ItemStack(NCItems.fuel, 1, 71));
		
		OreDictionary.registerOre("HEU233", new ItemStack(NCItems.fuel, 1, 7));
		OreDictionary.registerOre("HEU233Oxide", new ItemStack(NCItems.fuel, 1, 56));
		OreDictionary.registerOre("HEU233Cell", new ItemStack(NCItems.fuel, 1, 18));
		OreDictionary.registerOre("HEU233CellOxide", new ItemStack(NCItems.fuel, 1, 64));
		OreDictionary.registerOre("dHEU233Cell", new ItemStack(NCItems.fuel, 1, 29));
		OreDictionary.registerOre("dHEU233CellOxide", new ItemStack(NCItems.fuel, 1, 72));
		
		OreDictionary.registerOre("LEP241", new ItemStack(NCItems.fuel, 1, 8));
		OreDictionary.registerOre("LEP241Oxide", new ItemStack(NCItems.fuel, 1, 57));
		OreDictionary.registerOre("LEP241Cell", new ItemStack(NCItems.fuel, 1, 19));
		OreDictionary.registerOre("LEP241CellOxide", new ItemStack(NCItems.fuel, 1, 65));
		OreDictionary.registerOre("dLEP241Cell", new ItemStack(NCItems.fuel, 1, 30));
		OreDictionary.registerOre("dLEP241CellOxide", new ItemStack(NCItems.fuel, 1, 73));
		
		OreDictionary.registerOre("HEP241", new ItemStack(NCItems.fuel, 1, 9));
		OreDictionary.registerOre("HEP241Oxide", new ItemStack(NCItems.fuel, 1, 58));
		OreDictionary.registerOre("HEP241Cell", new ItemStack(NCItems.fuel, 1, 20));
		OreDictionary.registerOre("HEP241CellOxide", new ItemStack(NCItems.fuel, 1, 66));
		OreDictionary.registerOre("dHEP241Cell", new ItemStack(NCItems.fuel, 1, 31));
		OreDictionary.registerOre("dHEP241CellOxide", new ItemStack(NCItems.fuel, 1, 74));
		
		OreDictionary.registerOre("MOX241", new ItemStack(NCItems.fuel, 1, 10));
		OreDictionary.registerOre("MOX241Cell", new ItemStack(NCItems.fuel, 1, 21));
		OreDictionary.registerOre("dMOX241Cell", new ItemStack(NCItems.fuel, 1, 32));
		
		OreDictionary.registerOre("LEN236", new ItemStack(NCItems.fuel, 1, 79));
		OreDictionary.registerOre("LEN236Oxide", new ItemStack(NCItems.fuel, 1, 89));
		OreDictionary.registerOre("LEN236Cell", new ItemStack(NCItems.fuel, 1, 99));
		OreDictionary.registerOre("LEN236CellOxide", new ItemStack(NCItems.fuel, 1, 109));
		OreDictionary.registerOre("dLEN236Cell", new ItemStack(NCItems.fuel, 1, 119));
		OreDictionary.registerOre("dLEN236CellOxide", new ItemStack(NCItems.fuel, 1, 129));
		
		OreDictionary.registerOre("HEN236", new ItemStack(NCItems.fuel, 1, 80));
		OreDictionary.registerOre("HEN236Oxide", new ItemStack(NCItems.fuel, 1, 90));
		OreDictionary.registerOre("HEN236Cell", new ItemStack(NCItems.fuel, 1, 100));
		OreDictionary.registerOre("HEN236CellOxide", new ItemStack(NCItems.fuel, 1, 110));
		OreDictionary.registerOre("dHEN236Cell", new ItemStack(NCItems.fuel, 1, 120));
		OreDictionary.registerOre("dHEN236CellOxide", new ItemStack(NCItems.fuel, 1, 130));
		
		OreDictionary.registerOre("LEA242", new ItemStack(NCItems.fuel, 1, 81));
		OreDictionary.registerOre("LEA242Oxide", new ItemStack(NCItems.fuel, 1, 91));
		OreDictionary.registerOre("LEA242Cell", new ItemStack(NCItems.fuel, 1, 101));
		OreDictionary.registerOre("LEA242CellOxide", new ItemStack(NCItems.fuel, 1, 111));
		OreDictionary.registerOre("dLEA242Cell", new ItemStack(NCItems.fuel, 1, 121));
		OreDictionary.registerOre("dLEA242CellOxide", new ItemStack(NCItems.fuel, 1, 131));
		
		OreDictionary.registerOre("HEA242", new ItemStack(NCItems.fuel, 1, 82));
		OreDictionary.registerOre("HEA242Oxide", new ItemStack(NCItems.fuel, 1, 92));
		OreDictionary.registerOre("HEA242Cell", new ItemStack(NCItems.fuel, 1, 102));
		OreDictionary.registerOre("HEA242CellOxide", new ItemStack(NCItems.fuel, 1, 112));
		OreDictionary.registerOre("dHEA242Cell", new ItemStack(NCItems.fuel, 1, 122));
		OreDictionary.registerOre("dHEA242CellOxide", new ItemStack(NCItems.fuel, 1, 132));
		
		OreDictionary.registerOre("LEC243", new ItemStack(NCItems.fuel, 1, 83));
		OreDictionary.registerOre("LEC243Oxide", new ItemStack(NCItems.fuel, 1, 93));
		OreDictionary.registerOre("LEC243Cell", new ItemStack(NCItems.fuel, 1, 103));
		OreDictionary.registerOre("LEC243CellOxide", new ItemStack(NCItems.fuel, 1, 113));
		OreDictionary.registerOre("dLEC243Cell", new ItemStack(NCItems.fuel, 1, 123));
		OreDictionary.registerOre("dLEC243CellOxide", new ItemStack(NCItems.fuel, 1, 133));
		
		OreDictionary.registerOre("HEC243", new ItemStack(NCItems.fuel, 1, 84));
		OreDictionary.registerOre("HEC243Oxide", new ItemStack(NCItems.fuel, 1, 94));
		OreDictionary.registerOre("HEC243Cell", new ItemStack(NCItems.fuel, 1, 104));
		OreDictionary.registerOre("HEC243CellOxide", new ItemStack(NCItems.fuel, 1, 114));
		OreDictionary.registerOre("dHEC243Cell", new ItemStack(NCItems.fuel, 1, 124));
		OreDictionary.registerOre("dHEC243CellOxide", new ItemStack(NCItems.fuel, 1, 134));
		
		OreDictionary.registerOre("LEC245", new ItemStack(NCItems.fuel, 1, 85));
		OreDictionary.registerOre("LEC245Oxide", new ItemStack(NCItems.fuel, 1, 95));
		OreDictionary.registerOre("LEC245Cell", new ItemStack(NCItems.fuel, 1, 105));
		OreDictionary.registerOre("LEC245CellOxide", new ItemStack(NCItems.fuel, 1, 115));
		OreDictionary.registerOre("dLEC245Cell", new ItemStack(NCItems.fuel, 1, 125));
		OreDictionary.registerOre("dLEC245CellOxide", new ItemStack(NCItems.fuel, 1, 135));
		
		OreDictionary.registerOre("HEC245", new ItemStack(NCItems.fuel, 1, 86));
		OreDictionary.registerOre("HEC245Oxide", new ItemStack(NCItems.fuel, 1, 96));
		OreDictionary.registerOre("HEC245Cell", new ItemStack(NCItems.fuel, 1, 106));
		OreDictionary.registerOre("HEC245CellOxide", new ItemStack(NCItems.fuel, 1, 116));
		OreDictionary.registerOre("dHEC245Cell", new ItemStack(NCItems.fuel, 1, 126));
		OreDictionary.registerOre("dHEC245CellOxide", new ItemStack(NCItems.fuel, 1, 136));
		
		OreDictionary.registerOre("LEC247", new ItemStack(NCItems.fuel, 1, 87));
		OreDictionary.registerOre("LEC247Oxide", new ItemStack(NCItems.fuel, 1, 97));
		OreDictionary.registerOre("LEC247Cell", new ItemStack(NCItems.fuel, 1, 107));
		OreDictionary.registerOre("LEC247CellOxide", new ItemStack(NCItems.fuel, 1, 117));
		OreDictionary.registerOre("dLEC247Cell", new ItemStack(NCItems.fuel, 1, 127));
		OreDictionary.registerOre("dLEC247CellOxide", new ItemStack(NCItems.fuel, 1, 137));
		
		OreDictionary.registerOre("HEC247", new ItemStack(NCItems.fuel, 1, 88));
		OreDictionary.registerOre("HEC247Oxide", new ItemStack(NCItems.fuel, 1, 98));
		OreDictionary.registerOre("HEC247Cell", new ItemStack(NCItems.fuel, 1, 108));
		OreDictionary.registerOre("HEC247CellOxide", new ItemStack(NCItems.fuel, 1, 118));
		OreDictionary.registerOre("dHEC247Cell", new ItemStack(NCItems.fuel, 1, 128));
		OreDictionary.registerOre("dHEC247CellOxide", new ItemStack(NCItems.fuel, 1, 138));

		// Added Bk/Cf fuel Ore Dictionary forms were registered before vanilla
		// recipes in NCRegistry.register().
		
		// Vanilla Ore Dictionary
		OreDictionary.registerOre("gemCoal", new ItemStack(Items.coal, 1));
		OreDictionary.registerOre("oreObsidian", new ItemStack(Blocks.obsidian, 1));
		
		// Filled Fluid Cell Dictionary
		OreDictionary.registerOre("filledNCGasCell", new ItemStack(NCItems.fuel, 1, 34));
		OreDictionary.registerOre("filledNCGasCell", new ItemStack(NCItems.fuel, 1, 35));
		OreDictionary.registerOre("filledNCGasCell", new ItemStack(NCItems.fuel, 1, 36));
		OreDictionary.registerOre("filledNCGasCell", new ItemStack(NCItems.fuel, 1, 37));
		OreDictionary.registerOre("filledNCGasCell", new ItemStack(NCItems.fuel, 1, 38));
		OreDictionary.registerOre("filledNCGasCell", new ItemStack(NCItems.fuel, 1, 39));
		OreDictionary.registerOre("filledNCGasCell", new ItemStack(NCItems.fuel, 1, 40));
		
		// Record Ore Dictionary
		OreDictionary.registerOre("record", new ItemStack(NCItems.recordPractice, 1));
		OreDictionary.registerOre("record", new ItemStack(NCItems.recordArea51, 1));
		OreDictionary.registerOre("record", new ItemStack(NCItems.recordNeighborhood, 1));

		// Сплавы теплообменника: регистрируются до initAll(), иначе рецепты плавильной печи
		// и корпуса их не видят (наборы рецептов строятся в preInit)
		OreDictionary.registerOre("ingotThermoconducting", new ItemStack(NCItems.alloy, 1, 0));
		OreDictionary.registerOre("ingotSiliconCarbide", new ItemStack(NCItems.alloy, 1, 1));
		OreDictionary.registerOre("ingotSiCSiCCMC", new ItemStack(NCItems.alloy, 1, 2));

		// Наборы рецептов машин строятся здесь, а не в preInit: к этому моменту
		// OreDictionary уже знает свои слитки, пластины и пыль, поэтому рецепты
		// на собственные материалы не пропускаются как «нет руды».
		nc.crafting.NCRecipeHelper.initAll();
		// Mekanism accepts direct ItemStack IMC recipes; queue Nexus ore variants
		// after NC's blocks and machine recipe sets are available.
		nc.compat.HaswellNexusCompat.sendMekanismRecipes();
		
		// Seeds
		MinecraftForge.addGrassSeed(extraDrops ? new ItemStack(Items.pumpkin_seeds) : new ItemStack(Items.wheat_seeds), 1);
			
		// Radiation: данные игрока и ежесекундный расчёт дозы
		if (radiationEnabled) {
			MinecraftForge.EVENT_BUS.register(new nc.radiation.RadiationPlayerData.Handler());
			// Пороги эффектов разбираем после чтения конфига и до первого тика.
			nc.radiation.RadPotionEffects.init(radiationEffects, 200);
			// Фоновые источники: измерение и биом. Таблицы пустые, если в
			// конфиге ничего не задано, — тогда фон считается как раньше.
			nc.radiation.RadWorlds.init(radiationWorlds, radiationWorldLimits);
			nc.radiation.RadBiomes.init(radiationBiomes, radiationBiomeLimits, radiationBiomeDimsBlacklist);
			// Пустошь по умолчанию «фонит»: значения ставятся, только если
			// в конфиге для неё ничего не задано.
			nc.world.NCWorlds.applyRadiationDefaults();
			nc.radiation.RadStructures.init(radiationStructures);
			nc.radiation.RadArmor.init(radiationShieldingItemBlacklist, radiationShieldingCustomStacks);
			nc.radiation.RadArmor.DEFAULT_RECIPES = radiationShieldingDefaultRecipes;
			if (radiationShieldingLevel != null && radiationShieldingLevel.length == 3) {
				nc.radiation.RadArmor.SHIELDING_LEVEL = radiationShieldingLevel;
			}
			FMLCommonHandler.instance().bus().register(new nc.radiation.RadiationHandler());
		}
		
		// Extra Block Drops
		MinecraftForge.EVENT_BUS.register(new BlockDropHandler());
		
		// Extra Mob Drops
		MinecraftForge.EVENT_BUS.register(new EntityDropHandler());
		
		// Anvil Recipes
		MinecraftForge.EVENT_BUS.register(new AnvilRepairHandler());
		
		// Achievements
		achievements = new Achievements("NuclearCraft");
		FMLCommonHandler.instance().bus().register(achievements);
		
		nuclearFurnaceAchievement = a("nuclearFurnace", 4, -2, NCBlocks.nuclearFurnaceIdle, null);
		dominosAchievement = a("dominos", -4, -2, NCItems.dominoes, null);
		fishAndRicecakeAchievement = a("fishAndRicecake", -6, -2, NCItems.fishAndRicecake, null);
		if (workspace) heavyDutyWorkspaceAchievement = a("heavyDutyWorkspace", 0, 0, NCBlocks.nuclearWorkspace, null);
		nukeAchievement = a("nuke", -2, -2, NCBlocks.nukeE, workspace ? heavyDutyWorkspaceAchievement : null);
		toolAchievement = a("tool", 2, -2, NCItems.dUPaxel, workspace ? heavyDutyWorkspaceAchievement : null);
		reactionGeneratorAchievement = a("reactionGenerator", -2, 0, NCBlocks.reactionGeneratorIdle, workspace ? heavyDutyWorkspaceAchievement : null);
		factoryAchievement = a("factory", 0, 2, NCBlocks.factoryIdle, workspace ? heavyDutyWorkspaceAchievement : null);
		fissionControllerAchievement = a("fissionController", 2, 2, NCBlocks.fissionReactorGraphiteIdle, factoryAchievement);
		RTGAchievement = a("RTG", 2, 0, NCBlocks.RTG, fissionControllerAchievement);
		fusionReactorAchievement = a("fusionReactor", 4, 2, NCBlocks.fusionReactor, fissionControllerAchievement);
		separatorAchievement = a("separator", -2, 2, NCBlocks.separatorIdle, factoryAchievement);
		oxidiserAchievement = a("oxidiser", -4, 4, NCBlocks.oxidiserIdle, separatorAchievement);
		pistolAchievement = a("pistol", -4, 2, NCItems.pistol, separatorAchievement);
		solarAchievement = a("solar", 2, 4, NCBlocks.solarPanel, factoryAchievement);
		synchrotronAchievement = a("synchrotron", 4, 6, NCBlocks.synchrotronIdle, factoryAchievement);
		antimatterBombAchievement = a("antimatterBomb", 4, 8, NCBlocks.antimatterBombE, synchrotronAchievement);
		portableEnderChestAchievement = a("portableEnderChest", 6, -2, NCItems.portableEnderChest, null);
	}
	
	public Achievement a(String name, int x, int y, Block req, Achievement pre) {
		return achievements.registerAchievement(new Achievement("achievement." + name, name, x, y, req, pre));
	}
	
	public Achievement a(String name, int x, int y, Item req, Achievement pre) {
		return achievements.registerAchievement(new Achievement("achievement." + name, name, x, y, req, pre));
	}
	
	public Achievement a(String name, int x, int y, ItemStack req, Achievement pre) {
		return achievements.registerAchievement(new Achievement("achievement." + name, name, x, y, req, pre));
	}
	
	/** Команды радиации регистрируются на старте сервера, не клиента. */
	@EventHandler
	public void serverStarting(FMLServerStartingEvent event) {
		if (radiationEnabled) nc.command.CommandNC.register(event);
	}

	/** Запускаем сетевую проверку только после полной готовности сервера. */
	@EventHandler
	public void serverStarted(FMLServerStartedEvent event) {
		nc.update.UpdateChecker.start(updateCheckEnabled);
	}
	
	@EventHandler
	public void postInit(FMLPostInitializationEvent event) {
		// All mod items, Ore Dictionary entries, and TConstruct fluids are now
		// registered; add optional Smeltery recipes only after those prerequisites.
		nc.compat.TConstructCompat.init();

		// Mod Recipes
		IC2Hook = new IC2Recipes();
		IC2Hook.hook();
		
		TEHook = new TERecipes();
		TEHook.hook();

		// Ore Dictionary entries and crafting recipes from every mod are now
		// available: catch up late ore processing, then import valid log recipes.
		nc.crafting.machine.ManufactoryRecipes manufactory =
			(nc.crafting.machine.ManufactoryRecipes) nc.crafting.machine.ManufactoryRecipes.instance();
		manufactory.addLateOreDictionaryRecipes();
		manufactory.addModdedLogRecipes();
		
		// Рецепты наборов машин создаются лениво, поэтому итог по пропущенным
		// рецептам подводим здесь: одной строкой INFO вместо WARN на каждый рецепт.
		nc.crafting.NCRecipeHelper.logAllSkipped();

		// Правки рецептов из config/NuclearCraft/recipe_overrides.json —
		// замена CraftTweaker для сборок, где его нет. Файла нет — ничего
		// не происходит.
		nc.crafting.RecipeOverrides.apply(new java.io.File("config/NuclearCraft/recipe_overrides.json"));

		// Регистрируем уведомление при входе и (на клиенте) запуск проверки
		// после подключения; запрос на сервере запускается в FMLServerStartedEvent.
		nc.update.UpdateChecker.registerHandler();
		NCProxy.registerUpdateHandler();
	}

	@EventHandler
	public void loadComplete(FMLLoadCompleteEvent event) {
		// All mods have finished recipe registration, including integrations that
		// add recipes in postInit; Nexus variants are synchronized before NEI use.
		nc.compat.HaswellNexusCompat.init();
	}
}