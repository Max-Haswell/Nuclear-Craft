package nc.gui;

import cpw.mods.fml.common.network.IGuiHandler;
import cpw.mods.fml.common.network.NetworkRegistry;
import nc.NuclearCraft;
import nc.container.accelerator.ContainerSynchrotron;
import nc.container.crafting.ContainerNuclearWorkspace;
import nc.container.generator.ContainerDecayGenerator;
import nc.container.generator.ContainerFissionReactor;
import nc.container.generator.ContainerFissionReactorSteam;
import nc.container.generator.ContainerFusionReactor;
import nc.container.generator.ContainerFusionReactorSteam;
import nc.container.generator.ContainerReactionGenerator;
import nc.container.machine.ContainerAlloyFurnace;
import nc.container.machine.ContainerAssembler;
import nc.container.machine.ContainerCentrifuge;
import nc.container.machine.ContainerChemicalReactor;
import nc.container.machine.ContainerCollector;
import nc.container.machine.ContainerCooler;
import nc.container.machine.ContainerCrusher;
import nc.container.machine.ContainerCrystallizer;
import nc.container.machine.ContainerDissolver;
import nc.container.machine.ContainerEnricher;
import nc.container.machine.ContainerElectricCrusher;
import nc.container.machine.ContainerElectricFurnace;
import nc.container.machine.ContainerElectrolyser;
import nc.container.machine.ContainerFactory;
import nc.container.machine.ContainerFluidExtractor;
import nc.container.machine.ContainerFurnace;
import nc.container.machine.ContainerHastener;
import nc.container.machine.ContainerHeliumExtractor;
import nc.container.machine.ContainerInfuser;
import nc.container.machine.ContainerIngotFormer;
import nc.container.machine.ContainerFuelReprocessor;
import nc.container.machine.ContainerExtractor;
import nc.container.machine.ContainerIoniser;
import nc.container.machine.ContainerIrradiator;
import nc.container.machine.ContainerManufactory;
import nc.container.machine.ContainerMelter;
import nc.container.machine.ContainerNuclearFurnace;
import nc.container.machine.ContainerOxidiser;
import nc.container.machine.ContainerPressurizer;
import nc.container.machine.ContainerRecycler;
import nc.container.machine.ContainerRockCrusher;
import nc.container.machine.ContainerSaltMixer;
import nc.container.machine.ContainerSeparator;
import nc.container.machine.ContainerSupercoolerProcessor;
import nc.container.multiblock.ContainerHeatExchanger;
import nc.container.multiblock.ContainerPebbleFissionChamber;
import nc.container.quantum.ContainerQuantumComputer;
import nc.container.radiation.ContainerScrubber;
import nc.container.turbine.ContainerTurbine;
import nc.gui.accelerator.GuiSynchrotron;
import nc.gui.crafting.GuiNuclearWorkspace;
import nc.gui.generator.GuiDecayGenerator;
import nc.gui.generator.GuiFissionReactor;
import nc.gui.generator.GuiFissionReactorSteam;
import nc.gui.generator.GuiFusionReactor;
import nc.gui.generator.GuiFusionReactorSteam;
import nc.gui.generator.GuiReactionGenerator;
import nc.gui.machine.GuiAlloyFurnace;
import nc.gui.machine.GuiAssembler;
import nc.gui.machine.GuiCentrifuge;
import nc.gui.machine.GuiChemicalReactor;
import nc.gui.machine.GuiCollector;
import nc.gui.machine.GuiCooler;
import nc.gui.machine.GuiCrusher;
import nc.gui.machine.GuiCrystallizer;
import nc.gui.machine.GuiDissolver;
import nc.gui.machine.GuiEnricher;
import nc.gui.machine.GuiElectricCrusher;
import nc.gui.machine.GuiElectricFurnace;
import nc.gui.machine.GuiElectrolyser;
import nc.gui.machine.GuiFactory;
import nc.gui.machine.GuiFluidExtractor;
import nc.gui.machine.GuiFurnace;
import nc.gui.machine.GuiHastener;
import nc.gui.machine.GuiHeliumExtractor;
import nc.gui.machine.GuiInfuser;
import nc.gui.machine.GuiIngotFormer;
import nc.gui.machine.GuiFuelReprocessor;
import nc.gui.machine.GuiExtractor;
import nc.gui.machine.GuiIoniser;
import nc.gui.machine.GuiIrradiator;
import nc.gui.machine.GuiManufactory;
import nc.gui.machine.GuiMelter;
import nc.gui.machine.GuiNuclearFurnace;
import nc.gui.machine.GuiOxidiser;
import nc.gui.machine.GuiPressurizer;
import nc.gui.machine.GuiRecycler;
import nc.gui.machine.GuiRockCrusher;
import nc.gui.machine.GuiSaltMixer;
import nc.gui.machine.GuiSeparator;
import nc.gui.machine.GuiSupercoolerProcessor;
import nc.gui.multiblock.GuiHeatExchanger;
import nc.gui.multiblock.GuiPebbleFissionChamber;
import nc.gui.quantum.GuiQuantumComputer;
import nc.gui.radiation.GuiScrubber;
import nc.gui.turbine.GuiTurbine;
import nc.tile.accelerator.TileSynchrotron;
import nc.tile.crafting.TileNuclearWorkspace;
import nc.tile.generator.TileDecayGenerator;
import nc.tile.generator.TileFissionReactor;
import nc.tile.generator.TileFissionReactorSteam;
import nc.tile.generator.TileFusionReactor;
import nc.tile.generator.TileFusionReactorSteam;
import nc.tile.generator.TileReactionGenerator;
import nc.tile.machine.TileAlloyFurnace;
import nc.tile.machine.TileAssembler;
import nc.tile.machine.TileCentrifuge;
import nc.tile.machine.TileChemicalReactor;
import nc.tile.machine.TileCollector;
import nc.tile.machine.TileCooler;
import nc.tile.machine.TileCrusher;
import nc.tile.machine.TileCrystallizer;
import nc.tile.machine.TileDissolver;
import nc.tile.machine.TileEnricher;
import nc.tile.machine.TileElectricCrusher;
import nc.tile.machine.TileElectricFurnace;
import nc.tile.machine.TileElectrolyser;
import nc.tile.machine.TileFactory;
import nc.tile.machine.TileFluidExtractor;
import nc.tile.machine.TileFurnace;
import nc.tile.machine.TileHastener;
import nc.tile.machine.TileHeliumExtractor;
import nc.tile.machine.TileInfuser;
import nc.tile.machine.TileIngotFormer;
import nc.tile.machine.TileFuelReprocessor;
import nc.tile.machine.TileExtractor;
import nc.tile.machine.TileIoniser;
import nc.tile.machine.TileIrradiator;
import nc.tile.machine.TileManufactory;
import nc.tile.machine.TileMelter;
import nc.tile.machine.TileNuclearFurnace;
import nc.tile.machine.TileOxidiser;
import nc.tile.machine.TilePressurizer;
import nc.tile.machine.TileRecycler;
import nc.tile.machine.TileRockCrusher;
import nc.tile.machine.TileSaltMixer;
import nc.tile.machine.TileSeparator;
import nc.tile.machine.TileSupercoolerProcessor;
import nc.tile.multiblock.TileHeatExchanger;
import nc.tile.multiblock.TileSolidFission;
import nc.tile.quantum.TileQuantumComputer;
import nc.tile.radiation.TileScrubber;
import nc.tile.turbine.TileTurbine;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;



