package nc.block.fluid;

import java.util.Random;

import nc.block.NCBlocks;
import net.minecraft.block.material.Material;
import net.minecraft.world.World;
import net.minecraftforge.fluids.Fluid;

/** Shared fission-fluid behavior: flowing fluid falling into water leaves wasteland earth. */
public class BlockFluidFission extends BlockFluidGeneric {

	public BlockFluidFission(Fluid fluid, Material material, String stillTexture, String flowingTexture) {
		super(fluid, material, stillTexture, flowingTexture);
	}

	@Override
	public void updateTick(World world, int x, int y, int z, Random random) {
		super.updateTick(world, x, y, z, random);
		if (world.isRemote || world.getBlock(x, y, z) != this
				|| world.getBlockMetadata(x, y, z) == 0
				|| world.getBlock(x, y - 1, z).getMaterial() != Material.water
				|| NCBlocks.wastelandEarth == null) {
			return;
		}

		world.setBlock(x, y - 1, z, NCBlocks.wastelandEarth, 0, 3);
	}
}
