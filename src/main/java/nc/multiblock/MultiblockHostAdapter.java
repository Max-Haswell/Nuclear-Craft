package nc.multiblock;

import net.minecraft.block.Block;
import net.minecraft.world.World;

/**
 * Готовый «переводчик» между контроллером и ядром проверки.
 *
 * Контроллер мультиблока отличается от соседа только координатами, блоком
 * оболочки и списком блоков-контроллеров. Всё остальное — поворот по
 * метаданным, возврат границ, текст ошибки — одинаково у реактора,
 * теплообменника и любого следующего мультиблока.
 *
 * Поэтому контроллер создаёт этот объект, заполняет {@link #result} и
 * читает из него границы. Никакой логики обхода здесь нет: она в
 * {@link MultiblockValidator}.
 */
public final class MultiblockHostAdapter implements IMultiblockHost {
	
	private final World world;
	private final int x, y, z;
	private final int meta;
	private final Block casing;
	private final Block[] casings;
	private final Block[] controllers;
	
	/** Последний итог проверки: границы, ошибка, признак сборки. */
	public MultiblockResult result = MultiblockResult.broken(MultiblockResult.CASING_INCOMPLETE);
	
	public MultiblockHostAdapter(World world, int x, int y, int z, int meta, Block casing, Block[] controllers) {
		this(world, x, y, z, meta, casing, null, controllers);
	}

	public MultiblockHostAdapter(World world, int x, int y, int z, int meta, Block casing, Block[] casings, Block[] controllers) {
		this.casings = casings;
		this.world = world;
		this.x = x;
		this.y = y;
		this.z = z;
		this.meta = meta;
		this.casing = casing;
		this.controllers = controllers;
	}
	
	/** Проверить структуру и сразу применить итог к себе. */
	public boolean validate() {
		result = MultiblockValidator.validate(this);
		return result.isComplete();
	}
	
	public World multiblockWorld() {
		return world;
	}
	
	public Block multiblockCasing() {
		return casing;
	}

	public Block[] multiblockCasings() {
		return casings;
	}
	
	public Block[] multiblockControllers() {
		return controllers;
	}
	
	/**
	 * Блок в локальных координатах мультиблока. Поворот считается по
	 * метаданным контроллера — единственное место, где мультиблок вообще
	 * знает про стороны света.
	 */
	public Block blockAt(int x, int y, int z) {
		int xc = this.x;
		int yc = this.y + y;
		int zc = this.z;
		if (meta == 4) return world.getBlock(xc + x, yc, zc + z);
		else if (meta == 2) return world.getBlock(xc - z, yc, zc + x);
		else if (meta == 5) return world.getBlock(xc - x, yc, zc - z);
		else if (meta == 3) return world.getBlock(xc + z, yc, zc - x);
		else return null;
	}
	
	/** Границы уже лежат в {@link #result}, отдельное хранение не нужно. */
	public void setMultiblockBounds(int x0, int y0, int z0, int x1, int y1, int z1) {}
	
	/** Ошибка тоже приходит вместе с результатом проверки. */
	public void setMultiblockProblem(String problemKey) {}
	
	/** Признак сборки тоже приходит вместе с результатом. */
	public void setMultiblockComplete(int complete) {}
	
	// Удобные геттеры: контроллер читает их после validate().
	public int x0() { return result.x0(); }
	public int y0() { return result.y0(); }
	public int z0() { return result.z0(); }
	public int x1() { return result.x1(); }
	public int y1() { return result.y1(); }
	public int z1() { return result.z1(); }
	public int interiorVolume() { return result.interiorVolume(); }
	public String problem() { return result.problem(); }
	public boolean isComplete() { return result.isComplete(); }
}
