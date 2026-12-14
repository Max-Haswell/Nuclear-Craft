package nc.radiation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;

/**
 * Эффекты радиации по уровням дозы — перенос {@code RadPotionEffects} из 2.19d.
 *
 * В апстриме список задаётся строками вида {@code 1000_weakness@1,wither@2},
 * где число до подчёркивания — порог дозы, а дальше пары «эффект@уровень».
 * Порт берёт те же строки из конфига, чтобы серверные администраторы могли
 * настроить последствия облучения без пересборки мода.
 *
 * Разница только в способе разбора: в 1.7.10 зелья адресуются по числовому
 * id, а не по реестровому имени, поэтому строки содержат id или ванильные
 * имена (`weakness`, `hunger`, `confusion`, `poison`, `wither`,
 * `regeneration`, `slowness`, `mining_fatigue`, `nausea`, `blindness`).
 */
public final class RadPotionEffects {

	private RadPotionEffects() {}

	/** Один порог: доза и набор эффектов. */
	public static final class Entry {
		public final double threshold;
		public final List<PotionEffect> effects;

		Entry(double threshold, List<PotionEffect> effects) {
			this.threshold = threshold;
			this.effects = effects;
		}
	}

	/** Все пороги, отсортированы по возрастанию дозы. */
	private static final List<Entry> ENTRIES = new ArrayList<Entry>();

	private static boolean initialised = false;

	/**
	 * Разбор строк конфига. Вызывается один раз при старте и повторно, если
	 * администратор перезагрузил конфиг командой.
	 */
	public static void init(String[] lines, int duration) {
		ENTRIES.clear();
		if (lines != null) {
			for (int i = 0; i < lines.length; i++) {
				Entry entry = parse(lines[i], duration);
				if (entry != null) ENTRIES.add(entry);
			}
		}
		Collections.sort(ENTRIES, new java.util.Comparator<Entry>() {
			public int compare(Entry a, Entry b) {
				return Double.compare(a.threshold, b.threshold);
			}
		});
		initialised = true;
	}

	/** Эффекты, которые положены при такой дозе: всё, что не выше неё. */
	public static List<PotionEffect> effectsFor(double dose) {
		if (!isFinite(dose) || dose < 0D || !initialised || ENTRIES.isEmpty()) return Collections.emptyList();
		List<PotionEffect> result = new ArrayList<PotionEffect>();
		for (int i = 0; i < ENTRIES.size(); i++) {
			if (ENTRIES.get(i).threshold <= dose) result.addAll(ENTRIES.get(i).effects);
		}
		return result;
	}

	/** Самый высокий порог, который перекрыт дозой (для сообщений в чат). */
	public static double highestThreshold(double dose) {
		if (!isFinite(dose) || dose < 0D) return 0D;
		double best = 0D;
		for (int i = 0; i < ENTRIES.size(); i++) {
			if (ENTRIES.get(i).threshold <= dose) best = ENTRIES.get(i).threshold;
		}
		return best;
	}

	/** Разбор одной строки: {@code 1000_weakness@2,hunger@1}. */
	private static Entry parse(String line, int duration) {
		if (line == null) return null;
		line = line.trim();
		if (line.isEmpty()) return null;
		int cut = line.indexOf('_');
		if (cut <= 0) return null;
		double threshold;
		try {
			threshold = Double.parseDouble(line.substring(0, cut));
		} catch (NumberFormatException e) {
			return null;
		}
		if (!isFinite(threshold) || threshold < 0D) return null;
		String rest = line.substring(cut + 1);
		List<PotionEffect> effects = new ArrayList<PotionEffect>();
		String[] parts = rest.split(",");
		for (int i = 0; i < parts.length; i++) {
			String part = parts[i].trim();
			if (part.isEmpty()) continue;
			String name = part;
			int amplifier = 1;
			int at = part.indexOf('@');
			if (at > 0) {
				name = part.substring(0, at);
				try {
					amplifier = Integer.parseInt(part.substring(at + 1).trim());
				} catch (NumberFormatException ignored) { /* оставляем первый уровень */ }
			}
			Potion potion = potionByName(name.trim());
			if (potion == null) continue;
			effects.add(new PotionEffect(potion.id, modifiedTime(name.trim(), duration, amplifier - 1), Math.max(0, amplifier - 1)));
		}
		return effects.isEmpty() ? null : new Entry(threshold, effects);
	}

	/**
	 * Короткие эффекты нельзя навешивать слишком редко: регенерация и яд
	 * тикают часто, и при большом уровне эффекта длительность должна быть
	 * короче одного периода проверки, иначе они срабатывают не по правилам.
	 */
	private static int modifiedTime(String name, int duration, int amplifier) {
		if (name.equals("regeneration")) return Math.max(duration, 50 >> amplifier);
		if (name.equals("wither")) return Math.max(duration, 40 >> amplifier);
		if (name.equals("poison")) return Math.max(duration, 25 >> amplifier);
		return duration;
	}

	private static boolean isFinite(double value) {
		return !Double.isNaN(value) && !Double.isInfinite(value);
	}

	/** Имя зелья или числовой id — в 1.7.10 реестра имён нет. */
	private static Potion potionByName(String name) {
		if (name == null || name.isEmpty()) return null;
		try {
			int id = Integer.parseInt(name);
			if (id >= 0 && id < Potion.potionTypes.length) return Potion.potionTypes[id];
		} catch (NumberFormatException ignored) { /* не число — ищем по имени */ }
		String key = name;
		if (key.startsWith("minecraft:")) key = key.substring("minecraft:".length());
		if (key.equals("weakness")) return Potion.weakness;
		if (key.equals("hunger")) return Potion.hunger;
		if (key.equals("confusion") || key.equals("nausea")) return Potion.confusion;
		if (key.equals("poison")) return Potion.poison;
		if (key.equals("wither")) return Potion.wither;
		if (key.equals("regeneration")) return Potion.regeneration;
		if (key.equals("slowness")) return Potion.moveSlowdown;
		if (key.equals("mining_fatigue")) return Potion.digSlowdown;
		if (key.equals("blindness")) return Potion.blindness;
		if (key.equals("nausea_effect")) return Potion.confusion;
		return null;
	}
}
