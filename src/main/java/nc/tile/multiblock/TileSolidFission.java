package nc.tile.multiblock;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import nc.NuclearCraft;
import nc.block.NCBlocks;
import nc.block.multiblock.BlockSolidFissionCell;
import nc.block.multiblock.BlockSolidFissionController;
import nc.crafting.multiblock.SolidFissionRecipes;
import nc.multiblock.MultiblockCubeValidator;
import nc.util.MultiblockEnergy;
import nc.util.NCDirty;
import net.minecraft.block.Block;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;

/** Solid Fuel Fission multiblock: fuel burn, bounded neutron transport and heat conversion. */
public class TileSolidFission extends TileMultiblockMachine {

	public static final int CAPACITY = 2000000;
	public static final int TANK_CAPACITY = 32000;
	public static final long HEAT_CAPACITY = 4800000L;

	private static final class ActiveRadiationSource {
		final double level;
		final long tick;

		ActiveRadiationSource(double level, long tick) {
			this.level = level;
			this.tick = tick;
		}
	}

	/** Short-lived, non-persistent cell sources; stale entries vanish after a controller unloads. */
	private static final Map<World, Map<Long, ActiveRadiationSource>> ACTIVE_RADIATION =
		Collections.synchronizedMap(new WeakHashMap<World, Map<Long, ActiveRadiationSource>>());

	public int steamOutput;
	public int generation;
	public int cells;
	public int moderators;
	public int reflectors;
	public int shields;
	public int sources;
	public int heatPerTick;
	public int fuelBurnPercent;
	public int criticalFuelCells;
	public int totalNeutronFlux;
	/** Mean reactor heat output relative to the unmodified fuel heat. */
	public double meanHeatMultiplier;
	/** Mean effective heating relative to the unmodified fuel heat. */
	public double meanEfficiency;

	private MultiblockCubeValidator.Result structure;
	private boolean active;
	private boolean meltedDown;
	private int lastComparatorSignal = -1;
	private int lastControllerPower;
	private long lastFluxUpdateTime = Long.MIN_VALUE;
	private long[] burnDirtyState;
	private FluxState cachedFlux;
	private boolean fluxDirty = true;

	private static final int[][] DIRECTIONS = new int[][] {
		{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}
	};

	/** {worldX, worldY, worldZ, cellCode, localX, localY, localZ}. */
	protected final List<int[]> cellList = new ArrayList<int[]>();
	/** {worldX, worldY, worldZ, metadata, localX, localY, localZ}. */
	private final List<int[]> sourceList = new ArrayList<int[]>();
	/** Fuel progress and optional decay fractions, indexed by world position and fuel code. */
	private final Map<String, CellState> cellStates = new HashMap<String, CellState>();
	private final Set<Long> activeRadiationPositions = new HashSet<Long>();

	private static final class CellState {
		int burnProgress;
		double fractionalBurnProgress;
		double decayHeat;
		double iodine;
		double poison;

		void update(double factor, boolean processing, boolean decayEnabled, int buildUpTime) {
			if (!decayEnabled || factor <= 0D) {
				decayHeat = iodine = poison = 0D;
				return;
			}
			double buildup = Math.max(1, buildUpTime);
			if (processing) {
				decayHeat = approach(decayHeat, factor, buildup);
				iodine = approach(iodine, 5D * factor, buildup);
				poison = approach(poison, factor, buildup);
			} else {
				double decayStep = Math.min(decayHeat, Math.max(factor, decayHeat) / 6000D);
				double iodineStep = Math.min(iodine, Math.max(5D * factor, iodine) / 8000D);
				double poisonStep = Math.min(poison, Math.max(factor, poison) / 12000D);
				decayHeat -= decayStep;
				iodine = Math.max(0D, iodine - iodineStep + 5D * decayStep);
				poison = Math.max(0D, poison - poisonStep + 5D * iodineStep);
			}
		}

		private static double approach(double value, double target, double time) {
			return Math.max(0D, Math.min(target, value + (target - value) / time));
		}
	}

	protected static final class FluxState {
		final long[] flux;
		final int[] lines;
		final double[] moderatorEfficiencyTotal;
		final double[] moderatorEfficiency;
		final double[] sourceEfficiency;
		final boolean[] valid;
		final boolean[] producing;
		final boolean[] emitted;
		final boolean[] critical;
		final SolidFissionRecipes.FuelInfo[] fuels;
		int criticalCells;
		int totalFlux;
		/** Heat and effective heating captured by neutron shields this cycle. */
		double shieldHeat;
		double shieldEffectiveHeat;

		FluxState(int size) {
			flux = new long[size];
			lines = new int[size];
			moderatorEfficiencyTotal = new double[size];
			moderatorEfficiency = new double[size];
			sourceEfficiency = new double[size];
			valid = new boolean[size];
			producing = new boolean[size];
			emitted = new boolean[size];
			critical = new boolean[size];
			fuels = new SolidFissionRecipes.FuelInfo[size];
			for (int i = 0; i < size; i++) sourceEfficiency[i] = 1D;
		}
	}

	public TileSolidFission() {
		super(CAPACITY, 10000, TANK_CAPACITY, HEAT_CAPACITY);
	}

