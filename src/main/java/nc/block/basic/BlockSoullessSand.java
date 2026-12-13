package nc.block.basic;

import nc.NuclearCraft;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;

/** Sand-like material block produced by the 2.19d Extractor. */
public class BlockSoullessSand extends Block {

	public BlockSoullessSand() {
		super(Material.sand);
		setBlockName("soullessSandBlock");
		setBlockTextureName("nc:soullessSand");
		setCreativeTab(NuclearCraft.tabNC);
		setHardness(0.5F);
		setResistance(2.5F);
		setStepSound(soundTypeSand);
		setHarvestLevel("shovel", 0);
	}
}
