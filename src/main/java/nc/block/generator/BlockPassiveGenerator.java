package nc.block.generator;

import nc.NuclearCraft;
import nc.tile.generator.TilePassiveGenerator;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Блок пассивного генератора (сборщик гелия, источник воды, генератор
 * булыжника) из NuclearCraft 2.19d.
 *
 * Один класс на все девять блоков: тип ресурса берётся из поля {@link Type},
 * плотность — из {@link #density} (1, 8 или 64). Текстуры — из папки
 * {@code generator/passive/}, файлы названы как ресурс плюс суффикс плотности.
 */
public class BlockPassiveGenerator extends BlockContainer {

	/** Что производит блок. */
	public enum Type {
		HELIUM("heliumCollector"),
		WATER("waterSource"),
		COBBLESTONE("cobblestoneGenerator"),
		NITROGEN("nitrogenCollector"),
		/** Аргон — тяжёлый инертный газ, лучший после гелия газ давления. */
		ARGON("argonCollector"),
		/** Неон — инертный газ с той же эффективностью, что и аргон. */
		NEON("neonCollector");

		public final String textureName;

		Type(String textureName) {
			this.textureName = textureName;
		}
	}

	public final Type type;
	/** 1 — обычный, 8 — компактный, 64 — плотный. */
	public final int density;

	@SideOnly(Side.CLIENT)
	private IIcon iconTop;
	@SideOnly(Side.CLIENT)
	private IIcon iconSide;

	public BlockPassiveGenerator(Type type, int density) {
		super(Material.iron);
		this.type = type;
		this.density = density;
		setStepSound(Block.soundTypeMetal);
		setHardness(3.0F);
		setResistance(10.0F);
		setCreativeTab(NuclearCraft.tabNC);
	}

	@SideOnly(Side.CLIENT)
	@Override
	public void registerBlockIcons(IIconRegister reg) {
		String suffix = density >= 64 ? "Dense" : (density >= 8 ? "Compact" : "");
		this.blockIcon = reg.registerIcon("nc:generator/passive/" + type.textureName + suffix);
		this.iconSide = this.blockIcon;
		this.iconTop = this.blockIcon;
	}

	@SideOnly(Side.CLIENT)
	@Override
	public IIcon getIcon(int side, int meta) {
		return side == 1 ? this.iconTop : (side == 0 ? this.blockIcon : this.iconSide);
	}

	@Override
	public TileEntity createNewTileEntity(World world, int meta) {
		TilePassiveGenerator.Type tileType;
		if (type == Type.HELIUM) tileType = TilePassiveGenerator.Type.HELIUM;
		else if (type == Type.WATER) tileType = TilePassiveGenerator.Type.WATER;
		else if (type == Type.NITROGEN) tileType = TilePassiveGenerator.Type.NITROGEN;
		else if (type == Type.ARGON) tileType = TilePassiveGenerator.Type.ARGON;
		else if (type == Type.NEON) tileType = TilePassiveGenerator.Type.NEON;
		else tileType = TilePassiveGenerator.Type.COBBLESTONE;
		return new TilePassiveGenerator(tileType, density);
	}

	/** Светится слабо: снаружи видно, что блок работает. */
	@Override
	public int getLightValue(IBlockAccess world, int x, int y, int z) {
		return density >= 8 ? 7 : 0;
	}

	@Override
	public boolean isOpaqueCube() {
		return true;
	}

	@Override
	public int getRenderType() {
		return 0;
	}
}
