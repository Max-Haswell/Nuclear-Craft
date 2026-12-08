package nc.item;

import java.util.List;

import nc.NuclearCraft;
import nc.radiation.RadiationHelper;
import nc.radiation.RadiationPlayerData;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Рад-X — защитное средство, а не лекарство.
 *
 * В 2.19d Rad-X не снимает накопленную дозу (этим занимается радвей), а на
 * время даёт иммунитет к новому облучению. Здесь так же: препарат включён,
 * пока жива «защита», и облучение в это время не накапливается.
 *
 * Длительность задаётся в конфиге, потому что от неё зависит баланс: с
 * бесконечной защитой радиация перестаёт быть угрозой вовсе.
 */
public class ItemRadX extends ItemMeta {
	
	public ItemRadX() {
		super("radX", "radX", 1);
		setUnlocalizedName("radX");
	}
	
	@SideOnly(Side.CLIENT)
	public void registerIcons(IIconRegister reg) {
		this.itemIcon = reg.registerIcon("nc:radX");
	}
	
	@SideOnly(Side.CLIENT)
	public net.minecraft.util.IIcon getIconFromDamage(int meta) {
		return this.itemIcon;
	}
	
	public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
		if (!world.isRemote) {
			RadiationPlayerData data = RadiationHelper.data(player);
			if (data != null) {
				data.radXTicks = NuclearCraft.radiationRadXDuration * 20;
				if (!player.capabilities.isCreativeMode) stack.stackSize--;
				// Ключ вместо готовой строки: переведёт клиент игрока.
				player.addChatMessage(new net.minecraft.util.ChatComponentTranslation(
					"nc.chat.rad_x_applied", String.valueOf(NuclearCraft.radiationRadXDuration)));
			}
		}
		return stack;
	}
	
	@SuppressWarnings({ "rawtypes", "unchecked" })
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
		list.add(String.format(nc.util.NCChatSync.percent(
			StatCollector.translateToLocal("nc.tooltip.rad_x_protection")),
			String.valueOf(NuclearCraft.radiationRadXDuration)));
		RadiationPlayerData data = RadiationHelper.data(player);
		if (data != null && data.radXTicks > 0) {
			list.add(String.format(nc.util.NCChatSync.percent(
				StatCollector.translateToLocal("nc.tooltip.rad_x_remaining")),
				String.valueOf(data.radXTicks / 20)));
		}
	}
}
