package nc.itemblock.machine;

import static nc.util.InfoNC.text;

import nc.util.InfoNC;
import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

public class ItemBlockHeliumExtractor extends ItemBlockNC {

	public ItemBlockHeliumExtractor(Block block) {
		super(block,new String[] {text("nc.tooltip.uses_rf_to_carefully_extract_liquid_helium_from"), text("nc.tooltip.its_cells_so_that_it_can_be_transferred_as_a_fluid")});
	}
}
