package nc.util;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.relauncher.Side;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.StatCollector;

/**
 * Сообщения, которые формируются на сервере, но должны быть на языке игрока.
 *
 * Ловушка 1.7.10: {@link StatCollector} на сервере знает только английский.
 * Если сервер переводит строку сам, игрок с русским клиентом всегда видит
 * английский — {@code ru_RU.lang} тут ни при чём, он читается только на
 * клиенте. Поэтому на сервере мы отдаём не текст, а
 * {@link ChatComponentTranslation} с ключом и аргументами: клиент сам
 * подставит свою строку из своего {@code .lang}. Так работает и одиночная
 * игра, и сервер.
 *
 * Второй помощник — {@link #percent}: в {@code String.format} знак {@code %}
 * служебный, поэтому шаблон «(%s% от смертельной)» даёт
 * «Format error». Экранировать приходится только там, где строку форматирует
 * сам сервер (тултипы), и делает это одна функция.
 */
public final class NCChatSync {
	
	private static Map<String, String> serverRu = null;
	
	private NCChatSync() {}
	
	public static boolean isClient() {
		return FMLCommonHandler.instance().getSide() == Side.CLIENT;
	}
	
	/**
	 * Сообщение с переводом: на клиенте — обычный перевод, на сервере —
	 * компонент с ключом, чтобы перевёл уже клиент игрока.
	 */
	public static net.minecraft.util.IChatComponent message(String key, Object... args) {
		return new ChatComponentTranslation(key, args);
	}
	
	/**
	 * Строка для случаев, когда сервер обязан отдать готовый текст
	 * (например, тултип собирается на клиенте, но данные пришли с сервера).
	 */
	public static String text(String key, Object... args) {
		return StatCollector.translateToLocalFormatted(key, args);
	}
	
	/**
	 * Экранирует одиночные проценты для String.format, оставляя служебные
	 * последовательности вида %s/%d/%f и уже удвоенные %%.
	 */
	public static String percent(String pattern) {
		if (pattern == null) return null;
		StringBuilder out = new StringBuilder(pattern.length() + 8);
		for (int i = 0; i < pattern.length(); i++) {
			char c = pattern.charAt(i);
			if (c != '%') {
				out.append(c);
				continue;
			}
			char next = i + 1 < pattern.length() ? pattern.charAt(i + 1) : 0;
			boolean specifier = next == 's' || next == 'd' || next == 'f' || next == 'b' || next == 'c' || next == 'x' || next == '%';
			if (specifier) {
				out.append('%').append(next);
				i++;
			} else {
				out.append("%%");
			}
		}
		return out.toString();
	}
	
	/**
	 * Запасной путь для оффлайн/серверных случаев: прочитать строку прямо
	 * из ресурсов мода. Ключ ищется в ru_RU, затем в en_US.
	 */
	public static String fromResources(String lang, String key) {
		if (serverRu == null) {
			serverRu = new HashMap<String, String>();
			load(serverRu, "assets/nc/lang/en_US.lang");
			load(serverRu, "assets/nc/lang/ru_RU.lang");
		}
		String value = serverRu.get(key);
		return value == null ? key : value;
	}
	
	private static void load(Map<String, String> into, String path) {
		try {
			InputStream in = NCChatSync.class.getClassLoader().getResourceAsStream(path);
			if (in == null) return;
			BufferedReader reader = new BufferedReader(new InputStreamReader(in, "UTF-8"));
			String line;
			while ((line = reader.readLine()) != null) {
				if (line.isEmpty() || line.charAt(0) == '#') continue;
				int eq = line.indexOf('=');
				if (eq <= 0) continue;
				into.put(line.substring(0, eq).trim(), line.substring(eq + 1));
			}
			reader.close();
		} catch (Exception ignored) {
		}
	}
	
	/** Отправить игроку сообщение с переводом на его языке. */
	public static void send(EntityPlayer player, String key, Object... args) {
		if (player != null) player.addChatMessage(message(key, args));
	}
}
