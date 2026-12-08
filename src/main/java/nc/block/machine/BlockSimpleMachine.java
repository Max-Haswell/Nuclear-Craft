package nc.block.machine;

import nc.NuclearCraft;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Простой одноблочный механизм без собственного GUI и без переключения
 * «работает/простаивает».
 *
 * Используется для блоков 2.19d, у которых роль блока — только хранилище или
 * переадресация (буфер, мусорка, интерфейс машины, активный охладитель).
 * Внешне — обычный куб с одной текстурой из папки {@code machine/}: в апстриме
 * у этих блоков тоже нет выраженного фронта, все грани одинаковые.
 */
public class BlockSimpleMachine extends BlockContainer {

	private final Class<? extends TileEntity> tileClass;
	private final String textureName;

	public BlockSimpleMachine(String textureName, Material material, Class<? extends TileEntity> tileClass) {
		super(material);
		this.textureName = textureName;
		this.tileClass = tileClass;
		setStepSound(Block.soundTypeMetal);
		setHardness(3.0F);
		setResistance(10.0F);
		setCreativeTab(NuclearCraft.tabNC);
	}

	public String getTextureName() {
		return textureName;
	}

	@SideOnly(Side.CLIENT)
	@Override
	public void registerBlockIcons(IIconRegister reg) {
		this.blockIcon = reg.registerIcon("nc:machine/" + textureName);
	}

	@SideOnly(Side.CLIENT)
	@Override
	public IIcon getIcon(int side, int meta) {
		return this.blockIcon;
	}

	@Override
	public TileEntity createNewTileEntity(World world, int meta) {
		try {
			return tileClass.newInstance();
		} catch (Throwable t) {
			return null;
		}
	}

	@Override
	public int getRenderType() {
		return 0;
	}

	@Override
	public boolean isOpaqueCube() {
		return true;
	}
}
