package nc.block.multiblock;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Элемент корпуса теплообменника: рама, стекло, стена и вентиляция.
 *
 * В 2.19d корпус теплообменника — это отдельный набор блоков, а не обшивка
 * реактора: рама держит каркас, стекло даёт обзор, стена закрывает полость,
 * вентиляция сбрасывает излишек тепла. Все четыре блока отличаются только
 * текстурой и прозрачностью, поэтому живут в одном классе с параметром.
 */
public class BlockHeatExchangerPart extends Block {

	/** Имя файла в {@code textures/blocks/multiblock/}. */
	private final String textureName;
	/** Прозрачный блок: не перекрывает соседние грани. */
	private final boolean transparent;

	public BlockHeatExchangerPart(String textureName, boolean transparent) {
		super(Material.iron);
		this.textureName = textureName;
		this.transparent = transparent;
	}

	@SideOnly(Side.CLIENT)
	protected IIcon blockIcon;

	@SideOnly(Side.CLIENT)
	@Override
	public void registerBlockIcons(IIconRegister iconRegister) {
		blockIcon = iconRegister.registerIcon("nc:multiblock/" + textureName);
	}

	@SideOnly(Side.CLIENT)
	@Override
	public IIcon getIcon(int side, int meta) {
		return blockIcon;
	}

	@Override
	public boolean canCreatureSpawn(EnumCreatureType type, IBlockAccess world, int x, int y, int z) {
		return false;
	}

	@Override
	public boolean isOpaqueCube() {
		return !transparent;
	}

	@Override
	public boolean renderAsNormalBlock() {
		return !transparent;
	}

	@SideOnly(Side.CLIENT)
	@Override
	public boolean shouldSideBeRendered(IBlockAccess world, int x, int y, int z, int side) {
		if (!transparent) return super.shouldSideBeRendered(world, x, y, z, side);
		return world.getBlock(x, y, z) != this;
	}

	@Override
	public int getRenderBlockPass() {
		return transparent ? 1 : 0;
	}
}
