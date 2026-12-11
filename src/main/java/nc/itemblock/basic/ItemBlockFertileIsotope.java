package nc.itemblock.basic;

import nc.itemblock.ItemBlockMeta;
import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;

/** Metadata-specific names for the seven fertile isotope block variants. */
public class ItemBlockFertileIsotope extends ItemBlockMeta {

	private static final String[] NAMES = {
		"blockUranium238", "blockNeptunium237", "blockPlutonium242", "blockAmericium243",
		"blockCurium246", "blockBerkelium247", "blockCalifornium252"
	};

	public ItemBlockFertileIsotope(Block block) {
		super(block);
		setHasSubtypes(true);
	}

	@Override
	public String getUnlocalizedName(ItemStack stack) {
		int metadata = stack == null ? 0 : stack.getItemDamage();
		return NAMES[Math.max(0, Math.min(NAMES.length - 1, metadata))];
	}
}
