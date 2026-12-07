package nc.itemblock.machine;

import static nc.util.InfoNC.text;

import nc.util.InfoNC;
import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

public class ItemBlockHastener extends ItemBlockNC {

	public ItemBlockHastener(Block block) {
		super(block,new String[] {text("nc.tooltip.uses_rf_to_cause_radioactive_materials_to_decay_quickly"), text("nc.tooltip.and_can_accept_speed_and_efficiency_upgrades")});
	}
}
