package nc.itemblock.machine;

import static nc.util.InfoNC.text;

import nc.util.InfoNC;
import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

public class ItemBlockCollector extends ItemBlockNC {

	public ItemBlockCollector(Block block) {
		super(block,new String[] {text("nc.tooltip.slowly_generates_helium_4_from_the_thorium_inside_it")});
	}
}
