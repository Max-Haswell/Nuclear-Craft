package nc.block.reactor;

import java.util.Random;

import nc.NuclearCraft;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDoor;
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
 * Двухблочная дверь реактора из NuclearCraft 2.19d.
 *
 * Как и ванильная дверь, занимает две клетки по вертикали и открывается
 * правым кликом. Отличается текстурой (верхняя и нижняя половины нарисованы
 * отдельно) и тем, что в неё нельзя ставить сущности при спавне.
 */
public class BlockReactorDoor extends BlockDoor {

	@SideOnly(Side.CLIENT)
	private IIcon iconUpper;
	@SideOnly(Side.CLIENT)
	private IIcon iconLower;

	public BlockReactorDoor() {
		super(Material.iron);
		setBlockName("reactorDoor");
		setStepSound(Block.soundTypeMetal);
		setHardness(2.0F);
		setResistance(15.0F);
		setHarvestLevel("pickaxe", 0);
		setCreativeTab(NuclearCraft.tabNC);
	}

	@SideOnly(Side.CLIENT)
	@Override
	public void registerBlockIcons(IIconRegister reg) {
		iconUpper = reg.registerIcon("nc:reactor/reactorDoorUpper");
		iconLower = reg.registerIcon("nc:reactor/reactorDoorLower");
	}

	@SideOnly(Side.CLIENT)
	@Override
	public IIcon getIcon(int side, int meta) {
		return (meta & 8) != 0 ? iconUpper : iconLower;
	}

	@SideOnly(Side.CLIENT)
	@Override
	public IIcon getIcon(IBlockAccess world, int x, int y, int z, int side) {
		return getIcon(side, world.getBlockMetadata(x, y, z));
	}

	@Override
	public Item getItemDropped(int meta, Random random, int fortune) {
		return nc.itemblock.reactor.ItemBlockReactorDoor.instance;
	}

	/** Клик по любой половине даёт тот же предмет-установщик двери. */
	@Override
	public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z, EntityPlayer player) {
		return new ItemStack(nc.itemblock.reactor.ItemBlockReactorDoor.instance);
	}

	@Override
	public boolean canCreatureSpawn(net.minecraft.entity.EnumCreatureType type, IBlockAccess world, int x, int y, int z) {
		return false;
	}
}
