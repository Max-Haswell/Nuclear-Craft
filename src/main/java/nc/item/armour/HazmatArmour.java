package nc.item.armour;

import java.util.List;

import nc.NuclearCraft;
import nc.item.NCItems;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Костюм химзащиты (Hazmat Suit).
 *
 * В 2.19d это обычная броня, которая не столько держит удар, сколько снижает
 * получаемую дозу; вклад каждой части складывается. Здесь так же: броня
 * почти не защищает от оружия, зато гасит облучение — см. расчёт в
 * {@link nc.radiation.RadiationHandler}, который суммирует надетые части.
 *
 * Суммарно полный комплект снимает 70 % дозы: без прорех в защите, но и не
 * превращает радиацию в формальность — Rad-X всё ещё нужен.
 */
public class HazmatArmour extends ItemArmor {
	
	/** Доля защиты одной части комплекта. */
	public static final double PROTECTION_PER_PIECE = 0.175D;
	
	/** Имя файла иконки (он же ключ локализации, как у остальной брони). */
	private final String name;
	
	public HazmatArmour(ArmorMaterial material, int id, int armorSlot, String iconName, String unlocalizedName) {
		super(material, id, armorSlot);
		this.name = iconName;
		// Ключ локализации строится как item.<unlocalizedName>.name, поэтому
		// сюда идёт «hazmatHelm», а не имя файла иконки.
		setUnlocalizedName(unlocalizedName);
	}
	
	@SideOnly(Side.CLIENT)
	public CreativeTabs getCreativeTab() {
		return NuclearCraft.tabNC;
	}
	
	@SideOnly(Side.CLIENT)
	public void registerIcons(IIconRegister reg) {
		itemIcon = reg.registerIcon("nc:" + name);
	}
	
	public String getArmorTexture(ItemStack stack, Entity entity, int slot, String type) {
		// layer 1 — шлем/нагрудник/ботинки, layer 2 — штаны; так устроены
		// модели брони в 1.7.10, и это же разделение используется в 2.19d.
		if (stack.getItem() == NCItems.hazmatLegs) {
			return "nc:textures/model/hazmat2.png";
		}
		return "nc:textures/model/hazmat1.png";
	}
	
	@SuppressWarnings({ "rawtypes", "unchecked" })
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
		list.add(StatCollector.translateToLocalFormatted("nc.tooltip.hazmat_piece",
			String.valueOf(Math.round(PROTECTION_PER_PIECE * 100D))));
	}
}
