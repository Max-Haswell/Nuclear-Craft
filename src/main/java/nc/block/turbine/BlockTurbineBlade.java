package nc.block.turbine;

import java.util.Random;

import nc.block.NCBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.item.Item;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Блок лопаток турбины.
 *
 * Ставится колонной над контроллером: каждый блок добавляет обороты и
 * мощность. Сам по себе блок ничего не делает — его считает контроллер,
 * поэтому у лопаток нет TileEntity и они не шлют пакетов.
 *
 * Ставить лопатки можно только на вал: на дно контроллера или на другую
 * лопатку. Если опору убрали, лопатка выпадает сама.
 */
public class BlockTurbineBlade extends Block {
	
	@SideOnly(Side.CLIENT)
	private IIcon iconSide;
	
	public BlockTurbineBlade() {
		super(Material.iron);
		setHardness(3.0F);
		setResistance(15.0F);
		setStepSound(Block.soundTypeMetal);
	}
	
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister register) {
		this.blockIcon = register.registerIcon("nc:turbine/blade");
		this.iconSide = register.registerIcon("nc:turbine/side");
	}
	
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(int side, int meta) {
		return side < 2 ? this.blockIcon : this.iconSide;
	}
	
	/** Вал растёт только вверх: опора — контроллер или другая лопатка. */
	public boolean canPlaceBlockAt(World world, int x, int y, int z) {
		return world.getBlock(x, y - 1, z) == NCBlocks.turbineBlade
			|| world.getBlock(x, y - 1, z) == NCBlocks.turbineIdle
			|| world.getBlock(x, y - 1, z) == NCBlocks.turbineActive;
	}
	
	public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbour) {
		if (!canPlaceBlockAt(world, x, y, z)) {
			dropBlockAsItem(world, x, y, z, world.getBlockMetadata(x, y, z), 0);
			world.setBlockToAir(x, y, z);
		}
	}
	
	public boolean isOpaqueCube() {
		return false;
	}
	
	public boolean renderAsNormalBlock() {
		return false;
	}
	
	public Item getItemDropped(int meta, Random random, int fortune) {
		return Item.getItemFromBlock(NCBlocks.turbineBlade);
	}
	
	public int quantityDropped(Random random) {
		return 1;
	}
	
	/** Лопатки — часть турбины, поршни их не двигают. */
	public boolean canBePushed() {
		return false;
	}
}
