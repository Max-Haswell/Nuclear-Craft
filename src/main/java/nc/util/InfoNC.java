package nc.util;

import java.util.List;

import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

import org.lwjgl.input.Keyboard;

@SuppressWarnings({ "rawtypes", "unchecked" })
public class InfoNC {
	/** Ключ перевода подсказки «нажмите Shift» */
	public static final String shiftKey = "nc.tooltip.shift";
	
	/** Английский текст на случай, если файл локализации не загрузился */
	public static final String shiftString = "Press Shift for more info";
	
	/** Начало ключей перевода описаний */
	public static final String keyPrefix = "nc.tooltip.";
	
	public static final String[] nul = {" "};
	
	/**
	 * Пометка строки описания как ключа локализации.
	 * Возвращает ключ без изменений: перевод подставляется в момент показа
	 * подсказки, поэтому строки можно готовить где угодно (в конструкторе предмета
	 * и т. п.) — язык игрока на это не влияет.
	 */
	public static String text(String key) {
		return key;
	}
	
	/**
	 * Строка описания с числами: ключ + аргументы подставляются в шаблон из .lang
	 * (например "nc.tooltip.params.base_power_s_rft" + "845" -> "Базовая мощность: 845 RF/t").
	 */
	public static String params(String key, Object... args) {
		String template = StatCollector.translateToLocal(key);
		if (template.equals(key)) return key;
		try {
			return String.format(template, args);
		} catch (Throwable ignored) {
			return template;
		}
	}
	
	public static void shiftInfo(List list) {
		list.add(EnumChatFormatting.ITALIC + StatCollector.translateToLocal(shiftKey));
	}

	public static void info(List list, String line) {
		list.add(EnumChatFormatting.AQUA + translate(line));
	}
	
	public static boolean shift() {
		return Keyboard.isKeyDown(Keyboard.KEY_LSHIFT) || Keyboard.isKeyDown(Keyboard.KEY_RSHIFT);
	}
	
	/**
	 * Переводит строку описания: подставляет перевод вместо ключей nc.tooltip.*,
	 * а если строка задана обычным английским текстом — ищет ключ по самому тексту
	 * (так работали описания до выноса строк в файлы локализации).
	 */
	public static String translate(String line) {
		if (line == null || line.isEmpty()) return line;
		if (line.contains(keyPrefix)) return translateKeys(line);
		String key = keyPrefix + joinedKey(line);
		String translated = StatCollector.translateToLocal(key);
		if (!translated.equals(key)) return translated;
		// Строки с числами (мощность, время, тепло) переводятся по шаблону с %s
		String numKey = paramsKey(line);
		if (numKey != null) {
			numKey = "nc.tooltip.params." + numKey;
			String template = StatCollector.translateToLocal(numKey);
			if (!template.equals(numKey)) {
				String formatted = format(template, line);
				if (formatted != null) return formatted;
			}
		}
		return line;
	}
	
	/** Заменяет в строке все ключи nc.tooltip.* на их переводы. */
	public static String translateKeys(String line) {
		StringBuilder out = new StringBuilder();
		int i = 0;
		while (true) {
			int at = line.indexOf(keyPrefix, i);
			if (at < 0) {
				out.append(line, i, line.length());
				return out.toString();
			}
			out.append(line, i, at);
			int end = at + keyPrefix.length();
			while (end < line.length()) {
				char c = line.charAt(end);
				if ((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9') || c == '_' || c == '.') end++;
				else break;
			}
			String key = line.substring(at, end);
			String translated = StatCollector.translateToLocal(key);
			out.append(translated);
			i = end;
		}
	}
	
	/**
	 * Ключ локализации для строки с числами:
	 * "Base Power: 845 RF/t" -> "base_power_s_rft" (в переводе: "Базовая мощность: %s RF/t").
	 * Возвращает null, если чисел в строке нет.
	 */
	public static String paramsKey(String line) {
		if (line == null || !line.matches(".*\\d.*")) return null;
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < line.length(); i++) {
			char c = line.charAt(i);
			if (c >= '0' && c <= '9') {
				if (i == 0 || !(line.charAt(i - 1) >= '0' && line.charAt(i - 1) <= '9')) sb.append('s');
				continue;
			}
			char l = Character.toLowerCase(c);
			if ((l >= 'a' && l <= 'z')) sb.append(l);
			else if (l == ' ' || l == '-' || l == '_') sb.append('_');
		}
		return sb.toString();
	}
	
	/** Хвост ключа для строки описания: "Ammo for the Pistol." -> ammo_for_the_pistol */
	public static String joinedKey(String line) {
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < line.length(); i++) {
			char c = Character.toLowerCase(line.charAt(i));
			if ((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9')) sb.append(c);
			else if (c == ' ' || c == '-' || c == '_') sb.append('_');
		}
		return sb.toString();
	}
	
	/** Подставляет числа из строки в шаблон с %s. Возвращает null, если не получилось. */
	public static String format(String template, String line) {
		String[] numbers = line.replaceAll("[^0-9]+", " ").trim().split(" ");
		try {
			return String.format(template, (Object[]) numbers);
		} catch (Throwable ignored) {
			return null;
		}
	}
	
	public static void infoList(List list, String... lines) {
		// Сначала пробуем перевод всего описания целиком: ключ
		// nc.tooltip.multi.<весь текст>. Так можно переписать фразу в один
		// аккуратный абзац, даже если в коде она разбита на несколько строк.
		String joined = join(lines);
		if (joined.contains(keyPrefix)) {
			addLines(list, translate(joined));
			return;
		}
		String multiKey = keyPrefix + "multi." + joinedKey(joined);
		String translated = StatCollector.translateToLocal(multiKey);
		if (!translated.equals(multiKey)) {
			addLines(list, translated);
			return;
		}
		// Иначе переводим построчно: у каждого куска текста свой ключ.
		for (int i = 0; i < lines.length; i++) {
			addLines(list, translate(lines[i]));
		}
	}
	
	/** Добавляет в подсказку перевод, разбитый на строки переносом \n. */
	private static void addLines(List list, String text) {
		if (text == null) return;
		String[] parts = text.split("\\n");
		for (int j = 0; j < parts.length; j++) {
			list.add(EnumChatFormatting.AQUA + parts[j]);
		}
	}
	
	public static String join(String... lines) {
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < lines.length; i++) {
			if (i > 0) sb.append(' ');
			sb.append(lines[i]);
		}
		return sb.toString();
	}
	
	public static void infoFull(List list, String... lines) {
		if (lines == nul) return; else {
			if (InfoNC.shift()) {
				InfoNC.infoList(list, lines);
			} else {
				InfoNC.shiftInfo(list);
			}
        }
	}
}
