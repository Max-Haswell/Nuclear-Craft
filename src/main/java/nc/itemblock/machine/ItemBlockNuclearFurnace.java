package nc.itemblock.machine;

import static nc.util.InfoNC.text;

import nc.util.InfoNC;
import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

public class ItemBlockNuclearFurnace extends ItemBlockNC {

	public ItemBlockNuclearFurnace(Block block) {
		super(block,new String[] {text("nc.tooltip.smelts_items_very_quickly_using_uranium_and"), text("nc.tooltip.thorium_ingots_and_dust_as_fuel")});
	}
}
