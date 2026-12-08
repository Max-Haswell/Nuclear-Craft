package nc.block.fluid;

import net.minecraft.util.IIcon;
import net.minecraftforge.fluids.Fluid;

/**
 * Азот — газ из NuclearCraft 2.19d ({@code FluidType.GAS}).
 *
 * Как и остальные газы апстрима, он легче воздуха (отрицательная плотность) и
 * вязкий; в 1.7.10 это обычный {@link Fluid} с блоком {@link BlockNitrogen},
 * чтобы жидкость можно было разлить и увидеть в баках.
 */
public class FluidNitrogen extends Fluid {

	public FluidNitrogen(String name) {
		super(name);
		setLuminosity(0);
		setDensity(-10);
		setViscosity(40);
		setGaseous(true);
		setUnlocalizedName(name);
	}

	@Override
	public IIcon getIcon() {
		return getStillIcon();
	}

	@Override
	public IIcon getStillIcon() {
		return BlockNitrogen.stillIcon;
	}

	@Override
	public IIcon getFlowingIcon() {
		return BlockNitrogen.flowingIcon;
	}
}
