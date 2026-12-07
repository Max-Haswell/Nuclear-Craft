package nc.itemblock.generator;

import static nc.util.InfoNC.text;

import nc.util.InfoNC;
import nc.NuclearCraft;
import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

public class ItemBlockRTG extends ItemBlockNC {

	public ItemBlockRTG(Block block) {
		super(block,new String[] {text("nc.tooltip.generates_a_constant_stream_of_") + NuclearCraft.RTGRF + text("nc.tooltip._rft")});
	}
}