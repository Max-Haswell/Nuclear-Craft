package nc.block.multiblock;

import java.util.Random;

import nc.NuclearCraft;
import nc.block.NCBlocks;
import nc.block.machine.BlockMachine;
import nc.tile.multiblock.TileCondenser;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

/**
 * Блок контроллера конденсатора 2.19d.
 *
 * Текстуры лежат в {@code textures/blocks/multiblock/condenser/}: фронт у
 * контроллера свой, а бок, верх и низ общие для обоих состояний.
 */
public class BlockCondenserController extends BlockMachine {

	public BlockCondenserController(boolean active) {
		super(active, NuclearCraft.guiIdHeatExchanger, "cloud", "largesmoke", "condenser");
	}

	public TileEntity createNewTileEntity(World world, int meta) {
		return new TileCondenser();
	}

	protected String texturePath() {
		return "multiblock/condenser/";
	}

	public static void updateBlockState(boolean active, World world, int x, int y, int z) {
		Block current = world.getBlock(x, y, z);
		if (active && current == NCBlocks.condenserControllerIdle) {
			swap(world, x, y, z, NCBlocks.condenserControllerActive);
		} else if (!active && current == NCBlocks.condenserControllerActive) {
			swap(world, x, y, z, NCBlocks.condenserControllerIdle);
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
		return Item.getItemFromBlock(NCBlocks.condenserControllerIdle);
	}

	public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z, EntityPlayer player) {
		return new ItemStack(NCBlocks.condenserControllerIdle);
	}
}
