package nc.block.generator;

import nc.NuclearCraft;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Прозрачный электромагнит сферы термоядерного реактора 2.19d.
 *
 * В апстриме у сферы есть два сорта магнитов: обычные и прозрачные
 * ({@code fusion_electromagnet_transparent_*}). Прозрачные нужны, чтобы
 * смотреть внутрь сферы и видеть плазму. У обычных магнитов порта уже есть
 * свои блоки и тайлы ({@code electromagnetIdle/Active}), поэтому здесь
 * добавлен только прозрачный сорт — два состояния, без тайла.
 */
public class BlockFusionElectromagnetTransparent extends Block {

	private final boolean active;

	@SideOnly(Side.CLIENT)
	private IIcon iconTop;

	public BlockFusionElectromagnetTransparent(boolean active) {
		super(Material.iron);
		this.active = active;
		setHardness(5F);
		setResistance(20F);
		setCreativeTab(NuclearCraft.tabNC);
		setStepSound(Block.soundTypeMetal);
		setLightOpacity(0);
	}

	@SideOnly(Side.CLIENT)
	@Override
	public void registerBlockIcons(IIconRegister iconRegister) {
		String state = active ? "Active" : "Idle";
		blockIcon = iconRegister.registerIcon("nc:generator/transparentEM/side" + state);
		iconTop = iconRegister.registerIcon("nc:generator/transparentEM/top" + state);
	}

	@SideOnly(Side.CLIENT)
	@Override
	public IIcon getIcon(int side, int meta) {
		return side == 0 || side == 1 ? iconTop : blockIcon;
	}

	/** Прозрачный магнит не перекрывает соседние грани. */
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

	@Override
	public boolean shouldSideBeRendered(IBlockAccess world, int x, int y, int z, int side) {
		return world.getBlock(x, y, z) != this;
	}
}
