package nc.block.decor;

import java.util.Random;

import nc.NuclearCraft;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

/**
 * Тритиевая лампа из NuclearCraft 2.19d — декоративный источник света.
 *
 * В апстриме лампа светит всегда; здесь так же, но уровень света можно менять
 * красным камнем: включённая лампа даёт 15, выключенная — 0. Переключение —
 * правым кликом (см. {@link #onBlockActivated}).
 */
public class BlockTritiumLamp extends Block {

	/** Состояние берётся из метаданных: 0 — включена, 1 — выключена. */
	public static final int META_ON = 0;
	public static final int META_OFF = 1;

	public BlockTritiumLamp() {
		super(Material.glass);
		setBlockName("tritiumLamp");
		setBlockTextureName("nc:decor/tritiumLamp");
		setCreativeTab(NuclearCraft.tabNC);
		setStepSound(Block.soundTypeGlass);
		setHardness(0.3F);
		setResistance(1.5F);
		setLightLevel(1.0F);
	}

	@Override
	public int getLightValue(IBlockAccess world, int x, int y, int z) {
		return world.getBlockMetadata(x, y, z) == META_OFF ? 0 : 15;
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, net.minecraft.entity.player.EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		if (world.isRemote) return true;
		int meta = world.getBlockMetadata(x, y, z);
		world.setBlockMetadataWithNotify(x, y, z, meta == META_OFF ? META_ON : META_OFF, 2);
		world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "random.click", 0.3F, meta == META_OFF ? 1.2F : 0.8F);
		return true;
	}

	@Override
	public int damageDropped(int meta) {
		return META_ON;
	}

	@Override
	public int quantityDropped(Random random) {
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
	public int getRenderBlockPass() {
		return 1;
	}
}
