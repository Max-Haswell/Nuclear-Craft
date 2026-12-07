package nc.itemblock.nuke;

import static nc.util.InfoNC.text;

import nc.util.InfoNC;
import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

public class ItemBlockAntimatterBomb extends ItemBlockNC {

	public ItemBlockAntimatterBomb(Block block) {
		super(block,new String[] {text("nc.tooltip.show_the_world_what_would_have_happened"), text("nc.tooltip.if_ewan_mcgregor_did_not_have_a_helicopter"), text("nc.tooltip.at_his_disposal")});
	}
}