package nc.block.fluid;

import nc.NuclearCraft;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

/** Solid, still-dangerous residue left when corium cools. */
public class BlockSolidifiedCorium extends Block {

	public BlockSolidifiedCorium() {
		super(Material.rock);
		setBlockName("solidifiedCorium");
		setBlockTextureName("nc:corium/solidifiedCorium");
		setCreativeTab(NuclearCraft.tabNC);
		setHardness(4.0F);
		setResistance(12.0F);
		setLightLevel(0.35F);
		setStepSound(Block.soundTypeStone);
		setHarvestLevel("pickaxe", 2);
	}

	@Override
	public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
		if (!world.isRemote) {
			entity.attackEntityFrom(DamageSource.lava, 2.0F);
			entity.setFire(3);
		}
	}
}
