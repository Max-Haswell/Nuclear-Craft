package nc.block.multiblock;

import nc.NuclearCraft;
import nc.block.NCBlocks;
import nc.block.machine.BlockMachine;
import nc.tile.multiblock.TileEnergyStorageMultiblock;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

import java.util.Random;

/** Контроллер мультиблок-энергохранилища. */
public class BlockEnergyStorageMultiblockController extends BlockMachine {

	public BlockEnergyStorageMultiblockController(boolean active) {
		super(active, NuclearCraft.guiIdEnergyStorageMultiblock, "cloud", "largesmoke", "storageMultiblock");
	}

	public TileEntity createNewTileEntity(World world, int meta) {
		return new TileEnergyStorageMultiblock();
	}

	protected String texturePath() {
		return "multiblock/storage/";
	}

	public static void updateBlockState(boolean active, World world, int x, int y, int z) {
		Block current = world.getBlock(x, y, z);
		if (active && current == NCBlocks.storageMultiblockControllerIdle) {
			swap(world, x, y, z, NCBlocks.storageMultiblockControllerActive);
		} else if (!active && current == NCBlocks.storageMultiblockControllerActive) {
			swap(world, x, y, z, NCBlocks.storageMultiblockControllerIdle);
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
		return Item.getItemFromBlock(NCBlocks.storageMultiblockControllerIdle);
	}

	public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z, EntityPlayer player) {
		return new ItemStack(NCBlocks.storageMultiblockControllerIdle);
	}

	/**
	 * Компаратор читает заряд пула. У аккумуляторных мультиблоков это
	 * единственный «датчик» без открытия интерфейса: сигнал растёт от 0 до 15
	 * по мере заряда, как у одиночного блока-хранилища.
	 */
	public boolean hasComparatorInputOverride() {
		return true;
	}

	public int getComparatorInputOverride(World world, int x, int y, int z, int side) {
		TileEntity tile = world.getTileEntity(x, y, z);
		if (tile instanceof TileEnergyStorageMultiblock) {
			return ((TileEnergyStorageMultiblock) tile).comparatorStrength();
		}
		return 0;
	}
}
