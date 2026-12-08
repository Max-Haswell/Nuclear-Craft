package nc.itemblock.generator;

import static nc.util.InfoNC.text;

import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

public class ItemBlockDecayGenerator extends ItemBlockNC {
	
	public ItemBlockDecayGenerator(Block block) {
		super(block, new String[] {
			text("nc.tooltip.uses_decaying_fuel_blocks_to_generate_rf")
		});
	}
}
