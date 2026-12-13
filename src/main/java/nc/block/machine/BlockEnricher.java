package nc.block.machine;

import java.util.Random;

import nc.NuclearCraft;
import nc.block.NCBlocks;
import nc.tile.machine.TileEnricher;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

/** Single-block Enricher processor. */
public class BlockEnricher extends BlockMachine {

	public BlockEnricher(boolean active) {
		super(active, NuclearCraft.guiIdEnricher, "depthsuspend", "splash", "enricher");
	}

	@Override
	public TileEntity createNewTileEntity(World world, int metadata) {
		return new TileEnricher();
	}

	public static void updateBlockState(boolean active, World world, int x, int y, int z) {
		int metadata = world.getBlockMetadata(x, y, z);
		TileEntity tile = world.getTileEntity(x, y, z);
		keepInventory = true;
		world.setBlock(x, y, z, active ? NCBlocks.enricherActive : NCBlocks.enricherIdle);
		keepInventory = false;
		world.setBlockMetadataWithNotify(x, y, z, metadata, 2);
		if (tile != null) {
			tile.validate();
			world.setTileEntity(x, y, z, tile);
		}
	}

	@Override
	public Item getItemDropped(int metadata, Random random, int fortune) {
		return Item.getItemFromBlock(NCBlocks.enricherIdle);
	}

	@Override
	public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z, EntityPlayer player) {
		return new ItemStack(NCBlocks.enricherIdle);
	}

	@Override
	public void breakBlock(World world, int x, int y, int z, Block oldBlock, int oldMetadata) {
		if (!keepInventory) {
			TileEntity found = world.getTileEntity(x, y, z);
			if (found instanceof TileEnricher) {
				TileEnricher tile = (TileEnricher) found;
				for (int i = 0; i < tile.getSizeInventory(); i++) {
					ItemStack stack = tile.getStackInSlot(i);
					if (stack == null) continue;
					float dx = rand.nextFloat() * 0.8F + 0.1F;
					float dy = rand.nextFloat() * 0.8F + 0.1F;
					float dz = rand.nextFloat() * 0.8F + 0.1F;
					while (stack.stackSize > 0) {
						int count = Math.min(stack.stackSize, rand.nextInt(21) + 10);
						stack.stackSize -= count;
						EntityItem item = new EntityItem(world, x + dx, y + dy, z + dz,
							new ItemStack(stack.getItem(), count, stack.getItemDamage()));
						if (stack.hasTagCompound()) item.getEntityItem().setTagCompound((NBTTagCompound) stack.getTagCompound().copy());
						float spread = 0.05F;
						item.motionX = rand.nextGaussian() * spread;
						item.motionY = rand.nextGaussian() * spread + 0.2F;
						item.motionZ = rand.nextGaussian() * spread;
						world.spawnEntityInWorld(item);
					}
				}
				world.func_147453_f(x, y, z, oldBlock);
			}
		}
		super.breakBlock(world, x, y, z, oldBlock, oldMetadata);
	}

	@Override
	public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase entity, ItemStack stack) {
		super.onBlockPlacedBy(world, x, y, z, entity, stack);
	}
}
