package nc.block.basic;

import java.util.List;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import nc.NuclearCraft;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

/** Dense storage blocks for fertile reactor isotopes. */
public class BlockFertileIsotope extends Block {

	public static final String[] TYPES = {
		"uranium", "neptunium", "plutonium", "americium", "curium", "berkelium", "californium"
	};

	// Keep the storage field common-side; only icon registration/rendering is client-only.
	private final IIcon[] icons = new IIcon[TYPES.length];

	public BlockFertileIsotope() {
		super(Material.rock);
		setBlockName("fertileIsotope");
		setCreativeTab(NuclearCraft.tabNC);
		setHardness(3.0F);
		setResistance(12.0F);
		setStepSound(Block.soundTypeMetal);
		setHarvestLevel("pickaxe", 1);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister registry) {
		for (int i = 0; i < TYPES.length; i++) {
			icons[i] = registry.registerIcon("nc:fertileIsotope/" + TYPES[i]);
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(int side, int metadata) {
		return icons[Math.max(0, Math.min(TYPES.length - 1, metadata))];
	}

	@Override
	public int damageDropped(int metadata) {
		return Math.max(0, Math.min(TYPES.length - 1, metadata));
	}

	@Override
	public int getDamageValue(World world, int x, int y, int z) {
		return world.getBlockMetadata(x, y, z);
	}

	@Override
	public Item getItemDropped(int metadata, java.util.Random random, int fortune) {
		return Item.getItemFromBlock(this);
	}

	@SuppressWarnings({"rawtypes", "unchecked"})
	@Override
	public void getSubBlocks(Item item, CreativeTabs tab, List list) {
		for (int i = 0; i < TYPES.length; i++) {
			list.add(new ItemStack(item, 1, i));
		}
	}
}
