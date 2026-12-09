package nc.itemblock.multiblock;

import static nc.util.InfoNC.text;

import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

/** Элемент корпуса теплообменника: одна подсказка про назначение. */
public class ItemBlockHeatExchangerPart extends ItemBlockNC {

	public ItemBlockHeatExchangerPart(Block block) {
		super(block, new String[] {text("nc.tooltip.heat_exchanger_part")});
	}
}
