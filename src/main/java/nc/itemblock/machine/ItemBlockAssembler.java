package nc.itemblock.machine;

import static nc.util.InfoNC.text;

import nc.util.InfoNC;
import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

public class ItemBlockAssembler extends ItemBlockNC {

	public ItemBlockAssembler(Block block) {
		super(block,new String[] {text("nc.tooltip.a_very_useful_machine_that_uses_rf_to_automate_nuclear_workspace_recipes"), text("nc.tooltip.use_sticks_to_block_slots_will_not_leave_empty_slots_unless_in_use_mode"), text("nc.tooltip.can_accept_speed_and_efficiency_upgrades")});
	}
}
