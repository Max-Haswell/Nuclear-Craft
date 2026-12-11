package nc.world;

import nc.block.NCBlocks;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.biome.BiomeGenBase;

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
	/** Upstream retries portal generation every chunk after the first due date until it succeeds. */
	int portalGenChance = 256;

	public BiomeNuclearWasteland(int id) {
		super(id);
		this.biomeName = "Nuclear Wasteland";
		this.temperature = 0.9F;
		this.rainfall = 0.05F;
		// Дождя и снега в пустоши нет: осадков в биоме не бывает.
		this.rainfall = 0.0F;
		this.fillerBlock = Blocks.gravel;
		this.topBlock = Blocks.gravel;
		// Высоты в 1.7.10 задаются через setHeight: minHeight/maxHeight здесь
		// final и выставляются конструктором.
		this.setHeight(new net.minecraft.world.biome.BiomeGenBase.Height(0.0F, 0.2F));
		// Украшатель по умолчанию не сажает деревья на гравий, так что
		// отдельный класс не нужен.
		// Спавн мобов: только гули, обычных животных и монстров нет.
		this.spawnableCreatureList.clear();
		this.spawnableMonsterList.clear();
		this.spawnableWaterCreatureList.clear();
		this.spawnableCaveCreatureList.clear();
		this.spawnableMonsterList.add(new BiomeGenBase.SpawnListEntry(nc.entity.EntityFeralGhoul.class, 8, 2, 4));
	}

	public Block pickSurface() {
		return NCBlocks.wastelandEarth == null ? Blocks.gravel : NCBlocks.wastelandEarth;
	}

	public int getSkyColorByTemp(float temperature) {
		return 0x5A5A63;
	}
}
