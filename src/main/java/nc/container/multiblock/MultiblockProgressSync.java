package nc.container.multiblock;

import net.minecraft.inventory.Container;
import net.minecraft.inventory.ICrafting;

/** Encode a full signed int over the two 16-bit fields used by 1.7.10 GUIs. */
public final class MultiblockProgressSync {

	private static final int PART_MASK = 0xFFFF;

	private MultiblockProgressSync() {}

	public static void sendInt(Container container, ICrafting crafting, int lowId, int highId, int value) {
		crafting.sendProgressBarUpdate(container, lowId, value & PART_MASK);
		crafting.sendProgressBarUpdate(container, highId, (value >>> 16) & PART_MASK);
	}

	/** Convert the signed short delivered by vanilla's progress-bar packet to an unsigned half. */
	public static int part(int value) {
		return value & PART_MASK;
	}

	public static int combine(int low, int high) {
		return (part(high) << 16) | part(low);
	}
}