public class GuiHandler implements IGuiHandler {
	
	public GuiHandler() {
		NetworkRegistry.INSTANCE.registerGuiHandler(NuclearCraft.instance, this);
	}

	public Object getServerGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z) {
		TileEntity entity = world.getTileEntity(x, y, z);
		
		if (entity != null) {
			switch(ID) {
				case 0:
					if(entity instanceof TileNuclearFurnace) return new ContainerNuclearFurnace(player.inventory, (TileNuclearFurnace) entity);
					return null;
				case 1:
					if(entity instanceof TileFurnace) return new ContainerFurnace(player.inventory, (TileFurnace) entity);
					return null;
				case 2:
					if(entity instanceof TileCrusher) return new ContainerCrusher(player.inventory, (TileCrusher) entity);
					return null;
				case 3:
					if(entity instanceof TileElectricCrusher) return new ContainerElectricCrusher(player.inventory, (TileElectricCrusher) entity);
					return null;
				case 4:
					if(entity instanceof TileElectricFurnace) return new ContainerElectricFurnace(player.inventory, (TileElectricFurnace) entity);
					return null;
				case 5:
					if(entity instanceof TileReactionGenerator) return new ContainerReactionGenerator(player.inventory, (TileReactionGenerator) entity);
					return null;
				case 6:
					if(entity instanceof TileSeparator) return new ContainerSeparator(player.inventory, (TileSeparator) entity);
					return null;
				case 7:
					if(entity instanceof TileHastener) return new ContainerHastener(player.inventory, (TileHastener) entity);
					return null;
				case 24:
					if(entity instanceof TileMelter) return new ContainerMelter(player.inventory, (TileMelter) entity);
					return null;
				case 33:
					if(entity instanceof TileAlloyFurnace) return new ContainerAlloyFurnace(player.inventory, (TileAlloyFurnace) entity);
					return null;
				case 34:
					if(entity instanceof TileManufactory) return new ContainerManufactory(player.inventory, (TileManufactory) entity);
					return null;
				case 35:
					if(entity instanceof TileRockCrusher) return new ContainerRockCrusher(player.inventory, (TileRockCrusher) entity);
					return null;
				case 40:
					if(entity instanceof TileIngotFormer) return new ContainerIngotFormer(player.inventory, (TileIngotFormer) entity);
					return null;
				case 41:
					if(entity instanceof TileFuelReprocessor) return new ContainerFuelReprocessor(player.inventory, (TileFuelReprocessor) entity);
					return null;
				case 42:
					if(entity instanceof TileExtractor) return new ContainerExtractor(player.inventory, (TileExtractor) entity);
					return null;
				case 43:
					if(entity instanceof nc.tile.multiblock.TileDistiller) return new nc.container.multiblock.ContainerDistiller(player.inventory, (nc.tile.multiblock.TileDistiller) entity);
					return null;
				case 44:
					if(entity instanceof nc.tile.multiblock.TileElectrolyserMultiblock) return new nc.container.multiblock.ContainerElectrolyserMulti(player.inventory, (nc.tile.multiblock.TileElectrolyserMultiblock) entity);
					return null;
				case 45:
					if(entity instanceof nc.tile.multiblock.TileAssemblerMultiblock) return new nc.container.multiblock.ContainerAssemblerMultiblock(player.inventory, (nc.tile.multiblock.TileAssemblerMultiblock) entity);
					return null;
				case 46:
					if(entity instanceof nc.tile.multiblock.TileEnergyStorageMultiblock) return new nc.container.multiblock.ContainerMultiblockSimple(player.inventory);
					return null;
				case 47:
					if(entity instanceof nc.tile.multiblock.TileRTGMultiblock) return new nc.container.multiblock.ContainerMultiblockSimple(player.inventory);
					return null;
				case 48:
					if(entity instanceof nc.tile.multiblock.TileBatteryMultiblock) return new nc.container.multiblock.ContainerMultiblockSimple(player.inventory);
					return null;
				case 49:
					if(entity instanceof nc.tile.multiblock.TileDecayPoolMultiblock) return new nc.container.multiblock.ContainerDecayPoolMultiblock(player.inventory, (nc.tile.multiblock.TileDecayPoolMultiblock) entity);
					return null;
				case 50:
					if(entity instanceof nc.tile.multiblock.TileInfiltratorMultiblock) return new nc.container.multiblock.ContainerInfiltrator(player.inventory, (nc.tile.multiblock.TileInfiltratorMultiblock) entity);
					return null;
				case 39:
					if(entity instanceof TileSupercoolerProcessor) return new ContainerSupercoolerProcessor(player.inventory, (TileSupercoolerProcessor) entity);
					return null;
				case 51:
					if(entity instanceof TileQuantumComputer) return new ContainerQuantumComputer((TileQuantumComputer) entity);
					return null;
				case 52:
					if(entity instanceof TileEnricher) return new ContainerEnricher(player.inventory, (TileEnricher) entity);
					return null;
				case 53:
					if(entity instanceof TileScrubber) return new ContainerScrubber(player.inventory, (TileScrubber) entity);
					return null;
				case 54:
					if(entity instanceof nc.tile.multiblock.TilePebbleFissionChamber) {
						return new ContainerPebbleFissionChamber(player.inventory,
							(nc.tile.multiblock.TilePebbleFissionChamber) entity);
					}
					return null;
				case 38:
					if(entity instanceof TileSaltMixer) return new ContainerSaltMixer(player.inventory, (TileSaltMixer) entity);
					return null;
				case 37:
					if(entity instanceof TileChemicalReactor) return new ContainerChemicalReactor(player.inventory, (TileChemicalReactor) entity);
					return null;
				case 36:
					if(entity instanceof TileCentrifuge) return new ContainerCentrifuge(player.inventory, (TileCentrifuge) entity);
					return null;
				case 25:
					if(entity instanceof TilePressurizer) return new ContainerPressurizer(player.inventory, (TilePressurizer) entity);
					return null;
				case 26:
					if(entity instanceof TileCrystallizer) return new ContainerCrystallizer(player.inventory, (TileCrystallizer) entity);
					return null;
				case 27:
					if(entity instanceof TileInfuser) return new ContainerInfuser(player.inventory, (TileInfuser) entity);
					return null;
				case 28:
					if(entity instanceof TileDecayGenerator) return new ContainerDecayGenerator(player.inventory, (TileDecayGenerator) entity);
					return null;
				case 29:
					if(entity instanceof TileFluidExtractor) return new ContainerFluidExtractor(player.inventory, (TileFluidExtractor) entity);
					return null;
				case 30:
					if(entity instanceof TileDissolver) return new ContainerDissolver(player.inventory, (TileDissolver) entity);
					return null;
				case 31:
					if(entity instanceof TileTurbine) return new ContainerTurbine(player.inventory, (TileTurbine) entity);
					return null;
				case 32:
					if(entity instanceof TileHeatExchanger) return new ContainerHeatExchanger(player.inventory, (TileHeatExchanger) entity);
					if(entity instanceof nc.tile.multiblock.TileTurbine || entity instanceof nc.tile.multiblock.TileSaltFission || entity instanceof TileSolidFission || entity instanceof nc.tile.multiblock.TileCondenser) {
						return new nc.container.multiblock.ContainerMultiblockSimple(player.inventory, entity);
					}
					if(entity instanceof nc.tile.multiblock.TileDistiller) {
						return new nc.container.multiblock.ContainerDistiller(player.inventory, (nc.tile.multiblock.TileDistiller) entity);
					}
					if(entity instanceof nc.tile.multiblock.TileElectrolyserMultiblock) {
						return new nc.container.multiblock.ContainerElectrolyserMulti(player.inventory, (nc.tile.multiblock.TileElectrolyserMultiblock) entity);
					}
					if(entity instanceof nc.tile.multiblock.TileAssemblerMultiblock) {
						return new nc.container.multiblock.ContainerAssemblerMultiblock(player.inventory, (nc.tile.multiblock.TileAssemblerMultiblock) entity);
					}
					if(entity instanceof nc.tile.multiblock.TileEnergyStorageMultiblock) {
						return new nc.container.multiblock.ContainerMultiblockSimple(player.inventory);
					}
					if(entity instanceof nc.tile.multiblock.TileRTGMultiblock) {
						return new nc.container.multiblock.ContainerMultiblockSimple(player.inventory);
					}
					if(entity instanceof nc.tile.multiblock.TileBatteryMultiblock) {
						return new nc.container.multiblock.ContainerMultiblockSimple(player.inventory);
					}
					if(entity instanceof nc.tile.multiblock.TileDecayPoolMultiblock) {
						return new nc.container.multiblock.ContainerDecayPoolMultiblock(player.inventory, (nc.tile.multiblock.TileDecayPoolMultiblock) entity);
					}
					return null;
				case 8:
					if(entity instanceof TileFissionReactor) return new ContainerFissionReactor(player.inventory, (TileFissionReactor) entity);
					return null;
				case 9:
					if(entity instanceof TileNuclearWorkspace) return new ContainerNuclearWorkspace(player.inventory, world, x, y, z, (TileNuclearWorkspace) entity);
					return null;
				case 10:
					if(entity instanceof TileCollector) return new ContainerCollector(player.inventory, (TileCollector) entity);
					return null;
				case 11:
					if(entity instanceof TileFusionReactor) return new ContainerFusionReactor(player.inventory, (TileFusionReactor) entity);
					return null;
				case 12:
					if(entity instanceof TileElectrolyser) return new ContainerElectrolyser(player.inventory, (TileElectrolyser) entity);
					return null;
				case 13:
					if(entity instanceof TileOxidiser) return new ContainerOxidiser(player.inventory, (TileOxidiser) entity);
					return null;
				case 14:
					if(entity instanceof TileIoniser) return new ContainerIoniser(player.inventory, (TileIoniser) entity);
					return null;
				case 15:
					if(entity instanceof TileIrradiator) return new ContainerIrradiator(player.inventory, (TileIrradiator) entity);
					return null;
				case 16:
					if(entity instanceof TileCooler) return new ContainerCooler(player.inventory, (TileCooler) entity);
					return null;
				case 17:
					if(entity instanceof TileFactory) return new ContainerFactory(player.inventory, (TileFactory) entity);
					return null;
				case 18:
					if(entity instanceof TileHeliumExtractor) return new ContainerHeliumExtractor(player.inventory, (TileHeliumExtractor) entity);
					return null;
				case 19:
					if(entity instanceof TileSynchrotron) return new ContainerSynchrotron(player.inventory, (TileSynchrotron) entity);
					return null;
				case 20:
					if(entity instanceof TileAssembler) return new ContainerAssembler(player.inventory, (TileAssembler) entity);
					return null;
				case 21:
					if(entity instanceof TileFissionReactorSteam) return new ContainerFissionReactorSteam(player.inventory, (TileFissionReactorSteam) entity);
					return null;
				case 22:
					if(entity instanceof TileFusionReactorSteam) return new ContainerFusionReactorSteam(player.inventory, (TileFusionReactorSteam) entity);
					return null;
				case 23:
					if(entity instanceof TileRecycler) return new ContainerRecycler(player.inventory, (TileRecycler) entity);
					return null;
			}
		}
		return null;
	}

	public Object getClientGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z) {
		TileEntity entity = world.getTileEntity(x, y, z);
		if (entity != null) {
			switch(ID) {
				case 0:
					if(entity instanceof TileNuclearFurnace) return new GuiNuclearFurnace(player.inventory, (TileNuclearFurnace) entity);
					return null;
				case 1:
					if(entity instanceof TileFurnace) return new GuiFurnace(player.inventory, (TileFurnace) entity);
					return null;
				case 2:
					if(entity instanceof TileCrusher) return new GuiCrusher(player.inventory, (TileCrusher) entity);
					return null;
				case 3:
					if(entity instanceof TileElectricCrusher) return new GuiElectricCrusher(player.inventory, (TileElectricCrusher) entity);
					return null;
				case 4:
					if(entity instanceof TileElectricFurnace) return new GuiElectricFurnace(player.inventory, (TileElectricFurnace) entity);
					return null;
				case 5:
					if(entity instanceof TileReactionGenerator) return new GuiReactionGenerator(player.inventory, (TileReactionGenerator) entity);
					return null;
				case 6:
					if(entity instanceof TileSeparator) return new GuiSeparator(player.inventory, (TileSeparator) entity);
					return null;
				case 7:
					if(entity instanceof TileHastener) return new GuiHastener(player.inventory, (TileHastener) entity);
					return null;
				case 24:
					if(entity instanceof TileMelter) return new GuiMelter(player.inventory, (TileMelter) entity);
					return null;
				case 33:
					if(entity instanceof TileAlloyFurnace) return new GuiAlloyFurnace(player.inventory, (TileAlloyFurnace) entity);
					return null;
				case 34:
					if(entity instanceof TileManufactory) return new GuiManufactory(player.inventory, (TileManufactory) entity);
					return null;
				case 35:
					if(entity instanceof TileRockCrusher) return new GuiRockCrusher(player.inventory, (TileRockCrusher) entity);
					return null;
				case 40:
					if(entity instanceof TileIngotFormer) return new GuiIngotFormer(player.inventory, (TileIngotFormer) entity);
					return null;
				case 41:
					if(entity instanceof TileFuelReprocessor) return new GuiFuelReprocessor(player.inventory, (TileFuelReprocessor) entity);
					return null;
				case 42:
					if(entity instanceof TileExtractor) return new GuiExtractor(player.inventory, (TileExtractor) entity);
					return null;
				case 43:
					if(entity instanceof nc.tile.multiblock.TileDistiller) return new nc.gui.multiblock.GuiDistiller(player.inventory, (nc.tile.multiblock.TileDistiller) entity);
					return null;
				case 44:
					if(entity instanceof nc.tile.multiblock.TileElectrolyserMultiblock) return new nc.gui.multiblock.GuiElectrolyserMulti(player.inventory, (nc.tile.multiblock.TileElectrolyserMultiblock) entity);
					return null;
				case 45:
					if(entity instanceof nc.tile.multiblock.TileAssemblerMultiblock) return new nc.gui.multiblock.GuiAssemblerMultiblock(player.inventory, (nc.tile.multiblock.TileAssemblerMultiblock) entity);
					return null;
				case 46:
					if(entity instanceof nc.tile.multiblock.TileEnergyStorageMultiblock) return new nc.gui.multiblock.GuiEnergyStorageMultiblock(player.inventory, (nc.tile.multiblock.TileEnergyStorageMultiblock) entity);
					return null;
				case 47:
					if(entity instanceof nc.tile.multiblock.TileRTGMultiblock) return new nc.gui.multiblock.GuiRTGMultiblock(player.inventory, (nc.tile.multiblock.TileRTGMultiblock) entity);
					return null;
				case 48:
					if(entity instanceof nc.tile.multiblock.TileBatteryMultiblock) return new nc.gui.multiblock.GuiBatteryMultiblock(player.inventory, (nc.tile.multiblock.TileBatteryMultiblock) entity);
					return null;
				case 49:
					if(entity instanceof nc.tile.multiblock.TileDecayPoolMultiblock) return new nc.gui.multiblock.GuiDecayPoolMultiblock(player.inventory, (nc.tile.multiblock.TileDecayPoolMultiblock) entity);
					return null;
				case 50:
					if(entity instanceof nc.tile.multiblock.TileInfiltratorMultiblock) return new nc.gui.multiblock.GuiInfiltrator(player.inventory, (nc.tile.multiblock.TileInfiltratorMultiblock) entity);
					return null;
				case 39:
					if(entity instanceof TileSupercoolerProcessor) return new GuiSupercoolerProcessor(player.inventory, (TileSupercoolerProcessor) entity);
					return null;
				case 38:
					if(entity instanceof TileSaltMixer) return new GuiSaltMixer(player.inventory, (TileSaltMixer) entity);
					return null;
				case 37:
					if(entity instanceof TileChemicalReactor) return new GuiChemicalReactor(player.inventory, (TileChemicalReactor) entity);
					return null;
				case 36:
					if(entity instanceof TileCentrifuge) return new GuiCentrifuge(player.inventory, (TileCentrifuge) entity);
					return null;
				case 25:
					if(entity instanceof TilePressurizer) return new GuiPressurizer(player.inventory, (TilePressurizer) entity);
					return null;
				case 26:
					if(entity instanceof TileCrystallizer) return new GuiCrystallizer(player.inventory, (TileCrystallizer) entity);
					return null;
				case 27:
					if(entity instanceof TileInfuser) return new GuiInfuser(player.inventory, (TileInfuser) entity);
					return null;
				case 28:
					if(entity instanceof TileDecayGenerator) return new GuiDecayGenerator(player.inventory, (TileDecayGenerator) entity);
					return null;
				case 29:
					if(entity instanceof TileFluidExtractor) return new GuiFluidExtractor(player.inventory, (TileFluidExtractor) entity);
					return null;
				case 30:
					if(entity instanceof TileDissolver) return new GuiDissolver(player.inventory, (TileDissolver) entity);
					return null;
				case 31:
					if(entity instanceof TileTurbine) return new GuiTurbine(player.inventory, (TileTurbine) entity);
					return null;
				case 32:
					if(entity instanceof TileHeatExchanger) return new GuiHeatExchanger(player.inventory, (TileHeatExchanger) entity);
					if(entity instanceof nc.tile.multiblock.TileTurbine || entity instanceof nc.tile.multiblock.TileSaltFission || entity instanceof TileSolidFission || entity instanceof nc.tile.multiblock.TileCondenser) {
						return new nc.gui.multiblock.GuiMultiblockSimple(player.inventory, entity);
					}
					if(entity instanceof nc.tile.multiblock.TileDistiller) {
						return new nc.gui.multiblock.GuiDistiller(player.inventory, (nc.tile.multiblock.TileDistiller) entity);
					}
					if(entity instanceof nc.tile.multiblock.TileElectrolyserMultiblock) {
						return new nc.gui.multiblock.GuiElectrolyserMulti(player.inventory, (nc.tile.multiblock.TileElectrolyserMultiblock) entity);
					}
					if(entity instanceof nc.tile.multiblock.TileAssemblerMultiblock) {
						return new nc.gui.multiblock.GuiAssemblerMultiblock(player.inventory, (nc.tile.multiblock.TileAssemblerMultiblock) entity);
					}
					if(entity instanceof nc.tile.multiblock.TileEnergyStorageMultiblock) {
						return new nc.gui.multiblock.GuiEnergyStorageMultiblock(player.inventory, (nc.tile.multiblock.TileEnergyStorageMultiblock) entity);
					}
					if(entity instanceof nc.tile.multiblock.TileRTGMultiblock) {
						return new nc.gui.multiblock.GuiRTGMultiblock(player.inventory, (nc.tile.multiblock.TileRTGMultiblock) entity);
					}
					if(entity instanceof nc.tile.multiblock.TileBatteryMultiblock) {
						return new nc.gui.multiblock.GuiBatteryMultiblock(player.inventory, (nc.tile.multiblock.TileBatteryMultiblock) entity);
					}
					if(entity instanceof nc.tile.multiblock.TileDecayPoolMultiblock) {
						return new nc.gui.multiblock.GuiDecayPoolMultiblock(player.inventory, (nc.tile.multiblock.TileDecayPoolMultiblock) entity);
					}
					return null;
				case 8:
					if(entity instanceof TileFissionReactor) return new GuiFissionReactor(player.inventory, (TileFissionReactor) entity);
					return null;
				case 9:
					if(entity instanceof TileNuclearWorkspace) return new GuiNuclearWorkspace(player.inventory, world, x, y, z, (TileNuclearWorkspace) entity);
					return null;
				case 10:
					if(entity instanceof TileCollector) return new GuiCollector(player.inventory, (TileCollector) entity);
					return null;
				case 11:
					if(entity instanceof TileFusionReactor) return new GuiFusionReactor(player.inventory, (TileFusionReactor) entity);
					return null;
				case 12:
					if(entity instanceof TileElectrolyser) return new GuiElectrolyser(player.inventory, (TileElectrolyser) entity);
					return null;
				case 13:
					if(entity instanceof TileOxidiser) return new GuiOxidiser(player.inventory, (TileOxidiser) entity);
					return null;
				case 14:
					if(entity instanceof TileIoniser) return new GuiIoniser(player.inventory, (TileIoniser) entity);
					return null;
				case 15:
					if(entity instanceof TileIrradiator) return new GuiIrradiator(player.inventory, (TileIrradiator) entity);
					return null;
				case 16:
					if(entity instanceof TileCooler) return new GuiCooler(player.inventory, (TileCooler) entity);
					return null;
				case 17:
					if(entity instanceof TileFactory) return new GuiFactory(player.inventory, (TileFactory) entity);
					return null;
				case 18:
					if(entity instanceof TileHeliumExtractor) return new GuiHeliumExtractor(player.inventory, (TileHeliumExtractor) entity);
					return null;
				case 19:
					if(entity instanceof TileSynchrotron) return new GuiSynchrotron(player.inventory, (TileSynchrotron) entity);
					return null;
				case 20:
					if(entity instanceof TileAssembler) return new GuiAssembler(player.inventory, (TileAssembler) entity);
					return null;
				case 21:
					if(entity instanceof TileFissionReactorSteam) return new GuiFissionReactorSteam(player.inventory, (TileFissionReactorSteam) entity);
					return null;
				case 22:
					if(entity instanceof TileFusionReactorSteam) return new GuiFusionReactorSteam(player.inventory, (TileFusionReactorSteam) entity);
					return null;
				case 23:
					if(entity instanceof TileRecycler) return new GuiRecycler(player.inventory, (TileRecycler) entity);
					return null;
				case 51:
					if(entity instanceof TileQuantumComputer) return new GuiQuantumComputer((TileQuantumComputer) entity);
					return null;
				case 52:
					if(entity instanceof TileEnricher) return new GuiEnricher(player.inventory, (TileEnricher) entity);
					return null;
				case 53:
					if(entity instanceof TileScrubber) return new GuiScrubber(player.inventory, (TileScrubber) entity);
					return null;
				case 54:
					if(entity instanceof nc.tile.multiblock.TilePebbleFissionChamber) {
						return new GuiPebbleFissionChamber(player.inventory,
							(nc.tile.multiblock.TilePebbleFissionChamber) entity);
					}
					return null;
			}
		}
		return null;
	}
}