package nc.itemblock.turbine;

import static nc.util.InfoNC.text;

import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

/** Контроллер турбины: подсказка про вал из лопаток. */
public class ItemBlockTurbine extends ItemBlockNC {
	
	public ItemBlockTurbine(Block block) {
		super(block, new String[] {
			text("nc.tooltip.turbine_controller"),
			text("nc.tooltip.turbine_blades")
		});
	}
}
