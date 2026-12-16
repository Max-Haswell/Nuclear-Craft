package nc;

import cpw.mods.fml.common.registry.GameRegistry;
import nc.block.distributor.BlockDistributorPart;
import nc.block.radiation.BlockGeigerBlock;
import nc.block.radiation.BlockScrubber;
import nc.block.decor.BlockDryEarth;
import nc.block.decor.BlockHugeGlowingMushroom;
import nc.block.world.BlockPortalWasteland;
import nc.block.world.BlockWastelandEarth;
import nc.block.machine.BlockSimpleMachine;
import nc.itemblock.machine.ItemBlockSimpleMachine;
import nc.tile.other.TileBuffer;
import nc.tile.other.TileBin;
import nc.tile.other.TileMachineInterface;
import nc.tile.other.TileActiveCooler;
import nc.block.decor.BlockGlowingMushroom;
import nc.block.decor.BlockTritiumLamp;
import nc.block.NCBlocks;
import nc.crafting.NCRecipeHelper;
import nc.crafting.multiblock.PebbleFissionFuelData;
import nc.block.accelerator.BlockSuperElectromagnet;
import nc.block.accelerator.BlockElectromagnetSupercooler;
import nc.itemblock.accelerator.ItemBlockElectromagnetSupercooler;
import nc.tile.accelerator.TileElectromagnetSupercooler;
import nc.block.accelerator.BlockSupercooler;
import nc.block.accelerator.BlockSynchrotron;
import nc.block.basic.BlockBlock;
import nc.block.basic.BlockRareEarthBlock;
import nc.block.basic.BlockSoullessSand;
import nc.block.basic.BlockSoullessSandstone;
import nc.block.basic.BlockFertileIsotope;
import nc.block.basic.BlockDepletedFuel;
import nc.block.reactor.BlockIce;
import nc.block.reactor.BlockHeavyWaterModerator;
import nc.block.reactor.BlockSupercoldIce;
import nc.block.reactor.BlockReactorDoor;
import nc.block.reactor.BlockReactorTrapdoor;
import nc.itemblock.reactor.ItemBlockReactorDoor;
import nc.itemblock.ItemBlockDepletedFuel;
import nc.itemblock.basic.ItemBlockRareEarthBlock;
import nc.block.basic.BlockMachineBlock;
import nc.block.basic.BlockOre;
import nc.block.crafting.BlockNuclearWorkspace;
import nc.block.fluid.BlockDenseSteam;
import nc.block.fluid.BlockHelium;
import nc.block.fluid.BlockNitrogen;
import nc.block.fluid.FluidNitrogen;
import nc.block.fluid.BlockPlasma;
import nc.block.fluid.BlockSteam;
import nc.block.fluid.BlockSuperdenseSteam;
import nc.block.fluid.FluidDenseSteam;
import nc.block.fluid.FluidHelium;
import nc.block.fluid.FluidPlasma;
import nc.block.fluid.BlockFluidGeneric;
import nc.block.fluid.BlockFluidFission;
import nc.block.fluid.BlockFluidCorium;
import nc.block.fluid.BlockSolidifiedCorium;
import nc.block.fluid.FluidLiquid;
import nc.block.fluid.FluidBlockRegistration;
import nc.block.fluid.EnricherFluids;
import nc.block.fluid.ProcessorFluids;
import nc.block.fluid.FluidSteam;
import nc.block.fluid.FluidSuperdenseSteam;
import nc.block.generator.BlockAmRTG;
import nc.block.generator.BlockCfRTG;
import nc.block.generator.BlockDenseSteamDecompressor;
import nc.block.generator.BlockElectromagnet;
import nc.block.generator.BlockFusionElectromagnetTransparent;
import nc.block.generator.BlockFissionReactor;
import nc.block.generator.BlockFissionReactorSteam;
import nc.block.generator.BlockFusionReactor;
import nc.block.generator.BlockFusionReactorBlock;
import nc.block.generator.BlockFusionReactorBlockTop;
import nc.block.generator.BlockFusionReactorSteam;
import nc.block.generator.BlockPassiveGenerator;
import nc.block.generator.BlockFusionReactorSteamBlock;
import nc.block.generator.BlockFusionReactorSteamBlockTop;
import nc.block.generator.BlockRTG;
import nc.block.generator.BlockReactionGenerator;
import nc.block.generator.BlockSolarPanel;
import nc.block.generator.BlockSteamDecompressor;
import nc.block.generator.BlockSteamGenerator;
import nc.block.generator.BlockWRTG;
import nc.block.machine.BlockAssembler;
import nc.block.machine.BlockCollector;
import nc.block.machine.BlockCooler;
import nc.block.machine.BlockCrusher;
import nc.block.machine.BlockElectricCrusher;
import nc.block.machine.BlockElectricFurnace;
import nc.block.machine.BlockElectrolyser;
import nc.block.machine.BlockFactory;
import nc.block.machine.BlockFurnace;
import nc.block.machine.BlockHastener;
import nc.block.machine.BlockAlloyFurnace;
import nc.block.machine.BlockManufactory;
import nc.block.machine.BlockMelter;
import nc.block.machine.BlockRockCrusher;
import nc.block.machine.BlockCrystallizer;
import nc.block.generator.BlockDecayGenerator;
import nc.block.machine.BlockDissolver;
import nc.block.machine.BlockEnricher;
import nc.block.turbine.BlockTurbine;
import nc.block.turbine.BlockTurbineBlade;
import nc.block.multiblock.BlockHeatExchanger;
import nc.block.multiblock.BlockCondenserController;
import nc.block.multiblock.BlockPebbleFissionCooler;
import nc.block.multiblock.BlockHeatExchangerPart;
import nc.block.multiblock.BlockHeatExchangerTube;
import nc.block.accelerator.BlockAcceleratorElectromagnet;
import nc.block.generator.BlockFusionCore;
import nc.block.generator.BlockFusionDummy;
import nc.block.reactor.BlockFissionPort;
import nc.block.multiblock.BlockMultiblockPart;
import nc.block.multiblock.BlockSaltFissionController;
import nc.block.multiblock.BlockSolidFissionCell;
import nc.block.multiblock.BlockSolidFissionController;
import nc.block.multiblock.BlockPebbleFissionController;
import nc.block.multiblock.BlockPebbleFissionChamber;
import nc.block.multiblock.BlockTurbineMulti;
import nc.block.machine.BlockFluidExtractor;
import nc.block.machine.BlockFuelReprocessor;
import nc.block.machine.BlockExtractor;
import nc.block.machine.BlockInfuser;
import nc.block.machine.BlockPressurizer;
import nc.block.machine.BlockHeliumExtractor;
import nc.block.machine.BlockIoniser;
import nc.block.machine.BlockIrradiator;
import nc.block.machine.BlockNuclearFurnace;
import nc.block.machine.BlockOxidiser;
import nc.block.machine.BlockRecycler;
import nc.block.machine.BlockSeparator;
import nc.block.machine.BlockCentrifuge;
import nc.block.machine.BlockChemicalReactor;
import nc.block.machine.BlockIngotFormer;
import nc.block.machine.BlockSaltMixer;
import nc.block.machine.BlockSupercoolerProcessor;
import nc.block.nuke.BlockAntimatterBomb;
import nc.block.nuke.BlockAntimatterBombExploding;
import nc.block.nuke.BlockEMP;
import nc.block.nuke.BlockEMPExploding;
import nc.block.nuke.BlockNuke;
import nc.block.nuke.BlockNukeExploding;
import nc.block.quantum.BlockSimpleQuantum;
import nc.block.quantum.BlockQuantumComputer;
import nc.block.reactor.BlockBlastBlock;
import nc.block.reactor.BlockCellBlock;
import nc.block.reactor.BlockCoolerBlock;
import nc.block.reactor.BlockFusionConnector;
import nc.block.reactor.BlockGraphiteBlock;
import nc.block.reactor.BlockReactorBlock;
import nc.block.reactor.BlockSpeedBlock;
import nc.block.reactor.BlockTubing1;
import nc.block.reactor.BlockTubing2;
import nc.block.storage.BlockLithiumIonBattery;
import nc.block.storage.BlockVoltaicPile;
import nc.item.ItemAntimatter;
import nc.item.ItemBattery;
import nc.item.ItemCompound;
import nc.item.ItemConfigurationBlueprint;
import nc.item.ItemDominos;
import nc.item.ItemEnderChest;
import nc.item.ItemFoodNC;
import nc.item.ItemFuel;
import nc.item.ItemAlloy;
import nc.item.ItemMaterial;
import nc.item.ItemGeigerCounter;
import nc.item.ItemRadiationBadge;
import nc.item.ItemRadShielding;
import nc.item.ItemLithiumIonCell;
import nc.item.ItemRadAway;
import nc.item.ItemRadAwaySlow;
import nc.item.ItemRadX;
import nc.item.ItemNC;
import nc.item.ItemNuclearGrenade;
import nc.item.ItemPart;
import nc.item.ItemPistol;
import nc.item.ItemToughBow;
import nc.item.ItemFissionDust;
import nc.item.ItemUpgrade;
import nc.item.NCAxe;
import nc.item.NCHoe;
import nc.item.NCItems;
import nc.item.ItemMultitool;
import nc.item.NCPaxel;
import nc.item.NCPickaxe;
import nc.item.NCRecord;
import nc.item.NCShovel;
import nc.item.NCSword;
import nc.item.armour.BoronArmour;
import nc.item.armour.BoronNitrideArmour;
import nc.item.armour.HardCarbonArmour;
import nc.item.armour.HazmatArmour;
import nc.item.armour.BronzeArmour;
import nc.item.armour.DUArmour;
import nc.item.armour.ToughArmour;
import nc.itemblock.accelerator.ItemBlockSuperElectromagnet;
import nc.itemblock.accelerator.ItemBlockSupercooler;
import nc.itemblock.accelerator.ItemBlockSynchrotron;
import nc.itemblock.basic.ItemBlockBlock;
import nc.itemblock.basic.ItemBlockFertileIsotope;
import nc.itemblock.basic.ItemBlockOre;
import nc.itemblock.crafting.ItemBlockNuclearWorkspace;
import nc.itemblock.fluid.ItemBucketNC;
import nc.itemblock.generator.ItemBlockAmRTG;
import nc.itemblock.generator.ItemBlockCfRTG;
import nc.itemblock.generator.ItemBlockDenseSteamDecompressor;
import nc.itemblock.generator.ItemBlockElectromagnet;
import nc.itemblock.generator.ItemBlockFissionReactor;
import nc.itemblock.generator.ItemBlockFissionReactorSteam;
import nc.itemblock.generator.ItemBlockFusionReactor;
import nc.itemblock.generator.ItemBlockFusionReactorSteam;
import nc.itemblock.generator.ItemBlockRTG;
import nc.itemblock.generator.ItemBlockReactionGenerator;
import nc.itemblock.generator.ItemBlockSolarPanel;
import nc.itemblock.generator.ItemBlockSteamDecompressor;
import nc.itemblock.generator.ItemBlockSteamGenerator;
import nc.itemblock.generator.ItemBlockWRTG;
import nc.itemblock.machine.ItemBlockAssembler;
import nc.itemblock.machine.ItemBlockCollector;
import nc.itemblock.machine.ItemBlockCooler;
import nc.itemblock.machine.ItemBlockCrusher;
import nc.itemblock.machine.ItemBlockElectricCrusher;
import nc.itemblock.machine.ItemBlockElectricFurnace;
import nc.itemblock.machine.ItemBlockElectrolyser;
import nc.itemblock.machine.ItemBlockFactory;
import nc.itemblock.machine.ItemBlockFurnace;
import nc.itemblock.machine.ItemBlockHastener;
import nc.itemblock.machine.ItemBlockAlloyFurnace;
import nc.itemblock.machine.ItemBlockManufactory;
import nc.itemblock.machine.ItemBlockMelter;
import nc.itemblock.machine.ItemBlockRockCrusher;
import nc.itemblock.machine.ItemBlockCrystallizer;
import nc.itemblock.generator.ItemBlockDecayGenerator;
import nc.itemblock.machine.ItemBlockDissolver;
import nc.itemblock.turbine.ItemBlockTurbine;
import nc.itemblock.multiblock.ItemBlockCondenser;
import nc.itemblock.multiblock.ItemBlockHeatExchanger;
import nc.itemblock.multiblock.ItemBlockHeatExchangerPart;
import nc.itemblock.multiblock.ItemBlockHeatExchangerCondenserTube;
import nc.itemblock.multiblock.ItemBlockHeatExchangerTube;
import nc.itemblock.multiblock.ItemBlockMultiblockPart;
import nc.itemblock.multiblock.ItemBlockSaltFission;
import nc.itemblock.multiblock.ItemBlockSolidFission;
import nc.itemblock.multiblock.ItemBlockSolidFissionCell;
import nc.itemblock.multiblock.ItemBlockPebbleFissionController;
import nc.itemblock.multiblock.ItemBlockPebbleFissionChamber;
import nc.itemblock.multiblock.ItemBlockTurbineMulti;
import nc.itemblock.machine.ItemBlockFluidExtractor;
import nc.itemblock.machine.ItemBlockFuelReprocessor;
import nc.itemblock.machine.ItemBlockExtractor;
import nc.itemblock.machine.ItemBlockInfuser;
import nc.itemblock.machine.ItemBlockPressurizer;
import nc.itemblock.machine.ItemBlockHeliumExtractor;
import nc.itemblock.machine.ItemBlockIoniser;
import nc.itemblock.machine.ItemBlockIrradiator;
import nc.itemblock.machine.ItemBlockNuclearFurnace;
import nc.itemblock.machine.ItemBlockOxidiser;
import nc.itemblock.machine.ItemBlockRecycler;
import nc.itemblock.machine.ItemBlockSeparator;
import nc.itemblock.nuke.ItemBlockAntimatterBomb;
import nc.itemblock.nuke.ItemBlockEMP;
import nc.itemblock.nuke.ItemBlockNuke;
import nc.itemblock.quantum.ItemBlockSimpleQuantum;
import nc.itemblock.decor.ItemBlockDecor;
import nc.itemblock.generator.ItemBlockPassiveGenerator;
import nc.itemblock.reactor.ItemBlockBlastBlock;
import nc.itemblock.reactor.ItemBlockCellBlock;
import nc.itemblock.reactor.ItemBlockCoolerBlock;
import nc.itemblock.reactor.ItemBlockFusionConnector;
import nc.itemblock.reactor.ItemBlockGraphiteBlock;
import nc.itemblock.reactor.ItemBlockReactorBlock;
import nc.itemblock.reactor.ItemBlockSpeedBlock;
import nc.itemblock.storage.ItemBlockLithiumIonBattery;
import nc.itemblock.storage.ItemBlockVoltaicPile;
import nc.tile.radiation.TileScrubber;
import nc.tile.distributor.TileDistributorBuffer;
import nc.tile.distributor.TileDistributorInlet;
import nc.tile.distributor.TileDistributorOutlet;
import nc.tile.generator.TilePassiveGenerator;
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
import nc.tile.turbine.TileTurbine;
import nc.tile.multiblock.TileHeatExchanger;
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
import nc.tile.machine.TileEnricher;
import nc.tile.machine.TileFluidExtractor;
import nc.tile.machine.TileFuelReprocessor;
import nc.tile.machine.TileExtractor;
import nc.tile.machine.TileInfuser;
import nc.tile.machine.TilePressurizer;
import nc.tile.machine.TileHeliumExtractor;
import nc.tile.machine.TileIoniser;
import nc.tile.machine.TileIrradiator;
import nc.tile.machine.TileNuclearFurnace;
import nc.tile.machine.TileOxidiser;
import nc.tile.machine.TileRecycler;
import nc.tile.machine.TileSeparator;
import nc.tile.machine.TileCentrifuge;
import nc.tile.machine.TileChemicalReactor;
import nc.tile.machine.TileIngotFormer;
import nc.tile.machine.TileSaltMixer;
import nc.tile.machine.TileSupercoolerProcessor;
import nc.tile.other.TileTubing1;
import nc.tile.other.TileTubing2;
import nc.tile.quantum.TileSimpleQuantum;
import nc.tile.quantum.TileQuantumComputer;
import nc.tile.storage.TileLithiumIonBattery;
import nc.tile.storage.TileVoltaicPile;
import nc.tile.generator.TileSolarPanelAdvanced;
import nc.tile.generator.TileSolarPanelDU;
import nc.tile.generator.TileSolarPanelElite;
import nc.tile.storage.TileLithiumIonBatteryAdvanced;
import nc.tile.storage.TileLithiumIonBatteryDU;
import nc.tile.storage.TileLithiumIonBatteryElite;
import nc.tile.storage.TileVoltaicPileAdvanced;
import nc.tile.storage.TileVoltaicPileDU;
import nc.tile.storage.TileVoltaicPileElite;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item.ToolMaterial;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor.ArmorMaterial;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraftforge.common.util.EnumHelper;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidContainerRegistry;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.oredict.OreDictionary;
import static nc.util.InfoNC.params;

/**
 * Регистрация блоков, предметов, жидкостей и руд NuclearCraft.
 *
 * Вынесена из главного класса мода, чтобы {@link NuclearCraft} остался
 * точкой входа: конфиг, события жизненного цикла и общие настройки.
 */
public final class NCRegistry {
	
	private NCRegistry() {}
	
	/** Параметры инструментов и брони из конфига (ToolConfig.cfg). */
	public static final class Materials {
		public int bronzeHarvestLevel, bronzeDurability, bronzeSpeed, bronzeDamage;
		public int toughHarvestLevel, toughDurability, toughSpeed, toughDamage;
		public int tPHarvestLevel, tPDurability, tPSpeed, tPDamage;
		public int dUHarvestLevel, dUDurability, dUSpeed, dUDamage;
		public int dUPHarvestLevel, dUPDurability, dUPSpeed, dUPDamage;
		public int boronHarvestLevel, boronDurability, boronSpeed, boronDamage;
		public int hardCarbonHarvestLevel, hardCarbonDurability, hardCarbonSpeed, hardCarbonDamage;
		public int boronNitrideHarvestLevel, boronNitrideDurability, boronNitrideSpeed, boronNitrideDamage;
	}
	
	/**
	 * Register one full bucket with Forge's container registry. ItemBucketNC can
	 * place its fluid block directly, but without this mapping fluid handlers,
	 * crafting integrations and bucket-container lookups cannot resolve it.
	 */
	private static void registerBucketContainer(Fluid fluid, Item bucket) {
		if (fluid == null || bucket == null || fluid.getName() == null
				|| FluidRegistry.getFluid(fluid.getName()) != fluid) return;
		FluidContainerRegistry.registerFluidContainer(
			new FluidStack(fluid, FluidContainerRegistry.BUCKET_VOLUME),
			new ItemStack(bucket), new ItemStack(Items.bucket));
	}

