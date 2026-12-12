package nc.block.quantum;

import nc.NuclearCraft;
import nc.tile.quantum.TileQuantumComputer;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Single-block 1.7.10 adaptation of the upstream quantum-computer controller. */
public class BlockQuantumComputer extends BlockContainer {

	@SideOnly(Side.CLIENT)
	private IIcon icon;

	public BlockQuantumComputer() {
		super(Material.iron);
		setCreativeTab(NuclearCraft.tabNC);
		setHardness(4F);
		setResistance(15F);
		setStepSound(soundTypeMetal);
		setHarvestLevel("pickaxe", 2);
	}

	@Override
	public TileEntity createNewTileEntity(World world, int metadata) {
		return new TileQuantumComputer();
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister register) {
		icon = register.registerIcon("nc:quantum_computer/controller");
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(int side, int metadata) {
		return icon;
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side,
			float hitX, float hitY, float hitZ) {
		if (player == null) return true;
		if (!world.isRemote) player.openGui(NuclearCraft.instance, NuclearCraft.guiIdQuantumComputer, world, x, y, z);
		return true;
	}

	@Override
	public ItemStack getPickBlock(net.minecraft.util.MovingObjectPosition target, World world, int x, int y, int z, EntityPlayer player) {
		return new ItemStack(this);
	}
}
