package nc.itemblock.accelerator;

import static nc.util.InfoNC.text;

import nc.util.InfoNC;
import nc.NuclearCraft;
import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

public class ItemBlockSuperElectromagnet extends ItemBlockNC {

	public ItemBlockSuperElectromagnet(Block block) {
		super(block,new String[] {text("nc.tooltip.used_to_control_the_beams_in_particle_accelerators"), text("nc.tooltip.requires_") + NuclearCraft.superElectromagnetRF + text("nc.tooltip._rft_to_run_continuously")});
	}
}