	/** Всё содержимое мода. Вызывается из {@link NuclearCraft#preInit}. */
	public static void register(Materials mat) {
	// Tool Materials
	ToolMaterial Bronze = EnumHelper.addToolMaterial("Bronze", mat.bronzeHarvestLevel, mat.bronzeDurability, mat.bronzeSpeed, mat.bronzeDamage, 10).setRepairItem(new ItemStack(NCItems.material, 1, 6));
	ToolMaterial ToughAlloy = EnumHelper.addToolMaterial("ToughAlloy", mat.toughHarvestLevel, mat.toughDurability, mat.toughSpeed, mat.toughDamage, 10).setRepairItem(new ItemStack(NCItems.material, 1, 7));
	ToolMaterial ToughPaxel = EnumHelper.addToolMaterial("ToughPaxel", mat.tPHarvestLevel, mat.tPDurability, mat.tPSpeed, mat.tPDamage, 10).setRepairItem(new ItemStack(NCItems.material, 1, 7));
	ToolMaterial dU = EnumHelper.addToolMaterial("dU", mat.dUHarvestLevel, mat.dUDurability, mat.dUSpeed, mat.dUDamage, 50).setRepairItem(new ItemStack(NCItems.parts, 1, 8));
	ToolMaterial dUPaxel = EnumHelper.addToolMaterial("dUPaxel", mat.dUPHarvestLevel, mat.dUPDurability, mat.dUPSpeed, mat.dUPDamage, 50).setRepairItem(new ItemStack(NCItems.parts, 1, 8));
	ToolMaterial Boron = EnumHelper.addToolMaterial("Boron", mat.boronHarvestLevel, mat.boronDurability, mat.boronSpeed, mat.boronDamage, 5).setRepairItem(new ItemStack(NCItems.material, 1, 43));
	ToolMaterial HardCarbon = EnumHelper.addToolMaterial("HardCarbon", mat.hardCarbonHarvestLevel, mat.hardCarbonDurability, mat.hardCarbonSpeed, mat.hardCarbonDamage, 15).setRepairItem(new ItemStack(NCItems.material, 1, 78));
	ToolMaterial HardCarbonPaxel = EnumHelper.addToolMaterial("HardCarbonPaxel", mat.hardCarbonHarvestLevel, Math.min(32767, mat.hardCarbonDurability * 2), mat.hardCarbonSpeed, mat.hardCarbonDamage, 15).setRepairItem(new ItemStack(NCItems.material, 1, 78));
	ToolMaterial BoronNitridePaxel = EnumHelper.addToolMaterial("BoronNitridePaxel", mat.boronNitrideHarvestLevel, Math.min(32767, mat.boronNitrideDurability * 2), mat.boronNitrideSpeed, mat.boronNitrideDamage, 12).setRepairItem(new ItemStack(NCItems.material, 1, 139));
	ToolMaterial BoronNitride = EnumHelper.addToolMaterial("BoronNitride", mat.boronNitrideHarvestLevel, mat.boronNitrideDurability, mat.boronNitrideSpeed, mat.boronNitrideDamage, 12).setRepairItem(new ItemStack(NCItems.material, 1, 139));
	
	// Armour Materials - 12, 17, 12, 8 - 5, 8, 7, 4
	ArmorMaterial ToughArmorMaterial = EnumHelper.addArmorMaterial("ToughArmorMaterial", 40, (NuclearCraft.workspace ? new int [] {4, 8, 5, 3} : new int [] {3, 8, 6, 3}), 10);
	ArmorMaterial BoronArmorMaterial = EnumHelper.addArmorMaterial("BoronArmorMaterial", 30, new int [] {3, 7, 5, 2}, 5);
	ArmorMaterial BronzeArmorMaterial = EnumHelper.addArmorMaterial("BronzeArmorMaterial", 20, new int [] {2, 6, 5, 2}, 10);
	ArmorMaterial dUArmorMaterial = EnumHelper.addArmorMaterial("dUArmorMaterial", 80, (NuclearCraft.workspace ? new int [] {5, 8, 5, 3} : new int [] {4, 8, 6, 3}), 50);
	// Химзащита: прочность небольшая, весь смысл в защите от дозы.
	ArmorMaterial HazmatArmorMaterial = EnumHelper.addArmorMaterial("HazmatArmorMaterial", 15, new int [] {1, 3, 2, 1}, 5);
	ArmorMaterial HardCarbonArmorMaterial = EnumHelper.addArmorMaterial("HardCarbonArmorMaterial", 50, new int [] {4, 9, 6, 4}, 15);
	ArmorMaterial BoronNitrideArmorMaterial = EnumHelper.addArmorMaterial("BoronNitrideArmorMaterial", 35, new int [] {3, 8, 6, 3}, 12);
	
	// Fluid Registry
	NuclearCraft.liquidHelium = new FluidHelium("NuclearCraft.liquidHelium");
	FluidRegistry.registerFluid(NuclearCraft.liquidHelium);
	NCBlocks.blockHelium = new BlockHelium(NuclearCraft.liquidHelium, NuclearCraft.liquidhelium.setReplaceable(), NuclearCraft.heliumfreeze).setCreativeTab(NuclearCraft.tabNC).setBlockName("liquidHeliumBlock");
	FluidBlockRegistration.register(NCBlocks.blockHelium, "liquidHeliumBlock");
	NuclearCraft.fusionPlasma = new FluidPlasma("NuclearCraft.fusionPlasma");
	FluidRegistry.registerFluid(NuclearCraft.fusionPlasma);
	NCBlocks.blockFusionPlasma = new BlockPlasma(NuclearCraft.fusionPlasma, NuclearCraft.fusionplasma.setReplaceable(), NuclearCraft.plasmaburn).setCreativeTab(NuclearCraft.tabNC).setBlockName("fusionPlasmaBlock");
	FluidBlockRegistration.register(NCBlocks.blockFusionPlasma, "fusionPlasmaBlock");
	
	// Газы и криогенные жидкости 2.19d. Если другой мод уже зарегистрировал
	// тот же Fluid ID, используем его, не пытаясь занять имя повторно.
	NuclearCraft.nitrogen = FluidRegistry.getFluid("nitrogen");
	if (NuclearCraft.nitrogen == null) {
		Fluid nitrogen = new FluidNitrogen("nitrogen");
		if (FluidRegistry.registerFluid(nitrogen)) NuclearCraft.nitrogen = nitrogen;
		else NuclearCraft.nitrogen = FluidRegistry.getFluid("nitrogen");
	}
	if (NCBlocks.blockNitrogen == null && NuclearCraft.nitrogen instanceof FluidNitrogen) {
		NCBlocks.blockNitrogen = new BlockNitrogen(NuclearCraft.nitrogen, NuclearCraft.gasMaterial.setReplaceable()).setBlockName("nitrogenBlock");
		FluidBlockRegistration.register(NCBlocks.blockNitrogen, "nitrogenBlock");
	}

	NuclearCraft.helium = FluidRegistry.getFluid("helium");
	if (NuclearCraft.helium == null) {
		Fluid helium = new FluidLiquid("helium", FluidLiquid.GAS, 0xC57B81, -20, 300, 100);
		if (FluidRegistry.registerFluid(helium)) {
			NuclearCraft.helium = helium;
			NCBlocks.blockHeliumGas = new BlockFluidGeneric(helium, NuclearCraft.gasMaterial.setReplaceable(), "fluid/gas", "fluid/gas").setBlockName("heliumBlock");
			FluidBlockRegistration.register(NCBlocks.blockHeliumGas, "heliumBlock");
		} else NuclearCraft.helium = FluidRegistry.getFluid("helium");
	}

	NuclearCraft.liquidNitrogen = FluidRegistry.getFluid("liquid_nitrogen");
	if (NuclearCraft.liquidNitrogen == null) {
		Fluid liquidNitrogen = new FluidLiquid("liquid_nitrogen", FluidLiquid.LIQUID, 0x31C23A, 810, 70, 170);
		if (FluidRegistry.registerFluid(liquidNitrogen)) {
			NuclearCraft.liquidNitrogen = liquidNitrogen;
			NCBlocks.blockLiquidNitrogen = new BlockFluidGeneric(liquidNitrogen, NuclearCraft.steamMaterial.setReplaceable(), "fluid/liquidstill", "fluid/liquidflow").setBlockName("liquidNitrogenBlock");
			FluidBlockRegistration.register(NCBlocks.blockLiquidNitrogen, "liquidNitrogenBlock");
		} else NuclearCraft.liquidNitrogen = FluidRegistry.getFluid("liquid_nitrogen");
	}

	// Аргон и неон: газы давления инфильтратора (список апстрима:
	// nitrogen 0.8, argon 0.9, neon 0.9, helium 1.0). Тяжёлый инертный газ
	// держится у пола, поэтому плотность положительная.
	NuclearCraft.argon = new FluidLiquid("argon", FluidLiquid.GAS, 0x9F7FD0, 40, 90, 120);
	FluidRegistry.registerFluid(NuclearCraft.argon);
	NCBlocks.blockArgon = new BlockFluidGeneric(NuclearCraft.argon, NuclearCraft.gasMaterial.setReplaceable(), "fluid/gas", "fluid/gas").setBlockName("argonBlock");
	FluidBlockRegistration.register(NCBlocks.blockArgon, "argonBlock");
	NuclearCraft.neon = new FluidLiquid("neon", FluidLiquid.GAS, 0xE05A5A, -5, 60, 100);
	FluidRegistry.registerFluid(NuclearCraft.neon);
	NCBlocks.blockNeon = new BlockFluidGeneric(NuclearCraft.neon, NuclearCraft.gasMaterial.setReplaceable(), "fluid/gas", "fluid/gas").setBlockName("neonBlock");
	FluidBlockRegistration.register(NCBlocks.blockNeon, "neonBlock");

	NuclearCraft.steam = new FluidSteam("NuclearCraft.steam");
	FluidRegistry.registerFluid(NuclearCraft.steam);
	NCBlocks.blockSteam = new BlockSteam(NuclearCraft.steam, NuclearCraft.steamMaterial.setReplaceable(), NuclearCraft.steamburn).setCreativeTab(NuclearCraft.tabNC).setBlockName("steamBlock");
	FluidBlockRegistration.register(NCBlocks.blockSteam, "steamBlock");
	
	NuclearCraft.denseSteam = new FluidDenseSteam("NuclearCraft.denseSteam");
	FluidRegistry.registerFluid(NuclearCraft.denseSteam);
	NCBlocks.blockDenseSteam = new BlockDenseSteam(NuclearCraft.denseSteam, NuclearCraft.steamMaterial.setReplaceable(), NuclearCraft.steamburn).setCreativeTab(NuclearCraft.tabNC).setBlockName("denseSteamBlock");
	FluidBlockRegistration.register(NCBlocks.blockDenseSteam, "denseSteamBlock");
	
	NuclearCraft.superdenseSteam = new FluidSuperdenseSteam("NuclearCraft.superdenseSteam");
	FluidRegistry.registerFluid(NuclearCraft.superdenseSteam);
	NCBlocks.blockSuperdenseSteam = new BlockSuperdenseSteam(NuclearCraft.superdenseSteam, NuclearCraft.steamMaterial.setReplaceable(), NuclearCraft.steamburn).setCreativeTab(NuclearCraft.tabNC).setBlockName("superdenseSteamBlock");
	FluidBlockRegistration.register(NCBlocks.blockSuperdenseSteam, "superdenseSteamBlock");
	// --- Жидкости 2.19d: кислоты, расплавы, хладагенты и газы ---
	NuclearCraft.acid = new FluidLiquid("acid", 0, 0xFFFFFF, 1000, 300, 1000);
	FluidRegistry.registerFluid(NuclearCraft.acid);
	NCBlocks.blockAcid = new BlockFluidGeneric(NuclearCraft.acid, NuclearCraft.steamMaterial.setReplaceable(), "fluid/liquidstill", "fluid/liquidflow").setBlockName("acidBlock");
	FluidBlockRegistration.register(NCBlocks.blockAcid, "acidBlock");
	NuclearCraft.corrosiveAcid = new FluidLiquid("corrosiveAcid", 1, 0xFFFFFF, 1000, 300, 1200);
	FluidRegistry.registerFluid(NuclearCraft.corrosiveAcid);
	NCBlocks.blockCorrosiveAcid = new BlockFluidGeneric(NuclearCraft.corrosiveAcid, NuclearCraft.steamMaterial.setReplaceable(), "fluid/liquidopaquestill", "fluid/liquidopaqueflow").setBlockName("corrosiveAcidBlock");
	FluidBlockRegistration.register(NCBlocks.blockCorrosiveAcid, "corrosiveAcidBlock");
	NuclearCraft.chocolate = new FluidLiquid("chocolate", 1, 0xFFFFFF, 1200, 320, 3000);
	FluidRegistry.registerFluid(NuclearCraft.chocolate);
	NCBlocks.blockChocolate = new BlockFluidGeneric(NuclearCraft.chocolate, NuclearCraft.steamMaterial.setReplaceable(), "fluid/liquidopaquestill", "fluid/liquidopaqueflow").setBlockName("chocolateBlock");
	FluidBlockRegistration.register(NCBlocks.blockChocolate, "chocolateBlock");
	NuclearCraft.unsweetenedChocolate = new FluidLiquid("unsweetenedChocolate", 1, 0xFFFFFF, 1200, 320, 3000);
	FluidRegistry.registerFluid(NuclearCraft.unsweetenedChocolate);
	NCBlocks.blockUnsweetenedChocolate = new BlockFluidGeneric(NuclearCraft.unsweetenedChocolate, NuclearCraft.steamMaterial.setReplaceable(), "fluid/liquidopaquestill", "fluid/liquidopaqueflow").setBlockName("unsweetenedChocolateBlock");
	FluidBlockRegistration.register(NCBlocks.blockUnsweetenedChocolate, "unsweetenedChocolateBlock");
	NuclearCraft.coolant = new FluidLiquid("coolant", 0, 0xFFFFFF, 1000, 300, 800);
	FluidRegistry.registerFluid(NuclearCraft.coolant);
	NCBlocks.blockCoolant = new BlockFluidGeneric(NuclearCraft.coolant, NuclearCraft.steamMaterial.setReplaceable(), "fluid/liquidstill", "fluid/liquidflow").setBlockName("coolantBlock");
	FluidBlockRegistration.register(NCBlocks.blockCoolant, "coolantBlock");
	NuclearCraft.hotCoolant = new FluidLiquid("hotCoolant", 0, 0xFFFFFF, 1000, 900, 600);
	FluidRegistry.registerFluid(NuclearCraft.hotCoolant);
	NCBlocks.blockHotCoolant = new BlockFluidGeneric(NuclearCraft.hotCoolant, NuclearCraft.steamMaterial.setReplaceable(), "fluid/liquidstill", "fluid/liquidflow").setBlockName("hotCoolantBlock");
	FluidBlockRegistration.register(NCBlocks.blockHotCoolant, "hotCoolantBlock");
	NuclearCraft.corium = new FluidLiquid("corium", 1, 0xFFFFFF, 3000, 2000, 4000);
	FluidRegistry.registerFluid(NuclearCraft.corium);
	NCBlocks.blockCorium = new BlockFluidCorium(NuclearCraft.corium, NuclearCraft.steamMaterial.setReplaceable(), "fluid/liquidopaquestill", "fluid/liquidopaqueflow").setBlockName("coriumBlock");
	FluidBlockRegistration.register(NCBlocks.blockCorium, "coriumBlock");
	NCBlocks.solidifiedCorium = new BlockSolidifiedCorium();
	GameRegistry.registerBlock(NCBlocks.solidifiedCorium, "solidifiedCorium");
	NuclearCraft.cryotheum = new FluidLiquid("cryotheum", 1, 0xFFFFFF, 1500, 80, 2000);
	FluidRegistry.registerFluid(NuclearCraft.cryotheum);
	NCBlocks.blockCryotheum = new BlockFluidGeneric(NuclearCraft.cryotheum, NuclearCraft.steamMaterial.setReplaceable(), "fluid/liquidopaquestill", "fluid/liquidopaqueflow").setBlockName("cryotheumBlock");
	FluidBlockRegistration.register(NCBlocks.blockCryotheum, "cryotheumBlock");
	NuclearCraft.fissionFuel = new FluidLiquid("fissionFuel", 1, 0xFFFFFF, 2500, 1200, 1500);
	FluidRegistry.registerFluid(NuclearCraft.fissionFuel);
	NCBlocks.blockFissionFuel = new BlockFluidFission(NuclearCraft.fissionFuel, NuclearCraft.steamMaterial.setReplaceable(), "fluid/liquidopaquestill", "fluid/liquidopaqueflow").setBlockName("fissionFuelBlock");
	FluidBlockRegistration.register(NCBlocks.blockFissionFuel, "fissionFuelBlock");
	NuclearCraft.flammable = new FluidLiquid("flammable", 0, 0xFFFFFF, 800, 300, 700);
	FluidRegistry.registerFluid(NuclearCraft.flammable);
	NCBlocks.blockFlammable = new BlockFluidGeneric(NuclearCraft.flammable, NuclearCraft.steamMaterial.setReplaceable(), "fluid/liquidstill", "fluid/liquidflow").setBlockName("flammableBlock");
	FluidBlockRegistration.register(NCBlocks.blockFlammable, "flammableBlock");
	NuclearCraft.glowstone = new FluidLiquid("glowstone", 0, 0xFFFFFF, 1500, 400, 1200);
	FluidRegistry.registerFluid(NuclearCraft.glowstone);
	NCBlocks.blockGlowstone = new BlockFluidGeneric(NuclearCraft.glowstone, NuclearCraft.steamMaterial.setReplaceable(), "fluid/liquidstill", "fluid/liquidflow").setBlockName("glowstoneBlock");
	FluidBlockRegistration.register(NCBlocks.blockGlowstone, "glowstoneBlock");
	NuclearCraft.hotGas = new FluidLiquid("hotGas", 2, 0xFFFFFF, 100, 1500, 200);
	FluidRegistry.registerFluid(NuclearCraft.hotGas);
	NCBlocks.blockHotGas = new BlockFluidGeneric(NuclearCraft.hotGas, NuclearCraft.steamMaterial.setReplaceable(), "fluid/gas", "fluid/gas").setBlockName("hotGasBlock");
	FluidBlockRegistration.register(NCBlocks.blockHotGas, "hotGasBlock");
	NuclearCraft.molten = new FluidLiquid("molten", 1, 0xFFFFFF, 2500, 1300, 2500);
	FluidRegistry.registerFluid(NuclearCraft.molten);
	NCBlocks.blockMolten = new BlockFluidGeneric(NuclearCraft.molten, NuclearCraft.steamMaterial.setReplaceable(), "fluid/liquidopaquestill", "fluid/liquidopaqueflow").setBlockName("moltenBlock");
	FluidBlockRegistration.register(NCBlocks.blockMolten, "moltenBlock");
	NuclearCraft.saltSolution = new FluidLiquid("saltSolution", 0, 0xFFFFFF, 1100, 320, 900);
	FluidRegistry.registerFluid(NuclearCraft.saltSolution);
	NCBlocks.blockSaltSolution = new BlockFluidGeneric(NuclearCraft.saltSolution, NuclearCraft.steamMaterial.setReplaceable(), "fluid/liquidstill", "fluid/liquidflow").setBlockName("saltSolutionBlock");
	FluidBlockRegistration.register(NCBlocks.blockSaltSolution, "saltSolutionBlock");
	// --- Вода и её ступени, сероводород (дистиллер из 2.19d) ---
	// В апстриме это отдельные жидкости со своими цветами: обычная вода —
	// голубая, лёгкая (le_water) и сверхлёгкая (he_water) — светлее,
	// сероводород — бледно-жёлтый, отработанный — мутно-серый.
	NuclearCraft.heavyWater = new FluidLiquid("heavyWater", 0, 0x2F5FBF, 1100, 300, 900);
	FluidRegistry.registerFluid(NuclearCraft.heavyWater);
	NCBlocks.blockHeavyWater = new BlockFluidGeneric(NuclearCraft.heavyWater, NuclearCraft.steamMaterial.setReplaceable(), "fluid/liquidstill", "fluid/liquidflow").setBlockName("heavyWaterBlock");
	FluidBlockRegistration.register(NCBlocks.blockHeavyWater, "heavyWaterBlock");
	NuclearCraft.lightWater = new FluidLiquid("lightWater", 0, 0x5FA8E8, 1000, 300, 800);
	FluidRegistry.registerFluid(NuclearCraft.lightWater);
	NCBlocks.blockLightWater = new BlockFluidGeneric(NuclearCraft.lightWater, NuclearCraft.steamMaterial.setReplaceable(), "fluid/liquidstill", "fluid/liquidflow").setBlockName("lightWaterBlock");
	FluidBlockRegistration.register(NCBlocks.blockLightWater, "lightWaterBlock");
	NuclearCraft.semiHeavyWater = new FluidLiquid("semiHeavyWater", 0, 0x7FC4F0, 1050, 300, 850);
	FluidRegistry.registerFluid(NuclearCraft.semiHeavyWater);
	NCBlocks.blockSemiHeavyWater = new BlockFluidGeneric(NuclearCraft.semiHeavyWater, NuclearCraft.steamMaterial.setReplaceable(), "fluid/liquidstill", "fluid/liquidflow").setBlockName("semiHeavyWaterBlock");
	FluidBlockRegistration.register(NCBlocks.blockSemiHeavyWater, "semiHeavyWaterBlock");
	NuclearCraft.hydrogenSulfide = new FluidLiquid("hydrogenSulfide", 2, 0xD8D46A, 1, 250, 200);
	FluidRegistry.registerFluid(NuclearCraft.hydrogenSulfide);
	NCBlocks.blockHydrogenSulfide = new BlockFluidGeneric(NuclearCraft.hydrogenSulfide, NuclearCraft.steamMaterial.setReplaceable(), "fluid/gas", "fluid/gas").setBlockName("hydrogenSulfideBlock");
	FluidBlockRegistration.register(NCBlocks.blockHydrogenSulfide, "hydrogenSulfideBlock");
	NuclearCraft.depletedHydrogenSulfide = new FluidLiquid("depletedHydrogenSulfide", 2, 0x9A9A8A, 1, 250, 200);
	FluidRegistry.registerFluid(NuclearCraft.depletedHydrogenSulfide);
	NCBlocks.blockDepletedHydrogenSulfide = new BlockFluidGeneric(NuclearCraft.depletedHydrogenSulfide, NuclearCraft.steamMaterial.setReplaceable(), "fluid/gas", "fluid/gas").setBlockName("depletedHydrogenSulfideBlock");
	FluidBlockRegistration.register(NCBlocks.blockDepletedHydrogenSulfide, "depletedHydrogenSulfideBlock");
	NuclearCraft.sugar = new FluidLiquid("sugar", 1, 0xFFFFFF, 1300, 320, 2800);
	FluidRegistry.registerFluid(NuclearCraft.sugar);
	NCBlocks.blockSugar = new BlockFluidGeneric(NuclearCraft.sugar, NuclearCraft.steamMaterial.setReplaceable(), "fluid/liquidopaquestill", "fluid/liquidopaqueflow").setBlockName("sugarBlock");
	FluidBlockRegistration.register(NCBlocks.blockSugar, "sugarBlock");
	
	// --- Серная кислота и её соединения ---
	// Жидкости, которые в апстриме есть, а в порте отсутствовали: серная
	// кислота, диоксид и триоксид серы, олеум, плавиковая кислота и растворы
	// сульфатов. Цвета взяты как у кислоты и олеума в 2.19d (бледно-жёлтый).
	NuclearCraft.sulfuricAcid = new FluidLiquid("sulfuricAcid", 0, 0xFFE14A, 1300, 300, 1000);
	FluidRegistry.registerFluid(NuclearCraft.sulfuricAcid);
	NCBlocks.blockSulfuricAcid = new BlockFluidGeneric(NuclearCraft.sulfuricAcid, NuclearCraft.steamMaterial.setReplaceable(), "fluid/liquidstill", "fluid/liquidflow").setBlockName("sulfuricAcidBlock");
	FluidBlockRegistration.register(NCBlocks.blockSulfuricAcid, "sulfuricAcidBlock");
	NuclearCraft.sulfurDioxide = new FluidLiquid("sulfurDioxide", 2, 0xE8E87A, 100, 260, 200);
	FluidRegistry.registerFluid(NuclearCraft.sulfurDioxide);
	NCBlocks.blockSulfurDioxide = new BlockFluidGeneric(NuclearCraft.sulfurDioxide, NuclearCraft.steamMaterial.setReplaceable(), "fluid/gas", "fluid/gas").setBlockName("sulfurDioxideBlock");
	FluidBlockRegistration.register(NCBlocks.blockSulfurDioxide, "sulfurDioxideBlock");
	NuclearCraft.sulfurTrioxide = new FluidLiquid("sulfurTrioxide", 2, 0xF2F2C0, 100, 320, 200);
	FluidRegistry.registerFluid(NuclearCraft.sulfurTrioxide);
	NCBlocks.blockSulfurTrioxide = new BlockFluidGeneric(NuclearCraft.sulfurTrioxide, NuclearCraft.steamMaterial.setReplaceable(), "fluid/gas", "fluid/gas").setBlockName("sulfurTrioxideBlock");
	FluidBlockRegistration.register(NCBlocks.blockSulfurTrioxide, "sulfurTrioxideBlock");
	NuclearCraft.oleum = new FluidLiquid("oleum", 1, 0xF5C542, 1800, 330, 2500);
	FluidRegistry.registerFluid(NuclearCraft.oleum);
	NCBlocks.blockOleum = new BlockFluidGeneric(NuclearCraft.oleum, NuclearCraft.steamMaterial.setReplaceable(), "fluid/liquidopaquestill", "fluid/liquidopaqueflow").setBlockName("oleumBlock");
	FluidBlockRegistration.register(NCBlocks.blockOleum, "oleumBlock");
	NuclearCraft.hydrofluoricAcid = new FluidLiquid("hydrofluoricAcid", 0, 0xCCF0FF, 1100, 290, 900);
	FluidRegistry.registerFluid(NuclearCraft.hydrofluoricAcid);
	NCBlocks.blockHydrofluoricAcid = new BlockFluidGeneric(NuclearCraft.hydrofluoricAcid, NuclearCraft.steamMaterial.setReplaceable(), "fluid/liquidstill", "fluid/liquidflow").setBlockName("hydrofluoricAcidBlock");
	FluidBlockRegistration.register(NCBlocks.blockHydrofluoricAcid, "hydrofluoricAcidBlock");
	NuclearCraft.ironSulfate = new FluidLiquid("ironSulfate", 0, 0x9DBB7A, 1200, 310, 1200);
	FluidRegistry.registerFluid(NuclearCraft.ironSulfate);
	NCBlocks.blockIronSulfate = new BlockFluidGeneric(NuclearCraft.ironSulfate, NuclearCraft.steamMaterial.setReplaceable(), "fluid/liquidstill", "fluid/liquidflow").setBlockName("ironSulfateBlock");
	FluidBlockRegistration.register(NCBlocks.blockIronSulfate, "ironSulfateBlock");
	NuclearCraft.copperSulfate = new FluidLiquid("copperSulfate", 0, 0x2E7BD6, 1300, 310, 1200);
	FluidRegistry.registerFluid(NuclearCraft.copperSulfate);
	NCBlocks.blockCopperSulfate = new BlockFluidGeneric(NuclearCraft.copperSulfate, NuclearCraft.steamMaterial.setReplaceable(), "fluid/liquidstill", "fluid/liquidflow").setBlockName("copperSulfateBlock");
	FluidBlockRegistration.register(NCBlocks.blockCopperSulfate, "copperSulfateBlock");
	NuclearCraft.sodiumSulfate = new FluidLiquid("sodiumSulfate", 0, 0xE6E6E6, 1200, 310, 1200);
	FluidRegistry.registerFluid(NuclearCraft.sodiumSulfate);
	NCBlocks.blockSodiumSulfate = new BlockFluidGeneric(NuclearCraft.sodiumSulfate, NuclearCraft.steamMaterial.setReplaceable(), "fluid/liquidstill", "fluid/liquidflow").setBlockName("sodiumSulfateBlock");
	FluidBlockRegistration.register(NCBlocks.blockSodiumSulfate, "sodiumSulfateBlock");
	NuclearCraft.potassiumSulfate = new FluidLiquid("potassiumSulfate", 0, 0xD8D8F0, 1200, 310, 1200);
	FluidRegistry.registerFluid(NuclearCraft.potassiumSulfate);
	NCBlocks.blockPotassiumSulfate = new BlockFluidGeneric(NuclearCraft.potassiumSulfate, NuclearCraft.steamMaterial.setReplaceable(), "fluid/liquidstill", "fluid/liquidflow").setBlockName("potassiumSulfateBlock");
	FluidBlockRegistration.register(NCBlocks.blockPotassiumSulfate, "potassiumSulfateBlock");

	// Fluids used by the new item/fluid processor recipes.
	EnricherFluids.register();
	ProcessorFluids.register();
	
	// Ore Registry
	GameRegistry.registerBlock(NCBlocks.blockOre = new BlockOre("blockOre", Material.rock), ItemBlockOre.class, "blockOre");
	
	// Block Registry
	GameRegistry.registerBlock(NCBlocks.blockBlock = new BlockBlock("blockBlock", Material.iron), ItemBlockBlock.class, "blockBlock");
	NCBlocks.rareEarthBlock = new BlockRareEarthBlock();
	GameRegistry.registerBlock(NCBlocks.rareEarthBlock, ItemBlockRareEarthBlock.class, "rareEarthBlock");
	NCBlocks.soullessSandBlock = new BlockSoullessSand();
	GameRegistry.registerBlock(NCBlocks.soullessSandBlock, "soullessSandBlock");
	NCBlocks.soullessSandstoneBlock = new BlockSoullessSandstone();
	GameRegistry.registerBlock(NCBlocks.soullessSandstoneBlock, "soullessSandstoneBlock");
	NCBlocks.fertileIsotope = new BlockFertileIsotope();
	GameRegistry.registerBlock(NCBlocks.fertileIsotope, ItemBlockFertileIsotope.class, "fertileIsotope");
	
	NCBlocks.simpleQuantumUp = new BlockSimpleQuantum(true).setBlockName("simpleQuantumUp").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(5.0F).setHardness(2.0F);
	GameRegistry.registerBlock(NCBlocks.simpleQuantumUp, ItemBlockSimpleQuantum.class, "simpleQuantumUp");
	NCBlocks.simpleQuantumDown = new BlockSimpleQuantum(false).setBlockName("simpleQuantumDown").setStepSound(Block.soundTypeMetal).setResistance(5.0F).setHardness(2.0F);
	GameRegistry.registerBlock(NCBlocks.simpleQuantumDown, ItemBlockSimpleQuantum.class, "simpleQuantumDown");
	NCBlocks.quantumComputer = new BlockQuantumComputer().setBlockName("quantumComputer");
	GameRegistry.registerBlock(NCBlocks.quantumComputer, "quantumComputer");
	
	NCBlocks.graphiteBlock = new BlockGraphiteBlock().setBlockName("graphiteBlock").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeStone).setResistance(5.0F).setHardness(2.0F);
	GameRegistry.registerBlock(NCBlocks.graphiteBlock, ItemBlockGraphiteBlock.class, "graphiteBlock");
	NCBlocks.cellBlock = new BlockCellBlock().setBlockName("cellBlock").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(5.0F).setHardness(2.0F);
	GameRegistry.registerBlock(NCBlocks.cellBlock, ItemBlockCellBlock.class, "cellBlock");
	NCBlocks.reactorBlock = new BlockReactorBlock().setBlockName("reactorBlock").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(5.0F).setHardness(3.0F);
	GameRegistry.registerBlock(NCBlocks.reactorBlock, ItemBlockReactorBlock.class, "reactorBlock");
	NCBlocks.reactorCasingTransparent = new BlockReactorBlock("reactorCasingTransparent").setBlockName("reactorCasingTransparent").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(5.0F).setHardness(3.0F).setLightOpacity(0);
	GameRegistry.registerBlock(NCBlocks.reactorCasingTransparent, ItemBlockReactorBlock.class, "reactorCasingTransparent");
	NCBlocks.fusionConnector = new BlockFusionConnector().setBlockName("fusionConnector").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(5.0F).setHardness(3.0F);
	GameRegistry.registerBlock(NCBlocks.fusionConnector, ItemBlockFusionConnector.class, "fusionConnector");
	
