package nc.item;

import java.util.List;

import nc.NuclearCraft;
import nc.radiation.RadiationHelper;
import nc.radiation.RadiationPlayerData;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Счётчик Гейгера (Geiger Counter).
 *
 * В 2.19d это бабл, который постоянно тикает и при щелчке сообщает
 * накопленную дозу и текущую облучённость. Баблсов в 1.7.10 нет, поэтому
 * здесь обычный предмет, который держат в руке: при правом клике (и просто
 * при удержании, раз в секунду) он пишет показания в чат.
 *
 * Показывать дозу умеет только там, где есть данные игрока — то есть на
 * сервере. Обе стороны получают одинаковый текст через обычное сообщение,
 * поэтому читерского «подсмотреть» здесь нет: клиент не считает дозу сам.
 */
public class ItemGeigerCounter extends ItemMeta {
	
	public ItemGeigerCounter() {
		super("geiger", "geiger", 1);
		setUnlocalizedName("geiger");
		setMaxStackSize(1);
	}
	
	@SideOnly(Side.CLIENT)
	public void registerIcons(IIconRegister reg) {
		this.itemIcon = reg.registerIcon("nc:geiger");
	}
	
	@SideOnly(Side.CLIENT)
	public net.minecraft.util.IIcon getIconFromDamage(int meta) {
		return this.itemIcon;
	}
	
	public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
		if (!world.isRemote) {
			report(player);
		}
		return stack;
	}
	
	/** Показать дозу и облучённость в чат. */
	public static void report(EntityPlayer player) {
		RadiationPlayerData data = RadiationHelper.data(player);
		if (data == null) return;
		double dose = data.dose;
		double exposure = data.exposure;
		
		EnumChatFormatting color = RadiationHelper.color(dose);
		// Важно: компонент с ключом, а не готовая строка. Сервер обязан отдать
		// переводимый текст, иначе у русского клиента будет английский.
		player.addChatMessage(new net.minecraft.util.ChatComponentTranslation("nc.chat.geiger",
			color + RadiationHelper.rads(dose) + EnumChatFormatting.RESET,
			String.valueOf(RadiationHelper.percent(dose, NuclearCraft.radiationLethalThreshold)),
			RadiationHelper.radsPerTick(exposure)));
	}
	
	/** Тултип показаний — формируется на клиенте, шаблон с экранированием %. */
	private static String tooltip(String key, Object... args) {
		return String.format(nc.util.NCChatSync.percent(StatCollector.translateToLocal(key)), args);
	}
	
	@SuppressWarnings({ "rawtypes", "unchecked" })
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
		if (!NuclearCraft.radiationEnabled) return;
		RadiationPlayerData data = RadiationHelper.data(player);
		if (data == null) return;
		list.add(tooltip("nc.tooltip.geiger_dose",
			RadiationHelper.rads(data.dose), String.valueOf(RadiationHelper.percent(data.dose, NuclearCraft.radiationLethalThreshold))));
		list.add(tooltip("nc.tooltip.geiger_rate", RadiationHelper.radsPerTick(data.exposure)));
	}
}
