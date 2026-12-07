package nc.itemblock.machine;

import static nc.util.InfoNC.text;

import nc.util.InfoNC;
import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

public class ItemBlockElectricFurnace extends ItemBlockNC {

	public ItemBlockElectricFurnace(Block block) {
		super(block,new String[] {text("nc.tooltip.uses_rf_to_smelt_items_and_can_accept"), text("nc.tooltip.speed_and_efficiency_upgrades")});
	}
}
