package nc.update;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

import cpw.mods.fml.common.FMLLog;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.event.ClickEvent;
import net.minecraft.event.HoverEvent;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;

/**
 * Проверка обновлений мода по странице релизов на GitHub.
 *
 * Мод не тянет за собой библиотеку для JSON, поэтому ответ GitHub
 * разбирается простым поиском: у каждого релиза есть поля {@code tag_name} и
 * {@code html_url}, и первого достаточно, чтобы понять, какая версия новее.
 *
 * Проверка идёт в отдельном потоке один раз за запуск. Если сеть недоступна
 * или GitHub ответил ошибкой — ничего не пишется и мод работает как обычно.
 */
public class UpdateChecker {

	/** Список релизов через API GitHub (первый — самый новый). */
	public static final String RELEASES_API = "https://api.github.com/repos/Max-Haswell/Nuclear-Craft/releases";
	/** Страница загрузки, указанная в сообщении об обновлении. */
	public static final String RELEASES_PAGE = "https://github.com/Max-Haswell/Immersive-Engineering/releases";

	/** Версия новее установленной; пусто, если обновлений нет или проверка не удалась. */
	private static volatile String newerVersion = "";
	private static volatile boolean checked = false;
	/** Версия из build.gradle; null — ещё не читали. */
	private static String installedVersion = null;

	/**
	 * Запускает проверку в фоне один раз за процесс. Сервер вызывает этот
	 * метод после полного запуска, клиент — после подключения к одиночному
	 * или сетевому миру; проверка отключается настройкой в конфиге.
	 */
	public static synchronized void start(boolean enabled) {
		if (!enabled || checked) return;
		checked = true;
		final String current = normalise(installedVersion());
		Thread thread = new Thread(new Runnable() {
			public void run() {
				String latest = fetchLatestTag();
				if (latest == null || latest.isEmpty()) return;
				if (compare(normalise(latest), current) > 0) {
					newerVersion = latest;
					FMLLog.getLogger().warn(message());
				}
			}
		}, "NuclearCraft-UpdateChecker");
		thread.setDaemon(true);
		thread.start();
	}

	/**
	 * Версия установленного мода.
	 *
	 * Берём её из {@code nc_version.txt}: автоматическая сборка подставляет туда
	 * номер из тега, поэтому сообщение «у вас …» никогда не расходится с тем,
	 * что игрок реально скачал. Константа в коде — только резерв на случай
	 * запуска из среды разработки, где файла нет.
	 */
	public static String installedVersion() {
		if (installedVersion != null) return installedVersion;
		String read = "";
		InputStream stream = null;
		try {
			stream = UpdateChecker.class.getResourceAsStream("/nc_version.txt");
			if (stream != null) {
				BufferedReader reader = new BufferedReader(new InputStreamReader(stream, "UTF-8"));
				String line = reader.readLine();
				reader.close();
				if (line != null) read = line.trim();
			}
		} catch (Throwable ignored) {
			// Файла нет или он битый — остаётся версия из кода.
		} finally {
			if (stream != null) {
				try { stream.close(); } catch (Throwable ignored) {}
			}
		}
		if (read.isEmpty()) read = nc.NuclearCraft.version;
		installedVersion = read;
		return installedVersion;
	}

	/**
	 * Регистрирует уведомление игроку при входе. Вызывается до запуска
	 * игрового мира; проверка обновлений стартует отдельно в lifecycle-событии.
	 */
	public static void registerHandler() {
		cpw.mods.fml.common.FMLCommonHandler.instance().bus().register(new UpdateNotifier());
	}

	/** Версия новее установленной или пустая строка. */
	public static String getNewerVersion() {
		return newerVersion;
	}

	/**
	 * Текст предупреждения для журнала; пустая строка, если обновлений нет.
	 */
	public static String message() {
		String version = newerVersion;
		if (version == null || version.isEmpty()) return "";
		return "Доступна новая версия NuclearCraft: " + displayVersion(version)
			+ " (у вас " + displayVersion(installedVersion()) + "). Скачать: " + RELEASES_PAGE;
	}

	/** Версия в формате из сообщения, с обязательным префиксом «v». */
	private static String displayVersion(String version) {
		String value = normalise(version);
		return value.isEmpty() ? value : "v" + value;
	}

