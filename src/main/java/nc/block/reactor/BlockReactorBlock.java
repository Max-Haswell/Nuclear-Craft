package nc.block.reactor;

import nc.NuclearCraft;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class BlockReactorBlock extends Block {

	private final String textureName;

	public BlockReactorBlock() {
		this(null);
	}

	/**
	 * @param textureName имя файла в {@code textures/blocks/reactor/}; если
	 *        задано, транслитерация имени блока не используется — так один класс
	 *        обслуживает и обшивку, и прозрачную обшивку камеры.
	 */
	public BlockReactorBlock(String textureName) {
		super(Material.iron);
		this.textureName = textureName;
	}
	
	@SideOnly(Side.CLIENT)
	protected IIcon blockIcon;
	
	@SideOnly(Side.CLIENT)
	@Override
	public void registerBlockIcons(IIconRegister p_149651_1_) {
		String name = textureName != null ? textureName : this.getUnlocalizedName().substring(5) + (NuclearCraft.alternateCasing ? "Alt" : "");
		blockIcon = p_149651_1_.registerIcon("nc:reactor/" + name);
	}
	
	@SideOnly(Side.CLIENT)
	@Override
	public IIcon getIcon(int p_149691_1_, int p_149691_2_) {
		return blockIcon;
	}
	
	public boolean canCreatureSpawn(EnumCreatureType type, IBlockAccess world, int x, int y, int z) {
		return false;
	}

	/**
	 * Прозрачная обшивка камеры деления: блок не перекрывает соседние грани,
	 * поэтому сквозь неё видно внутренности реактора. Стекло в моде рисуется
	 * без отсечения — для этого и нужны все три переопределения.
	 */
	@Override
	public boolean isOpaqueCube() {
		return textureName == null || !textureName.startsWith("reactorCasingTransparent");
	}

	@Override
	public boolean renderAsNormalBlock() {
		return isOpaqueCube();
	}

	@SideOnly(Side.CLIENT)
	@Override
	public boolean shouldSideBeRendered(IBlockAccess world, int x, int y, int z, int side) {
		if (isOpaqueCube()) return super.shouldSideBeRendered(world, x, y, z, side);
		Block neighbour = world.getBlock(x, y, z);
		// Соседняя прозрачная обшивка не рисует общую грань — иначе видно швы.
		return neighbour != this;
	}

	@Override
	public int getRenderBlockPass() {
		return isOpaqueCube() ? 0 : 1;
	}
}
