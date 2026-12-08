package nc.tile.generator;

import nc.multiblock.IMultiblockHost;
import nc.multiblock.MultiblockResult;
import nc.multiblock.MultiblockValidator;
import net.minecraft.block.Block;
import net.minecraft.world.World;

/**
 * Общая проверка структуры мультиблока реактора.
 *
 * Обычный и паровой реакторы отличались только тем, что производили, а обход
 * куба, проверка оболочки, контроллеров и внутренностей у них были
 * продублированы построчно. Теперь сам алгоритм живёт в
 * {@link MultiblockValidator}, а реактор сообщает только свои блоки через
 * {@link Host}.
 */
public final class ReactorStructure {
	
	private ReactorStructure() {}
	
	/** Реактор, чью структуру проверяют. */
	public interface Host {
		World world();
		
		/** Метаданные блока-контроллера (задают ориентацию мультиблока). */
		int meta();
		
		int xCoord();
		
		int yCoord();
		
		int zCoord();
		
		/** Блок оболочки — корпус реактора. */
		Block casing();
		
		/** Простой и паровой реакторы, выключенный и включённый. */
		Block[] controllerBlocks();
		
		/** Запомнить найденные границы мультиблока. */
		void setBounds(int x0, int y0, int z0, int x1, int y1, int z1);
		
		/** Сообщить об ошибке сборки (ключ локализации). */
		void setProblem(String problemKey);
		
		/** Поставить признак «структура собрана». */
		void setComplete(int complete);
		
		/** Текущий признак сборки. */
		int complete();
	}
	
	/**
	 * Проверка структуры. Сам обход и все правила живут в
	 * {@link nc.multiblock.MultiblockValidator}: реакторы отличаются только
	 * блоками оболочки и контроллеров, а алгоритм у них общий.
	 */
	public static boolean checkStructure(final Host host) {
		IMultiblockHost adapter = new IMultiblockHost() {
			public World multiblockWorld() { return host.world(); }
			
			public Block blockAt(int x, int y, int z) { return blockAtLocal(host, x, y, z); }
			
			public Block multiblockCasing() { return host.casing(); }
			
			public Block[] multiblockControllers() { return host.controllerBlocks(); }
			
			public void setMultiblockBounds(int x0, int y0, int z0, int x1, int y1, int z1) {
				host.setBounds(x0, y0, z0, x1, y1, z1);
			}
			
			public void setMultiblockProblem(String problemKey) { host.setProblem(problemKey); }
			
			public void setMultiblockComplete(int complete) { host.setComplete(complete); }
		};
		MultiblockResult result = MultiblockValidator.validate(adapter);
		result.applyTo(adapter);
		return result.isComplete();
	}
	
	/**
	 * Блок в локальных координатах мультиблока с учётом поворота контроллера.
	 * Здесь и только здесь ядро «узнаёт» про метаданные контроллера.
	 */
	private static Block blockAtLocal(Host host, int x, int y, int z) {
		World world = host.world();
		int xc = host.xCoord();
		int yc = host.yCoord() + y;
		int zc = host.zCoord();
		int meta = host.meta();
		if (meta == 4) return world.getBlock(xc + x, yc, zc + z);
		else if (meta == 2) return world.getBlock(xc - z, yc, zc + x);
		else if (meta == 5) return world.getBlock(xc - x, yc, zc - z);
		else if (meta == 3) return world.getBlock(xc + z, yc, zc - x);
		else return null;
	}
}
