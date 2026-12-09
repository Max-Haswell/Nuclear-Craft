package nc.item;

import java.util.List;

import nc.NuclearCraft;
import nc.util.InfoNC;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Литий-ионный элемент (2.19d) — звено, из которого собирается
 * литий-ионная батарея. Сам по себе энергию не хранит.
 */
public class ItemLithiumIonCell extends Item {

	public ItemLithiumIonCell() {
		super();
		setUnlocalizedName("lithiumIonCell");
		setTextureName("nc:lithiumIonCell");
	}

	@SideOnly(Side.CLIENT)
	public CreativeTabs getCreativeTab() {
		return NuclearCraft.tabNC;
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	@SideOnly(Side.CLIENT)
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
		InfoNC.infoFull(list, new String[] {InfoNC.text("nc.tooltip.lithium_ion_cell")});
	}
}
