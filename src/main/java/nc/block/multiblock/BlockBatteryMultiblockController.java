package nc.block.multiblock;

import nc.NuclearCraft;
import nc.block.NCBlocks;
import nc.block.machine.BlockMachine;
import nc.tile.multiblock.TileBatteryMultiblock;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

import java.util.Random;

/** Контроллер мультиблока-батареи. */
public class BlockBatteryMultiblockController extends BlockMachine {

	public BlockBatteryMultiblockController(boolean active) {
		super(active, NuclearCraft.guiIdBatteryMultiblock, "cloud", "largesmoke", "batteryMultiblock");
	}

	public TileEntity createNewTileEntity(World world, int meta) {
		return new TileBatteryMultiblock();
	}

	protected String texturePath() {
		return "multiblock/battery/";
	}

	public static void updateBlockState(boolean active, World world, int x, int y, int z) {
		Block current = world.getBlock(x, y, z);
		if (active && current == NCBlocks.batteryMultiblockControllerIdle) {
			swap(world, x, y, z, NCBlocks.batteryMultiblockControllerActive);
		} else if (!active && current == NCBlocks.batteryMultiblockControllerActive) {
			swap(world, x, y, z, NCBlocks.batteryMultiblockControllerIdle);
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
		return Item.getItemFromBlock(NCBlocks.batteryMultiblockControllerIdle);
	}

	public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z, EntityPlayer player) {
		return new ItemStack(NCBlocks.batteryMultiblockControllerIdle);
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
		if (tile instanceof TileBatteryMultiblock) {
			return ((TileBatteryMultiblock) tile).comparatorStrength();
		}
		return 0;
	}
}
