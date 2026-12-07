package nc.itemblock.generator;

import static nc.util.InfoNC.text;

import nc.util.InfoNC;
import nc.NuclearCraft;
import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

public class ItemBlockSteamDecompressor extends ItemBlockNC {

	public ItemBlockSteamDecompressor(Block block) {
		super(block,new String[] {text("nc.tooltip.takes_in_dense_steam_and_decompresses_it_to"), text("nc.tooltip.form_steam_at_a_maximum_rate_of_") + NuclearCraft.steamDecompressRate + text("nc.tooltip._mbt_of"), text("nc.tooltip.dense_steam_to_") + NuclearCraft.steamDecompressRate*1000 + text("nc.tooltip._mbt_of_steam")});
	}
}