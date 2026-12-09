package nc.itemblock.multiblock;

import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

/** Предмет-блок контроллера солевого реактора. */
public class ItemBlockSaltFission extends ItemBlockNC {

	public ItemBlockSaltFission(Block block) {
		super(block, "nc.tooltip.salt_fission_mb_controller");
	}
}
