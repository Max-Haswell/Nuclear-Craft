package nc.block.fluid;

import net.minecraft.util.IIcon;
import net.minecraftforge.fluids.Fluid;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Жидкость общего вида — основа для всех «обычных» жидкостей 2.19d.
 *
 * В апстриме у каждой жидкости свой класс, но отличаются они только
 * текстурой, плотностью, температурой и вязкостью. Здесь один класс с
 * параметрами: это перенос того же набора жидкостей без тридцати копий
 * ради одной строки конструктора.
 *
 * Текстуры лежат в {@code textures/blocks/fluid/}: {@code liquidstill.png} и
 * {@code liquidflow.png} — обычная жидкость, {@code liquidopaquestill.png} и
 * {@code liquidopaqueflow.png} — непрозрачная (расплав, кислота),
 * {@code gas.png} — газ, {@code plasma.png} — плазма, а
 * {@code steamStill.png}/{@code steamFlowing.png} — паровые жидкости.
 */
public class FluidLiquid extends Fluid {

	/** Состояние: 0 — жидкость, 1 — непрозрачная жидкость, 2 — газ, 3 — плазма, 4 — пар. */
	public static final int LIQUID = 0, OPAQUE = 1, GAS = 2, PLASMA = 3, STEAM = 4;

	private final int kind;

	@SideOnly(Side.CLIENT)
	private IIcon stillIcon;
	@SideOnly(Side.CLIENT)
	private IIcon flowingIcon;

	public FluidLiquid(String name, int kind, int color, int density, int temperature, int viscosity) {
		super(name);
		this.kind = kind;
		setDensity(density);
		setTemperature(temperature);
		setViscosity(viscosity);
		setGaseous(kind == GAS || kind == STEAM);
		setUnlocalizedName(name);
	}

	public FluidLiquid(String name, int kind) {
		this(name, kind, 0xFFFFFF, kind == STEAM ? -10 : kind == GAS ? -20 : 1000,
			kind == STEAM ? 550 : 300, kind == STEAM ? 40 : kind == GAS ? 100 : 1000);
	}

	/** Имя текстуры без папки: общая для всех жидкостей этого вида. */
	public String stillTexture() {
		switch (kind) {
			case OPAQUE: return "fluid/liquidopaquestill";
			case GAS: return "fluid/gas";
			case PLASMA: return "fluid/plasma";
			case STEAM: return "fluid/steamStill";
			default: return "fluid/liquidstill";
		}
	}

	public String flowingTexture() {
		switch (kind) {
			case OPAQUE: return "fluid/liquidopaqueflow";
			case GAS: return "fluid/gas";
			case PLASMA: return "fluid/plasma";
			case STEAM: return "fluid/steamFlowing";
			default: return "fluid/liquidflow";
		}
	}

	/**
	 * Иконки, которые блок жидкости отдаёт при регистрации текстур.
	 *
	 * У {@link Fluid} в 1.7.10 уже есть метод {@code setIcons(IIcon, IIcon)} —
	 * он финальный по смыслу (задаёт поля самого Fluid), поэтому здесь другое
	 * имя, чтобы не переопределять его и не ломать рендер ведра.
	 */
	@SideOnly(Side.CLIENT)
	public void applyIcons(IIcon still, IIcon flowing) {
		this.stillIcon = still;
		this.flowingIcon = flowing;
	}

	@SideOnly(Side.CLIENT)
	@Override
	public IIcon getIcon() {
		return getStillIcon();
	}

	@SideOnly(Side.CLIENT)
	@Override
	public IIcon getStillIcon() {
		return stillIcon;
	}

	@SideOnly(Side.CLIENT)
	@Override
	public IIcon getFlowingIcon() {
		return flowingIcon;
	}
}
