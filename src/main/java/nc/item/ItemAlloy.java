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
 * Дополнительные сплавы 2.19d. Метаданные 0–10 сохраняют прежние значения;
 * Цирконий-молибден, Hastelloy и самарий добавлены в конец (11–13) в
 * порядке соответствующих upstream-метаданных, чтобы дополнить рецепты
 * плавильной печи, пула распада и солевого реактора.
 */
public class ItemAlloy extends Item {

	public static final String[] NAMES = {"thermoconducting", "siliconCarbide", "sicSicCmc",
			"steel", "ferroboron", "shibuichi", "tinSilver", "leadPlatinum", "extreme", "zircaloy", "hslaSteel",
			"zirconiumMolybdenum", "hastelloy", "samarium"};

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
