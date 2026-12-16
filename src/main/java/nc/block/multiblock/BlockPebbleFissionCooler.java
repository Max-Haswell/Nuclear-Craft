package nc.block.multiblock;

import java.util.ArrayList;
import java.util.List;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import nc.NuclearCraft;
import nc.block.fluid.ProcessorFluids;
import nc.tile.multiblock.TilePebbleFissionCooler;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

/** Sixteen coolant-specific Pebble Fission gas coolers, stored as metadata variants. */
public class BlockPebbleFissionCooler extends BlockContainer {

	@SideOnly(Side.CLIENT)
	private IIcon[] icons;

	public BlockPebbleFissionCooler() {
		super(Material.iron);
		setHardness(3F);
		setResistance(15F);
		setStepSound(soundTypeStone);
		setHarvestLevel("pickaxe", 0);
		setCreativeTab(NuclearCraft.tabNC);
	}

	@SideOnly(Side.CLIENT)
	@Override
	public void registerBlockIcons(IIconRegister register) {
		icons = new IIcon[ProcessorFluids.GAS_COOLANTS.length];
		for (int i = 0; i < icons.length; i++) {
			icons[i] = register.registerIcon("nc:pebble_fission_cooler/" + ProcessorFluids.GAS_COOLANTS[i]);
		}
	}

	@SideOnly(Side.CLIENT)
	@Override
	public IIcon getIcon(int side, int meta) {
		return icons[meta < 0 || meta >= icons.length ? 0 : meta];
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	@SideOnly(Side.CLIENT)
	@Override
	public void getSubBlocks(Item item, CreativeTabs tab, List list) {
		for (int i = 0; i < ProcessorFluids.GAS_COOLANTS.length; i++) {
			list.add(new ItemStack(item, 1, i));
		}
	}

	@Override
	public int damageDropped(int meta) {
		return meta < 0 || meta >= ProcessorFluids.GAS_COOLANTS.length ? 0 : meta;
	}

	private ItemStack coolerDrop(World world, int x, int y, int z, int meta) {
		ItemStack drop = new ItemStack(this, 1, damageDropped(meta));
		TileEntity tile = world.getTileEntity(x, y, z);
		if (tile instanceof TilePebbleFissionCooler
				&& ((TilePebbleFissionCooler) tile).isLegacyUniversalCoolant()) {
			NBTTagCompound tag = new NBTTagCompound();
			tag.setBoolean("legacyUniversalCoolant", true);
			drop.setTagCompound(tag);
		}
		return drop;
	}

	@Override
	public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int meta, int fortune) {
		ArrayList<ItemStack> drops = new ArrayList<ItemStack>();
		drops.add(coolerDrop(world, x, y, z, meta));
		return drops;
	}

	@Override
	public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z, EntityPlayer player) {
		return coolerDrop(world, x, y, z, world.getBlockMetadata(x, y, z));
	}

	@Override
	public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
		super.onBlockPlacedBy(world, x, y, z, placer, stack);
		if (stack == null || !stack.hasTagCompound()
				|| !stack.getTagCompound().getBoolean("legacyUniversalCoolant")) return;
		TileEntity tile = world.getTileEntity(x, y, z);
		if (tile instanceof TilePebbleFissionCooler) {
			((TilePebbleFissionCooler) tile).setLegacyUniversalCoolant(true);
		}
	}

	@Override
	public TileEntity createNewTileEntity(World world, int meta) {
		return new TilePebbleFissionCooler();
	}

	@Override
	public int getRenderType() {
		return 0;
	}

	@Override
	public boolean isOpaqueCube() {
		return true;
	}
}
