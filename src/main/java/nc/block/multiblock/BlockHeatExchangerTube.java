package nc.block.multiblock;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Труба теплообменника с метаданными.
 *
 * В 2.19d трубы — отдельные блоки на каждый материал: медная, из твёрдого
 * углерода и из термопроводящего сплава, плюс такие же для конденсатора.
 * Шесть блоков отличаются только текстурой и проводимостью, поэтому здесь
 * один класс, а материал задаётся метаданными.
 *
 * Метаданные: 0 — медь, 1 — твёрдый углерод, 2 — термопроводящий сплав.
 * Отдельным классом живёт конденсаторная труба: у неё своя папка текстур.
 */
public class BlockHeatExchangerTube extends Block {

	/** Проводимость материалов: множитель к теплоотдаче, как в конфиге 2.19d. */
	public static final double[] CONDUCTIVITY = {1D, 1.1D, 1.25D};

	private static final String[] NAMES = {"copper", "hardCarbon", "thermoconducting"};

	private final boolean condenser;

	public BlockHeatExchangerTube(boolean condenser) {
		super(Material.iron);
		this.condenser = condenser;
		setHardness(3F);
		setResistance(15F);
	}

	@SideOnly(Side.CLIENT)
	private IIcon[] icons;

	@SideOnly(Side.CLIENT)
	@Override
	public void registerBlockIcons(IIconRegister iconRegister) {
		icons = new IIcon[NAMES.length];
		String prefix = condenser ? "heatExchangerCondenserTube" : "heatExchangerTube";
		for (int i = 0; i < NAMES.length; i++) {
			String name = NAMES[i];
			icons[i] = iconRegister.registerIcon("nc:multiblock/" + prefix + Character.toUpperCase(name.charAt(0)) + name.substring(1));
		}
	}

	@SideOnly(Side.CLIENT)
	@Override
	public IIcon getIcon(int side, int meta) {
		return icons[meta < 0 || meta >= icons.length ? 0 : meta];
	}

	/** Все три материала в творческой вкладке и в NEI. */
	@SuppressWarnings({"rawtypes", "unchecked"})
	@SideOnly(Side.CLIENT)
	@Override
	public void getSubBlocks(net.minecraft.item.Item item, net.minecraft.creativetab.CreativeTabs tab, java.util.List list) {
		for (int i = 0; i < NAMES.length; i++) list.add(new net.minecraft.item.ItemStack(item, 1, i));
	}

	@Override
	public int damageDropped(int meta) {
		return meta;
	}

	/** Проводимость материала трубы — по ней считается теплоотдача. */
	public static double conductivity(int meta) {
		return CONDUCTIVITY[meta < 0 || meta >= CONDUCTIVITY.length ? 0 : meta];
	}

	@Override
	public boolean canCreatureSpawn(EnumCreatureType type, IBlockAccess world, int x, int y, int z) {
		return false;
	}
}
