package nc.item;

import java.util.List;

import nc.NuclearCraft;
import nc.radiation.RadiationHelper;
import nc.radiation.RadiationPlayerData;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Значок радиационной опасности (Radiation Badge).
 *
 * В 2.19d это бабл-накопитель: он впитывает дозу, пока значок в слоте, и
 * показывает её шкалой прочности, а потом «садится». В 1.7.10 баблсов нет,
 * поэтому значок работает, пока лежит в инвентаре: он копит дозу в NBT и
 * гасит шкалу-индикатор. Когда шкала кончилась — значок насыщен и больше не
 * копит, пока его не «расшифруют» (правый клик держа в руке).
 *
 * Смысл тот же, что в апстриме: значок — это дешёвый способ узнать, что тебя
 * облучили, не таская с собой счётчик Гейгера.
 */
public class ItemRadiationBadge extends ItemMeta {
	
	/** Вместимость значка в мкрад. */
	public static final double CAPACITY = 100000D;
	
	public ItemRadiationBadge() {
		super("radiationBadge", "radiationBadge", 1);
		setUnlocalizedName("radiationBadge");
		setMaxStackSize(1);
	}
	
	@SideOnly(Side.CLIENT)
	public void registerIcons(IIconRegister reg) {
		this.itemIcon = reg.registerIcon("nc:radiation_badge");
	}
	
	@SideOnly(Side.CLIENT)
	public net.minecraft.util.IIcon getIconFromDamage(int meta) {
		return this.itemIcon;
	}
	
	/**
	 * Шкала значка — не прочность предмета, а заполненность копилки.
	 * В 1.7.10 шкалу можно рисовать без урона, поэтому значок не ломается.
	 */
	public boolean showDurabilityBar(ItemStack stack) {
		return getCharge(stack) > 0D;
	}
	
	public double getDurabilityForDisplay(ItemStack stack) {
		return Math.min(1D, getCharge(stack) / CAPACITY);
	}
	
	/** Сколько дозы значок уже впитал, мкрад. */
	public static double getCharge(ItemStack stack) {
		if (stack == null || stack.stackTagCompound == null) return 0D;
		double charge = stack.stackTagCompound.getDouble("charge");
		if (Double.isNaN(charge) || Double.isInfinite(charge)) return 0D;
		return Math.max(0D, Math.min(CAPACITY, charge));
	}
	
	public static void setCharge(ItemStack stack, double charge) {
		if (stack == null) return;
		if (Double.isNaN(charge) || Double.isInfinite(charge)) charge = 0D;
		if (stack.stackTagCompound == null) stack.stackTagCompound = new NBTTagCompound();
		stack.stackTagCompound.setDouble("charge", Math.max(0D, Math.min(CAPACITY, charge)));
	}
	
	/** Впитать дозу игрока: значок забирает её часть себе. */
	public void absorb(ItemStack stack, EntityPlayer player) {
		if (stack == null) return;
		RadiationPlayerData data = RadiationHelper.data(player);
		if (data == null || Double.isNaN(data.dose) || Double.isInfinite(data.dose) || data.dose <= 0D) return;
		double room = CAPACITY - getCharge(stack);
		if (room <= 0D) return;
		double taken = Math.min(room, data.dose * 0.02D);
		setCharge(stack, getCharge(stack) + taken);
	}
	
	public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
		if (!world.isRemote) {
			// «Расшифровка»: снятую значком дозу можно увидеть, обнулив шкалу.
			double charge = getCharge(stack);
			player.addChatMessage(new net.minecraft.util.ChatComponentTranslation("nc.chat.badge_reading",
				RadiationHelper.rads(charge), String.valueOf(Math.round(charge * 100D / CAPACITY))));
			setCharge(stack, 0D);
		}
		return stack;
	}
	
	@SuppressWarnings({ "rawtypes", "unchecked" })
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
		double charge = getCharge(stack);
		list.add(String.format(nc.util.NCChatSync.percent(
			StatCollector.translateToLocal("nc.tooltip.badge_charge")),
			RadiationHelper.rads(charge), String.valueOf(Math.round(charge * 100D / CAPACITY))));
		if (charge >= CAPACITY) {
			list.add(StatCollector.translateToLocal("nc.tooltip.badge_full"));
		} else {
			list.add(StatCollector.translateToLocal("nc.tooltip.badge_read"));
		}
	}
}
