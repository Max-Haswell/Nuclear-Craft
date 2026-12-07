package nc.itemblock.accelerator;

import static nc.util.InfoNC.text;
import static nc.util.InfoNC.params;

import nc.NuclearCraft;
import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

public class ItemBlockSuperElectromagnet extends ItemBlockNC {

	public ItemBlockSuperElectromagnet(Block block) {
		super(block,new String[] {text("nc.tooltip.used_to_control_the_beams_in_particle_accelerators"), params("nc.tooltip.params.requires_s_rft_to_run_continuously", NuclearCraft.superElectromagnetRF)});
	}
}
