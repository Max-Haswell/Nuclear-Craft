package nc.item;

import java.util.List;

import nc.radiation.RadiationPlayerData;
import nc.util.InfoNC;
import net.minecraft.client.renderer.texture.IIconRegister;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

/**
 * Радвей (RadAway) — лекарство от облучения.
 *
 * В NuclearCraft 2.19d радвей снимает накопленную дозу и продаётся в виде
 * инъекции. Здесь он устроен так же: правый клик снимает четверть дозы,
 * а предмет расходуется. Доза ниже порога вреда исчезает полностью.
 */
public class ItemRadAway extends ItemMeta {
	
	/** Сколько дозы снимает одна доза лекарства. */
	public static final double CURE = 25000D;
	
	public ItemRadAway() {
		super("radaway", "radaway", 1);
		setUnlocalizedName("nc.radaway");
	}

	@SideOnly(Side.CLIENT)
	public void registerIcons(IIconRegister reg) {
		this.itemIcon = reg.registerIcon("nc:radaway");
	}
	
	@SideOnly(Side.CLIENT)
	public net.minecraft.util.IIcon getIconFromDamage(int meta) {
		return this.itemIcon;
	}
	
	public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
		if (!world.isRemote) {
			RadiationPlayerData data = RadiationPlayerData.get(player);
			if (data != null && data.dose > 0D) {
				data.remove(CURE);
				if (!player.capabilities.isCreativeMode) stack.stackSize--;
			}
		}
		return stack;
	}
	
	public boolean requiresMultipleRenderPasses() {
		return false;
	}
	
	@SuppressWarnings({ "rawtypes", "unchecked" })
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
		RadiationPlayerData data = RadiationPlayerData.get(player);
		if (data != null) {
			list.add(StatCollector.translateToLocalFormatted("nc.tooltip.current_dose", String.valueOf((int) data.dose)));
		}
		InfoNC.infoFull(list, new String[] {InfoNC.text("nc.tooltip.removes_dose_and_is_consumed")});
	}
}
