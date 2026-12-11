package nc.itemblock.multiblock;

import static nc.util.InfoNC.text;

import nc.itemblock.ItemBlockNC;
import net.minecraft.block.Block;

/**
 * Предмет-блок элемента мультиблока. Подсказка берётся по ключу
 * {@code nc.tooltip.<имя блока>}, поэтому один класс обслуживает все стены,
 * рамы, валы и катушки турбины и солевого реактора.
 *
 * Внимание: при регистрации через
 * {@code GameRegistry.registerBlock(block, ItemBlockMultiblockPart.class, name, tipKey)}
 * Forge ищет конструктор ровно с одним аргументом {@link Block}. Поэтому
 * основной конструктор здесь — одноаргументный (подсказка по имени блока), а
 * вариант с явным ключом оставлен для ручного создания предмета.
 */
public class ItemBlockMultiblockPart extends ItemBlockNC {

	private final String tipKey;

	public ItemBlockMultiblockPart(Block block) {
		this(block, "nc.tooltip." + stripPrefix(block));
	}

	public ItemBlockMultiblockPart(Block block, String tipKey) {
		super(block, text(tipKey));
		this.tipKey = tipKey;
		// Блок с вариантами показывает их в творческой вкладке и в NEI, а
		// предмету для этого нужен флаг подтипов: иначе все три катода
		// получили бы метаданные 0.
		if (block instanceof nc.block.multiblock.BlockMultiblockPart
				&& ((nc.block.multiblock.BlockMultiblockPart) block).variantCount() > 1) {
			setHasSubtypes(true);
		}
	}

	/** Метаданные варианта сохраняются при установке блока. */
	@Override
	public int getMetadata(int meta) {
		return meta;
	}

	/**
	 * Имя варианта: у блока с несколькими вариантами к имени дописывается
	 * номер метаданных, как у предметов мода. Иначе все три катода в
	 * инвентаре назывались бы одинаково.
	 */
	@Override
	public String getUnlocalizedName(net.minecraft.item.ItemStack stack) {
		String base = super.getUnlocalizedName(stack);
		if (field_150939_a instanceof nc.block.multiblock.BlockMultiblockPart
				&& ((nc.block.multiblock.BlockMultiblockPart) field_150939_a).variantCount() > 1) {
			return base + "." + stack.getItemDamage();
		}
		return base;
	}

	/** Ключ подсказки — пригодится отладке и NEI. */
	public String tipKey() {
		return tipKey;
	}

	/**
	 * Приводит техническое имя блока к виду ключа локализации:
	 * {@code fusionElectromagnetTransparentIdle} → {@code fusion_electromagnet_transparent_idle}.
	 * Регистр сохраняется только там, где он уже есть в ключе, поэтому
	 * имена с CamelCase переводятся в snake_case по заглавным буквам.
	 */
	private static String stripPrefix(Block block) {
		String name = block.getUnlocalizedName();
		if (name == null) return "";
		if (name.startsWith("tile.")) name = name.substring(5);
		StringBuilder out = new StringBuilder();
		for (int i = 0; i < name.length(); i++) {
			char c = name.charAt(i);
			if (Character.isUpperCase(c) && i > 0) out.append('_');
			out.append(Character.toLowerCase(c));
		}
		return out.toString();
	}
}
