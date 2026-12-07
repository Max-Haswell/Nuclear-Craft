package nc.itemblock.reactor;

import static nc.util.InfoNC.text;

import nc.util.InfoNC;
import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

public class ItemBlockGraphiteBlock extends ItemBlockNC {

	public ItemBlockGraphiteBlock(Block block) {
		super(block,new String[] {text("nc.tooltip.generates_additional_power_and_heat_in"), text("nc.tooltip.fission_reactors_in_a_fission_reactor_of"), text("nc.tooltip.c_fuel_cell_compartments_using_a_fuel_of"), text("nc.tooltip.base_power_p_each_graphite_block_produces"), text("nc.tooltip.cp10_rft_and_cp5_ht"), text("nc.tooltip.will_only_produce_additional_power_if_adjacent"), text("nc.tooltip.to_at_least_one_fuel_cell_compartment")});
	}
}
