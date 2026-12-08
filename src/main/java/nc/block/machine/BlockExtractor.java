package nc.block.machine;

import java.util.Random;

import nc.NuclearCraft;
import nc.block.NCBlocks;
import nc.tile.machine.TileExtractor;
import net.minecraft.block.Block;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

/**
 * Блок экстрактора из NuclearCraft 2.19d.
 *
 * Машина первого уровня: разбирает предметы на компоненты без затрат энергии.
 * Технически повторяет остальные машины мода — два состояния, поворот по
 * взгляду игрока и выпадение содержимого при разрушении.
 */
public class BlockExtractor extends BlockMachine {

	public BlockExtractor(boolean active) {
		super(active, NuclearCraft.guiIdExtractor, "reddust", "reddust", "extractor");
	}

	@Override
	public TileEntity createNewTileEntity(World world, int meta) {
		return new TileExtractor();
	}

	public static void updateBlockState(boolean active, World world, int x, int y, int z) {
		int meta = world.getBlockMetadata(x, y, z);
		TileEntity tile = world.getTileEntity(x, y, z);
		keepInventory = true;
		if (active) world.setBlock(x, y, z, NCBlocks.extractorActive);
		else world.setBlock(x, y, z, NCBlocks.extractorIdle);
		keepInventory = false;
		world.setBlockMetadataWithNotify(x, y, z, meta, 2);
		if (tile != null) {
			tile.validate();
			world.setTileEntity(x, y, z, tile);
		}
	}

	@Override
	public Item getItemDropped(int meta, Random random, int fortune) {
		return Item.getItemFromBlock(NCBlocks.extractorIdle);
	}

	@Override
	public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z, EntityPlayer player) {
		return new ItemStack(NCBlocks.extractorIdle);
	}

	@Override
	public void breakBlock(World world, int x, int y, int z, Block oldBlock, int oldMeta) {
		if (!keepInventory) {
			TileExtractor tile = (TileExtractor) world.getTileEntity(x, y, z);
			if (tile != null) {
				for (int i = 0; i < tile.getSizeInventory(); i++) {
					ItemStack stack = tile.getStackInSlot(i);
					if (stack == null) continue;
					float fx = rand.nextFloat() * 0.8F + 0.1F;
					float fy = rand.nextFloat() * 0.8F + 0.1F;
					float fz = rand.nextFloat() * 0.8F + 0.1F;
					while (stack.stackSize > 0) {
						int n = rand.nextInt(21) + 10;
						if (n > stack.stackSize) n = stack.stackSize;
						stack.stackSize -= n;
						EntityItem item = new EntityItem(world, x + fx, y + fy, z + fz, new ItemStack(stack.getItem(), n, stack.getItemDamage()));
						if (stack.hasTagCompound()) item.getEntityItem().setTagCompound((NBTTagCompound) stack.getTagCompound().copy());
						float speed = 0.05F;
						item.motionX = rand.nextGaussian() * speed;
						item.motionY = rand.nextGaussian() * speed + 0.2F;
						item.motionZ = rand.nextGaussian() * speed;
						world.spawnEntityInWorld(item);
					}
				}
				world.func_147453_f(x, y, z, oldBlock);
			}
		}
		super.breakBlock(world, x, y, z, oldBlock, oldMeta);
	}
}
