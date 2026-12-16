package nc.tile.multiblock;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import nc.NuclearCraft;
import nc.block.NCBlocks;
import nc.block.multiblock.BlockPebbleFissionController;
import nc.crafting.multiblock.PebbleFissionBurnModel;
import nc.crafting.multiblock.PebbleFissionFuelData;
import nc.crafting.multiblock.SolidFissionRecipes;
import net.minecraft.block.Block;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidHandler;

/**
 * Pebble-bed controller adapted to the shared neutron and heat simulation.
 * Fuel chambers hold loose TRISO items; internal gas coolers exchange reactor
 * heat into the hot-gas loop used by the turbine and heat exchanger.
 */
public class TilePebbleFission extends TileSolidFission {

	private final List<TilePebbleFissionCooler> coolers = new ArrayList<TilePebbleFissionCooler>();
	private final Map<Long, FuelBunch> fuelBunchByCell = new HashMap<Long, FuelBunch>();
	private final List<FuelBunch> fuelBunches = new ArrayList<FuelBunch>();
	private int nextCoolerFillIndex;
	private double fuelBurnSpeedMultiplier = 1D;

	private static final int[][] BUNCH_DIRECTIONS = new int[][] {
		{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}
	};

	/** Connected fuel chambers, including empty ones, form one pebble-bed bunch. */
	private static final class FuelBunch {
		final List<int[]> cells = new ArrayList<int[]>();
		long openFaces;
		long flux;
		long sourceCount;
		long surfaceFactor = 1L;
		long bunchingFactor = 1L;
		int[] seedRepresentative;
		boolean primed;
		boolean wasFunctional;
		boolean functionalThisTick;
	}

	@Override
	protected Block idleControllerBlock() { return NCBlocks.pebbleFissionControllerIdle; }

	@Override
	protected Block activeControllerBlock() { return NCBlocks.pebbleFissionControllerActive; }

	@Override
	protected void updateControllerBlockState(boolean active, int x, int y, int z) {
		BlockPebbleFissionController.updateBlockState(active, worldObj, x, y, z);
	}

	@Override
	protected int maximumStructureLength() { return Math.max(3, NuclearCraft.pebbleFissionMaxLength); }

	@Override
	protected int fuelCodeCount() { return PebbleFissionFuelData.fuelCount(); }

	@Override
	protected SolidFissionRecipes.FuelInfo fuelInfo(int code) {
		return PebbleFissionFuelData.fuelInfo(code);
	}

	@Override
	protected int fuelCellCodeAt(int x, int y, int z, Block block, int meta) {
		if (block != NCBlocks.pebbleFissionChamber || worldObj == null) return -1;
		TileEntity tile = worldObj.getTileEntity(x, y, z);
		return tile instanceof TilePebbleFissionChamber ? ((TilePebbleFissionChamber) tile).fuelCode() : -1;
	}

