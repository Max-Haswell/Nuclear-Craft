package nc.itemblock.generator;

import static nc.util.InfoNC.params;

import nc.NuclearCraft;
import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

public class ItemBlockDenseSteamDecompressor extends ItemBlockNC {

	public ItemBlockDenseSteamDecompressor(Block block) {
		super(block,new String[] {params("nc.tooltip.params.takes_in_superdense_steam_and_decompresses_it_to_form_dense_steam_at_a_maximum_rate_of_s_mbt_of_superdense_steam_to_s_mbt_of_dense_steam", NuclearCraft.steamDecompressRate, NuclearCraft.steamDecompressRate*1000)});
	}
}