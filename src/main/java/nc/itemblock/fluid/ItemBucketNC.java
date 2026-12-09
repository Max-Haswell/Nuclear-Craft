package nc.itemblock.fluid;

import net.minecraft.block.Block;
import net.minecraft.item.ItemBucket;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Ведро жидкости NuclearCraft.
 *
 * Иконку в 1.7.10 ведро берёт у своего блока, поэтому отдельного рендера
 * здесь нет: {@link ItemBucket} сам спрашивает {@code block.getIcon(0, 0)}.
 * Класс нужен, чтобы у каждого ведра был свой предмет с одним стаком.
 */
public class ItemBucketNC extends ItemBucket {

	private final Block fluidBlock;

	public ItemBucketNC(Block block) {
		super(block);
		this.fluidBlock = block;
		setMaxStackSize(1);
	}

	@SideOnly(Side.CLIENT)
	@Override
	public net.minecraft.util.IIcon getIconFromDamage(int meta) {
		return fluidBlock.getIcon(0, 0);
	}
}