	/** Derive bunch geometry from every chamber, including empty or blocked ones. */
	@Override
	protected void onFuelCellsRebuilt() {
		Map<Long, FuelBunch> previousBunchByCell = new HashMap<Long, FuelBunch>(fuelBunchByCell);
		fuelBunchByCell.clear();
		fuelBunches.clear();

		List<int[]> chambers = new ArrayList<int[]>();
		Map<Long, int[]> chambersByPosition = new HashMap<Long, int[]>();
		if (isComplete() && worldObj != null) {
			int controllerMeta = getBlockMetadata();
			for (int x = 1; x < x1; x++) {
				for (int y = y0 + 1; y < y1; y++) {
					for (int z = z0 + 1; z < z1; z++) {
						if (worldBlock(x, y, z, controllerMeta) != NCBlocks.pebbleFissionChamber) continue;
						int wx = worldX(x, z, controllerMeta), wy = yCoord + y, wz = worldZ(x, z, controllerMeta);
						TileEntity tile = worldObj.getTileEntity(wx, wy, wz);
						if (!(tile instanceof TilePebbleFissionChamber)) continue;
						int code = ((TilePebbleFissionChamber) tile).fuelCode();
					int[] chamber = new int[] {wx, wy, wz, code, x, y, z};
						chambers.add(chamber);
						chambersByPosition.put(Long.valueOf(localKey(x, y, z)), chamber);
					}
				}
			}
		}

		Set<Long> visited = new HashSet<Long>();
		for (int[] first : chambers) {
			long firstKey = localKey(first[4], first[5], first[6]);
			if (!visited.add(Long.valueOf(firstKey))) continue;
			FuelBunch bunch = new FuelBunch();
			ArrayDeque<int[]> pending = new ArrayDeque<int[]>();
			pending.add(first);
			while (!pending.isEmpty()) {
				int[] chamber = pending.removeFirst();
				bunch.cells.add(chamber);
				for (int[] direction : BUNCH_DIRECTIONS) {
					long neighbourKey = localKey(chamber[4] + direction[0], chamber[5] + direction[1], chamber[6] + direction[2]);
					int[] neighbour = chambersByPosition.get(Long.valueOf(neighbourKey));
					if (neighbour != null) {
						if (visited.add(Long.valueOf(neighbourKey))) pending.addLast(neighbour);
					} else {
						bunch.openFaces++;
					}
				}
			}
			if (bunch.openFaces <= 0L) bunch.openFaces = Math.max(6L, 6L * bunch.cells.size());
			bunch.surfaceFactor = Math.max(1L, bunch.openFaces / 6L);
			bunch.bunchingFactor = Math.max(1L, 6L * bunch.cells.size() / bunch.openFaces);
			FuelBunch previous = previousBunchByCell.get(Long.valueOf(firstKey));
			if (previous != null && !previous.cells.isEmpty() && previous.cells.size() == bunch.cells.size()) {
				boolean unchanged = true;
				for (int[] chamber : bunch.cells) {
					if (previousBunchByCell.get(Long.valueOf(localKey(chamber[4], chamber[5], chamber[6]))) != previous) {
						unchanged = false;
						break;
					}
				}
				if (unchanged) {
					bunch.sourceCount = previous.sourceCount;
					bunch.primed = previous.primed;
					bunch.wasFunctional = previous.wasFunctional;
				}
			}
			for (int[] chamber : bunch.cells) {
				fuelBunchByCell.put(Long.valueOf(localKey(chamber[4], chamber[5], chamber[6])), bunch);
			}
			fuelBunches.add(bunch);
		}
	}

	private FuelBunch fuelBunch(int[] cell) {
		return cell == null ? null : fuelBunchByCell.get(Long.valueOf(localKey(cell[4], cell[5], cell[6])));
	}

	@Override
	protected boolean canRunFuelCell(int[] cell, SolidFissionRecipes.FuelInfo fuel) {
		if (!(fuel instanceof PebbleFissionFuelData.FuelInfo) || worldObj == null) return false;
		TileEntity tile = worldObj.getTileEntity(cell[0], cell[1], cell[2]);
		if (!(tile instanceof TilePebbleFissionChamber)) return false;
		TilePebbleFissionChamber chamber = (TilePebbleFissionChamber) tile;
		return chamber.fuelCode() == cell[3] && chamber.canStoreDepletedFuel(fuel.depletedMeta);
	}

	private int[] prepareBunchForFlux(FuelBunch bunch) {
		int[] representative = null;
		boolean selfPrimingFuelAvailable = false;
		for (int[] member : bunch.cells) {
			SolidFissionRecipes.FuelInfo fuel = fuelInfo(member[3]);
			if (fuel != null && canRunFuelCell(member, fuel)) {
				if (representative == null) representative = member;
				selfPrimingFuelAvailable |= fuel.selfPriming;
			}
		}
		if (selfPrimingFuelAvailable) bunch.primed = true;
		return representative;
	}

	@Override
	protected boolean shouldSeedFuelCell(int[] cell, SolidFissionRecipes.FuelInfo fuel) {
		FuelBunch bunch = fuelBunch(cell);
		if (bunch == null) return fuel.selfPriming;
		return bunch.primed && bunch.seedRepresentative != null
			&& localKey(bunch.seedRepresentative[4], bunch.seedRepresentative[5], bunch.seedRepresentative[6])
				== localKey(cell[4], cell[5], cell[6]);
	}

	@Override
	protected double fuelFloatingPointCriticality(SolidFissionRecipes.FuelInfo fuel, int[] cell, double poison) {
		if (!(fuel instanceof PebbleFissionFuelData.FuelInfo)) return super.fuelFloatingPointCriticality(fuel, cell, poison);
		double criticality = Math.max(1, fuel.criticality);
		if (!decayMechanicsEnabled()) return criticality;
		double poisonFraction = Double.isNaN(poison) ? 0D : Math.max(0D, poison);
		return criticality * (1D - fuel.decayFactor + poisonFraction);
	}

