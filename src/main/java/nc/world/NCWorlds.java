package nc.world;

import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.DimensionManager;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

/**
 * Регистрация измерений мода.
 *
 * Сейчас измерение одно — ядерная пустошь. Размер мира берётся из свободного
 * диапазона ID: -100 занят другими модами чаще всего, а -101…-109 обычно
 * свободны. Если захочется несколько пустошей, каждая получит свой ID.
 */
public class NCWorlds {

	public static final int WASTELAND_ID = -101;
	public static BiomeNuclearWasteland wastelandBiome;

	public static void preInit(FMLPreInitializationEvent event) {
		// ID биома ищем от 160 вверх: в этом диапазоне обычно свободно.
		// getBiomeGenArray() в 1.7.10 нет — проверяем через getBiome, он
		// возвращает null для незанятого ID.
		int biomeId = 160;
		while (BiomeGenBase.getBiome(biomeId) != null && biomeId < 250) biomeId++;
		wastelandBiome = new BiomeNuclearWasteland(biomeId);
		BiomeNuclearWasteland.biome = wastelandBiome;
	}

	/**
	 * Фон радиации пустоши. В апстриме биом-пустошь даёт заметную дозу; здесь
	 * то же значение ставится по умолчанию, но только если игрок не задал
	 * своё в конфиге — тогда его настройка важнее.
	 */
	public static void applyRadiationDefaults() {
		if (!nc.radiation.RadWorlds.RAD_MAP.containsKey(Integer.valueOf(WASTELAND_ID))) {
			nc.radiation.RadWorlds.RAD_MAP.put(Integer.valueOf(WASTELAND_ID), Double.valueOf(0.5D));
		}
		if (wastelandBiome != null
			&& !nc.radiation.RadBiomes.RAD_MAP.containsKey(wastelandBiome)) {
			nc.radiation.RadBiomes.RAD_MAP.put(wastelandBiome, Double.valueOf(2D));
		}
	}

	public static void init() {
		DimensionManager.registerProviderType(WASTELAND_ID, WorldProviderNuclearWasteland.class, false);
		DimensionManager.registerDimension(WASTELAND_ID, WASTELAND_ID);
	}
}
