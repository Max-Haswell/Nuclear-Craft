package nc.world;

import net.minecraft.world.WorldProviderSurface;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.IChunkProvider;

/**
 * Измерение «ядерная пустошь».
 *
 * Отдельный мир удобнее биома в обычном мире: там радиация была бы
 * «наказанием без выбора», а здесь игрок сам решает, идти ли за редкими
 * ресурсами. Неба со звёздами нет — над головой сплошная дымка, поэтому
 * и размеры мира взяты как у обычного, а не как у ада.
 */
public class WorldProviderNuclearWasteland extends WorldProviderSurface {

	@Override
	public String getDimensionName() {
		return "Nuclear Wasteland";
	}

	@Override
	public String getSaveFolder() {
		return "DIM_NC_WASTELAND";
	}

	@Override
	public float calculateCelestialAngle(long worldTime, float partialTicks) {
		// Свет всегда ровный, как в пасмурный день: солнце за пеленой пыли.
		return 0.5F;
	}

	@Override
	public boolean canRespawnHere() {
		return false;
	}

	@Override
	public boolean isSurfaceWorld() {
		return false;
	}

	@Override
	public boolean doesXZShowFog(int x, int z) {
		return true;
	}

	@Override
	public IChunkProvider createChunkGenerator() {
		return new ChunkProviderNuclearWasteland(worldObj, worldObj.getSeed(), worldObj.getWorldInfo().isMapFeaturesEnabled());
	}

	@Override
	public BiomeGenBase getBiomeGenForCoords(int x, int z) {
		return BiomeNuclearWasteland.biome;
	}

	@Override
	public int getAverageGroundLevel() {
		return 63;
	}
}