	private static long roundedPositive(double value) {
		if (Double.isNaN(value) || value <= 0D) return 1L;
		return Math.max(1L, Math.round(value));
	}

	@Override
	protected int fuelCriticality(SolidFissionRecipes.FuelInfo fuel, int[] cell, double poison) {
		long criticality = roundedPositive(fuelFloatingPointCriticality(fuel, cell, poison));
		FuelBunch bunch = fuelBunch(cell);
		long surfaceFactor = bunch == null ? 1L : Math.max(1L, bunch.surfaceFactor);
		if (criticality > Integer.MAX_VALUE / surfaceFactor) return Integer.MAX_VALUE;
		return (int) Math.max(1L, criticality * surfaceFactor);
	}

	@Override
	protected long fuelSeedFlux(SolidFissionRecipes.FuelInfo fuel, int[] cell, double poison, boolean selfPriming) {
		if (selfPriming) return 0L;
		FuelBunch bunch = fuelBunch(cell);
		if (bunch != null && !bunch.primed) {
			if (bunch.sourceCount < bunch.surfaceFactor) bunch.sourceCount++;
			if (bunch.sourceCount >= bunch.surfaceFactor) {
				bunch.primed = true;
				bunch.sourceCount = 0L;
			}
		}
		return roundedPositive(fuelFloatingPointCriticality(fuel, cell, poison));
	}

	@Override
	protected boolean isFuelPrimed(int[] cell) {
		FuelBunch bunch = fuelBunch(cell);
		return bunch != null && bunch.primed;
	}

	@Override
	protected boolean isFuelCritical(FluxState result, int index, int[] cell, double poison) {
		FuelBunch bunch = fuelBunch(cell);
		return bunch == null ? super.isFuelCritical(result, index, cell, poison)
			: bunch.flux >= fuelCriticality(result.fuels[index], cell, poison);
	}

	@Override
	protected long fuelNeutronLineFlux(SolidFissionRecipes.FuelInfo fuel, int[] cell, double poison) {
		return Math.max(0L, fuel.intrinsicFlux);
	}

	@Override
	protected double fuelHeatLineMultiplier(int lineMultiplier) {
		return Math.max(0, lineMultiplier);
	}

	@Override
	protected void onFluxCalculationStarted() {
		for (FuelBunch bunch : fuelBunches) {
			bunch.flux = 0L;
			bunch.sourceCount = 0L;
			bunch.primed = bunch.wasFunctional;
			bunch.seedRepresentative = prepareBunchForFlux(bunch);
		}
	}

	@Override
	protected void onFuelFluxAdded(FluxState result, int index, int[] cell, long addedFlux) {
		FuelBunch bunch = fuelBunch(cell);
		if (bunch != null) bunch.flux = addSaturated(bunch.flux, addedFlux);
	}

	@Override
	protected boolean isAdditionalFuelFluxSink(Block block, int meta, int x, int y, int z) {
		return block == NCBlocks.pebbleFissionChamber;
	}

	@Override
	protected void onAdditionalFuelFluxAbsorbed(FluxState result, int localX, int localY, int localZ, long addedFlux) {
		FuelBunch bunch = fuelBunchByCell.get(Long.valueOf(localKey(localX, localY, localZ)));
		if (bunch != null) bunch.flux = addSaturated(bunch.flux, addedFlux);
	}

	@Override
	protected void onFuelSimulationTickStarted() {
		for (FuelBunch bunch : fuelBunches) bunch.functionalThisTick = false;
	}

