package nc.itemblock.nuke;

import static nc.util.InfoNC.params;

import nc.NuclearCraft;
import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

public class ItemBlockEMP extends ItemBlockNC {

	public ItemBlockEMP(Block block) {
		super(block,new String[] {params("nc.tooltip.params.a_devastating_weapon_which_removes_all_rf_from_every_block_in_a_s_block_radius", (int) (0.5D*NuclearCraft.explosionRadius))});
	}
}