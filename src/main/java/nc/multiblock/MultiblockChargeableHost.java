package nc.multiblock;

import net.minecraftforge.common.util.ForgeDirection;

/**
 * Хост проверки корпуса, у которого есть заряд.
 *
 * Мультиблоки-аккумуляторы (энергохранилище, РИТЭГ, батарея) отличаются от
 * реакторов не формой, а тем, что у собранной структуры есть буфер. Сила
 * сигнала компаратора у них считается по доле заряда — в апстриме так же
 * (см. {@code BatteryMultiblock.comparatorStrength}).
 */
public interface MultiblockChargeableHost {

	/** Сила сигнала компаратора: 0..15 по доле заряда. */
	int comparatorStrength();

	/** Отдаёт ли структура энергию в эту сторону. */
	boolean outputsEnergy(ForgeDirection side);
}
