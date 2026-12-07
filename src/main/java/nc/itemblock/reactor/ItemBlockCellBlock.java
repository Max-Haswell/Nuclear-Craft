package nc.itemblock.reactor;

import static nc.util.InfoNC.text;

import nc.util.InfoNC;
import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

public class ItemBlockCellBlock extends ItemBlockNC {

	public ItemBlockCellBlock(Block block) {
		super(block,new String[] {text("nc.tooltip.used_in_the_construction_of_fission_reactors"), text("nc.tooltip.adjacent_blocks_will_generate_extra_power"), text("nc.tooltip.and_heat_if_adjacent_to_n_other_cell"), text("nc.tooltip.compartments_or_graphite_blocks_followed"), text("nc.tooltip.by_cell_compartments_in_the_same_direction"), text("nc.tooltip.it_will_generate_n1_times_the_power_and"), text("nc.tooltip.n1n22_times_the_heat")});
	}
}
