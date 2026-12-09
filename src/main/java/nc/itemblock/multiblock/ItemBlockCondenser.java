package nc.itemblock.multiblock;

import static nc.util.InfoNC.text;

import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

/** Контроллер конденсатора: подсказки про корпус и конденсационные трубы. */
public class ItemBlockCondenser extends ItemBlockNC {
	public ItemBlockCondenser(Block block) {
		super(block, new String[] {
			text("nc.tooltip.condenser_controller"),
			text("nc.tooltip.condenser_pipes")
		});
	}
}
