package nc.block.multiblock;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Универсальный элемент мультиблока: стена, стекло, рама, вентиляция,
 * патрубок, вал ротора, лопасть, катушка динамо, корпус сосуда и так далее.
 *
 * В 2.19d у турбины и солевого реактора больше тридцати блоков, и почти все
 * они отличаются только текстурой, прозрачностью и набором вариантов. Держать
 * тридцать классов ради одного registerIcon бессмысленно, поэтому здесь один:
 * папка текстур, массив имён вариантов и флаг прозрачности задаются в
 * конструкторе.
 *
 * Метаданные — индекс в массиве имён. Если вариант один, блок ведёт себя как
 * обычный одиночный блок и в творческой вкладке показывается один раз.
 */
public class BlockMultiblockPart extends Block {

	/** Папка в {@code textures/blocks/}: turbine или salt_fission. */
	private final String folder;
	/** Имена файлов-вариантов без расширения. */
	private final String[] names;
	/** Прозрачный блок: не перекрывает соседние грани. */
	private final boolean transparent;

	@SideOnly(Side.CLIENT)
	private IIcon[] icons;

	public BlockMultiblockPart(String folder, boolean transparent, String... names) {
		super(Material.iron);
		this.folder = folder;
		this.transparent = transparent;
		this.names = names;
		setHardness(3F);
		setResistance(15F);
		setHarvestLevel("pickaxe", 0);
	}

	@SideOnly(Side.CLIENT)
	@Override
	public void registerBlockIcons(IIconRegister iconRegister) {
		icons = new IIcon[names.length];
		for (int i = 0; i < names.length; i++) {
			icons[i] = iconRegister.registerIcon("nc:" + folder + "/" + names[i]);
		}
	}

	/** Сколько вариантов у блока: 1 — обычный блок, больше — метаданные. */
	public int variantCount() {
		return names.length;
	}

	@SideOnly(Side.CLIENT)
	@Override
	public IIcon getIcon(int side, int meta) {
		return icons[meta < 0 || meta >= icons.length ? 0 : meta];
	}

	/** Все варианты — в творческой вкладке и в NEI. */
	@SuppressWarnings({ "rawtypes", "unchecked" })
	@SideOnly(Side.CLIENT)
	@Override
	public void getSubBlocks(Item item, CreativeTabs tab, List list) {
		if (names.length <= 1) {
			list.add(new ItemStack(item, 1, 0));
			return;
		}
		for (int i = 0; i < names.length; i++) list.add(new ItemStack(item, 1, i));
	}

	@Override
	public int damageDropped(int meta) {
		return names.length <= 1 ? 0 : meta;
	}

	@Override
	public boolean canCreatureSpawn(EnumCreatureType type, IBlockAccess world, int x, int y, int z) {
		return false;
	}

	@Override
	public boolean isOpaqueCube() {
		return !transparent;
	}

	@Override
	public boolean renderAsNormalBlock() {
		return !transparent;
	}

	@SideOnly(Side.CLIENT)
	@Override
	public boolean shouldSideBeRendered(IBlockAccess world, int x, int y, int z, int side) {
		if (!transparent) return super.shouldSideBeRendered(world, x, y, z, side);
		return world.getBlock(x, y, z) != this;
	}

	@Override
	public int getRenderBlockPass() {
		return transparent ? 1 : 0;
	}
}