	NCBlocks.coolerBlock = new BlockCoolerBlock().setBlockName("coolerBlock").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(5.0F).setHardness(2.0F);
	GameRegistry.registerBlock(NCBlocks.coolerBlock, ItemBlockCoolerBlock.class, "coolerBlock");
	NCBlocks.emptyCoolerBlock = new BlockCoolerBlock().setBlockName("emptyCoolerBlock").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(5.0F).setHardness(2.0F);
	GameRegistry.registerBlock(NCBlocks.emptyCoolerBlock, "emptyCoolerBlock");
	NCBlocks.waterCoolerBlock = new BlockCoolerBlock().setBlockName("waterCoolerBlock").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(5.0F).setHardness(2.0F);
	GameRegistry.registerBlock(NCBlocks.waterCoolerBlock, ItemBlockCoolerBlock.class, "waterCoolerBlock");
	NCBlocks.cryotheumCoolerBlock = new BlockCoolerBlock().setBlockName("cryotheumCoolerBlock").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(5.0F).setHardness(2.0F).setLightLevel(0.25F);
	GameRegistry.registerBlock(NCBlocks.cryotheumCoolerBlock, ItemBlockCoolerBlock.class, "cryotheumCoolerBlock");
	NCBlocks.redstoneCoolerBlock = new BlockCoolerBlock().setBlockName("redstoneCoolerBlock").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(5.0F).setHardness(2.0F).setLightLevel(0.25F);
	GameRegistry.registerBlock(NCBlocks.redstoneCoolerBlock, ItemBlockCoolerBlock.class, "redstoneCoolerBlock");
	NCBlocks.enderiumCoolerBlock = new BlockCoolerBlock().setBlockName("enderiumCoolerBlock").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(5.0F).setHardness(2.0F).setLightLevel(0.25F);
	GameRegistry.registerBlock(NCBlocks.enderiumCoolerBlock, ItemBlockCoolerBlock.class, "enderiumCoolerBlock");
	NCBlocks.glowstoneCoolerBlock = new BlockCoolerBlock().setBlockName("glowstoneCoolerBlock").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(5.0F).setHardness(2.0F).setLightLevel(1F);
	GameRegistry.registerBlock(NCBlocks.glowstoneCoolerBlock, ItemBlockCoolerBlock.class, "glowstoneCoolerBlock");
	NCBlocks.coolantCoolerBlock = new BlockCoolerBlock().setBlockName("coolantCoolerBlock").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(5.0F).setHardness(2.0F);
	GameRegistry.registerBlock(NCBlocks.coolantCoolerBlock, ItemBlockCoolerBlock.class, "coolantCoolerBlock");
	NCBlocks.heliumCoolerBlock = new BlockCoolerBlock().setBlockName("heliumCoolerBlock").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(5.0F).setHardness(2.0F);
	GameRegistry.registerBlock(NCBlocks.heliumCoolerBlock, ItemBlockCoolerBlock.class, "heliumCoolerBlock");
	
	// Продвинутые реакторные охладители 2.19d
	NCBlocks.ironCoolerBlock = new BlockCoolerBlock().setBlockName("ironCoolerBlock").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(5.0F).setHardness(2.0F);
	GameRegistry.registerBlock(NCBlocks.ironCoolerBlock, ItemBlockCoolerBlock.class, "ironCoolerBlock");
	NCBlocks.goldCoolerBlock = new BlockCoolerBlock().setBlockName("goldCoolerBlock").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(5.0F).setHardness(2.0F);
	GameRegistry.registerBlock(NCBlocks.goldCoolerBlock, ItemBlockCoolerBlock.class, "goldCoolerBlock");
	NCBlocks.lapisCoolerBlock = new BlockCoolerBlock().setBlockName("lapisCoolerBlock").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(5.0F).setHardness(2.0F);
	GameRegistry.registerBlock(NCBlocks.lapisCoolerBlock, ItemBlockCoolerBlock.class, "lapisCoolerBlock");
	NCBlocks.quartzCoolerBlock = new BlockCoolerBlock().setBlockName("quartzCoolerBlock").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(5.0F).setHardness(2.0F).setLightLevel(0.25F);
	GameRegistry.registerBlock(NCBlocks.quartzCoolerBlock, ItemBlockCoolerBlock.class, "quartzCoolerBlock");
	NCBlocks.diamondCoolerBlock = new BlockCoolerBlock().setBlockName("diamondCoolerBlock").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(5.0F).setHardness(2.0F);
	GameRegistry.registerBlock(NCBlocks.diamondCoolerBlock, ItemBlockCoolerBlock.class, "diamondCoolerBlock");
	NCBlocks.emeraldCoolerBlock = new BlockCoolerBlock().setBlockName("emeraldCoolerBlock").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(5.0F).setHardness(2.0F);
	GameRegistry.registerBlock(NCBlocks.emeraldCoolerBlock, ItemBlockCoolerBlock.class, "emeraldCoolerBlock");
	NCBlocks.copperCoolerBlock = new BlockCoolerBlock().setBlockName("copperCoolerBlock").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(5.0F).setHardness(2.0F);
	GameRegistry.registerBlock(NCBlocks.copperCoolerBlock, ItemBlockCoolerBlock.class, "copperCoolerBlock");
	NCBlocks.tinCoolerBlock = new BlockCoolerBlock().setBlockName("tinCoolerBlock").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(5.0F).setHardness(2.0F);
	GameRegistry.registerBlock(NCBlocks.tinCoolerBlock, ItemBlockCoolerBlock.class, "tinCoolerBlock");
	NCBlocks.magnesiumCoolerBlock = new BlockCoolerBlock().setBlockName("magnesiumCoolerBlock").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(5.0F).setHardness(2.0F);
	GameRegistry.registerBlock(NCBlocks.magnesiumCoolerBlock, ItemBlockCoolerBlock.class, "magnesiumCoolerBlock");

	NCBlocks.speedBlock = new BlockSpeedBlock().setBlockName("speedBlock").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(5.0F).setHardness(2.0F);
	GameRegistry.registerBlock(NCBlocks.speedBlock, ItemBlockSpeedBlock.class, "speedBlock");
	NCBlocks.blastBlock = new BlockBlastBlock().setBlockName("blastBlock").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(6000.0F).setHardness(10.0F);
	GameRegistry.registerBlock(NCBlocks.blastBlock, ItemBlockBlastBlock.class, "blastBlock");
	NCBlocks.machineBlock = new BlockMachineBlock().setBlockName("machineBlockNC").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(5.0F).setHardness(2.0F);
	GameRegistry.registerBlock(NCBlocks.machineBlock, "machineBlockNC");
	
	NCBlocks.tubing1 = new BlockTubing1().setBlockName("tubing1").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(5.0F).setHardness(2.0F);
	GameRegistry.registerBlock(NCBlocks.tubing1, "tubing1");
	NCBlocks.tubing2 = new BlockTubing2().setBlockName("tubing2").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(5.0F).setHardness(2.0F);
	GameRegistry.registerBlock(NCBlocks.tubing2, "tubing2");
	
	// Machine Registry
		// Block
	NCBlocks.electromagnetIdle = new BlockElectromagnet(false).setBlockName("electromagnetIdle").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(8.0F).setHardness(3.0F);
	GameRegistry.registerBlock(NCBlocks.electromagnetIdle, ItemBlockElectromagnet.class, "electromagnetIdle");
	NCBlocks.electromagnetActive = new BlockElectromagnet(true).setBlockName("electromagnetActive").setStepSound(Block.soundTypeMetal).setResistance(8.0F).setHardness(3.0F);
	GameRegistry.registerBlock(NCBlocks.electromagnetActive, ItemBlockElectromagnet.class, "electromagnetActive");
	NCBlocks.fusionElectromagnetTransparentIdle = new BlockFusionElectromagnetTransparent(false).setBlockName("fusionElectromagnetTransparentIdle");
	GameRegistry.registerBlock(NCBlocks.fusionElectromagnetTransparentIdle, ItemBlockMultiblockPart.class, "fusionElectromagnetTransparentIdle", "nc.tooltip.fusion_electromagnet_transparent");
	NCBlocks.fusionElectromagnetTransparentActive = new BlockFusionElectromagnetTransparent(true).setBlockName("fusionElectromagnetTransparentActive");
	GameRegistry.registerBlock(NCBlocks.fusionElectromagnetTransparentActive, ItemBlockMultiblockPart.class, "fusionElectromagnetTransparentActive", "nc.tooltip.fusion_electromagnet_transparent");
	NCBlocks.superElectromagnetIdle = new BlockSuperElectromagnet(false).setBlockName("superElectromagnetIdle").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(8.0F).setHardness(3.0F);
	GameRegistry.registerBlock(NCBlocks.superElectromagnetIdle, ItemBlockSuperElectromagnet.class, "superElectromagnetIdle");
	NCBlocks.superElectromagnetActive = new BlockSuperElectromagnet(true).setBlockName("superElectromagnetActive").setStepSound(Block.soundTypeMetal).setResistance(8.0F).setHardness(3.0F);
	GameRegistry.registerBlock(NCBlocks.superElectromagnetActive, ItemBlockSuperElectromagnet.class, "superElectromagnetActive");
	NCBlocks.supercoolerIdle = new BlockSupercooler(false).setBlockName("supercoolerIdle").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(8.0F).setHardness(3.0F);
	GameRegistry.registerBlock(NCBlocks.supercoolerIdle, ItemBlockSupercooler.class, "supercoolerIdle");
	NCBlocks.supercoolerActive = new BlockSupercooler(true).setBlockName("supercoolerActive").setStepSound(Block.soundTypeMetal).setResistance(8.0F).setHardness(3.0F);
	GameRegistry.registerBlock(NCBlocks.supercoolerActive, ItemBlockSupercooler.class, "supercoolerActive");
	NCBlocks.synchrotronIdle = new BlockSynchrotron(false).setBlockName("synchrotronIdle").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(8.0F).setHardness(3.0F);
	GameRegistry.registerBlock(NCBlocks.synchrotronIdle, ItemBlockSynchrotron.class, "synchrotronIdle");
	NCBlocks.synchrotronActive = new BlockSynchrotron(true).setBlockName("synchrotronActive").setStepSound(Block.soundTypeMetal).setResistance(8.0F).setHardness(3.0F);
	GameRegistry.registerBlock(NCBlocks.synchrotronActive, ItemBlockSynchrotron.class, "synchrotronActive");
	
