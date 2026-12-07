package nc.itemblock.machine;

import static nc.util.InfoNC.text;

import nc.util.InfoNC;
import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

public class ItemBlockSeparator extends ItemBlockNC {

	public ItemBlockSeparator(Block block) {
		super(block,new String[] {text("nc.tooltip.uses_rf_to_separate_materials_into_different_isotopes"), text("nc.tooltip.and_can_accept_speed_and_efficiency_upgrades")});
	}
}