	/** Hooks used by related fission controllers that share the neutron and heat model. */
	protected Block idleControllerBlock() { return NCBlocks.solidFissionControllerIdle; }
	protected Block activeControllerBlock() { return NCBlocks.solidFissionControllerActive; }
	protected boolean isControllerBlock(Block block) {
		return block == idleControllerBlock() || block == activeControllerBlock();
	}
	protected void updateControllerBlockState(boolean active, int x, int y, int z) {
		BlockSolidFissionController.updateBlockState(active, worldObj, x, y, z);
	}
	protected int maximumStructureLength() { return Math.max(3, NuclearCraft.solidFissionMaxLength); }
	protected int neutronReach() { return NuclearCraft.solidFissionNeutronReach; }
	protected int fuelCodeCount() { return SolidFissionRecipes.cellVariantCount(); }
	protected SolidFissionRecipes.FuelInfo fuelInfo(int code) { return SolidFissionRecipes.fuelInfo(code); }
	protected int fuelCellCodeAt(int x, int y, int z, Block block, int meta) {
		return block instanceof BlockSolidFissionCell ? ((BlockSolidFissionCell) block).fuelCode(meta) : -1;
	}
	/** Related reactor types may pause a fuel position when its product cannot be stored. */
	protected boolean canRunFuelCell(int[] cell, SolidFissionRecipes.FuelInfo fuel) { return true; }
	/** Prime a fuel cell without an external source when its fuel permits self-priming. */
	protected boolean shouldSeedFuelCell(int[] cell, SolidFissionRecipes.FuelInfo fuel) { return fuel.selfPriming; }
	/** Criticality threshold used by this fuel geometry. */
	protected int fuelCriticality(SolidFissionRecipes.FuelInfo fuel, int[] cell, double poison) {
		return fuel.criticalityAtPoison(poison);
	}
	/** Flux injected by an external source or self-priming fuel. */
	protected long fuelSeedFlux(SolidFissionRecipes.FuelInfo fuel, int[] cell, double poison, boolean selfPriming) {
		return Math.max(1L, fuelCriticality(fuel, cell, poison));
	}
	/** Whether this fuel position belongs to a neutron-producing, already-primed group. */
	protected boolean isFuelPrimed(int[] cell) { return false; }
	/** Floating-point criticality used by fuel-specific flux-efficiency curves. */
	protected double fuelFloatingPointCriticality(SolidFissionRecipes.FuelInfo fuel, int[] cell, double poison) {
		return fuelCriticality(fuel, cell, poison);
	}
	/** Whether the fuel's current flux satisfies its reactor-specific criticality. */
	protected boolean isFuelCritical(FluxState result, int index, int[] cell, double poison) {
		return result.flux[index] >= fuelCriticality(result.fuels[index], cell, poison);
	}
	/** Neutron flux emitted along one line from a producing fuel position. */
	protected long fuelNeutronLineFlux(SolidFissionRecipes.FuelInfo fuel, int[] cell, double poison) {
		return Math.max((long) fuel.intrinsicFlux, fuelCriticality(fuel, cell, poison));
	}
	/** Geometry-specific heat multiplier for the number of incoming neutron lines. */
	protected double fuelHeatLineMultiplier(int lineMultiplier) { return Math.max(1, lineMultiplier); }
	/** Per-cell hooks let pebble fuel bunches apply their shared neutron/heat model. */
	protected void onFluxCalculationStarted() {}
	protected void onFuelFluxAdded(FluxState result, int index, int[] cell, long addedFlux) {}
	protected boolean isAdditionalFuelFluxSink(Block block, int meta, int x, int y, int z) { return false; }
	protected void onAdditionalFuelFluxAbsorbed(FluxState result, int localX, int localY, int localZ, long addedFlux) {}
	protected void onFuelSimulationTickStarted() {}
	/** Prepare geometry-specific fuel progress after current neutron flux is known. */
	protected void prepareFuelBurnProgress(FluxState flux) {}
	/** Per-cell fuel-time multiplier; ordinary solid fuel advances at one tick per update. */
	protected double fuelBurnProgressMultiplier(int[] cell, SolidFissionRecipes.FuelInfo fuel) { return 1D; }
	protected void onFuelCellFunctionalState(int[] cell, SolidFissionRecipes.FuelInfo fuel, boolean functional) {}
	protected void onFuelSimulationTickFinished() {}
	protected void markFuelGroupProducing(FluxState result, int index, int[] cell, Map<Long, Integer> indexByPosition,
			ArrayDeque<Integer> queue, boolean[] queued) {
		result.producing[index] = true;
		if (queue != null && !result.emitted[index] && !queued[index]) {
			queue.addLast(Integer.valueOf(index));
			queued[index] = true;
		}
	}
	protected double fuelHeatMultiplier(int[] cell, SolidFissionRecipes.FuelInfo fuel) { return 1D; }
	protected double fuelModeratorHeatMultiplier(int[] cell, SolidFissionRecipes.FuelInfo fuel) {
		int controllerMeta = getBlockMetadata();
		return adjacentModerator(cell[4], cell[5], cell[6], controllerMeta)
			? Math.max(100, moderatorHeatMultiplier()) / 100D : 1D;
	}
	/** A fuel position contributes to the reactor's base heat only while running or decaying. */
	protected boolean includeFuelInBaseHeating(int[] cell, SolidFissionRecipes.FuelInfo fuel,
			boolean running, boolean hasDecayHeat) { return running || hasDecayHeat; }
	/** Decay heat is the output of an inactive fuel cell, not an extra running-fuel bonus. */
	protected boolean applyFuelDecayHeat(boolean running) { return !running; }
	protected boolean decayHeatContributesToEffectiveHeating(boolean running) { return !running; }
	protected double fuelFluxEfficiency(long flux, double criticality, int[] cell) {
		int roundedCriticality = criticality >= Integer.MAX_VALUE ? Integer.MAX_VALUE
			: (int) Math.max(0L, Math.round(criticality));
		return fluxEfficiency(flux, roundedCriticality);
	}
	protected boolean decayMechanicsEnabled() { return NuclearCraft.solidFissionDecayMechanics; }
	protected int decayBuildUpTime() { return NuclearCraft.solidFissionDecayBuildUpTime; }
	protected int moderatorHeatMultiplier() { return NuclearCraft.solidFissionModeratorHeatMultiplier; }
	protected int activeModeratorFluxMultiplier() { return NuclearCraft.solidFissionActiveModeratorFluxMultiplier; }
	protected int activeModeratorEfficiencyBonus() { return NuclearCraft.solidFissionActiveModeratorEfficiencyBonus; }
	protected int energyProductionMultiplier() { return NuclearCraft.solidFissionRFMultiplier; }
	protected int steamProductionMultiplier() { return NuclearCraft.solidFissionSteamMultiplier; }
	/** Return true when a depleted cell no longer occupies the reactor position. */
	protected boolean depleteFuelCell(int[] cell, SolidFissionRecipes.FuelInfo fuel) {
		ItemStack input = new ItemStack(nc.item.NCItems.fuel, 1, fuel.cellMeta);
		ItemStack output = SolidFissionRecipes.instance().getOutput(0, input);
		if (output == null || output.getItemDamage() != fuel.depletedMeta) {
			output = new ItemStack(nc.item.NCItems.fuel, 1, fuel.depletedMeta);
		} else output = output.copy();
		worldObj.setBlock(cell[0], cell[1], cell[2], Blocks.air);
		worldObj.spawnEntityInWorld(new EntityItem(worldObj, cell[0] + 0.5D, cell[1] + 0.5D, cell[2] + 0.5D, output));
		return true;
	}
	/** Heat that a reactor-specific coolant component transfers out this tick. */
	protected long coolGeneratedHeat(long availableHeat) { return 0L; }
	/** Notify a related controller whether a discovered fuel component is fissioning. */
	protected void onFuelCellActivity(int[] cell, SolidFissionRecipes.FuelInfo fuel, boolean running) {}
	/** Produce the reactor's normal RF/steam outputs; subclasses may use another cycle. */
	protected void generateOutputs(double rawHeat, double weightedEfficiency, double thermalEfficiency) {
		generation = MultiblockEnergy.roomFor(storage, positiveInt(weightedEfficiency * 0.25D * thermalEfficiency
				* Math.max(0, NuclearCraft.fissionRF) / 100D
				* Math.max(0, energyProductionMultiplier()) / 100D));
		generation = storage.receiveEnergy(generation, false);
		int proposedSteam = positiveInt(rawHeat * 0.2D * thermalEfficiency
				* Math.max(0, NuclearCraft.fissionSteam) / 100D
				* Math.max(0, steamProductionMultiplier()) / 100D);
		steamOutput = Math.min(proposedSteam, Math.max(0, tank.getCapacity() - tank.getFluidAmount()));
		if (steamOutput > 0) tank.fill(new FluidStack(NuclearCraft.steam, steamOutput), true);
	}
	/** Invoked after geometry and interior positions have been rebuilt. */
	protected void onFuelCellsRebuilt() {}
	protected void onStructureScanned() {}

