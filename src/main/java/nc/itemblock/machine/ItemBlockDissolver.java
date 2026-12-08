package nc.itemblock.machine;

import static nc.util.InfoNC.text;

import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

public class ItemBlockDissolver extends ItemBlockNC {
	
	public ItemBlockDissolver(Block block) {
		super(block, new String[] {
			text("nc.tooltip.uses_rf_and_water_to_dissolve_items"),
			text("nc.tooltip.and_can_accept_speed_and_efficiency_upgrades")
		});
	}
}
