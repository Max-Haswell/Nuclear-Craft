package nc.block.radiation;

import cpw.mods.fml.common.network.internal.FMLNetworkHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import nc.NuclearCraft;
import nc.block.NCBlocks;
import nc.crafting.machine.RadiationScrubberRecipes;
import nc.radiation.RadiationHelper;
import nc.tile.radiation.TileScrubber;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.FluidContainerRegistry;
import net.minecraftforge.fluids.FluidStack;

/** Radiation scrubber block with active/idle appearance and processor GUI. */
public class BlockScrubber extends BlockContainer {

	public final boolean active;

	@SideOnly(Side.CLIENT)
	private IIcon iconTop;
	@SideOnly(Side.CLIENT)
	private IIcon iconFront;

	public BlockScrubber(boolean active) {
		super(Material.iron);
		this.active = active;
		setStepSound(Block.soundTypeMetal);
		setResistance(10.0F);
		setHardness(3.0F);
	}

	@Override
	public TileEntity createNewTileEntity(World world, int meta) {
		return new TileScrubber();
	}

	@Override
	public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
		TileEntity tile = world.getTileEntity(x, y, z);
		if (tile instanceof TileScrubber && !((TileScrubber) tile).isBlockStateSwap()) {
			((TileScrubber) tile).dropContents();
		}
		super.breakBlock(world, x, y, z, block, meta);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		blockIcon = reg.registerIcon("nc:radiation/scrubberSide");
		iconTop = reg.registerIcon("nc:radiation/scrubberTop");
		iconFront = reg.registerIcon("nc:radiation/scrubberFront" + (active ? "Active" : "Idle"));
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(int side, int meta) {
		return side == 1 || side == 0 ? iconTop : (side == meta ? iconFront : blockIcon);
	}

	/** Swap active/idle block while retaining inventory, energy and fluid tanks. */
	public static void setActive(boolean active, World world, int x, int y, int z) {
		Block current = world.getBlock(x, y, z);
		if (!(current instanceof BlockScrubber) || ((BlockScrubber) current).active == active) return;
		int meta = world.getBlockMetadata(x, y, z);
		TileEntity tile = world.getTileEntity(x, y, z);
		TileScrubber scrubber = tile instanceof TileScrubber ? (TileScrubber) tile : null;
		if (scrubber != null) scrubber.setBlockStateSwap(true);
		try {
			world.setBlock(x, y, z, active ? NCBlocks.scrubberActive : NCBlocks.scrubber, meta, 2);
			if (tile != null) {
				tile.validate();
				world.setTileEntity(x, y, z, tile);
			}
			world.markBlockForUpdate(x, y, z);
		} finally {
			if (scrubber != null) scrubber.setBlockStateSwap(false);
		}
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player,
			int side, float hitX, float hitY, float hitZ) {
		if (world.isRemote) return true;
		TileEntity found = world.getTileEntity(x, y, z);
		if (!(found instanceof TileScrubber)) return false;
		TileScrubber tile = (TileScrubber) found;
		ItemStack held = player.getCurrentEquippedItem();

		// Preserve the original block interaction: right-clicking with borax
		// loads one dust, while the inventory GUI and hoppers can load stacks.
		if (held != null && RadiationScrubberRecipes.isBorax(held)) {
			ItemStack one = held.copy();
			one.stackSize = 1;
			int moved = tile.insertBorax(one, true);
			if (moved > 0) {
				if (!player.capabilities.isCreativeMode) {
					held.stackSize--;
					if (held.stackSize <= 0) player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
				}
				player.addChatMessage(new net.minecraft.util.ChatComponentTranslation(
					"nc.chat.scrubber_fuel", String.valueOf(tile.fuelCount())));
			} else {
				player.addChatMessage(new net.minecraft.util.ChatComponentTranslation("nc.chat.scrubber_fuel_full"));
			}
			return true;
		}

		if (held != null && insertFluidContainer(world, player, tile, held)) return true;
		if (held != null && extractFluidContainer(world, player, tile, held)) return true;

		// Keep the old empty-hand output collection and rate readout. With no
		// item output to collect, the ordinary block interaction opens the GUI.
		if (held == null && !player.isSneaking()) {
			ItemStack output = tile.takeOutput();
			if (output != null) {
				int originalSize = output.stackSize;
				player.inventory.addItemStackToInventory(output);
				int remaining = Math.max(0, output.stackSize);
				int collected = originalSize - remaining;
				if (remaining > 0) tile.restoreOutput(output);
				if (collected > 0) {
					player.addChatMessage(new net.minecraft.util.ChatComponentTranslation("nc.chat.scrubber_output",
						String.valueOf(collected), String.valueOf(remaining)));
				} else {
					player.addChatMessage(new net.minecraft.util.ChatComponentTranslation("nc.chat.scrubber_output_full"));
				}
				return true;
			}
			if (tile.outputTank.getFluid() == null) {
				if (tile.lastRemoved > 0D) {
					player.addChatMessage(new net.minecraft.util.ChatComponentTranslation("nc.chat.scrubber_rate",
						RadiationHelper.color(tile.lastRemoved) + RadiationHelper.radsPerTick(tile.lastRemoved)
							+ EnumChatFormatting.RESET, String.valueOf(tile.fuelCount()), String.valueOf(tile.inputFluid)));
				} else {
					player.addChatMessage(new net.minecraft.util.ChatComponentTranslation("nc.chat.scrubber_idle",
						String.valueOf(tile.fuelCount()), String.valueOf(tile.inputFluid)));
				}
			}
		}

		FMLNetworkHandler.openGui(player, NuclearCraft.instance,
			NuclearCraft.guiIdRadiationScrubber, world, x, y, z);
		return true;
	}

