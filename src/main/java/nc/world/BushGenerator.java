package nc.world;

import java.util.Random;

import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;

/**
 * Сухие кусты в пустоши — перенос
 * {@code nc.worldgen.decoration.BushGenerator} из 2.19d.
 *
 * В апстриме кусты расставляются по поверхности пустоши, чтобы выжженная
 * равнина не выглядела пустой плитой. Здесь то же самое: несколько сухих
 * кустов на чанк, только на гравии и только там, где сверху воздух.
 */
public class BushGenerator extends WorldGenerator {

	/** Сколько кустов пытаться поставить за чанк. */
	private final int attempts;

	public BushGenerator(int attempts) {
		this.attempts = attempts;
	}

	public boolean generate(World world, Random random, int x, int y, int z) {
		boolean placed = false;
		for (int i = 0; i < attempts; i++) {
			int px = x + random.nextInt(8) - random.nextInt(8);
			int pz = z + random.nextInt(8) - random.nextInt(8);
			int py = world.getHeightValue(px, pz);
			if (!world.isAirBlock(px, py, pz)) continue;
			if (world.getBlock(px, py - 1, pz) != Blocks.gravel
				&& world.getBlock(px, py - 1, pz) != Blocks.sand) continue;
			world.setBlock(px, py, pz, Blocks.deadbush, 0, 2);
			placed = true;
		}
		return placed;
	}
}
