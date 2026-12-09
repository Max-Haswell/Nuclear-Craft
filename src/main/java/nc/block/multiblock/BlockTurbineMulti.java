package nc.block.multiblock;

import java.util.Random;

import nc.NuclearCraft;
import nc.block.NCBlocks;
import nc.block.machine.BlockMachine;
import nc.tile.multiblock.TileTurbine;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

/**
 * Блок контроллера турбины 2.19d.
 *
 * Текстуры — своя папка {@code multiblock} с префиксом turbine, поэтому
 * контроллер рисуется как в апстриме: отдельный фронт включённого и
 * выключенного состояния, бока, верх и низ.
 */
public class BlockTurbineMulti extends BlockMachine {

	public BlockTurbineMulti(boolean active) {
		super(active, NuclearCraft.guiIdHeatExchanger, "cloud", "largesmoke", "turbine");
	}

	public TileEntity createNewTileEntity(World world, int meta) {
		return new TileTurbine();
	}

	protected String texturePath() {
		return "multiblock/turbine/";
	}

	public static void updateBlockState(boolean active, World world, int x, int y, int z) {
		Block current = world.getBlock(x, y, z);
		if (active && current == NCBlocks.turbineIdle) {
			swap(world, x, y, z, NCBlocks.turbineActive);
		} else if (!active && current == NCBlocks.turbineActive) {
			swap(world, x, y, z, NCBlocks.turbineIdle);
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
		return Item.getItemFromBlock(NCBlocks.turbineIdle);
	}

	public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z, EntityPlayer player) {
		return new ItemStack(NCBlocks.turbineIdle);
	}
}
