package nc.itemblock.accelerator;

import static nc.util.InfoNC.text;

import nc.util.InfoNC;
import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

public class ItemBlockSynchrotron extends ItemBlockNC {

	public ItemBlockSynchrotron(Block block) {
		super(block,new String[] {text("nc.tooltip.place_at_the_corner_of_a_particle_accelerator_ring"), text("nc.tooltip.takes_in_electron_cells_and_fires_them_into_the_accelerator")});
	}
}
