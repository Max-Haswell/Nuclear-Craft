package nc.itemblock.generator;

import static nc.util.InfoNC.text;

import nc.util.InfoNC;
import nc.NuclearCraft;
import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

public class ItemBlockSteamGenerator extends ItemBlockNC {

	public ItemBlockSteamGenerator(Block block) {
		super(block,new String[] {text("nc.tooltip.generates_rf_from_steam_at_a_maximum"), text("nc.tooltip.rate_of_") + NuclearCraft.steamRFUsageRate + text("nc.tooltip._mbt_to_") + NuclearCraft.steamRFUsageRate*2 + text("nc.tooltip._rft"), text("nc.tooltip.2_rf_per_1_mb_of_steam")});
	}
}