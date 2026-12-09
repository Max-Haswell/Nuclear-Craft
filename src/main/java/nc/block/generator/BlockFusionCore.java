package nc.block.generator;

import nc.NuclearCraft;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Ядро термоядерного реактора 2.19d.
 *
 * В апстриме это центральный блок многоблочной сферы: вокруг него выложены
 * электромагниты, а сам он держит плазму. Порт использует свою, уже рабочую
 * схему реактора (fusionReactor), поэтому блок зарегистрирован как
 * декоративно-структурный: он ставится в центр и даёт понять, где именно
 * находится сердце установки.
 */
public class BlockFusionCore extends Block {

	@SideOnly(Side.CLIENT)
	private IIcon iconTop;
	@SideOnly(Side.CLIENT)
	private IIcon iconFoot;

	public BlockFusionCore() {
		super(Material.iron);
		setHardness(8F);
		setResistance(60F);
		setCreativeTab(NuclearCraft.tabNC);
		setStepSound(Block.soundTypeMetal);
	}

	@SideOnly(Side.CLIENT)
	@Override
	public void registerBlockIcons(IIconRegister iconRegister) {
		blockIcon = iconRegister.registerIcon("nc:fusion_core/plain_face");
		iconTop = iconRegister.registerIcon("nc:fusion_core/top");
		iconFoot = iconRegister.registerIcon("nc:fusion_core/core_foot");
	}

	@SideOnly(Side.CLIENT)
	@Override
	public IIcon getIcon(int side, int meta) {
		return side == 0 ? iconFoot : (side == 1 ? iconTop : blockIcon);
	}
}
