package nc.block.decor;

import java.util.Random;

import nc.NuclearCraft;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Сухая земля из NuclearCraft 2.19d — то, во что превращается земля рядом с
 * сильным источником радиации.
 *
 * Блок намеренно простой: подгоревшая земля, на которой ничего не растёт.
 * При разрушении выпадает обычная земля, чтобы мир не терял ресурс.
 */
public class BlockDryEarth extends Block {

	@SideOnly(Side.CLIENT)
	private IIcon iconSide;

	public BlockDryEarth() {
		super(Material.ground);
		setBlockName("dryEarth");
		setCreativeTab(NuclearCraft.tabNC);
		setStepSound(Block.soundTypeGravel);
		setHardness(0.5F);
		setResistance(2.5F);
		setHarvestLevel("shovel", 0);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		this.blockIcon = reg.registerIcon("nc:decor/dryEarthTop");
		this.iconSide = reg.registerIcon("nc:decor/dryEarthSide");
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(int side, int meta) {
		return side == 1 ? this.blockIcon : this.iconSide;
	}

	@Override
	public net.minecraft.item.Item getItemDropped(int meta, Random random, int fortune) {
		return net.minecraft.item.Item.getItemFromBlock(net.minecraft.init.Blocks.dirt);
	}

	@Override
	public int quantityDropped(Random random) {
		return 1;
	}

	/** На сухой земле ничего не приживается. */
	@Override
	public boolean canSustainPlant(net.minecraft.world.IBlockAccess world, int x, int y, int z, net.minecraftforge.common.util.ForgeDirection direction, net.minecraftforge.common.IPlantable plant) {
		return false;
	}

	/** Шаг по блоку — как по гравию: подгоревшая земля сыпучая. */
	@Override
	public void onEntityWalking(World world, int x, int y, int z, Entity entity) {
		entity.motionX *= 0.9D;
		entity.motionZ *= 0.9D;
	}
}
