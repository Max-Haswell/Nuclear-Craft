package nc.block.reactor;

import java.util.Random;

import nc.NuclearCraft;
import nc.block.NCBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.BlockTrapDoor;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Люк реактора из NuclearCraft 2.19d.
 *
 * Открывается правым кликом и не пропускает мобов, как остальные блоки
 * реактора. Делается из обшивки реактора (см. рецепты).
 */
public class BlockReactorTrapdoor extends BlockTrapDoor {

	@SideOnly(Side.CLIENT)
	private IIcon icon;

	public BlockReactorTrapdoor() {
		super(Material.iron);
		setBlockName("reactorTrapdoor");
		setStepSound(Block.soundTypeMetal);
		setHardness(2.0F);
		setResistance(15.0F);
		setHarvestLevel("pickaxe", 0);
		setCreativeTab(NuclearCraft.tabNC);
	}

	@SideOnly(Side.CLIENT)
	@Override
	public void registerBlockIcons(IIconRegister reg) {
		icon = reg.registerIcon("nc:reactor/reactorTrapdoor");
		this.blockIcon = icon;
	}

	@SideOnly(Side.CLIENT)
	@Override
	public IIcon getIcon(int side, int meta) {
		return icon;
	}

	@Override
	public Item getItemDropped(int meta, Random random, int fortune) {
		return Item.getItemFromBlock(NCBlocks.reactorTrapdoor);
	}

	@Override
	public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z, EntityPlayer player) {
		return new ItemStack(NCBlocks.reactorTrapdoor);
	}

	@Override
	public boolean canCreatureSpawn(net.minecraft.entity.EnumCreatureType type, IBlockAccess world, int x, int y, int z) {
		return false;
	}
}
