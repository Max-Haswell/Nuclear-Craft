package nc.itemblock.machine;

import static nc.util.InfoNC.text;

import nc.util.InfoNC;
import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

public class ItemBlockIoniser extends ItemBlockNC {

	public ItemBlockIoniser(Block block) {
		super(block,new String[] {text("nc.tooltip.uses_rf_to_ionise_atoms_producing_ions"), text("nc.tooltip.and_can_accept_speed_and_efficiency_upgrades")});
	}
}
