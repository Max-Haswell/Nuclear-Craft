package nc.util;

import net.minecraft.tileentity.TileEntity;

/**
 * Помощник для TileEntity: помечает блок изменённым (markDirty) только тогда,
 * когда данные действительно изменились.
 *
 * Раньше markDirty() вызывался каждый тик безусловно — из-за этого Minecraft
 * постоянно считал чанк грязным и лишний раз писал его на диск, даже если в
 * механизме ничего не происходило. Здесь состояние сравнивается, и запись
 * помечается только при реальном изменении.
 */
public final class NCDirty {
	
	private NCDirty() {}
	
	/**
	 * @param te      TileEntity, который нужно пометить
	 * @param last    предыдущее состояние (массив значений)
	 * @param current текущее состояние
	 * @return текущее состояние (его нужно сохранить в поле)
	 */
	public static long[] update(TileEntity te, long[] last, long... current) {
		if (last == null || current == null || last.length != current.length) {
			mark(te);
			return current == null ? last : current.clone();
		}
		for (int i = 0; i < current.length; i++) {
			if (last[i] != current[i]) {
				mark(te);
				return current.clone();
			}
		}
		return last;
	}
	
	/** Помечает блок изменённым, если мир уже загружен. */
	public static void mark(TileEntity te) {
		if (te != null && te.getWorldObj() != null) te.markDirty();
	}
}
