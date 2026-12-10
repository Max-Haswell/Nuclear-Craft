package nc.block.multiblock;

import nc.NuclearCraft;
import nc.block.NCBlocks;
import nc.block.machine.BlockMachine;
import nc.tile.multiblock.TileElectrolyserMultiblock;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

import java.util.Random;

/**
 * Контроллер мультиблок-электролизёра из 2.19d.
 *
 * Как и остальные контроллеры: два состояния, поворот по взгляду, свой GUI
 * и общая проверка корпуса. Интерфейс — общий с дистиллером: раскладка
 * «вход / выходы / инвентарь» у них одинаковая.
 */
public class BlockElectrolyserController extends BlockMachine {

	public BlockElectrolyserController(boolean active) {
		super(active, NuclearCraft.guiIdElectrolyserMulti, "cloud", "largesmoke", "electrolyser");
	}

	public TileEntity createNewTileEntity(World world, int meta) {
		return new TileElectrolyserMultiblock();
	}

	protected String texturePath() {
		return "multiblock/electrolyser/";
	}

	public static void updateBlockState(boolean active, World world, int x, int y, int z) {
		Block current = world.getBlock(x, y, z);
		if (active && current == NCBlocks.electrolyserControllerIdle) {
			swap(world, x, y, z, NCBlocks.electrolyserControllerActive);
		} else if (!active && current == NCBlocks.electrolyserControllerActive) {
			swap(world, x, y, z, NCBlocks.electrolyserControllerIdle);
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
		return Item.getItemFromBlock(NCBlocks.electrolyserControllerIdle);
	}

	public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z, EntityPlayer player) {
		return new ItemStack(NCBlocks.electrolyserControllerIdle);
	}
}
