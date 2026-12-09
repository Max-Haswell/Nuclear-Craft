package nc.block.generator;

import nc.NuclearCraft;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Заглушка сферы термоядерного реактора 2.19d.
 *
 * В апстриме сторона и верх сферы — отдельные блоки-заглушки, которые не
 * ломают установку при разборке. Здесь это два обычных блока-украшения:
 * они нужны, чтобы сфера собиралась по той же схеме, что и в 1.12.2.
 */
public class BlockFusionDummy extends Block {

	private final boolean top;

	public BlockFusionDummy(boolean top) {
		super(Material.iron);
		this.top = top;
		setHardness(5F);
		setResistance(30F);
		setCreativeTab(NuclearCraft.tabNC);
		setStepSound(Block.soundTypeMetal);
	}

	@SideOnly(Side.CLIENT)
	@Override
	public void registerBlockIcons(IIconRegister iconRegister) {
		blockIcon = iconRegister.registerIcon("nc:" + (top ? "fusionDummyTop" : "fusionDummySide"));
	}

	@SideOnly(Side.CLIENT)
	@Override
	public IIcon getIcon(int side, int meta) {
		return blockIcon;
	}
}
