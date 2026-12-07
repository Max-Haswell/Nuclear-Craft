package nc.itemblock.machine;

import static nc.util.InfoNC.text;

import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

public class ItemBlockInfuser extends ItemBlockNC {
	
	public ItemBlockInfuser(Block block) {
		super(block, new String[] {
			text("nc.tooltip.uses_rf_and_water_to_infuse_items"),
			text("nc.tooltip.and_can_accept_speed_and_efficiency_upgrades")
		});
	}
}
