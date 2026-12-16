package nc.block.fluid;

import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fluids.BlockFluidClassic;
import net.minecraftforge.fluids.Fluid;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Блок жидкости общего вида: тело для {@link FluidLiquid}.
 *
 * Сам по себе блок ведёт себя как обычная жидкость Forge — растекается,
 * не смешивается с другими жидкостями и не даёт мобам стоять внутри. Вся
 * разница между кисл­отой, расплавом и хладагентом — в параметрах жидкости,
 * поэтому отдельный класс на каждый блок был бы копией.
 */
public class BlockFluidGeneric extends BlockFluidClassic {

	/**
	 * Имена текстур этого блока.
	 *
	 * Поля НЕ помечены {@code @SideOnly(Side.CLIENT)}, хотя используются только
	 * на клиенте: FML на выделенном сервере вырезает клиентские поля из класса,
	 * и присваивание в конструкторе падало бы с {@code NoSuchFieldError:
	 * stillTexture} при регистрации первого же блока жидкости. Тут просто
	 * строки, они ничего не тянут за собой на сервере.
	 */
	private final String stillTexture;
	private final String flowingTexture;

	@SideOnly(Side.CLIENT)
	private net.minecraft.util.IIcon stillIcon;
	@SideOnly(Side.CLIENT)
	private net.minecraft.util.IIcon flowingIcon;

	public BlockFluidGeneric(Fluid fluid, Material material, String stillTexture, String flowingTexture) {
		super(fluid, material);
		this.stillTexture = stillTexture;
		this.flowingTexture = flowingTexture;
		setQuantaPerBlock(8);
	}

	/** Имя спрайта «стоячей» жидкости: его же просят вёдра. */
	public String stillTextureName() {
		return stillTexture;
	}

	/** Match the upstream fluid base: never displace or mix with other liquids. */
	@Override
	public boolean canDisplace(IBlockAccess world, int x, int y, int z) {
		if (world.getBlock(x, y, z).getMaterial().isLiquid()) return false;
		return super.canDisplace(world, x, y, z);
	}

	@Override
	public boolean displaceIfPossible(World world, int x, int y, int z) {
		if (world.getBlock(x, y, z).getMaterial().isLiquid()) return false;
		return super.displaceIfPossible(world, x, y, z);
	}

	@SideOnly(Side.CLIENT)
	@Override
	public void registerBlockIcons(IIconRegister registry) {
		stillIcon = registry.registerIcon("nc:" + stillTexture);
		flowingIcon = registry.registerIcon("nc:" + flowingTexture);
		// Иконки складываем обратно в жидкость: по ним рисуются ведра и баки,
		// и Fluid получает их только через свой блок.
		Fluid fluid = getFluid();
		if (fluid instanceof FluidLiquid) ((FluidLiquid) fluid).applyIcons(stillIcon, flowingIcon);
	}

	@SideOnly(Side.CLIENT)
	@Override
	public net.minecraft.util.IIcon getIcon(int side, int meta) {
		return side == 0 || side == 1 ? stillIcon : flowingIcon;
	}
}
