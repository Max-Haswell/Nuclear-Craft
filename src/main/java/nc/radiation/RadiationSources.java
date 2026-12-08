package nc.radiation;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/**
 * Таблица источников радиации: сколько мкрад/тик даёт тот или иной предмет.
 *
 * В NuclearCraft 2.19d у каждого радиоактивного материала своя доза, и она
 * зависит от количества: блок опаснее слитка, слиток опаснее пыли. Здесь
 * так же — значение задаётся на предмет и умножается на размер стака.
 *
 * Значения подобраны по шкале 2.19d: уран и торий — умеренные источники,
 * плутоний и америций — заметно сильнее, а готовое топливо опаснее сырья.
 */
public final class RadiationSources {
	
	private RadiationSources() {}
	
	/** Радиация предметов и блоков, в мкрад/тик на один предмет. */
	private static final Map<String, Double> SOURCES = new HashMap<String, Double>();
	
	/** Радиация по конкретному предмету (с метаданными). */
	private static final Map<String, Double> STACK_SOURCES = new HashMap<String, Double>();
	
	static {
		// Сырьё
		register("dustUranium", 2.0D);
		register("dustThorium", 1.5D);
		register("dustPlutonium", 6.0D);
		register("dustUraniumOxide", 2.2D);
		register("dustThoriumOxide", 1.6D);
		register("ingotUranium", 3.0D);
		register("ingotThorium", 2.0D);
		register("blockUranium", 27.0D);
		register("blockThorium", 18.0D);
		
		// Изотопы: чем тяжелее, тем активнее
		register("U238", 1.5D);
		register("U235", 4.0D);
		register("U233", 5.0D);
		register("Pu238", 12.0D);
		register("Pu239", 8.0D);
		register("Pu242", 6.0D);
		register("Pu241", 9.0D);
		register("Th232", 1.0D);
		register("Th230", 3.0D);
		register("Np237", 7.0D);
		register("Am242", 15.0D);
		register("Am243", 12.0D);
		register("Cm243", 20.0D);
		register("Cm245", 18.0D);
		register("Cm246", 16.0D);
		register("Cm247", 14.0D);
		register("Cf250", 40.0D);
	}
	
	private static void register(String oreName, double radiation) {
		SOURCES.put(oreName, radiation);
	}
	
	/** Радиация записи словаря руд; 0, если материал не радиоактивен. */
	public static double ofOre(String oreName) {
		Double value = SOURCES.get(oreName);
		return value == null ? 0D : value;
	}
	
	/**
	 * Радиация стака. Перебирать словарь руд каждый тик слишком дорого,
	 * поэтому результат кэшируется по «предмет + метаданные».
	 */
	public static double of(ItemStack stack) {
		if (stack == null) return 0D;
		Item item = stack.getItem();
		if (item == null) return 0D;
		String key = Item.getIdFromItem(item) + ":" + stack.getItemDamage();
		Double cached = STACK_SOURCES.get(key);
		if (cached != null) return cached * stack.stackSize;
		double value = lookup(item, stack.getItemDamage());
		STACK_SOURCES.put(key, value);
		return value * stack.stackSize;
	}
	
	/** Поиск значения по всем записям словаря руд, куда входит предмет. */
	private static double lookup(Item item, int meta) {
		ItemStack stack = new ItemStack(item, 1, meta);
		int[] ids = net.minecraftforge.oredict.OreDictionary.getOreIDs(stack);
		double best = 0D;
		for (int i = 0; i < ids.length; i++) {
			String name = net.minecraftforge.oredict.OreDictionary.getOreName(ids[i]);
			Double value = SOURCES.get(name);
			if (value != null && value > best) best = value;
		}
		return best;
	}
	
	/** Радиация блока в мире (если он тоже радиоактивен). */
	public static double ofBlock(Block block) {
		if (block == null) return 0D;
		Item item = Item.getItemFromBlock(block);
		if (item == null) return 0D;
		return lookup(item, 0);
	}
	
	/** Все известные источники — для отладочной команды и NEI. */
	public static Map<String, Double> all() {
		return java.util.Collections.unmodifiableMap(SOURCES);
	}
}
