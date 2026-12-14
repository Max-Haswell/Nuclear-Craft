package nc.radiation;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import net.minecraft.world.biome.BiomeGenBase;

/**
 * Радиация биомов — перенос {@code nc.radiation.RadBiomes} из 2.19d.
 *
 * В апстриме биомы задаются строками {@code имя_доза}, где имя — регистровое
 * имя биома ({@code minecraft:desert}). Здесь та же запись, но имя ищется по
 * реестру 1.7.10 через {@link BiomeGenBase#getBiomeGenArray()}, поэтому подходят и биомы
 * других мод.
 */
public class RadBiomes {

	/** Добавка к фону по биому, мкрад/тик. */
	public static final Map<BiomeGenBase, Double> RAD_MAP = new HashMap<BiomeGenBase, Double>();
	/** Предел облучённости по биому. */
	public static final Map<BiomeGenBase, Double> LIMIT_MAP = new HashMap<BiomeGenBase, Double>();
	/** Измерения, в которых биомы не учитываются. */
	public static final Set<Integer> DIM_BLACKLIST = new HashSet<Integer>();

	public static void init(String[] biomes, String[] limits, String[] blacklist) {
		RAD_MAP.clear();
		LIMIT_MAP.clear();
		DIM_BLACKLIST.clear();
		if (blacklist != null) {
			for (int i = 0; i < blacklist.length; i++) {
				try {
					DIM_BLACKLIST.add(Integer.valueOf(Integer.parseInt(blacklist[i].trim())));
				} catch (NumberFormatException ignored) {
					// В конфиге может оказаться пустая строка — пропускаем.
				}
			}
		}
		read(biomes, RAD_MAP);
		read(limits, LIMIT_MAP);
	}

	private static void read(String[] entries, Map<BiomeGenBase, Double> target) {
		if (entries == null) return;
		for (int i = 0; i < entries.length; i++) {
			String entry = entries[i];
			if (entry == null) continue;
			// Разделитель — последнее подчёркивание: в имени биома их бывает много.
			int split = entry.lastIndexOf('_');
			if (split <= 0) continue;
			BiomeGenBase biome = biomeByName(entry.substring(0, split).trim());
			if (biome == null) continue;
			try {
				double value = Double.parseDouble(entry.substring(split + 1).trim());
				if (!isFinite(value)) continue;
				target.put(biome, Double.valueOf(value));
			} catch (NumberFormatException ignored) {
			}
		}
	}

	/**
	 * Поиск биома по имени. Подходят записи с доменом ({@code minecraft:plains})
	 * и без него ({@code plains}); регистр не важен.
	 */
	public static BiomeGenBase biomeByName(String name) {
		if (name == null || name.isEmpty()) return null;
		String wanted = name.toLowerCase(Locale.ROOT);
		int colon = wanted.indexOf(':');
		if (colon >= 0) wanted = wanted.substring(colon + 1);
		// Реестр биомов 1.7.10 — массив на 256 мест, а не карта имён:
		// getBiomeGenArray() отдаёт его копию без дыр.
		BiomeGenBase[] list = BiomeGenBase.getBiomeGenArray();
		for (int i = 0; i < list.length; i++) {
			BiomeGenBase biome = list[i];
			if (biome == null) continue;
			String key = biome.biomeName;
			if (key == null) continue;
			String normalized = key.toLowerCase(Locale.ROOT);
			int biomeColon = normalized.indexOf(':');
			if (biomeColon >= 0) normalized = normalized.substring(biomeColon + 1);
			if (normalized.equals(wanted)) return biome;
		}
		return null;
	}

	/** Добавка к фону для биома; 0, если биома нет в таблице. */
	public static double radiation(BiomeGenBase biome) {
		Double value = biome == null ? null : RAD_MAP.get(biome);
		return value == null || !isFinite(value.doubleValue()) ? 0D : value.doubleValue();
	}

	/** Предел фона для биома; -1, если предела нет. */
	public static double limit(BiomeGenBase biome) {
		Double value = biome == null ? null : LIMIT_MAP.get(biome);
		return value == null || !isFinite(value.doubleValue()) ? -1D : value.doubleValue();
	}

	private static boolean isFinite(double value) {
		return !Double.isNaN(value) && !Double.isInfinite(value);
	}
}
