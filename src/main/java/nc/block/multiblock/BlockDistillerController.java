package nc.block.multiblock;

import nc.NuclearCraft;
import nc.block.NCBlocks;
import nc.block.machine.BlockMachine;
import nc.tile.multiblock.TileDistiller;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

import java.util.Random;

/**
 * Контроллер дистиллера — мультиблока из 2.19d.
 *
 * Ведёт себя как остальные контроллеры мода: два состояния (idle/active),
 * поворот по взгляду игрока и свой GUI. Структуру проверяет общее ядро
 * мультиблоков, поэтому сам блок ничего про корпус не знает.
 */
public class BlockDistillerController extends BlockMachine {

	public BlockDistillerController(boolean active) {
		super(active, NuclearCraft.guiIdDistiller, "cloud", "largesmoke", "distiller");
	}

	public TileEntity createNewTileEntity(World world, int meta) {
		return new TileDistiller();
	}

	protected String texturePath() {
		// Набор текстур контроллера — как у конденсатора: своя папка.
		return "multiblock/distiller/";
	}

	public static void updateBlockState(boolean active, World world, int x, int y, int z) {
		Block current = world.getBlock(x, y, z);
		if (active && current == NCBlocks.distillerControllerIdle) {
			swap(world, x, y, z, NCBlocks.distillerControllerActive);
		} else if (!active && current == NCBlocks.distillerControllerActive) {
			swap(world, x, y, z, NCBlocks.distillerControllerIdle);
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
		return Item.getItemFromBlock(NCBlocks.distillerControllerIdle);
	}

	public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z, EntityPlayer player) {
		return new ItemStack(NCBlocks.distillerControllerIdle);
	}
}
