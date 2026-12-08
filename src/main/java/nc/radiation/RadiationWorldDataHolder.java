package nc.radiation;

import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;

/**
 * Доступ к сохранённым данным о радиации мира.
 *
 * {@link WorldSavedData} создаётся лениво: пока данных нет, в файл мира
 * ничего не пишется. Здесь же единая точка входа, чтобы обработчики и
 * команды не дублировали вызовы.
 */
public final class RadiationWorldDataHolder {
	
	private RadiationWorldDataHolder() {}
	
	/** Данные текущего мира; при первом обращении создаются пустыми. */
	public static RadiationWorldData get(World world) {
		RadiationWorldData data = (RadiationWorldData) world.mapStorage.loadData(RadiationWorldData.class, RadiationWorldData.NAME);
		if (data == null) {
			data = new RadiationWorldData();
			world.mapStorage.setData(RadiationWorldData.NAME, data);
		}
		return data;
	}
}
