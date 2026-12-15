package nc.itemblock.machine;

import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

/**
 * Предмет-блок для простых механизмов 2.19d: буфер, мусорка, интерфейс
 * машины и активный охладитель.
 *
 * Как и у остальных предметов-блоков мода, подсказка — ключ локализации, а сам
 * класс вложенный, потому что {@code GameRegistry.registerBlock} принимает
 * класс предмета, а не готовый экземпляр.
 */
public class ItemBlockSimpleMachine extends ItemBlockNC {

	public ItemBlockSimpleMachine(Block block, String key) {
		super(block, key);
	}

	/** Буфер: хранит и раздаёт предметы, жидкость и RF. */
	public static class Buffer extends ItemBlockSimpleMachine {
		public Buffer(Block block) {
			super(block, "nc.tooltip.buffer");
		}
	}

	/** Универсальная мусорка. */
	public static class Bin extends ItemBlockSimpleMachine {
		public Bin(Block block) {
			super(block, "nc.tooltip.bin");
		}
	}

	/** Интерфейс машины для автоматизации. */
	public static class MachineInterface extends ItemBlockSimpleMachine {
		public MachineInterface(Block block) {
			super(block, "nc.tooltip.machine_interface");
		}
	}

	/** Активный жидкостный охладитель. */
	public static class ActiveCooler extends ItemBlockSimpleMachine {
		public ActiveCooler(Block block) {
			super(block, "nc.tooltip.active_cooler");
		}
	}

	/** Pebble Fission gas cooler and hot-gas generator. */
	public static class PebbleFissionCooler extends ItemBlockSimpleMachine {
		public PebbleFissionCooler(Block block) {
			super(block, "nc.tooltip.pebble_fission_cooler");
			setHasSubtypes(true);
		}

		@Override
		public int getMetadata(int damage) {
			return damage & 15;
		}

		@Override
		public String getUnlocalizedName(net.minecraft.item.ItemStack stack) {
			return super.getUnlocalizedName(stack) + "." + (stack.getItemDamage() & 15);
		}
	}
}
