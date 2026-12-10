package nc.block.multiblock;

import nc.NuclearCraft;
import nc.block.NCBlocks;
import nc.block.machine.BlockMachine;
import nc.tile.multiblock.TileAssemblerMultiblock;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

import java.util.Random;

/** Контроллер мультиблок-сборщика: два состояния, поворот, свой интерфейс. */
public class BlockAssemblerMultiblockController extends BlockMachine {

	public BlockAssemblerMultiblockController(boolean active) {
		super(active, NuclearCraft.guiIdAssemblerMultiblock, "cloud", "largesmoke", "assemblerMultiblock");
	}

	public TileEntity createNewTileEntity(World world, int meta) {
		return new TileAssemblerMultiblock();
	}

	protected String texturePath() {
		return "multiblock/assembler/";
	}

	public static void updateBlockState(boolean active, World world, int x, int y, int z) {
		Block current = world.getBlock(x, y, z);
		if (active && current == NCBlocks.assemblerMultiblockControllerIdle) {
			swap(world, x, y, z, NCBlocks.assemblerMultiblockControllerActive);
		} else if (!active && current == NCBlocks.assemblerMultiblockControllerActive) {
			swap(world, x, y, z, NCBlocks.assemblerMultiblockControllerIdle);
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
		return Item.getItemFromBlock(NCBlocks.assemblerMultiblockControllerIdle);
	}

	public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z, EntityPlayer player) {
		return new ItemStack(NCBlocks.assemblerMultiblockControllerIdle);
	}
}
