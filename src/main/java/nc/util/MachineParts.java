package nc.util;

import nc.block.NCBlocks;
import net.minecraft.block.Block;

/**
 * Таблицы диафрагм и ситовых сборок из 2.19d.
 *
 * В апстриме это два предмета-метаданных ({@code machine_diaphragm},
 * {@code machine_sieve_assembly}), а «эффективность» и «коэффициент
 * контакта» лежат в конфиге отдельными массивами. В порте оба блока — части
 * больших машин, а числа собраны здесь, чтобы тайл и подсказка брали одно и
 * то же значение.
 *
 * Порядок вариантов: стальная, полиэфирсульфоновая и цирфоновая диафрагма;
 * стальная, фторопластовая и хастеллоевая ситовая сборка.
 */
public final class MachineParts {

	private MachineParts() {}

	/** Множители эффективности диафрагм: сталь, ПЭС, цирфон. */
	public static final double[] DIAPHRAGM_EFFICIENCY = { 0.8D, 0.9D, 1D };
	/** Коэффициенты контакта диафрагм. */
	public static final double[] DIAPHRAGM_CONTACT = { 1D, 1.5D, 2D };
	/** Множители эффективности ситовых сборок: сталь, ПТФЭ, хастеллой. */
	public static final double[] SIEVE_EFFICIENCY = { 0.8D, 0.9D, 1D };

	/**
	 * Катоды и аноды большого электролизёра: в апстриме это
	 * {@code machine_cathode_efficiency} и {@code machine_anode_efficiency} —
	 * списки вида «блок@эффективность», а скорость считается как
	 * произведение эффективности катода и анода. Здесь те же числа для
	 * трёх вариантов каждого электрода.
	 */
	public static final double[] CATHODE_EFFICIENCY = { 0.6D, 0.8D, 1D };
	public static final double[] ANODE_EFFICIENCY = { 0.6D, 0.8D, 1D };

	public static final String[] DIAPHRAGM_NAMES = { "sinteredSteel", "polyethersulfone", "zirfon" };
	public static final String[] SIEVE_NAMES = { "steel", "polytetrafluoroethene", "hastelloy" };
	/**
	 * Нагреватели солевого реактора: скорость охлаждения по материалу —
	 * первые шесть чисел апстримного {@code fission_heater_cooling_rate}
	 * (standard 55, iron 50, redstone 85, quartz 80, obsidian 70, glowstone 90).
	 */
	public static final double[] HEATER_COOLING = { 55D, 50D, 85D, 80D, 70D, 90D };
	public static final String[] HEATER_NAMES = { "standard", "iron", "redstone", "quartz", "obsidian", "glowstone" };

	public static final String[] CATHODE_NAMES = { "cathode_iron", "cathode_steel", "cathode_zirconium" };
	public static final String[] ANODE_NAMES = { "anode_copper", "anode_tin", "anode_tinsilver" };

	/** Блок по метаданным или null, если вариант неизвестен. */
	public static Block diaphragm(int meta) {
		switch (meta & 3) {
			case 0: return NCBlocks.machineDiaphragmSinteredSteel;
			case 1: return NCBlocks.machineDiaphragmPolyethersulfone;
			case 2: return NCBlocks.machineDiaphragmZirfon;
			default: return null;
		}
	}

	public static Block sieve(int meta) {
		switch (meta & 3) {
			case 0: return NCBlocks.machineSieveAssemblySteel;
			case 1: return NCBlocks.machineSieveAssemblyPolytetrafluoroethene;
			case 2: return NCBlocks.machineSieveAssemblyHastelloy;
			default: return null;
		}
	}

	/** Блоки катодов и анодов: по три варианта, вариант — метаданные. */
	public static Block cathodes() { return NCBlocks.electrolyserCathode; }

	public static Block anodes() { return NCBlocks.electrolyserAnode; }

	/** Индекс варианта диафрагмы или -1. */
	public static int diaphragmIndex(Block block) {
		for (int i = 0; i < 3; i++) if (diaphragm(i) == block) return i;
		return -1;
	}

	/** Индекс варианта ситовой сборки или -1. */
	public static int sieveIndex(Block block) {
		for (int i = 0; i < 3; i++) if (sieve(i) == block) return i;
		return -1;
	}

	/**
	 * Эффективность лучшего катода и лучшего анода: произведение этих чисел
	 * входит в скорость электролизёра. Если электродов какого-то вида нет,
	 * множитель этого вида считается единичным — машина работает и без них,
	 * но медленнее, чем с платиновым анодом и циркониевым катодом.
	 */
	public static double bestCathodeEfficiency(int[] counts) {
		return best(counts, CATHODE_EFFICIENCY);
	}

	public static double bestAnodeEfficiency(int[] counts) {
		return best(counts, ANODE_EFFICIENCY);
	}

	private static double best(int[] counts, double[] efficiency) {
		double best = 1D;
		for (int i = 0; i < counts.length && i < efficiency.length; i++) {
			if (counts[i] > 0) best = Math.max(best, efficiency[i]);
		}
		return best;
	}

	/** Скорость охлаждения нагревателя по метаданным (standard, если мета вне таблицы). */
	public static double heaterCooling(int meta) {
		if (meta < 0 || meta >= HEATER_COOLING.length) return HEATER_COOLING[0];
		return HEATER_COOLING[meta];
	}

	/** Лучшая из найденных диафрагм даёт множитель эффективности (1.0, если их нет). */
	public static double bestDiaphragmEfficiency(int[] counts) {
		double best = 1D;
		for (int i = 0; i < counts.length && i < DIAPHRAGM_EFFICIENCY.length; i++) {
			if (counts[i] > 0) best = Math.max(best, DIAPHRAGM_EFFICIENCY[i]);
		}
		return best;
	}

	public static double bestSieveEfficiency(int[] counts) {
		double best = 1D;
		for (int i = 0; i < counts.length && i < SIEVE_EFFICIENCY.length; i++) {
			if (counts[i] > 0) best = Math.max(best, SIEVE_EFFICIENCY[i]);
		}
		return best;
	}
}
