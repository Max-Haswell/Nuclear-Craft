package nc.multiblock;

import net.minecraft.block.Block;

/**
 * Универсальный обход корпуса-куба для мультиблоков 2.19d.
 *
 * Реактор, теплообменник, турбина и солевой реактор собираются одинаково:
 * замкнутый корпус из блоков оболочки и один контроллер в углу. Отличается
 * только набор блоков оболочки и то, какие блоки считаются контроллерами.
 *
 * Этот обходчик не знает ни про поворот, ни про конкретные блоки: он
 * спрашивает хост «что стоит в такой-то точке» (см. {@link Host}). Поэтому
 * турбина с корпусом из рамы, стены и стекла проверяется тем же кодом, что и
 * солевой реактор, и добавление пятого мультиблока не требует нового
 * валидатора.
 *
 * Схема поиска прежняя, проверенная на реакторе и теплообменнике:
 *  1. от контроллера идём по Z, пока не найдём дальнюю стенку;
 *  2. так же находим низ, дальний Z, дальность по X и верх;
 *  3. проверяем, что оболочка замкнута по всем шести стенкам;
 *  4. внутри не должно быть второго контроллера.
 */
public final class MultiblockCubeValidator {

	/** Что обходчику нужно от мультиблока. */
	public interface Host {
		/** Блок в локальных координатах мультиблока (с учётом поворота). */
		Block blockAt(int x, int y, int z);
		/** Метаданные блока в локальных координатах. */
		int metaAt(int x, int y, int z);
		/** Блок входит в набор блоков оболочки. */
		boolean isCasing(Block block, int meta);
		/** Блок является контроллером мультиблока. */
		boolean isController(Block block, int meta);
		/** Максимальный размер ребра. */
		int maxLength();
		/** Можно ли собирать корпус с проёмами из «узлов» (по умолчанию нет). */
		default boolean allowOpenShell() { return false; }
		/** Узел мультиблока: блок, который можно ставить в стенку вместо оболочки. */
		default boolean isNode(Block block, int meta) { return false; }
	}

	private MultiblockCubeValidator() {}

	/** Итог обхода: границы плюс ключ проблемы (пустой, если собрано). */
	public static final class Result {
		public final boolean complete;
		public final String problem;
		public final int x0, y0, z0, x1, y1, z1;

		Result(boolean complete, String problem, int x0, int y0, int z0, int x1, int y1, int z1) {
			this.complete = complete;
			this.problem = problem;
			this.x0 = x0; this.y0 = y0; this.z0 = z0;
			this.x1 = x1; this.y1 = y1; this.z1 = z1;
		}

		/** Объём полости — по нему считается производительность. */
		public int interiorVolume() {
			if (!complete) return 0;
			return Math.max(0, x1 - x0 - 1) * Math.max(0, y1 - y0 - 1) * Math.max(0, z1 - z0 - 1);
		}
	}

	private static final String CASING = "nc.multiblock.problem.casing";
	private static final String MULTIPLE = "nc.multiblock.problem.multiple_controllers";
	private static final String IN_INTERIOR = "nc.multiblock.problem.controller_in_interior";
	private static final String INVALID = "nc.multiblock.problem.invalid";

