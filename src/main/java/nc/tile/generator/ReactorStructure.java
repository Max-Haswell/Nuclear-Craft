package nc.tile.generator;

import nc.multiblock.MultiblockHostAdapter;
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
		MultiblockHostAdapter adapter = new MultiblockHostAdapter(host.world(), host.xCoord(), host.yCoord(), host.zCoord(),
			host.meta(), host.casing(), host.controllerBlocks());
		boolean complete = adapter.validate();
		if (complete) {
			host.setBounds(adapter.x0(), adapter.y0(), adapter.z0(), adapter.x1(), adapter.y1(), adapter.z1());
		} else {
			host.setProblem(adapter.problem());
		}
		host.setComplete(complete ? 1 : 0);
		return complete;
	}
}
