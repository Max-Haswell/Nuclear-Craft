package nc.itemblock.multiblock;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Предмет-блок порта большой машины.
 *
 * У порта несколько вариантов (энергия, жидкость, предметы, редстоун), и
 * подсказка зависит от метаданных — поэтому она собирается здесь, а не в
 * общем {@link ItemBlockMultiblockPart} с одним ключом на весь блок.
 */
public class ItemBlockLargeMachinePort extends ItemBlockMultiblockPart {

	public ItemBlockLargeMachinePort(Block block) {
		super(block);
		setHasSubtypes(true);
	}

	@Override
	public int getMetadata(int meta) {
		// Без этого все варианты порта ставились бы как энергопорт.
		return meta & 7;
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	@SideOnly(Side.CLIENT)
	@Override
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
		list.add(EnumChatFormatting.GRAY + nc.util.NCChat.text(kindKey(stack.getItemDamage())));
		list.add(EnumChatFormatting.DARK_GRAY + nc.util.NCChat.text("gui.port.hint"));
	}

	/** Ключ подписи по метаданным варианта. */
	public static String kindKey(int meta) {
		switch (meta & 7) {
			case 1: return "gui.port.fluid";
			case 2: return "gui.port.item";
			case 3: return "gui.port.redstone";
			case 4: return "gui.port.computer";
			default: return "gui.port.energy";
		}
	}
}
