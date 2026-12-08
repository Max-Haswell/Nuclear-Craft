package nc.itemblock.machine;

import static nc.util.InfoNC.text;

import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

public class ItemBlockFluidExtractor extends ItemBlockNC {
	
	public ItemBlockFluidExtractor(Block block) {
		super(block, new String[] {
			text("nc.tooltip.uses_rf_to_extract_fluid_from_items"),
			text("nc.tooltip.and_can_accept_speed_and_efficiency_upgrades")
		});
	}
}
