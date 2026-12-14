package nc.radiation;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.WorldSavedData;

/**
 * Радиационный фон мира, который сохраняется вместе с миром.
 *
 * В NuclearCraft 2.19d у каждого чанка есть свой уровень радиоактивного
 * загрязнения: авария на реакторе оставляет пятно, которое медленно спадает.
 * В 1.7.10 у чанков нет своей памяти, поэтому фон хранится здесь, в
 * {@link WorldSavedData}: координаты чанка -> уровень загрязнения.
 *
 * Данные ленивые: пока аварий не было, карта пуста и ничего не пишется.
 */
public class RadiationWorldData extends WorldSavedData {
	
	public static final String NAME = "NuclearCraftRadiation";
	
	/** Уровень загрязнения по ключу чанка, мкрад/тик. */
	private final Map<Long, Double> chunks = new HashMap<Long, Double>();
	
	public RadiationWorldData() {
		super(NAME);
	}
	
	public RadiationWorldData(String name) {
		super(name);
	}
	
	/** Ключ чанка: старшие 32 бита — X, младшие — Z. */
	public static long chunkKey(int chunkX, int chunkZ) {
		return ((long) chunkX << 32) | (chunkZ & 0xFFFFFFFFL);
	}
	
	public double get(int chunkX, int chunkZ) {
		Double value = chunks.get(chunkKey(chunkX, chunkZ));
		return value == null || !isFinite(value.doubleValue()) || value.doubleValue() <= 0D
			? 0D : value.doubleValue();
	}
	
	/** Установить фон чанка точно (команды администратора). */
	public void set(int chunkX, int chunkZ, double value) {
		if (!isFinite(value)) return;
		long key = chunkKey(chunkX, chunkZ);
		if (value <= 0D) {
			if (chunks.remove(key) != null) markDirty();
			return;
		}
		if (value != get(chunkX, chunkZ)) {
			chunks.put(key, Double.valueOf(value));
			markDirty();
		}
	}

	/** Добавить загрязнение или убрать его (авария, разлив, очистка). */
	public void add(int chunkX, int chunkZ, double amount) {
		if (amount == 0D || Double.isNaN(amount) || Double.isInfinite(amount)) return;
		long key = chunkKey(chunkX, chunkZ);
		double now = get(chunkX, chunkZ);
		double updated = now + amount;
		if (Double.isNaN(updated) || Double.isInfinite(updated)) return;
		if (updated <= 0D) {
			if (chunks.remove(key) != null) markDirty();
		} else if (updated != now) {
			chunks.put(key, Double.valueOf(updated));
			markDirty();
		}
	}
	
	/**
	 * Медленный спад загрязнения: раз в минуту фон падает на процент.
	 * Возвращает true, если что-то изменилось.
	 */
	public boolean decay(double factor) {
		if (chunks.isEmpty() || !isFinite(factor) || factor < 0D || factor > 1D) return false;
		boolean changed = false;
		java.util.Iterator<Map.Entry<Long, Double>> iterator = chunks.entrySet().iterator();
		while (iterator.hasNext()) {
			Map.Entry<Long, Double> entry = iterator.next();
			double oldValue = entry.getValue().doubleValue();
			if (!isFinite(oldValue) || oldValue <= 0D) {
				iterator.remove();
				changed = true;
				continue;
			}
			double value = oldValue * factor;
			if (!isFinite(value) || value < 0.01D) {
				iterator.remove();
				changed = true;
			} else if (value != oldValue) {
				entry.setValue(Double.valueOf(value));
				changed = true;
			}
		}
		if (changed) markDirty();
		return changed;
	}
	
	public boolean isEmpty() {
		return chunks.isEmpty();
	}

	private static boolean isFinite(double value) {
		return !Double.isNaN(value) && !Double.isInfinite(value);
	}
	
	public void readFromNBT(NBTTagCompound nbt) {
		chunks.clear();
		NBTTagList list = nbt.getTagList("chunks", 10);
		for (int i = 0; i < list.tagCount(); i++) {
			NBTTagCompound tag = list.getCompoundTagAt(i);
			double value = tag.getDouble("value");
			if (value > 0D && isFinite(value)) {
				chunks.put(tag.getLong("key"), Double.valueOf(value));
			}
		}
	}
	
	public void writeToNBT(NBTTagCompound nbt) {
		NBTTagList list = new NBTTagList();
		for (Map.Entry<Long, Double> entry : chunks.entrySet()) {
			NBTTagCompound tag = new NBTTagCompound();
			tag.setLong("key", entry.getKey());
			tag.setDouble("value", entry.getValue());
			list.appendTag(tag);
		}
		nbt.setTag("chunks", list);
	}
}
