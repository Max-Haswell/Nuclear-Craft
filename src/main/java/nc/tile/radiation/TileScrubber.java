package nc.tile.radiation;

import nc.block.radiation.BlockScrubber;
import nc.radiation.RadiationWorldData;
import nc.radiation.RadiationWorldDataHolder;
import nc.util.NCDirty;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;

/**
 * Скруббер радиации (Radiation Scrubber).
 *
 * В 2.19d скруббер раз в несколько секунд «выедает» часть фона своего чанка,
 * расходуя буру. Чем больше скрубберов в чанке, тем меньше отдача каждого —
 * иначе десяток блоков вычищал бы заражение мгновенно.
 *
 * Здесь та же математика, но без буры: её в 1.7.10 нет, топливом служит
 * угольная пыль. Скорость снижения пропорциональна текущему фону, поэтому
 * грязный чанк чистится быстро, а почти чистый — еле-еле, и в минус фон
 * не уходит никогда.
 */
public class TileScrubber extends TileEntity {
	
	/** Тиков между шагами очистки: раз в 5 секунд. */
	public static final int PERIOD = 100;
	/** Доля фона, которую снимает один шаг. */
	public static final double MAX_FRACTION = 0.10D;
	/** Сколько единиц топлива тратится за шаг. */
	public static final int FUEL_PER_STEP = 1;
	/** Предел запаса топлива. */
	public static final int MAX_FUEL = 64;
	
	private int ticker;
	/** Запас топлива, чтобы не искать уголь каждые пять секунд. */
	public int fuel;
	/** Последняя снятая порция фона — показывается игроку при щелчке. */
	public double lastRemoved;
	
	public void updateEntity() {
		if (worldObj == null || worldObj.isRemote) return;
		ticker++;
		if (ticker < PERIOD) return;
		ticker = 0;
		
		RadiationWorldData data = RadiationWorldDataHolder.get(worldObj);
		int cx = xCoord >> 4;
		int cz = zCoord >> 4;
		double level = data.get(cx, cz);
		if (level <= 0D || fuel < FUEL_PER_STEP) {
			lastRemoved = 0D;
			BlockScrubber.setActive(false, worldObj, xCoord, yCoord, zCoord);
			return;
		}
		
		fuel -= FUEL_PER_STEP;
		// Несколько скрубберов в чанке делят эффект между собой.
		int count = Math.max(1, scrubbersInChunk());
		double removed = level * MAX_FRACTION / count;
		data.add(cx, cz, -removed);
		lastRemoved = removed;
		NCDirty.mark(this);
		markDirty();
		BlockScrubber.setActive(true, worldObj, xCoord, yCoord, zCoord);
	}
	
	/** Сколько скрубберов стоит в этом чанке (для убывающей отдачи). */
	private int scrubbersInChunk() {
		int count = 0;
		int cx = (xCoord >> 4) << 4;
		int cz = (zCoord >> 4) << 4;
		int y0 = Math.max(0, yCoord - 8);
		int y1 = Math.min(255, yCoord + 8);
		for (int x = cx; x < cx + 16; x++) {
			for (int z = cz; z < cz + 16; z++) {
				for (int y = y0; y <= y1; y++) {
					if (worldObj.getBlock(x, y, z) == nc.block.NCBlocks.scrubber) count++;
				}
			}
		}
		return count;
	}
	
	/** Долить топливо; возвращает false, если запас уже полон. */
	public boolean addFuel(int amount) {
		if (fuel + amount > MAX_FUEL) return false;
		fuel += amount;
		NCDirty.mark(this);
		return true;
	}
	
	public void readFromNBT(NBTTagCompound nbt) {
		super.readFromNBT(nbt);
		fuel = nbt.getInteger("fuel");
		ticker = nbt.getInteger("ticker");
	}
	
	public void writeToNBT(NBTTagCompound nbt) {
		super.writeToNBT(nbt);
		nbt.setInteger("fuel", fuel);
		nbt.setInteger("ticker", ticker);
	}
}
