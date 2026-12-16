package nc.block.basic;

import nc.NuclearCraft;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;

/** Sandstone compacted from soulless sand. */
public class BlockSoullessSandstone extends Block {

	public BlockSoullessSandstone() {
		super(Material.rock);
		setBlockName("soullessSandstoneBlock");
		setBlockTextureName("nc:soullessSandstone");
		setCreativeTab(NuclearCraft.tabNC);
		setHardness(0.8F);
		setResistance(4.0F);
		setStepSound(soundTypeStone);
		setHarvestLevel("pickaxe", 0);
	}
}
