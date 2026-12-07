package nc.itemblock.generator;

import static nc.util.InfoNC.text;

import nc.util.InfoNC;
import nc.NuclearCraft;
import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

public class ItemBlockDenseSteamDecompressor extends ItemBlockNC {

	public ItemBlockDenseSteamDecompressor(Block block) {
		super(block,new String[] {text("nc.tooltip.takes_in_superdense_steam_and_decompresses_it_to"), text("nc.tooltip.form_dense_steam_at_a_maximum_rate_of_") + NuclearCraft.steamDecompressRate + text("nc.tooltip._mbt_of"), text("nc.tooltip.superdense_steam_to_") + NuclearCraft.steamDecompressRate*1000 + text("nc.tooltip._mbt_of_dense_steam")});
	}
}