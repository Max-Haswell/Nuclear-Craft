package nc.itemblock.machine;

import static nc.util.InfoNC.text;

import nc.util.InfoNC;
import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

public class ItemBlockCooler extends ItemBlockNC {

	public ItemBlockCooler(Block block) {
		super(block,new String[] {text("nc.tooltip.uses_rf_to_cool_helium_4_drastically_to_temperatures_of"), text("nc.tooltip.around_3_kelvin_above_absolute_zero_liquifying_it"), text("nc.tooltip.can_accept_speed_and_efficiency_upgrades")});
	}
}
