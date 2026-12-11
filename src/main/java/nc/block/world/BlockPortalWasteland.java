package nc.block.world;

import nc.NuclearCraft;
import nc.world.NCWorlds;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

/** A compact two-way gateway between the overworld and Nuclear Wasteland. */
public class BlockPortalWasteland extends Block {

	public BlockPortalWasteland() {
		// Upstream uses a solid rock portal block so it can form the generated lakes.
		super(Material.rock);
		setBlockName("wastelandPortal");
		setBlockTextureName("nc:environment/wastelandPortal");
		setCreativeTab(NuclearCraft.tabNC);
		setBlockUnbreakable();
		setResistance(6000000.0F);
		setLightLevel(0.75F);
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
	public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
		return AxisAlignedBB.getBoundingBox(x + 0.002D, y + 0.002D, z + 0.002D,
			x + 0.998D, y + 1D, z + 0.998D);
	}

	@Override
	public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
		if (world.isRemote || entity.isDead || entity.timeUntilPortal > 0
				|| entity.ridingEntity != null || entity.riddenByEntity != null) {
			return;
		}
		int targetDimension = entity.dimension == NCWorlds.WASTELAND_ID ? 0 : NCWorlds.WASTELAND_ID;
		entity.timeUntilPortal = 100;
		entity.travelToDimension(targetDimension);
	}
}
