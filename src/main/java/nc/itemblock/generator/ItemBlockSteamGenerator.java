package nc.itemblock.generator;

import static nc.util.InfoNC.text;
import static nc.util.InfoNC.params;

import nc.NuclearCraft;
import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

public class ItemBlockSteamGenerator extends ItemBlockNC {

	public ItemBlockSteamGenerator(Block block) {
		super(block,new String[] {params("nc.tooltip.params.generates_rf_from_steam_at_a_maximum_rate_of_s_mbt_to_s_rft", NuclearCraft.steamRFUsageRate, NuclearCraft.steamRFUsageRate*2), text("nc.tooltip.2_rf_per_1_mb_of_steam")});
	}
}