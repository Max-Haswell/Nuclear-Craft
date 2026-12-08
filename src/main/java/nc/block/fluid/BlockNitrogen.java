package nc.block.fluid;

import java.util.Random;

import nc.NuclearCraft;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fluids.BlockFluidClassic;
import net.minecraftforge.fluids.Fluid;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Блок азота из NuclearCraft 2.19d.
 *
 * Газ в апстриме не задерживается в мире: блок-источник исчезает через
 * некоторое время. Здесь то же поведение — источник убирается при обновлении,
 * а растекание ограничено малой высотой слоя.
 */
public class BlockNitrogen extends BlockFluidClassic {

	@SideOnly(Side.CLIENT)
	public static IIcon stillIcon;
	@SideOnly(Side.CLIENT)
	public static IIcon flowingIcon;

	public BlockNitrogen(Fluid fluid, Material material) {
		super(fluid, material);
		setQuantaPerBlock(4);
		setCreativeTab(NuclearCraft.tabNC);
	}

	@SideOnly(Side.CLIENT)
	@Override
	public IIcon getIcon(int side, int meta) {
		return (side == 0 || side == 1) ? stillIcon : flowingIcon;
	}

	@SideOnly(Side.CLIENT)
	@Override
	public void registerBlockIcons(IIconRegister register) {
		stillIcon = register.registerIcon("nc:fluid/nitrogenStill");
		flowingIcon = register.registerIcon("nc:fluid/nitrogenFlowing");
	}

	@Override
	public boolean canDisplace(IBlockAccess world, int x, int y, int z) {
		if (world.getBlock(x, y, z).getMaterial().isLiquid()) return false;
		return super.canDisplace(world, x, y, z);
	}

	@Override
	public boolean displaceIfPossible(World world, int x, int y, int z) {
		if (world.getBlock(x, y, z).getMaterial().isLiquid()) return false;
		return super.displaceIfPossible(world, x, y, z);
	}

	@Override
	public void updateTick(World world, int x, int y, int z, Random random) {
		super.updateTick(world, x, y, z, random);
		// Газ не держится в мире: источник постепенно рассеивается.
		if (!world.isRemote && world.getBlockMetadata(x, y, z) == 0 && random.nextInt(4) == 0) {
			world.setBlockToAir(x, y, z);
		}
	}
}