	private boolean insertFluidContainer(World world, EntityPlayer player, TileScrubber tile, ItemStack held) {
		FluidStack contained = FluidContainerRegistry.getFluidForFilledItem(held);
		if (contained == null || contained.getFluid() == null
				|| !tile.canFill(ForgeDirection.UNKNOWN, contained.getFluid())) return false;
		ItemStack empty = FluidContainerRegistry.drainFluidContainer(held);
		if (empty == null) return true;
		int accepted = tile.fill(ForgeDirection.UNKNOWN, contained, false);
		if (accepted < contained.amount) {
			player.addChatMessage(new net.minecraft.util.ChatComponentTranslation("nc.chat.scrubber_tank_full"));
			return true;
		}
		tile.fill(ForgeDirection.UNKNOWN, contained, true);
		if (!player.capabilities.isCreativeMode) {
			if (held.stackSize <= 1) {
				player.inventory.setInventorySlotContents(player.inventory.currentItem, empty);
			} else {
				held.stackSize--;
				giveOrDrop(world, player, empty);
			}
		}
		return true;
	}

	private boolean extractFluidContainer(World world, EntityPlayer player, TileScrubber tile, ItemStack empty) {
		if (!FluidContainerRegistry.isEmptyContainer(empty)) return false;
		FluidStack stored = tile.outputTank.getFluid();
		if (stored == null || stored.amount <= 0) return false;
		ItemStack filled = FluidContainerRegistry.fillFluidContainer(stored, empty);
		if (filled == null) return false;
		FluidStack moved = FluidContainerRegistry.getFluidForFilledItem(filled);
		if (moved == null || moved.amount <= 0) return false;
		FluidStack drained = tile.drain(ForgeDirection.UNKNOWN, moved, true);
		if (drained == null || drained.amount != moved.amount) return false;

		if (player.capabilities.isCreativeMode) {
			giveOrDrop(world, player, filled);
		} else if (empty.stackSize <= 1) {
			player.inventory.setInventorySlotContents(player.inventory.currentItem, filled);
		} else {
			empty.stackSize--;
			giveOrDrop(world, player, filled);
		}
		return true;
	}

	private void giveOrDrop(World world, EntityPlayer player, ItemStack stack) {
		if (stack == null) return;
		if (!player.inventory.addItemStackToInventory(stack) && stack.stackSize > 0) {
			EntityItem drop = new EntityItem(world, player.posX, player.posY, player.posZ, stack);
			world.spawnEntityInWorld(drop);
		}
	}
}
