package nc.block.distributor;

import nc.NuclearCraft;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** A simple, texture-specific block used by the 1.7.10 distributor network. */
public class BlockDistributorPart extends BlockContainer {

	private final String texture;
	private final Class<? extends TileEntity> tileClass;

	@SideOnly(Side.CLIENT)
	private IIcon icon;

	public BlockDistributorPart(String texture, Class<? extends TileEntity> tileClass) {
		super(Material.iron);
		this.texture = texture;
		this.tileClass = tileClass;
		setCreativeTab(NuclearCraft.tabNC);
		setStepSound(Block.soundTypeMetal);
		setHardness(3.0F);
		setResistance(10.0F);
	}

	@SideOnly(Side.CLIENT)
	@Override
	public void registerBlockIcons(IIconRegister register) {
		icon = register.registerIcon("nc:distributor/" + texture);
	}

	@SideOnly(Side.CLIENT)
	@Override
	public IIcon getIcon(int side, int metadata) {
		return icon;
	}

	@Override
	public TileEntity createNewTileEntity(World world, int metadata) {
		try {
			return tileClass.newInstance();
		} catch (Exception exception) {
			throw new IllegalStateException("Could not create distributor part " + texture, exception);
		}
	}

	@Override
	public int getRenderType() {
		return 0;
	}

	@Override
	public boolean isOpaqueCube() {
		return true;
	}
}