	/**
	 * Сообщение для чата: ссылка на страницу релизов кликабельна.
	 *
	 * В 1.7.10 текст чата сам по себе не кликабелен и даже не выделяется
	 * мышью, поэтому адрес выносится в отдельную часть с {@link ClickEvent}:
	 * нажатие открывает браузер, а подсказка при наведении дублирует, что
	 * произойдёт. Адрес в тексте всё равно виден целиком — его можно прочитать
	 * или переписать руками.
	 */
	public static ChatComponentText chatMessage() {
		String version = newerVersion;
		ChatComponentText root = new ChatComponentText("");
		root.getChatStyle().setColor(EnumChatFormatting.GOLD);
		root.appendSibling(colored("Доступна новая версия NuclearCraft: ", EnumChatFormatting.YELLOW));
		root.appendSibling(colored(displayVersion(version), EnumChatFormatting.WHITE));
		root.appendSibling(colored(" (у вас " + displayVersion(installedVersion()) + "). Скачать: ", EnumChatFormatting.YELLOW));

		ChatStyle style = new ChatStyle();
		style.setColor(EnumChatFormatting.AQUA);
		style.setUnderlined(Boolean.TRUE);
		style.setChatClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, RELEASES_PAGE));
		style.setChatHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
			new ChatComponentText(EnumChatFormatting.GRAY + "Открыть страницу релизов в браузере")));
		ChatComponentText link = new ChatComponentText(RELEASES_PAGE);
		link.setChatStyle(style);
		root.appendSibling(link);
		return root;
	}

	private static ChatComponentText colored(String text, EnumChatFormatting color) {
		ChatComponentText part = new ChatComponentText(text);
		part.getChatStyle().setColor(color);
		return part;
	}

	/** Отправляет сообщение игроку, если есть новая версия. */
	public static void notifyPlayer(EntityPlayer player) {
		if (player == null) return;
		String version = newerVersion;
		if (version == null || version.isEmpty()) return;
		player.addChatMessage(chatMessage());
	}

	/**
	 * Чтение первого {@code tag_name} из ответа API.
	 *
	 * GitHub отдаёт релизы от новых к старым, поэтому первый тег и есть
	 * последняя версия. Разбор намеренно терпим к формату: ищется подстрока
	 * {@code "tag_name"}, а значение берётся до следующей кавычки.
	 */
	static String fetchLatestTag() {
		HttpURLConnection connection = null;
		try {
			URL url = new URL(RELEASES_API);
			connection = (HttpURLConnection) url.openConnection();
			connection.setConnectTimeout(5000);
			connection.setReadTimeout(5000);
			connection.setRequestProperty("User-Agent", "NuclearCraft-UpdateChecker");
			if (nc.NuclearCraft.updateToken != null && !nc.NuclearCraft.updateToken.trim().isEmpty()) {
				connection.setRequestProperty("Authorization", "token " + nc.NuclearCraft.updateToken.trim());
			}
			connection.setRequestProperty("Accept", "application/vnd.github+json");
			// Без этого прокси и CDN могут отдать закэшированный список релизов,
			// и проверка покажет версию, которой уже нет в актуальном списке.
			connection.setRequestProperty("Cache-Control", "no-cache");
			if (connection.getResponseCode() != 200) return "";
			BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream(), "UTF-8"));
			StringBuilder body = new StringBuilder();
			String line;
			while ((line = reader.readLine()) != null) {
				body.append(line);
				// Первый релиз идёт в начале ответа: больше восьми килобайт не нужно.
				if (body.length() > 8192) break;
			}
			reader.close();
			return parseFirstTag(body.toString());
		} catch (Throwable ignored) {
			// Нет сети, прокси или GitHub недоступен — молча выходим.
			return "";
		} finally {
			if (connection != null) connection.disconnect();
		}
	}

	/** Первый тег из JSON-ответа GitHub. */
	static String parseFirstTag(String json) {
		if (json == null) return "";
		int key = json.indexOf("\"tag_name\"");
		if (key < 0) return "";
		int colon = json.indexOf(':', key);
		if (colon < 0) return "";
		int open = json.indexOf('"', colon);
		if (open < 0) return "";
		int close = json.indexOf('"', open + 1);
		if (close < 0) return "";
		return json.substring(open + 1, close).trim();
	}

	/** Приводит тег к виду без префикса «v». */
	static String normalise(String version) {
		if (version == null) return "";
		version = version.trim();
		if (version.startsWith("v") || version.startsWith("V")) version = version.substring(1);
		return version;
	}

	/**
	 * Сравнение версий по числам: «1.9.120» новее «1.9.99».
	 * Возвращает 1, 0 или -1.
	 */
	static int compare(String a, String b) {
		String[] left = a.split("\\.");
		String[] right = b.split("\\.");
		int length = Math.max(left.length, right.length);
		for (int i = 0; i < length; i++) {
			int x = part(left, i);
			int y = part(right, i);
			if (x != y) return x > y ? 1 : -1;
		}
		return 0;
	}

	private static int part(String[] parts, int index) {
		if (index >= parts.length) return 0;
		try {
			return Integer.parseInt(parts[index].replaceAll("[^0-9]", ""));
		} catch (NumberFormatException e) {
			return 0;
		}
	}
}
