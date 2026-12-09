package nc.item;

import java.util.List;

import nc.NuclearCraft;
import nc.util.InfoNC;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Сплавы, которых нет в 1.7.10-порте: термопроводящий, карбид кремния и
 * композит SiC-SiC.
 *
 * В 2.19d это отдельный предмет-метаданные из 16 сплавов. Локально большая
 * часть тех сплавов уже живёт в {@code NCItems.material} (бронза, твёрдый
 * углерод, диборид магния, сплав Tough), поэтому здесь только то, что нужно
 * корпусу и трубам теплообменника и чего до сих пор не было.
 *
 * Метаданные: 0 — термопроводящий сплав, 1 — карбид кремния, 2 — SiC-SiC,
 * 3 — сталь, 4 — ферробор, 5 — сибуити, 6 — олово-серебро, 7 — свинец-платина,
 * 8 — экстремальный сплав, 9 — циркалой, 10 — HSLA-сталь.
 */
public class ItemAlloy extends Item {

	public static final String[] NAMES = {"thermoconducting", "siliconCarbide", "sicSicCmc",
			"steel", "ferroboron", "shibuichi", "tinSilver", "leadPlatinum", "extreme", "zircaloy", "hslaSteel"};

	@SideOnly(Side.CLIENT)
	private IIcon[] icons;

	public ItemAlloy() {
		super();
		setHasSubtypes(true);
		setMaxDamage(0);
	}

	public String getUnlocalizedName(ItemStack stack) {
		int meta = stack.getItemDamage();
		return "item.alloy." + NAMES[meta < 0 || meta >= NAMES.length ? 0 : meta];
	}

	@SideOnly(Side.CLIENT)
	public CreativeTabs getCreativeTab() {
		return NuclearCraft.tabNC;
	}

	@SideOnly(Side.CLIENT)
	@Override
	public void registerIcons(IIconRegister iconRegister) {
		icons = new IIcon[NAMES.length];
		for (int i = 0; i < NAMES.length; i++) {
			String name = NAMES[i];
			icons[i] = iconRegister.registerIcon("nc:alloy/" + name);
		}
	}

	@SideOnly(Side.CLIENT)
	@Override
	public IIcon getIconFromDamage(int meta) {
		return icons[meta < 0 || meta >= icons.length ? 0 : meta];
	}

	@SuppressWarnings({"rawtypes", "unchecked"})
	@SideOnly(Side.CLIENT)
	@Override
	public void getSubItems(Item item, CreativeTabs tab, List list) {
		for (int i = 0; i < NAMES.length; i++) list.add(new ItemStack(item, 1, i));
	}

	@SuppressWarnings({"rawtypes"})
	@SideOnly(Side.CLIENT)
	@Override
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
		InfoNC.info(list, "nc.tooltip.alloy." + NAMES[stack.getItemDamage() < NAMES.length ? stack.getItemDamage() : 0]);
	}
}
