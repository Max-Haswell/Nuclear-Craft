package nc.block.radiation;

import nc.NuclearCraft;
import nc.item.NCItems;
import nc.radiation.RadiationHelper;
import nc.radiation.RadiationWorldData;
import nc.radiation.RadiationWorldDataHolder;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Блок-счётчик Гейгера (Geiger Counter Block).
 *
 * В 2.19d это простой блок, который при щелчке пустой рукой сообщает
 * уровень радиации в чанке. Ни энергии, ни инвентаря у него нет — это
 * ровно датчик, который можно повесить на стену в цеху.
 *
 * Радиацию в чанке в этом порте хранит {@link RadiationWorldData}, поэтому
 * блок читает напрямую оттуда и ничего не кэширует: данные и так в памяти.
 */
public class BlockGeigerBlock extends Block {
	
	@SideOnly(Side.CLIENT)
	private IIcon iconTop;
	
	public BlockGeigerBlock() {
		super(Material.iron);
		setStepSound(Block.soundTypeMetal);
		setResistance(5.0F);
		setHardness(2.0F);
	}
	
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		this.blockIcon = reg.registerIcon("nc:radiation/geigerBlockSide");
		this.iconTop = reg.registerIcon("nc:radiation/geigerBlockTop");
	}
	
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(int side, int meta) {
		return side == 1 || side == 0 ? this.iconTop : this.blockIcon;
	}
	
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		if (world.isRemote) return true;
		// Пустая рука — показать уровень; с предметом — не мешать ставить блоки.
		if (player.getCurrentEquippedItem() != null) return false;
		if (!NuclearCraft.radiationEnabled) {
			player.addChatMessage(new net.minecraft.util.ChatComponentText(
				StatCollector.translateToLocal("nc.chat.radiation_disabled")));
			return true;
		}
		RadiationWorldData data = RadiationWorldDataHolder.get(world);
		double value = data.get(x >> 4, z >> 4);
		player.addChatMessage(new net.minecraft.util.ChatComponentText(
			StatCollector.translateToLocalFormatted("nc.chat.geiger_chunk",
				RadiationHelper.color(value) + RadiationHelper.radsPerTick(value)
					+ net.minecraft.util.EnumChatFormatting.RESET)));
		return true;
	}
}
