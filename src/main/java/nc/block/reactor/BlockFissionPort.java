package nc.block.reactor;

import nc.NuclearCraft;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Порт реактора деления 2.19d.
 *
 * В апстриме он ставится в стенку корпуса вместо обшивки и открывает доступ к
 * инвентарю и энергии контроллера для автоматизации. В порте трубы и машины
 * из мода и так видят соседние тайлы, поэтому порт работает как обычный
 * элемент корпуса: его можно ставить в стенку, и он не ломает структуру.
 *
 * Собственного тайла у блока нет — это осознанное упрощение: держать тайл
 * ради переадресации вызовов на контроллер дороже, чем дать трубам доступ
 * к нему напрямую.
 */
public class BlockFissionPort extends Block {

	public BlockFissionPort() {
		super(Material.iron);
		setHardness(5F);
		setResistance(20F);
	}

	@SideOnly(Side.CLIENT)
	@Override
	public void registerBlockIcons(IIconRegister iconRegister) {
		blockIcon = iconRegister.registerIcon("nc:fissionPort");
	}

	@SideOnly(Side.CLIENT)
	@Override
	public IIcon getIcon(int side, int meta) {
		return blockIcon;
	}

	/** Порт — часть корпуса, поэтому твореская вкладка и звук как у обшивки. */
	public Block setup() {
		setCreativeTab(NuclearCraft.tabNC);
		setStepSound(Block.soundTypeMetal);
		return this;
	}
}
