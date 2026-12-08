package nc.itemblock.machine;

import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

/** Предмет-блок репроцессора отработавшего топлива. */
public class ItemBlockFuelReprocessor extends ItemBlockNC {

	public ItemBlockFuelReprocessor(Block block) {
		super(block, "nc.tooltip.fuel_reprocessor");
	}
}
