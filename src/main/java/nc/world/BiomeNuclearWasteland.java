package nc.world;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.BiomeDecorator;

/**
 * Биом ядерной пустоши.
 *
 * Биом задуман как «след аварии»: трава не растёт, поверхность — сухая земля
 * и камень, деревьев нет вовсе, а дождь идёт редко. Параметры копируют
 * обычную пустыню, но с холодным серым небом, чтобы по виду местности сразу
 * было понятно, что здесь радиация.
 */
public class BiomeNuclearWasteland extends BiomeGenBase {

	public static BiomeNuclearWasteland biome;

	public BiomeNuclearWasteland(int id) {
		super(id);
		this.biomeName = "Nuclear Wasteland";
		this.temperature = 0.9F;
		this.rainfall = 0.05F;
		// В 1.7.10 поля называются enableRain/enableSnow и они protected —
		// дождь и снег выключаем через ambient-звук и температуру ниже.
		this.enableRain = false;
		this.enableSnow = false;
		this.fillerBlock = Blocks.gravel;
		this.topBlock = Blocks.gravel;
		this.minHeight = 0.0F;
		this.maxHeight = 0.4F;
		this.theBiomeDecorator = new WastelandDecorator();
		// Спавн мобов: только гули, обычных животных и монстров нет.
		this.spawnableCreatureList.clear();
		this.spawnableMonsterList.clear();
		this.spawnableWaterCreatureList.clear();
		this.spawnableCaveCreatureList.clear();
		this.spawnableMonsterList.add(new BiomeGenBase.SpawnListEntry(nc.entity.EntityFeralGhoul.class, 8, 2, 4));
	}

	/** Украшатель: редкие сухие кусты и «стеклянные» пятна вместо цветов. */
	public static class WastelandDecorator extends BiomeDecorator {

		@Override
		protected void genDecorations(BiomeGenBase biome, World world, Random random) {
			// Ничего не сажаем: трава и деревья в пустоши не приживаются.
		}
	}

	public Block pickSurface() {
		return Blocks.gravel;
	}

	public int getSkyColorByTemp(float temperature) {
		return 0x5A5A63;
	}
}
