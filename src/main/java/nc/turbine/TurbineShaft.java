package nc.turbine;

import net.minecraft.block.Block;
import net.minecraft.world.World;

/**
 * Вал турбины: общая часть для контроллера и лопаток.
 *
 * В NuclearCraft 2.19d мультиблок турбины состоит из корпуса, вала и
 * лопаток, насаженных на вал. Контроллер ищет вал, а лопатки на нём
 * раскручиваются. В 1.7.10 у нас нет мультиблочной турбины, поэтому здесь
 * та же идея в масштабе одной машины: контроллер проверяет, что над ним
 * стоит хотя бы один блок лопаток, и сам крутит ротор.
 *
 * Число лопаток влияет на мощность и на скорость вращения — чем длиннее
 * вал, тем больше энергии, но и раскручиваться он дольше.
 */
public final class TurbineShaft {
	
	private TurbineShaft() {}
	
	/** Максимальная длина вала — выше контроллера, как у мультиблока 2.19d. */
	public static final int MAX_LENGTH = 8;
	
	/**
	 * Сколько блоков лопаток стоит над контроллером.
	 * Лопатки идут вверх непрерывной колонной, как вал в мультиблоке.
	 */
	public static int bladeCount(World world, int x, int y, int z, Block blade) {
		int count = 0;
		for (int i = 1; i <= MAX_LENGTH; i++) {
			if (world.getBlock(x, y + i, z) != blade) break;
			count++;
		}
		return count;
	}
	
	/**
	 * Обороты в минуту: у пустого вала ноль, дальше растут до предела.
	 * Формула подобрана так, чтобы один блок лопаток давал заметные 60 RPM,
	 * а полный вал — 480 RPM, как у мультиблока 2.19d.
	 */
	public static int rpm(int blades) {
		return blades <= 0 ? 0 : Math.min(480, blades * 60);
	}
	
	/** Мощность: квадратичный рост от длины вала, как у настоящей турбины. */
	public static int power(int blades) {
		if (blades <= 0) return 0;
		return blades * blades * 20;
	}
	
	/**
	 * Сколько пара турбина прокачивает за тик, мВ.
	 * Длинный вал создаёт большее разрежение, поэтому расход растёт линейно,
	 * а мощность — квадратично: так короткий вал не окупает трубу.
	 */
	public static int steamPerTick(int blades) {
		return blades <= 0 ? 0 : blades * 100;
	}
	
	/** Сколько RF даёт милливедро пара при такой длине вала. */
	public static int rfPerMillibucket(int blades) {
		if (blades <= 0) return 0;
		return 2 * blades;
	}
}
