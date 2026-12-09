package nc.block.accelerator;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Электромагнит ускорителя 2.19d — блок кольца синхротрона.
 *
 * В апстриме он двухсостоянийный (idle/active), как и остальные машины, но
 * собственного тайла не имеет: состояние переключает сам ускоритель. Здесь
 * так же — два блока, отличающихся только текстурой, чтобы кольцо можно было
 * собрать без тайлов на каждом блоке.
 */
public class BlockAcceleratorElectromagnet extends Block {

	private final boolean active;

	@SideOnly(Side.CLIENT)
	private IIcon iconTop;

	public BlockAcceleratorElectromagnet(boolean active) {
		super(Material.iron);
		this.active = active;
		setHardness(5F);
		setResistance(20F);
	}

	@SideOnly(Side.CLIENT)
	@Override
	public void registerBlockIcons(IIconRegister iconRegister) {
		String state = active ? "Active" : "Idle";
		blockIcon = iconRegister.registerIcon("nc:accelerator/electromagnet/accelSide" + state);
		iconTop = iconRegister.registerIcon("nc:accelerator/electromagnet/accelTop" + state);
	}

	@SideOnly(Side.CLIENT)
	@Override
	public IIcon getIcon(int side, int meta) {
		return side == 0 || side == 1 ? iconTop : blockIcon;
	}
}
