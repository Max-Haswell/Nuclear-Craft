package nc.itemblock.generator;

import static nc.util.InfoNC.text;

import nc.util.InfoNC;
import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

public class ItemBlockFusionReactor extends ItemBlockNC {

	public ItemBlockFusionReactor(Block block) {
		super(block,new String[] {text("nc.tooltip.an_advanced_rf_generator_that_fuses_hydrogen_deuterium"), text("nc.tooltip.tritium_helium_3_lithium_6_lithium_7_and_boron_11_to"), text("nc.tooltip.generate_a_very_large_amount_of_rf"), text("nc.tooltip.requires_a_ring_of_powered_electromagnets_to_function"), text("nc.tooltip.mekanism_gas_can_be_used_as_a_fuel_if_pumped_in")});
	}
}
