package nc.itemblock.crafting;

import static nc.util.InfoNC.text;

import nc.util.InfoNC;
import nc.NuclearCraft;
import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

public class ItemBlockNuclearWorkspace extends ItemBlockNC {

	public ItemBlockNuclearWorkspace(Block block) {
		super(block,new String[] {text("nc.tooltip.an_advanced_5x5_crafting_table_used"), text("nc.tooltip.to_make_many_things_in_nuclearcraft"), (NuclearCraft.workspace ? text("nc.tooltip.currently_enabled") : text("nc.tooltip.currently_disabled"))});
	}
}
