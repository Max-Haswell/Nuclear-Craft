package nc.itemblock.basic;

import nc.itemblock.ItemBlockMeta;
import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;

/** Localized item names for the two rare-earth block variants. */
public class ItemBlockRareEarthBlock extends ItemBlockMeta {

	public ItemBlockRareEarthBlock(Block block) {
		super(block);
	}

	@Override
	public String getUnlocalizedName(ItemStack stack) {
		return stack.getItemDamage() == 1 ? "blockDysprosium" : "blockHolmium";
	}
}
