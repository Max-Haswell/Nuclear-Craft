package nc.itemblock.generator;

import static nc.util.InfoNC.text;

import nc.util.InfoNC;
import nc.itemblock.ItemBlockNC;
import nc.tile.generator.TileReactionGenerator;
import net.minecraft.block.Block;

public class ItemBlockReactionGenerator extends ItemBlockNC {

	public ItemBlockReactionGenerator(Block block) {
		super(block,new String[] {text("nc.tooltip.uses_basic_nuclear_fuel_and_universal_reactant"), text("nc.tooltip.to_generate_") + (TileReactionGenerator.power) + text("nc.tooltip._rft")});
	}
}