	/** Apply the upstream undercooling lifetime ratio to the shared 1.7.10 reactor. */
	@Override
	protected void prepareFuelBurnProgress(FluxState flux) {
		double rawFuelHeating = 0D;
		int count = Math.min(cellList.size(), flux.critical.length);
		for (int i = 0; i < count; i++) {
			if (!flux.valid[i] || !flux.critical[i]) continue;
			int[] cell = cellList.get(i);
			SolidFissionRecipes.FuelInfo fuel = fuelInfo(cell[3]);
			if (!(fuel instanceof PebbleFissionFuelData.FuelInfo) || !canRunFuelCell(cell, fuel)) continue;
			int lines = i < flux.lines.length ? flux.lines[i] : 0;
			double heat = fuel.scaledHeat() * nonNegative(fuelHeatLineMultiplier(lines))
				* nonNegative(fuelModeratorHeatMultiplier(cell, fuel))
				* nonNegative(fuelHeatMultiplier(cell, fuel));
			if (Double.isNaN(heat) || heat <= 0D) continue;
			rawFuelHeating = Math.min(Double.MAX_VALUE, rawFuelHeating + heat);
		}

		pruneInvalidCoolers();
		double availableCooling = 0D;
		for (TilePebbleFissionCooler cooler : coolers) {
			availableCooling = Math.min(Double.MAX_VALUE, availableCooling + cooler.availableCooling());
		}
		fuelBurnSpeedMultiplier = PebbleFissionBurnModel.burnSpeedMultiplier(rawFuelHeating,
			availableCooling, Math.max(0, NuclearCraft.pebbleFissionCoolingEfficiencyLeniency));
	}

	@Override
	protected double fuelBurnProgressMultiplier(int[] cell, SolidFissionRecipes.FuelInfo fuel) {
		return fuel instanceof PebbleFissionFuelData.FuelInfo ? fuelBurnSpeedMultiplier : 1D;
	}

	private static double nonNegative(double value) {
		return Double.isNaN(value) || value <= 0D ? 0D : value;
	}

	@Override
	protected void onFuelCellFunctionalState(int[] cell, SolidFissionRecipes.FuelInfo fuel, boolean functional) {
		FuelBunch bunch = fuelBunch(cell);
		if (functional && bunch != null) bunch.functionalThisTick = true;
	}

	@Override
	protected void onFuelSimulationTickFinished() {
		for (FuelBunch bunch : fuelBunches) bunch.wasFunctional = bunch.functionalThisTick;
	}

	@Override
	protected void markFuelGroupProducing(FluxState result, int index, int[] cell,
			Map<Long, Integer> indexByPosition, ArrayDeque<Integer> queue, boolean[] queued) {
		FuelBunch bunch = fuelBunch(cell);
		if (bunch == null || !bunch.primed) {
			super.markFuelGroupProducing(result, index, cell, indexByPosition, queue, queued);
			return;
		}
		for (int[] member : bunch.cells) {
			Integer memberIndex = indexByPosition.get(Long.valueOf(localKey(member[4], member[5], member[6])));
			if (memberIndex == null || !result.valid[memberIndex.intValue()]) continue;
			int i = memberIndex.intValue();
			result.producing[i] = true;
			if (queue != null && !result.emitted[i] && !queued[i]) {
				queue.addLast(Integer.valueOf(i));
				queued[i] = true;
			}
		}
	}

	@Override
	protected double fuelHeatMultiplier(int[] cell, SolidFissionRecipes.FuelInfo fuel) {
		FuelBunch bunch = fuelBunch(cell);
		return bunch == null ? 1D : bunch.bunchingFactor;
	}

	@Override
	protected double fuelModeratorHeatMultiplier(int[] cell, SolidFissionRecipes.FuelInfo fuel) {
		// Pebble Fission's individual neutron-line count already sets its heat;
		// adjacent moderators only alter neutron flux and moderator efficiency.
		return 1D;
	}

	@Override
	protected boolean includeFuelInBaseHeating(int[] cell, SolidFissionRecipes.FuelInfo fuel,
			boolean running, boolean hasDecayHeat) {
		return running || hasDecayHeat;
	}

	@Override
	protected boolean applyFuelDecayHeat(boolean running) { return !running; }

	@Override
	protected boolean decayHeatContributesToEffectiveHeating(boolean running) { return !running; }

	@Override
	protected boolean decayHeatContributesToMeanHeatMultiplier(boolean running) { return !running; }

	@Override
	protected double fuelFluxEfficiency(long flux, double criticality, int[] cell) {
		FuelBunch bunch = fuelBunch(cell);
		double normalizedFlux = bunch == null ? flux : (double) bunch.flux / Math.max(1L, bunch.surfaceFactor);
		double c = Double.isNaN(criticality) || criticality <= 0D ? 1D : criticality;
		double numerator = 1D + Math.exp(-2D * c);
		double exponent = 2D * (normalizedFlux - 2D * c);
		if (exponent > 700D) return 0D;
		if (exponent < -700D) return numerator;
		return numerator / (1D + Math.exp(exponent));
	}

