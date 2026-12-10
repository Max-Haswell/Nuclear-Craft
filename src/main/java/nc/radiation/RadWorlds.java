package nc.radiation;

import java.util.HashMap;
import java.util.Map;

/**
 * Радиация измерений — перенос {@code nc.radiation.RadWorlds} из 2.19d.
 *
 * В апстриме это две таблицы: сколько радиации добавляет измерение и каков
 * в нём верхний предел. Формат строк один и тот же — {@code id_доза},
 * например {@code -1_0.5} для Нижнего мира.
 *
 * Таблицы заполняются из конфига при запуске; если строк нет, обе пустые и
 * поведение прежнее.
 */
public class RadWorlds {

	/** Добавка к фону по id измерения, мкрад/тик. */
	public static final Map<Integer, Double> RAD_MAP = new HashMap<Integer, Double>();
	/** Предел облучённости по id измерения, мкрад/тик. */
	public static final Map<Integer, Double> LIMIT_MAP = new HashMap<Integer, Double>();

	public static void init(String[] worlds, String[] limits) {
		RAD_MAP.clear();
		LIMIT_MAP.clear();
		if (worlds != null) {
			for (int i = 0; i < worlds.length; i++) {
				String entry = worlds[i];
				if (entry == null) continue;
				int split = entry.indexOf('_');
				if (split <= 0) continue;
				try {
					RAD_MAP.put(Integer.parseInt(entry.substring(0, split).trim()),
						Double.parseDouble(entry.substring(split + 1).trim()));
				} catch (NumberFormatException ignored) {
					// Кривая строка в конфиге не должна ронять запуск.
				}
			}
		}
		if (limits != null) {
			for (int i = 0; i < limits.length; i++) {
				String entry = limits[i];
				if (entry == null) continue;
				int split = entry.indexOf('_');
				if (split <= 0) continue;
				try {
					LIMIT_MAP.put(Integer.parseInt(entry.substring(0, split).trim()),
						Double.parseDouble(entry.substring(split + 1).trim()));
				} catch (NumberFormatException ignored) {
				}
			}
		}
	}

	/**
	 * Есть ли в таблице измерения хоть одна ненулевая доза.
	 *
	 * Нужно вызывающему коду, чтобы зря не считать фон: по умолчанию в
	 * конфиге стоят два измерения с нулём, и это значит «как раньше».
	 */
	public static boolean hasAnyRadiation() {
		for (Double value : RAD_MAP.values()) {
			if (value != null && value.doubleValue() != 0D) return true;
		}
		return false;
	}

	/** Добавка к фону для измерения; 0, если измерения нет в таблице. */
	public static double radiation(int dimension) {
		Double value = RAD_MAP.get(Integer.valueOf(dimension));
		return value == null ? 0D : value.doubleValue();
	}

	/** Предел фона для измерения; -1, если предела нет. */
	public static double limit(int dimension) {
		Double value = LIMIT_MAP.get(Integer.valueOf(dimension));
		return value == null ? -1D : value.doubleValue();
	}
}
