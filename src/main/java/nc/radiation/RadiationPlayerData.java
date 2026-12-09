package nc.radiation;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.IExtendedEntityProperties;
import net.minecraftforge.event.entity.EntityEvent;

/**
 * Данные игрока по радиации: накопленная доза и время, когда её облучали.
 *
 * В 1.12.2 для таких данных есть capability, а в 1.7.10 их хранят через
 * {@link IExtendedEntityProperties}: объект навешивается на игрока при
 * первом событии и сам пишется в NBT при сохранении.
 *
 * Накопленная доза не уменьшается мгновенно — её снимают лекарства
 * (радвей) или смерть от облучения. Облучённость же считается каждый тик
 * заново по окружению.
 */
public class RadiationPlayerData implements IExtendedEntityProperties {
	
	public static final String TAG = "ncRadiation";
	
	/** Накопленная доза, мкрад. */
	public double dose;
	/** Облучённость в этом тике, мкрад/тик. */
	public double exposure;
	/** Сколько тиков игрок подряд получает дозу — для выбора эффектов. */
	public int ticksExposed;
	/** Остаток действия Rad-X, тиков. Пока > 0, новая доза не набирается. */
	public int radXTicks;
	/** Остаток очистки радвеем замедленного действия, тиков. */
	public int slowCleanTicks;
	
	private final EntityPlayer player;
	
	public RadiationPlayerData(EntityPlayer player) {
		this.player = player;
	}
	
	public static RadiationPlayerData get(EntityPlayer player) {
		return (RadiationPlayerData) player.getExtendedProperties(TAG);
	}
	
	/** Навесить данные на игрока при входе в мир. */
	public static void attach(EntityPlayer player) {
		if (player.getExtendedProperties(TAG) == null) {
			player.registerExtendedProperties(TAG, new RadiationPlayerData(player));
		}
	}
	
	public void saveNBTData(NBTTagCompound compound) {
		NBTTagCompound tag = new NBTTagCompound();
		tag.setDouble("dose", dose);
		tag.setInteger("ticksExposed", ticksExposed);
		tag.setInteger("slowCleanTicks", slowCleanTicks);
		tag.setInteger("radXTicks", radXTicks);
		compound.setTag(TAG, tag);
	}
	
	public void loadNBTData(NBTTagCompound compound) {
		if (!compound.hasKey(TAG)) return;
		NBTTagCompound tag = compound.getCompoundTag(TAG);
		dose = tag.getDouble("dose");
		ticksExposed = tag.getInteger("ticksExposed");
		radXTicks = tag.getInteger("radXTicks");
		slowCleanTicks = tag.getInteger("slowCleanTicks");
	}
	
	public void init(Entity entity, net.minecraft.world.World world) {
		// Данные уже созданы вместе с игроком, инициализировать нечего.
	}
	
	/** Добавить дозу и запомнить облучённость. */
	public void add(double amount) {
		exposure = amount;
		dose += amount;
		if (amount > 0D) {
			ticksExposed++;
		} else {
			ticksExposed = 0;
		}
	}
	
	/** Снять дозу (лекарства, дезактивация). */
	public void remove(double amount) {
		dose = Math.max(0D, dose - amount);
	}
	
	public EntityPlayer player() {
		return player;
	}
	
	/** Навешиваем данные на каждого игрока, который появился в мире. */
	public static class Handler {
		@SubscribeEvent(priority = EventPriority.LOW)
		public void onEntityConstructed(EntityEvent.EntityConstructing event) {
			if (event.entity instanceof EntityPlayer) {
				attach((EntityPlayer) event.entity);
			}
		}
		
		/**
		 * Смерть снимает дозу: в 2.19d облучённый игрок, погибший от радиации,
		 * возрождается «чистым», иначе смерть ничего бы не лечила.
		 */
		@SubscribeEvent
		public void onClone(net.minecraftforge.event.entity.player.PlayerEvent.Clone event) {
			if (!event.wasDeath || !event.entityPlayer.worldObj.getGameRules().getGameRuleBooleanValue("keepInventory")) {
				RadiationPlayerData data = get(event.entityPlayer);
				if (data != null) data.dose = 0D;
			}
		}
	}
}
