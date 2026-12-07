package nc.itemblock.machine;

import static nc.util.InfoNC.text;

import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

public class ItemBlockCrystallizer extends ItemBlockNC {
	
	public ItemBlockCrystallizer(Block block) {
		super(block, new String[] {
			text("nc.tooltip.uses_rf_to_grow_crystals_from_small_parts"),
			text("nc.tooltip.and_can_accept_speed_and_efficiency_upgrades")
		});
	}
}
