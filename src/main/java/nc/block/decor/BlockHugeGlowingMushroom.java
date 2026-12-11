package nc.block.decor;

import java.util.Random;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import nc.NuclearCraft;
import nc.block.NCBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.item.Item;
import net.minecraft.util.IIcon;

/** Cap and stem blocks used by naturally grown giant glowing mushrooms. */
public class BlockHugeGlowingMushroom extends Block {

	@SideOnly(Side.CLIENT)
	private IIcon capIcon;
	@SideOnly(Side.CLIENT)
	private IIcon insideIcon;
	@SideOnly(Side.CLIENT)
	private IIcon stemIcon;

	public BlockHugeGlowingMushroom() {
		super(Material.wood);
		setBlockName("glowingMushroomBlock");
		setBlockTextureName("nc:decor/glowingMushroomBlockSkin");
		setCreativeTab(NuclearCraft.tabNC);
		setHardness(0.2F);
		setStepSound(Block.soundTypeWood);
		setLightLevel(1.0F);
		setHarvestLevel("axe", 0);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister registry) {
		capIcon = registry.registerIcon("nc:decor/glowingMushroomBlockSkin");
		insideIcon = registry.registerIcon("nc:decor/glowingMushroomBlockInside");
		stemIcon = registry.registerIcon("nc:decor/glowingMushroomBlockStem");
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(int side, int metadata) {
		if (metadata == 1) return stemIcon;
		return side == 0 || side == 1 ? insideIcon : capIcon;
	}

	@Override
	public Item getItemDropped(int metadata, Random random, int fortune) {
		return NCBlocks.glowingMushroom == null ? Item.getItemFromBlock(this)
			: Item.getItemFromBlock(NCBlocks.glowingMushroom);
	}

	@Override
	public int quantityDropped(Random random) {
		// Upstream's huge mushroom blocks each have a low chance to drop one
		// small mushroom, rather than yielding one per block.
		return random.nextInt(9) == 0 ? 1 : 0;
	}
}
