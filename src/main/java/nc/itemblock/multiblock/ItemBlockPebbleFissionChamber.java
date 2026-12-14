package nc.itemblock.multiblock;

import static nc.util.InfoNC.text;

import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

/** Item form of a TRISO fuel-loading chamber. */
public class ItemBlockPebbleFissionChamber extends ItemBlockNC {
	public ItemBlockPebbleFissionChamber(Block block) {
		super(block, text("nc.tooltip.pebble_fission_chamber"));
	}
}
