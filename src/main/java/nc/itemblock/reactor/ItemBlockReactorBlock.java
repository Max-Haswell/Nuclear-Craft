package nc.itemblock.reactor;

import static nc.util.InfoNC.text;

import nc.util.InfoNC;
import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

public class ItemBlockReactorBlock extends ItemBlockNC {

	public ItemBlockReactorBlock(Block block) {
		super(block,new String[] {text("nc.tooltip.used_in_the_construction_of_fission_reactors")});
	}
}
