package nc.itemblock.machine;

import static nc.util.InfoNC.text;

import nc.util.InfoNC;
import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

public class ItemBlockIrradiator extends ItemBlockNC {

	public ItemBlockIrradiator(Block block) {
		super(block,new String[] {text("nc.tooltip.uses_rf_to_bathe_materials_in_neutron_radiation"), text("nc.tooltip.causing_changes_in_nuclear_structure"), text("nc.tooltip.can_accept_speed_and_efficiency_upgrades")});
	}
}
