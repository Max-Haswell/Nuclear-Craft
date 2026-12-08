package nc.multiblock;

import net.minecraft.block.Block;
import net.minecraft.world.World;

/**
 * Мультиблок, который умеет рассказать ядру о своей структуре.
 *
 * Проверка корпуса у реактора, турбины и теплообменника отличается только
 * набором блоков оболочки и контроллеров, а сам обход куба везде один и тот
 * же. Поэтому блок-контроллер реализует этот интерфейс, а всю работу делает
 * {@link MultiblockValidator}.
 *
 * Координаты в методах {@link #blockAt(int, int, int)} — уже повёрнутые по
 * ориентации контроллера, поэтому ядру не нужно знать про метаданные.
 */
public interface IMultiblockHost {
	
	World multiblockWorld();
	
	/** Блок в локальных координатах мультиблока (с учётом поворота). */
	Block blockAt(int x, int y, int z);
	
	/** Блок оболочки: им должен быть выложен весь корпус. */
	Block multiblockCasing();
	
	/** Блоки-контроллеры: их не может быть больше одного на мультиблок. */
	Block[] multiblockControllers();
	
	/** Запомнить найденные границы — контроллер использует их в работе. */
	void setMultiblockBounds(int x0, int y0, int z0, int x1, int y1, int z1);
	
	/** Сообщить об ошибке сборки (ключ локализации для GUI). */
	void setMultiblockProblem(String problemKey);
	
	/** Поставить признак «структура собрана» (1) или «не собрана» (0). */
	void setMultiblockComplete(int complete);
}
