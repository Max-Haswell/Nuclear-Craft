package nc.block.reactor;

import nc.NuclearCraft;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Лёд NuclearCraft из 2.19d ({@code block_ice}).
 *
 * Нужен для охлаждения: из него собирают суперохладители и он входит в
 * рецепты охлаждающих блоков. От ванильного льда отличается тем, что не тает
 * от света и света пропускает меньше, а стоящий на нём игрок скользит почти
 * как по обычному льду.
 */
public class BlockIce extends Block {

	@SideOnly(Side.CLIENT)
	private IIcon icon;

	public BlockIce() {
		super(Material.ice);
		setBlockName("blockIce");
		setStepSound(Block.soundTypeGlass);
		setHardness(0.5F);
		setLightOpacity(3);
		slipperiness = 0.999F;
		setCreativeTab(NuclearCraft.tabNC);
	}

	@SideOnly(Side.CLIENT)
	@Override
	public void registerBlockIcons(IIconRegister reg) {
		icon = reg.registerIcon("nc:reactor/blockIce");
		this.blockIcon = icon;
	}

	@SideOnly(Side.CLIENT)
	@Override
	public IIcon getIcon(int side, int meta) {
		return icon;
	}

	@Override
	public boolean isOpaqueCube() {
		return false;
	}

	@Override
	public boolean canCreatureSpawn(net.minecraft.entity.EnumCreatureType type, IBlockAccess world, int x, int y, int z) {
		return false;
	}

	@Override
	public void onEntityWalking(World world, int x, int y, int z, Entity entity) {
		// Лёд обмораживает: в апстриме — 2 единицы урона холодом.
		entity.attackEntityFrom(nc.NuclearCraft.heliumfreeze, 0.5F);
	}
}
