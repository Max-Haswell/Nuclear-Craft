package nc.util;

import cofh.api.energy.EnergyStorage;

/**
 * Общие расчёты для мультиблоков-аккумуляторов.
 *
 * Три машины (энергохранилище, РИТЭГ и батарея) считают одно и то же: силу
 * сигнала компаратора по доле заряда и «сколько влезет за тик». Дублировать
 * формулу в трёх тайлах смысла нет, тем более что её легко разойтись в
 * мелочи — например, округлять вниз в одном месте и вверх в другом.
 */
public final class MultiblockEnergy {

	private MultiblockEnergy() {}

	/** Сила сигнала компаратора: 0 при пустом буфере, 15 при полном. */
	public static int comparatorStrength(EnergyStorage storage) {
		if (storage == null) return 0;
		int max = storage.getMaxEnergyStored();
		if (max <= 0) return 0;
		long stored = storage.getEnergyStored();
		if (stored <= 0) return 0;
		if (stored >= max) return 15;
		return (int) Math.floor(15D * stored / max);
	}

	/** Сколько энергии можно принять за один тик, не больше свободного места. */
	public static int roomFor(EnergyStorage storage, int perTick) {
		if (storage == null || perTick <= 0) return 0;
		int room = storage.getMaxEnergyStored() - storage.getEnergyStored();
		if (room < 0) return 0;
		return Math.min(perTick, room);
	}

	/** Пересоздаёт буфер под новую ёмкость, сохраняя заряд (но не больше нового потолка). */
	public static EnergyStorage resize(EnergyStorage storage, int capacity, int transfer) {
		int keep = storage == null ? 0 : Math.min(storage.getEnergyStored(), capacity);
		EnergyStorage resized = new EnergyStorage(Math.max(0, capacity), Math.max(0, transfer));
		if (keep > 0) resized.setEnergyStored(keep);
		return resized;
	}
}
