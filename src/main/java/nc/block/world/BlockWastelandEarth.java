package nc.block.world;

import nc.NuclearCraft;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.common.IPlantable;

/** The barren surface block used by naturally generated Nuclear Wasteland terrain. */
public class BlockWastelandEarth extends Block {

	public BlockWastelandEarth() {
		super(Material.rock);
		setBlockName("wastelandEarth");
		setBlockTextureName("nc:environment/wastelandEarth");
		setCreativeTab(NuclearCraft.tabNC);
		setHardness(1.0F);
		setResistance(3.0F);
		setStepSound(Block.soundTypeGravel);
		setHarvestLevel("shovel", 0);
	}

	@Override
	public boolean canSustainPlant(IBlockAccess world, int x, int y, int z, ForgeDirection direction, IPlantable plant) {
		return false;
	}
}
