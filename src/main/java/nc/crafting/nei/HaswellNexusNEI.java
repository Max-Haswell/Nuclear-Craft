package nc.crafting.nei;

import nc.block.NCBlocks;
import nc.compat.HaswellNexusCompat;
import nc.item.NCItems;
import net.minecraft.item.ItemStack;
import codechicken.nei.api.API;

/** Exact-metadata NEI hiding for variants proven fully synchronized by the optional Nexus bridge. */
public final class HaswellNexusNEI {

	private HaswellNexusNEI() {}

	public static void hideSyncedOldItems() {
		hideOre(0);
		hideOre(1);
		hideOre(2);
		hideOre(4);

		hideIngot(0);
		hideIngot(1);
		hideIngot(2);
		// NuclearCraft uranium ingot metadata 4 deliberately stays visible:
		// Haswell Nexus has no uranium ingot equivalent.
	}

	private static void hideOre(int metadata) {
		if (NCBlocks.blockOre != null && HaswellNexusCompat.shouldHideOldOre(metadata)) {
			API.hideItem(new ItemStack(NCBlocks.blockOre, 1, metadata));
		}
	}

	private static void hideIngot(int metadata) {
		if (NCItems.material != null && HaswellNexusCompat.shouldHideOldIngot(metadata)) {
			API.hideItem(new ItemStack(NCItems.material, 1, metadata));
		}
	}
}
