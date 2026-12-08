package nc.itemblock.generator;

import static nc.util.InfoNC.text;

import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

/**
 * Предмет-блок для пассивных генераторов (гелий, вода, булыжник, азот).
 *
 * {@code GameRegistry.registerBlock} принимает класс предмета, а не готовый
 * экземпляр, поэтому каждый набор подсказок — отдельный небольшой класс.
 */
public class ItemBlockPassiveGenerator extends ItemBlockNC {

	public ItemBlockPassiveGenerator(Block block) {
		this(block, "nc.tooltip.helium_collector");
	}

	protected ItemBlockPassiveGenerator(Block block, String tooltipKey) {
		super(block, text(tooltipKey));
	}

	/** Сборщик гелия (все три плотности). */
	public static class Helium extends ItemBlockPassiveGenerator {
		public Helium(Block block) {
			super(block, "nc.tooltip.helium_collector");
		}
	}

	/** Источник воды (все три плотности). */
	public static class Water extends ItemBlockPassiveGenerator {
		public Water(Block block) {
			super(block, "nc.tooltip.water_source");
		}
	}

	/** Генератор булыжника (все три плотности). */
	public static class Cobblestone extends ItemBlockPassiveGenerator {
		public Cobblestone(Block block) {
			super(block, "nc.tooltip.cobblestone_generator");
		}
	}

	/** Сборщик азота (все три плотности). */
	public static class Nitrogen extends ItemBlockPassiveGenerator {
		public Nitrogen(Block block) {
			super(block, "nc.tooltip.nitrogen_collector");
		}
	}
}
