package nc.itemblock.generator;

import static nc.util.InfoNC.text;

import nc.util.InfoNC;
import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

public class ItemBlockFissionReactorSteam extends ItemBlockNC {

	public ItemBlockFissionReactorSteam(Block block) {
		super(block,new String[] {text("nc.tooltip.uses_fissile_fuels_to_generate_steam_check_the"), text("nc.tooltip.individual_fuel_cells_info_for_more_detail"), text("nc.tooltip.requires_a_fission_multiblock_structure_to_function")});
	}
}