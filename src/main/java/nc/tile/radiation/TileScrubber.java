package nc.tile.radiation;

import nc.block.NCBlocks;
import nc.block.radiation.BlockScrubber;
import nc.item.NCItems;
import nc.radiation.RadiationWorldData;
import nc.radiation.RadiationWorldDataHolder;
import nc.util.NCDirty;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;

/**
 * Скруббер радиации (Radiation Scrubber).
 *
 * Как в 2.19d, скруббер перерабатывает буру в облучённую буру. Каждые пять
 * секунд он снимает часть фона своего чанка, а несколько скрубберов делят
 * эффект между собой. Отработанная бура хранится внутри блока до извлечения
 * игроком; заполненный выход приостанавливает обработку, чтобы предметы не
 * пропадали.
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
	/** Максимум отработанной буры в выходном слоте. */
	public static final int MAX_OUTPUT = 64;

	private int ticker;
	/** Запас буры, чтобы не искать её каждые пять секунд. */
	public int fuel;
	/** Отработанная бура, которую игрок ещё не забрал. */
	private ItemStack irradiatedBorax;
	/** Последняя снятая порция фона — показывается игроку при щелчке. */
	public double lastRemoved;
	/** Временный флаг: смена idle/active блока не должна выбрасывать содержимое. */
	private boolean blockStateSwap;

	public void updateEntity() {
		if (worldObj == null || worldObj.isRemote) return;
		ticker++;
		if (ticker < PERIOD) return;
		ticker = 0;

		RadiationWorldData data = RadiationWorldDataHolder.get(worldObj);
		int cx = xCoord >> 4;
		int cz = zCoord >> 4;
		double level = data.get(cx, cz);
		if (level <= 0D || fuel < FUEL_PER_STEP || !canAcceptOutput()) {
			lastRemoved = 0D;
			BlockScrubber.setActive(false, worldObj, xCoord, yCoord, zCoord);
			return;
		}

		fuel -= FUEL_PER_STEP;
		// Несколько скрубберов в чанке делят эффект между собой.
		int count = Math.max(1, scrubbersInChunk());
		double removed = level * MAX_FRACTION / count;
		data.add(cx, cz, -removed);
		addIrradiatedBorax();
		lastRemoved = removed;
		NCDirty.mark(this);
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
					if (isScrubber(worldObj.getBlock(x, y, z))) count++;
				}
			}
		}
		return count;
	}

	private boolean isScrubber(net.minecraft.block.Block block) {
		return block == NCBlocks.scrubber || block == NCBlocks.scrubberActive;
	}

	private boolean canAcceptOutput() {
		return irradiatedBorax == null || (irradiatedBorax.getItem() == NCItems.compound
			&& irradiatedBorax.getItemDamage() == 11
			&& irradiatedBorax.stackSize < Math.min(MAX_OUTPUT, irradiatedBorax.getMaxStackSize()));
	}

	private void addIrradiatedBorax() {
		if (irradiatedBorax == null) {
			irradiatedBorax = new ItemStack(NCItems.compound, 1, 11);
		} else {
			irradiatedBorax.stackSize++;
		}
	}

	/** Забрать весь выход; переданный игроку стак является независимой копией. */
	public ItemStack takeOutput() {
		if (irradiatedBorax == null) return null;
		ItemStack result = irradiatedBorax.copy();
		irradiatedBorax = null;
		NCDirty.mark(this);
		return result;
	}

	/** Вернуть в блок остаток, который не поместился в инвентарь игрока. */
	public void restoreOutput(ItemStack stack) {
		if (stack == null || stack.stackSize <= 0) return;
		irradiatedBorax = stack.copy();
		NCDirty.mark(this);
	}

	public int outputCount() {
		return irradiatedBorax == null ? 0 : irradiatedBorax.stackSize;
	}

	public void setBlockStateSwap(boolean swapping) {
		blockStateSwap = swapping;
	}

	public boolean isBlockStateSwap() {
		return blockStateSwap;
	}

	/** Выбросить запас буры и готовый продукт при разрушении блока. */
	public void dropContents() {
		if (worldObj == null || worldObj.isRemote) return;
		if (fuel > 0) {
			spawnDrop(new ItemStack(NCItems.compound, fuel, 7));
			fuel = 0;
		}
		if (irradiatedBorax != null) {
			spawnDrop(irradiatedBorax.copy());
			irradiatedBorax = null;
		}
	}

	private void spawnDrop(ItemStack stack) {
		EntityItem entity = new EntityItem(worldObj, xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D, stack);
		entity.delayBeforeCanPickup = 10;
		worldObj.spawnEntityInWorld(entity);
	}

	/** Долить топливо; возвращает false, если запас уже полон. */
	public boolean addFuel(int amount) {
		if (amount <= 0 || fuel + amount > MAX_FUEL) return false;
		fuel += amount;
		NCDirty.mark(this);
		return true;
	}

	public void readFromNBT(NBTTagCompound nbt) {
		super.readFromNBT(nbt);
		fuel = Math.max(0, Math.min(MAX_FUEL, nbt.getInteger("fuel")));
		ticker = nbt.getInteger("ticker");
		if (ticker < 0 || ticker >= PERIOD) ticker = 0;
		irradiatedBorax = nbt.hasKey("irradiatedBorax")
			? ItemStack.loadItemStackFromNBT(nbt.getCompoundTag("irradiatedBorax")) : null;
	}

	public void writeToNBT(NBTTagCompound nbt) {
		super.writeToNBT(nbt);
		nbt.setInteger("fuel", fuel);
		nbt.setInteger("ticker", ticker);
		if (irradiatedBorax != null) {
			NBTTagCompound output = new NBTTagCompound();
			irradiatedBorax.writeToNBT(output);
			nbt.setTag("irradiatedBorax", output);
		} else {
			nbt.removeTag("irradiatedBorax");
		}
	}
}