	@Override
	protected int energyProductionMultiplier() { return 100; }

	@Override
	protected int steamProductionMultiplier() { return 0; }

	@Override
	protected void onStructureScanned() {
		coolers.clear();
		for (TileEntity tile : interiorTileEntities()) {
			if (tile instanceof TilePebbleFissionCooler) coolers.add((TilePebbleFissionCooler) tile);
		}
	}

	@Override
	protected void onFuelCellActivity(int[] cell, SolidFissionRecipes.FuelInfo fuel, boolean running) {
		if (worldObj == null || !NuclearCraft.radiationEnabled || !NuclearCraft.radiationCheckTileEntities) return;
		TileEntity tile = worldObj.getTileEntity(cell[0], cell[1], cell[2]);
		if (!(tile instanceof TilePebbleFissionChamber)) return;
		double radiation = running && fuel instanceof PebbleFissionFuelData.FuelInfo
			? ((PebbleFissionFuelData.FuelInfo) fuel).processRadiation() : 0D;
		((TilePebbleFissionChamber) tile).setActiveRadiationLevel(radiation);
	}

	@Override
	protected boolean depleteFuelCell(int[] cell, SolidFissionRecipes.FuelInfo fuel) {
		TileEntity tile = worldObj.getTileEntity(cell[0], cell[1], cell[2]);
		if (!(tile instanceof TilePebbleFissionChamber)
				|| !(fuel instanceof PebbleFissionFuelData.FuelInfo)) return true;
		return ((TilePebbleFissionChamber) tile).consumeFuel(cell[3]);
	}

	private void pruneInvalidCoolers() {
		if (worldObj == null) return;
		for (Iterator<TilePebbleFissionCooler> iterator = coolers.iterator(); iterator.hasNext();) {
			TilePebbleFissionCooler cooler = iterator.next();
			if (cooler == null || cooler.isInvalid() || worldObj.getTileEntity(
					cooler.xCoord, cooler.yCoord, cooler.zCoord) != cooler) iterator.remove();
		}
	}

	@Override
	protected long coolGeneratedHeat(long availableHeat) {
		pruneInvalidCoolers();
		long transferred = 0L;
		for (TilePebbleFissionCooler cooler : coolers) {
			long remaining = availableHeat - transferred;
			if (remaining <= 0L) break;
			transferred += cooler.processHeat(remaining);
		}
		return transferred;
	}

	@Override
	protected void generateOutputs(double rawHeat, double weightedEfficiency, double thermalEfficiency) {
		// Pebble Fission exports energy as hot gas; the turbine converts it to RF.
		steamOutput = 0;
		generation = 0;
	}

	@Override
	public void updateEntity() {
		super.updateEntity();
		if (worldObj == null || worldObj.isRemote || isInvalid()) return;
		pushHotGas();
	}

	/** Route interior cooler tanks through the controller's exterior fluid port. */
	@Override
	public int fill(ForgeDirection from, FluidStack resource, boolean doFill) {
		if (resource == null || resource.getFluid() == null || resource.amount <= 0
				|| !canFill(from, resource.getFluid())) return 0;
		if (coolers.isEmpty()) return 0;
		int remaining = resource.amount;
		int filled = 0;
		int start = Math.floorMod(nextCoolerFillIndex, coolers.size());
		for (int offset = 0; offset < coolers.size() && remaining > 0; offset++) {
			TilePebbleFissionCooler cooler = coolers.get((start + offset) % coolers.size());
			FluidStack offer = resource.copy();
			offer.amount = remaining;
			int accepted = cooler.fill(from, offer, doFill);
			filled += accepted;
			remaining -= accepted;
		}
		if (doFill && filled > 0) nextCoolerFillIndex = (start + 1) % coolers.size();
		return filled;
	}

	@Override
	public boolean canFill(ForgeDirection from, Fluid fluid) {
		if (fluid == null) return false;
		pruneInvalidCoolers();
		for (TilePebbleFissionCooler cooler : coolers) {
			if (cooler.canFill(from, fluid)) return true;
		}
		return false;
	}

	@Override
	public FluidStack drain(ForgeDirection from, int maxDrain, boolean doDrain) {
		return drainCoolers(from, maxDrain, null, doDrain);
	}

