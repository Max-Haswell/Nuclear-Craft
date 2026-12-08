package nc.radiation;

import java.util.List;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import nc.NuclearCraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

/**
 * Ежесекундный расчёт облучения игроков.
 *
 * В NuclearCraft 2.19d облучённость складывается из трёх частей: что у
 * игрока в инвентаре, что лежит вокруг в мире и что осталось в фоне чанка
 * после аварии. Здесь те же три источника, и они считаются раз в 20 тиков —
 * чаще не нужно, дозы живут в масштабе минут.
 *
 * Дальше доза превращается в эффекты: слабое облучение — тошнота, сильное —
 * голод, слабость и, в конце концов, урон. Лечится радвеем.
 */
public class RadiationHandler {
	
	/** Период пересчёта: раз в секунду. */
	public static final int PERIOD = 20;
	/** Спад загрязнения — раз в минуту, чтобы фон жил часами, а не тиками. */
	public static final int DECAY_PERIOD = 1200;
	/** Доля фона, которая остаётся после одного шага спада. */
	public static final double DECAY_FACTOR = 0.99D;
	
	private int tick;
	
	@SubscribeEvent
	public void onWorldTick(TickEvent.WorldTickEvent event) {
		if (event.phase != TickEvent.Phase.END) return;
		if (event.world.isRemote) return;
		tick++;
		if (tick % DECAY_PERIOD == 0) {
			// Раз в минуту фон «выветривается» на процент.
			RadiationWorldDataHolder.get(event.world).decay(DECAY_FACTOR);
		}
		if (tick % PERIOD != 0) return;
		World world = event.world;
		List<?> players = world.playerEntities;
		for (int i = 0; i < players.size(); i++) {
			Object entry = players.get(i);
			if (entry instanceof EntityPlayer) {
				tickPlayer(world, (EntityPlayer) entry);
			}
		}
	}
	
	private void tickPlayer(World world, EntityPlayer player) {
		RadiationPlayerData data = RadiationPlayerData.get(player);
		if (data == null) {
			RadiationPlayerData.attach(player);
			data = RadiationPlayerData.get(player);
		}
		if (data == null) return;
		
		// Rad-X действует, пока идёт его таймер: доза не набирается, но и
		// защита не бессрочна — она тикает и здесь.
		if (data.radXTicks > 0) {
			data.radXTicks -= PERIOD;
			if (data.radXTicks < 0) data.radXTicks = 0;
			data.exposure = 0D;
			return;
		}
		
		double exposure = background(world, player) + inventory(player);
		data.add(exposure);
		applyEffects(player, data);
	}
	
	/** Фон: загрязнение чанка плюс радиоактивные блоки поблизости. */
	private double background(World world, EntityPlayer player) {
		RadiationWorldData saved = RadiationWorldDataHolder.get(world);
		double value = saved.get(player.chunkCoordX, player.chunkCoordZ);
		
		// Радиоактивные блоки в радиусе пяти блоков вокруг игрока.
		AxisAlignedBB box = AxisAlignedBB.getBoundingBox(
			player.posX - 5D, player.posY - 5D, player.posZ - 5D,
			player.posX + 5D, player.posY + 5D, player.posZ + 5D);
		int x0 = (int) Math.floor(box.minX), x1 = (int) Math.floor(box.maxX);
		int y0 = (int) Math.floor(box.minY), y1 = (int) Math.floor(box.maxY);
		int z0 = (int) Math.floor(box.minZ), z1 = (int) Math.floor(box.maxZ);
		for (int x = x0; x <= x1; x++) {
			for (int y = y0; y <= y1; y++) {
				for (int z = z0; z <= z1; z++) {
					if (world.isAirBlock(x, y, z)) continue;
					double block = RadiationSources.ofBlock(world.getBlock(x, y, z));
					if (block <= 0D) continue;
					double dx = x + 0.5D - player.posX;
					double dy = y + 0.5D - player.posY;
					double dz = z + 0.5D - player.posZ;
					double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
					// Доза падает с расстоянием: вплотную блок опаснее в разы.
					value += block / Math.max(1D, distance * distance);
				}
			}
		}
		return value;
	}
	
	/** Инвентарь игрока: каждый радиоактивный предмет в стаке. */
	private double inventory(EntityPlayer player) {
		double value = 0D;
		for (int i = 0; i < player.inventory.getSizeInventory(); i++) {
			ItemStack stack = player.inventory.getStackInSlot(i);
			if (stack != null) value += RadiationSources.of(stack);
		}
		return value;
	}
	
	/** Доза -> эффекты: чем дольше облучение, тем тяжелее последствия. */
	private void applyEffects(EntityPlayer player, RadiationPlayerData data) {
		double dose = data.dose / 1000D; // мкрад -> «единицы дозы» для порогов
		if (dose < NuclearCraft.radiationHurtThreshold) return;
		
		int duration = PERIOD * 4;
		if (dose > NuclearCraft.radiationLethalThreshold) {
			player.addPotionEffect(new PotionEffect(Potion.weakness.id, duration, 2));
			player.addPotionEffect(new PotionEffect(Potion.hunger.id, duration, 2));
			player.attackEntityFrom(nc.handler.RadiationDamageSource.get(), 
				(float) (2D * (dose / NuclearCraft.radiationLethalThreshold)));
		} else {
			player.addPotionEffect(new PotionEffect(Potion.confusion.id, duration, 0));
			player.addPotionEffect(new PotionEffect(Potion.hunger.id, duration, 0));
		}
	}
}
