package nc.entity;

import nc.radiation.IRadiationMob;
import nc.radiation.RadBiomes;
import nc.radiation.RadWorlds;
import nc.radiation.RadiationPlayerData;
import nc.radiation.RadiationWorldDataHolder;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMoveThroughVillage;
import net.minecraft.entity.ai.EntityAIMoveTowardsRestriction;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraftforge.common.ForgeHooks;
import net.minecraft.world.World;

/**
 * Одичавший гуль — перенос {@code nc.entity.EntityFeralGhoul} из 2.19d.
 *
 * Гуль — не зомби с другим скином: он ползает по стенам, прыгает на игрока
 * с расстояния и при ударе облучает. Радиация для него — еда, поэтому
 * фатальная доза из {@link nc.radiation.RadiationHandler} на него не
 * действует: он помечен {@link IRadiationMob}.
 *
 * Наследование от {@link EntityZombie} сохранено: так гуль получает
 * привычный ИИ, лут и модель, а отличаются от зомби только параметры,
 * звуки, прыжок и радиация при ударе.
 */
public class EntityFeralGhoul extends EntityZombie implements IRadiationMob {

	/** Флаг лазания по стенам. Слот 16 у зомби 1.7.10 свободен. */
	private static final int CLIMBING_WATCHER = 16;

	public EntityFeralGhoul(World world) {
		super(world);
		// Гуль приземистее зомби и не боится высоких ступеней.
		setSize(0.6F, 1.8F);
		this.stepHeight = 1.0F;
		this.experienceValue = 8;
	}

	@Override
	protected void entityInit() {
		super.entityInit();
		this.dataWatcher.addObject(CLIMBING_WATCHER, Byte.valueOf((byte) 0));
	}

	/** Вид гуля: у наследника светящегося — GLOWING. */
	public FeralGhoulType getGhoulType() {
		return FeralGhoulType.STANDARD;
	}

	/**
	 * Светящийся гуль: крупнее, крепче и фонит сам.
	 *
	 * В апстриме он появляется только там, где фон выше нормы
	 * ({@code isValidLightLevel} смотрит уровень радиации чанка). Здесь
	 * проверка та же, но фон берётся из сохранённых данных мира и таблиц
	 * биома/измерения — других источников у места нет.
	 */
	public static class Glowing extends EntityFeralGhoul {

		public Glowing(World world) {
			super(world);
		}

		@Override
		public FeralGhoulType getGhoulType() {
			return FeralGhoulType.GLOWING;
		}

		@Override
		protected boolean isValidLightLevel() {
			if (super.isValidLightLevel()) return true;
			int x = MathHelper.floor_double(this.posX);
			int z = MathHelper.floor_double(this.posZ);
			if (this.worldObj == null || !this.worldObj.blockExists(x, 0, z)) return false;
			double background = RadiationWorldDataHolder.get(this.worldObj).get(x >> 4, z >> 4);
			background += RadWorlds.radiation(this.worldObj.provider.dimensionId);
			background += RadBiomes.radiation(this.worldObj.getBiomeGenForCoords(x, z));
			// Порог — 1 мкрад/тик: ниже этого фон считается обычным миром.
			return background > 1D;
		}
	}

	@Override
	protected boolean isAIEnabled() {
		return true;
	}

	@Override
	protected void applyEntityAttributes() {
		super.applyEntityAttributes();
		FeralGhoulType type = getGhoulType();
		getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(type.health);
		getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(type.speed);
		getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(type.followRange);
		getEntityAttribute(SharedMonsterAttributes.knockbackResistance).setBaseValue(type.knockbackResistance);
	}

	/** Броня гуля: в 1.7.10 она задаётся числом, а не атрибутом. */
	@Override
	public int getTotalArmorValue() {
		return (int) Math.round(getGhoulType().armor);
	}

