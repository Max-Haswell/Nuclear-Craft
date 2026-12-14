package nc.radiation;

import java.util.List;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

/**
 * Радиация для мобов — перенос части {@code RadiationHandler} из 2.19d,
 * которая в апстриме обходит сущности загруженных чанков.
 *
 * В 1.12.2 у каждой сущности есть свой уровень радиации и сопротивления;
 * в 1.7.10 — только у игрока. Поэтому для мобов фон считается проще, но по
 * тем же правилам измерения, биома и структуры, что и для игрока.
 *
 * Мобы, помеченные {@link IRadiationMob} (гуль), не облучаются вовсе:
 * радиация для них — среда обитания, а не урон. Игроки исключены, поскольку
 * их доза, Rad-X и защита уже обрабатываются {@link RadiationHandler}.
 */
public final class RadMobEffects {

	private RadMobEffects() {}

	/**
	 * Накопленная доза моба хранится в его NBT: у мобов нет extended
	 * properties, как у игрока, а заводить отдельный менеджер ради трёх
	 * полей незачем.
	 */
	public static final String NBT_KEY = "ncMobDose";

	public static double doseOf(EntityLivingBase entity) {
		if (entity == null) return 0D;
		double dose = entity.getEntityData().getDouble(NBT_KEY);
		return isFinite(dose) && dose > 0D ? dose : 0D;
	}

	/** Обойти всех живых существ мира: раз в секунду этого достаточно. */
	public static void tickWorld(World world) {
		if (world == null) return;
		List<?> entities = world.loadedEntityList;
		for (int i = 0; i < entities.size(); i++) {
			Object entry = entities.get(i);
			if (entry instanceof EntityLivingBase && !(entry instanceof EntityPlayer)) {
				EntityLivingBase living = (EntityLivingBase) entry;
				if (living.isEntityAlive()) tick(living, world);
			}
		}
	}

	/** Раз в секунду облучить моба фоном его места. */
	public static void tick(EntityLivingBase entity, World world) {
		if (entity == null || world == null || entity instanceof EntityPlayer || entity instanceof IRadiationMob) return;
		int x = (int) Math.floor(entity.posX);
		int z = (int) Math.floor(entity.posZ);
		int dimension = world.provider.dimensionId;
		double background = RadiationWorldDataHolder.get(world).get(x >> 4, z >> 4);
		background += RadWorlds.radiation(dimension);
		background += RadStructures.radiationAt(world, x, z);

		if (!RadBiomes.DIM_BLACKLIST.contains(Integer.valueOf(dimension))) {
			BiomeGenBase biome = world.getBiomeGenForCoords(x, z);
			background += RadBiomes.radiation(biome);
			double biomeLimit = RadBiomes.limit(biome);
			if (biomeLimit >= 0D) background = Math.min(background, biomeLimit);
		}
		double worldLimit = RadWorlds.limit(dimension);
		if (worldLimit >= 0D) background = Math.min(background, worldLimit);
		if (!isFinite(background) || background <= 0D) return;
		addDose(entity, background);
	}

	public static void addDose(EntityLivingBase entity, double amount) {
		if (entity == null || entity instanceof EntityPlayer || !isFinite(amount) || amount <= 0D) return;
		double dose = doseOf(entity);
		dose = amount > Double.MAX_VALUE - dose ? Double.MAX_VALUE : dose + amount;
		entity.getEntityData().setDouble(NBT_KEY, dose);
		// Mob dose uses the same μrad scale and configurable thresholds as players.
		if (dose < nc.NuclearCraft.radiationHurtThreshold) return;
		List<PotionEffect> effects = RadPotionEffects.effectsFor(dose);
		for (int i = 0; i < effects.size(); i++) entity.addPotionEffect(new PotionEffect(effects.get(i)));
		if (dose > nc.NuclearCraft.radiationLethalThreshold && entity instanceof EntityMob) {
			entity.attackEntityFrom(nc.handler.RadiationDamageSource.get(), 4F);
		}
	}

	private static boolean isFinite(double value) {
		return !Double.isNaN(value) && !Double.isInfinite(value);
	}
}
