package nc.world;

import java.util.List;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.init.Blocks;
import net.minecraft.util.IProgressUpdate;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.MapGenBase;
import net.minecraft.world.gen.MapGenCaves;
import net.minecraft.world.gen.MapGenRavine;
import net.minecraft.world.gen.NoiseGeneratorOctaves;
import net.minecraft.world.gen.feature.WorldGenMinable;

import nc.block.NCBlocks;

/**
 * Генератор «ядерной пустоши».
 *
 * Рельеф — выжженная равнина: песок, гравий и сухая земля, изредка
 * провалы-воронки вместо озёр. Пещеры оставлены, чтобы было где искать
 * руду: уран, торий и свинец встречаются здесь чаще, чем в обычном мире.
 */
public class ChunkProviderNuclearWasteland implements IChunkProvider {

	private final World world;
	private final Random random;
	private final NoiseGeneratorOctaves noise;
	private final MapGenBase caveGen = new MapGenCaves();
	private final MapGenBase ravineGen = new MapGenRavine();

	public ChunkProviderNuclearWasteland(World world, long seed, boolean features) {
		this.world = world;
		this.random = new Random(seed);
		this.noise = new NoiseGeneratorOctaves(this.random, 4);
	}

	public Chunk provideChunk(int chunkX, int chunkZ) {
		Block[] blocks = new Block[16 * 16 * 256];
		byte[] metas = new byte[blocks.length];
		Random rand = new Random(chunkX * 341873128712L + chunkZ * 132897987541L);
		for (int x = 0; x < 16; x++) {
			for (int z = 0; z < 16; z++) {
				int height = baseHeight(chunkX * 16 + x, chunkZ * 16 + z, rand);
				for (int y = 0; y < 256; y++) {
					Block block;
					if (y == 0) block = Blocks.bedrock;
					else if (y < height - 4) block = Blocks.stone;
					else if (y < height) block = Blocks.gravel;
					else if (y == height) block = Blocks.gravel;
					else block = Blocks.air;
					blocks[index(x, y, z)] = block;
				}
			}
		}
		caveGen.func_151539_a(this, world, chunkX, chunkZ, blocks);
		ravineGen.func_151539_a(this, world, chunkX, chunkZ, blocks);
		Chunk chunk = new Chunk(world, blocks, metas, chunkX, chunkZ);
		byte[] biomes = chunk.getBiomeArray();
		for (int i = 0; i < biomes.length; i++) {
			biomes[i] = (byte) (BiomeNuclearWasteland.biome.biomeID & 255);
		}
		chunk.generateSkylightMap();
		return chunk;
	}

	/** Высота рельефа: медленные волны плюс мелкая рябь выжженной равнины. */
	private int baseHeight(int x, int z, Random rand) {
		double wave = noise.func_76315_a(x * 0.004D, z * 0.004D, 0.5D) * 12D;
		return (int) Math.max(20, Math.min(110, 64D + wave + rand.nextInt(3)));
	}

	private int index(int x, int y, int z) {
		return (x * 16 + z) * 256 + y;
	}

	/** Руды: уран, торий, свинец, апатит — жилами в камне. */
	private void generateOres(Chunk chunk) {
		int chunkX = chunk.xPosition * 16;
		int chunkZ = chunk.zPosition * 16;
		// Метаданные руд — как в BlockOre: 0 медь, 2 свинец, 4 уран, 5 торий.
		// В пустоши урана и тория заметно больше, чем в обычном мире.
		generate(chunk, 4, 10, chunkX, chunkZ);
		generate(chunk, 5, 8, chunkX, chunkZ);
		generate(chunk, 2, 8, chunkX, chunkZ);
		generate(chunk, 0, 4, chunkX, chunkZ);
	}

	private void generate(Chunk chunk, int meta, int veins, int chunkX, int chunkZ) {
		for (int i = 0; i < veins; i++) {
			int x = chunkX + random.nextInt(16);
			int y = random.nextInt(64);
			int z = chunkZ + random.nextInt(16);
			// У BlockOre метаданные — тип руды, поэтому WorldGenMinable с
			// метаданными ставит нужный вариант, а не первый.
			new WorldGenMinable(NCBlocks.blockOre, meta, 4 + random.nextInt(5), Blocks.stone)
				.generate(world, random, x, y, z);
		}
	}

	public void populate(IChunkProvider provider, int chunkX, int chunkZ) {
		Chunk chunk = provideChunk(chunkX, chunkZ);
		random.setSeed(world.getSeed());
		long a = random.nextLong() / 2L * 2L + 1L;
		long b = random.nextLong() / 2L * 2L + 1L;
		random.setSeed(chunkX * a + chunkZ * b ^ world.getSeed());
		generateOres(chunk);
	}

	/** Загрузка чанка из сохранения в этом измерении не нужна: мир только читается. */
	public Chunk loadChunk(int x, int z) {
		return provideChunk(x, z);
	}

	public boolean chunkExists(int x, int z) {
		return true;
	}

	public boolean saveChunks(boolean flag, IProgressUpdate progress) {
		return true;
	}

	public boolean unloadQueuedChunks() {
		return false;
	}

	public boolean canSave() {
		return true;
	}

	public String makeString() {
		return "NuclearWastelandLevelSource";
	}

	public List getPossibleCreatures(EnumCreatureType type, int x, int y, int z) {
		return type == EnumCreatureType.monster
			? BiomeNuclearWasteland.biome.getSpawnableList(type) : null;
	}

	public ChunkPosition func_147416_a(World world, String structure, int x, int y, int z) {
		return null;
	}

	public int getLoadedChunkCount() {
		return 0;
	}

	public void recreateStructures(int x, int z) {}

	public void saveExtraData() {}
}
