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
		int biomeId = 160;
		while (BiomeGenBase.getBiomeGenArray()[biomeId] != null && biomeId < 250) biomeId++;
		wastelandBiome = new BiomeNuclearWasteland(biomeId);
	}

	public static void init() {
		DimensionManager.registerProviderType(WASTELAND_ID, WorldProviderNuclearWasteland.class, false);
		DimensionManager.registerDimension(WASTELAND_ID, WASTELAND_ID);
	}
}
