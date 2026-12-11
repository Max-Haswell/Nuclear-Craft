package nc.world;

import java.util.Random;

import nc.block.NCBlocks;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;

/**
 * Грибы в пустоши — перенос {@code nc.worldgen.decoration.MushroomGenerator}.
 *
 * В апстриме грибы растут в «сырых» углах пустоши: под землёй и в тени
 * воронок. Здесь они ставятся только под землёй (на камне, при воздухе
 * сверху), так что на поверхности равнина остаётся голой — это подземные
 * находки, а не украшение.
 */
public class MushroomGenerator extends WorldGenerator {

	private final int attempts;

	public MushroomGenerator(int attempts) {
		this.attempts = attempts;
	}

	public boolean generate(World world, Random random, int x, int y, int z) {
		boolean placed = false;
		for (int i = 0; i < attempts; i++) {
			int px = x + random.nextInt(8) - random.nextInt(8);
			int py = y - random.nextInt(16);
			int pz = z + random.nextInt(8) - random.nextInt(8);
			if (py < 5 || py > 60) continue;
			if (!world.isAirBlock(px, py, pz)) continue;
			Block below = world.getBlock(px, py - 1, pz);
			if (below != Blocks.stone && below != Blocks.gravel) continue;
			// Wasteland mushrooms are the glowing NuclearCraft variant. Keep a
			// vanilla fallback for generator previews made before registry setup.
			Block mushroom = NCBlocks.glowingMushroom != null ? NCBlocks.glowingMushroom
				: (random.nextInt(4) == 0 ? Blocks.brown_mushroom : Blocks.red_mushroom);
			world.setBlock(px, py, pz, mushroom, 0, 2);
			if (mushroom == NCBlocks.glowingMushroom && random.nextInt(32) == 0) {
				new WorldGenGlowingMushroom().generate(world, random, px, py, pz);
			}
			placed = true;
		}
		return placed;
	}
}
