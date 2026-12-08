package nc.itemblock.machine;

import static nc.util.InfoNC.text;

import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

public class ItemBlockRockCrusher extends ItemBlockNC {
	
	public ItemBlockRockCrusher(Block block) {
		super(block, new String[] {
			text("nc.tooltip.uses_rf_to_crush_rock_and_ores_into_dusts"),
			text("nc.tooltip.and_can_accept_speed_and_efficiency_upgrades")
		});
	}
}
