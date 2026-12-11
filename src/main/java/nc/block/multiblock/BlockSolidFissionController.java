package nc.block.multiblock;

import java.util.Random;

import nc.NuclearCraft;
import nc.block.NCBlocks;
import nc.block.machine.BlockMachine;
import nc.tile.multiblock.TileSolidFission;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

/** Controller block for the Solid Fuel Fission multiblock. */
public class BlockSolidFissionController extends BlockMachine {

	public BlockSolidFissionController(boolean active) {
		super(active, NuclearCraft.guiIdHeatExchanger, "cloud", "largesmoke", "solidFission");
	}

	@Override
	public TileEntity createNewTileEntity(World world, int meta) {
		return new TileSolidFission();
	}

	@Override
	protected String texturePath() {
		return "salt_fission/";
	}

	public static void updateBlockState(boolean active, World world, int x, int y, int z) {
		Block current = world.getBlock(x, y, z);
		if (active && current == NCBlocks.solidFissionControllerIdle) {
			swap(world, x, y, z, NCBlocks.solidFissionControllerActive);
		} else if (!active && current == NCBlocks.solidFissionControllerActive) {
			swap(world, x, y, z, NCBlocks.solidFissionControllerIdle);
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

	@Override
	public Item getItemDropped(int meta, Random random, int fortune) {
		return Item.getItemFromBlock(NCBlocks.solidFissionControllerIdle);
	}

	@Override
	public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z, EntityPlayer player) {
		return new ItemStack(NCBlocks.solidFissionControllerIdle);
	}

	@Override
	public boolean hasComparatorInputOverride() {
		return true;
	}

	@Override
	public int getComparatorInputOverride(World world, int x, int y, int z, int side) {
		TileEntity tile = world.getTileEntity(x, y, z);
		return tile instanceof TileSolidFission ? ((TileSolidFission) tile).comparatorStrength() : 0;
	}
}
