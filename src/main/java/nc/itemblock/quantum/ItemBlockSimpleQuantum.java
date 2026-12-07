package nc.itemblock.quantum;

import static nc.util.InfoNC.text;

import nc.util.InfoNC;
import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

public class ItemBlockSimpleQuantum extends ItemBlockNC {

	public ItemBlockSimpleQuantum(Block block) {
		super(block,new String[] {text("nc.tooltip.a_block_that_mimics_the_probabilistic"), text("nc.tooltip.quantum_mechanical_physics_of_a_spin_12"), text("nc.tooltip.particle_such_as_an_electron_or_a_neutron")});
	}
}
