package nc.itemblock.multiblock;

import static nc.util.InfoNC.text;

import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

/** Item form of the Solid Fission controller. */
public class ItemBlockSolidFission extends ItemBlockNC {
	public ItemBlockSolidFission(Block block) {
		super(block, text("nc.tooltip.solid_fission_controller"));
	}
}