	NCBlocks.nuclearWorkspace = new BlockNuclearWorkspace(Material.iron).setBlockName("nuclearWorkspace").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.nuclearWorkspace, ItemBlockNuclearWorkspace.class, "nuclearWorkspace");
	
	NCBlocks.fusionReactor = new BlockFusionReactor(Material.iron).setBlockName("fusionReactor").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.fusionReactor, ItemBlockFusionReactor.class, "fusionReactor");
	NCBlocks.fusionReactorBlock = new BlockFusionReactorBlock().setBlockName("fusionReactorBlock").setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.fusionReactorBlock, "fusionReactorBlock");
	NCBlocks.fusionReactorBlockTop = new BlockFusionReactorBlockTop().setBlockName("fusionReactorBlockTop").setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.fusionReactorBlockTop, "fusionReactorBlockTop");
	
	NCBlocks.fusionReactorSteam = new BlockFusionReactorSteam(Material.iron).setBlockName("fusionReactorSteam").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.fusionReactorSteam, ItemBlockFusionReactorSteam.class, "fusionReactorSteam");
	NCBlocks.fusionReactorSteamBlock = new BlockFusionReactorSteamBlock().setBlockName("fusionReactorSteamBlock").setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.fusionReactorSteamBlock, "fusionReactorSteamBlock");
	NCBlocks.fusionReactorSteamBlockTop = new BlockFusionReactorSteamBlockTop().setBlockName("fusionReactorSteamBlockTop").setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.fusionReactorSteamBlockTop, "fusionReactorSteamBlockTop");
	
	NCBlocks.nuclearFurnaceIdle = new BlockNuclearFurnace(false).setBlockName("nuclearFurnaceIdle").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.nuclearFurnaceIdle, ItemBlockNuclearFurnace.class, "nuclearFurnaceIdle");
	NCBlocks.nuclearFurnaceActive = new BlockNuclearFurnace(true).setBlockName("nuclearFurnaceActive").setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.nuclearFurnaceActive, ItemBlockNuclearFurnace.class, "nuclearFurnaceActive");
	NCBlocks.furnaceIdle = new BlockFurnace(false).setBlockName("furnaceIdle").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.furnaceIdle, ItemBlockFurnace.class, "furnaceIdle");
	NCBlocks.furnaceActive = new BlockFurnace(true).setBlockName("furnaceActive").setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.furnaceActive, ItemBlockFurnace.class, "furnaceActive");
	NCBlocks.crusherIdle = new BlockCrusher(false).setBlockName("crusherIdle").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.crusherIdle, ItemBlockCrusher.class, "crusherIdle");
	NCBlocks.crusherActive = new BlockCrusher(true).setBlockName("crusherActive").setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.crusherActive, ItemBlockCrusher.class, "crusherActive");
	NCBlocks.electricCrusherIdle = new BlockElectricCrusher(false).setBlockName("electricCrusherIdle").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.electricCrusherIdle, ItemBlockElectricCrusher.class, "electricCrusherIdle");
	NCBlocks.electricCrusherActive = new BlockElectricCrusher(true).setBlockName("electricCrusherActive").setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.electricCrusherActive, ItemBlockElectricCrusher.class, "electricCrusherActive");
	NCBlocks.electricFurnaceIdle = new BlockElectricFurnace(false).setBlockName("electricFurnaceIdle").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.electricFurnaceIdle, ItemBlockElectricFurnace.class, "electricFurnaceIdle");
	NCBlocks.electricFurnaceActive = new BlockElectricFurnace(true).setBlockName("electricFurnaceActive").setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.electricFurnaceActive, ItemBlockElectricFurnace.class, "electricFurnaceActive");
	
	NCBlocks.reactionGeneratorIdle = new BlockReactionGenerator(false).setBlockName("reactionGeneratorIdle").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.reactionGeneratorIdle, ItemBlockReactionGenerator.class, "reactionGeneratorIdle");
	NCBlocks.reactionGeneratorActive = new BlockReactionGenerator(true).setBlockName("reactionGeneratorActive").setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.reactionGeneratorActive, ItemBlockReactionGenerator.class, "reactionGeneratorActive");
	
	NCBlocks.fissionReactorGraphiteIdle = new BlockFissionReactor(false).setBlockName("fissionReactorGraphiteIdle").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(5.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.fissionReactorGraphiteIdle, ItemBlockFissionReactor.class, "fissionReactorGraphiteIdle");
	NCBlocks.fissionReactorGraphiteActive = new BlockFissionReactor(true).setBlockName("fissionReactorGraphiteActive").setStepSound(Block.soundTypeMetal).setResistance(5.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.fissionReactorGraphiteActive, ItemBlockFissionReactor.class, "fissionReactorGraphiteActive");
	
	NCBlocks.fissionReactorSteamIdle = new BlockFissionReactorSteam(false).setBlockName("fissionReactorSteamIdle").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(5.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.fissionReactorSteamIdle, ItemBlockFissionReactorSteam.class, "fissionReactorSteamIdle");
	NCBlocks.fissionReactorSteamActive = new BlockFissionReactorSteam(true).setBlockName("fissionReactorSteamActive").setStepSound(Block.soundTypeMetal).setResistance(5.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.fissionReactorSteamActive, ItemBlockFissionReactorSteam.class, "fissionReactorSteamActive");
	
	NCBlocks.RTG = new BlockRTG().setBlockName("RTG").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(5.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.RTG, ItemBlockRTG.class, "RTG");
	NCBlocks.AmRTG = new BlockAmRTG().setBlockName("AmRTG").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(5.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.AmRTG, ItemBlockAmRTG.class, "AmRTG");
	NCBlocks.CfRTG = new BlockCfRTG().setBlockName("CfRTG").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(5.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.CfRTG, ItemBlockCfRTG.class, "CfRTG");
	NCBlocks.WRTG = new BlockWRTG().setBlockName("WRTG").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(5.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.WRTG, ItemBlockWRTG.class, "WRTG");
	NCBlocks.solarPanel = new BlockSolarPanel().setBlockName("solarPanel").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(5.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.solarPanel, ItemBlockSolarPanel.class, "solarPanel");
	NCBlocks.solarPanelAdvanced = new BlockSolarPanel(8D).setBlockName("solarPanelAdvanced").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(5.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.solarPanelAdvanced, ItemBlockSolarPanel.class, "solarPanelAdvanced");
	NCBlocks.solarPanelDU = new BlockSolarPanel(64D).setBlockName("solarPanelDU").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(5.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.solarPanelDU, ItemBlockSolarPanel.class, "solarPanelDU");
	NCBlocks.solarPanelElite = new BlockSolarPanel(512D).setBlockName("solarPanelElite").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(5.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.solarPanelElite, ItemBlockSolarPanel.class, "solarPanelElite");
	
	NCBlocks.lithiumIonBatteryBlock = new BlockLithiumIonBattery("lithiumIonBattery", 1D).setBlockName("lithiumIonBatteryBlock").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(5.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.lithiumIonBatteryBlock, ItemBlockLithiumIonBattery.class, "lithiumIonBatteryBlock");
	NCBlocks.lithiumIonBatteryBlockAdvanced = new BlockLithiumIonBattery("lithiumIonBatteryAdvanced", 8D).setBlockName("lithiumIonBatteryBlockAdvanced").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(5.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.lithiumIonBatteryBlockAdvanced, ItemBlockLithiumIonBattery.class, "lithiumIonBatteryBlockAdvanced");
	NCBlocks.lithiumIonBatteryBlockDU = new BlockLithiumIonBattery("lithiumIonBatteryDU", 64D).setBlockName("lithiumIonBatteryBlockDU").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(5.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.lithiumIonBatteryBlockDU, ItemBlockLithiumIonBattery.class, "lithiumIonBatteryBlockDU");
	NCBlocks.lithiumIonBatteryBlockElite = new BlockLithiumIonBattery("lithiumIonBatteryElite", 512D).setBlockName("lithiumIonBatteryBlockElite").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(5.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.lithiumIonBatteryBlockElite, ItemBlockLithiumIonBattery.class, "lithiumIonBatteryBlockElite");
	NCBlocks.voltaicPile = new BlockVoltaicPile("voltaicPile", 1D).setBlockName("voltaicPile").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(5.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.voltaicPile, ItemBlockVoltaicPile.class, "voltaicPile");
	NCBlocks.voltaicPileAdvanced = new BlockVoltaicPile("voltaicPileAdvanced", 8D).setBlockName("voltaicPileAdvanced").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(5.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.voltaicPileAdvanced, ItemBlockVoltaicPile.class, "voltaicPileAdvanced");
	NCBlocks.voltaicPileDU = new BlockVoltaicPile("voltaicPileDU", 64D).setBlockName("voltaicPileDU").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(5.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.voltaicPileDU, ItemBlockVoltaicPile.class, "voltaicPileDU");
	NCBlocks.voltaicPileElite = new BlockVoltaicPile("voltaicPileElite", 512D).setBlockName("voltaicPileElite").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(5.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.voltaicPileElite, ItemBlockVoltaicPile.class, "voltaicPileElite");
	
	NCBlocks.separatorIdle = new BlockSeparator(false).setBlockName("separatorIdle").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.separatorIdle, ItemBlockSeparator.class, "separatorIdle");
	NCBlocks.separatorActive = new BlockSeparator(true).setBlockName("separatorActive").setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.separatorActive, ItemBlockSeparator.class, "separatorActive");
	NCBlocks.hastenerIdle = new BlockHastener(false).setBlockName("hastenerIdle").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.hastenerIdle, ItemBlockHastener.class, "hastenerIdle");
	NCBlocks.hastenerActive = new BlockHastener(true).setBlockName("hastenerActive").setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.hastenerActive, ItemBlockHastener.class, "hastenerActive");
	NCBlocks.melterIdle = new BlockMelter(false).setBlockName("melterIdle").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.melterIdle, ItemBlockMelter.class, "melterIdle");
	NCBlocks.melterActive = new BlockMelter(true).setBlockName("melterActive").setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.melterActive, ItemBlockMelter.class, "melterActive");
	NCBlocks.alloyFurnaceIdle = new BlockAlloyFurnace(false).setBlockName("alloyFurnaceIdle").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.alloyFurnaceIdle, ItemBlockAlloyFurnace.class, "alloyFurnaceIdle");
	NCBlocks.alloyFurnaceActive = new BlockAlloyFurnace(true).setBlockName("alloyFurnaceActive").setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.alloyFurnaceActive, ItemBlockAlloyFurnace.class, "alloyFurnaceActive");
	NCBlocks.manufactoryIdle = new BlockManufactory(false).setBlockName("manufactoryIdle").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.manufactoryIdle, ItemBlockManufactory.class, "manufactoryIdle");
	NCBlocks.manufactoryActive = new BlockManufactory(true).setBlockName("manufactoryActive").setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.manufactoryActive, ItemBlockManufactory.class, "manufactoryActive");
	NCBlocks.rockCrusherIdle = new BlockRockCrusher(false).setBlockName("rockCrusherIdle").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.rockCrusherIdle, ItemBlockRockCrusher.class, "rockCrusherIdle");
	NCBlocks.rockCrusherActive = new BlockRockCrusher(true).setBlockName("rockCrusherActive").setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.rockCrusherActive, ItemBlockRockCrusher.class, "rockCrusherActive");
	NCBlocks.centrifugeIdle = new BlockCentrifuge(false).setBlockName("centrifugeIdle").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.centrifugeIdle, "centrifugeIdle");
	NCBlocks.centrifugeActive = new BlockCentrifuge(true).setBlockName("centrifugeActive").setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.centrifugeActive, "centrifugeActive");
	NCBlocks.chemicalReactorIdle = new BlockChemicalReactor(false).setBlockName("chemicalReactorIdle").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.chemicalReactorIdle, "chemicalReactorIdle");
	NCBlocks.chemicalReactorActive = new BlockChemicalReactor(true).setBlockName("chemicalReactorActive").setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.chemicalReactorActive, "chemicalReactorActive");
	NCBlocks.saltMixerIdle = new BlockSaltMixer(false).setBlockName("saltMixerIdle").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.saltMixerIdle, "saltMixerIdle");
	NCBlocks.saltMixerActive = new BlockSaltMixer(true).setBlockName("saltMixerActive").setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.saltMixerActive, "saltMixerActive");
	NCBlocks.supercoolerProcessorIdle = new BlockSupercoolerProcessor(false).setBlockName("supercoolerProcessorIdle").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.supercoolerProcessorIdle, "supercoolerProcessorIdle");
	NCBlocks.supercoolerProcessorActive = new BlockSupercoolerProcessor(true).setBlockName("supercoolerProcessorActive").setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.supercoolerProcessorActive, "supercoolerProcessorActive");
	NCBlocks.ingotFormerIdle = new BlockIngotFormer(false).setBlockName("ingotFormerIdle").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.ingotFormerIdle, "ingotFormerIdle");
	NCBlocks.ingotFormerActive = new BlockIngotFormer(true).setBlockName("ingotFormerActive").setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.ingotFormerActive, "ingotFormerActive");
	NCBlocks.pressurizerIdle = new BlockPressurizer(false).setBlockName("pressurizerIdle").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.pressurizerIdle, ItemBlockPressurizer.class, "pressurizerIdle");
	NCBlocks.pressurizerActive = new BlockPressurizer(true).setBlockName("pressurizerActive").setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.pressurizerActive, ItemBlockPressurizer.class, "pressurizerActive");
	NCBlocks.crystallizerIdle = new BlockCrystallizer(false).setBlockName("crystallizerIdle").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.crystallizerIdle, ItemBlockCrystallizer.class, "crystallizerIdle");
	NCBlocks.crystallizerActive = new BlockCrystallizer(true).setBlockName("crystallizerActive").setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.crystallizerActive, ItemBlockCrystallizer.class, "crystallizerActive");
	NCBlocks.infuserIdle = new BlockInfuser(false).setBlockName("infuserIdle").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.infuserIdle, ItemBlockInfuser.class, "infuserIdle");
	NCBlocks.infuserActive = new BlockInfuser(true).setBlockName("infuserActive").setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.infuserActive, ItemBlockInfuser.class, "infuserActive");
	NCBlocks.decayGeneratorIdle = new BlockDecayGenerator(false).setBlockName("decayGeneratorIdle").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.decayGeneratorIdle, ItemBlockDecayGenerator.class, "decayGeneratorIdle");
	NCBlocks.decayGeneratorActive = new BlockDecayGenerator(true).setBlockName("decayGeneratorActive").setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.decayGeneratorActive, ItemBlockDecayGenerator.class, "decayGeneratorActive");
	NCBlocks.fluidExtractorIdle = new BlockFluidExtractor(false).setBlockName("fluidExtractorIdle").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.fluidExtractorIdle, ItemBlockFluidExtractor.class, "fluidExtractorIdle");
	NCBlocks.fluidExtractorActive = new BlockFluidExtractor(true).setBlockName("fluidExtractorActive").setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.fluidExtractorActive, ItemBlockFluidExtractor.class, "fluidExtractorActive");
	NCBlocks.dissolverIdle = new BlockDissolver(false).setBlockName("dissolverIdle").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.dissolverIdle, ItemBlockDissolver.class, "dissolverIdle");
	NCBlocks.dissolverActive = new BlockDissolver(true).setBlockName("dissolverActive").setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.dissolverActive, ItemBlockDissolver.class, "dissolverActive");
	NCBlocks.enricherIdle = new BlockEnricher(false).setBlockName("enricherIdle").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.enricherIdle, "enricherIdle");
	NCBlocks.enricherActive = new BlockEnricher(true).setBlockName("enricherActive").setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.enricherActive, "enricherActive");
	NCBlocks.turbineIdle = new BlockTurbineMulti(false).setBlockName("turbineIdle").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.turbineIdle, ItemBlockTurbineMulti.class, "turbineIdle");
	NCBlocks.turbineActive = new BlockTurbineMulti(true).setBlockName("turbineActive").setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.turbineActive, ItemBlockTurbineMulti.class, "turbineActive");
	NCBlocks.turbineBlade = new BlockTurbineBlade().setBlockName("turbineBlade").setCreativeTab(NuclearCraft.tabNC);
	GameRegistry.registerBlock(NCBlocks.turbineBlade, "turbineBlade");
	NCBlocks.heatExchangerIdle = new BlockHeatExchanger(false).setBlockName("heatExchangerIdle").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.heatExchangerIdle, ItemBlockHeatExchanger.class, "heatExchangerIdle");
	NCBlocks.heatExchangerActive = new BlockHeatExchanger(true).setBlockName("heatExchangerActive").setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.heatExchangerActive, ItemBlockHeatExchanger.class, "heatExchangerActive");
	// Корпус и трубы теплообменника: рама, стекло, стена, вентиляция, две трубы
	NCBlocks.heatExchangerFrame = new BlockHeatExchangerPart("heatExchangerFrame", false).setBlockName("heatExchangerFrame").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.heatExchangerFrame, ItemBlockHeatExchangerPart.class, "heatExchangerFrame");
	NCBlocks.heatExchangerWall = new BlockHeatExchangerPart("heatExchangerWall", false).setBlockName("heatExchangerWall").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.heatExchangerWall, ItemBlockHeatExchangerPart.class, "heatExchangerWall");
	NCBlocks.heatExchangerGlass = new BlockHeatExchangerPart("heatExchangerGlass", true).setBlockName("heatExchangerGlass").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeGlass).setResistance(20.0F).setHardness(3.0F).setLightOpacity(0);
	GameRegistry.registerBlock(NCBlocks.heatExchangerGlass, ItemBlockHeatExchangerPart.class, "heatExchangerGlass");
	NCBlocks.heatExchangerVent = new BlockHeatExchangerPart("heatExchangerVent", false).setBlockName("heatExchangerVent").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.heatExchangerVent, ItemBlockHeatExchangerPart.class, "heatExchangerVent");
	NCBlocks.heatExchangerComputerPort = new BlockHeatExchangerPart("heatExchangerComputerPort", false).setBlockName("heatExchangerComputerPort").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.heatExchangerComputerPort, ItemBlockHeatExchangerPart.class, "heatExchangerComputerPort");
	NCBlocks.heatExchangerTube = new BlockHeatExchangerTube(false).setBlockName("heatExchangerTube").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.heatExchangerTube, ItemBlockHeatExchangerTube.class, "heatExchangerTube");
	NCBlocks.heatExchangerCondenserTube = new BlockHeatExchangerTube(true).setBlockName("heatExchangerCondenserTube").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.heatExchangerCondenserTube, ItemBlockHeatExchangerCondenserTube.class, "heatExchangerCondenserTube");
	NCBlocks.electrolyserIdle = new BlockElectrolyser(false).setBlockName("electrolyserIdle").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.electrolyserIdle, ItemBlockElectrolyser.class, "electrolyserIdle");
	NCBlocks.electrolyserActive = new BlockElectrolyser(true).setBlockName("electrolyserActive").setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.electrolyserActive, ItemBlockElectrolyser.class, "electrolyserActive");
	
	NCBlocks.collectorIdle = new BlockCollector(false).setBlockName("collectorIdle").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.collectorIdle, ItemBlockCollector.class, "collectorIdle");
	NCBlocks.collectorActive = new BlockCollector(true).setBlockName("collectorActive").setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.collectorActive, ItemBlockCollector.class, "collectorActive");
	NCBlocks.oxidiserIdle = new BlockOxidiser(false).setBlockName("oxidiserIdle").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.oxidiserIdle, ItemBlockOxidiser.class, "oxidiserIdle");
	NCBlocks.oxidiserActive = new BlockOxidiser(true).setBlockName("oxidiserActive").setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.oxidiserActive, ItemBlockOxidiser.class, "oxidiserActive");
	NCBlocks.ioniserIdle = new BlockIoniser(false).setBlockName("ioniserIdle").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.ioniserIdle, ItemBlockIoniser.class, "ioniserIdle");
	NCBlocks.ioniserActive = new BlockIoniser(true).setBlockName("ioniserActive").setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.ioniserActive, ItemBlockIoniser.class, "ioniserActive");
	NCBlocks.irradiatorIdle = new BlockIrradiator(false).setBlockName("irradiatorIdle").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.irradiatorIdle, ItemBlockIrradiator.class, "irradiatorIdle");
	NCBlocks.irradiatorActive = new BlockIrradiator(true).setBlockName("irradiatorActive").setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.irradiatorActive, ItemBlockIrradiator.class, "irradiatorActive");
	NCBlocks.coolerIdle = new BlockCooler(false).setBlockName("coolerIdle").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.coolerIdle, ItemBlockCooler.class, "coolerIdle");
	NCBlocks.coolerActive = new BlockCooler(true).setBlockName("coolerActive").setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.coolerActive, ItemBlockCooler.class, "coolerActive");
	NCBlocks.factoryIdle = new BlockFactory(false).setBlockName("factoryIdle").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.factoryIdle, ItemBlockFactory.class, "factoryIdle");
	NCBlocks.factoryActive = new BlockFactory(true).setBlockName("factoryActive").setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.factoryActive, ItemBlockFactory.class, "factoryActive");
	NCBlocks.heliumExtractorIdle = new BlockHeliumExtractor(false).setBlockName("heliumExtractorIdle").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.heliumExtractorIdle, ItemBlockHeliumExtractor.class, "heliumExtractorIdle");
	NCBlocks.heliumExtractorActive = new BlockHeliumExtractor(true).setBlockName("heliumExtractorActive").setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.heliumExtractorActive, ItemBlockHeliumExtractor.class, "heliumExtractorActive");
	NCBlocks.assemblerIdle = new BlockAssembler(false).setBlockName("assemblerIdle").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.assemblerIdle, ItemBlockAssembler.class, "assemblerIdle");
	NCBlocks.assemblerActive = new BlockAssembler(true).setBlockName("assemblerActive").setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.assemblerActive, ItemBlockAssembler.class, "assemblerActive");
	NCBlocks.recyclerIdle = new BlockRecycler(false).setBlockName("recyclerIdle").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.recyclerIdle, ItemBlockRecycler.class, "recyclerIdle");
	NCBlocks.recyclerActive = new BlockRecycler(true).setBlockName("recyclerActive").setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.recyclerActive, ItemBlockRecycler.class, "recyclerActive");
	
	NCBlocks.geigerBlock = new BlockGeigerBlock().setBlockName("geigerBlock").setCreativeTab(NuclearCraft.tabNC);
	GameRegistry.registerBlock(NCBlocks.geigerBlock, "geigerBlock");
	NCBlocks.scrubber = new BlockScrubber(false).setBlockName("scrubber").setCreativeTab(NuclearCraft.tabNC);
	GameRegistry.registerBlock(NCBlocks.scrubber, "scrubber");
	NCBlocks.scrubberActive = new BlockScrubber(true).setBlockName("scrubberActive");
	GameRegistry.registerBlock(NCBlocks.scrubberActive, "scrubberActive");
	NCBlocks.heliumCollector = new BlockPassiveGenerator(BlockPassiveGenerator.Type.HELIUM, 1).setBlockName("heliumCollector");
	GameRegistry.registerBlock(NCBlocks.heliumCollector, ItemBlockPassiveGenerator.Helium.class, "heliumCollector");
	NCBlocks.heliumCollectorCompact = new BlockPassiveGenerator(BlockPassiveGenerator.Type.HELIUM, 8).setBlockName("heliumCollectorCompact");
	GameRegistry.registerBlock(NCBlocks.heliumCollectorCompact, ItemBlockPassiveGenerator.Helium.class, "heliumCollectorCompact");
	NCBlocks.heliumCollectorDense = new BlockPassiveGenerator(BlockPassiveGenerator.Type.HELIUM, 64).setBlockName("heliumCollectorDense");
	GameRegistry.registerBlock(NCBlocks.heliumCollectorDense, ItemBlockPassiveGenerator.Helium.class, "heliumCollectorDense");
	NCBlocks.waterSource = new BlockPassiveGenerator(BlockPassiveGenerator.Type.WATER, 1).setBlockName("waterSource");
	GameRegistry.registerBlock(NCBlocks.waterSource, ItemBlockPassiveGenerator.Water.class, "waterSource");
	NCBlocks.waterSourceCompact = new BlockPassiveGenerator(BlockPassiveGenerator.Type.WATER, 8).setBlockName("waterSourceCompact");
	GameRegistry.registerBlock(NCBlocks.waterSourceCompact, ItemBlockPassiveGenerator.Water.class, "waterSourceCompact");
	NCBlocks.waterSourceDense = new BlockPassiveGenerator(BlockPassiveGenerator.Type.WATER, 64).setBlockName("waterSourceDense");
	GameRegistry.registerBlock(NCBlocks.waterSourceDense, ItemBlockPassiveGenerator.Water.class, "waterSourceDense");
	NCBlocks.cobblestoneGenerator = new BlockPassiveGenerator(BlockPassiveGenerator.Type.COBBLESTONE, 1).setBlockName("cobblestoneGenerator");
	GameRegistry.registerBlock(NCBlocks.cobblestoneGenerator, ItemBlockPassiveGenerator.Cobblestone.class, "cobblestoneGenerator");
	NCBlocks.cobblestoneGeneratorCompact = new BlockPassiveGenerator(BlockPassiveGenerator.Type.COBBLESTONE, 8).setBlockName("cobblestoneGeneratorCompact");
	GameRegistry.registerBlock(NCBlocks.cobblestoneGeneratorCompact, ItemBlockPassiveGenerator.Cobblestone.class, "cobblestoneGeneratorCompact");
	NCBlocks.cobblestoneGeneratorDense = new BlockPassiveGenerator(BlockPassiveGenerator.Type.COBBLESTONE, 64).setBlockName("cobblestoneGeneratorDense");
	GameRegistry.registerBlock(NCBlocks.cobblestoneGeneratorDense, ItemBlockPassiveGenerator.Cobblestone.class, "cobblestoneGeneratorDense");
	NCBlocks.tritiumLamp = new BlockTritiumLamp();
	GameRegistry.registerBlock(NCBlocks.tritiumLamp, ItemBlockDecor.TritiumLamp.class, "tritiumLamp");
	NCBlocks.glowingMushroom = new BlockGlowingMushroom();
	GameRegistry.registerBlock(NCBlocks.glowingMushroom, ItemBlockDecor.GlowingMushroom.class, "glowingMushroom");
	NCBlocks.glowingMushroomBlock = new BlockHugeGlowingMushroom();
	GameRegistry.registerBlock(NCBlocks.glowingMushroomBlock, "glowingMushroomBlock");
	NCBlocks.dryEarth = new BlockDryEarth();
	GameRegistry.registerBlock(NCBlocks.dryEarth, ItemBlockDecor.DryEarth.class, "dryEarth");
	NCBlocks.wastelandPortal = new BlockPortalWasteland();
	GameRegistry.registerBlock(NCBlocks.wastelandPortal, "wastelandPortal");
	NCBlocks.wastelandEarth = new BlockWastelandEarth();
	GameRegistry.registerBlock(NCBlocks.wastelandEarth, "wastelandEarth");
	NCBlocks.nitrogenCollector = new BlockPassiveGenerator(BlockPassiveGenerator.Type.NITROGEN, 1).setBlockName("nitrogenCollector");
	GameRegistry.registerBlock(NCBlocks.nitrogenCollector, ItemBlockPassiveGenerator.Nitrogen.class, "nitrogenCollector");
	NCBlocks.nitrogenCollectorCompact = new BlockPassiveGenerator(BlockPassiveGenerator.Type.NITROGEN, 8).setBlockName("nitrogenCollectorCompact");
	GameRegistry.registerBlock(NCBlocks.nitrogenCollectorCompact, ItemBlockPassiveGenerator.Nitrogen.class, "nitrogenCollectorCompact");
	NCBlocks.nitrogenCollectorDense = new BlockPassiveGenerator(BlockPassiveGenerator.Type.NITROGEN, 64).setBlockName("nitrogenCollectorDense");
	GameRegistry.registerBlock(NCBlocks.nitrogenCollectorDense, ItemBlockPassiveGenerator.Nitrogen.class, "nitrogenCollectorDense");
	// Сборщики аргона и неона: газы давления инфильтратора с эффективностью 0,9
	// (в апстримном списке nitrogen@0.8, argon@0.9, neon@0.9, helium@1.0).
	NCBlocks.argonCollector = new BlockPassiveGenerator(BlockPassiveGenerator.Type.ARGON, 1).setBlockName("argonCollector");
	GameRegistry.registerBlock(NCBlocks.argonCollector, ItemBlockPassiveGenerator.Argon.class, "argonCollector");
	NCBlocks.argonCollectorCompact = new BlockPassiveGenerator(BlockPassiveGenerator.Type.ARGON, 8).setBlockName("argonCollectorCompact");
	GameRegistry.registerBlock(NCBlocks.argonCollectorCompact, ItemBlockPassiveGenerator.Argon.class, "argonCollectorCompact");
	NCBlocks.argonCollectorDense = new BlockPassiveGenerator(BlockPassiveGenerator.Type.ARGON, 64).setBlockName("argonCollectorDense");
	GameRegistry.registerBlock(NCBlocks.argonCollectorDense, ItemBlockPassiveGenerator.Argon.class, "argonCollectorDense");
	NCBlocks.neonCollector = new BlockPassiveGenerator(BlockPassiveGenerator.Type.NEON, 1).setBlockName("neonCollector");
	GameRegistry.registerBlock(NCBlocks.neonCollector, ItemBlockPassiveGenerator.Neon.class, "neonCollector");
	NCBlocks.neonCollectorCompact = new BlockPassiveGenerator(BlockPassiveGenerator.Type.NEON, 8).setBlockName("neonCollectorCompact");
	GameRegistry.registerBlock(NCBlocks.neonCollectorCompact, ItemBlockPassiveGenerator.Neon.class, "neonCollectorCompact");
	NCBlocks.neonCollectorDense = new BlockPassiveGenerator(BlockPassiveGenerator.Type.NEON, 64).setBlockName("neonCollectorDense");
	GameRegistry.registerBlock(NCBlocks.neonCollectorDense, ItemBlockPassiveGenerator.Neon.class, "neonCollectorDense");

	// Одноблочные механизмы 2.19d: буфер, мусорка, интерфейс машины, активный охладитель
	NCBlocks.buffer = new BlockSimpleMachine("buffer", net.minecraft.block.material.Material.iron, TileBuffer.class).setBlockName("buffer");
	GameRegistry.registerBlock(NCBlocks.buffer, ItemBlockSimpleMachine.Buffer.class, "buffer");
	NCBlocks.bin = new BlockSimpleMachine("bin", net.minecraft.block.material.Material.iron, TileBin.class).setBlockName("bin");
	GameRegistry.registerBlock(NCBlocks.bin, ItemBlockSimpleMachine.Bin.class, "bin");
	NCBlocks.machineInterface = new BlockSimpleMachine("machineInterface", net.minecraft.block.material.Material.iron, TileMachineInterface.class).setBlockName("machineInterface");
	GameRegistry.registerBlock(NCBlocks.machineInterface, ItemBlockSimpleMachine.MachineInterface.class, "machineInterface");
	NCBlocks.activeCooler = new BlockSimpleMachine("activeCooler", net.minecraft.block.material.Material.iron, TileActiveCooler.class).setBlockName("activeCooler");
	GameRegistry.registerBlock(NCBlocks.activeCooler, ItemBlockSimpleMachine.ActiveCooler.class, "activeCooler");

	// Connected 1.12.2o distributor network: input, output and capacity parts.
	NCBlocks.distributorBuffer = new BlockDistributorPart("buffer", TileDistributorBuffer.class).setBlockName("distributorBuffer");
	GameRegistry.registerBlock(NCBlocks.distributorBuffer, ItemBlockMultiblockPart.class, "distributorBuffer", "nc.tooltip.distributor_buffer");
	NCBlocks.distributorInlet = new BlockDistributorPart("inlet", TileDistributorInlet.class).setBlockName("distributorInlet");
	GameRegistry.registerBlock(NCBlocks.distributorInlet, ItemBlockMultiblockPart.class, "distributorInlet", "nc.tooltip.distributor_inlet");
	NCBlocks.distributorOutlet = new BlockDistributorPart("outlet", TileDistributorOutlet.class).setBlockName("distributorOutlet");
	GameRegistry.registerBlock(NCBlocks.distributorOutlet, ItemBlockMultiblockPart.class, "distributorOutlet", "nc.tooltip.distributor_outlet");

	NCBlocks.steamGenerator = new BlockSteamGenerator().setBlockName("steamGenerator").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(5.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.steamGenerator, ItemBlockSteamGenerator.class, "steamGenerator");
	NCBlocks.steamDecompressor = new BlockSteamDecompressor().setBlockName("steamDecompressor").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(5.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.steamDecompressor, ItemBlockSteamDecompressor.class, "steamDecompressor");
	NCBlocks.denseSteamDecompressor = new BlockDenseSteamDecompressor().setBlockName("denseSteamDecompressor").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(5.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.denseSteamDecompressor, ItemBlockDenseSteamDecompressor.class, "denseSteamDecompressor");
	
	NCBlocks.fuelReprocessorIdle = new BlockFuelReprocessor(false).setBlockName("fuelReprocessorIdle").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.fuelReprocessorIdle, ItemBlockFuelReprocessor.class, "fuelReprocessorIdle");
	NCBlocks.fuelReprocessorActive = new BlockFuelReprocessor(true).setBlockName("fuelReprocessorActive").setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.fuelReprocessorActive, ItemBlockFuelReprocessor.class, "fuelReprocessorActive");
	NCBlocks.extractorIdle = new BlockExtractor(false).setBlockName("extractorIdle").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.extractorIdle, ItemBlockExtractor.class, "extractorIdle");
	NCBlocks.extractorActive = new BlockExtractor(true).setBlockName("extractorActive").setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.extractorActive, ItemBlockExtractor.class, "extractorActive");

	NCBlocks.electromagnetSupercoolerIdle = new BlockElectromagnetSupercooler(false).setBlockName("electromagnetSupercoolerIdle").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(8.0F).setHardness(3.0F);
	GameRegistry.registerBlock(NCBlocks.electromagnetSupercoolerIdle, ItemBlockElectromagnetSupercooler.class, "electromagnetSupercoolerIdle");
	NCBlocks.electromagnetSupercoolerActive = new BlockElectromagnetSupercooler(true).setBlockName("electromagnetSupercoolerActive").setStepSound(Block.soundTypeMetal).setResistance(8.0F).setHardness(3.0F);
	GameRegistry.registerBlock(NCBlocks.electromagnetSupercoolerActive, ItemBlockElectromagnetSupercooler.class, "electromagnetSupercoolerActive");

	NCBlocks.blockIce = new BlockIce();
	GameRegistry.registerBlock(NCBlocks.blockIce, "blockIce");
	NCBlocks.supercoldIce = new BlockSupercoldIce();
	GameRegistry.registerBlock(NCBlocks.supercoldIce, "supercoldIce");
	NCBlocks.heavyWaterModerator = new BlockHeavyWaterModerator();
	GameRegistry.registerBlock(NCBlocks.heavyWaterModerator, "heavyWaterModerator");
	// Дверь реактора: блок ставит предмет (у дверей 1.7.10 нет своего item-а)
	NCBlocks.reactorDoor = new BlockReactorDoor().setBlockName("reactorDoor");
	new ItemBlockReactorDoor(NCBlocks.reactorDoor);
	GameRegistry.registerItem(ItemBlockReactorDoor.instance, "reactorDoor");
	NCBlocks.reactorTrapdoor = new BlockReactorTrapdoor().setBlockName("reactorTrapdoor");
	GameRegistry.registerBlock(NCBlocks.reactorTrapdoor, "reactorTrapdoor");

	// Блоки обеднённого топлива: сжатая форма отработавших изотопов
	NCBlocks.blockDepletedThorium = new BlockDepletedFuel("blockDepletedThorium").setBlockName("blockDepletedThorium");
	GameRegistry.registerBlock(NCBlocks.blockDepletedThorium, ItemBlockDepletedFuel.class, "blockDepletedThorium");
	NCBlocks.blockDepletedUranium = new BlockDepletedFuel("blockDepletedUranium").setBlockName("blockDepletedUranium");
	GameRegistry.registerBlock(NCBlocks.blockDepletedUranium, ItemBlockDepletedFuel.class, "blockDepletedUranium");
	NCBlocks.blockDepletedNeptunium = new BlockDepletedFuel("blockDepletedNeptunium").setBlockName("blockDepletedNeptunium");
	GameRegistry.registerBlock(NCBlocks.blockDepletedNeptunium, ItemBlockDepletedFuel.class, "blockDepletedNeptunium");
	NCBlocks.blockDepletedPlutonium = new BlockDepletedFuel("blockDepletedPlutonium").setBlockName("blockDepletedPlutonium");
	GameRegistry.registerBlock(NCBlocks.blockDepletedPlutonium, ItemBlockDepletedFuel.class, "blockDepletedPlutonium");
	NCBlocks.blockDepletedAmericium = new BlockDepletedFuel("blockDepletedAmericium").setBlockName("blockDepletedAmericium");
	GameRegistry.registerBlock(NCBlocks.blockDepletedAmericium, ItemBlockDepletedFuel.class, "blockDepletedAmericium");
	NCBlocks.blockDepletedCurium = new BlockDepletedFuel("blockDepletedCurium").setBlockName("blockDepletedCurium");
	GameRegistry.registerBlock(NCBlocks.blockDepletedCurium, ItemBlockDepletedFuel.class, "blockDepletedCurium");
	NCBlocks.blockDepletedBerkelium = new BlockDepletedFuel("blockDepletedBerkelium").setBlockName("blockDepletedBerkelium");
	GameRegistry.registerBlock(NCBlocks.blockDepletedBerkelium, ItemBlockDepletedFuel.class, "blockDepletedBerkelium");
	NCBlocks.blockDepletedCalifornium = new BlockDepletedFuel("blockDepletedCalifornium").setBlockName("blockDepletedCalifornium");
	GameRegistry.registerBlock(NCBlocks.blockDepletedCalifornium, ItemBlockDepletedFuel.class, "blockDepletedCalifornium");

	NCBlocks.nuke = new BlockNuke().setBlockName("nuke").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeCloth).setHardness(0.0F);
	GameRegistry.registerBlock(NCBlocks.nuke, ItemBlockNuke.class, "nuke");
	NCBlocks.nukeE = new BlockNukeExploding().setBlockName("nukeE").setStepSound(Block.soundTypeCloth).setHardness(0.0F);
	GameRegistry.registerBlock(NCBlocks.nukeE, ItemBlockNuke.class, "nukeE");
	
	NCBlocks.antimatterBomb = new BlockAntimatterBomb().setBlockName("antimatterBomb").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeCloth).setHardness(0.0F);
	GameRegistry.registerBlock(NCBlocks.antimatterBomb, ItemBlockAntimatterBomb.class, "antimatterBomb");
	NCBlocks.antimatterBombE = new BlockAntimatterBombExploding().setBlockName("antimatterBombE").setStepSound(Block.soundTypeCloth).setHardness(0.0F);
	GameRegistry.registerBlock(NCBlocks.antimatterBombE, ItemBlockAntimatterBomb.class, "antimatterBombE");
	
	NCBlocks.EMP = new BlockEMP().setBlockName("EMP").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeCloth).setHardness(0.0F);
	GameRegistry.registerBlock(NCBlocks.EMP, ItemBlockEMP.class, "EMP");
	NCBlocks.EMPE = new BlockEMPExploding().setBlockName("EMPE").setStepSound(Block.soundTypeCloth).setHardness(0.0F);
	GameRegistry.registerBlock(NCBlocks.EMPE, ItemBlockEMP.class, "EMPE");
		
		// Tile Entity
	GameRegistry.registerTileEntity(TileNuclearFurnace.class, "nuclearFurnaceNC");
	GameRegistry.registerTileEntity(TileFurnace.class, "furnaceNC");
	GameRegistry.registerTileEntity(TileCrusher.class, "crusherNC");
	GameRegistry.registerTileEntity(TileElectricCrusher.class, "electricCrusherNC");
	GameRegistry.registerTileEntity(TileElectricFurnace.class, "electricFurnaceNC");
	GameRegistry.registerTileEntity(TileReactionGenerator.class, "reactionGeneratorNC");
	GameRegistry.registerTileEntity(TileSeparator.class, "separatorNC");
	GameRegistry.registerTileEntity(TileHastener.class, "hastenerNC");
	GameRegistry.registerTileEntity(TileMelter.class, "melterNC");
	GameRegistry.registerTileEntity(TileAlloyFurnace.class, "alloyFurnaceNC");
	GameRegistry.registerTileEntity(TileManufactory.class, "manufactoryNC");
	GameRegistry.registerTileEntity(TileRockCrusher.class, "rockCrusherNC");
	GameRegistry.registerTileEntity(TileCentrifuge.class, "centrifugeNC");
	GameRegistry.registerTileEntity(TileChemicalReactor.class, "chemicalReactorNC");
	GameRegistry.registerTileEntity(TileSaltMixer.class, "saltMixerNC");
	GameRegistry.registerTileEntity(TileSupercoolerProcessor.class, "supercoolerProcessorNC");
	GameRegistry.registerTileEntity(TileFuelReprocessor.class, "fuelReprocessorNC");
	GameRegistry.registerTileEntity(TileExtractor.class, "extractorNC");
	GameRegistry.registerTileEntity(TileIngotFormer.class, "ingotFormerNC");
	GameRegistry.registerTileEntity(TilePressurizer.class, "pressurizerNC");
	GameRegistry.registerTileEntity(TileCrystallizer.class, "crystallizerNC");
	GameRegistry.registerTileEntity(TileInfuser.class, "infuserNC");
	GameRegistry.registerTileEntity(TileDecayGenerator.class, "decayGeneratorNC");
	GameRegistry.registerTileEntity(TileFluidExtractor.class, "fluidExtractorNC");
	GameRegistry.registerTileEntity(TileDissolver.class, "dissolverNC");
	GameRegistry.registerTileEntity(TileEnricher.class, "enricherNC");
	GameRegistry.registerTileEntity(TileHeatExchanger.class, "heatExchangerNC");
	GameRegistry.registerTileEntity(nc.tile.multiblock.TileTurbine.class, "turbineMultiblockNC");
	GameRegistry.registerTileEntity(nc.tile.multiblock.TileSaltFission.class, "saltFissionNC");
	GameRegistry.registerTileEntity(nc.tile.multiblock.TileSolidFission.class, "solidFissionNC");
	GameRegistry.registerTileEntity(nc.tile.multiblock.TilePebbleFission.class, "pebbleFissionNC");
	GameRegistry.registerTileEntity(nc.tile.multiblock.TilePebbleFissionChamber.class, "pebbleFissionChamberNC");
	GameRegistry.registerTileEntity(nc.tile.multiblock.TilePebbleFissionCooler.class, "pebbleFissionCoolerNC");
	GameRegistry.registerTileEntity(nc.tile.multiblock.TileCondenser.class, "condenserNC");
	// Наборы рецептов машин строятся в NuclearCraft.init(), после того как
	// OreDictionary заполнен своими слитками и пылью: в preInit рецепты на
	// собственные материалы молча пропускались как «нет руды».
	GameRegistry.registerTileEntity(TileCollector.class, "collectorNC");
	GameRegistry.registerTileEntity(TileElectrolyser.class, "electrolyserNC");
	GameRegistry.registerTileEntity(TileFissionReactor.class, "fissionReactorGraphiteNC");
	GameRegistry.registerTileEntity(TileFissionReactorSteam.class, "fissionReactorSteamNC");
	GameRegistry.registerTileEntity(TileNuclearWorkspace.class, "nuclearWorkspaceNC");
	GameRegistry.registerTileEntity(TileFusionReactor.class, "fusionReactorNC");
	GameRegistry.registerTileEntity(TileFusionReactorSteam.class, "fusionReactorSteamNC");
	GameRegistry.registerTileEntity(TileTubing1.class, "TEtubing1NC");
	GameRegistry.registerTileEntity(TileTubing2.class, "TEtubing2NC");
	GameRegistry.registerTileEntity(TileRTG.class, "RTGNC");
	GameRegistry.registerTileEntity(TileAmRTG.class, "AmRTGNC");
	GameRegistry.registerTileEntity(TileCfRTG.class, "CfRTGNC");
	GameRegistry.registerTileEntity(TileWRTG.class, "WRTGNC");
	GameRegistry.registerTileEntity(TileSteamGenerator.class, "steamGeneratorNC");
	GameRegistry.registerTileEntity(TileScrubber.class, "scrubberNC");
	GameRegistry.registerTileEntity(TilePassiveGenerator.class, "passiveGeneratorNC");
	GameRegistry.registerTileEntity(TileBuffer.class, "bufferNC");
	GameRegistry.registerTileEntity(TileBin.class, "binNC");
	GameRegistry.registerTileEntity(TileMachineInterface.class, "machineInterfaceNC");
	GameRegistry.registerTileEntity(TileActiveCooler.class, "activeCoolerNC");
	GameRegistry.registerTileEntity(TileDistributorBuffer.class, "distributorBufferNC");
	GameRegistry.registerTileEntity(TileDistributorInlet.class, "distributorInletNC");
	GameRegistry.registerTileEntity(TileDistributorOutlet.class, "distributorOutletNC");
	GameRegistry.registerTileEntity(TileSteamDecompressor.class, "steamDecompressorNC");
	GameRegistry.registerTileEntity(TileDenseSteamDecompressor.class, "denseSteamDecompressorNC");
	GameRegistry.registerTileEntity(TileFusionReactorBlock.class, "fusionReactorBlockNC");
	GameRegistry.registerTileEntity(TileFusionReactorBlockTop.class, "fusionReactorBlockTopNC");
	GameRegistry.registerTileEntity(TileFusionReactorSteamBlock.class, "fusionReactorSteamBlockNC");
	GameRegistry.registerTileEntity(TileFusionReactorSteamBlockTop.class, "fusionReactorSteamBlockTopNC");
	GameRegistry.registerTileEntity(TileOxidiser.class, "oxidiserNC");
	GameRegistry.registerTileEntity(TileIoniser.class, "ioniserNC");
	GameRegistry.registerTileEntity(TileIrradiator.class, "irradiatorNC");
	GameRegistry.registerTileEntity(TileCooler.class, "coolerNC");
	GameRegistry.registerTileEntity(TileAssembler.class, "assemblerNC");
	GameRegistry.registerTileEntity(TileFactory.class, "factoryNC");
	GameRegistry.registerTileEntity(TileHeliumExtractor.class, "heliumExtractorNC");
	GameRegistry.registerTileEntity(TileRecycler.class, "recyclerNC");
	GameRegistry.registerTileEntity(TileSolarPanel.class, "solarPanelNC");
	
	GameRegistry.registerTileEntity(TileElectromagnet.class, "electromagnetNC");
	GameRegistry.registerTileEntity(TileSuperElectromagnet.class, "superElectromagnetNC");
	GameRegistry.registerTileEntity(TileSupercooler.class, "supercoolerNC");
	GameRegistry.registerTileEntity(TileSynchrotron.class, "synchrotronNC");
	
	GameRegistry.registerTileEntity(TileLithiumIonBattery.class, "lithiumIonBatteryBlockNC");
	GameRegistry.registerTileEntity(TileVoltaicPile.class, "voltaicPileNC");
	GameRegistry.registerTileEntity(TileSolarPanelAdvanced.class, "solarPanelAdvancedNC");
	GameRegistry.registerTileEntity(TileSolarPanelDU.class, "solarPanelDUNC");
	GameRegistry.registerTileEntity(TileSolarPanelElite.class, "solarPanelEliteNC");
	GameRegistry.registerTileEntity(TileLithiumIonBatteryAdvanced.class, "lithiumIonBatteryAdvancedNC");
	GameRegistry.registerTileEntity(TileLithiumIonBatteryDU.class, "lithiumIonBatteryDUNC");
	GameRegistry.registerTileEntity(TileLithiumIonBatteryElite.class, "lithiumIonBatteryEliteNC");
	GameRegistry.registerTileEntity(TileVoltaicPileAdvanced.class, "voltaicPileAdvancedNC");
	GameRegistry.registerTileEntity(TileVoltaicPileDU.class, "voltaicPileDUNC");
	GameRegistry.registerTileEntity(TileVoltaicPileElite.class, "voltaicPileEliteNC");
	
	GameRegistry.registerTileEntity(TileSimpleQuantum.class, "simpleQuantumNC");
	GameRegistry.registerTileEntity(TileQuantumComputer.class, "quantumComputerNC");
	GameRegistry.registerTileEntity(TileElectromagnetSupercooler.class, "electromagnetSupercoolerNC");
	
	// Item Registry
	GameRegistry.registerItem(NCItems.fuel = new ItemFuel(), "fuel");
	GameRegistry.registerItem(NCItems.material = new ItemMaterial(), "material");
	GameRegistry.registerItem(NCItems.configurationBlueprint = new ItemConfigurationBlueprint(false), "configuration_blueprint");
	GameRegistry.registerItem(new ItemConfigurationBlueprint(true), "configuration_blueprint_empty");
	GameRegistry.registerItem(NCItems.alloy = new ItemAlloy(), "alloy");
	GameRegistry.registerItem(NCItems.compound = new ItemCompound(), "compound");
	GameRegistry.registerItem(NCItems.radaway = new ItemRadAway(), "radaway");
	GameRegistry.registerItem(NCItems.radawaySlow = new ItemRadAwaySlow(), "radawaySlow");

	// --- Вёдра жидкостей 2.19d ---
	NCItems.bucketAcid = new ItemBucketNC(NCBlocks.blockAcid).setUnlocalizedName("bucket_acid").setCreativeTab(NuclearCraft.tabNC);
	GameRegistry.registerItem(NCItems.bucketAcid, "bucket_acid");
	NCItems.bucketCorrosiveAcid = new ItemBucketNC(NCBlocks.blockCorrosiveAcid).setUnlocalizedName("bucket_corrosiveAcid").setCreativeTab(NuclearCraft.tabNC);
	GameRegistry.registerItem(NCItems.bucketCorrosiveAcid, "bucket_corrosiveAcid");
	NCItems.bucketChocolate = new ItemBucketNC(NCBlocks.blockChocolate).setUnlocalizedName("bucket_chocolate").setCreativeTab(NuclearCraft.tabNC);
	GameRegistry.registerItem(NCItems.bucketChocolate, "bucket_chocolate");
	NCItems.bucketUnsweetenedChocolate = new ItemBucketNC(NCBlocks.blockUnsweetenedChocolate).setUnlocalizedName("bucket_unsweetenedChocolate").setCreativeTab(NuclearCraft.tabNC);
	GameRegistry.registerItem(NCItems.bucketUnsweetenedChocolate, "bucket_unsweetenedChocolate");
	NCItems.bucketCoolant = new ItemBucketNC(NCBlocks.blockCoolant).setUnlocalizedName("bucket_coolant").setCreativeTab(NuclearCraft.tabNC);
	GameRegistry.registerItem(NCItems.bucketCoolant, "bucket_coolant");
	NCItems.bucketHotCoolant = new ItemBucketNC(NCBlocks.blockHotCoolant).setUnlocalizedName("bucket_hotCoolant").setCreativeTab(NuclearCraft.tabNC);
	GameRegistry.registerItem(NCItems.bucketHotCoolant, "bucket_hotCoolant");
	NCItems.bucketCorium = new ItemBucketNC(NCBlocks.blockCorium).setUnlocalizedName("bucket_corium").setCreativeTab(NuclearCraft.tabNC);
	GameRegistry.registerItem(NCItems.bucketCorium, "bucket_corium");
	NCItems.bucketCryotheum = new ItemBucketNC(NCBlocks.blockCryotheum).setUnlocalizedName("bucket_cryotheum").setCreativeTab(NuclearCraft.tabNC);
	GameRegistry.registerItem(NCItems.bucketCryotheum, "bucket_cryotheum");
	NCItems.bucketFissionFuel = new ItemBucketNC(NCBlocks.blockFissionFuel).setUnlocalizedName("bucket_fissionFuel").setCreativeTab(NuclearCraft.tabNC);
	GameRegistry.registerItem(NCItems.bucketFissionFuel, "bucket_fissionFuel");
	NCItems.bucketFlammable = new ItemBucketNC(NCBlocks.blockFlammable).setUnlocalizedName("bucket_flammable").setCreativeTab(NuclearCraft.tabNC);
	GameRegistry.registerItem(NCItems.bucketFlammable, "bucket_flammable");
	NCItems.bucketGlowstone = new ItemBucketNC(NCBlocks.blockGlowstone).setUnlocalizedName("bucket_glowstone").setCreativeTab(NuclearCraft.tabNC);
	GameRegistry.registerItem(NCItems.bucketGlowstone, "bucket_glowstone");
	NCItems.bucketHotGas = new ItemBucketNC(NCBlocks.blockHotGas).setUnlocalizedName("bucket_hotGas").setCreativeTab(NuclearCraft.tabNC);
	GameRegistry.registerItem(NCItems.bucketHotGas, "bucket_hotGas");
	NCItems.bucketMolten = new ItemBucketNC(NCBlocks.blockMolten).setUnlocalizedName("bucket_molten").setCreativeTab(NuclearCraft.tabNC);
	GameRegistry.registerItem(NCItems.bucketMolten, "bucket_molten");
	NCItems.bucketSaltSolution = new ItemBucketNC(NCBlocks.blockSaltSolution).setUnlocalizedName("bucket_saltSolution").setCreativeTab(NuclearCraft.tabNC);
	GameRegistry.registerItem(NCItems.bucketSaltSolution, "bucket_saltSolution");
	NCItems.bucketHeavyWater = new ItemBucketNC(NCBlocks.blockHeavyWater).setUnlocalizedName("bucket_heavyWater").setCreativeTab(NuclearCraft.tabNC);
	GameRegistry.registerItem(NCItems.bucketHeavyWater, "bucket_heavyWater");
	NCItems.bucketLightWater = new ItemBucketNC(NCBlocks.blockLightWater).setUnlocalizedName("bucket_lightWater").setCreativeTab(NuclearCraft.tabNC);
	GameRegistry.registerItem(NCItems.bucketLightWater, "bucket_lightWater");
	NCItems.bucketSemiHeavyWater = new ItemBucketNC(NCBlocks.blockSemiHeavyWater).setUnlocalizedName("bucket_semiHeavyWater").setCreativeTab(NuclearCraft.tabNC);
	GameRegistry.registerItem(NCItems.bucketSemiHeavyWater, "bucket_semiHeavyWater");
	NCItems.bucketHydrogenSulfide = new ItemBucketNC(NCBlocks.blockHydrogenSulfide).setUnlocalizedName("bucket_hydrogenSulfide").setCreativeTab(NuclearCraft.tabNC);
	GameRegistry.registerItem(NCItems.bucketHydrogenSulfide, "bucket_hydrogenSulfide");
	NCItems.bucketDepletedHydrogenSulfide = new ItemBucketNC(NCBlocks.blockDepletedHydrogenSulfide).setUnlocalizedName("bucket_depletedHydrogenSulfide").setCreativeTab(NuclearCraft.tabNC);
	GameRegistry.registerItem(NCItems.bucketDepletedHydrogenSulfide, "bucket_depletedHydrogenSulfide");
	NCItems.bucketSugar = new ItemBucketNC(NCBlocks.blockSugar).setUnlocalizedName("bucket_sugar").setCreativeTab(NuclearCraft.tabNC);
	GameRegistry.registerItem(NCItems.bucketSugar, "bucket_sugar");
	NCItems.bucketSulfuricAcid = new ItemBucketNC(NCBlocks.blockSulfuricAcid).setUnlocalizedName("bucket_sulfuricAcid").setCreativeTab(NuclearCraft.tabNC);
	GameRegistry.registerItem(NCItems.bucketSulfuricAcid, "bucket_sulfuricAcid");
	NCItems.bucketSulfurDioxide = new ItemBucketNC(NCBlocks.blockSulfurDioxide).setUnlocalizedName("bucket_sulfurDioxide").setCreativeTab(NuclearCraft.tabNC);
	GameRegistry.registerItem(NCItems.bucketSulfurDioxide, "bucket_sulfurDioxide");
	NCItems.bucketSulfurTrioxide = new ItemBucketNC(NCBlocks.blockSulfurTrioxide).setUnlocalizedName("bucket_sulfurTrioxide").setCreativeTab(NuclearCraft.tabNC);
	GameRegistry.registerItem(NCItems.bucketSulfurTrioxide, "bucket_sulfurTrioxide");
	NCItems.bucketOleum = new ItemBucketNC(NCBlocks.blockOleum).setUnlocalizedName("bucket_oleum").setCreativeTab(NuclearCraft.tabNC);
	GameRegistry.registerItem(NCItems.bucketOleum, "bucket_oleum");
	NCItems.bucketHydrofluoricAcid = new ItemBucketNC(NCBlocks.blockHydrofluoricAcid).setUnlocalizedName("bucket_hydrofluoricAcid").setCreativeTab(NuclearCraft.tabNC);
	GameRegistry.registerItem(NCItems.bucketHydrofluoricAcid, "bucket_hydrofluoricAcid");
	NCItems.bucketIronSulfate = new ItemBucketNC(NCBlocks.blockIronSulfate).setUnlocalizedName("bucket_ironSulfate").setCreativeTab(NuclearCraft.tabNC);
	GameRegistry.registerItem(NCItems.bucketIronSulfate, "bucket_ironSulfate");
	NCItems.bucketCopperSulfate = new ItemBucketNC(NCBlocks.blockCopperSulfate).setUnlocalizedName("bucket_copperSulfate").setCreativeTab(NuclearCraft.tabNC);
	GameRegistry.registerItem(NCItems.bucketCopperSulfate, "bucket_copperSulfate");
	NCItems.bucketSodiumSulfate = new ItemBucketNC(NCBlocks.blockSodiumSulfate).setUnlocalizedName("bucket_sodiumSulfate").setCreativeTab(NuclearCraft.tabNC);
	GameRegistry.registerItem(NCItems.bucketSodiumSulfate, "bucket_sodiumSulfate");
	NCItems.bucketPotassiumSulfate = new ItemBucketNC(NCBlocks.blockPotassiumSulfate).setUnlocalizedName("bucket_potassiumSulfate").setCreativeTab(NuclearCraft.tabNC);
	GameRegistry.registerItem(NCItems.bucketPotassiumSulfate, "bucket_potassiumSulfate");
	NCItems.bucketArgon = new ItemBucketNC(NCBlocks.blockArgon).setUnlocalizedName("bucket_argon").setCreativeTab(NuclearCraft.tabNC);
	GameRegistry.registerItem(NCItems.bucketArgon, "bucket_argon");
	NCItems.bucketNeon = new ItemBucketNC(NCBlocks.blockNeon).setUnlocalizedName("bucket_neon").setCreativeTab(NuclearCraft.tabNC);
	GameRegistry.registerItem(NCItems.bucketNeon, "bucket_neon");
	if (NCBlocks.blockHeliumGas != null) {
		NCItems.bucketHelium = new ItemBucketNC(NCBlocks.blockHeliumGas).setUnlocalizedName("bucket_helium").setCreativeTab(NuclearCraft.tabNC);
		GameRegistry.registerItem(NCItems.bucketHelium, "bucket_helium");
	}
	if (NCBlocks.blockNitrogen != null) {
		NCItems.bucketNitrogen = new ItemBucketNC(NCBlocks.blockNitrogen).setUnlocalizedName("bucket_nitrogen").setCreativeTab(NuclearCraft.tabNC);
		GameRegistry.registerItem(NCItems.bucketNitrogen, "bucket_nitrogen");
	}
	NCItems.bucketLiquidHelium = new ItemBucketNC(NCBlocks.blockHelium).setUnlocalizedName("bucket_liquidHelium").setCreativeTab(NuclearCraft.tabNC);
	GameRegistry.registerItem(NCItems.bucketLiquidHelium, "bucket_liquidHelium");
	if (NCBlocks.blockLiquidNitrogen != null) {
		NCItems.bucketLiquidNitrogen = new ItemBucketNC(NCBlocks.blockLiquidNitrogen).setUnlocalizedName("bucket_liquidNitrogen").setCreativeTab(NuclearCraft.tabNC);
		GameRegistry.registerItem(NCItems.bucketLiquidNitrogen, "bucket_liquidNitrogen");
	}
	// Every built-in bucket participates in the same Forge container API;
	// previously only a few special fluids had a filled/empty mapping.
	registerBucketContainer(NuclearCraft.acid, NCItems.bucketAcid);
	registerBucketContainer(NuclearCraft.corrosiveAcid, NCItems.bucketCorrosiveAcid);
	registerBucketContainer(NuclearCraft.chocolate, NCItems.bucketChocolate);
	registerBucketContainer(NuclearCraft.unsweetenedChocolate, NCItems.bucketUnsweetenedChocolate);
	registerBucketContainer(NuclearCraft.coolant, NCItems.bucketCoolant);
	registerBucketContainer(NuclearCraft.hotCoolant, NCItems.bucketHotCoolant);
	registerBucketContainer(NuclearCraft.corium, NCItems.bucketCorium);
	registerBucketContainer(NuclearCraft.cryotheum, NCItems.bucketCryotheum);
	registerBucketContainer(NuclearCraft.fissionFuel, NCItems.bucketFissionFuel);
	registerBucketContainer(NuclearCraft.flammable, NCItems.bucketFlammable);
	registerBucketContainer(NuclearCraft.glowstone, NCItems.bucketGlowstone);
	registerBucketContainer(NuclearCraft.hotGas, NCItems.bucketHotGas);
	registerBucketContainer(NuclearCraft.molten, NCItems.bucketMolten);
	registerBucketContainer(NuclearCraft.saltSolution, NCItems.bucketSaltSolution);
	registerBucketContainer(NuclearCraft.heavyWater, NCItems.bucketHeavyWater);
	registerBucketContainer(NuclearCraft.lightWater, NCItems.bucketLightWater);
	registerBucketContainer(NuclearCraft.semiHeavyWater, NCItems.bucketSemiHeavyWater);
	registerBucketContainer(NuclearCraft.hydrogenSulfide, NCItems.bucketHydrogenSulfide);
	registerBucketContainer(NuclearCraft.depletedHydrogenSulfide, NCItems.bucketDepletedHydrogenSulfide);
	registerBucketContainer(NuclearCraft.sugar, NCItems.bucketSugar);
	registerBucketContainer(NuclearCraft.sulfuricAcid, NCItems.bucketSulfuricAcid);
	registerBucketContainer(NuclearCraft.sulfurDioxide, NCItems.bucketSulfurDioxide);
	registerBucketContainer(NuclearCraft.sulfurTrioxide, NCItems.bucketSulfurTrioxide);
	registerBucketContainer(NuclearCraft.oleum, NCItems.bucketOleum);
	registerBucketContainer(NuclearCraft.hydrofluoricAcid, NCItems.bucketHydrofluoricAcid);
	registerBucketContainer(NuclearCraft.ironSulfate, NCItems.bucketIronSulfate);
	registerBucketContainer(NuclearCraft.copperSulfate, NCItems.bucketCopperSulfate);
	registerBucketContainer(NuclearCraft.sodiumSulfate, NCItems.bucketSodiumSulfate);
	registerBucketContainer(NuclearCraft.potassiumSulfate, NCItems.bucketPotassiumSulfate);
	registerBucketContainer(NuclearCraft.argon, NCItems.bucketArgon);
	registerBucketContainer(NuclearCraft.neon, NCItems.bucketNeon);
	registerBucketContainer(NuclearCraft.helium, NCItems.bucketHelium);
	registerBucketContainer(NuclearCraft.nitrogen, NCItems.bucketNitrogen);
	registerBucketContainer(NuclearCraft.liquidHelium, NCItems.bucketLiquidHelium);
	registerBucketContainer(NuclearCraft.liquidNitrogen, NCItems.bucketLiquidNitrogen);
	EnricherFluids.registerBuckets();
	ProcessorFluids.registerBuckets();
	GameRegistry.registerItem(NCItems.lithiumIonCell = new ItemLithiumIonCell(), "lithiumIonCell");
	GameRegistry.registerItem(NCItems.geiger = new ItemGeigerCounter(), "geiger");
	GameRegistry.registerItem(NCItems.radX = new ItemRadX(), "radX");
	GameRegistry.registerItem(NCItems.parts = new ItemPart(), "parts");
	
	NCItems.dominoes = new ItemDominos(16, 1.4F, false, new PotionEffect[] {
		new PotionEffect(1, 600, 1), new PotionEffect(3, 600, 1)
	}, "dominoes", "Paul's favourite - he'll follow anyone", "he sees carrying this in their hand...", "Restores 16 hunger.", "nc.tooltip.food.dominoes_effects");
	GameRegistry.registerItem(NCItems.dominoes, "dominoes");
	NCItems.boiledEgg = new ItemFoodNC(5, 0.6F, false, "boiledEgg", "A tasty snack that restores 5 hunger.");
	GameRegistry.registerItem(NCItems.boiledEgg, "boiledEgg");
	
	NCItems.ricecake = new ItemFoodNC(4, 0.4F, false, new PotionEffect[] {
		new PotionEffect(11, 300, 0)
	}, "ricecake", "A healthy meal, especially with fish. Restores 4 hunger.", "nc.tooltip.food.ricecake_effects");
	GameRegistry.registerItem(NCItems.ricecake, "ricecake");
	NCItems.fishAndRicecake = new ItemFoodNC(9, 1.0F, false, new PotionEffect[] {
		new PotionEffect(5, 300, 1), new PotionEffect(10, 300, 1), new PotionEffect(11, 300, 1)
	}, "fishAndRicecake", "At 8 in the morning he'll have fish and a ricecake, at 10 he'll have fish,", "at 12 he'll have fish and a ricecake, at 2 he'll have fish, at 4, just", "before he trains, he'll have fish and a ricecake, he'll train, he'll have", "his fish, he'll come home and have some more fish with a ricecake and then", "have some fish before he goes to bed.", "nc.tooltip.food.fish_and_ricecake_effects");
	GameRegistry.registerItem(NCItems.fishAndRicecake, "fishAndRicecake");
	NCItems.pikelet = new ItemFoodNC(6, 1.2F, false, new PotionEffect[] {
		new PotionEffect(1, 300, 0), new PotionEffect(3, 300, 0), new PotionEffect(13, 300, 0)
	}, "pikelet", "nc.tooltip.food.pikelet");
	GameRegistry.registerItem(NCItems.pikelet, "pikelet");
	NCItems.congressTart = new ItemFoodNC(8, 4.4F, false, new PotionEffect[] {
		new PotionEffect(5, 300, 1), new PotionEffect(12, 300, 1), new PotionEffect(22, 300, 1)
	}, "congressTart", "nc.tooltip.food.congress_tart");
	GameRegistry.registerItem(NCItems.congressTart, "congressTart");
	NCItems.fishALaFred = new ItemFoodNC(6, 0.8F, false, new PotionEffect[] {
		new PotionEffect(13, 300, 1), new PotionEffect(16, 300, 1), new PotionEffect(17, 300, 1)
	}, "fishALaFred", "nc.tooltip.food.fish_a_la_fred");
	GameRegistry.registerItem(NCItems.fishALaFred, "fishALaFred");
	// Выпечка и шоколад 2.19d: сначала ингредиенты, затем готовые блюда
	NCItems.flour = new ItemFoodNC(2, 0.2F, false, "flour", "nc.tooltip.food.flour");
	GameRegistry.registerItem(NCItems.flour, "flour");
	NCItems.gelatin = new ItemFoodNC(1, 0.1F, false, "gelatin", "nc.tooltip.food.gelatin");
	GameRegistry.registerItem(NCItems.gelatin, "gelatin");
	NCItems.grahamCracker = new ItemFoodNC(2, 0.3F, false, "grahamCracker", "nc.tooltip.food.graham_cracker");
	GameRegistry.registerItem(NCItems.grahamCracker, "grahamCracker");
	NCItems.marshmallow = new ItemFoodNC(2, 0.3F, false, new PotionEffect[] {
		new PotionEffect(1, 300, 0)
	}, "marshmallow", "nc.tooltip.food.marshmallow");
	GameRegistry.registerItem(NCItems.marshmallow, "marshmallow");
	NCItems.smore = new ItemFoodNC(6, 0.7F, false, new PotionEffect[] {
		new PotionEffect(1, 300, 1), new PotionEffect(3, 300, 1), new PotionEffect(22, 300, 1)
	}, "smore", "nc.tooltip.food.smore");
	GameRegistry.registerItem(NCItems.smore, "smore");
	NCItems.moreSmore = new ItemFoodNC(9, 1.0F, false, new PotionEffect[] {
		new PotionEffect(1, 300, 2), new PotionEffect(3, 300, 2), new PotionEffect(22, 300, 2)
	}, "moreSmore", "nc.tooltip.food.more_smore");
	GameRegistry.registerItem(NCItems.moreSmore, "moreSmore");
	NCItems.fourSmore = new ItemFoodNC(12, 1.4F, false, new PotionEffect[] {
		new PotionEffect(1, 300, 3), new PotionEffect(3, 300, 3), new PotionEffect(22, 300, 3)
	}, "fourSmore", "nc.tooltip.food.four_smore");
	GameRegistry.registerItem(NCItems.fourSmore, "fourSmore");
	NCItems.cocoaSolids = new ItemFoodNC(1, 0.1F, false, "cocoaSolids", "nc.tooltip.food.cocoa_solids");
	GameRegistry.registerItem(NCItems.cocoaSolids, "cocoaSolids");
	NCItems.cocoaButter = new ItemFoodNC(1, 0.1F, false, new PotionEffect[] {
		new PotionEffect(22, 300, 0)
	}, "cocoaButter", "nc.tooltip.food.cocoa_butter");
	GameRegistry.registerItem(NCItems.cocoaButter, "cocoaButter");
	NCItems.groundCocoaNibs = new ItemFoodNC(1, 0.1F, false, "groundCocoaNibs", "nc.tooltip.food.ground_cocoa_nibs");
	GameRegistry.registerItem(NCItems.groundCocoaNibs, "groundCocoaNibs");
	NCItems.roastedCocoaBeans = new ItemFoodNC(1, 0.1F, false, "roastedCocoaBeans", "nc.tooltip.food.roasted_cocoa_beans");
	GameRegistry.registerItem(NCItems.roastedCocoaBeans, "roastedCocoaBeans");
	NCItems.unsweetenedChocolate = new ItemFoodNC(3, 0.3F, false, new PotionEffect[] {
		new PotionEffect(3, 300, 0)
	}, "unsweetenedChocolate", "nc.tooltip.food.unsweetened_chocolate");
	GameRegistry.registerItem(NCItems.unsweetenedChocolate, "unsweetenedChocolate");
	NCItems.darkChocolate = new ItemFoodNC(5, 0.5F, false, new PotionEffect[] {
		new PotionEffect(1, 300, 0), new PotionEffect(3, 300, 0)
	}, "darkChocolate", "nc.tooltip.food.dark_chocolate");
	GameRegistry.registerItem(NCItems.darkChocolate, "darkChocolate");
	NCItems.milkChocolate = new ItemFoodNC(6, 0.7F, false, new PotionEffect[] {
		new PotionEffect(1, 300, 0), new PotionEffect(3, 300, 0), new PotionEffect(22, 300, 0)
	}, "milkChocolate", "nc.tooltip.food.milk_chocolate");
	GameRegistry.registerItem(NCItems.milkChocolate, "milkChocolate");
	
	NCItems.upgradeSpeed = new ItemUpgrade("upgradeSpeed", "Used to increase the speed of machines.", "Stacked upgrades increase the speed exponentially.").setMaxStackSize(8);
	GameRegistry.registerItem(NCItems.upgradeSpeed, "upgradeSpeed");
	NCItems.upgradeEnergy = new ItemUpgrade("upgradeEnergy", "Used to increase the energy efficiency of machines.", "Stacked upgrades increase the efficiency exponentially.").setMaxStackSize(8);
	GameRegistry.registerItem(NCItems.upgradeEnergy, "upgradeEnergy");

	// Пыль деления 2.19d: одиннадцать изотопов из FissionDustType.
	NCItems.fissionDust = new ItemFissionDust();
	GameRegistry.registerItem(NCItems.fissionDust, "fission_dust");
	
	NCItems.nuclearGrenade = new ItemNuclearGrenade("nuclearGrenade", "A VERY deadly bomb. It is highly recommended", "that this is kept off your hotbar while not", "about to be used.");
	GameRegistry.registerItem(NCItems.nuclearGrenade, "nuclearGrenade");
	NCItems.nuclearGrenadeThrown = new ItemNC("weapons", "nuclearGrenadeThrown", false);
	GameRegistry.registerItem(NCItems.nuclearGrenadeThrown, "nuclearGrenadeThrown");
	
	NCItems.portableEnderChest = new ItemEnderChest("portableEnderChest", "Portable access to your Ender Chest.").setMaxStackSize(1);
	GameRegistry.registerItem(NCItems.portableEnderChest, "portableEnderChest");
	
	// Tool Registry
	NCItems.bronzePickaxe = new NCPickaxe(Bronze, "bronzePickaxe", "Can be repaired in an Anvil using Bronze.");
	GameRegistry.registerItem(NCItems.bronzePickaxe, "bronzePickaxe");
	NCItems.bronzeShovel = new NCShovel(Bronze, "bronzeShovel", "Can be repaired in an Anvil using Bronze.");
	GameRegistry.registerItem(NCItems.bronzeShovel, "bronzeShovel");
	NCItems.bronzeAxe = new NCAxe(Bronze, "bronzeAxe", "Can be repaired in an Anvil using Bronze.");
	GameRegistry.registerItem(NCItems.bronzeAxe, "bronzeAxe");
	NCItems.bronzeHoe = new NCHoe(Bronze, "bronzeHoe", "Can be repaired in an Anvil using Bronze.");
	GameRegistry.registerItem(NCItems.bronzeHoe, "bronzeHoe");
	NCItems.bronzeSword = new NCSword(Bronze, "bronzeSword", "Can be repaired in an Anvil using Bronze.");
	GameRegistry.registerItem(NCItems.bronzeSword, "bronzeSword");
	
	NCItems.boronPickaxe = new NCPickaxe(Boron, "boronPickaxe", "Can be repaired in an Anvil using Boron.");
	GameRegistry.registerItem(NCItems.boronPickaxe, "boronPickaxe");
	NCItems.boronShovel = new NCShovel(Boron, "boronShovel", "Can be repaired in an Anvil using Boron.");
	GameRegistry.registerItem(NCItems.boronShovel, "boronShovel");
	NCItems.boronAxe = new NCAxe(Boron, "boronAxe", "Can be repaired in an Anvil using Boron.");
	GameRegistry.registerItem(NCItems.boronAxe, "boronAxe");
	NCItems.boronHoe = new NCHoe(Boron, "boronHoe", "Can be repaired in an Anvil using Boron.");
	GameRegistry.registerItem(NCItems.boronHoe, "boronHoe");
	NCItems.boronSword = new NCSword(Boron, "boronSword", "Can be repaired in an Anvil using Boron.");
	GameRegistry.registerItem(NCItems.boronSword, "boronSword");
	
	NCItems.toughAlloyPickaxe = new NCPickaxe(ToughAlloy, "toughAlloyPickaxe", "Can be repaired in an Anvil using Tough Alloy.");
	GameRegistry.registerItem(NCItems.toughAlloyPickaxe, "toughAlloyPickaxe");
	NCItems.toughAlloyShovel = new NCShovel(ToughAlloy, "toughAlloyShovel", "Can be repaired in an Anvil using Tough Alloy.");
	GameRegistry.registerItem(NCItems.toughAlloyShovel, "toughAlloyShovel");
	NCItems.toughAlloyAxe = new NCAxe(ToughAlloy, "toughAlloyAxe", "Can be repaired in an Anvil using Tough Alloy.");
	GameRegistry.registerItem(NCItems.toughAlloyAxe, "toughAlloyAxe");
	NCItems.toughAlloyHoe = new NCHoe(ToughAlloy, "toughAlloyHoe", "Can be repaired in an Anvil using Tough Alloy.");
	GameRegistry.registerItem(NCItems.toughAlloyHoe, "toughAlloyHoe");
	NCItems.toughAlloySword = new NCSword(ToughAlloy, "toughAlloySword", "Can be repaired in an Anvil using Tough Alloy.");
	GameRegistry.registerItem(NCItems.toughAlloySword, "toughAlloySword");
	// Мультиинструмент из 2.19d: тот же набор возможностей, что у пазеля,
	// но с текстурой и подсказкой отдельного предмета.
	NCItems.multitoolToughAlloy = new ItemMultitool(ToughAlloy, "multitoolToughAlloy", "A multitool that mines, chops, digs,", "tills and fights. Repaired with Tough Alloy.");
	GameRegistry.registerItem(NCItems.multitoolToughAlloy, "multitoolToughAlloy");
	NCItems.multitoolDU = new ItemMultitool(dU, "multitoolDU", "A multitool that mines, chops, digs,", "tills and fights. Repaired with Depleted Uranium Plating.");
	GameRegistry.registerItem(NCItems.multitoolDU, "multitoolDU");
	NCItems.toughAlloyPaxel = new NCPaxel(ToughPaxel, "toughAlloyPaxel", "A multitool that can be repaired", "in an Anvil using Tough Alloy.");
	GameRegistry.registerItem(NCItems.toughAlloyPaxel, "toughAlloyPaxel");
	
	NCItems.dUPickaxe = new NCPickaxe(dU, "dUPickaxe", "Can be repaired in an Anvil using Depleted Uranium Plating.");
	GameRegistry.registerItem(NCItems.dUPickaxe, "dUPickaxe");
	NCItems.dUShovel = new NCShovel(dU, "dUShovel", "Can be repaired in an Anvil using Depleted Uranium Plating.");
	GameRegistry.registerItem(NCItems.dUShovel, "dUShovel");
	NCItems.dUAxe = new NCAxe(dU, "dUAxe", "Can be repaired in an Anvil using Depleted Uranium Plating.");
	GameRegistry.registerItem(NCItems.dUAxe, "dUAxe");
	NCItems.dUHoe = new NCHoe(dU, "dUHoe", "Can be repaired in an Anvil using Depleted Uranium Plating.");
	GameRegistry.registerItem(NCItems.dUHoe, "dUHoe");
	NCItems.dUSword = new NCSword(dU, "dUSword", "Can be repaired in an Anvil using Depleted Uranium Plating.");
	GameRegistry.registerItem(NCItems.dUSword, "dUSword");
	NCItems.dUPaxel = new NCPaxel(dUPaxel, "dUPaxel", "A multitool that can be repaired in", "an Anvil using Depleted Uranium Plating.");
	GameRegistry.registerItem(NCItems.dUPaxel, "dUPaxel");
	
	NCItems.toughBow = new ItemToughBow("toughBow", "A better NuclearCraft.version of the vanilla bow - it does", "more damage and has a higher durability.", "Can be repaired in an Anvil using Tough Alloy.").setMaxStackSize(1);
	GameRegistry.registerItem(NCItems.toughBow, "toughBow");
	NCItems.pistol = new ItemPistol("pistol", "Uses DU bullets as ammunition.", "Deals a large amount of damage.");
	GameRegistry.registerItem(NCItems.pistol, "pistol");
	NCItems.dUBullet = new ItemNC("tools", "dUBullet", "Ammo for the Pistol.");
	GameRegistry.registerItem(NCItems.dUBullet, "dUBullet");
	
	//Armor Registry
	// Твёрдый углерод 2.19d: инструменты
	NCItems.hardCarbonPickaxe = new NCPickaxe(HardCarbon, "hardCarbonPickaxe", "Can be repaired in an Anvil using Hard Carbon.");
	GameRegistry.registerItem(NCItems.hardCarbonPickaxe, "hardCarbonPickaxe");
	NCItems.hardCarbonShovel = new NCShovel(HardCarbon, "hardCarbonShovel", "Can be repaired in an Anvil using Hard Carbon.");
	GameRegistry.registerItem(NCItems.hardCarbonShovel, "hardCarbonShovel");
	NCItems.hardCarbonAxe = new NCAxe(HardCarbon, "hardCarbonAxe", "Can be repaired in an Anvil using Hard Carbon.");
	GameRegistry.registerItem(NCItems.hardCarbonAxe, "hardCarbonAxe");
	NCItems.hardCarbonHoe = new NCHoe(HardCarbon, "hardCarbonHoe", "Can be repaired in an Anvil using Hard Carbon.");
	GameRegistry.registerItem(NCItems.hardCarbonHoe, "hardCarbonHoe");
	NCItems.hardCarbonSword = new NCSword(HardCarbon, "hardCarbonSword", "Can be repaired in an Anvil using Hard Carbon.");
	GameRegistry.registerItem(NCItems.hardCarbonSword, "hardCarbonSword");
	// Нитрид бора 2.19d: инструменты
	NCItems.boronNitridePickaxe = new NCPickaxe(BoronNitride, "boronNitridePickaxe", "Can be repaired in an Anvil using Boron Nitride.");
	GameRegistry.registerItem(NCItems.boronNitridePickaxe, "boronNitridePickaxe");
	NCItems.boronNitrideShovel = new NCShovel(BoronNitride, "boronNitrideShovel", "Can be repaired in an Anvil using Boron Nitride.");
	GameRegistry.registerItem(NCItems.boronNitrideShovel, "boronNitrideShovel");
	NCItems.boronNitrideAxe = new NCAxe(BoronNitride, "boronNitrideAxe", "Can be repaired in an Anvil using Boron Nitride.");
	GameRegistry.registerItem(NCItems.boronNitrideAxe, "boronNitrideAxe");
	NCItems.boronNitrideHoe = new NCHoe(BoronNitride, "boronNitrideHoe", "Can be repaired in an Anvil using Boron Nitride.");
	GameRegistry.registerItem(NCItems.boronNitrideHoe, "boronNitrideHoe");
	NCItems.boronNitrideSword = new NCSword(BoronNitride, "boronNitrideSword", "Can be repaired in an Anvil using Boron Nitride.");
	GameRegistry.registerItem(NCItems.boronNitrideSword, "boronNitrideSword");
	NCItems.hardCarbonSpaxelhoe = new NCPaxel(HardCarbonPaxel, "hardCarbonSpaxelhoe", "A multitool that can be repaired", "in an Anvil using Hard Carbon.");
	GameRegistry.registerItem(NCItems.hardCarbonSpaxelhoe, "hardCarbonSpaxelhoe");
	NCItems.boronNitrideSpaxelhoe = new NCPaxel(BoronNitridePaxel, "boronNitrideSpaxelhoe", "A multitool that can be repaired", "in an Anvil using Boron Nitride.");
	GameRegistry.registerItem(NCItems.boronNitrideSpaxelhoe, "boronNitrideSpaxelhoe");
	// Нитрид бора 2.19d: броня
	NCItems.boronNitrideHelm = new BoronNitrideArmour(BoronNitrideArmorMaterial, 0, 0, "boronNitrideHelm");
	GameRegistry.registerItem(NCItems.boronNitrideHelm, "boronNitrideHelm");
	NCItems.boronNitrideChest = new BoronNitrideArmour(BoronNitrideArmorMaterial, 0, 1, "boronNitrideChest");
	GameRegistry.registerItem(NCItems.boronNitrideChest, "boronNitrideChest");
	NCItems.boronNitrideLegs = new BoronNitrideArmour(BoronNitrideArmorMaterial, 0, 2, "boronNitrideLegs");
	GameRegistry.registerItem(NCItems.boronNitrideLegs, "boronNitrideLegs");
	NCItems.boronNitrideBoots = new BoronNitrideArmour(BoronNitrideArmorMaterial, 0, 3, "boronNitrideBoots");
	GameRegistry.registerItem(NCItems.boronNitrideBoots, "boronNitrideBoots");
	
	// Твёрдый углерод 2.19d: броня
	NCItems.hardCarbonHelm = new HardCarbonArmour(HardCarbonArmorMaterial, 0, 0, "hardCarbonHelm");
	GameRegistry.registerItem(NCItems.hardCarbonHelm, "hardCarbonHelm");
	NCItems.hardCarbonChest = new HardCarbonArmour(HardCarbonArmorMaterial, 0, 1, "hardCarbonChest");
	GameRegistry.registerItem(NCItems.hardCarbonChest, "hardCarbonChest");
	NCItems.hardCarbonLegs = new HardCarbonArmour(HardCarbonArmorMaterial, 0, 2, "hardCarbonLegs");
	GameRegistry.registerItem(NCItems.hardCarbonLegs, "hardCarbonLegs");
	NCItems.hardCarbonBoots = new HardCarbonArmour(HardCarbonArmorMaterial, 0, 3, "hardCarbonBoots");
	GameRegistry.registerItem(NCItems.hardCarbonBoots, "hardCarbonBoots");
	
	NCItems.toughHelm = new ToughArmour(ToughArmorMaterial, NuclearCraft.toughHelmID, 0, "toughHelm");
	GameRegistry.registerItem(NCItems.toughHelm, "toughHelm");
	NCItems.toughChest = new ToughArmour(ToughArmorMaterial, NuclearCraft.toughChestID, 1, "toughChest");
	GameRegistry.registerItem(NCItems.toughChest, "toughChest");
	NCItems.toughLegs = new ToughArmour(ToughArmorMaterial, NuclearCraft.toughLegsID, 2, "toughLegs");
	GameRegistry.registerItem(NCItems.toughLegs, "toughLegs");
	NCItems.toughBoots = new ToughArmour(ToughArmorMaterial, NuclearCraft.toughBootsID, 3, "toughBoots");
	GameRegistry.registerItem(NCItems.toughBoots, "toughBoots");
	
	NCItems.boronHelm = new BoronArmour(BoronArmorMaterial, NuclearCraft.boronHelmID, 0, "boronHelm");
	GameRegistry.registerItem(NCItems.boronHelm, "boronHelm");
	NCItems.boronChest = new BoronArmour(BoronArmorMaterial, NuclearCraft.boronChestID, 1, "boronChest");
	GameRegistry.registerItem(NCItems.boronChest, "boronChest");
	NCItems.boronLegs = new BoronArmour(BoronArmorMaterial, NuclearCraft.boronLegsID, 2, "boronLegs");
	GameRegistry.registerItem(NCItems.boronLegs, "boronLegs");
	NCItems.boronBoots = new BoronArmour(BoronArmorMaterial, NuclearCraft.boronBootsID, 3, "boronBoots");
	GameRegistry.registerItem(NCItems.boronBoots, "boronBoots");
	
	NCItems.bronzeHelm = new BronzeArmour(BronzeArmorMaterial, NuclearCraft.bronzeHelmID, 0, "bronzeHelm");
	GameRegistry.registerItem(NCItems.bronzeHelm, "bronzeHelm");
	NCItems.bronzeChest = new BronzeArmour(BronzeArmorMaterial, NuclearCraft.bronzeChestID, 1, "bronzeChest");
	GameRegistry.registerItem(NCItems.bronzeChest, "bronzeChest");
	NCItems.bronzeLegs = new BronzeArmour(BronzeArmorMaterial, NuclearCraft.bronzeLegsID, 2, "bronzeLegs");
	GameRegistry.registerItem(NCItems.bronzeLegs, "bronzeLegs");
	NCItems.bronzeBoots = new BronzeArmour(BronzeArmorMaterial, NuclearCraft.bronzeBootsID, 3, "bronzeBoots");
	GameRegistry.registerItem(NCItems.bronzeBoots, "bronzeBoots");
	
	NCItems.dUHelm = new DUArmour(dUArmorMaterial, NuclearCraft.dUHelmID, 0, "dUHelm");
	GameRegistry.registerItem(NCItems.dUHelm, "dUHelm");
	NCItems.dUChest = new DUArmour(dUArmorMaterial, NuclearCraft.dUChestID, 1, "dUChest");
	GameRegistry.registerItem(NCItems.dUChest, "dUChest");
	NCItems.dULegs = new DUArmour(dUArmorMaterial, NuclearCraft.dULegsID, 2, "dULegs");
	GameRegistry.registerItem(NCItems.dULegs, "dULegs");
	NCItems.dUBoots = new DUArmour(dUArmorMaterial, NuclearCraft.dUBootsID, 3, "dUBoots");
	GameRegistry.registerItem(NCItems.dUBoots, "dUBoots");
	
	NCItems.hazmatHelm = new HazmatArmour(HazmatArmorMaterial, NuclearCraft.hazmatHelmID, 0, "helm_hazmat", "hazmatHelm");
	GameRegistry.registerItem(NCItems.hazmatHelm, "hazmatHelm");
	NCItems.hazmatChest = new HazmatArmour(HazmatArmorMaterial, NuclearCraft.hazmatChestID, 1, "chest_hazmat", "hazmatChest");
	GameRegistry.registerItem(NCItems.hazmatChest, "hazmatChest");
	NCItems.hazmatLegs = new HazmatArmour(HazmatArmorMaterial, NuclearCraft.hazmatLegsID, 2, "legs_hazmat", "hazmatLegs");
	GameRegistry.registerItem(NCItems.hazmatLegs, "hazmatLegs");
	NCItems.hazmatBoots = new HazmatArmour(HazmatArmorMaterial, NuclearCraft.hazmatBootsID, 3, "boots_hazmat", "hazmatBoots");
	GameRegistry.registerItem(NCItems.hazmatBoots, "hazmatBoots");
	
	GameRegistry.registerItem(NCItems.radiationBadge = new ItemRadiationBadge(), "radiationBadge");
	GameRegistry.registerItem(NCItems.radShielding = new ItemRadShielding(), "radShielding");
	
	//Records
	NCItems.recordPractice = new NCRecord(0, "Practice", "recordPractice", "Whenever Jimmy has some new discoveries", "to test out, his virtual practice labs are", "the best places to see what's possible...");
	GameRegistry.registerItem(NCItems.recordPractice, "recordPractice");
	NCItems.recordArea51 = new NCRecord(0, "Area51", "recordArea51", "Jimmy, with his newly aquired map, must", "make his way to the mines of Area 51", "to recover his invisibility technology...");
	GameRegistry.registerItem(NCItems.recordArea51, "recordArea51");
	NCItems.recordNeighborhood = new NCRecord(0, "Neighborhood", "recordNeighborhood", "Jimmy's hometown - a quiet and green place", "with roads to many great places such as", "Retroland and Downtown...");
	GameRegistry.registerItem(NCItems.recordNeighborhood, "recordNeighborhood");
	NCItems.recordEndOfTheWorld = new NCRecord(0, "EndOfTheWorld", "recordEndOfTheWorld", "nc.tooltip.record.end_of_the_world");
	GameRegistry.registerItem(NCItems.recordEndOfTheWorld, "recordEndOfTheWorld");
	NCItems.recordHyperspace = new NCRecord(0, "Hyperspace", "recordHyperspace", "nc.tooltip.record.hyperspace");
	GameRegistry.registerItem(NCItems.recordHyperspace, "recordHyperspace");
	NCItems.recordMoneyForNothing = new NCRecord(0, "MoneyForNothing", "recordMoneyForNothing", "nc.tooltip.record.money_for_nothing");
	GameRegistry.registerItem(NCItems.recordMoneyForNothing, "recordMoneyForNothing");
	NCItems.recordWanderer = new NCRecord(0, "Wanderer", "recordWanderer", "nc.tooltip.record.wanderer");
	GameRegistry.registerItem(NCItems.recordWanderer, "recordWanderer");
	
	//NCItems.recordJoe = new NCRecord(0, "Joe", "recordJoe");
	//GameRegistry.registerItem(NCItems.recordJoe, "recordJoe");
	
	//Blank
	NCItems.blank = new ItemNC("", "blank", false);
	GameRegistry.registerItem(NCItems.blank, "blank");
	
	//Antimatter
	NCItems.antimatter = new ItemAntimatter("antimatter", "This is a temporary product of the Synchrotron.", "DO NOT drop this on the floor, or your base...", "...may go sadface...");
	GameRegistry.registerItem(NCItems.antimatter, "antimatter");
	
	//Batteries
	NCItems.lithiumIonBattery = new ItemBattery(NuclearCraft.lithiumIonRF, (int) Math.ceil(NuclearCraft.lithiumIonRF/20), "lithiumIonBattery", nc.util.InfoNC.params("nc.tooltip.params.stores_s", (NuclearCraft.lithiumIonRF >= 1000000 ? NuclearCraft.lithiumIonRF/1000000 + " M" : (NuclearCraft.lithiumIonRF >= 1000 ? NuclearCraft.lithiumIonRF/1000 + " k" : NuclearCraft.lithiumIonRF + " "))) + "RF.");
	GameRegistry.registerItem(NCItems.lithiumIonBattery, "lithiumIonBattery");
	
	// Ore Dictionary aliases used by the food recipes and processing chain.
	// Register them before recipe construction so 1.7.10 sees the full inputs.
	OreDictionary.registerOre("gearDominos", new ItemStack(NCItems.dominoes, 1));
	OreDictionary.registerOre("cropWheat", new ItemStack(Items.wheat, 1));
	OreDictionary.registerOre("dustWheat", new ItemStack(NCItems.flour, 1));
	OreDictionary.registerOre("dyeBrown", new ItemStack(NCItems.cocoaSolids, 1));
	OreDictionary.registerOre("foodCocoapowder", new ItemStack(NCItems.cocoaSolids, 1));
	OreDictionary.registerOre("dustCocoa", new ItemStack(NCItems.cocoaSolids, 1));
	OreDictionary.registerOre("ingotCocoaButter", new ItemStack(NCItems.cocoaButter, 1));
	OreDictionary.registerOre("ingotUnsweetenedChocolate", new ItemStack(NCItems.unsweetenedChocolate, 1));
	OreDictionary.registerOre("ingotDarkChocolate", new ItemStack(NCItems.darkChocolate, 1));
	OreDictionary.registerOre("foodChocolatebar", new ItemStack(NCItems.milkChocolate, 1));
	OreDictionary.registerOre("ingotChocolate", new ItemStack(NCItems.milkChocolate, 1));
	OreDictionary.registerOre("ingotMarshmallow", new ItemStack(NCItems.marshmallow, 1));
	OreDictionary.registerOre("dustSilica", new ItemStack(NCItems.compound, 1, 12));
	OreDictionary.registerOre("blockSoullessSand", new ItemStack(NCBlocks.soullessSandBlock, 1));
	OreDictionary.registerOre("blockSoullessSandstone", new ItemStack(NCBlocks.soullessSandstoneBlock, 1));
	for (int i = 0; i < 6; i++) {
		OreDictionary.registerOre("plankWood", new ItemStack(Blocks.planks, 1, i));
	}
	for (int i = 0; i < 4; i++) {
		OreDictionary.registerOre("itemFish", new ItemStack(Items.fish, 1, i));
	}
	for (int i = 0; i < 2; i++) {
		OreDictionary.registerOre("itemCookedFish", new ItemStack(Items.cooked_fished, 1, i));
	}

	// Register all Bk/Cf isotope compounds before vanilla recipe construction.
	// Separate metadata preserves upstream Carbide/Oxide/Nitride/ZA inputs.
	String[] actinideNames = {"Berkelium247", "Berkelium248", "Californium249", "Californium250", "Californium251", "Californium252"};
	String[] actinideSymbols = {"Bk247", "Bk248", "Cf249", "Cf250", "Cf251", "Cf252"};
	int[] actinideBaseMetas = {150, 177, 178, 122, 179, 151};
	int[][] actinideCompoundMetas = {
		{180, 181, 182, 183}, {184, 185, 186, 187}, {188, 189, 190, 191},
		{192, 124, 193, 194}, {195, 196, 197, 198}, {199, 200, 201, 202}
	};
	String[] actinideForms = {"Carbide", "Oxide", "Nitride", "ZA"};
	for (int isotope = 0; isotope < actinideNames.length; isotope++) {
		ItemStack base = new ItemStack(NCItems.material, 1, actinideBaseMetas[isotope]);
		OreDictionary.registerOre(actinideSymbols[isotope], base);
		OreDictionary.registerOre(actinideSymbols[isotope] + "Base", base);
		OreDictionary.registerOre(actinideNames[isotope], base);
		OreDictionary.registerOre(actinideNames[isotope] + "Base", base);
		OreDictionary.registerOre("ingot" + actinideNames[isotope], base);
		OreDictionary.registerOre("ingot" + actinideNames[isotope] + "All", base);
		for (int form = 0; form < actinideForms.length; form++) {
			ItemStack compound = new ItemStack(NCItems.material, 1, actinideCompoundMetas[isotope][form]);
			OreDictionary.registerOre(actinideSymbols[isotope] + actinideForms[form], compound);
			OreDictionary.registerOre(actinideNames[isotope] + actinideForms[form], compound);
			OreDictionary.registerOre("ingot" + actinideNames[isotope] + actinideForms[form], compound);
			OreDictionary.registerOre("ingot" + actinideNames[isotope] + "All", compound);
			// Preserve the legacy generic Cf250 alias used by the RTG and crafting recipes.
			if ("Cf250".equals(actinideSymbols[isotope]) && "Oxide".equals(actinideForms[form])) {
				OreDictionary.registerOre(actinideSymbols[isotope], compound);
			}
		}
	}

	// The legacy item model adds fuel-cell wrappers around each upstream form.
	String[] addedFuelBases = {"LEB248", "HEB248", "LECf249", "HECf249", "LECf251", "HECf251"};
	String[] fuelItemForms = {"", "Oxide", "Nitride", "ZA"};
	String[] upstreamFuelForms = {"TRISO", "Oxide", "Nitride", "ZA"};
	for (int fuel = 0; fuel < addedFuelBases.length; fuel++) {
		for (int form = 0; form < fuelItemForms.length; form++) {
			int rawMeta = form == 0 ? 141 + fuel : 159 + fuel * 3 + form - 1;
			int cellMeta = form == 0 ? 147 + fuel : 177 + fuel * 3 + form - 1;
			int depletedMeta = form == 0 ? 153 + fuel : 195 + fuel * 3 + form - 1;
			String rawName = addedFuelBases[fuel] + fuelItemForms[form];
			String cellName = addedFuelBases[fuel] + "Cell" + fuelItemForms[form];
			String depletedName = "d" + cellName;
			ItemStack raw = new ItemStack(NCItems.fuel, 1, rawMeta);
			ItemStack cell = new ItemStack(NCItems.fuel, 1, cellMeta);
			ItemStack depleted = new ItemStack(NCItems.fuel, 1, depletedMeta);
			OreDictionary.registerOre(rawName, raw);
			OreDictionary.registerOre("ingot" + addedFuelBases[fuel] + upstreamFuelForms[form], raw);
			OreDictionary.registerOre(cellName, cell);
			OreDictionary.registerOre(depletedName, depleted);
			OreDictionary.registerOre("ingotDepleted" + addedFuelBases[fuel] + upstreamFuelForms[form], depleted);
		}
		// Upstream pellets are distinct from the finished TRISO fuel item:
		// ordinary pellets feed Alloy Furnace, carbide pellets feed Assembler.
		OreDictionary.registerOre("ingot" + addedFuelBases[fuel], new ItemStack(NCItems.fuel, 1, 213 + fuel));
		OreDictionary.registerOre("ingot" + addedFuelBases[fuel] + "Carbide", new ItemStack(NCItems.fuel, 1, 219 + fuel));
	}

	// New upstream TRISO fuels and their independent pellet/carbide stages.
	for (int fuel = 0; fuel < PebbleFissionFuelData.addedProfileCount(); fuel++) {
		String name = PebbleFissionFuelData.addedProfileName(fuel);
		OreDictionary.registerOre("ingot" + name,
			new ItemStack(NCItems.fuel, 1, PebbleFissionFuelData.addedPelletMeta(fuel)));
		OreDictionary.registerOre("ingot" + name + "Carbide",
			new ItemStack(NCItems.fuel, 1, PebbleFissionFuelData.addedCarbidePelletMeta(fuel)));
		OreDictionary.registerOre("ingot" + name + "TRISO",
			new ItemStack(NCItems.fuel, 1, PebbleFissionFuelData.addedFuelMeta(fuel)));
		OreDictionary.registerOre("ingotDepleted" + name + "TRISO",
			new ItemStack(NCItems.fuel, 1, PebbleFissionFuelData.addedDepletedMeta(fuel)));
	}

	NCRecipeRegistry.addRecipes();
	
	NCRecipeRegistry.s(NCItems.material, 124, 122);
	NCRecipeRegistry.s(NCItems.material, 125, 123);
	
	// --- Порт реактора и сфера термоядерного реактора 2.19d ---
	NCBlocks.fissionPort = new BlockFissionPort().setup().setBlockName("fissionPort");
	GameRegistry.registerBlock(NCBlocks.fissionPort, ItemBlockMultiblockPart.class, "fissionPort", "nc.tooltip.fission_port");
	// Активный вариант контроллера конденсатора не должен попадать в игру как
	// отдельный предмет: иначе в Creative появляется второй «контроллер» и
	// рецепт с ним даёт подозрительный стак. Регистрация отложена до конца,
	// чтобы idle успел создать предмет.
	NCBlocks.condenserControllerActive = new BlockCondenserController(true).setBlockName("condenserControllerActive").setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	// Активный блок регистрируем без собственного предмета: предмет у него один —
	// контроллер конденсатора из idle-состояния.
	GameRegistry.registerBlock(NCBlocks.condenserControllerActive, "condenserControllerActive");
	NCBlocks.fusionCore = new BlockFusionCore().setBlockName("fusionCore");
	GameRegistry.registerBlock(NCBlocks.fusionCore, ItemBlockMultiblockPart.class, "fusionCore", "nc.tooltip.fusion_core");
	NCBlocks.fusionDummySide = new BlockFusionDummy(false).setBlockName("fusionDummySide");
	GameRegistry.registerBlock(NCBlocks.fusionDummySide, ItemBlockMultiblockPart.class, "fusionDummySide", "nc.tooltip.fusion_dummy");
	NCBlocks.fusionDummyTop = new BlockFusionDummy(true).setBlockName("fusionDummyTop");
	GameRegistry.registerBlock(NCBlocks.fusionDummyTop, ItemBlockMultiblockPart.class, "fusionDummyTop", "nc.tooltip.fusion_dummy");
	
	// --- Электромагниты ускорителя 2.19d ---
	NCBlocks.acceleratorElectromagnetIdle = new BlockAcceleratorElectromagnet(false).setBlockName("acceleratorElectromagnetIdle").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.acceleratorElectromagnetIdle, ItemBlockMultiblockPart.class, "acceleratorElectromagnetIdle", "nc.tooltip.accelerator_electromagnet");
	NCBlocks.acceleratorElectromagnetActive = new BlockAcceleratorElectromagnet(true).setBlockName("acceleratorElectromagnetActive").setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.acceleratorElectromagnetActive, ItemBlockMultiblockPart.class, "acceleratorElectromagnetActive", "nc.tooltip.accelerator_electromagnet");
	
	// --- Конденсатор 2.19d: контроллер и корпус ---
	NCBlocks.condenserControllerIdle = new BlockCondenserController(false).setBlockName("condenserControllerIdle").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.condenserControllerIdle, ItemBlockCondenser.class, "condenserControllerIdle");
	NCBlocks.condenserWall = new BlockMultiblockPart("multiblock", false, "condenserWall").setBlockName("condenserWall").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.condenserWall, ItemBlockMultiblockPart.class, "condenserWall", "nc.tooltip.condenser_wall");
	NCBlocks.condenserGlass = new BlockMultiblockPart("multiblock", true, "condenserGlass").setBlockName("condenserGlass").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeGlass);
	GameRegistry.registerBlock(NCBlocks.condenserGlass, ItemBlockMultiblockPart.class, "condenserGlass", "nc.tooltip.condenser_glass");
	NCBlocks.condenserFrame = new BlockMultiblockPart("multiblock", false, "condenserFrame").setBlockName("condenserFrame").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.condenserFrame, ItemBlockMultiblockPart.class, "condenserFrame", "nc.tooltip.condenser_frame");
	NCBlocks.condenserComputerPort = new BlockMultiblockPart("multiblock", false, "condenserComputerPort").setBlockName("condenserComputerPort").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.condenserComputerPort, ItemBlockMultiblockPart.class, "condenserComputerPort", "nc.tooltip.condenser_computer_port");
	
	// --- Конденсатор 2.19d: три трубы, по одной на материал ---
	NCBlocks.condenserTubeCopper = new BlockMultiblockPart("multiblock", false, "heatExchangerCondenserTubeCopper").setBlockName("condenserTubeCopper").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.condenserTubeCopper, ItemBlockMultiblockPart.class, "condenserTubeCopper", "nc.tooltip.condenser_tube");
	NCBlocks.condenserTubeHardCarbon = new BlockMultiblockPart("multiblock", false, "heatExchangerCondenserTubeHardCarbon").setBlockName("condenserTubeHardCarbon").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.condenserTubeHardCarbon, ItemBlockMultiblockPart.class, "condenserTubeHardCarbon", "nc.tooltip.condenser_tube");
	NCBlocks.condenserTubeThermoconducting = new BlockMultiblockPart("multiblock", false, "heatExchangerCondenserTubeThermoconducting").setBlockName("condenserTubeThermoconducting").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.condenserTubeThermoconducting, ItemBlockMultiblockPart.class, "condenserTubeThermoconducting", "nc.tooltip.condenser_tube");
	
	// --- Турбина 2.19d: контроллер, корпус, ротор и динамо ---
	NCBlocks.turbineWall = new BlockMultiblockPart("turbine", false, "turbine_wall").setBlockName("turbineWall").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.turbineWall, ItemBlockMultiblockPart.class, "turbineWall", "nc.tooltip.turbine_wall");
	NCBlocks.turbineGlass = new BlockMultiblockPart("turbine", true, "turbine_glass").setBlockName("turbineGlass").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeGlass);
	GameRegistry.registerBlock(NCBlocks.turbineGlass, ItemBlockMultiblockPart.class, "turbineGlass", "nc.tooltip.turbine_glass");
	NCBlocks.turbineFrame = new BlockMultiblockPart("turbine", false, "turbine_frame").setBlockName("turbineFrame").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.turbineFrame, ItemBlockMultiblockPart.class, "turbineFrame", "nc.tooltip.turbine_frame");
	NCBlocks.turbineInlet = new BlockMultiblockPart("turbine", false, "turbine_inlet").setBlockName("turbineInlet").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.turbineInlet, ItemBlockMultiblockPart.class, "turbineInlet", "nc.tooltip.turbine_inlet");
	NCBlocks.turbineOutlet = new BlockMultiblockPart("turbine", false, "turbine_outlet").setBlockName("turbineOutlet").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.turbineOutlet, ItemBlockMultiblockPart.class, "turbineOutlet", "nc.tooltip.turbine_outlet");
	NCBlocks.turbineRotorShaft = new BlockMultiblockPart("turbine", false, "turbine_rotor_shaft").setBlockName("turbineRotorShaft").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.turbineRotorShaft, ItemBlockMultiblockPart.class, "turbineRotorShaft", "nc.tooltip.turbine_rotor_shaft");
	// --- Дистиллер (мультиблок 2.19d): контроллер, корпус и тарелки ---
	NCBlocks.distillerControllerIdle = new nc.block.multiblock.BlockDistillerController(false).setBlockName("distillerControllerIdle").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.distillerControllerIdle, nc.itemblock.multiblock.ItemBlockMultiblockPart.class, "distillerControllerIdle");
	NCBlocks.distillerControllerActive = new nc.block.multiblock.BlockDistillerController(true).setBlockName("distillerControllerActive").setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.distillerControllerActive, nc.itemblock.multiblock.ItemBlockMultiblockPart.class, "distillerControllerActive");
	NCBlocks.distillerFrame = new BlockMultiblockPart("multiblock/distiller", false, "frame").setBlockName("distillerFrame").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.distillerFrame, ItemBlockMultiblockPart.class, "distillerFrame", "nc.tooltip.distiller_frame");
	NCBlocks.distillerWall = new BlockMultiblockPart("multiblock/distiller", false, "wall").setBlockName("distillerWall").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.distillerWall, ItemBlockMultiblockPart.class, "distillerWall", "nc.tooltip.distiller_wall");
	NCBlocks.distillerGlass = new BlockMultiblockPart("multiblock/distiller", true, "glass").setBlockName("distillerGlass").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeGlass);
	GameRegistry.registerBlock(NCBlocks.distillerGlass, ItemBlockMultiblockPart.class, "distillerGlass", "nc.tooltip.distiller_glass");
	NCBlocks.distillerTray = new BlockMultiblockPart("multiblock/distiller", false, "tray").setBlockName("distillerTray").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.distillerTray, ItemBlockMultiblockPart.class, "distillerTray", "nc.tooltip.distiller_tray");
	// Узлы дистиллера из 2.19d (TileDistiller{RefluxUnit,ReboilingUnit,LiquidDistributor}).
	// Дефлегматор ставится в верхний слой колонны, кипятильник — в нижний,
	// распределитель жидкости — тоже в верхний; каждый ускоряет разделение.
	NCBlocks.distillerRefluxUnit = new BlockMultiblockPart("multiblock/distiller", false, "reflux_unit").setBlockName("distillerRefluxUnit").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.distillerRefluxUnit, ItemBlockMultiblockPart.class, "distillerRefluxUnit", "nc.tooltip.distiller_reflux_unit");
	NCBlocks.distillerReboilingUnit = new BlockMultiblockPart("multiblock/distiller", false, "reboiling_unit").setBlockName("distillerReboilingUnit").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.distillerReboilingUnit, ItemBlockMultiblockPart.class, "distillerReboilingUnit", "nc.tooltip.distiller_reboiling_unit");
	NCBlocks.distillerLiquidDistributor = new BlockMultiblockPart("multiblock/distiller", false, "liquid_distributor").setBlockName("distillerLiquidDistributor").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.distillerLiquidDistributor, ItemBlockMultiblockPart.class, "distillerLiquidDistributor", "nc.tooltip.distiller_liquid_distributor");
	GameRegistry.registerTileEntity(nc.tile.multiblock.TileDistiller.class, "distillerNC");
	// --- Мультиблок-электролизёр (2.19d) ---
	NCBlocks.electrolyserControllerIdle = new nc.block.multiblock.BlockElectrolyserController(false).setBlockName("electrolyserControllerIdle").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.electrolyserControllerIdle, nc.itemblock.multiblock.ItemBlockMultiblockPart.class, "electrolyserControllerIdle");
	NCBlocks.electrolyserControllerActive = new nc.block.multiblock.BlockElectrolyserController(true).setBlockName("electrolyserControllerActive").setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.electrolyserControllerActive, nc.itemblock.multiblock.ItemBlockMultiblockPart.class, "electrolyserControllerActive");
	NCBlocks.electrolyserFrame = new BlockMultiblockPart("multiblock/electrolyser", false, "frame").setBlockName("electrolyserFrame").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.electrolyserFrame, ItemBlockMultiblockPart.class, "electrolyserFrame", "nc.tooltip.electrolyser_frame");
	NCBlocks.electrolyserWall = new BlockMultiblockPart("multiblock/electrolyser", false, "wall").setBlockName("electrolyserWall").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.electrolyserWall, ItemBlockMultiblockPart.class, "electrolyserWall", "nc.tooltip.electrolyser_wall");
	NCBlocks.electrolyserGlass = new BlockMultiblockPart("multiblock/electrolyser", true, "glass").setBlockName("electrolyserGlass").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeGlass);
	GameRegistry.registerBlock(NCBlocks.electrolyserGlass, ItemBlockMultiblockPart.class, "electrolyserGlass", "nc.tooltip.electrolyser_glass");
	NCBlocks.electrolyserElectrode = new BlockMultiblockPart("multiblock/electrolyser", false, "electrode").setBlockName("electrolyserElectrode").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.electrolyserElectrode, ItemBlockMultiblockPart.class, "electrolyserElectrode", "nc.tooltip.electrolyser_electrode");
	// Катоды и аноды большого электролизёра из 2.19d: в апстриме их
	// эффективность задают machine_cathode_efficiency и machine_anode_efficiency
	// списками «блок@число»; здесь те же материалы трёх ступеней.
	NCBlocks.electrolyserCathode = new BlockMultiblockPart("multiblock/electrolyser", false, "cathode_iron", "cathode_steel", "cathode_zirconium").setBlockName("electrolyserCathode").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.electrolyserCathode, ItemBlockMultiblockPart.class, "electrolyserCathode", "nc.tooltip.electrolyser_cathode");
	NCBlocks.electrolyserAnode = new BlockMultiblockPart("multiblock/electrolyser", false, "anode_copper", "anode_tin", "anode_tinsilver").setBlockName("electrolyserAnode").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.electrolyserAnode, ItemBlockMultiblockPart.class, "electrolyserAnode", "nc.tooltip.electrolyser_anode");
	GameRegistry.registerTileEntity(nc.tile.multiblock.TileElectrolyserMultiblock.class, "electrolyserMultiblockNC");
	// --- Мультиблок-сборщик ---
	NCBlocks.assemblerMultiblockControllerIdle = new nc.block.multiblock.BlockAssemblerMultiblockController(false).setBlockName("assemblerMultiblockControllerIdle").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.assemblerMultiblockControllerIdle, nc.itemblock.multiblock.ItemBlockMultiblockPart.class, "assemblerMultiblockControllerIdle");
	NCBlocks.assemblerMultiblockControllerActive = new nc.block.multiblock.BlockAssemblerMultiblockController(true).setBlockName("assemblerMultiblockControllerActive").setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.assemblerMultiblockControllerActive, nc.itemblock.multiblock.ItemBlockMultiblockPart.class, "assemblerMultiblockControllerActive");
	NCBlocks.assemblerMultiblockFrame = new BlockMultiblockPart("multiblock/assembler", false, "frame").setBlockName("assemblerMultiblockFrame").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.assemblerMultiblockFrame, ItemBlockMultiblockPart.class, "assemblerMultiblockFrame", "nc.tooltip.assembler_frame");
	NCBlocks.assemblerMultiblockWall = new BlockMultiblockPart("multiblock/assembler", false, "wall").setBlockName("assemblerMultiblockWall").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.assemblerMultiblockWall, ItemBlockMultiblockPart.class, "assemblerMultiblockWall", "nc.tooltip.assembler_wall");
	NCBlocks.assemblerMultiblockGlass = new BlockMultiblockPart("multiblock/assembler", true, "glass").setBlockName("assemblerMultiblockGlass").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeGlass);
	GameRegistry.registerBlock(NCBlocks.assemblerMultiblockGlass, ItemBlockMultiblockPart.class, "assemblerMultiblockGlass", "nc.tooltip.assembler_glass");
	NCBlocks.assemblerMultiblockCore = new BlockMultiblockPart("multiblock/assembler", false, "core").setBlockName("assemblerMultiblockCore").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.assemblerMultiblockCore, ItemBlockMultiblockPart.class, "assemblerMultiblockCore", "nc.tooltip.assembler_core");
	GameRegistry.registerTileEntity(nc.tile.multiblock.TileAssemblerMultiblock.class, "assemblerMultiblockNC");
	// --- Мультиблок-энергохранилище ---
	NCBlocks.storageMultiblockControllerIdle = new nc.block.multiblock.BlockEnergyStorageMultiblockController(false).setBlockName("storageMultiblockControllerIdle").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.storageMultiblockControllerIdle, nc.itemblock.multiblock.ItemBlockMultiblockPart.class, "storageMultiblockControllerIdle");
	NCBlocks.storageMultiblockControllerActive = new nc.block.multiblock.BlockEnergyStorageMultiblockController(true).setBlockName("storageMultiblockControllerActive").setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.storageMultiblockControllerActive, nc.itemblock.multiblock.ItemBlockMultiblockPart.class, "storageMultiblockControllerActive");
	NCBlocks.storageMultiblockFrame = new BlockMultiblockPart("multiblock/storage", false, "frame").setBlockName("storageMultiblockFrame").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.storageMultiblockFrame, ItemBlockMultiblockPart.class, "storageMultiblockFrame", "nc.tooltip.storage_frame");
	NCBlocks.storageMultiblockWall = new BlockMultiblockPart("multiblock/storage", false, "wall").setBlockName("storageMultiblockWall").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.storageMultiblockWall, ItemBlockMultiblockPart.class, "storageMultiblockWall", "nc.tooltip.storage_wall");
	NCBlocks.storageMultiblockGlass = new BlockMultiblockPart("multiblock/storage", true, "glass").setBlockName("storageMultiblockGlass").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeGlass);
	GameRegistry.registerBlock(NCBlocks.storageMultiblockGlass, ItemBlockMultiblockPart.class, "storageMultiblockGlass", "nc.tooltip.storage_glass");
	NCBlocks.storageMultiblockCell = new BlockMultiblockPart("multiblock/storage", false, "cell").setBlockName("storageMultiblockCell").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.storageMultiblockCell, ItemBlockMultiblockPart.class, "storageMultiblockCell", "nc.tooltip.storage_cell");
	NCBlocks.storageMultiblockCellAdvanced = new BlockMultiblockPart("multiblock/storage", false, "cell_advanced").setBlockName("storageMultiblockCellAdvanced").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.storageMultiblockCellAdvanced, ItemBlockMultiblockPart.class, "storageMultiblockCellAdvanced", "nc.tooltip.storage_cell_advanced");
	NCBlocks.storageMultiblockCellElite = new BlockMultiblockPart("multiblock/storage", false, "cell_elite").setBlockName("storageMultiblockCellElite").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.storageMultiblockCellElite, ItemBlockMultiblockPart.class, "storageMultiblockCellElite", "nc.tooltip.storage_cell_elite");
	NCBlocks.storageMultiblockCellUltimate = new BlockMultiblockPart("multiblock/storage", false, "cell_ultimate").setBlockName("storageMultiblockCellUltimate").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.storageMultiblockCellUltimate, ItemBlockMultiblockPart.class, "storageMultiblockCellUltimate", "nc.tooltip.storage_cell_ultimate");
	GameRegistry.registerTileEntity(nc.tile.multiblock.TileEnergyStorageMultiblock.class, "storageMultiblockNC");
	// --- Мультиблок РИТЭГ ---
	NCBlocks.rtgMultiblockControllerIdle = new nc.block.multiblock.BlockRTGMultiblockController(false).setBlockName("rtgMultiblockControllerIdle").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.rtgMultiblockControllerIdle, nc.itemblock.multiblock.ItemBlockMultiblockPart.class, "rtgMultiblockControllerIdle");
	NCBlocks.rtgMultiblockControllerActive = new nc.block.multiblock.BlockRTGMultiblockController(true).setBlockName("rtgMultiblockControllerActive").setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.rtgMultiblockControllerActive, nc.itemblock.multiblock.ItemBlockMultiblockPart.class, "rtgMultiblockControllerActive");
	NCBlocks.rtgMultiblockFrame = new BlockMultiblockPart("multiblock/rtg", false, "frame").setBlockName("rtgMultiblockFrame").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.rtgMultiblockFrame, ItemBlockMultiblockPart.class, "rtgMultiblockFrame", "nc.tooltip.rtg_frame");
	NCBlocks.rtgMultiblockWall = new BlockMultiblockPart("multiblock/rtg", false, "wall").setBlockName("rtgMultiblockWall").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.rtgMultiblockWall, ItemBlockMultiblockPart.class, "rtgMultiblockWall", "nc.tooltip.rtg_wall");
	NCBlocks.rtgMultiblockGlass = new BlockMultiblockPart("multiblock/rtg", true, "glass").setBlockName("rtgMultiblockGlass").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeGlass);
	GameRegistry.registerBlock(NCBlocks.rtgMultiblockGlass, ItemBlockMultiblockPart.class, "rtgMultiblockGlass", "nc.tooltip.rtg_glass");
	NCBlocks.rtgMultiblockRtgs = new BlockMultiblockPart("multiblock/rtg", false, "rtgs").setBlockName("rtgMultiblockRtgs").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.rtgMultiblockRtgs, ItemBlockMultiblockPart.class, "rtgMultiblockRtgs", "nc.tooltip.rtg_rtgs");
	GameRegistry.registerTileEntity(nc.tile.multiblock.TileRTGMultiblock.class, "rtgMultiblockNC");
	// --- Мультиблок-батарея ---
	NCBlocks.batteryMultiblockControllerIdle = new nc.block.multiblock.BlockBatteryMultiblockController(false).setBlockName("batteryMultiblockControllerIdle").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.batteryMultiblockControllerIdle, nc.itemblock.multiblock.ItemBlockMultiblockPart.class, "batteryMultiblockControllerIdle");
	NCBlocks.batteryMultiblockControllerActive = new nc.block.multiblock.BlockBatteryMultiblockController(true).setBlockName("batteryMultiblockControllerActive").setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.batteryMultiblockControllerActive, nc.itemblock.multiblock.ItemBlockMultiblockPart.class, "batteryMultiblockControllerActive");
	NCBlocks.batteryMultiblockFrame = new BlockMultiblockPart("multiblock/battery", false, "frame").setBlockName("batteryMultiblockFrame").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.batteryMultiblockFrame, ItemBlockMultiblockPart.class, "batteryMultiblockFrame", "nc.tooltip.battery_frame");
	NCBlocks.batteryMultiblockWall = new BlockMultiblockPart("multiblock/battery", false, "wall").setBlockName("batteryMultiblockWall").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.batteryMultiblockWall, ItemBlockMultiblockPart.class, "batteryMultiblockWall", "nc.tooltip.battery_wall");
	NCBlocks.batteryMultiblockGlass = new BlockMultiblockPart("multiblock/battery", true, "glass").setBlockName("batteryMultiblockGlass").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeGlass);
	GameRegistry.registerBlock(NCBlocks.batteryMultiblockGlass, ItemBlockMultiblockPart.class, "batteryMultiblockGlass", "nc.tooltip.battery_glass");
	NCBlocks.batteryMultiblockCell = new BlockMultiblockPart("multiblock/battery", false, "cell").setBlockName("batteryMultiblockCell").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.batteryMultiblockCell, ItemBlockMultiblockPart.class, "batteryMultiblockCell", "nc.tooltip.battery_cell");
	GameRegistry.registerTileEntity(nc.tile.multiblock.TileBatteryMultiblock.class, "batteryMultiblockNC");
	// --- Мультиблок-пул распада ---
	NCBlocks.decayPoolMultiblockControllerIdle = new nc.block.multiblock.BlockDecayPoolMultiblockController(false).setBlockName("decayPoolMultiblockControllerIdle").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.decayPoolMultiblockControllerIdle, nc.itemblock.multiblock.ItemBlockMultiblockPart.class, "decayPoolMultiblockControllerIdle");
	NCBlocks.decayPoolMultiblockControllerActive = new nc.block.multiblock.BlockDecayPoolMultiblockController(true).setBlockName("decayPoolMultiblockControllerActive").setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.decayPoolMultiblockControllerActive, nc.itemblock.multiblock.ItemBlockMultiblockPart.class, "decayPoolMultiblockControllerActive");
	NCBlocks.decayPoolMultiblockFrame = new BlockMultiblockPart("multiblock/decay_pool", false, "frame").setBlockName("decayPoolMultiblockFrame").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.decayPoolMultiblockFrame, ItemBlockMultiblockPart.class, "decayPoolMultiblockFrame", "nc.tooltip.decay_pool_frame");
	NCBlocks.decayPoolMultiblockWall = new BlockMultiblockPart("multiblock/decay_pool", false, "wall").setBlockName("decayPoolMultiblockWall").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.decayPoolMultiblockWall, ItemBlockMultiblockPart.class, "decayPoolMultiblockWall", "nc.tooltip.decay_pool_wall");
	NCBlocks.decayPoolMultiblockGlass = new BlockMultiblockPart("multiblock/decay_pool", true, "glass").setBlockName("decayPoolMultiblockGlass").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeGlass);
	GameRegistry.registerBlock(NCBlocks.decayPoolMultiblockGlass, ItemBlockMultiblockPart.class, "decayPoolMultiblockGlass", "nc.tooltip.decay_pool_glass");
	NCBlocks.decayPoolMultiblockCell = new BlockMultiblockPart("multiblock/decay_pool", false, "cell").setBlockName("decayPoolMultiblockCell").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.decayPoolMultiblockCell, ItemBlockMultiblockPart.class, "decayPoolMultiblockCell", "nc.tooltip.decay_pool_cell");
	GameRegistry.registerTileEntity(nc.tile.multiblock.TileDecayPoolMultiblock.class, "decayPoolMultiblockNC");
	// --- Порты больших машин (энергия, жидкость, предметы, редстоун) ---
	NCBlocks.distillerPort = new nc.block.multiblock.BlockLargeMachinePort("distiller").setBlockName("distillerPort");
	GameRegistry.registerBlock(NCBlocks.distillerPort, nc.itemblock.multiblock.ItemBlockLargeMachinePort.class, "distillerPort");
	NCBlocks.electrolyserPort = new nc.block.multiblock.BlockLargeMachinePort("electrolyser").setBlockName("electrolyserPort");
	GameRegistry.registerBlock(NCBlocks.electrolyserPort, nc.itemblock.multiblock.ItemBlockLargeMachinePort.class, "electrolyserPort");
	NCBlocks.assemblerMultiblockPort = new nc.block.multiblock.BlockLargeMachinePort("assembler").setBlockName("assemblerMultiblockPort");
	GameRegistry.registerBlock(NCBlocks.assemblerMultiblockPort, nc.itemblock.multiblock.ItemBlockLargeMachinePort.class, "assemblerMultiblockPort");
	NCBlocks.decayPoolMultiblockPort = new nc.block.multiblock.BlockLargeMachinePort("decay_pool").setBlockName("decayPoolMultiblockPort");
	GameRegistry.registerBlock(NCBlocks.decayPoolMultiblockPort, nc.itemblock.multiblock.ItemBlockLargeMachinePort.class, "decayPoolMultiblockPort");
	// --- Мультиблок-инфильтратор (2.19d): контроллер, корпус, камеры и нагреватели ---
	NCBlocks.infiltratorControllerIdle = new nc.block.multiblock.BlockInfiltratorController(false).setBlockName("infiltratorControllerIdle").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.infiltratorControllerIdle, nc.itemblock.multiblock.ItemBlockMultiblockPart.class, "infiltratorControllerIdle");
	NCBlocks.infiltratorControllerActive = new nc.block.multiblock.BlockInfiltratorController(true).setBlockName("infiltratorControllerActive").setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.infiltratorControllerActive, nc.itemblock.multiblock.ItemBlockMultiblockPart.class, "infiltratorControllerActive");
	NCBlocks.infiltratorFrame = new BlockMultiblockPart("multiblock/infiltrator", false, "frame").setBlockName("infiltratorFrame").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.infiltratorFrame, ItemBlockMultiblockPart.class, "infiltratorFrame", "nc.tooltip.infiltrator_frame");
	NCBlocks.infiltratorWall = new BlockMultiblockPart("multiblock/infiltrator", false, "wall").setBlockName("infiltratorWall").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.infiltratorWall, ItemBlockMultiblockPart.class, "infiltratorWall", "nc.tooltip.infiltrator_wall");
	NCBlocks.infiltratorGlass = new BlockMultiblockPart("multiblock/infiltrator", true, "glass").setBlockName("infiltratorGlass").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeGlass);
	GameRegistry.registerBlock(NCBlocks.infiltratorGlass, ItemBlockMultiblockPart.class, "infiltratorGlass", "nc.tooltip.infiltrator_glass");
	NCBlocks.infiltratorPressureChamber = new BlockMultiblockPart("multiblock/infiltrator", false, "chamber").setBlockName("infiltratorPressureChamber").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.infiltratorPressureChamber, ItemBlockMultiblockPart.class, "infiltratorPressureChamber", "nc.tooltip.infiltrator_chamber");
	NCBlocks.infiltratorHeatingUnit = new BlockMultiblockPart("multiblock/infiltrator", false, "heater").setBlockName("infiltratorHeatingUnit").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.infiltratorHeatingUnit, ItemBlockMultiblockPart.class, "infiltratorHeatingUnit", "nc.tooltip.infiltrator_heater");
	NCBlocks.infiltratorPort = new nc.block.multiblock.BlockLargeMachinePort("infiltrator").setBlockName("infiltratorPort");
	GameRegistry.registerBlock(NCBlocks.infiltratorPort, nc.itemblock.multiblock.ItemBlockLargeMachinePort.class, "infiltratorPort");
	GameRegistry.registerTileEntity(nc.tile.multiblock.TileInfiltratorMultiblock.class, "infiltratorMultiblockNC");
	// --- Диафрагмы и ситовые сборки больших машин (2.19d) ---
	NCBlocks.machineDiaphragmSinteredSteel = new BlockMultiblockPart("multiblock/diaphragm", false, "diaphragm_sintered_steel").setBlockName("machineDiaphragmSinteredSteel").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.machineDiaphragmSinteredSteel, ItemBlockMultiblockPart.class, "machineDiaphragmSinteredSteel", "nc.tooltip.diaphragm_sintered_steel");
	NCBlocks.machineDiaphragmPolyethersulfone = new BlockMultiblockPart("multiblock/diaphragm", false, "diaphragm_polyethersulfone").setBlockName("machineDiaphragmPolyethersulfone").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeCloth);
	GameRegistry.registerBlock(NCBlocks.machineDiaphragmPolyethersulfone, ItemBlockMultiblockPart.class, "machineDiaphragmPolyethersulfone", "nc.tooltip.diaphragm_polyethersulfone");
	NCBlocks.machineDiaphragmZirfon = new BlockMultiblockPart("multiblock/diaphragm", false, "diaphragm_zirfon").setBlockName("machineDiaphragmZirfon").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeStone);
	GameRegistry.registerBlock(NCBlocks.machineDiaphragmZirfon, ItemBlockMultiblockPart.class, "machineDiaphragmZirfon", "nc.tooltip.diaphragm_zirfon");
	NCBlocks.machineSieveAssemblySteel = new BlockMultiblockPart("multiblock/diaphragm", false, "sieve_steel").setBlockName("machineSieveAssemblySteel").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.machineSieveAssemblySteel, ItemBlockMultiblockPart.class, "machineSieveAssemblySteel", "nc.tooltip.sieve_steel");
	NCBlocks.machineSieveAssemblyPolytetrafluoroethene = new BlockMultiblockPart("multiblock/diaphragm", false, "sieve_polytetrafluoroethene").setBlockName("machineSieveAssemblyPolytetrafluoroethene").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeCloth);
	GameRegistry.registerBlock(NCBlocks.machineSieveAssemblyPolytetrafluoroethene, ItemBlockMultiblockPart.class, "machineSieveAssemblyPolytetrafluoroethene", "nc.tooltip.sieve_polytetrafluoroethene");
	NCBlocks.machineSieveAssemblyHastelloy = new BlockMultiblockPart("multiblock/diaphragm", false, "sieve_hastelloy").setBlockName("machineSieveAssemblyHastelloy").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.machineSieveAssemblyHastelloy, ItemBlockMultiblockPart.class, "machineSieveAssemblyHastelloy", "nc.tooltip.sieve_hastelloy");
	NCBlocks.turbineRotorBearing = new BlockMultiblockPart("turbine", false, "turbine_rotor_bearing").setBlockName("turbineRotorBearing").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.turbineRotorBearing, ItemBlockMultiblockPart.class, "turbineRotorBearing", "nc.tooltip.turbine_rotor_bearing");
	NCBlocks.turbineRotorStator = new BlockMultiblockPart("turbine", false, "turbine_rotor_stator").setBlockName("turbineRotorStator").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.turbineRotorStator, ItemBlockMultiblockPart.class, "turbineRotorStator", "nc.tooltip.turbine_rotor_stator");
	// Лопасти: три материала в одном блоке, метаданные 0..2.
	NCBlocks.turbineRotorBlades = new BlockMultiblockPart("turbine", false, "turbine_rotor_blade_steel", "turbine_rotor_blade_extreme", "turbine_rotor_blade_sic_sic_cmc").setBlockName("turbineRotorBlades").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.turbineRotorBlades, ItemBlockMultiblockPart.class, "turbineRotorBlades", "nc.tooltip.turbine_rotor_blades");
	NCBlocks.turbineCoilConnector = new BlockMultiblockPart("turbine", false, "turbine_coil_connector").setBlockName("turbineCoilConnector").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.turbineCoilConnector, ItemBlockMultiblockPart.class, "turbineCoilConnector", "nc.tooltip.turbine_coil_connector");
	NCBlocks.turbineComputerPort = new BlockMultiblockPart("turbine", false, "turbine_computer_port").setBlockName("turbineComputerPort").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.turbineComputerPort, ItemBlockMultiblockPart.class, "turbineComputerPort", "nc.tooltip.turbine_computer_port");
	// Катушки динамо: магний, бериллий, алюминий, золото, медь, серебро — метаданные 0..5.
	NCBlocks.turbineDynamoCoil = new BlockMultiblockPart("turbine", false, "turbine_dynamo_coil_magnesium", "turbine_dynamo_coil_beryllium",
		"turbine_dynamo_coil_aluminum", "turbine_dynamo_coil_gold", "turbine_dynamo_coil_copper", "turbine_dynamo_coil_silver")
		.setBlockName("turbineDynamoCoil").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.turbineDynamoCoil, ItemBlockMultiblockPart.class, "turbineDynamoCoil", "nc.tooltip.turbine_dynamo_coil");
	
	// --- Солевой реактор 2.19d ---
	NCBlocks.saltFissionControllerIdle = new BlockSaltFissionController(false).setBlockName("saltFissionControllerIdle").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.saltFissionControllerIdle, ItemBlockSaltFission.class, "saltFissionControllerIdle");
	NCBlocks.saltFissionControllerActive = new BlockSaltFissionController(true).setBlockName("saltFissionControllerActive").setStepSound(Block.soundTypeMetal).setResistance(20.0F).setHardness(5.0F);
	GameRegistry.registerBlock(NCBlocks.saltFissionControllerActive, ItemBlockSaltFission.class, "saltFissionControllerActive");
	NCBlocks.saltFissionWall = new BlockMultiblockPart("salt_fission", false, "salt_fission_wall").setBlockName("saltFissionWall").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.saltFissionWall, ItemBlockMultiblockPart.class, "saltFissionWall", "nc.tooltip.salt_fission_wall");
	NCBlocks.saltFissionGlass = new BlockMultiblockPart("salt_fission", true, "salt_fission_glass").setBlockName("saltFissionGlass").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeGlass);
	GameRegistry.registerBlock(NCBlocks.saltFissionGlass, ItemBlockMultiblockPart.class, "saltFissionGlass", "nc.tooltip.salt_fission_glass");
	NCBlocks.saltFissionFrame = new BlockMultiblockPart("salt_fission", false, "salt_fission_frame").setBlockName("saltFissionFrame").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.saltFissionFrame, ItemBlockMultiblockPart.class, "saltFissionFrame", "nc.tooltip.salt_fission_frame");
	NCBlocks.saltFissionBeam = new BlockMultiblockPart("salt_fission", false, "salt_fission_beam").setBlockName("saltFissionBeam").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.saltFissionBeam, ItemBlockMultiblockPart.class, "saltFissionBeam", "nc.tooltip.salt_fission_beam");
	NCBlocks.saltFissionComputerPort = new BlockMultiblockPart("salt_fission", false, "salt_fission_computer_port").setBlockName("saltFissionComputerPort").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.saltFissionComputerPort, ItemBlockMultiblockPart.class, "saltFissionComputerPort", "nc.tooltip.salt_fission_computer_port");
	NCBlocks.saltFissionDistributor = new BlockMultiblockPart("salt_fission", false, "salt_fission_distributor").setBlockName("saltFissionDistributor").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.saltFissionDistributor, ItemBlockMultiblockPart.class, "saltFissionDistributor", "nc.tooltip.salt_fission_distributor");
	// Солевые нагреватели: сохраняем старые метаданные 0–5 для совместимости
	// с мирами, а остальные upstream-варианты добавляем в свободные ячейки.
	NCBlocks.saltFissionHeater = new BlockMultiblockPart("salt_fission", false,
		"salt_fission_heater", "salt_fission_heater_iron", "salt_fission_heater_redstone",
		"salt_fission_heater_quartz", "salt_fission_heater_obsidian", "salt_fission_heater_glowstone",
		"salt_fission_heater_nether_brick", "salt_fission_heater_lapis", "salt_fission_heater_gold",
		"salt_fission_heater_prismarine", "salt_fission_heater_slime", "salt_fission_heater_end_stone",
		"salt_fission_heater_purpur", "salt_fission_heater_diamond", "salt_fission_heater_emerald",
		"salt_fission_heater_copper").setBlockName("saltFissionHeater").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.saltFissionHeater, ItemBlockMultiblockPart.class, "saltFissionHeater", "nc.tooltip.salt_fission_heater");
	NCBlocks.saltFissionHeater2 = new BlockMultiblockPart("salt_fission", false,
		"salt_fission_heater_tin", "salt_fission_heater_lead", "salt_fission_heater_boron",
		"salt_fission_heater_lithium", "salt_fission_heater_magnesium", "salt_fission_heater_manganese",
		"salt_fission_heater_aluminum", "salt_fission_heater_silver", "salt_fission_heater_fluorite",
		"salt_fission_heater_villiaumite", "salt_fission_heater_carobbiite", "salt_fission_heater_arsenic",
		"salt_fission_heater_liquid_nitrogen", "salt_fission_heater_liquid_helium",
		"salt_fission_heater_enderium", "salt_fission_heater_cryotheum")
		.setBlockName("saltFissionHeater2").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.saltFissionHeater2, ItemBlockMultiblockPart.class, "saltFissionHeater2", "nc.tooltip.salt_fission_heater2");
	NCBlocks.saltFissionModerator = new BlockMultiblockPart("salt_fission", false, "salt_fission_moderator").setBlockName("saltFissionModerator").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.saltFissionModerator, ItemBlockMultiblockPart.class, "saltFissionModerator", "nc.tooltip.salt_fission_moderator");
	// Красный порт: два состояния в одном блоке (0 — выключен, 1 — включён).
	NCBlocks.saltFissionRedstonePort = new BlockMultiblockPart("salt_fission", false, "salt_fission_redstone_port_off", "salt_fission_redstone_port_on").setBlockName("saltFissionRedstonePort").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.saltFissionRedstonePort, ItemBlockMultiblockPart.class, "saltFissionRedstonePort", "nc.tooltip.salt_fission_redstone_port");
	NCBlocks.saltFissionRetriever = new BlockMultiblockPart("salt_fission", false, "salt_fission_retriever").setBlockName("saltFissionRetriever").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.saltFissionRetriever, ItemBlockMultiblockPart.class, "saltFissionRetriever", "nc.tooltip.salt_fission_retriever");
	NCBlocks.saltFissionVent = new BlockMultiblockPart("salt_fission", false, "salt_fission_vent").setBlockName("saltFissionVent").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.saltFissionVent, ItemBlockMultiblockPart.class, "saltFissionVent", "nc.tooltip.salt_fission_vent");
	NCBlocks.saltFissionVessel = new BlockMultiblockPart("salt_fission", false, "salt_fission_vessel").setBlockName("saltFissionVessel").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.saltFissionVessel, ItemBlockMultiblockPart.class, "saltFissionVessel", "nc.tooltip.salt_fission_vessel");

	// --- Твёрдотопливный реактор деления ---
	NCBlocks.solidFissionControllerIdle = new BlockSolidFissionController(false).setBlockName("solidFissionControllerIdle").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(20F).setHardness(5F);
	GameRegistry.registerBlock(NCBlocks.solidFissionControllerIdle, ItemBlockSolidFission.class, "solidFissionControllerIdle");
	NCBlocks.solidFissionControllerActive = new BlockSolidFissionController(true).setBlockName("solidFissionControllerActive").setStepSound(Block.soundTypeMetal).setResistance(20F).setHardness(5F);
	GameRegistry.registerBlock(NCBlocks.solidFissionControllerActive, ItemBlockSolidFission.class, "solidFissionControllerActive");
	NCBlocks.solidFissionFrame = new BlockMultiblockPart("salt_fission", false, "salt_fission_frame").setBlockName("solidFissionFrame").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.solidFissionFrame, ItemBlockMultiblockPart.class, "solidFissionFrame", "nc.tooltip.solid_fission_frame");
	NCBlocks.solidFissionWall = new BlockMultiblockPart("salt_fission", false, "salt_fission_wall").setBlockName("solidFissionWall").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.solidFissionWall, ItemBlockMultiblockPart.class, "solidFissionWall", "nc.tooltip.solid_fission_wall");
	NCBlocks.solidFissionGlass = new BlockMultiblockPart("salt_fission", true, "salt_fission_glass").setBlockName("solidFissionGlass").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeGlass);
	GameRegistry.registerBlock(NCBlocks.solidFissionGlass, ItemBlockMultiblockPart.class, "solidFissionGlass", "nc.tooltip.solid_fission_glass");
	NCBlocks.solidFissionPort = new BlockMultiblockPart("salt_fission", false, "salt_fission_computer_port").setBlockName("solidFissionPort").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.solidFissionPort, ItemBlockMultiblockPart.class, "solidFissionPort", "nc.tooltip.solid_fission_port");
	NCBlocks.solidFissionCell0 = new BlockSolidFissionCell(0, 16).setBlockName("solidFissionCell0").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.solidFissionCell0, ItemBlockSolidFissionCell.class, "solidFissionCell0");
	NCBlocks.solidFissionCell1 = new BlockSolidFissionCell(16, 16).setBlockName("solidFissionCell1").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.solidFissionCell1, ItemBlockSolidFissionCell.class, "solidFissionCell1");
	NCBlocks.solidFissionCell2 = new BlockSolidFissionCell(32, 16).setBlockName("solidFissionCell2").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.solidFissionCell2, ItemBlockSolidFissionCell.class, "solidFissionCell2");
	NCBlocks.solidFissionCell3 = new BlockSolidFissionCell(48, 10).setBlockName("solidFissionCell3").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.solidFissionCell3, ItemBlockSolidFissionCell.class, "solidFissionCell3");
	NCBlocks.solidFissionSource = new BlockMultiblockPart("reactor", false, "graphiteBlock", "speedBlock", "reactorBlock").setBlockName("solidFissionSource").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.solidFissionSource, ItemBlockMultiblockPart.class, "solidFissionSource", "nc.tooltip.solid_fission_source");
	NCBlocks.solidFissionReflector = new BlockMultiblockPart("reactor", false, "graphiteBlock", "reactorBlock").setBlockName("solidFissionReflector").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.solidFissionReflector, ItemBlockMultiblockPart.class, "solidFissionReflector", "nc.tooltip.solid_fission_reflector");
	// The 1.7.10 legacy Fission Reactor has no neutron-path simulation, so
	// these shield variants use the Solid Fission transport model.
	NCBlocks.solidFissionShield = new BlockMultiblockPart("reactor", false,
		"boronSilverShield", "gadoliniumSamariumShield").setBlockName("solidFissionShield").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal);
	GameRegistry.registerBlock(NCBlocks.solidFissionShield, ItemBlockMultiblockPart.class, "solidFissionShield", "nc.tooltip.solid_fission_shield");

	// Pebble Fission reuses validated Solid Fission casing and neutron parts.
	NCBlocks.pebbleFissionControllerIdle = new BlockPebbleFissionController(false).setBlockName("pebbleFissionControllerIdle").setCreativeTab(NuclearCraft.tabNC).setStepSound(Block.soundTypeMetal).setResistance(20F).setHardness(5F);
	GameRegistry.registerBlock(NCBlocks.pebbleFissionControllerIdle, ItemBlockPebbleFissionController.class, "pebbleFissionControllerIdle");
	NCBlocks.pebbleFissionControllerActive = new BlockPebbleFissionController(true).setBlockName("pebbleFissionControllerActive").setStepSound(Block.soundTypeMetal).setResistance(20F).setHardness(5F);
	GameRegistry.registerBlock(NCBlocks.pebbleFissionControllerActive, ItemBlockPebbleFissionController.class, "pebbleFissionControllerActive");
	NCBlocks.pebbleFissionChamber = new BlockPebbleFissionChamber().setBlockName("pebbleFissionChamber");
	GameRegistry.registerBlock(NCBlocks.pebbleFissionChamber, ItemBlockPebbleFissionChamber.class, "pebbleFissionChamber");
	NCBlocks.pebbleFissionCooler = new BlockPebbleFissionCooler().setBlockName("pebbleFissionCooler");
	GameRegistry.registerBlock(NCBlocks.pebbleFissionCooler, ItemBlockSimpleMachine.PebbleFissionCooler.class, "pebbleFissionCooler");
	
	// Рецепты блоков, созданных выше: их нельзя добавлять в addRecipes(),
	// потому что на тот момент блоки турбины, конденсатора, солевого реактора
	// и сферы ещё null — Forge считал такие рецепты мёртвыми и выбрасывал.
	NCRecipeRegistry.addLateRecipes();
	}
}
