package nc.itemblock.nuke;

import static nc.util.InfoNC.text;

import nc.util.InfoNC;
import nc.NuclearCraft;
import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

public class ItemBlockEMP extends ItemBlockNC {

	public ItemBlockEMP(Block block) {
		super(block,new String[] {text("nc.tooltip.a_devastating_weapon_which_removes_all_rf_from"), text("nc.tooltip.every_block_in_a_") + (int) (0.5D*NuclearCraft.explosionRadius) + text("nc.tooltip._block_radius")});
	}
}