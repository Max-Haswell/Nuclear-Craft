package nc.radiation;

import java.util.HashSet;
import java.util.Set;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import cpw.mods.fml.common.registry.GameData;

/**
 * Радиационная защита брони — перенос {@code nc.radiation.RadArmor} из 2.19d.
 *
 * В апстриме у каждой надетой части брони есть своя стойкость, которую можно
 * поднять нашивкой экрана (Radiation Shielding): рецепт «броня + экран»
 * записывает стойкость в NBT части. Три уровня экрана дают разные прибавки,
 * а список исключений в конфиге убирает броню, которую обшивать нельзя
 * (химзащита и чужая экипировка уже защищают сама по себе).
 *
 * В 1.7.10 нет IRadiationResistance-капабилити, поэтому стойкость читается
 * прямо из NBT надетой части — это то же место, куда её пишет рецепт.
 */
public class RadArmor {

	/** Ключ NBT, в котором лежит стойкость, добавленная экраном. */
	public static final String NBT_KEY = "ncRadiationResistance";

	/** Предметы, которые экраном не обшиваются: они и так защищают. */
	public static final Set<Item> BLACKLIST = new HashSet<Item>();
	/** Предметы, обшивать которые разрешено, хотя они не из nc. */
	public static final Set<Item> CUSTOM = new HashSet<Item>();

	/**
	 * Прибавка стойкости по уровню экрана: лёгкий/средний/тяжёлый, как
	 * {@code radiation_shielding_level} в 2.19d.
	 */
	public static double[] SHIELDING_LEVEL = { 0.10D, 0.25D, 0.45D };
	/** Добавлять ли стандартные рецепты «броня + экран». */
	public static boolean DEFAULT_RECIPES = true;

	/**
	 * Насколько часть брони гасит дозу сверх химзащиты.
	 *
	 * Берётся из NBT (если часть обшита экраном) плюс собственная стойкость
	 * предмета из {@link nc.item.ItemRadShielding}: надетый в нагрудник экран
	 * работает как отдельная защита и складывается с обшитой бронёй.
	 */
	public static double resistanceOf(ItemStack stack) {
		if (stack == null) return 0D;
		double value = 0D;
		if (stack.hasTagCompound() && stack.getTagCompound().hasKey(NBT_KEY)) {
			value += stack.getTagCompound().getDouble(NBT_KEY);
		}
		if (stack.getItem() instanceof nc.item.ItemRadShielding) {
			value += nc.item.ItemRadShielding.protectionOf(stack);
		}
		return value;
	}

	/** Суммарная стойкость всей надетой брони. */
	public static double resistanceOf(EntityPlayer player) {
		if (player == null) return 0D;
		double value = 0D;
		for (int slot = 0; slot < 4; slot++) {
			value += resistanceOf(player.inventory.armorInventory[slot]);
		}
		return value;
	}

	/** Копия части брони с записанной в NBT стойкостью. */
	public static ItemStack armorWithRadResistance(ItemStack armor, double resistance) {
		if (armor == null) return null;
		ItemStack stack = armor.copy();
		if (!stack.hasTagCompound()) stack.setTagCompound(new NBTTagCompound());
		stack.getTagCompound().setDouble(NBT_KEY, resistance);
		return stack;
	}

	/**
	 * Разбор списка исключений из конфига: {@code modid:name} или
	 * {@code modid:name:meta}. Предмет ищется по регистровому имени 1.7.10.
	 */
	public static void init(String[] blacklist, String[] custom) {
		BLACKLIST.clear();
		CUSTOM.clear();
		read(blacklist, BLACKLIST);
		read(custom, CUSTOM);
	}

	private static void read(String[] entries, Set<Item> target) {
		if (entries == null) return;
		for (int i = 0; i < entries.length; i++) {
			Item item = itemByName(entries[i]);
			if (item != null) target.add(item);
		}
	}

	/**
	 * Поиск предмета по имени реестра. В 1.7.10 регистровое имя —
	 * {@code modid:name}; {@code GameData} отдаёт его же объектом
	 * {@link ResourceLocation}, поэтому сравнение идёт по строке.
	 */
	public static Item itemByName(String entry) {
		if (entry == null) return null;
		String name = entry.trim();
		if (name.isEmpty()) return null;
		// Хвост «:meta» в имени предмета не нужен: стойкость пишется в NBT,
		// а не в damage, поэтому предмет однозначен.
		int colon = name.indexOf(':');
		if (colon >= 0 && name.indexOf(':', colon + 1) >= 0) {
			int metaPos = name.lastIndexOf(':');
			try {
				Integer.parseInt(name.substring(metaPos + 1));
				name = name.substring(0, metaPos);
			} catch (NumberFormatException ignored) {
			}
		}
		ResourceLocation key = new ResourceLocation(name);
		Item item = GameData.getItemRegistry().getObject(key.toString());
		return item;
	}

	/** Является ли предмет бронёй, которую вообще можно обшивать. */
	public static boolean isArmor(Item item) {
		return item instanceof ItemArmor;
	}
}
