package nc.item;

import java.util.List;

import nc.NuclearCraft;
import nc.radiation.RadiationPlayerData;
import nc.util.InfoNC;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Радвей замедленного действия (2.19d).
 *
 * В отличие от обычного радвея, он не снимает дозу мгновенно: после приёма
 * доза убывает на {@link #RATE} мкрад каждый тик, пока не истечёт
 * {@link #TICKS} тиков. Лекарство расходуется в момент приёма, повторный
 * приём только продлевает очистку.
 */
public class ItemRadAwaySlow extends Item {

	/** Сколько дозы снимается за тик действия. */
	public static final double RATE = 250D;
	/** Длительность очистки в тиках (30 секунд). */
	public static final int TICKS = 600;

	public ItemRadAwaySlow() {
		super();
		setUnlocalizedName("radawaySlow");
		setTextureName("nc:radawaySlow");
		setMaxStackSize(16);
	}

	@SideOnly(Side.CLIENT)
	public CreativeTabs getCreativeTab() {
		return NuclearCraft.tabNC;
	}

	public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
		if (!world.isRemote) {
			RadiationPlayerData data = RadiationPlayerData.get(player);
			if (data != null && data.dose > 0D) {
				int remaining = Math.max(0, data.slowCleanTicks);
				data.slowCleanTicks = remaining > Integer.MAX_VALUE - TICKS
					? Integer.MAX_VALUE : remaining + TICKS;
				if (!player.capabilities.isCreativeMode) stack.stackSize--;
			}
		}
		return stack;
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	@SideOnly(Side.CLIENT)
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
		RadiationPlayerData data = RadiationPlayerData.get(player);
		if (data != null) {
			list.add(StatCollector.translateToLocalFormatted("nc.tooltip.current_dose", String.valueOf((int) data.dose)));
		}
		InfoNC.infoFull(list, new String[] {InfoNC.text("nc.tooltip.slow_radaway")});
	}
}
