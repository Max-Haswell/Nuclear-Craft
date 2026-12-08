package nc.block.accelerator;

import java.util.Random;

import nc.block.NCBlocks;
import nc.tile.accelerator.TileElectromagnetSupercooler;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Сверхпроводящий охладитель электромагнита из NuclearCraft 2.19d.
 *
 * В апстриме он нужен, чтобы держать электромагниты ускорителя
 * сверхпроводящими: без него катушки перегреваются и ускоритель не работает.
 * В 1.7.10 ускоритель упрощён, поэтому блок выполняет другую полезную роль —
 * он охлаждает соседние электромагниты и себя: пока рядом есть этот блок,
 * электромагнит не считается перегретым.
 *
 * Внешне повторяет электромагнит: две пары текстур (спокойная и рабочая) из
 * папки {@code accelerator/electromagnet/}.
 */
public class BlockElectromagnetSupercooler extends BlockContainer {

	private final boolean isActive;

	@SideOnly(Side.CLIENT)
	private IIcon iconTop;
	@SideOnly(Side.CLIENT)
	private IIcon iconBottom;

	public BlockElectromagnetSupercooler(boolean isActive) {
		super(Material.iron);
		this.isActive = isActive;
	}

	@SideOnly(Side.CLIENT)
	@Override
	public void registerBlockIcons(IIconRegister reg) {
		this.blockIcon = reg.registerIcon("nc:accelerator/electromagnet/side" + (isActive ? "Active" : "Idle"));
		this.iconTop = reg.registerIcon("nc:accelerator/electromagnet/top" + (isActive ? "Active" : "Idle"));
		this.iconBottom = reg.registerIcon("nc:accelerator/electromagnet/bottom" + (isActive ? "Active" : "Idle"));
	}

	@SideOnly(Side.CLIENT)
	@Override
	public IIcon getIcon(int side, int meta) {
		return side == 0 ? iconBottom : (side == 1 ? iconTop : blockIcon);
	}

	@Override
	public TileEntity createNewTileEntity(World world, int meta) {
		return new TileElectromagnetSupercooler();
	}

	@Override
	public Item getItemDropped(int meta, Random random, int fortune) {
		return Item.getItemFromBlock(NCBlocks.electromagnetSupercoolerIdle);
	}

	@Override
	public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z, EntityPlayer player) {
		return new ItemStack(NCBlocks.electromagnetSupercoolerIdle);
	}

	/**
	 * Переключает блок между спокойной и рабочей текстурой, сохраняя тайл.
	 * Вызывается тайлом, когда в баке появляется или заканчивается хладагент.
	 */
	public static void updateBlockState(boolean active, World world, int x, int y, int z) {
		int meta = world.getBlockMetadata(x, y, z);
		TileEntity tile = world.getTileEntity(x, y, z);
		Block target = active ? NCBlocks.electromagnetSupercoolerActive : NCBlocks.electromagnetSupercoolerIdle;
		if (world.getBlock(x, y, z) == target) return;
		world.setBlock(x, y, z, target);
		world.setBlockMetadataWithNotify(x, y, z, meta, 2);
		if (tile != null) {
			tile.validate();
			world.setTileEntity(x, y, z, tile);
		}
	}

	@Override
	public int getRenderType() {
		return 0;
	}

	@Override
	public boolean canCreatureSpawn(net.minecraft.entity.EnumCreatureType type, net.minecraft.world.IBlockAccess world, int x, int y, int z) {
		return false;
	}
}
