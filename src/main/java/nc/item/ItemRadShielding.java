package nc.item;

import java.util.List;

import nc.NuclearCraft;
import nc.item.armour.HazmatArmour;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Экраны радиационной защиты (Radiation Shielding) — три уровня.
 *
 * В 2.19d это предмет, которым обшивают контейнеры и трубы, чтобы они меньше
 * фонили. В 1.7.10-порте у тайлов нет слоя «экранирования», поэтому здесь
 * экран работает по игроку: надетый в нагрудный слот поверх костюма, он даёт
 * дополнительную защиту, складывающуюся с химзащитой.
 *
 * Так предмет сохраняет смысл (уменьшить получаемую дозу), а не превращается
 * в декоративный крафт, который некуда применить.
 */
public class ItemRadShielding extends ItemMeta {
	
	/** Уровни защиты, доли. */
	public static final double[] PROTECTION = { 0.10D, 0.25D, 0.45D };
	
	public ItemRadShielding() {
		super("radShielding", "radShielding", 3);
		setUnlocalizedName("radShielding");
		setMaxStackSize(1);
	}
	
	@SideOnly(Side.CLIENT)
	public void registerIcons(IIconRegister reg) {
		// Разные иконки у трёх уровней: лёгкий/средний/тяжёлый.
		this.shieldIcons = new net.minecraft.util.IIcon[3];
		this.shieldIcons[0] = reg.registerIcon("nc:rad_shielding_light");
		this.shieldIcons[1] = reg.registerIcon("nc:rad_shielding_medium");
		this.shieldIcons[2] = reg.registerIcon("nc:rad_shielding_heavy");
	}
	
	@SideOnly(Side.CLIENT)
	public net.minecraft.util.IIcon getIconFromDamage(int meta) {
		return this.shieldIcons[Math.max(0, Math.min(2, meta))];
	}
	
	@SideOnly(Side.CLIENT)
	private net.minecraft.util.IIcon[] shieldIcons;
	
	public String getUnlocalizedName(ItemStack stack) {
		int meta = Math.max(0, Math.min(2, stack.getItemDamage()));
		return "item.radShielding." + meta;
	}
	
	public static double protectionOf(ItemStack stack) {
		if (stack == null) return 0D;
		int meta = Math.max(0, Math.min(2, stack.getItemDamage()));
		return PROTECTION[meta];
	}
	
	@SuppressWarnings({ "rawtypes", "unchecked" })
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
		list.add(StatCollector.translateToLocalFormatted("nc.tooltip.rad_shielding",
			String.valueOf(Math.round(protectionOf(stack) * 100D))));
	}
}
