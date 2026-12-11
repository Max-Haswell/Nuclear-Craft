package nc.block.reactor;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import nc.NuclearCraft;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.util.IIcon;

/** Ice chilled with liquid helium; it is unusually slippery and causes hypothermia. */
public class BlockSupercoldIce extends BlockIce {

	@SideOnly(Side.CLIENT)
	private IIcon supercoldIcon;

	public BlockSupercoldIce() {
		super();
		setBlockName("supercoldIce");
		slipperiness = 0.9999F;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister registry) {
		supercoldIcon = registry.registerIcon("nc:reactor/supercoldIce");
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(int side, int metadata) {
		return supercoldIcon;
	}

	@Override
	public void onEntityWalking(net.minecraft.world.World world, int x, int y, int z, Entity entity) {
		entity.attackEntityFrom(NuclearCraft.heliumfreeze, 2.0F);
	}
}
