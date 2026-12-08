package nc.itemblock.machine;

import static nc.util.InfoNC.text;

import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

public class ItemBlockManufactory extends ItemBlockNC {
	
	public ItemBlockManufactory(Block block) {
		super(block, new String[] {
			text("nc.tooltip.uses_rf_to_grind_materials_into_dusts"),
			text("nc.tooltip.and_can_accept_speed_and_efficiency_upgrades")
		});
	}
}
