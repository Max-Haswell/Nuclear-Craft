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

	public static final String[] DIAPHRAGM_NAMES = { "sinteredSteel", "polyethersulfone", "zirfon" };
	public static final String[] SIEVE_NAMES = { "steel", "polytetrafluoroethene", "hastelloy" };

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
