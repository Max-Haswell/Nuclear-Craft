package nc.itemblock.generator;

import static nc.util.InfoNC.params;

import nc.NuclearCraft;
import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

public class ItemBlockCfRTG extends ItemBlockNC {

	public ItemBlockCfRTG(Block block) {
		super(block,new String[] {params("nc.tooltip.params.generates_a_constant_stream_of_s_rft", NuclearCraft.CfRTGRF)});
	}
}