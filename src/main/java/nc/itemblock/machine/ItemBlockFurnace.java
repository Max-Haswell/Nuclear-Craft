package nc.itemblock.machine;

import static nc.util.InfoNC.text;

import nc.util.InfoNC;
import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

public class ItemBlockFurnace extends ItemBlockNC {

	public ItemBlockFurnace(Block block) {
		super(block,new String[] {text("nc.tooltip.a_more_efficient_furnace___smelts_items_faster"), text("nc.tooltip.and_also_uses_less_fuel_per_operation")});
	}
}
