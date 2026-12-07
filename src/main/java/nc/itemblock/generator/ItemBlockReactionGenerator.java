package nc.itemblock.generator;

import static nc.util.InfoNC.params;

import nc.itemblock.ItemBlockNC;
import nc.tile.generator.TileReactionGenerator;
import net.minecraft.block.Block;

public class ItemBlockReactionGenerator extends ItemBlockNC {

	public ItemBlockReactionGenerator(Block block) {
		super(block,new String[] {params("nc.tooltip.params.uses_basic_nuclear_fuel_and_universal_reactant_to_generate_s_rft", TileReactionGenerator.power())});
	}
}