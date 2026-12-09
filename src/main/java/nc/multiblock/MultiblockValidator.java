package nc.multiblock;

import nc.NuclearCraft;
import net.minecraft.block.Block;

/**
 * Общее ядро проверки мультиблоков.
 *
 * Раньше каждый мультиблок (реактор, его паровая версия, будущие турбина и
 * теплообменник) обходил куб своим кодом: искал контроллеры, проверял
 * оболочку, искал вторые контроллеры и ошибки внутри. Всё это было копией
 * одного и того же алгоритма, и любая правка требовала синхронного
 * изменения в нескольких местах.
 *
 * Здесь алгоритм один. Мультиблок сообщает только то, чем он отличается:
 * блок оболочки, набор блоков-контроллеров и функцию «что стоит в локальных
 * координатах». Поворот контроллера учитывается в {@link IMultiblockHost#blockAt},
 * поэтому ядро работает в координатах самого мультиблока.
 */
public final class MultiblockValidator {
	
	private MultiblockValidator() {}
	
	/** Сторона оболочки стоит на месте. */
	private static boolean casing(IMultiblockHost host, int x, int y, int z) {
		Block block = host.blockAt(x, y, z);
		if (block == null) return false;
		Block[] casings = host.multiblockCasings();
		if (casings != null && casings.length > 0) {
			for (int i = 0; i < casings.length; i++) {
				if (block == casings[i]) return true;
			}
			return false;
		}
		return block == host.multiblockCasing();
	}
	
	/** В координатах стоит один из блоков-контроллеров. */
	private static boolean controller(IMultiblockHost host, int x, int y, int z) {
		Block block = host.blockAt(x, y, z);
		if (block == null) return false;
		Block[] controllers = host.multiblockControllers();
		for (int i = 0; i < controllers.length; i++) {
			if (block == controllers[i]) return true;
		}
		return false;
	}
	
	/**
	 * Найти мультиблок, начало которого — контроллер в (0, 0, 0).
	 * Максимальный размер берётся из конфига, как и раньше.
	 */
	public static MultiblockResult validate(IMultiblockHost host) {
		final int limit = NuclearCraft.fissionMaxLength + 2;
		
		// Ищем дальнюю стенку по Z: до неё корпус тянется от контроллера.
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
		if (!found) return MultiblockResult.broken(MultiblockResult.CASING_INCOMPLETE);
		
		// Нижняя граница по Y.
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
		if (!found) return MultiblockResult.broken(MultiblockResult.CASING_INCOMPLETE);
		
		// Дальняя граница по Z уже с учётом найденного низа.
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
		if (!found) return MultiblockResult.broken(MultiblockResult.CASING_INCOMPLETE);
		
		// Граница по X.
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
		if (!found) return MultiblockResult.broken(MultiblockResult.CASING_INCOMPLETE);
		
		// Верхняя граница по Y.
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
		if (!found) return MultiblockResult.broken(MultiblockResult.CASING_INCOMPLETE);
		
		if (x0Invalid(x1) || (y0 > 0 || y1 < 0) || (z0 > 0 || z1 < 0) || x1 < 1 || y1 - y0 < 1 || z1 - z0 < 1) {
			return MultiblockResult.broken(MultiblockResult.INVALID_STRUCTURE);
		}
		
		// Второй контроллер внутри куба — ошибка сборки.
		for (int z = z0; z <= z1; z++) {
			for (int x = 0; x <= x1; x++) {
				for (int y = y0; y <= y1; y++) {
					if (controller(host, x, y, z) && !(x == 0 && y == 0 && z == 0)) {
						return MultiblockResult.broken(MultiblockResult.MULTIPLE_CONTROLLERS);
					}
				}
			}
		}
		
		// Корпус по всем шести стенкам.
		for (int z = z0 + 1; z <= z1 - 1; z++) {
			for (int x = 1; x <= x1 - 1; x++) {
				if (!casing(host, x, y0, z)) return MultiblockResult.broken(MultiblockResult.CASING_INCOMPLETE);
				if (!casing(host, x, y1, z)) return MultiblockResult.broken(MultiblockResult.CASING_INCOMPLETE);
			}
		}
		for (int y = y0 + 1; y <= y1 - 1; y++) {
			for (int x = 1; x <= x1 - 1; x++) {
				if (!casing(host, x, y, z0)) return MultiblockResult.broken(MultiblockResult.CASING_INCOMPLETE);
				if (!casing(host, x, y, z1)) return MultiblockResult.broken(MultiblockResult.CASING_INCOMPLETE);
			}
			for (int z = z0 + 1; z <= z1 - 1; z++) {
				if (!casing(host, 0, y, z)) return MultiblockResult.broken(MultiblockResult.CASING_INCOMPLETE);
				if (!casing(host, x1, y, z)) return MultiblockResult.broken(MultiblockResult.CASING_INCOMPLETE);
			}
		}
		
		// Контроллер внутри полости — тоже ошибка.
		for (int z = z0 + 1; z <= z1 - 1; z++) {
			for (int x = 1; x <= x1 - 1; x++) {
				for (int y = y0 + 1; y <= y1 - 1; y++) {
					if (controller(host, x, y, z)) return MultiblockResult.broken(MultiblockResult.CASING_IN_INTERIOR);
				}
			}
		}
		
		return MultiblockResult.complete(0, y0, z0, x1, y1, z1);
	}
	
	/** Нижняя граница по X всегда 0: контроллер стоит на ней. */
	private static boolean x0Invalid(int x1) {
		return x1 < 0;
	}
}