	public static Result validate(Host host) {
		final int limit = host.maxLength();

		// 1. Дальняя стенка по Z.
		int z0 = 0;
		boolean found = false;
		int rz = 0;
		for (int z = 0; z <= limit; z++) {
			boolean nearCasing = casing(host, 0, 1, 0) || casing(host, 0, -1, 0);
			boolean sideCasing = (casing(host, 1, 1, 0) || casing(host, 1, -1, 0)) && casing(host, 1, 0, 0);
			boolean topOnly = casing(host, 1, 1, 0) && !casing(host, 1, -1, 0) && !casing(host, 1, 0, 0);
			boolean bottomOnly = !casing(host, 1, 1, 0) && casing(host, 1, -1, 0) && !casing(host, 1, 0, 0);
			boolean openFront = !casing(host, 0, 1, -z) && !casing(host, 0, -1, -z)
				&& (controller(host, 0, 0, -z + 1) || controller(host, 0, 1, -z + 1) || controller(host, 0, -1, -z + 1));
			boolean framedFront = !casing(host, 0, 0, -z) && !casing(host, 1, 1, -z) && !casing(host, 1, -1, -z)
				&& controller(host, 0, 0, -z + 1) && casing(host, 1, 0, -z)
				&& casing(host, 1, 1, -z + 1) && casing(host, 1, -1, -z + 1);
			if (nearCasing || sideCasing || topOnly || bottomOnly) {
				if (openFront) {
					rz = limit - z;
					z0 = -z;
					found = true;
					break;
				}
			} else if (framedFront) {
				rz = limit - z;
				z0 = -z;
				found = true;
				break;
			}
		}
		if (!found) return new Result(false, CASING, 0, 0, 0, 0, 0, 0);

		// 2. Низ.
		int y0 = 0;
		found = false;
		for (int y = 0; y <= limit; y++) {
			if (!casing(host, 0, -y + 1, z0) && !casing(host, 1, -y, z0) && !casing(host, 0, -y, z0 + 1)
				&& controller(host, 1, -y, z0 + 1) && controller(host, 0, -y + 1, z0 + 1) && controller(host, 1, -y + 1, z0)) {
				y0 = -y;
				found = true;
				break;
			}
		}
		if (!found) return new Result(false, CASING, 0, 0, 0, 0, 0, 0);

		// 3. Дальняя граница по Z с учётом низа.
		int z1 = 0;
		found = false;
		for (int z = 0; z <= rz; z++) {
			if (!casing(host, 0, y0 + 1, z) && !casing(host, 1, y0, z) && !casing(host, 0, y0, z - 1)
				&& controller(host, 1, y0, z - 1) && controller(host, 0, y0 + 1, z - 1) && controller(host, 1, y0 + 1, z)) {
				z1 = z;
				found = true;
				break;
			}
		}
		if (!found) return new Result(false, CASING, 0, 0, 0, 0, 0, 0);

		// 4. Дальность по X.
		int x1 = 0;
		found = false;
		for (int x = 0; x <= limit; x++) {
			if (!casing(host, x, y0 + 1, z0) && !casing(host, x - 1, y0, z0) && !casing(host, x, y0, z0 + 1)
				&& controller(host, x - 1, y0, z0 + 1) && controller(host, x, y0 + 1, z0 + 1) && controller(host, x - 1, y0 + 1, z0)) {
				x1 = x;
				found = true;
				break;
			}
		}
		if (!found) return new Result(false, CASING, 0, 0, 0, 0, 0, 0);

		// 5. Верх.
		int y1 = 0;
		found = false;
		for (int y = 0; y <= limit; y++) {
			if (!casing(host, 0, y0 + y - 1, z0) && !casing(host, 1, y0 + y, z0) && !casing(host, 0, y0 + y, z0 + 1)
				&& controller(host, 1, y0 + y, z0 + 1) && controller(host, 0, y0 + y - 1, z0 + 1) && controller(host, 1, y0 + y - 1, z0)) {
				y1 = y0 + y;
				found = true;
				break;
			}
		}
		if (!found) return new Result(false, CASING, 0, 0, 0, 0, 0, 0);

		if ((y0 > 0 || y1 < 0) || (z0 > 0 || z1 < 0) || x1 < 1 || y1 - y0 < 1 || z1 - z0 < 1) {
			return new Result(false, INVALID, 0, 0, 0, 0, 0, 0);
		}

		// 6. Второй контроллер где-либо внутри габаритов — ошибка.
		for (int z = z0; z <= z1; z++) {
			for (int x = 0; x <= x1; x++) {
				for (int y = y0; y <= y1; y++) {
					if (controller(host, x, y, z) && !(x == 0 && y == 0 && z == 0)) {
						return new Result(false, MULTIPLE, 0, 0, 0, 0, 0, 0);
					}
				}
			}
		}

		// 7. Проверка оболочки. У обычных мультиблоков корпус должен быть
		// плотным; у «сборных» (реактор с графитовыми блоками в стенке)
		// допускаются проёмы — тогда отдельные узлы должны быть закреплены.
		if (host.allowOpenShell()) {
			if (!validateOpenShell(host, x1, y0, y1, z0, z1)) {
				return new Result(false, CASING, 0, 0, 0, 0, 0, 0);
			}
			return new Result(true, "", 0, y0, z0, x1, y1, z1);
		}

		// 8. Оболочка по шести стенкам.
		for (int z = z0 + 1; z <= z1 - 1; z++) {
			for (int x = 1; x <= x1 - 1; x++) {
				if (!casing(host, x, y0, z)) return new Result(false, CASING, 0, 0, 0, 0, 0, 0);
				if (!casing(host, x, y1, z)) return new Result(false, CASING, 0, 0, 0, 0, 0, 0);
			}
		}
		for (int y = y0 + 1; y <= y1 - 1; y++) {
			for (int x = 1; x <= x1 - 1; x++) {
				if (!casing(host, x, y, z0)) return new Result(false, CASING, 0, 0, 0, 0, 0, 0);
				if (!casing(host, x, y, z1)) return new Result(false, CASING, 0, 0, 0, 0, 0, 0);
			}
			for (int z = z0 + 1; z <= z1 - 1; z++) {
				if (!casing(host, 0, y, z)) return new Result(false, CASING, 0, 0, 0, 0, 0, 0);
				if (!casing(host, x1, y, z)) return new Result(false, CASING, 0, 0, 0, 0, 0, 0);
			}
		}

		// 9. Контроллер в полости — тоже ошибка.
		for (int z = z0 + 1; z <= z1 - 1; z++) {
			for (int x = 1; x <= x1 - 1; x++) {
				for (int y = y0 + 1; y <= y1 - 1; y++) {
					if (controller(host, x, y, z)) return new Result(false, IN_INTERIOR, 0, 0, 0, 0, 0, 0);
				}
			}
		}

		return new Result(true, "", 0, y0, z0, x1, y1, z1);
	}

