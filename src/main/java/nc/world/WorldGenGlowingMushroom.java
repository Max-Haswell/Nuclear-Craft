package nc.world;

import java.util.Random;

import nc.block.NCBlocks;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;

/** Generates a small, self-contained giant mushroom made from glowing blocks. */
public class WorldGenGlowingMushroom extends WorldGenerator {

	private final Block mushroomBlock;

	public WorldGenGlowingMushroom() {
		this(NCBlocks.glowingMushroomBlock);
	}

	public WorldGenGlowingMushroom(Block mushroomBlock) {
		this.mushroomBlock = mushroomBlock;
	}

	@Override
	public boolean generate(World world, Random random, int x, int y, int z) {
		if (world.isRemote || mushroomBlock == null || y < 2 || y > 248) return false;
		Block soil = world.getBlock(x, y - 1, z);
		if (soil == Blocks.air || !soil.isOpaqueCube()) return false;

		int stemHeight = 3 + random.nextInt(3);
		int capY = y + stemHeight;
		for (int dy = 0; dy <= stemHeight + 1; dy++) {
			int radius = dy == stemHeight + 1 ? 2 : (dy >= stemHeight - 1 ? 2 : 0);
			for (int dx = -radius; dx <= radius; dx++) {
				for (int dz = -radius; dz <= radius; dz++) {
					int px = x + dx;
					int py = y + dy;
					int pz = z + dz;
					Block existing = world.getBlock(px, py, pz);
					if (existing != Blocks.air && existing != Blocks.leaves && existing != Blocks.leaves2
							&& existing != NCBlocks.glowingMushroom) {
						return false;
					}
				}
			}
		}

		for (int dy = 0; dy < stemHeight; dy++) {
			world.setBlock(x, y + dy, z, mushroomBlock, 1, 2);
		}
		for (int dx = -2; dx <= 2; dx++) {
			for (int dz = -2; dz <= 2; dz++) {
				// Leave the four corners open for the rounded silhouette.
				if (Math.abs(dx) == 2 && Math.abs(dz) == 2) continue;
				world.setBlock(x + dx, capY, z + dz, mushroomBlock, 0, 2);
			}
		}
		return true;
	}
}
