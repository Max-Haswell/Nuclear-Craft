package nc.update;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import net.minecraft.entity.player.EntityPlayer;

/** Показывает обновление игроку при входе, если ответ GitHub уже получен. */
public class UpdateNotifier {

	/** Отправляет сообщение вошедшему игроку, если есть новая версия. */
	@SubscribeEvent
	public void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
		EntityPlayer player = event.player;
		if (player != null) UpdateChecker.notifyPlayer(player);
	}
}
