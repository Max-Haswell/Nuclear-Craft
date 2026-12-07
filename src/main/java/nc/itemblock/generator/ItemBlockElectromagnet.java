package nc.itemblock.generator;

import static nc.util.InfoNC.text;
import static nc.util.InfoNC.params;

import nc.NuclearCraft;
import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

public class ItemBlockElectromagnet extends ItemBlockNC {

	public ItemBlockElectromagnet(Block block) {
		super(block,new String[] {text("nc.tooltip.used_to_control_a_fusion_reactors_superhot_plasma"), params("nc.tooltip.params.requires_s_rft_to_run_continuously", NuclearCraft.electromagnetRF)});
	}
}
