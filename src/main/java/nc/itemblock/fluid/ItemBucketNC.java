package nc.itemblock.fluid;

import net.minecraft.block.Block;
import net.minecraft.item.ItemBucket;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Ведро жидкости NuclearCraft.
 *
 * В 1.7.10 у ведра нет своего рендера иконки: она берётся у блока жидкости,
 * поэтому класс почти пустой — вся работа в {@link nc.block.fluid.BlockFluidGeneric}.
 * Отдельный класс нужен, чтобы у ведра был свой предмет с одним стаком.
 */
public class ItemBucketNC extends ItemBucket {

	public ItemBucketNC(Block block) {
		super(block);
		setMaxStackSize(1);
	}

	@SideOnly(Side.CLIENT)
	@Override
	public net.minecraft.util.IIcon getIconFromDamage(int meta) {
		return block.getIcon(0, 0);
	}
}