	@Override
	public FluidStack drain(ForgeDirection from, FluidStack resource, boolean doDrain) {
		if (resource == null || resource.getFluid() == null || resource.amount <= 0) return null;
		return drainCoolers(from, resource.amount, resource, doDrain);
	}

	private FluidStack drainCoolers(ForgeDirection from, int maxDrain, FluidStack requested, boolean doDrain) {
		pruneInvalidCoolers();
		if (maxDrain <= 0) return null;
		int remaining = maxDrain;
		FluidStack result = null;
		for (TilePebbleFissionCooler cooler : coolers) {
			if (remaining <= 0) break;
			FluidStack candidate;
			if (requested == null) {
				candidate = cooler.drain(from, remaining, false);
			} else {
				FluidStack offer = requested.copy();
				offer.amount = remaining;
				candidate = cooler.drain(from, offer, false);
			}
			if (candidate == null || candidate.amount <= 0
					|| result != null && !result.isFluidEqual(candidate)) continue;

			FluidStack drained;
			if (doDrain) {
				if (requested == null) {
					drained = cooler.drain(from, Math.min(remaining, candidate.amount), true);
				} else {
					FluidStack offer = requested.copy();
					offer.amount = Math.min(remaining, candidate.amount);
					drained = cooler.drain(from, offer, true);
				}
			} else {
				drained = candidate;
			}
			if (drained == null || drained.amount <= 0) continue;
			if (result == null) {
				result = drained.copy();
				result.amount = 0;
			}
			result.amount += drained.amount;
			remaining -= drained.amount;
		}
		return result;
	}

	@Override
	public boolean canDrain(ForgeDirection from, Fluid fluid) {
		pruneInvalidCoolers();
		for (TilePebbleFissionCooler cooler : coolers) {
			if (cooler.canDrain(from, fluid)) return true;
		}
		return false;
	}

	@Override
	public FluidTankInfo[] getTankInfo(ForgeDirection from) {
		pruneInvalidCoolers();
		List<FluidTankInfo> tankInfo = new ArrayList<FluidTankInfo>();
		for (TilePebbleFissionCooler cooler : coolers) {
			FluidTankInfo[] coolerInfo = cooler.getTankInfo(from);
			for (FluidTankInfo info : coolerInfo) tankInfo.add(info);
		}
		return tankInfo.toArray(new FluidTankInfo[tankInfo.size()]);
	}

	/** First coolant stack, with amounts combined when several coolers share it. */
	public FluidStack pebbleInputFluid() {
		return combinedCoolerTank(0);
	}

	/** First hot-gas stack, with amounts combined when several coolers share it. */
	public FluidStack pebbleOutputFluid() {
		return combinedCoolerTank(1);
	}

	private FluidStack combinedCoolerTank(int tankIndex) {
		pruneInvalidCoolers();
		FluidStack combined = null;
		for (TilePebbleFissionCooler cooler : coolers) {
			FluidTankInfo[] info = cooler.getTankInfo(ForgeDirection.UNKNOWN);
			if (tankIndex >= info.length || info[tankIndex] == null || info[tankIndex].fluid == null) continue;
			FluidStack fluid = info[tankIndex].fluid;
			if (fluid.amount <= 0) continue;
			if (combined == null) combined = fluid.copy();
			else if (combined.isFluidEqual(fluid)) {
				combined.amount = (int) Math.min(Integer.MAX_VALUE, (long) combined.amount + fluid.amount);
			}
		}
		return combined;
	}

	/** Push hot gas into adjacent turbines or heat exchangers when possible. */
	private void pushHotGas() {
		pruneInvalidCoolers();
		if (coolers.isEmpty()) return;
		for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
			TileEntity tile = worldObj.getTileEntity(xCoord + side.offsetX, yCoord + side.offsetY, zCoord + side.offsetZ);
			if (!(tile instanceof IFluidHandler)) continue;
			IFluidHandler handler = (IFluidHandler) tile;
			for (TilePebbleFissionCooler cooler : coolers) {
				FluidStack offer = cooler.drain(side.getOpposite(), Integer.MAX_VALUE, false);
				if (offer == null || offer.amount <= 0) continue;
				int accepted = handler.fill(side.getOpposite(), offer, true);
				if (accepted > 0) cooler.drain(side.getOpposite(), accepted, true);
			}
		}
	}
}
