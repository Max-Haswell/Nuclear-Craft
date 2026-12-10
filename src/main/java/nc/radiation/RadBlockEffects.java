package nc.radiation;

import java.util.Random;

import nc.block.NCBlocks;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

/**
 * Радиационные мутации блоков — перенос {@code nc.radiation.RadBlockEffects}
 * из 2.19d.
 *
 * В апстриме это таблица «что во что превращается» с весом: земля и трава
 * становятся сухой землёй, листва и лоза пропадают, саженцы и посевы
 * гибнут. Мутация срабатывает не на каждом блоке, а с шансом, иначе один
 * проход облучения стирал бы лес целиком.
 *
 * Таблица живёт здесь, а не в рецептах: в 1.7.10 у блоков нет своих
 * рецептов-обработчиков, и «рецепт» такого превращения — просто строка.
 */
public final class RadBlockEffects {

	private RadBlockEffects() {
	}

	/**
	 * Попытка мутировать блок. Возвращает true, если блок изменился.
	 *
	 * @param world мир
	 * @param x     координаты блока
	 * @param rand  генератор случайных чисел
	 */
	public static boolean tryMutate(World world, int x, int y, int z, Random rand) {
		Block block = world.getBlock(x, y, z);
		if (block == null || block == Blocks.air) return false;

		// Листва и лоза: 1 шанс из 8 — иначе облучённый лес облетает сразу.
		if (block == Blocks.leaves || block == Blocks.leaves2 || block == Blocks.vine) {
			if (rand.nextInt(8) == 0) {
				world.setBlockToAir(x, y, z);
				return true;
			}
			return false;
		}

		// Саженцы и посевы гибнут чаще: 1 из 4.
		if (block == Blocks.sapling || block == Blocks.wheat || block == Blocks.potatoes
			|| block == Blocks.carrots) {
			if (rand.nextInt(4) == 0) {
				world.setBlockToAir(x, y, z);
				return true;
			}
			return false;
		}

		// Земля и трава превращаются в сухую землю — 1 из 10.
		if (block == Blocks.grass || block == Blocks.dirt) {
			if (rand.nextInt(10) == 0) {
				world.setBlock(x, y, z, NCBlocks.dryEarth, 0, 2);
				return true;
			}
		}
		return false;
	}
}