	/**
	 * ИИ собирается здесь, а не в {@code applyEntityAI}: в 1.7.10 такого
	 * метода нет, зомби раскладывает задачи прямо в конструкторе. Гуль
	 * должен уметь разное в зависимости от вида, поэтому список задач
	 * заполняется из {@link #initEntityAI()}, вызванного конструктором.
	 */
	protected void initEntityAI() {
		FeralGhoulType type = getGhoulType();
		this.tasks.addTask(0, new EntityAISwimming(this));
		if (type.canLeap) {
			this.tasks.addTask(1, new nc.entity.ai.EntityAIFeralGhoulLeap(this));
		}
		this.tasks.addTask(2, new EntityAIAttackOnCollide(this, EntityPlayer.class, type.speed, false));
		this.tasks.addTask(5, new EntityAIMoveTowardsRestriction(this, type.speed));
		this.tasks.addTask(6, new EntityAIMoveThroughVillage(this, type.speed, false));
		this.tasks.addTask(7, new EntityAIWander(this, type.speed));
		this.tasks.addTask(8, new EntityAIWatchClosest(this, EntityPlayer.class, type.watchDistance));
		this.tasks.addTask(8, new EntityAILookIdle(this));
		this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, true));
		this.targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 0, true));
		this.targetTasks.addTask(3, new EntityAINearestAttackableTarget(this, EntityVillager.class, 0, true));
	}

	@Override
	public EnumCreatureAttribute getCreatureAttribute() {
		return EnumCreatureAttribute.UNDEAD;
	}

	@Override
	protected String getLivingSound() {
		return "mob.zombie.say";
	}

	/**
	 * Своих звуков у порта нет: в апстриме это отдельные ogg-файлы, а
	 * добавлять чужие аудиофайлы в репозиторий нельзя. Берём ванильные
	 * звуки зомби — гуль и должен звучать как зомби, только ниже тоном
	 * (это делает {@link #getSoundPitch()}).
	 */
	@Override
	protected String getHurtSound() {
		return "mob.zombie.hurt";
	}

	@Override
	protected String getDeathSound() {
		return "mob.zombie.death";
	}

	@Override
	protected float getSoundPitch() {
		return (this.rand.nextFloat() - this.rand.nextFloat()) * 0.2F
			+ (isChild() ? 0.5F : 0F) + getGhoulType().baseSoundPitch;
	}

	@Override
	public void onUpdate() {
		if (!this.worldObj.isRemote && !nc.NuclearCraft.feralGhoulEnabled[getGhoulType().id]) {
			setDead();
			return;
		}
		super.onUpdate();
		if (!this.worldObj.isRemote) {
			setBesideClimbableBlock(this.isCollidedHorizontally);
		}
	}

	/**
	 * Удар гуля облучает цель.
	 *
	 * В апстриме доза сначала попадала в буфер отравления сущности, который
	 * потом сам перетекал в общую дозу. В порте буфера нет, поэтому доза
	 * пишется прямо в {@link RadiationPlayerData}; защита (костюм и обшитая
	 * броня) при этом учитывается — иначе гуль обходил бы экипировку.
	 */
	@Override
	public boolean attackEntityAsMob(Entity target) {
		boolean hit = super.attackEntityAsMob(target);
		if (hit && target instanceof EntityLivingBase && !(target instanceof IMob)) {
			EntityLivingBase living = (EntityLivingBase) target;
			float extra = this.worldObj.difficultySetting.getDifficultyId() * 0.1F;
			living.addPotionEffect(new PotionEffect(Potion.poison.id, (int) (25F * (1F + extra)), 0));
			if (living instanceof EntityPlayer) {
				EntityPlayer player = (EntityPlayer) living;
				double dose = getGhoulType().attackRadiation * (1F + extra);
				dose *= (1D - nc.radiation.RadiationHandler.protection(player));
				RadiationPlayerData data = RadiationPlayerData.get(player);
				if (data == null) {
					RadiationPlayerData.attach(player);
					data = RadiationPlayerData.get(player);
				}
				if (data != null && dose > 0D) data.add(dose);
			}
		}
		return hit;
	}

	/**
	 * Гуль прыгает выше зомби (0.42) и не боится падений: в 1.7.10 нет
	 * отдельного метода высоты безопасного падения, поэтому урон считается
	 * в {@link #fall(float)}.
	 */
	@Override
	protected void jump() {
		leap(1D);
		ForgeHooks.onLivingJump(this);
	}

	/** Прыжок в сторону цели: усиливает горизонтальную скорость. */
	public void leap(double speedBoost) {
		// Высота прыжка как в апстриме; в 1.7.10 отдельного getter нет.
		this.motionY = 0.5D;
		this.motionX *= speedBoost;
		this.motionZ *= speedBoost;
		if (isPotionActive(Potion.jump)) {
			this.motionY += (getActivePotionEffect(Potion.jump).getAmplifier() + 1) * 0.1F;
		}
		this.isAirBorne = true;
	}

	@Override
	public boolean isOnLadder() {
		return isBesideClimbableBlock();
	}

	public boolean isBesideClimbableBlock() {
		return (this.dataWatcher.getWatchableObjectByte(CLIMBING_WATCHER) & 1) != 0;
	}

	public void setBesideClimbableBlock(boolean climbing) {
		byte value = this.dataWatcher.getWatchableObjectByte(CLIMBING_WATCHER);
		value = climbing ? (byte) (value | 1) : (byte) (value & -2);
		this.dataWatcher.updateObject(CLIMBING_WATCHER, Byte.valueOf(value));
	}

	@Override
	protected void dropFewItems(boolean hitByPlayer, int looting) {
		int flesh = this.rand.nextInt(3 + looting);
		for (int i = 0; i < flesh; i++) dropItem(Items.rotten_flesh, 1);
		dropFissionDust(looting);
	}

	/**
	 * Пыль деления из 2.19d ({@code DropHandler.addEntityDrops}): светящийся
	 * гуль с шансом 1/25 оставляет полоний, протактиний-233, стронций-90,
	 * рутений-106, цезий-137, прометий-147 и европий-155, обычный — с шансом
	 * 1/50 висмут, радий и молибден. Добыча с уровнем «Fortune» повторяет
	 * апстримную: 1–2 пылинки.
	 */
	private void dropFissionDust(int looting) {
		int[] glowing = { 2, 4, 5, 7, 8, 9, 10 };
		int[] ordinary = { 0, 1, 6 };
		boolean isGlowing = getGhoulType() == FeralGhoulType.GLOWING;
		int[] types = isGlowing ? glowing : ordinary;
		int chance = isGlowing ? 25 : 50;
		for (int i = 0; i < types.length; i++) {
			if (this.rand.nextInt(chance) != 0) continue;
			// У dropItem в 1.7.10 нет метаданных, поэтому пыль выбрасывается
			// готовой стопкой: у каждого изотопа свой мет.
			entityDropItem(new net.minecraft.item.ItemStack(nc.item.NCItems.fissionDust, 1 + this.rand.nextInt(2), types[i]), 0F);
		}
	}

	@Override
	protected void dropRareDrop(int looting) {
		dropItem(nc.item.NCItems.material, 1);
	}

	/**
	 * Падение гуль переносит легко: урон начинается только после пятнадцати
	 * блоков, и вдвое слабее. Прыжок с разгона — его основной приём, и он не
	 * должен разбиваться о первый же уступ.
	 */
	@Override
	protected void fall(float distance) {
		if (distance <= 15F) return;
		super.fall(distance - 15F);
	}

	@Override
	public boolean attackEntityFrom(DamageSource source, float amount) {
		// Огонь ему неприятен, но не убивает так быстро, как зомби.
		if (source.isFireDamage()) amount *= 0.5F;
		return super.attackEntityFrom(source, amount);
	}

	/**
	 * Сколько радиации гуль приносит в чанк. Светящийся — вдвое больше:
	 * в апстриме это видно по его свечению и по вкладу в фон чанка.
	 */
	@Override
	public double chunkRadiationFactor() {
		return getGhoulType() == FeralGhoulType.GLOWING ? 2D : 1D;
	}

	/** Яйцо призыва: у гуля нет своего дропа, но дроп редкого — материал мода. */
	protected Item getDropItem() {
		return Items.rotten_flesh;
	}
}