	@Override
	public void updateEntity() {
		if (worldObj == null) return;
		if (!worldObj.isRemote && worldTicks() % 40 == 0) scanStructure();
		super.updateEntity();
		if (!worldObj.isRemote && worldTicks() % 10 == 0) worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
		if (!worldObj.isRemote) {
			boolean working = isWorking();
			Block controller = worldObj.getBlock(xCoord, yCoord, zCoord);
			boolean blockActive = controller == activeControllerBlock();
			if (active != working || isControllerBlock(controller) && blockActive != working) {
				active = working;
				updateControllerBlockState(active, xCoord, yCoord, zCoord);
			}
		}
		if (!worldObj.isRemote) {
			pushSteam();
			coolDown();
			updateComparatorOutput();
		}
	}

	private int worldTicks() {
		return (int) (worldObj.getTotalWorldTime() & 0x7FFFFFFF);
	}

	public boolean isWorking() {
		return isComplete() && criticalFuelCells > 0;
	}

	public int comparatorStrength() {
		long capacity = heatBuffer.getHeatCapacity();
		long stored = heatBuffer.getHeatStored();
		if (capacity <= 0L || stored <= 0L) return 0;
		if (stored >= capacity) return 15;
		return Math.max(0, Math.min(15, (int) Math.floor(15D * stored / capacity)));
	}

	private void updateComparatorOutput() {
		int signal = comparatorStrength();
		if (signal == lastComparatorSignal) return;
		lastComparatorSignal = signal;
		Block controller = worldObj.getBlock(xCoord, yCoord, zCoord);
		if (isControllerBlock(controller)) worldObj.func_147453_f(xCoord, yCoord, zCoord, controller);
	}

	protected static int positiveInt(double value) {
		if (Double.isNaN(value) || value <= 0D) return 0;
		if (value >= Integer.MAX_VALUE) return Integer.MAX_VALUE;
		return (int) Math.round(value);
	}

	protected static long addSaturated(long value, long addition) {
		if (addition <= 0L) return value;
		return Long.MAX_VALUE - value < addition ? Long.MAX_VALUE : value + addition;
	}

	private static Block[] casings() {
		return new Block[] {NCBlocks.solidFissionFrame, NCBlocks.solidFissionWall,
			NCBlocks.solidFissionGlass, NCBlocks.solidFissionPort};
	}

	@Override
	public void scanStructure() {
		final int meta = getBlockMetadata();
		structure = MultiblockCubeValidator.validate(new MultiblockCubeValidator.Host() {
			public Block blockAt(int x, int y, int z) { return worldBlock(x, y, z, meta); }
			public int metaAt(int x, int y, int z) { return worldMeta(x, y, z, meta); }
			public boolean isCasing(Block block, int blockMeta) {
				for (Block casing : casings()) if (block == casing) return true;
				return false;
			}
			public boolean isController(Block block, int blockMeta) { return isControllerBlock(block); }
			public int maxLength() { return maximumStructureLength(); }
		});
		complete = structure.complete ? 1 : 0;
		problem = structure.complete ? "" : structure.problem;
		if (structure.complete) {
			x0 = structure.x0; y0 = structure.y0; z0 = structure.z0;
			x1 = structure.x1; y1 = structure.y1; z1 = structure.z1;
		}
		countInterior();
		onFuelCellsRebuilt();
		onStructureScanned();
	}

	private void countInterior() {
		for (int[] cell : cellList) onFuelCellActivity(cell, fuelInfo(cell[3]), false);
		cellList.clear();
		sourceList.clear();
		moderators = reflectors = shields = 0;
		fluxDirty = true;
		Set<String> present = new HashSet<String>();
		if (complete == 1) {
			int meta = getBlockMetadata();
			for (int x = 1; x < x1; x++) {
				for (int y = y0 + 1; y < y1; y++) {
					for (int z = z0 + 1; z < z1; z++) {
						Block block = worldBlock(x, y, z, meta);
						int blockMeta = worldMeta(x, y, z, meta);
						int wx = worldX(x, z, meta), wy = yCoord + y, wz = worldZ(x, z, meta);
						int code = fuelCellCodeAt(wx, wy, wz, block, blockMeta);
						if (code >= 0 && code < fuelCodeCount()) {
							cellList.add(new int[] {wx, wy, wz, code, x, y, z});
							present.add(cellKey(wx, wy, wz, code));
						} else if (block == NCBlocks.solidFissionSource) {
							sourceList.add(new int[] {wx, wy, wz, blockMeta, x, y, z});
						} else if (block == NCBlocks.solidFissionReflector) {
							reflectors++;
						} else if (block == NCBlocks.solidFissionShield) {
							shields++;
						} else if (isModerator(block, blockMeta)) {
							moderators++;
						}
					}
				}
			}
		}
		cells = cellList.size();
		sources = sourceList.size();
		if (complete == 1) {
			cellStates.keySet().retainAll(present);
		} else {
			cellStates.clear();
			criticalFuelCells = totalNeutronFlux = 0;
		}
	}

	private static boolean isModerator(Block block, int meta) {
		return block == NCBlocks.graphiteBlock || (block == NCBlocks.blockBlock && meta == 11)
			|| block == NCBlocks.blockHeavyWater || block == NCBlocks.heavyWaterModerator;
	}

	private boolean adjacentModerator(int localX, int localY, int localZ, int controllerMeta) {
		for (int[] direction : DIRECTIONS) {
			int x = localX + direction[0], y = localY + direction[1], z = localZ + direction[2];
			if (isModerator(worldBlock(x, y, z, controllerMeta), worldMeta(x, y, z, controllerMeta))) return true;
		}
		return false;
	}

