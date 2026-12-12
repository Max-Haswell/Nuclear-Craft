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
 * Соединения NuclearCraft 2.19d: метаданные 0–12 сохраняют порядок
 * существующих сохранений 1.7.10; семь соединений, отсутствовавших в порте,
 * добавлены в конец (13–19), а не вставлены на upstream-индексы.
 */
public class ItemCompound extends Item {

	public static final String[] NAMES = {"calciumSulfate", "crystalBinder", "energeticBlend",
		"sodiumFluoride", "potassiumFluoride", "sodiumHydroxide", "potassiumHydroxide",
		"borax", "dimensionalBlend", "cMnBlend", "alugentum", "irradiatedBorax", "silica",
		"ammoniumSulfate", "ammoniumBisulfate", "ammoniumPersulfate", "hydroquinone",
		"sodiumHydroquinone", "potassiumHydroquinone", "bariumSulfide"};

	@SideOnly(Side.CLIENT)
	private IIcon[] icons;

	public ItemCompound() {
		super();
		setHasSubtypes(true);
		setMaxDamage(0);
	}

	public String getUnlocalizedName(ItemStack stack) {
		int meta = stack.getItemDamage();
		return "item.compound." + NAMES[meta < 0 || meta >= NAMES.length ? 0 : meta];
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
			icons[i] = iconRegister.registerIcon("nc:compound/" + NAMES[i]);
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
		int meta = stack.getItemDamage();
		InfoNC.info(list, "nc.tooltip.compound." + NAMES[meta >= 0 && meta < NAMES.length ? meta : 0]);
	}
}
