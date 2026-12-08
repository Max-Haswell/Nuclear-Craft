package nc.block.basic;

import nc.NuclearCraft;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Блок обеднённого топлива из NuclearCraft 2.19d.
 *
 * Каждый такой блок — «сжатая» форма отработавшего топлива: его даёт
 * прессование осколков в твёрдый блок (см. рецепты). Все восемь вариантов
 * отличаются только текстурой, поэтому вместо восьми классов блоков
 * используется один с полем {@code textureName}.
 */
public class BlockDepletedFuel extends Block {

	@SideOnly(Side.CLIENT)
	private IIcon icon;

	private final String textureName;

	public BlockDepletedFuel(String textureName) {
		super(Material.iron);
		this.textureName = textureName;
		setStepSound(Block.soundTypeMetal);
		setHardness(3.0F);
		setResistance(10.0F);
		setHarvestLevel("pickaxe", 0);
		setCreativeTab(NuclearCraft.tabNC);
	}

	@SideOnly(Side.CLIENT)
	@Override
	public void registerBlockIcons(IIconRegister reg) {
		icon = reg.registerIcon("nc:metal/" + textureName);
		this.blockIcon = icon;
	}

	@SideOnly(Side.CLIENT)
	@Override
	public IIcon getIcon(int side, int meta) {
		return icon;
	}

	@Override
	public boolean canCreatureSpawn(net.minecraft.entity.EnumCreatureType type, net.minecraft.world.IBlockAccess world, int x, int y, int z) {
		return false;
	}
}
