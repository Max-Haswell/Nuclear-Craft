package nc.itemblock.nuke;

import static nc.util.InfoNC.text;

import nc.util.InfoNC;
import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

public class ItemBlockNuke extends ItemBlockNC {

	public ItemBlockNuke(Block block) {
		super(block,new String[] {text("nc.tooltip.a_cruel_joke_a_fun_time_or_just_a_big_hole"), text("nc.tooltip.nuff_said")});
	}
}