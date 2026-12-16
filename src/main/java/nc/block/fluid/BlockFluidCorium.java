package nc.block.fluid;

import java.util.Random;

import nc.block.NCBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;

/**
 * Corium is a hot, radioactive melt. Source blocks can cool into a permanent
 * solidified-corium deposit; flowing corium remains fluid and continues to
 * spread as usual. Adjacent water turns source corium into solidified corium
 * and flowing corium into stone.
 */
public class BlockFluidCorium extends BlockFluidFission {

	public BlockFluidCorium(Fluid fluid, Material material, String stillTexture, String flowingTexture) {
		super(fluid, material, stillTexture, flowingTexture);
		setTickRandomly(true);
	}

	@Override
	public void onBlockAdded(World world, int x, int y, int z) {
		mixWithAdjacentWater(world, x, y, z);
		if (world.getBlock(x, y, z) == this) super.onBlockAdded(world, x, y, z);
	}

	@Override
	public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
		mixWithAdjacentWater(world, x, y, z);
		if (world.getBlock(x, y, z) == this) super.onNeighborBlockChange(world, x, y, z, neighbor);
	}

	/** Source contact becomes solidified corium; flowing contact becomes stone. */
	private void mixWithAdjacentWater(World world, int x, int y, int z) {
		if (world.isRemote || world.getBlock(x, y, z) != this) return;
		for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
			if (side == ForgeDirection.DOWN) continue;
			int nx = x + side.offsetX;
			int ny = y + side.offsetY;
			int nz = z + side.offsetZ;
			if (world.getBlock(nx, ny, nz).getMaterial() != Material.water) continue;

			Block mixed = world.getBlockMetadata(x, y, z) == 0
				? NCBlocks.solidifiedCorium : Blocks.stone;
			if (mixed != null) world.setBlock(x, y, z, mixed, 0, 3);
			return;
		}
	}

	@Override
	public void updateTick(World world, int x, int y, int z, Random random) {
		super.updateTick(world, x, y, z, random);
		if (world.isRemote || world.getBlock(x, y, z) != this) return;

		if (world.getBlockMetadata(x, y, z) != 0 || NCBlocks.solidifiedCorium == null) {
			return;
		}

		int adjacentSources = 0;
		for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
			int nx = x + side.offsetX;
			int ny = y + side.offsetY;
			int nz = z + side.offsetZ;
			if (world.getBlock(nx, ny, nz) == this && world.getBlockMetadata(nx, ny, nz) == 0) {
				adjacentSources++;
				if (adjacentSources > 3) return;
			}
		}

		// Dense pools cool more slowly, while isolated source blocks can crust
		// over quickly. This mirrors the upstream solidification rule.
		if (random.nextInt(2 + 4 * adjacentSources) == 0) {
			world.setBlock(x, y, z, NCBlocks.solidifiedCorium, 0, 3);
		}
	}

	@Override
	public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
		if (!world.isRemote) {
			entity.attackEntityFrom(DamageSource.lava, 4.0F);
			entity.setFire(5);
		}
		super.onEntityCollidedWithBlock(world, x, y, z, entity);
	}
}
