package nc.itemblock.machine;

import static nc.util.InfoNC.text;

import nc.util.InfoNC;
import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

public class ItemBlockElectrolyser extends ItemBlockNC {

	public ItemBlockElectrolyser(Block block) {
		super(block,new String[] {text("nc.tooltip.uses_rf_and_water_to_produce_oxygen_hydrogen_and_deuterium"), text("nc.tooltip.and_can_accept_speed_and_efficiency_upgrades")});
	}
}
