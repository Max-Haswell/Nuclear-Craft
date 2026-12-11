package nc.block.radiation;

import nc.block.NCBlocks;
import nc.radiation.RadiationHelper;
import nc.tile.radiation.TileScrubber;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Блок скруббера радиации.
 *
 * Два состояния (обычное и работающее) — как у машин, чтобы было видно, тратит
 * ли он топливо. Щелчок пустой рукой показывает, сколько фона снимает блок за
 * шаг; щелчок бурой загружает её как топливо, а пустая рука забирает
 * образовавшуюся облучённую буру.
 */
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

	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		this.blockIcon = reg.registerIcon("nc:radiation/scrubberSide");
		this.iconTop = reg.registerIcon("nc:radiation/scrubberTop");
		this.iconFront = reg.registerIcon("nc:radiation/scrubberFront" + (active ? "Active" : "Idle"));
	}
	
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(int side, int meta) {
		return side == 1 || side == 0 ? this.iconTop : (side == meta ? this.iconFront : this.blockIcon);
	}
	
	/** Переключить состояние блока, сохранив тайл. */
	public static void setActive(boolean active, World world, int x, int y, int z) {
		Block current = world.getBlock(x, y, z);
		if (!(current instanceof BlockScrubber)) return;
		if (((BlockScrubber) current).active == active) return;
		int meta = world.getBlockMetadata(x, y, z);
		TileEntity tile = world.getTileEntity(x, y, z);
		// Ровно как у машин: ставим новый блок, возвращаем тайл на место и
		// переносим ему мету. Так запас топлива и продукт не теряются при включении.
		TileScrubber scrubberTile = tile instanceof TileScrubber ? (TileScrubber) tile : null;
		if (scrubberTile != null) scrubberTile.setBlockStateSwap(true);
		try {
			world.setBlock(x, y, z, active ? NCBlocks.scrubberActive : NCBlocks.scrubber);
			world.setBlockMetadataWithNotify(x, y, z, meta, 2);
			if (tile != null) {
				tile.validate();
				world.setTileEntity(x, y, z, tile);
			}
		} finally {
			if (scrubberTile != null) scrubberTile.setBlockStateSwap(false);
		}
	}
	
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		if (world.isRemote) return true;
		TileScrubber tile = (TileScrubber) world.getTileEntity(x, y, z);
		if (tile == null) return false;
		
		ItemStack held = player.getCurrentEquippedItem();
		if (held != null) {
			// Как в RadiationScrubberRecipes 2.19d: одна пыль буры даёт один шаг.
			if (!isDustBorax(held)) return false;
			if (!tile.addFuel(1)) {
				player.addChatMessage(new net.minecraft.util.ChatComponentTranslation("nc.chat.scrubber_fuel_full"));
				return true;
			}
			if (!player.capabilities.isCreativeMode) held.stackSize--;
			if (held.stackSize <= 0) player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
			player.addChatMessage(new net.minecraft.util.ChatComponentTranslation("nc.chat.scrubber_fuel",
				String.valueOf(tile.fuel)));
			return true;
		}

		// Пустая рука сначала забирает накопившуюся облучённую буру.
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
		
		// Пустая рука без готового продукта — отчёт о скорости очистки.
		if (tile.lastRemoved > 0D) {
			player.addChatMessage(new net.minecraft.util.ChatComponentTranslation("nc.chat.scrubber_rate",
				RadiationHelper.color(tile.lastRemoved) + RadiationHelper.radsPerTick(tile.lastRemoved)
					+ net.minecraft.util.EnumChatFormatting.RESET, String.valueOf(tile.fuel)));
		} else {
			player.addChatMessage(new net.minecraft.util.ChatComponentTranslation("nc.chat.scrubber_idle",
				String.valueOf(tile.fuel)));
		}
		return true;
	}
	
	private static boolean isDustBorax(ItemStack stack) {
		int[] ids = net.minecraftforge.oredict.OreDictionary.getOreIDs(stack);
		for (int i = 0; i < ids.length; i++) {
			if ("dustBorax".equals(net.minecraftforge.oredict.OreDictionary.getOreName(ids[i]))) return true;
		}
		return false;
	}
}
