package nc.itemblock.generator;

import static nc.util.InfoNC.text;

import nc.util.InfoNC;
import nc.NuclearCraft;
import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

public class ItemBlockSolarPanel extends ItemBlockNC {

	public ItemBlockSolarPanel(Block block) {
		super(block,new String[] {text("nc.tooltip.generates_a_constant_stream"), text("nc.tooltip.of_") + NuclearCraft.solarRF + text("nc.tooltip._rft_during_the_day"), text("nc.tooltip.and_generates_less_during_dawn_dusk_and_night")});
	}
}