package nc.tile.internal.heat;

import net.minecraft.nbt.NBTTagCompound;

/**
 * Буфер тепла мультиблока — перенос {@code nc.tile.internal.heat.HeatBuffer}
 * из 2.19d.
 *
 * В апстриме тепло живёт отдельно от энергии: солевой реактор греет
 * теплоноситель, теплообменник снимает тепло в пар, конденсатор и турбина
 * охлаждают контур. Значения там {@code long}, потому что на больших
 * мультиблоках тепло измеряется десятками миллионов единиц.
 *
 * В порте так же: {@code heatStored} и {@code heatCapacity} — long, а не
 * int, чтобы большие реакторы не упирались в переполнение.
 *
 * Хранение в NBT повторяет апстрим: вложенный тег {@code heatStorage} с
 * ключами {@code Heat} и {@code Capacity}. Поэтому мир, где реактор уже стоял,
 * читается без пересчёта, а сами значения при обновлении не теряются.
 */
public class HeatBuffer {

	/** Сколько тепла накоплено. */
	public long heatStored;
	/** Сколько тепла буфер вмещает. */
	public long heatCapacity;

	public HeatBuffer(long capacity) {
		this.heatCapacity = capacity;
	}

	/** Температура в процентах от ёмкости — по ней считается КПД. */
	public double getTemperature() {
		return heatCapacity <= 0 ? 0D : (double) heatStored / (double) heatCapacity;
	}

	public boolean isFull() {
		return heatStored >= heatCapacity;
	}

	public boolean isEmpty() {
		return heatStored <= 0;
	}

	/** Забрать тепло; возвращает, сколько удалось снять. */
	public long removeHeat(long heat, boolean simulated) {
		long removed = Math.min(heatStored, Math.max(0L, heat));
		if (!simulated) heatStored -= removed;
		return removed;
	}

	/** Принять тепло; возвращает, сколько поместилось. */
	public long addHeat(long heat, boolean simulated) {
		long added = Math.min(heatCapacity - heatStored, Math.max(0L, heat));
		if (!simulated) heatStored += added;
		return added;
	}

	public long getHeatStored() {
		return heatStored;
	}

	public long getHeatCapacity() {
		return heatCapacity;
	}

	public void changeHeatStored(long heat) {
		setHeatStored(heatStored + heat);
	}

	public void setHeatStored(long heat) {
		heatStored = heat;
		if (heatStored > heatCapacity) heatStored = heatCapacity;
		else if (heatStored < 0) heatStored = 0;
	}

	public void setHeatCapacity(long newCapacity) {
		if (newCapacity == heatCapacity || newCapacity <= 0) return;
		heatCapacity = newCapacity;
		if (newCapacity < heatStored) setHeatStored(newCapacity);
	}

	// --- сохранение -------------------------------------------------------

	public NBTTagCompound writeToNBT(NBTTagCompound nbt) {
		if (heatStored < 0) heatStored = 0;
		nbt.setLong("Heat", heatStored);
		nbt.setLong("Capacity", heatCapacity);
		return nbt;
	}

	/** Как в апстриме: буфер лежит вложенным тегом {@code heatStorage}. */
	public final NBTTagCompound writeAll(NBTTagCompound nbt) {
		NBTTagCompound heatTag = new NBTTagCompound();
		writeToNBT(heatTag);
		nbt.setTag("heatStorage", heatTag);
		return nbt;
	}

	public HeatBuffer readFromNBT(NBTTagCompound nbt) {
		heatStored = nbt.getLong("Heat");
		// Если ёмкости в теге нет (старый мир), оставляем текущую.
		long capacity = nbt.getLong("Capacity");
		if (capacity > 0) heatCapacity = capacity;
		if (heatStored > heatCapacity) heatStored = heatCapacity;
		if (heatStored < 0) heatStored = 0;
		return this;
	}

	public final void readAll(NBTTagCompound nbt) {
		if (nbt.hasKey("heatStorage")) readFromNBT(nbt.getCompoundTag("heatStorage"));
	}
}
