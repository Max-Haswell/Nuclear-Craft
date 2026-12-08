package nc.itemblock.machine;

import static nc.util.InfoNC.text;

import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

public class ItemBlockAlloyFurnace extends ItemBlockNC {
	
	public ItemBlockAlloyFurnace(Block block) {
		super(block, new String[] {
			text("nc.tooltip.uses_rf_to_combine_two_items_into_one"),
			text("nc.tooltip.and_can_accept_speed_and_efficiency_upgrades")
		});
	}
}
