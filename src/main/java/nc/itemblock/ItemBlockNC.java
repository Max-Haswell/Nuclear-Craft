package nc.itemblock;

import java.util.List;

import nc.util.InfoNC;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class ItemBlockNC extends ItemBlock {
	
	String[] info;
	/** Блок, к которому относится предмет: нужен для иконки в инвентаре. */
	private final Block block;

	public ItemBlockNC(Block block, String... lines) {
		super(block);
		this.block = block;
		String[] strings = new String[lines.length];
		for (int i = 0; i < lines.length; i++) {
			strings[i] = lines[i];
		}
		info = strings;
	}

	/**
	 * Иконка предмета-блока в инвентаре, NEI и на земле.
	 *
	 * В 1.7.10 по умолчанию берётся грань «верх» блока с метаданными 0. Для
	 * машин это плохо: у них верх — служебная текстура, а фронт (и
	 * отдельный статичный кадр) отдаётся только для грани 3 с метой 0.
	 * Поэтому запрашиваем иконку явно у блока: getIcon(3, 0) у BlockMachine
	 * возвращает свой iconItem, у остальных блоков — обычную грань.
	 */
	@SideOnly(Side.CLIENT)
	public IIcon getIconFromDamage(int meta) {
		int iconMeta = this.block instanceof nc.block.multiblock.BlockMultiblockPart
			|| this.block instanceof nc.block.multiblock.BlockPebbleFissionCooler ? meta : 0;
		return this.block.getIcon(3, iconMeta);
	}

	@SuppressWarnings({ "rawtypes" })
	public void addInformation(ItemStack itemStack, EntityPlayer player, List list, boolean whatIsThis) {
        super.addInformation(itemStack, player, list, whatIsThis);
        // Пустые строки-разделители не считаем описанием
        boolean any = false;
        for (int i = 0; i < info.length; i++) {
            if (info[i] != null && !info[i].trim().isEmpty()) any = true;
        }
        if (any) InfoNC.infoFull(list, info);
    }
}
