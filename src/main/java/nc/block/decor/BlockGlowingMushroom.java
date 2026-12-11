package nc.block.decor;

import java.util.Random;

import nc.NuclearCraft;
import nc.block.NCBlocks;
import nc.world.NCWorlds;
import nc.world.WorldGenGlowingMushroom;
import net.minecraft.block.Block;
import net.minecraft.block.BlockMushroom;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.EnumPlantType;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * Светящийся гриб из NuclearCraft 2.19d.
 *
 * В апстриме это обычный гриб с собственным правилом роста: он медленно
 * расползается по подходящей земле (скорость задаётся конфигом). Здесь та же
 * логика роста на ванильном {@link BlockMushroom}: в 1.7.10 гриб сам умеет
 * расти на земле и под ней, нам остаётся разрешить разрастание, сделать блок
 * источником света и научить его выпадать при разрушении.
 */
public class BlockGlowingMushroom extends BlockMushroom {

	public BlockGlowingMushroom() {
		super();
		setBlockName("glowingMushroom");
		setBlockTextureName("nc:decor/glowingMushroom");
		setCreativeTab(NuclearCraft.tabNC);
		setHardness(0.0F);
		setStepSound(Block.soundTypeGrass);
		setTickRandomly(true);
	}

	@Override
	public int getLightValue(IBlockAccess world, int x, int y, int z) {
		return 15;
	}

	/** Гриб приживается на земле, камне и любом твёрдом блоке сверху. */
	@Override
	public boolean canBlockStay(World world, int x, int y, int z) {
		if (y <= 0 || y >= 256) return false;
		Block soil = world.getBlock(x, y - 1, z);
		if (soil == Blocks.air) return false;
		return soil == Blocks.stone || soil == Blocks.cobblestone || soil == Blocks.dirt
			|| soil == Blocks.grass || soil.isOpaqueCube()
			|| soil.canSustainPlant(world, x, y - 1, z, ForgeDirection.UP, this);
	}

	@Override
	public boolean canPlaceBlockAt(World world, int x, int y, int z) {
		return canBlockStay(world, x, y, z);
	}

	/** Разрастание: медленно занимает соседние блоки воздуха. */
	@Override
	public void updateTick(World world, int x, int y, int z, Random random) {
		if (world.isRemote) return;
		if (random.nextInt(25) != 0) return;

		// In the irradiated wasteland (and the Nether), a mature glowing
		// mushroom can occasionally grow into the upstream giant form.
		int dimension = world.provider.dimensionId;
		if ((dimension == NCWorlds.WASTELAND_ID || dimension == -1)
				&& NCBlocks.glowingMushroomBlock != null && random.nextInt(120) == 0
				&& new WorldGenGlowingMushroom().generate(world, random, x, y, z)) {
			return;
		}

		int count = 0;
		for (int dx = -2; dx <= 2 && count < 5; dx++) {
			for (int dy = -1; dy <= 1 && count < 5; dy++) {
				for (int dz = -2; dz <= 2 && count < 5; dz++) {
					if (world.getBlock(x + dx, y + dy, z + dz) == this) count++;
				}
			}
		}
		if (count >= 5) return;

		int nx = x + random.nextInt(3) - 1;
		int ny = y + random.nextInt(2) - random.nextInt(2);
		int nz = z + random.nextInt(3) - 1;
		if (world.isAirBlock(nx, ny, nz) && canBlockStay(world, nx, ny, nz)) {
			world.setBlock(nx, ny, nz, this);
		}
	}

	@Override
	public int getRenderType() {
		return 1;
	}

	@Override
	public boolean isOpaqueCube() {
		return false;
	}

	@Override
	public boolean renderAsNormalBlock() {
		return false;
	}

	@Override
	public EnumPlantType getPlantType(IBlockAccess world, int x, int y, int z) {
		return EnumPlantType.Cave;
	}

	@Override
	public Block getPlant(IBlockAccess world, int x, int y, int z) {
		return this;
	}

	@Override
	public int getPlantMetadata(IBlockAccess world, int x, int y, int z) {
		return 0;
	}

	@Override
	public Item getItemDropped(int meta, Random random, int fortune) {
		return Item.getItemFromBlock(this);
	}

	@Override
	public int quantityDropped(Random random) {
		return 1;
	}

	/** Светящийся гриб не вытаптывается при обновлении соседей — только при потере опоры. */
	@Override
	public void onNeighborBlockChange(World world, int x, int y, int z, Block block) {
		if (!canBlockStay(world, x, y, z)) {
			dropBlockAsItem(world, x, y, z, 0, 0);
			world.setBlockToAir(x, y, z);
		}
	}
}
