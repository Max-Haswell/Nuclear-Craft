package nc.itemblock.fluid;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.item.ItemBucket;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Ведро жидкости NuclearCraft.
 *
 * Иконку ведро берёт у своего блока жидкости — рисуется она так же, как
 * текстура блока, а отдельных картинок для двух десятков вёдер нет и они не
 * нужны.
 *
 * Важно: {@code getIconFromDamage} тут недостаточно. Если у предмета не
 * зарегистрирована иконка, загрузчик считает её отсутствующей и пишет в лог
 * {@code MISSING_ICON_ITEM_<id>_<имя>}: регистрация идёт через
 * {@code registerIcons}, а не через обращение к блоку. Поэтому иконка
 * регистрируется явно, тем же путём, что и у блока.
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
	public void registerIcons(IIconRegister registry) {
		// Иконка блока уже зарегистрирована братом-блоком с тем же спрайтом,
		// поэтому здесь повторная регистрация по тому же имени просто
		// возвращает тот же спрайт — зато предмет перестаёт считаться «без
		// иконки».
		String still = fluidBlock instanceof nc.block.fluid.BlockFluidGeneric
			? ((nc.block.fluid.BlockFluidGeneric) fluidBlock).stillTextureName()
			: fluidBlock.getUnlocalizedName().replace("tile.", "");
		this.itemIcon = registry.registerIcon("nc:" + still);
	}

	@SideOnly(Side.CLIENT)
	@Override
	public net.minecraft.util.IIcon getIconFromDamage(int meta) {
		return this.itemIcon;
	}
}
