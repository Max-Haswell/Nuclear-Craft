package nc.block.turbine;

import java.util.Random;

import nc.NuclearCraft;
import nc.block.NCBlocks;
import nc.block.machine.BlockMachine;
import nc.tile.turbine.TileTurbine;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

/**
 * Блок контроллера турбины: основание вала лопаток.
 *
 * Устроен как остальные машины мода (два состояния, поворот по взгляду,
 * выпадение содержимого), но текстуры лежат в своей папке turbine и никакого
 * инвентаря у него нет — только энергия и вал над головой.
 */
public class BlockTurbine extends BlockMachine {
	
	public BlockTurbine(boolean active) {
		super(active, NuclearCraft.guiIdTurbine, "cloud", "largesmoke", "turbine");
	}
	
	public TileEntity createNewTileEntity(World world, int meta) {
		return new TileTurbine();
	}
	
	protected String texturePath() {
		return "turbine/";
	}
	
	public static void updateBlockState(boolean active, World world, int x, int y, int z) {
		int meta = world.getBlockMetadata(x, y, z);
		TileEntity tile = world.getTileEntity(x, y, z);
		keepInventory = true;
		world.setBlock(x, y, z, active ? NCBlocks.turbineActive : NCBlocks.turbineIdle);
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
	
	/** Инвентаря у контроллера нет, поэтому ломать нечего — только блок. */
	public void breakBlock(World world, int x, int y, int z, Block oldBlock, int oldMeta) {
		world.removeTileEntity(x, y, z);
	}
}
