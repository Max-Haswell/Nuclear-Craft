package nc.itemblock.generator;

import static nc.util.InfoNC.text;
import static nc.util.InfoNC.params;

import nc.NuclearCraft;
import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

public class ItemBlockSolarPanel extends ItemBlockNC {

	public ItemBlockSolarPanel(Block block) {
		super(block,new String[] {params("nc.tooltip.params.generates_a_constant_stream_of_s_rft_during_the_day", NuclearCraft.solarRF), text("nc.tooltip.and_generates_less_during_dawn_dusk_and_night")});
	}
}