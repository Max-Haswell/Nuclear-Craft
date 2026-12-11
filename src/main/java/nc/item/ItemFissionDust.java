package nc.item;

import net.minecraft.item.ItemStack;

/**
 * Пыль деления из 2.19d — {@code ItemFissionDust} апстрима
 * ({@code MetaEnums.FissionDustType}).
 *
 * В 2.19d это отдельный предмет с одиннадцатью метаданными: висмут, радий,
 * полоний, обогащённый протактинием торий, протактиний-233, стронций-90,
 * молибден, рутений-106, цезий-137, прометий-147 и европий-155. Такую пыль
 * дают светящиеся гули и облучатель; из неё же собираются источники тепла
 * пула распада. В порте предмет тот же: имена метаданных совпадают с
 * апстримными ключами локализации, а порядок — с {@code FissionDustType}.
 */
public class ItemFissionDust extends ItemMeta {

	public ItemFissionDust() {
		super("fission_dust", "fission_dust", 11);
	}

	@Override
	public String getUnlocalizedName(ItemStack stack) {
		switch (stack.getItemDamage()) {
			case 0: return "bismuthDust";
			case 1: return "radiumDust";
			case 2: return "poloniumDust";
			case 3: return "tbpDust";
			case 4: return "protactinium233Dust";
			case 5: return "strontium90Dust";
			case 6: return "molybdenumDust";
			case 7: return "ruthenium106Dust";
			case 8: return "caesium137Dust";
			case 9: return "promethium147Dust";
			case 10: return "europium155Dust";
			default: return super.getUnlocalizedName(stack);
		}
	}
}
