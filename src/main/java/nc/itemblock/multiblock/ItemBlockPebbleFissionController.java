package nc.itemblock.multiblock;

import static nc.util.InfoNC.text;

import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

/** Item form of the Pebble Fission controller. */
public class ItemBlockPebbleFissionController extends ItemBlockNC {
	public ItemBlockPebbleFissionController(Block block) {
		super(block, text("nc.tooltip.pebble_fission_controller"));
	}
}
