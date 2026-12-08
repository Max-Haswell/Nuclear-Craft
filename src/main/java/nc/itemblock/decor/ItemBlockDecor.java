package nc.itemblock.decor;

import static nc.util.InfoNC.text;

import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

/** Предметы-блоки декоративных блоков 2.19d. */
public class ItemBlockDecor extends ItemBlockNC {

	protected ItemBlockDecor(Block block, String tooltipKey) {
		super(block, text(tooltipKey));
	}

	/** Тритиевая лампа. */
	public static class TritiumLamp extends ItemBlockDecor {
		public TritiumLamp(Block block) {
			super(block, "nc.tooltip.tritium_lamp");
		}
	}

	/** Светящийся гриб. */
	public static class GlowingMushroom extends ItemBlockDecor {
		public GlowingMushroom(Block block) {
			super(block, "nc.tooltip.glowing_mushroom");
		}
	}

	/** Сухая земля. */
	public static class DryEarth extends ItemBlockDecor {
		public DryEarth(Block block) {
			super(block, "nc.tooltip.dry_earth");
		}
	}
}
