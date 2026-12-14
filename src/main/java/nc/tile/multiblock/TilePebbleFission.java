package nc.tile.multiblock;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import nc.NuclearCraft;
import nc.block.NCBlocks;
import nc.block.multiblock.BlockPebbleFissionController;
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
	private int nextCoolerFillIndex;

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
		if (worldObj == null || !NuclearCraft.radiationEnabled || !NuclearCraft.radiationCheckBlocks) return;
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
