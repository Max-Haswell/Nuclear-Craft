package nc.radiation;

import java.util.List;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;

/**
 * Радиация для мобов — перенос части {@code RadiationHandler} из 2.19d,
 * которая в апстриме обходит сущности загруженных чанков.
 *
 * В 1.12.2 у каждой сущности есть свой уровень радиации и сопротивления;
 * в 1.7.10 — только у игрока. Поэтому для мобов фон считается проще, но по
 * тем же правилам, что и у игрока: место облучает стоящих в нём, у мобов
 * 2.19d есть свой порог и свой набор эффектов.
 *
 * Мобы, помеченные {@link IRadiationMob} (гуль), не облучаются вовсе:
 * радиация для них — среда обитания, а не урон.
 */
public final class RadMobEffects {

	private RadMobEffects() {}

	/**
	 * Накопленная доза моба хранится в его NBT: у мобов нет extended
	 * properties, как у игрока, а заводить отдельный менеджер ради трёх
	 * полей незачем.
	 */
	public static final String NBT_KEY = "ncMobDose";

	/** Порог, после которого мобы начинают получать эффекты. */
	public static final double THRESHOLD = 1000D;
	/** Доза, после которой моб умирает. */
	public static final double LETHAL = 100000D;

	public static double doseOf(EntityLivingBase entity) {
		return entity.getEntityData().getDouble(NBT_KEY);
	}

	/** Обойти всех живых существ мира: раз в секунду этого достаточно. */
	public static void tickWorld(World world) {
		java.util.List<?> entities = world.loadedEntityList;
		for (int i = 0; i < entities.size(); i++) {
			Object entry = entities.get(i);
			if (entry instanceof EntityLivingBase) {
				EntityLivingBase living = (EntityLivingBase) entry;
				if (!living.isEntityAlive()) continue;
				tick(living, world);
			}
		}
	}

	/** Раз в секунду облучить моба фоном его места. */
	public static void tick(EntityLivingBase entity, World world) {
		if (entity instanceof IRadiationMob) return;
		double background = RadiationWorldDataHolder.get(world).get(
			(int) Math.floor(entity.posX) >> 4, (int) Math.floor(entity.posZ) >> 4);
		background += RadWorlds.radiation(world.provider.dimensionId);
		background += RadBiomes.radiation(world.getBiomeGenForCoords(
			(int) Math.floor(entity.posX), (int) Math.floor(entity.posZ)));
		if (background <= 0D) return;
		addDose(entity, background);
	}

	public static void addDose(EntityLivingBase entity, double amount) {
		if (amount <= 0D) return;
		double dose = doseOf(entity) + amount;
		entity.getEntityData().setDouble(NBT_KEY, dose);
		if (dose < THRESHOLD) return;
		List<PotionEffect> effects = RadPotionEffects.effectsFor(dose / 1000D);
		for (int i = 0; i < effects.size(); i++) entity.addPotionEffect(new PotionEffect(effects.get(i)));
		if (dose > LETHAL && entity instanceof EntityMob) {
			entity.attackEntityFrom(nc.handler.RadiationDamageSource.get(), 4F);
		}
	}
}
