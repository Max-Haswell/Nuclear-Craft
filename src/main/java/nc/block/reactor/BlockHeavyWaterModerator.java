package nc.block.reactor;

import nc.NuclearCraft;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;

/** Solid moderator made by infusing a steel frame with heavy water. */
public class BlockHeavyWaterModerator extends Block {

	public BlockHeavyWaterModerator() {
		super(Material.iron);
		setBlockName("heavyWaterModerator");
		setBlockTextureName("nc:reactor/heavyWaterModerator");
		setCreativeTab(NuclearCraft.tabNC);
		setHardness(3.0F);
		setResistance(10.0F);
		setStepSound(Block.soundTypeMetal);
		setHarvestLevel("pickaxe", 1);
	}
}