	/**
	 * Оболочка с проёмами: каждая точка стенки — либо блок оболочки, либо
	 * «узел» мультиблока, который держится в сетке. Проёмов без узла быть не
	 * может, иначе корпус не отличить от случайной коробки.
	 */
	private static boolean validateOpenShell(Host host, int x1, int y0, int y1, int z0, int z1) {
		for (int z = z0 + 1; z <= z1 - 1; z++) {
			for (int x = 1; x <= x1 - 1; x++) {
				if (!shellOrNode(host, x, y0, z)) return false;
				if (!shellOrNode(host, x, y1, z)) return false;
			}
		}
		for (int y = y0 + 1; y <= y1 - 1; y++) {
			for (int x = 1; x <= x1 - 1; x++) {
				if (!shellOrNode(host, x, y, z0)) return false;
				if (!shellOrNode(host, x, y, z1)) return false;
			}
			for (int z = z0 + 1; z <= z1 - 1; z++) {
				if (!shellOrNode(host, 0, y, z)) return false;
				if (!shellOrNode(host, x1, y, z)) return false;
			}
		}
		return true;
	}

	private static boolean shellOrNode(Host host, int x, int y, int z) {
		Block block = host.blockAt(x, y, z);
		if (block == null) return false;
		if (host.isCasing(block, host.metaAt(x, y, z))) return true;
		return host.isNode(block, host.metaAt(x, y, z));
	}

	private static boolean casing(Host host, int x, int y, int z) {
		Block block = host.blockAt(x, y, z);
		return block != null && host.isCasing(block, host.metaAt(x, y, z));
	}

	private static boolean controller(Host host, int x, int y, int z) {
		Block block = host.blockAt(x, y, z);
		return block != null && host.isController(block, host.metaAt(x, y, z));
	}
}
