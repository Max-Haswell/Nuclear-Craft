package nc.itemblock;

import net.minecraft.block.Block;

/**
 * Предмет-блок обеднённого топлива.
 *
 * В 2.19d у каждого блока своё имя, а здесь один класс на восемь блоков:
 * подсказка поясняет, что блок получают прессованием осколков изотопов.
 */
public class ItemBlockDepletedFuel extends ItemBlockNC {

	public ItemBlockDepletedFuel(Block block) {
		super(block, "nc.tooltip.depleted_fuel_block");
	}
}
