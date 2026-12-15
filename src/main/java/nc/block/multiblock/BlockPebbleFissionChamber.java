package nc.block.multiblock;

import cpw.mods.fml.common.network.internal.FMLNetworkHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import nc.NuclearCraft;
import nc.tile.multiblock.TilePebbleFissionChamber;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

/** Fuel-loading chamber that may be placed in the interior of a Pebble Fission reactor. */
public class BlockPebbleFissionChamber extends BlockContainer {

	@SideOnly(Side.CLIENT)
	private IIcon chamberIcon;

	public BlockPebbleFissionChamber() {
		super(Material.iron);
		setHardness(3F);
		setResistance(15F);
		setStepSound(Block.soundTypeMetal);
		setCreativeTab(NuclearCraft.tabNC);
	}

	@SideOnly(Side.CLIENT)
	@Override
	public void registerBlockIcons(IIconRegister register) {
		chamberIcon = register.registerIcon("nc:reactor/cellBlock");
	}

	@SideOnly(Side.CLIENT)
	@Override
	public IIcon getIcon(int side, int meta) { return chamberIcon; }

	@Override
	public TileEntity createNewTileEntity(World world, int meta) {
		return new TilePebbleFissionChamber();
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player,
			int side, float hitX, float hitY, float hitZ) {
		if (!world.isRemote) {
			FMLNetworkHandler.openGui(player, NuclearCraft.instance, NuclearCraft.guiIdPebbleFissionChamber,
				world, x, y, z);
		}
		return true;
	}

	@Override
	public void breakBlock(World world, int x, int y, int z, Block oldBlock, int oldMeta) {
		if (!world.isRemote) {
			TileEntity tile = world.getTileEntity(x, y, z);
			if (tile instanceof TilePebbleFissionChamber) {
				TilePebbleFissionChamber chamber = (TilePebbleFissionChamber) tile;
				for (int slot = 0; slot < chamber.getSizeInventory(); slot++) {
					ItemStack stack = chamber.getStackInSlot(slot);
					if (stack == null) continue;
					ItemStack drop = stack.copy();
					chamber.setInventorySlotContents(slot, null);
					world.spawnEntityInWorld(new EntityItem(world, x + 0.5D, y + 0.5D, z + 0.5D, drop));
				}
			}
		}
		super.breakBlock(world, x, y, z, oldBlock, oldMeta);
	}

	@Override
	public int getRenderType() { return 0; }

	@Override
	public boolean isOpaqueCube() { return true; }

	@Override
	public boolean renderAsNormalBlock() { return true; }
}
