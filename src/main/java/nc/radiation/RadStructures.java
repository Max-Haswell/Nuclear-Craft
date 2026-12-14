package nc.radiation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.MapGenStructureData;

/**
 * Радиация структур — перенос {@code nc.radiation.RadStructures} из 2.19d.
 *
 * В апстриме у чанка есть источник радиации, и раз в несколько тиков в
 * случайной точке чанка проверяется, не попадает ли она внутрь структуры
 * ({@code StructureHelper.CACHE.isInStructure}); если попадает — в буфер
 * чанка добавляется доза структуры. Так крепости, шахты и адские замки
 * фонят сами, без блоков-источников.
 *
 * В 1.7.10 нет {@code StructureHelper}, но есть карта структур мира
 * ({@code MapGenStructureData} / {@code MapGenStructure}): у каждого
 * сгенерированного строения в ней лежит рамка в координатах чанка. Здесь
 * используется она же — {@link World#getChunkProvider()#func_147416_a} не
 * нужен, достаточно проверить карту стартов структур.
 */
public class RadStructures {

	/** Имя структуры -> доза, мкрад/тик. */
	public static final Map<String, Double> RAD_MAP = new HashMap<String, Double>();
	/** Имена структур в порядке конфига: нужен для случайного выбора. */
	public static final List<String> STRUCTURE_LIST = new ArrayList<String>();

	/**
	 * Разбор конфига: строки {@code имя_доза}. Разделитель — последнее
	 * подчёркивание, как в апстриме, потому что в именах структур (например,
	 * {@code MineShaft}) его может не быть вовсе, а доза отделяется всегда.
	 */
	public static void init(String[] structures) {
		RAD_MAP.clear();
		STRUCTURE_LIST.clear();
		if (structures == null) return;
		for (int i = 0; i < structures.length; i++) {
			String entry = structures[i];
			if (entry == null) continue;
			int split = entry.lastIndexOf('_');
			if (split <= 0) continue;
			String name = entry.substring(0, split).trim();
			if (name.isEmpty()) continue;
			try {
				double value = Double.parseDouble(entry.substring(split + 1).trim());
				if (!isFinite(value)) continue;
				if (!RAD_MAP.containsKey(name)) STRUCTURE_LIST.add(name);
				RAD_MAP.put(name, Double.valueOf(value));
			} catch (NumberFormatException ignored) {
				// Кривая строка в конфиге не должна ронять загрузку мира.
			}
		}
	}

	/** Доза структуры по имени; 0, если её нет в таблице. */
	public static double radiation(String structure) {
		Double value = structure == null ? null : RAD_MAP.get(structure);
		return value == null || !isFinite(value.doubleValue()) ? 0D : value.doubleValue();
	}

	/** Фоновая доза в точке; порядок структуры берётся из конфигурации. */
	public static double radiationAt(World world, int x, int z) {
		if (world == null) return 0D;
		for (int i = 0; i < STRUCTURE_LIST.size(); i++) {
			String structure = STRUCTURE_LIST.get(i);
			if (isInStructure(world, structure, x, z)) return radiation(structure);
		}
		return 0D;
	}

	private static boolean isFinite(double value) {
		return !Double.isNaN(value) && !Double.isInfinite(value);
	}

	/**
	 * Попадает ли точка внутрь названной структуры.
	 *
	 * В 1.7.10 структуры описываются в сохранённых данных мира
	 * {@code MapGenStructureData}: по ключу {@code "[cx,cz]"} в них лежит
	 * {@code StructureStart} — id структуры, рамка {@code BB} и компоненты.
	 * Имя в конфиге ({@code Mineshaft}, {@code Stronghold}, {@code Fortress})
	 * — это ровно то, что возвращает {@code MapGenStructure.func_143025_a()},
	 * то есть имя файла данных структуры. Поэтому данные грузятся по имени и
	 * проверяется попадание точки в рамку старта.
	 *
	 * Готовые рамки кэшируются отдельно для каждого объекта мира; кэш
	 * перестраивается при появлении новых стартов структуры. Это не позволяет
	 * переносить рамки из старого мира после перезагрузки или пропускать новые
	 * постройки, сгенерированные позже.
	 */
	public static boolean isInStructure(World world, String structure, int x, int z) {
		if (world == null || structure == null) return false;
		List<int[]> boxes = boxes(world, structure);
		for (int i = 0; i < boxes.size(); i++) {
			int[] box = boxes.get(i);
			// Рамка в формате StructureBoundingBox: minX, minY, minZ, maxX, maxY, maxZ.
			if (x >= box[0] && x <= box[3] && z >= box[2] && z <= box[5]) return true;
		}
		return false;
	}

	/** Рамки всех стартов структуры в этом мире. */
	public static List<int[]> boxes(World world, String structure) {
		if (world == null || structure == null) return Collections.<int[]>emptyList();
		Map<String, CachedBoxes> worldCache = CACHE.get(world);
		if (worldCache == null) {
			worldCache = new HashMap<String, CachedBoxes>();
			CACHE.put(world, worldCache);
		}

		MapGenStructureData data = structureData(world, structure);
		NBTTagCompound tag = data == null ? null : data.func_143041_a();
		int entryCount = tag == null ? 0 : tag.func_150296_c().size();
		CachedBoxes cached = worldCache.get(structure);
		if (cached != null && cached.entryCount == entryCount) return cached.boxes;

		List<int[]> boxes = new ArrayList<int[]>();
		if (tag != null) {
			Iterator<?> keys = tag.func_150296_c().iterator();
			while (keys.hasNext()) {
				Object entryKey = keys.next();
				if (!(entryKey instanceof String)) continue;
				NBTBase entry = tag.getTag((String) entryKey);
				if (!(entry instanceof NBTTagCompound)) continue;
				int[] box = ((NBTTagCompound) entry).getIntArray("BB");
				if (box.length >= 6) boxes.add(box);
			}
		}
		worldCache.put(structure, new CachedBoxes(entryCount, boxes));
		return boxes;
	}

	/**
	 * Сохранённые данные структур для мира. {@code perWorldStorage} общий на
	 * измерение, а имя файла — то же, что у генератора структур, поэтому для
	 * каждого имени структуры данные свои.
	 */
	private static MapGenStructureData structureData(World world, String structure) {
		try {
			return (MapGenStructureData) world.perWorldStorage.loadData(MapGenStructureData.class, structure);
		}
		catch (RuntimeException ignored) {
			// Мир без структур (или нестандартный сейв) — просто нет фона.
			return null;
		}
	}

	/** Кэш рамок: мир (слабая ссылка) -> имя структуры -> данные и число стартов. */
	private static final Map<World, Map<String, CachedBoxes>> CACHE =
		new WeakHashMap<World, Map<String, CachedBoxes>>();

	private static final class CachedBoxes {
		private final int entryCount;
		private final List<int[]> boxes;

		private CachedBoxes(int entryCount, List<int[]> boxes) {
			this.entryCount = entryCount;
			this.boxes = boxes;
		}
	}
}
