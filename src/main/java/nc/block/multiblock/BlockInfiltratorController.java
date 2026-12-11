package nc.block.multiblock;

import nc.NuclearCraft;
import nc.block.NCBlocks;
import nc.block.machine.BlockMachine;
import nc.tile.multiblock.TileInfiltratorMultiblock;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

import java.util.Random;

/**
 * Контроллер мультиблок-инфильтратора из 2.19d.
 *
 * Как и остальные контроллеры мода: два состояния (idle/active), поворот по
 * взгляду игрока, свой интерфейс и общая проверка корпуса.
 */
public class BlockInfiltratorController extends BlockMachine {

	public BlockInfiltratorController(boolean active) {
		super(active, NuclearCraft.guiIdInfiltrator, "cloud", "largesmoke", "infiltrator");
	}

	public TileEntity createNewTileEntity(World world, int meta) {
		return new TileInfiltratorMultiblock();
	}

	protected String texturePath() {
		return "multiblock/infiltrator/";
	}

	public static void updateBlockState(boolean active, World world, int x, int y, int z) {
		Block current = world.getBlock(x, y, z);
		if (active && current == NCBlocks.infiltratorControllerIdle) {
			swap(world, x, y, z, NCBlocks.infiltratorControllerActive);
		} else if (!active && current == NCBlocks.infiltratorControllerActive) {
			swap(world, x, y, z, NCBlocks.infiltratorControllerIdle);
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
		return Item.getItemFromBlock(NCBlocks.infiltratorControllerIdle);
	}

	public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z, EntityPlayer player) {
		return new ItemStack(NCBlocks.infiltratorControllerIdle);
	}
}