	protected Block worldBlock(int x, int y, int z, int meta) {
		return worldObj.getBlock(worldX(x, z, meta), yCoord + y, worldZ(x, z, meta));
	}

	private int worldMeta(int x, int y, int z, int meta) {
		return worldObj.getBlockMetadata(worldX(x, z, meta), yCoord + y, worldZ(x, z, meta));
	}

	/** Snapshot tile entities occupying the reactor's interior, in world coordinates. */
	protected List<TileEntity> interiorTileEntities() {
		List<TileEntity> tiles = new ArrayList<TileEntity>();
		if (!isComplete() || worldObj == null) return tiles;
		int meta = getBlockMetadata();
		for (int x = 1; x < x1; x++) {
			for (int y = y0 + 1; y < y1; y++) {
				for (int z = z0 + 1; z < z1; z++) {
					TileEntity tile = worldObj.getTileEntity(worldX(x, z, meta), yCoord + y, worldZ(x, z, meta));
					if (tile != null) tiles.add(tile);
				}
			}
		}
		return tiles;
	}

	protected int worldX(int x, int z, int meta) {
		if (meta == 4) return xCoord + x;
		if (meta == 2) return xCoord - z;
		if (meta == 5) return xCoord - x;
		if (meta == 3) return xCoord + z;
		return xCoord;
	}

	protected int worldZ(int x, int z, int meta) {
		if (meta == 4) return zCoord + z;
		if (meta == 2) return zCoord + x;
		if (meta == 5) return zCoord - z;
		if (meta == 3) return zCoord - x;
		return zCoord;
	}

	private static String cellKey(int x, int y, int z, int code) {
		return x + "," + y + "," + z + "," + code;
	}

	private CellState cellState(int[] cell) {
		String key = cellKey(cell[0], cell[1], cell[2], cell[3]);
		CellState state = cellStates.get(key);
		if (state == null) {
			state = new CellState();
			cellStates.put(key, state);
		}
		return state;
	}

	protected static long localKey(int x, int y, int z) {
		return (((long) (x + 64) & 255L) << 16) | (((long) (y + 64) & 255L) << 8) | ((long) (z + 64) & 255L);
	}

	private FluxState fluxState() {
		if (!isComplete()) {
			criticalFuelCells = totalNeutronFlux = 0;
			return new FluxState(0);
		}
		int powered = worldObj.isBlockIndirectlyGettingPowered(xCoord, yCoord, zCoord) ? 1 : 0;
		if (powered != lastControllerPower) {
			lastControllerPower = powered;
			fluxDirty = true;
		}
		long now = worldObj.getTotalWorldTime();
		int period = Math.max(1, NuclearCraft.fissionUpdateRate);
		if (cachedFlux == null || fluxDirty || now - lastFluxUpdateTime >= period) {
			cachedFlux = calculateFlux(powered != 0);
			lastFluxUpdateTime = now;
			fluxDirty = false;
			criticalFuelCells = cachedFlux.criticalCells;
			totalNeutronFlux = cachedFlux.totalFlux;
		}
		return cachedFlux;
	}

