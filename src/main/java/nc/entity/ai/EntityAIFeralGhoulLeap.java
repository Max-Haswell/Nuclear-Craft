package nc.entity.ai;

import nc.entity.EntityFeralGhoul;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;

/**
 * Прыжок гуля на цель — перенос {@code nc.entity.ai.EntityAIFeralGhoulLeap}.
 *
 * Гуль бросается на игрока с расстояния от 4 до 8 блоков: ближе он просто
 * бьёт, дальше не достанет. Задача срабатывает не каждый тик, а с
 * вероятностью 1/4, чтобы прыжки не выглядели механическими.
 */
public class EntityAIFeralGhoulLeap extends EntityAIBase {

	private final EntityFeralGhoul ghoul;
	private EntityLivingBase leapTarget;

	public EntityAIFeralGhoulLeap(EntityFeralGhoul ghoul) {
		this.ghoul = ghoul;
		// Движение и прыжок: не даёт другим задачам тащить моба в этот момент.
		setMutexBits(5);
	}

	@Override
	public boolean shouldExecute() {
		leapTarget = ghoul.getAttackTarget();
		if (leapTarget == null) return false;
		double distance = ghoul.getDistanceSqToEntity(leapTarget);
		if (distance < 16D || distance > 64D) return false;
		if (!ghoul.onGround) return false;
		return ghoul.getRNG().nextInt(4) == 0;
	}

	@Override
	public boolean continueExecuting() {
		return !ghoul.onGround;
	}

	@Override
	public void startExecuting() {
		ghoul.leap(1.25D);
		ghoul.playSound("mob.zombie.hurt", 1F,
			1F + 0.2F * (ghoul.getRNG().nextFloat() - ghoul.getRNG().nextFloat()));
	}
}
