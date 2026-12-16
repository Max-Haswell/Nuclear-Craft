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

/** Separate storage-block variants for holmium and dysprosium. */
public class BlockRareEarthBlock extends Block {

	@SideOnly(Side.CLIENT)
	private IIcon[] icons;

	public BlockRareEarthBlock() {
		super(Material.iron);
		setBlockName("rareEarthBlock");
		setCreativeTab(NuclearCraft.tabNC);
		setHardness(3.0F);
		setResistance(10.0F);
		setStepSound(soundTypeMetal);
		setHarvestLevel("pickaxe", 0);
	}

	@SideOnly(Side.CLIENT)
	@Override
	public void registerBlockIcons(IIconRegister registry) {
		icons = new IIcon[] {
			registry.registerIcon("nc:metal/blockBlock15"),
			registry.registerIcon("nc:metal/blockBlock16")
		};
	}

	@SideOnly(Side.CLIENT)
	@Override
	public IIcon getIcon(int side, int meta) {
		return icons[meta == 1 ? 1 : 0];
	}

	@Override
	public int damageDropped(int meta) {
		return meta == 1 ? 1 : 0;
	}

	@SuppressWarnings({"rawtypes", "unchecked"})
	@Override
	public void getSubBlocks(Item item, CreativeTabs tab, List list) {
		list.add(new ItemStack(item, 1, 0));
		list.add(new ItemStack(item, 1, 1));
	}
}
