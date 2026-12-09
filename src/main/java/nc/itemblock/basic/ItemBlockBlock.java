package nc.itemblock.basic;

import java.util.List;

import nc.itemblock.ItemBlockMeta;
import nc.util.InfoNC;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

public class ItemBlockBlock extends ItemBlockMeta {

	public ItemBlockBlock(Block block) {
		super(block);
	}

	public String getUnlocalizedName(ItemStack stack) {
		switch (stack.getItemDamage()) {
			case 0: return "copperBlock";
			case 1: return "tinBlock";
			case 2: return "leadBlock";
			case 3: return "silverBlock";
			case 4: return "uraniumBlock";
			case 5: return "thoriumBlock";
			case 6: return "bronzeBlock";
			case 7: return "toughBlock";
			case 8: return "lithiumBlock";
			case 9: return "boronBlock";
			case 10: return "magnesiumBlock";
			case 11: return "berylliumBlock";
			case 12: return "zirconiumBlock";
			case 13: return "manganeseBlock";
			case 14: return "aluminiumBlock";
			default: return this.getUnlocalizedName();
		}
	}
	
	/**
	 * Бериллиевый блок в реакторе работает модератором, как графит: подсказка
	 * должна это объяснять. Остальные блоки металлов — просто слитки в кубе.
	 */
	@SuppressWarnings({"rawtypes"})
	@Override
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
		super.addInformation(stack, player, list, advanced);
		if (stack.getItemDamage() == 11) InfoNC.infoFull(list, "nc.tooltip.beryllium_moderator");
	}

	public String[] info(String string) {
		String[] inf = {
			string
		};
		return inf;
	}
}