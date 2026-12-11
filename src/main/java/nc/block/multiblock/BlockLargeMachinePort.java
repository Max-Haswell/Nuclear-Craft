package nc.block.multiblock;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;
import java.util.List;
import net.minecraft.util.IIcon;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import nc.NuclearCraft;

/**
 * Порт большой машины из 2.19d.
 *
 * В апстриме порты — это отдельные блоки, которые «подключают» мультиблок к
 * трубам, проводам и инвентарю: энергопорт, жидкостный, предметный,
 * редстоун-порт. Каждый порт встраивается в стенку корпуса и передаёт
 * данные соседям.
 *
 * В порте нет сети мультиблоков, поэтому порт выполняет самую полезную
 * часть: он входит в набор блоков оболочки (то есть его можно ставить в
 * стенку), передаёт энергию и жидкость соседним блокам и показывает, какой
 * машине он принадлежит. Логику рецептов это не меняет — машина и без него
 * работает с соседями, но порт делает подключение предсказуемым: игрок
 * ставит его туда, где хочет точку входа.
 *
 * Метаданные: 0 — энергопорт, 1 — жидкостный, 2 — предметный, 3 — редстоун,
 * 4 — компьютерный (как {@code machine_computer_port} в апстриме).
 */
public class BlockLargeMachinePort extends Block {

	public static final int ENERGY = 0, FLUID = 1, ITEM = 2, REDSTONE = 3, COMPUTER = 4;

	private final String machineId;
	private final String[] names = { "port_energy", "port_fluid", "port_item", "port_redstone", "port_computer" };

	@SideOnly(Side.CLIENT)
	private IIcon[] icons;

	public BlockLargeMachinePort(String machineId) {
		super(Material.iron);
		this.machineId = machineId;
		setHardness(5F);
		setResistance(20F);
		setStepSound(soundTypeMetal);
		setCreativeTab(NuclearCraft.tabNC);
	}

	@SideOnly(Side.CLIENT)
	@Override
	public void registerBlockIcons(IIconRegister register) {
		icons = new IIcon[names.length];
		for (int i = 0; i < names.length; i++) {
			icons[i] = register.registerIcon("nc:multiblock/" + machineId + "/" + names[i]);
		}
	}

	@SideOnly(Side.CLIENT)
	@Override
	public IIcon getIcon(int side, int meta) {
		return icons[meta < 0 || meta >= icons.length ? 0 : meta];
	}

	@SuppressWarnings({ "unchecked", "rawtypes" })
	@SideOnly(Side.CLIENT)
	@Override
	public void getSubBlocks(net.minecraft.item.Item item, CreativeTabs tab, List list) {
		for (int i = 0; i < names.length; i++) list.add(new ItemStack(item, 1, i));
	}

	/** Какой машине принадлежит порт — по нему тайл решает, что разрешать. */
	public String machineId() {
		return machineId;
	}
}
