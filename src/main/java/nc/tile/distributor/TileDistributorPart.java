package nc.tile.distributor;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * Shared topology helpers for the 1.7.10 distributor. Connected parts form a
 * network without loading neighboring chunks; each inlet owns a share of the
 * network's storage so that saved data remains attached to ordinary tile
 * entities when the network is joined or split.
 */
public abstract class TileDistributorPart extends TileEntity {

	public static final int BASE_ITEM_CAPACITY = 64;
	public static final int BASE_FLUID_CAPACITY = 4000;
	public static final int BASE_ENERGY_CAPACITY = 16000;

	/** Returns the loaded, face-connected distributor parts in stable order. */
	public final List<TileDistributorPart> getNetworkParts() {
		List<TileDistributorPart> parts = new ArrayList<TileDistributorPart>();
		if (worldObj == null) {
			parts.add(this);
			return parts;
		}

		Set<TileDistributorPart> visited = Collections.newSetFromMap(
			new IdentityHashMap<TileDistributorPart, Boolean>());
		ArrayDeque<TileDistributorPart> pending = new ArrayDeque<TileDistributorPart>();
		visited.add(this);
		pending.add(this);

		while (!pending.isEmpty()) {
			TileDistributorPart current = pending.removeFirst();
			parts.add(current);
			for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
				int x = current.xCoord + side.offsetX;
				int y = current.yCoord + side.offsetY;
				int z = current.zCoord + side.offsetZ;
				if (!worldObj.blockExists(x, y, z)) {
					continue;
				}
				TileEntity tile = worldObj.getTileEntity(x, y, z);
				if (tile instanceof TileDistributorPart) {
					TileDistributorPart part = (TileDistributorPart) tile;
					if (visited.add(part)) {
						pending.addLast(part);
					}
				}
			}
		}

		Collections.sort(parts, new Comparator<TileDistributorPart>() {
			@Override
			public int compare(TileDistributorPart a, TileDistributorPart b) {
				if (a.xCoord != b.xCoord) return a.xCoord < b.xCoord ? -1 : 1;
				if (a.yCoord != b.yCoord) return a.yCoord < b.yCoord ? -1 : 1;
				if (a.zCoord != b.zCoord) return a.zCoord < b.zCoord ? -1 : 1;
				return 0;
			}
		});
		return parts;
	}

	/** Inlets in the same deterministic order as their network parts. */
	public final List<TileDistributorInlet> getNetworkInlets() {
		List<TileDistributorInlet> inlets = new ArrayList<TileDistributorInlet>();
		for (TileDistributorPart part : getNetworkParts()) {
			if (part instanceof TileDistributorInlet) {
				inlets.add((TileDistributorInlet) part);
			}
		}
		return inlets;
	}

	/** Total capacity represented by all parts, clamped to the 1.7.10 int API. */
	public final int getNetworkCapacity(int capacityPerPart) {
		long capacity = (long) Math.max(1, getNetworkParts().size()) * (long) capacityPerPart;
		return clampToInt(capacity);
	}

	/**
	 * Divides a network-wide capacity evenly among its inlet tiles. Remainder
	 * units go to the inlets first in coordinate order, making the sum exact.
	 */
	protected final int getInletCapacityShare(int capacityPerPart) {
		List<TileDistributorPart> parts = getNetworkParts();
		List<TileDistributorInlet> inlets = new ArrayList<TileDistributorInlet>();
		for (TileDistributorPart part : parts) {
			if (part instanceof TileDistributorInlet) {
				inlets.add((TileDistributorInlet) part);
			}
		}
		if (inlets.isEmpty()) {
			return capacityPerPart;
		}

		long total = (long) Math.max(1, parts.size()) * (long) capacityPerPart;
		long share = total / inlets.size();
		long remainder = total % inlets.size();
		int index = inlets.indexOf(this);
		if (index >= 0 && index < remainder) {
			share++;
		}
		return clampToInt(share);
	}

	static int clampToInt(long value) {
		if (value <= 0L) return 0;
		return value >= Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) value;
	}

	static boolean stacksMatch(ItemStack a, ItemStack b) {
		return a != null && b != null && a.isItemEqual(b) && ItemStack.areItemStackTagsEqual(a, b);
	}
}
