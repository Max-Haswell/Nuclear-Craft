package nc.itemblock.machine;

import static nc.util.InfoNC.text;

import nc.util.InfoNC;
import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

public class ItemBlockFactory extends ItemBlockNC {

	public ItemBlockFactory(Block block) {
		super(block,new String[] {text("nc.tooltip.a_useful_machine_that_uses_rf_to_create_machine"), text("nc.tooltip.parts_and_efficiently_process_ores"), text("nc.tooltip.can_accept_speed_and_efficiency_upgrades")});
	}
}
