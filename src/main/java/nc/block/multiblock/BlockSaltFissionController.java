package nc.block.multiblock;

import java.util.Random;

import nc.NuclearCraft;
import nc.block.NCBlocks;
import nc.block.machine.BlockMachine;
import nc.tile.multiblock.TileSaltFission;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

/**
 * Блок контроллера солевого реактора 2.19d.
 */
public class BlockSaltFissionController extends BlockMachine {

	public BlockSaltFissionController(boolean active) {
		super(active, NuclearCraft.guiIdHeatExchanger, "cloud", "largesmoke", "saltFission");
	}

	public TileEntity createNewTileEntity(World world, int meta) {
		return new TileSaltFission();
	}

	protected String texturePath() {
		return "multiblock/saltFission/";
	}

	public static void updateBlockState(boolean active, World world, int x, int y, int z) {
		Block current = world.getBlock(x, y, z);
		if (active && current == NCBlocks.saltFissionControllerIdle) {
			swap(world, x, y, z, NCBlocks.saltFissionControllerActive);
		} else if (!active && current == NCBlocks.saltFissionControllerActive) {
			swap(world, x, y, z, NCBlocks.saltFissionControllerIdle);
		}
	}

	private static void swap(World world, int x, int y, int z, Block target) {
		int meta = world.getBlockMetadata(x, y, z);
		TileEntity tile = world.getTileEntity(x, y, z);
		keepInventory = true;
		world.setBlock(x, y, z, target);
		keepInventory = false;
		world.setBlockMetadataWithNotify(x, y, z, meta, 2);
		if (tile != null) {
			tile.validate();
			world.setTileEntity(x, y, z, tile);
		}
	}

	public Item getItemDropped(int meta, Random random, int fortune) {
		return Item.getItemFromBlock(NCBlocks.saltFissionControllerIdle);
	}

	public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z, EntityPlayer player) {
		return new ItemStack(NCBlocks.saltFissionControllerIdle);
	}
}
