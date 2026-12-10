package nc.entity;

/**
 * Два вида гуля — перенос {@code nc.entity.FeralGhoulType} из 2.19d.
 *
 * Обычный гуль — быстрый, но хрупкий; светящийся крупнее, крепче и
 * радиоактивнее, его видно в темноте по свечению. Значения совпадают с
 * апстримом, потому что они подобраны под ванильного зомби 1.12.2, а тот в
 * 1.7.10 устроен так же (20 HP, 0.23 скорости).
 *
 * Радиация атаки (attackRadiation) в 1.12.2 попадает в «буфер отравления»
 * сущности; в порте такого буфера нет, поэтому гуль вешает дозу прямо
 * игроку через {@link nc.radiation.RadiationPlayerData}.
 */
public enum FeralGhoulType {

	STANDARD(0, "feralGhoul", 16D, 4D, 2D, 0.5D, 0.5D, 16D, 15D, true, 16F, 1F),
	GLOWING(1, "glowingGhoul", 32D, 8D, 4D, 0.5D, 0.75D, 32D, 40D, false, 32F, 0F);

	/** Индекс для конфига и регистрации: 0 — обычный, 1 — светящийся. */
	public final int id;
	/** Имя сущности в реестре 1.7.10. */
	public final String name;
	public final double health;
	public final double armor;
	public final double damage;
	public final double speed;
	public final double knockbackResistance;
	public final double followRange;
	/** Сколько мкрад получает цель от одного удара. */
	public final double attackRadiation;
	public final boolean canLeap;
	public final float watchDistance;
	public final float baseSoundPitch;

	FeralGhoulType(int id, String name, double health, double armor, double damage, double speed,
		double knockbackResistance, double followRange, double attackRadiation,
		boolean canLeap, float watchDistance, float baseSoundPitch) {
		this.id = id;
		this.name = name;
		this.health = health;
		this.armor = armor;
		this.damage = damage;
		this.speed = speed;
		this.knockbackResistance = knockbackResistance;
		this.followRange = followRange;
		this.attackRadiation = attackRadiation;
		this.canLeap = canLeap;
		this.watchDistance = watchDistance;
		this.baseSoundPitch = baseSoundPitch;
	}
}
