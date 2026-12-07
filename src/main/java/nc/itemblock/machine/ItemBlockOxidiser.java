package nc.itemblock.machine;

import static nc.util.InfoNC.text;

import nc.util.InfoNC;
import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

public class ItemBlockOxidiser extends ItemBlockNC {

	public ItemBlockOxidiser(Block block) {
		super(block,new String[] {text("nc.tooltip.uses_rf_to_oxidise_materials_and_make_fuels_more_efficient"), text("nc.tooltip.can_accept_speed_and_efficiency_upgrades")});
	}
}
