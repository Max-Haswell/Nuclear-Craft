package nc.itemblock.machine;

import static nc.util.InfoNC.text;

import nc.util.InfoNC;
import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

public class ItemBlockRecycler extends ItemBlockNC {

	public ItemBlockRecycler(Block block) {
		super(block,new String[] {text("nc.tooltip.uses_rf_to_extract_materials_from_depleted_cells"), text("nc.tooltip.and_can_accept_speed_and_efficiency_upgrades")});
	}
}
