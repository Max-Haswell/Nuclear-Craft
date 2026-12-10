package nc.world;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;

/**
 * События измерения «ядерная пустошь» — перенос
 * {@code nc.worldgen.dimension.WastelandEventHandler} из 2.19d.
 *
 * В апстриме обработчик делает три вещи: не даёт спавниться обычным мобам,
 * подсвечивает игроку «пыльную» дымку и раз в N секунд добавляет эффект
 * слабости тем, кто долго находится в пустоши без защиты. Первое и третье
 * здесь, дымка — дело клиента и уже включена в провайдере мира
 * ({@code doesXZShowFog}).
 *
 * Урон от радиации отдельно не наносится: им занимается RadiationHandler,
 * а этот обработчик добавляет только «физическую» слабость пустоши.
 */
public class WastelandEventHandler {

	/** Как часто проверять игроков, тиков. */
	private static final int PERIOD = 200;
	/** После скольких проверок подряд наступает слабость. */
	private static final int GRACE = 3;

	/** Сколько проверок подряд игрок провёл в пустоши (по имени). */
	private final java.util.Map<String, Integer> exposure = new java.util.HashMap<String, Integer>();

	@SubscribeEvent
	public void onPlayerTick(TickEvent.PlayerTickEvent event) {
		if (event.phase != TickEvent.Phase.END) return;
		EntityPlayer player = event.player;
		if (player == null || player.worldObj == null || player.worldObj.isRemote) return;
		World world = player.worldObj;
		if (world.provider.dimensionId != NCWorlds.WASTELAND_ID) {
			// Вернулся в обычный мир — счётчик сбрасываем, иначе слабость
			// «догоняла» бы игрока уже после возвращения.
			if (exposure.remove(player.getCommandSenderName()) != null) return;
			return;
		}
		if (world.getTotalWorldTime() % PERIOD != 0) return;
		String name = player.getCommandSenderName();
		Integer previous = exposure.get(name);
		int count = previous == null ? 1 : previous.intValue() + 1;
		exposure.put(name, Integer.valueOf(count));
		if (count < GRACE) return;
		// Слабость I на 10 секунд: пустошь «давит» на незащищённого игрока.
		player.addPotionEffect(new PotionEffect(Potion.weakness.id, PERIOD, 0, true));
	}

	/** Сбрасывает накопленную «экспозицию» — при выходе игрока из мира. */
	public void forget(String name) {
		exposure.remove(name);
	}
}
