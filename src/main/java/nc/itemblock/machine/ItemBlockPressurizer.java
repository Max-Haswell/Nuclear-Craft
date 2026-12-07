package nc.itemblock.machine;

import static nc.util.InfoNC.text;

import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

public class ItemBlockPressurizer extends ItemBlockNC {
	
	public ItemBlockPressurizer(Block block) {
		super(block, new String[] {
			text("nc.tooltip.uses_rf_to_press_dusts_into_ingots_and_plates"),
			text("nc.tooltip.and_can_accept_speed_and_efficiency_upgrades")
		});
	}
}
