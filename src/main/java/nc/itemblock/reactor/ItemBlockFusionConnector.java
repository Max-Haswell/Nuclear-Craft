package nc.itemblock.reactor;

import static nc.util.InfoNC.text;

import nc.util.InfoNC;
import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

public class ItemBlockFusionConnector extends ItemBlockNC {

	public ItemBlockFusionConnector(Block block) {
		super(block,new String[] {text("nc.tooltip.used_to_connect_a_fusion_reactor_core"), text("nc.tooltip.to_an_electromagnet_ring")});
	}
}
