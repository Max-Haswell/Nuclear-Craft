package nc.itemblock.multiblock;

import static nc.util.InfoNC.text;

import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

/** Контроллер теплообменника: подсказки про корпус и пар. */
public class ItemBlockHeatExchanger extends ItemBlockNC {
	
	public ItemBlockHeatExchanger(Block block) {
		super(block, new String[] {
			text("nc.tooltip.heat_exchanger_controller"),
			text("nc.tooltip.heat_exchanger_steam")
		});
	}
}
