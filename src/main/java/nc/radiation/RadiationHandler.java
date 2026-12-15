package nc.radiation;

import java.util.List;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import nc.NuclearCraft;
import nc.block.NCBlocks;
import nc.block.multiblock.BlockSolidFissionCell;
import nc.tile.machine.TileCrystallizer;
import nc.tile.multiblock.TilePebbleFissionChamber;
import nc.tile.multiblock.TileSolidFission;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import nc.radiation.RadPotionEffects;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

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
	
	/** Генератор для мутаций блоков: свой, чтобы не мешать мировому. */
	private final java.util.Random mutationRand = new java.util.Random();
	
	@SubscribeEvent
	public void onWorldTick(TickEvent.WorldTickEvent event) {
		if (event.phase != TickEvent.Phase.END) return;
		World world = event.world;
		if (world == null || world.isRemote) return;
		// WorldTickEvent fires once for every dimension. A handler-wide counter
		// makes each dimension tick faster/slower as worlds are loaded; use this
		// world's own clock so radiation rates stay stable per dimension.
		long worldTime = world.getTotalWorldTime();
		if (worldTime > 0L && worldTime % DECAY_PERIOD == 0L) {
			// Раз в минуту фон «выветривается» на процент.
			RadiationWorldDataHolder.get(world).decay(DECAY_FACTOR);
		}
		if (worldTime <= 0L || worldTime % PERIOD != 0L) return;
		List<?> players = world.playerEntities;
		for (int i = 0; i < players.size(); i++) {
			Object entry = players.get(i);
			if (entry instanceof EntityPlayer) {
				tickPlayer(world, (EntityPlayer) entry);
			}
		}
		// Мобы тоже копят дозу от места: в апстриме для них отдельный проход
		// по сущностям чанка, здесь — по загруженным сущностям мира.
		RadMobEffects.tickWorld(world);
	}
	
	private void tickPlayer(World world, EntityPlayer player) {
		RadiationPlayerData data = RadiationPlayerData.get(player);
		if (data == null) {
			RadiationPlayerData.attach(player);
			data = RadiationPlayerData.get(player);
		}
		if (data == null) return;
		if (!isFinite(data.dose) || data.dose < 0D) data.dose = 0D;
		
		// Радвей замедленного действия снимает дозу понемногу каждый период,
		// пока идёт его таймер. Обычный радвей снимает дозу сразу при приёме.
		if (data.slowCleanTicks > 0) {
			int step = Math.min(data.slowCleanTicks, PERIOD);
			data.remove(nc.item.ItemRadAwaySlow.RATE * step);
			data.slowCleanTicks -= step;
			if (data.slowCleanTicks < 0) data.slowCleanTicks = 0;
		}
		
		// Rad-X действует, пока идёт его таймер: доза не набирается, но и
		// защита не бессрочна — она тикает и здесь.
		if (data.radXTicks > 0) {
			data.radXTicks -= PERIOD;
			if (data.radXTicks < 0) data.radXTicks = 0;
			data.exposure = 0D;
			// Rad-X blocks new exposure, not the effects of a dose already
			// accumulated. Keep applying effects and lethal damage while protected.
			applyEffects(player, data);
			return;
		}
		
		double exposure = (background(world, player) + inventory(player)) * (1D - protection(player));
		if (!isFinite(exposure) || exposure < 0D) exposure = 0D;
		data.add(exposure);
		chargeBadges(player, exposure);
		applyEffects(player, data);
		// Сильное облучение портит растительность вокруг игрока: в апстриме
		// это отдельная таблица мутаций блоков, здесь — её перенос.
		if (exposure > NuclearCraft.radiationHurtThreshold) mutateAround(world, player, exposure);
	}
	
	/**
	 * Фон: загрязнение чанка, добавка измерения и биома плюс радиоактивные
	 * блоки и активные тайловые источники поблизости.
	 *
	 * Добавки измерения и биома — перенос {@link RadWorlds} и
	 * {@link RadBiomes} из 2.19d: там радиация задаётся не только аварией, но
	 * и самим местом. Обе таблицы необязательные: если в конфиге пусто, фон
	 * считается как раньше.
	 */
	private double background(World world, EntityPlayer player) {
		RadiationWorldData saved = RadiationWorldDataHolder.get(world);
		double value = saved.get(player.chunkCoordX, player.chunkCoordZ);
		value += RadWorlds.radiation(world.provider.dimensionId);
		value += structureBackground(world, player);
		if (!RadBiomes.DIM_BLACKLIST.contains(Integer.valueOf(world.provider.dimensionId))) {
			BiomeGenBase biome = world.getBiomeGenForCoords(
				(int) Math.floor(player.posX), (int) Math.floor(player.posZ));
			value += RadBiomes.radiation(biome);
			// Пределы фона по биому и измерению: как radiation_chunk_limit в
			// 2.19d, выше заданного фон в этом месте не поднимается.
			double biomeLimit = RadBiomes.limit(biome);
			if (biomeLimit >= 0D) value = Math.min(value, biomeLimit);
		}
		double worldLimit = RadWorlds.limit(world.provider.dimensionId);
		if (worldLimit >= 0D) value = Math.min(value, worldLimit);
		
		if (!NuclearCraft.radiationCheckBlocks && !NuclearCraft.radiationCheckTileEntities) return value;
		// Блоки и активные радиоактивные тайлы в радиусе пяти блоков вокруг игрока.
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
					net.minecraft.block.Block sourceBlock = world.getBlock(x, y, z);
					double block = NuclearCraft.radiationCheckBlocks
						? RadiationSources.ofBlock(sourceBlock, world.getBlockMetadata(x, y, z)) : 0D;
					if (NuclearCraft.radiationCheckTileEntities) {
						if (sourceBlock instanceof BlockSolidFissionCell) {
							block += TileSolidFission.activeRadiationAt(world, x, y, z);
						}
						if (sourceBlock == NCBlocks.pebbleFissionChamber
								|| sourceBlock == NCBlocks.crystallizerIdle
								|| sourceBlock == NCBlocks.crystallizerActive) {
							TileEntity tile = world.getTileEntity(x, y, z);
							if (tile instanceof TilePebbleFissionChamber) {
								block += ((TilePebbleFissionChamber) tile).activeRadiationLevel();
							} else if (tile instanceof TileCrystallizer) {
								block += ((TileCrystallizer) tile).activeRecipeRadiation();
							}
						}
					}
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
	
	/**
	 * Фон от структур — перенос {@code RadStructures} из 2.19d.
	 *
	 * В апстриме это делается для случайной точки чанка раз в несколько
	 * тиков; здесь точка одна и та же — сам игрок. Так проверка честно
	 * отвечает на вопрос «стоит ли игрок внутри структуры», а не «попала ли
	 * случайная точка чанка в структуру», и не требует обхода чанков.
	 */
	private double structureBackground(World world, EntityPlayer player) {
		return RadStructures.radiationAt(world,
			(int) Math.floor(player.posX), (int) Math.floor(player.posZ));
	}

	private static boolean isFinite(double value) {
		return !Double.isNaN(value) && !Double.isInfinite(value);
	}

	/**
	 * Суммарная защита от радиации, 0..1.
	 *
	 * Складываются три вещи: каждая надетая часть костюма химзащиты (по
	 * {@link nc.item.armour.HazmatArmour#PROTECTION_PER_PIECE}), стойкость,
	 * записанная в NBT брони обшивом экраном ({@link RadArmor}) и сам экран,
	 * надетый в нагрудный слот — он надевается поверх костюма и потому
	 * считается отдельно.
	 *
	 * Верхний предел 0.9 — как в 2.19d: полной неуязвимости от радиации
	 * не бывает, последние проценты всегда остаются.
	 */
	public static double protection(EntityPlayer player) {
		double value = RadArmor.resistanceOf(player);
		for (int slot = 0; slot < 4; slot++) {
			ItemStack stack = player.inventory.armorInventory[slot];
			if (stack != null && stack.getItem() instanceof nc.item.armour.HazmatArmour) {
				value += nc.item.armour.HazmatArmour.PROTECTION_PER_PIECE;
			}
		}
		return Math.min(0.9D, value);
	}
	
	/**
	 * Значки радиации в инвентаре понемногу копят дозу игрока: значок нужен,
	 * чтобы потом узнать, что тебя облучило, не таская счётчик в руке.
	 */
	private void chargeBadges(EntityPlayer player, double exposure) {
		if (exposure <= 0D) return;
		for (int i = 0; i < player.inventory.getSizeInventory(); i++) {
			ItemStack stack = player.inventory.getStackInSlot(i);
			if (stack != null && stack.getItem() instanceof nc.item.ItemRadiationBadge) {
				((nc.item.ItemRadiationBadge) stack.getItem()).absorb(stack, player);
			}
		}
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
	
	/**
	 * Мутации блоков вокруг игрока.
	 *
	 * Проверяются несколько случайных блоков в радиусе трёх, а не весь куб:
	 * таблица мутаций задумана как постепенное увядание, а полный обход
	 * каждой секунды съедал бы тик. Чем выше облучение, тем больше попыток.
	 */
	private void mutateAround(World world, EntityPlayer player, double exposure) {
		int attempts = 1 + (int) Math.min(4D, exposure / 1000D);
		int px = (int) Math.floor(player.posX);
		int py = (int) Math.floor(player.posY);
		int pz = (int) Math.floor(player.posZ);
		for (int i = 0; i < attempts; i++) {
			int x = px + mutationRand.nextInt(7) - 3;
			int y = py + mutationRand.nextInt(5) - 2;
			int z = pz + mutationRand.nextInt(7) - 3;
			RadBlockEffects.tryMutate(world, x, y, z, mutationRand);
		}
	}

	/** Доза -> эффекты: чем дольше облучение, тем тяжелее последствия. */
	private void applyEffects(EntityPlayer player, RadiationPlayerData data) {
		// dose, config thresholds, and RadPotionEffects entries are all in μrad.
		double dose = data.dose;
		if (dose < NuclearCraft.radiationHurtThreshold) return;
		
		int duration = PERIOD * 4;
		// Эффекты по порогам из конфига: тот же список, что в 2.19d, только
		// зелья адресуются по id 1.7.10 (см. RadPotionEffects).
		List<PotionEffect> effects = RadPotionEffects.effectsFor(dose);
		for (int i = 0; i < effects.size(); i++) player.addPotionEffect(new PotionEffect(effects.get(i)));
		if (dose > NuclearCraft.radiationLethalThreshold) {
			player.attackEntityFrom(nc.handler.RadiationDamageSource.get(), 
				(float) (2D * (dose / NuclearCraft.radiationLethalThreshold)));
		}
	}
}
