package nc.itemblock.reactor;

import static nc.util.InfoNC.text;

import nc.util.InfoNC;
import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

public class ItemBlockSpeedBlock extends ItemBlockNC {

	public ItemBlockSpeedBlock(Block block) {
		super(block,new String[] {text("nc.tooltip.causes_fuel_cells_to_deplete_faster_in"), text("nc.tooltip.fission_reactors_the_increase_in_the_rate_of"), text("nc.tooltip.depletion_is_proportional_to_the_standard"), text("nc.tooltip.rate_of_the_depletion_of_fuel_in_the_reactor"), text("nc.tooltip.with_no_speed_blocks_installed")});
	}
}