	private FluxState calculateFlux(boolean controllerPowered) {
		FluxState result = new FluxState(cellList.size());
		onFluxCalculationStarted();
		if (cellList.isEmpty()) return result;
		Map<Long, Integer> indexByPosition = new HashMap<Long, Integer>(Math.max(16, cellList.size() * 2));
		for (int i = 0; i < cellList.size(); i++) {
			int[] cell = cellList.get(i);
			Block block = worldObj.getBlock(cell[0], cell[1], cell[2]);
			int meta = worldObj.getBlockMetadata(cell[0], cell[1], cell[2]);
			SolidFissionRecipes.FuelInfo fuel = fuelInfo(cell[3]);
			if (fuel == null || fuelCellCodeAt(cell[0], cell[1], cell[2], block, meta) != cell[3]
					|| !canRunFuelCell(cell, fuel)) continue;
			result.valid[i] = true;
			result.fuels[i] = fuel;
			indexByPosition.put(Long.valueOf(localKey(cell[4], cell[5], cell[6])), Integer.valueOf(i));
		}
		// Seed only after the full index is built: a pebble bunch can prime all
		// of its connected chambers from its single representative cell.
		for (int i = 0; i < cellList.size(); i++) {
			if (result.valid[i] && shouldSeedFuelCell(cellList.get(i), result.fuels[i])) {
				seedCell(result, i, 1D, true, indexByPosition);
			}
		}
		for (int i = 0; i < sourceList.size(); i++) {
			int[] source = sourceList.get(i);
			if (!worldObj.isBlockIndirectlyGettingPowered(source[0], source[1], source[2])) continue;
			int target = nearestCell(source[4], source[5], source[6], result.valid);
			if (target >= 0) seedCell(result, target, sourceEfficiency(source[3]), false, indexByPosition);
		}
		if (controllerPowered) {
			int target = nearestCell(0, 0, 0, result.valid);
			if (target >= 0) seedCell(result, target, 1D, false, indexByPosition);
		}

		ArrayDeque<Integer> queue = new ArrayDeque<Integer>();
		boolean[] queued = new boolean[cellList.size()];
		for (int i = 0; i < cellList.size(); i++) {
			if (result.valid[i] && result.producing[i]) {
				queue.addLast(Integer.valueOf(i));
				queued[i] = true;
			}
		}
		while (!queue.isEmpty()) {
			int source = queue.removeFirst().intValue();
			queued[source] = false;
			if (!result.valid[source] || result.emitted[source]) continue;
			result.emitted[source] = true;
			distribute(source, result, indexByPosition, queue, queued);
		}

		long total = 0L;
		for (int i = 0; i < cellList.size(); i++) {
			if (!result.valid[i]) continue;
			if (result.lines[i] > 0) result.moderatorEfficiency[i] = result.moderatorEfficiencyTotal[i] / result.lines[i];
			int[] cell = cellList.get(i);
			CellState state = cellState(cell);
			result.critical[i] = isFuelCritical(result, i, cell, state.poison);
			if (result.critical[i]) result.criticalCells++;
			total = addSaturated(total, result.flux[i]);
		}
		result.totalFlux = total >= Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) total;
		return result;
	}

	private static double sourceEfficiency(int sourceType) {
		return sourceType <= 0 ? 0.9D : sourceType == 1 ? 0.95D : 1D;
	}

	private int nearestCell(int localX, int localY, int localZ, boolean[] valid) {
		int best = -1, bestDistance = Integer.MAX_VALUE;
		for (int i = 0; i < cellList.size(); i++) {
			if (!valid[i]) continue;
			int[] cell = cellList.get(i);
			int distance = Math.abs(cell[4] - localX) + Math.abs(cell[5] - localY) + Math.abs(cell[6] - localZ);
			if (distance < bestDistance) {
				best = i;
				bestDistance = distance;
				if (distance <= 1) return i;
			}
		}
		return best;
	}

	private void seedCell(FluxState result, int target, double efficiency, boolean selfPriming,
			Map<Long, Integer> indexByPosition) {
		if (target < 0 || target >= result.flux.length || !result.valid[target]) return;
		int[] cell = cellList.get(target);
		CellState state = cellState(cell);
		long addedFlux = fuelSeedFlux(result.fuels[target], cell, state.poison, selfPriming);
		if (addedFlux > 0L) {
			result.flux[target] = addSaturated(result.flux[target], addedFlux);
			onFuelFluxAdded(result, target, cell, addedFlux);
			if (result.lines[target] < Integer.MAX_VALUE) result.lines[target]++;
			result.moderatorEfficiencyTotal[target] += 1D;
		}
		result.sourceEfficiency[target] = Math.min(result.sourceEfficiency[target], efficiency);
		if (selfPriming || isFuelPrimed(cell) || isFuelCritical(result, target, cell, state.poison)) {
			markFuelGroupProducing(result, target, cell, indexByPosition, null, null);
		}
	}

	private void distribute(int sourceIndex, FluxState result, Map<Long, Integer> indexByPosition,
			ArrayDeque<Integer> queue, boolean[] queued) {
		int[] source = cellList.get(sourceIndex);
		SolidFissionRecipes.FuelInfo fuel = result.fuels[sourceIndex];
		long lineFlux = Math.max(0L, fuelNeutronLineFlux(fuel, source, cellState(source).poison));
		int reach = Math.max(1, Math.min(32, neutronReach()));
		int controllerMeta = getBlockMetadata();
		for (int d = 0; d < DIRECTIONS.length; d++) {
			int[] direction = DIRECTIONS[d];
			long flux = lineFlux;
			double efficiencyTotal = 0D;
			int moderatorCount = 0;
			for (int distance = 1; distance <= reach + 1; distance++) {
				int lx = source[4] + direction[0] * distance;
				int ly = source[5] + direction[1] * distance;
				int lz = source[6] + direction[2] * distance;
				Integer target = indexByPosition.get(Long.valueOf(localKey(lx, ly, lz)));
				if (target != null && result.valid[target.intValue()]) {
					if (distance == 1 || moderatorCount > 0) {
						double efficiency = moderatorCount == 0 ? 1D : efficiencyTotal / moderatorCount;
						addNeutronLine(result, target.intValue(), flux, efficiency, queue, queued, indexByPosition);
					}
					break;
				}
				int wx = worldX(lx, lz, controllerMeta), wy = yCoord + ly, wz = worldZ(lx, lz, controllerMeta);
				Block block = worldObj.getBlock(wx, wy, wz);
				int meta = worldObj.getBlockMetadata(wx, wy, wz);
				if (block == NCBlocks.solidFissionShield) {
					int shieldType = Math.max(0, Math.min(1, meta));
					double heatPerFlux = finiteNonNegative(NuclearCraft.solidFissionShieldHeatPerFlux[shieldType]);
					double efficiency = finiteNonNegative(NuclearCraft.solidFissionShieldEfficiency[shieldType]);
					if (flux > 0L && heatPerFlux > 0D) {
						double absorbedHeat = (double) flux * heatPerFlux;
						result.shieldHeat += absorbedHeat;
						result.shieldEffectiveHeat += absorbedHeat * efficiency;
					}
					break;
				}
				if (block == NCBlocks.solidFissionReflector) {
					if (distance - 1 <= reach / 2) {
						double reflectivity = meta == 0 ? 1D : 0.5D;
						addNeutronLine(result, sourceIndex, (long) (2D * flux * reflectivity),
							(meta == 0 ? 0.5D : 0.25D), queue, queued, indexByPosition);
					}
					break;
				}
				if (isAdditionalFuelFluxSink(block, meta, wx, wy, wz)) {
					onAdditionalFuelFluxAbsorbed(result, lx, ly, lz, flux);
					break;
				}
				int factor = moderatorFluxFactor(block, meta, wx, wy, wz);
				if (factor < 0) break;
				flux = addSaturated(flux, factor);
				efficiencyTotal += moderatorEfficiency(block, meta, wx, wy, wz);
				moderatorCount++;
			}
		}
	}

	private void addNeutronLine(FluxState result, int target, long flux, double efficiency,
			ArrayDeque<Integer> queue, boolean[] queued, Map<Long, Integer> indexByPosition) {
		if (target < 0 || target >= result.flux.length || !result.valid[target] || flux <= 0L) return;
		result.flux[target] = addSaturated(result.flux[target], flux);
		int[] cell = cellList.get(target);
		onFuelFluxAdded(result, target, cell, flux);
		if (result.lines[target] < Integer.MAX_VALUE) result.lines[target]++;
		result.moderatorEfficiencyTotal[target] += efficiency;
		if (!result.producing[target] && isFuelCritical(result, target, cell, cellState(cell).poison)) {
			markFuelGroupProducing(result, target, cell, indexByPosition, queue, queued);
		}
		if (result.producing[target] && !result.emitted[target] && !queued[target]) {
			queue.addLast(Integer.valueOf(target));
			queued[target] = true;
		}
	}

	private int moderatorFluxFactor(Block block, int meta, int x, int y, int z) {
		int type = nc.util.MachineParts.moderatorType(block, meta);
		if (type < 0) return -1;
		int flux = nc.util.MachineParts.moderatorFlux(type);
		if (worldObj.isBlockIndirectlyGettingPowered(x, y, z)) {
			flux = positiveInt((double) flux * Math.max(100, activeModeratorFluxMultiplier()) / 100D);
		}
		return flux;
	}

	private double moderatorEfficiency(Block block, int meta, int x, int y, int z) {
		int type = nc.util.MachineParts.moderatorType(block, meta);
		if (type < 0) return 1D;
		double efficiency = nc.util.MachineParts.moderatorEfficiency(type);
		if (worldObj.isBlockIndirectlyGettingPowered(x, y, z)) {
			efficiency *= 1D + Math.max(0, activeModeratorEfficiencyBonus()) / 100D;
		}
		return efficiency;
	}

	private static double finiteNonNegative(double value) {
		return Double.isNaN(value) || Double.isInfinite(value) ? 0D : Math.max(0D, value);
	}

	protected static double fluxEfficiency(long flux, int criticality) {
		double numerator = 1D + Math.exp(-2D * criticality);
		double exponent = 2D * (flux - 2D * criticality);
		if (exponent > 700D) return 0D;
		if (exponent < -700D) return numerator;
		return numerator / (1D + Math.exp(exponent));
	}

	/** Pack the 1.7.10 world coordinates into a stable lookup key. */
	private static long radiationKey(int x, int y, int z) {
		return ((long) (x & 0x3FFFFFF) << 38) | ((long) (z & 0x3FFFFFF) << 12) | (long) (y & 0xFFF);
	}

	private void clearActiveRadiationSources() {
		if (worldObj != null && !activeRadiationPositions.isEmpty()) {
			synchronized (ACTIVE_RADIATION) {
				Map<Long, ActiveRadiationSource> sources = ACTIVE_RADIATION.get(worldObj);
				if (sources != null) {
					for (Long position : activeRadiationPositions) sources.remove(position);
					if (sources.isEmpty()) ACTIVE_RADIATION.remove(worldObj);
				}
			}
		}
		activeRadiationPositions.clear();
	}

	private void setActiveRadiationSource(int[] cell, double level) {
		if (worldObj == null || Double.isNaN(level) || Double.isInfinite(level) || level <= 0D) return;
		long key = radiationKey(cell[0], cell[1], cell[2]);
		synchronized (ACTIVE_RADIATION) {
			Map<Long, ActiveRadiationSource> sources = ACTIVE_RADIATION.get(worldObj);
			if (sources == null) {
				sources = new HashMap<Long, ActiveRadiationSource>();
				ACTIVE_RADIATION.put(worldObj, sources);
			}
			sources.put(Long.valueOf(key), new ActiveRadiationSource(level, worldObj.getTotalWorldTime()));
		}
		activeRadiationPositions.add(Long.valueOf(key));
	}

	/** Active source for a fuel-cell position, or zero once the reactor stops ticking. */
	public static double activeRadiationAt(World world, int x, int y, int z) {
		if (world == null) return 0D;
		long key = radiationKey(x, y, z);
		synchronized (ACTIVE_RADIATION) {
			Map<Long, ActiveRadiationSource> sources = ACTIVE_RADIATION.get(world);
			if (sources == null) return 0D;
			Long boxedKey = Long.valueOf(key);
			ActiveRadiationSource source = sources.get(boxedKey);
			if (source == null) return 0D;
			long age = world.getTotalWorldTime() - source.tick;
			if (age < 0L || age > 1L) {
				sources.remove(boxedKey);
				if (sources.isEmpty()) ACTIVE_RADIATION.remove(world);
				return 0D;
			}
			return source.level;
		}
	}

	@Override
	public void invalidate() {
		clearActiveRadiationSources();
		super.invalidate();
	}

	@Override
	public void onChunkUnload() {
		clearActiveRadiationSources();
		super.onChunkUnload();
	}

	@Override
	protected void tickMachine() {
		clearActiveRadiationSources();
		steamOutput = generation = heatPerTick = fuelBurnPercent = 0;
		meanHeatMultiplier = meanEfficiency = 0D;
		if (!isComplete()) {
			criticalFuelCells = totalNeutronFlux = 0;
			return;
		}
		FluxState flux = fluxState();
		onFuelSimulationTickStarted();
		prepareFuelBurnProgress(flux);
		// Absorbed neutron flux heats the shield and contributes its configured
		// efficiency to the same RF/steam conversion as fuel-cell heat.
		double rawHeat = flux.shieldHeat;
		double weightedEfficiency = flux.shieldEffectiveHeat, totalBaseFuelHeating = 0D, burnFraction = 0D;
		long burnProgress = 0L, partialBurnProgress = 0L;
		int burnCount = 0;
		boolean fuelCellsChanged = false;
		for (int i = cellList.size() - 1; i >= 0; i--) {
			int[] cell = cellList.get(i);
			SolidFissionRecipes.FuelInfo fuel = fuelInfo(cell[3]);
			Block block = worldObj.getBlock(cell[0], cell[1], cell[2]);
			int meta = worldObj.getBlockMetadata(cell[0], cell[1], cell[2]);
			if (fuel == null || fuelCellCodeAt(cell[0], cell[1], cell[2], block, meta) != cell[3]) {
				onFuelCellActivity(cell, fuel, false);
				cellList.remove(i);
				cellStates.remove(cellKey(cell[0], cell[1], cell[2], cell[3]));
				fuelCellsChanged = true;
				fluxDirty = true;
				continue;
			}
			CellState state = cellState(cell);
			double baseFuelHeat = fuel.scaledHeat();
			double geometryHeatMultiplier = finiteNonNegative(fuelHeatMultiplier(cell, fuel));
			boolean running = i < flux.critical.length && flux.valid[i] && flux.critical[i]
				&& canRunFuelCell(cell, fuel);
			onFuelCellActivity(cell, fuel, running);
			if (running && !(this instanceof TilePebbleFission) && NuclearCraft.radiationEnabled
					&& NuclearCraft.radiationCheckTileEntities) {
				setActiveRadiationSource(cell, fuel.processRadiation());
			}
			state.update(fuel.decayFactor, running, decayMechanicsEnabled(), decayBuildUpTime());
			boolean hasDecayHeat = state.decayHeat > 0D;
			onFuelCellFunctionalState(cell, fuel,
				(running || hasDecayHeat) && canRunFuelCell(cell, fuel));
			if (includeFuelInBaseHeating(cell, fuel, running, hasDecayHeat)) {
				totalBaseFuelHeating += baseFuelHeat * geometryHeatMultiplier;
			}
			int progress = state.burnProgress;
			int burnTime = Math.max(1, fuel.scaledBurnTime());
			if (running) {
				int lineMultiplier = i < flux.lines.length ? flux.lines[i] : 0;
				double moderatorBonus = finiteNonNegative(fuelModeratorHeatMultiplier(cell, fuel));
				double fissionHeat = baseFuelHeat * finiteNonNegative(fuelHeatLineMultiplier(lineMultiplier))
					* moderatorBonus * geometryHeatMultiplier;
				double floatingCriticality = fuelFloatingPointCriticality(fuel, cell, state.poison);
				double moderatorEff = i < flux.moderatorEfficiency.length ? flux.moderatorEfficiency[i] : 1D;
				double sourceEff = i < flux.sourceEfficiency.length ? flux.sourceEfficiency[i] : 1D;
				double cellEff = fuel.scaledEfficiency() * moderatorEff * sourceEff
					* fuelFluxEfficiency(flux.flux[i], floatingCriticality, cell);
				rawHeat += fissionHeat;
				weightedEfficiency += fissionHeat * cellEff;

				double burnWork = state.fractionalBurnProgress + fuelBurnProgressMultiplier(cell, fuel);
				if (Double.isNaN(burnWork) || Double.isInfinite(burnWork) || burnWork <= 0D) burnWork = 1D;
				long accumulatedProgress = (long) progress + (long) Math.floor(burnWork);
				state.fractionalBurnProgress = burnWork - Math.floor(burnWork);
				int completedBurns = 0;
				boolean fuelCellRemoved = false;
				while (accumulatedProgress >= burnTime) {
					if (!canRunFuelCell(cell, fuel)) {
						// Keep the chamber just short of completion while its spent-fuel slot is blocked.
						accumulatedProgress = burnTime - 1L;
						state.fractionalBurnProgress = 0D;
						break;
					}
					if (depleteFuelCell(cell, fuel)) {
						cellStates.remove(cellKey(cell[0], cell[1], cell[2], cell[3]));
						cellList.remove(i);
						fuelCellsChanged = true;
						fluxDirty = true;
						fuelCellRemoved = true;
						break;
					}
					// Pebble chambers keep the same fuel type loaded after one unit burns.
					accumulatedProgress -= burnTime;
					completedBurns++;
					if (completedBurns >= 64) {
						accumulatedProgress = Math.min(accumulatedProgress, burnTime - 1L);
						state.fractionalBurnProgress = 0D;
						break;
					}
				}
				if (fuelCellRemoved) continue;
				progress = (int) Math.max(0L, Math.min(Integer.MAX_VALUE, accumulatedProgress));
				state.burnProgress = progress;
			}
			if (decayMechanicsEnabled() && state.decayHeat > 0D && applyFuelDecayHeat(running)) {
				double decayHeating = baseFuelHeat * state.decayHeat * geometryHeatMultiplier;
				rawHeat += decayHeating;
				if (decayHeatContributesToEffectiveHeating(running)) weightedEfficiency += decayHeating;
			}
			burnProgress += progress;
			partialBurnProgress += Math.round(state.fractionalBurnProgress * 1000D);
			burnFraction += Math.min(1D, (progress + state.fractionalBurnProgress) / (double) burnTime);
			burnCount++;
		}
		onFuelSimulationTickFinished();
		if (fuelCellsChanged) onFuelCellsRebuilt();
		cells = cellList.size();
		criticalFuelCells = Math.min(criticalFuelCells, cells);
		fuelBurnPercent = burnCount == 0 ? 0 : (int) Math.round(100D * burnFraction / burnCount);
		// Match upstream's total raw/effective heating per functional fuel base heat;
		// rawHeat and weightedEfficiency already include active neutron-shield output.
		meanHeatMultiplier = totalBaseFuelHeating <= 0D ? 0D : rawHeat / totalBaseFuelHeating;
		meanEfficiency = totalBaseFuelHeating <= 0D ? 0D : weightedEfficiency / totalBaseFuelHeating;
		burnDirtyState = NCDirty.update(this, burnDirtyState, cells, burnProgress, partialBurnProgress, criticalFuelCells, totalNeutronFlux);
		heatPerTick = positiveInt(rawHeat);
		long generatedHeat = Math.max(0L, Math.round(rawHeat));
		heatBuffer.addHeat(generatedHeat, false);
		long transferredHeat = Math.max(0L, Math.min(heatBuffer.getHeatStored(),
				coolGeneratedHeat(heatBuffer.getHeatStored())));
		heatBuffer.removeHeat(transferredHeat, false);
		if (rawHeat <= 0D) return;
		if (heatBuffer.isFull() && NuclearCraft.nuclearMeltdowns && !meltedDown) {
			meltdown();
			return;
		}
		double thermalEfficiency = 0.25D + 0.75D * heatBuffer.getTemperature();
		generateOutputs(rawHeat, weightedEfficiency, thermalEfficiency);
	}

	private void meltdown() {
		if (meltedDown || !NuclearCraft.nuclearMeltdowns) return;
		meltedDown = true;
		int meta = getBlockMetadata();
		int localX = (x0 + x1) / 2, localY = (y0 + y1) / 2, localZ = (z0 + z1) / 2;
		double centerX = worldX(localX, localZ, meta) + 0.5D;
		double centerY = yCoord + localY + 0.5D;
		double centerZ = worldZ(localX, localZ, meta) + 0.5D;
		float radius = Math.max(1F, 0.01F * (Math.max(1, x1 - x0) + Math.max(1, y1 - y0)
				+ Math.max(1, z1 - z0)) * NuclearCraft.explosionRadius);
		nc.handler.NCExplosion.createExplosion(new nc.handler.EntityBomb(worldObj)
				.setType(nc.handler.BombType.BOMB_STANDARD), worldObj, centerX, centerY, centerZ,
			radius, radius, nc.util.NCExplosionConfig.reactorCanGrief());
		// Leave the upstream corium melt at the accident centre; it can flow,
		// irradiate nearby players, and eventually crust over into solid corium.
		if (NCBlocks.blockCorium != null) {
			worldObj.setBlock((int) Math.floor(centerX), (int) Math.floor(centerY),
				(int) Math.floor(centerZ), NCBlocks.blockCorium, 0, 3);
		}
		worldObj.setBlockToAir(xCoord, yCoord, zCoord);
		if (NuclearCraft.radiationEnabled) {
			nc.radiation.RadiationWorldDataHolder.get(worldObj).add(
				xCoord >> 4, zCoord >> 4, NuclearCraft.radiationMeltdownContamination);
		}
	}

	public int heatPercent() {
		return (int) Math.round(heatBuffer.getTemperature() * 100D);
	}

	private void coolDown() {
		long stored = heatBuffer.getHeatStored();
		if (stored <= 0L) return;
		long taken = 0L;
		for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
			TileEntity tile = worldObj.getTileEntity(xCoord + side.offsetX, yCoord + side.offsetY, zCoord + side.offsetZ);
			if (tile instanceof TileHeatExchanger) taken += ((TileHeatExchanger) tile).removeHeat(stored - taken);
			else if (tile instanceof nc.tile.other.TileActiveCooler) taken += ((nc.tile.other.TileActiveCooler) tile).coolHeat(stored - taken);
			if (taken >= stored) break;
		}
		heatBuffer.removeHeat(taken, false);
		heatBuffer.removeHeat(Math.max(1L, heatBuffer.getHeatStored() / 8000L), false);
	}

	private void pushSteam() {
		if (tank.getFluidAmount() <= 0) return;
		for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
			if (tank.getFluidAmount() <= 0) return;
			TileEntity tile = worldObj.getTileEntity(xCoord + side.offsetX, yCoord + side.offsetY, zCoord + side.offsetZ);
			if (tile instanceof nc.tile.other.TileActiveCooler || !(tile instanceof net.minecraftforge.fluids.IFluidHandler)) continue;
			net.minecraftforge.fluids.IFluidHandler handler = (net.minecraftforge.fluids.IFluidHandler) tile;
			FluidStack offer = tank.drain(tank.getFluidAmount(), false);
			if (offer == null) return;
			int accepted = handler.fill(side.getOpposite(), offer, true);
			if (accepted > 0) tank.drain(accepted, true);
		}
	}

	@Override
	public FluidStack drain(ForgeDirection from, int maxDrain, boolean doDrain) {
		return tank.drain(maxDrain, doDrain);
	}

	@Override
	public FluidStack drain(ForgeDirection from, FluidStack resource, boolean doDrain) {
		if (resource == null || tank.getFluid() == null || resource.getFluid() != tank.getFluid().getFluid()) return null;
		return tank.drain(resource.amount, doDrain);
	}

	@Override
	public boolean canDrain(ForgeDirection from, Fluid fluid) {
		return tank.getFluid() != null && tank.getFluid().getFluid() == fluid;
	}

	@Override
	public boolean canFill(ForgeDirection from, Fluid fluid) {
		return false;
	}

	@Override
	public int fill(ForgeDirection from, FluidStack resource, boolean doFill) {
		return 0;
	}

	@Override
	public Packet getDescriptionPacket() {
		NBTTagCompound nbt = new NBTTagCompound();
		super.writeToNBT(nbt);
		nbt.setInteger("steamOutput", steamOutput);
		nbt.setInteger("generation", generation);
		nbt.setInteger("cells", cells);
		nbt.setInteger("moderators", moderators);
		nbt.setInteger("reflectors", reflectors);
		nbt.setInteger("shields", shields);
		nbt.setInteger("sources", sources);
		nbt.setInteger("heatPerTick", heatPerTick);
		nbt.setInteger("fuelBurnPercent", fuelBurnPercent);
		nbt.setInteger("criticalFuelCells", criticalFuelCells);
		nbt.setInteger("totalNeutronFlux", totalNeutronFlux);
		nbt.setDouble("meanHeatMultiplier", meanHeatMultiplier);
		nbt.setDouble("meanEfficiency", meanEfficiency);
		return new S35PacketUpdateTileEntity(xCoord, yCoord, zCoord, 0, nbt);
	}

	@Override
	public void readFromNBT(NBTTagCompound nbt) {
		super.readFromNBT(nbt);
		steamOutput = nbt.getInteger("steamOutput");
		generation = nbt.getInteger("generation");
		cells = nbt.getInteger("cells");
		moderators = nbt.getInteger("moderators");
		reflectors = nbt.getInteger("reflectors");
		shields = nbt.getInteger("shields");
		sources = nbt.getInteger("sources");
		heatPerTick = nbt.getInteger("heatPerTick");
		fuelBurnPercent = nbt.getInteger("fuelBurnPercent");
		criticalFuelCells = nbt.getInteger("criticalFuelCells");
		totalNeutronFlux = nbt.getInteger("totalNeutronFlux");
		meanHeatMultiplier = nbt.getDouble("meanHeatMultiplier");
		meanEfficiency = nbt.getDouble("meanEfficiency");
		meltedDown = nbt.getBoolean("meltedDown");
		cachedFlux = null;
		fluxDirty = true;
		cellStates.clear();
		NBTTagList list = nbt.getTagList("fuelCells", 10);
		for (int i = 0; i < list.tagCount(); i++) {
			NBTTagCompound tag = list.getCompoundTagAt(i);
			CellState state = new CellState();
			state.burnProgress = Math.max(0, tag.getInteger("progress"));
			double fractionalProgress = tag.getDouble("fractionalProgress");
			state.fractionalBurnProgress = Double.isNaN(fractionalProgress) || Double.isInfinite(fractionalProgress)
				? 0D : Math.max(0D, Math.min(0.999999999D, fractionalProgress));
			state.decayHeat = Math.max(0D, tag.getDouble("heat"));
			state.iodine = Math.max(0D, tag.getDouble("iodine"));
			state.poison = Math.max(0D, tag.getDouble("poison"));
			cellStates.put(cellKey(tag.getInteger("x"), tag.getInteger("y"), tag.getInteger("z"), tag.getInteger("code")), state);
		}
	}

	@Override
	public void writeToNBT(NBTTagCompound nbt) {
		super.writeToNBT(nbt);
		nbt.setInteger("steamOutput", steamOutput);
		nbt.setInteger("generation", generation);
		nbt.setInteger("cells", cells);
		nbt.setInteger("moderators", moderators);
		nbt.setInteger("reflectors", reflectors);
		nbt.setInteger("shields", shields);
		nbt.setInteger("sources", sources);
		nbt.setInteger("heatPerTick", heatPerTick);
		nbt.setInteger("fuelBurnPercent", fuelBurnPercent);
		nbt.setInteger("criticalFuelCells", criticalFuelCells);
		nbt.setInteger("totalNeutronFlux", totalNeutronFlux);
		nbt.setDouble("meanHeatMultiplier", meanHeatMultiplier);
		nbt.setDouble("meanEfficiency", meanEfficiency);
		nbt.setBoolean("meltedDown", meltedDown);
		NBTTagList list = new NBTTagList();
		for (Map.Entry<String, CellState> entry : cellStates.entrySet()) {
			String[] parts = entry.getKey().split(",");
			if (parts.length != 4) continue;
			NBTTagCompound tag = new NBTTagCompound();
			tag.setInteger("x", Integer.parseInt(parts[0]));
			tag.setInteger("y", Integer.parseInt(parts[1]));
			tag.setInteger("z", Integer.parseInt(parts[2]));
			tag.setInteger("code", Integer.parseInt(parts[3]));
			CellState state = entry.getValue();
			tag.setInteger("progress", state.burnProgress);
			tag.setDouble("fractionalProgress", state.fractionalBurnProgress);
			tag.setDouble("heat", state.decayHeat);
			tag.setDouble("iodine", state.iodine);
			tag.setDouble("poison", state.poison);
			list.appendTag(tag);
		}
		nbt.setTag("fuelCells", list);
	}
}
