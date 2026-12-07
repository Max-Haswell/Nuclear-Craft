package nc.itemblock.generator;

import static nc.util.InfoNC.text;

import nc.util.InfoNC;
import nc.NuclearCraft;
import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

public class ItemBlockElectromagnet extends ItemBlockNC {

	public ItemBlockElectromagnet(Block block) {
		super(block,new String[] {text("nc.tooltip.used_to_control_a_fusion_reactors_superhot_plasma"), text("nc.tooltip.requires_") + NuclearCraft.electromagnetRF + text("nc.tooltip._rft_to_run_continuously")});
	}
}
