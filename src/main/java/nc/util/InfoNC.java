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
	
	public static final String[] nul = {""};
	
	public static void shiftInfo(List list) {
		list.add(EnumChatFormatting.ITALIC + StatCollector.translateToLocal(shiftKey));
	}

	public static void info(List list, String line) {
		list.add(EnumChatFormatting.AQUA + line);
	}
	
	public static boolean shift() {
		return Keyboard.isKeyDown(Keyboard.KEY_LSHIFT) || Keyboard.isKeyDown(Keyboard.KEY_RSHIFT);
	}
	
	/**
	 * Переводит строку описания.
	 * В коде описания заданы по-английски; в файлах локализации им соответствуют
	 * ключи вида nc.tooltip.<текст в нижнем регистре без знаков>. Если перевода нет,
	 * возвращается исходный английский текст.
	 */
	public static String translate(String line) {
		if (line == null || line.isEmpty()) return line;
		String translated = StatCollector.translateToLocal(tooltipKey(line));
		if (!translated.equals(tooltipKey(line))) return translated;
		// Строки с числами (мощность, время, тепло) переводятся по шаблону с %s
		String numKey = numberKey(line);
		if (numKey != null) {
			String template = StatCollector.translateToLocal(numKey);
			if (!template.equals(numKey)) {
				String[] numbers = line.replaceAll("[^0-9]+", " ").trim().split(" ");
				try {
					return String.format(template, (Object[]) numbers);
				} catch (Throwable ignored) {
					return line;
				}
			}
		}
		return line;
	}
	
	/**
	 * Ключ локализации для строки с числами:
	 * "Base Power: 845 RF/t" -> "nc.tooltip.params.base_power_s_rf_t" (в переводе: "Базовая мощность: %s RF/t").
	 * Возвращает null, если чисел в строке нет.
	 */
	public static String numberKey(String line) {
		if (line == null || !line.matches(".*\\d.*")) return null;
		StringBuilder sb = new StringBuilder("nc.tooltip.params.");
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
	
	/** Ключ локализации для строки описания: "Ammo for the Pistol." -> nc.tooltip.ammo_for_the_pistol */
	public static String tooltipKey(String line) {
		StringBuilder sb = new StringBuilder("nc.tooltip.");
		for (int i = 0; i < line.length(); i++) {
			char c = Character.toLowerCase(line.charAt(i));
			if ((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9')) sb.append(c);
			else if (c == ' ' || c == '-' || c == '_') sb.append('_');
		}
		return sb.toString();
	}
	
	public static void infoList(List list, String... lines) {
		// Многострочное описание переводим как одно целое (ключ nc.tooltip.multi.<текст>),
		// если для него нет перевода — переводим построчно. Так в русском языке
		// можно собрать описание в один аккуратный абзац.
		if (lines.length > 1) {
			String joined = join(lines);
			String multiKey = "nc.tooltip.multi." + tooltipKey(joined).substring("nc.tooltip.".length());
			String translated = StatCollector.translateToLocal(multiKey);
			if (!translated.equals(multiKey)) {
				list.add(EnumChatFormatting.AQUA + translated);
				return;
			}
		}
		for (int i = 0; i < lines.length; i++) {
			list.add(EnumChatFormatting.AQUA + translate(lines[i]));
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
