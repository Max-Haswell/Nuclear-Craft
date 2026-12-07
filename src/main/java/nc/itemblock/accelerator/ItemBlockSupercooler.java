package nc.itemblock.accelerator;

import static nc.util.InfoNC.text;

import nc.util.InfoNC;
import nc.NuclearCraft;
import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

public class ItemBlockSupercooler extends ItemBlockNC {

	public ItemBlockSupercooler(Block block) {
		super(block,new String[] {text("nc.tooltip.used_in_the_construction_of_particle_accelerators_to"), text("nc.tooltip.cool_the_superconducting_electromagnets_requires"), NuclearCraft.electromagnetHe + text("nc.tooltip._mb_of_liquid_helium_per_second_to_run_continuously")});
	}
}
