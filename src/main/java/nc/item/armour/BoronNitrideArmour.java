package nc.item.armour;

import nc.NuclearCraft;
import nc.item.NCItems;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Броня из нитрида бора (2.19d) — материал средней прочности, но с той же
 * схемой защиты: отдельный слой модели для ног.
 */
public class BoronNitrideArmour extends ItemArmor {

	String[] info;
	String name;

	public BoronNitrideArmour(ArmorMaterial material, int id, int slot, String nam, String... lines) {
		super(material, id, slot);
		String[] strings = new String[lines.length];
		for (int i = 0; i < lines.length; i++) {
			strings[i] = lines[i];
		}
		info = strings;
		name = nam;
		setUnlocalizedName(nam);
	}

	@SideOnly(Side.CLIENT)
	public CreativeTabs getCreativeTab() {
		return NuclearCraft.tabNC;
	}

	@SideOnly(Side.CLIENT)
	@Override
	public void registerIcons(IIconRegister iconRegister) {
		itemIcon = iconRegister.registerIcon("nc:" + "armour/" + name);
	}

	public String getArmorTexture(ItemStack itemstack, Entity entity, int slot, String type) {
		if (itemstack.getItem() == NCItems.boronNitrideLegs) {
			return "nc:textures/model/" + "boronNitride" + "2.png";
		} else if (itemstack.getItem() == NCItems.boronNitrideHelm || itemstack.getItem() == NCItems.boronNitrideChest || itemstack.getItem() == NCItems.boronNitrideBoots) {
			return "nc:textures/model/" + "boronNitride" + "1.png";
		} else {
			return null;
		}
	}
}
