package nc.update;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import net.minecraft.entity.player.EntityPlayer;

/**
 * Показывает игроку сообщение о новой версии.
 *
 * Отдельный класс, а не вложенный в {@link UpdateChecker}, потому что
 * {@link PlayerEvent.PlayerLoggedInEvent} существует только на клиенте: на
 * сервере класса события нет, и вложенный обработчик сделал бы весь
 * {@code UpdateChecker} непригодным для выделенного сервера. Здесь
 * обработчик живёт один, а проверка обновлений от него не зависит.
 */
public class UpdateNotifier {

	/**
	 * Отправляет сообщение игроку при входе, если есть новая версия.
	 *
	 * Событие приходит и на сервере, и в одиночной игре; на сервере у игрока
	 * тоже есть чат, поэтому проверять сторону не нужно.
	 */
	@SubscribeEvent
	public void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
		EntityPlayer player = event.player;
		if (player != null) UpdateChecker.notifyPlayer(player);
	}
}
