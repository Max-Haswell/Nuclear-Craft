package nc.itemblock.machine;

import static nc.util.InfoNC.text;

import nc.util.InfoNC;
import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

public class ItemBlockCrusher extends ItemBlockNC {

	public ItemBlockCrusher(Block block) {
		super(block,new String[] {text("nc.tooltip.uses_burnable_fuels_to_crush_items")});
	}
}
