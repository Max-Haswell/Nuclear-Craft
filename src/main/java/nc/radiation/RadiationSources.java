package nc.radiation;

import java.util.HashMap;
import java.util.Map;

import nc.block.NCBlocks;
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
		register("Cf252", 45.0D);
		// The fertile isotope storage blocks contain nine isotope items each.
		register("blockUranium238", 13.5D);
		register("blockNeptunium237", 63.0D);
		register("blockPlutonium242", 54.0D);
		register("blockAmericium243", 108.0D);
		register("blockCurium246", 144.0D);
		register("blockBerkelium247", 225.0D);
		register("blockCalifornium252", 405.0D);
		register("corium", 80.0D);
		register("solidifiedCorium", 65.0D);
		
		// Радиоизотопы из 2.19d: те же элементы, что в топливных семействах
		register("Bk247", 25.0D);
		register("Bk248", 22.0D);
		register("Cf249", 35.0D);
		register("Cf251", 38.0D);
		register("Cm244", 19.0D);
		register("Cm248", 15.0D);
		register("Am241", 14.0D);
		register("Np236", 6.0D);
		register("Th228", 2.0D);
		register("U232", 1.8D);
		register("Ra226", 10.0D);
		register("Po210", 30.0D);
		register("H3", 8.0D);
		register("Sr90", 9.0D);
		register("Cs137", 11.0D);
		register("Ce144", 7.0D);
		register("Ru106", 6.5D);
		
		// Топливо: свежее опаснее сырья, обеднённое — заметно активнее
		register("LEU235", 2.5D);
		register("HEU235", 4.5D);
		register("LEU233", 3.0D);
		register("HEU233", 5.0D);
		register("LEP239", 3.5D);
		register("HEP239", 6.0D);
		register("MOX239", 7.0D);
		register("LEP241", 4.0D);
		register("HEP241", 7.0D);
		register("MOX241", 8.0D);
		register("TBU", 2.0D);
		register("LEU235Oxide", 2.7D);
		register("HEU235Oxide", 4.7D);
		register("LEP239Oxide", 3.7D);
		register("HEP239Oxide", 6.2D);
		register("TBUOxide", 2.2D);
		
		// Пыль деления 2.19d: активность по RadSources апстрима, пересчитанная
		// в шкалу порта. Полоний и протактиний-233 опаснее урана в тысячи раз,
		// висмут практически неактивен.
		register("dustBismuth", 0.0D);
		register("dustRadium", 10.0D);
		register("dustPolonium", 55.0D);
		register("dustTBP", 2.5D);
		register("dustProtactinium233", 48.0D);
		register("dustStrontium90", 12.0D);
		register("dustRuthenium106", 30.0D);
		register("dustCesium137", 11.0D);
		register("dustCaesium137", 11.0D);
		// Irradiated borax carries one quarter of the caesium-137 radiation.
		register("dustIrradiatedBorax", 2.75D);
		register("dustPromethium147", 26.0D);
		register("dustEuropium155", 20.0D);
		register("dustMolybdenum", 0.4D);

		// Термоядерные материалы и отходы
		register("dustTritium", 6.0D);
		register("cellTritium", 5.0D);
		register("fuelTritium", 6.5D);
		register("dustAmericium", 14.0D);
		register("dustCurium", 18.0D);
		register("dustBerkelium", 22.0D);
		register("dustCalifornium", 35.0D);
		register("ingotPlutonium", 7.0D);
		register("blockPlutonium", 63.0D);
		register("ingotNeptunium", 6.0D);
		register("ingotAmericium", 13.0D);
		register("ingotCurium", 17.0D);
		register("ingotBerkelium", 21.0D);
		register("ingotCalifornium", 33.0D);
		
		// Готовая продукция, которая «фонит» в 2.19d
		register("RTGCell", 20.0D);
		register("AmRTGCell", 25.0D);
		register("CfRTGCell", 40.0D);
		register("antiMatter", 0.0D);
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
		return ofBlock(block, 0);
	}

	/** Радиация блока с учётом его варианта/метаданных. */
	public static double ofBlock(Block block, int metadata) {
		if (block == null) return 0D;
		// Corium is a radioactive reactor-meltdown product, not an ore-dictionary
		// material. Keep the fluid and its solid crust hazardous in-world.
		if (block == NCBlocks.blockCorium) return 80D;
		if (block == NCBlocks.solidifiedCorium) return 65D;
		Item item = Item.getItemFromBlock(block);
		if (item == null) return 0D;
		return lookup(item, metadata);
	}
	
	/** Все известные источники — для отладочной команды и NEI. */
	public static Map<String, Double> all() {
		return java.util.Collections.unmodifiableMap(SOURCES);
	}
}
