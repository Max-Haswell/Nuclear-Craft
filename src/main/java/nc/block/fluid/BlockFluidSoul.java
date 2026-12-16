package nc.block.fluid;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.material.MaterialLiquid;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fluids.Fluid;

/** Soul gas dissipates at its source and does not flow into any liquid. */
public class BlockFluidSoul extends BlockFluidGeneric {

	private static final Material SOUL_GAS = new MaterialLiquid(MapColor.airColor);

	public BlockFluidSoul(Fluid fluid, String texture) {
		super(fluid, SOUL_GAS, texture, texture);
	}

	@Override
	protected boolean canFlowInto(IBlockAccess world, int x, int y, int z) {
		Block block = world.getBlock(x, y, z);
		if (block.getMaterial().isLiquid()) return false;
		return super.canFlowInto(world, x, y, z);
	}

	@Override
	public void updateTick(World world, int x, int y, int z, Random random) {
		super.updateTick(world, x, y, z, random);
		if (!world.isRemote && world.getBlock(x, y, z) == this && world.getBlockMetadata(x, y, z) == 0) {
			world.setBlockToAir(x, y, z);
		}
	}
}
