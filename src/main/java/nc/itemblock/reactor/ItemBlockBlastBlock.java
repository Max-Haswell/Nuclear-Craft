package nc.itemblock.reactor;

import static nc.util.InfoNC.text;

import nc.util.InfoNC;
import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

public class ItemBlockBlastBlock extends ItemBlockNC {

	public ItemBlockBlastBlock(Block block) {
		super(block,new String[] {text("nc.tooltip.an_incredibly_blast_resistant_block_which_is"), text("nc.tooltip.ideal_for_protecting_against_reactor_meltdowns"), text("nc.tooltip.it_is_three_times_as_resistant_as_obsidian")});
	}
}
