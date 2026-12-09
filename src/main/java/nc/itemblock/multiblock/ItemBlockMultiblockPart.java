package nc.itemblock.multiblock;

import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

/**
 * Предмет-блок элемента мультиблока. Подсказка берётся по ключу
 * {@code nc.tooltip.<имя блока>}, поэтому один класс обслуживает все стены,
 * рамы, валы и катушки турбины и солевого реактора.
 */
public class ItemBlockMultiblockPart extends ItemBlockNC {

	private final String tipKey;

	public ItemBlockMultiblockPart(Block block, String tipKey) {
		super(block, tipKey);
		this.tipKey = tipKey;
	}

	/** Ключ подсказки — пригодится отладке и NEI. */
	public String tipKey() {
		return tipKey;
	}
}
