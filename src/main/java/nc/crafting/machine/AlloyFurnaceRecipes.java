package nc.crafting.machine;

import java.util.ArrayList;

import nc.crafting.NCRecipeHelper;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

/**
 * Рецепты плавильной печи (Alloy Furnace).
 *
 * В NuclearCraft 2.19d это сплавление двух предметов в один: медь с оловом
 * дают бронзу, графит с алмазом — твёрдый углерод, и так далее. В 1.12.2
 * почти вся таблица опирается на слитки чужих модов (EnderIO, Thermal
 * Foundation, Tinkers, Immersive Engineering, Advanced Rocketry), которых в
 * сборке 1.7.10 может не быть вовсе.
 *
 * Поэтому рецепты делятся на две группы:
 *  - сплавы из материалов самого мода — добавляются всегда;
 *  - сплавы с чужими слитками — только если такой металл есть в словаре руд.
 * Отсутствие чужого металла не считается ошибкой и не пишется в лог: это
 * штатная ситуация, а не поломка рецепта.
 */
public class AlloyFurnaceRecipes extends NCRecipeHelper {
	
	private static final AlloyFurnaceRecipes recipes = new AlloyFurnaceRecipes();
	
	public AlloyFurnaceRecipes() {
		super(2, 1);
	}
	
	public static final NCRecipeHelper instance() {
		return recipes;
	}
	
	public void addRecipes() {
		// --- сплавы из материалов мода (есть всегда) ---
		ingot("ingotCopper", 3, "ingotTin", 1, "ingotBronze", 4);
		// Диоксид марганца в 1.7.10 зарегистрирован как пыль, слитка нет
		ingotAny(new String[] { "ingotLithium" }, 1,
			new String[] { "ingotManganeseDioxide", "dustManganeseDioxide" }, 1,
			"ingotLithiumManganeseDioxide", 2);
		ingot("ingotMagnesium", 1, "ingotBoron", 2, "ingotMagnesiumDiboride", 3);
		
		// Графит с алмазом дают твёрдый углерод — в 2.19d это «gem»-рецепт
		ingot("ingotGraphite", 2, "gemDiamond", 1, "ingotHardCarbon", 2);
		
		// Термопроводящая керамика теплообменника: твёрдый углерод + бор
		ingot("ingotHardCarbon", 1, "ingotBoron", 1, "ingotThermoconducting", 1);
		// Кремний в 1.7.10 дают разные моды под разными именами, поэтому
		// перебираем все известные варианты, а без кремния карбид просто
		// выплавляется из песка и графита (рецепт в NCRecipeRegistry).
		ingotAny(new String[] { "itemSilicon", "ingotSilicon", "dustSilicon" }, 1,
			new String[] { "ingotGraphite" }, 1, "ingotSiliconCarbide", 1);

		// --- сплавы с чужими металлами: только если металл есть в сборке ---
		ingot("ingotGold", 1, "ingotSilver", 1, "ingotElectrum", 2);
		ingot("ingotIron", 2, "ingotNickel", 1, "ingotInvar", 3);
		ingot("ingotCopper", 1, "ingotNickel", 1, "ingotConstantan", 2);
		ingot("ingotCopper", 3, "ingotZinc", 1, "ingotBrass", 4);
		// Алюминий в сборках 1.7.10 пишут и как Aluminum, и как Aluminium
		ingotAny(new String[] { "ingotAluminum", "ingotAluminium" }, 3, new String[] { "ingotCopper" }, 1,
			"ingotAluminumBrass", 4);
		
		// --- сплавы, которым нужны слитки, отсутствующие в 1.7.10 ---
		// Сталь (железо + графит) появится, если её добавит другой мод:
		// тогда заработает и цепочка «сталь -> ферробор -> сплав Tough».
		ingot("ingotIron", 1, "ingotGraphite", 1, "ingotSteel", 1);
		ingot("ingotSteel", 1, "ingotBoron", 1, "ingotFerroboron", 2);
		ingot("ingotFerroboron", 1, "ingotLithium", 1, "ingotTough", 2);

		// --- сплавы 2.19d, которых в порте не было ---
		// Сибуити, олово-серебро и свинец-платина — классические сплавы 3:1.
		ingot("ingotCopper", 3, "ingotSilver", 1, "ingotShibuichi", 4);
		ingot("ingotTin", 3, "ingotSilver", 1, "ingotTinSilver", 4);
		ingot("ingotLead", 3, "ingotPlatinum", 1, "ingotLeadPlatinum", 4);
		// Экстремальный сплав и циркалой — из уже перенесённых металлов.
		ingot("ingotTough", 1, "ingotHardCarbon", 1, "ingotExtreme", 1);
		ingot("ingotZirconium", 7, "ingotTin", 1, "ingotZircaloy", 8);
		// HSLA-сталь: железо и углерод-марганцевая смесь.
		ingot("ingotIron", 15, "dustCMnBlend", 1, "ingotHSLASteel", 16);
		// Дополнительные сплавы 2.19d: цирконий-молибден для солевого
		// реактора и Hastelloy при наличии внешнего слитка Nichrome.
		ingot("ingotZirconium", 1, "dustMolybdenum", 15, "ingotZirconiumMolybdenum", 16);
		ingot("ingotNichrome", 3, "dustMolybdenum", 1, "ingotHastelloy", 4);
		// Ферробор и сталь нужны турбине: если в сборке нет готовой стали,
		// её получают из железа и графита (рецепт выше уже это делает).
	}
	
	/**
	 * Сплавление слитков: {@code in1 x size1 + in2 x size2 -> out x sizeOut}.
	 *
	 * Если нужного металла нет в словаре руд, рецепт просто не добавляется:
	 * машина не должна показывать в NEI рецепт, который невозможно выполнить.
	 */
	private void ingot(String in1, int size1, String in2, int size2, String out, int sizeOut) {
		ingotAny(new String[] { in1 }, size1, new String[] { in2 }, size2, out, sizeOut);
	}
	
	/**
	 * То же самое, но у каждого входа допускается несколько имён в словаре руд:
	 * берётся первое, которое вообще есть в сборке. Так один рецепт покрывает
	 * и «Aluminum», и «Aluminium», и слиток, и пыль диоксида марганца.
	 */
	private void ingotAny(String[] in1, int size1, String[] in2, int size2, String out, int sizeOut) {
		String first = firstPresent(in1);
		String second = firstPresent(in2);
		ArrayList<ItemStack> result = OreDictionary.getOres(out);
		if (first == null || second == null || result.isEmpty()) return;
		
		ItemStack output = result.get(0).copy();
		output.stackSize = sizeOut;
		// Слоты машины упорядочены, поэтому добавляем оба порядка загрузки:
		// игрок вправе положить олово в первый слот, а медь во второй.
		addRecipe(oreStack(first, size1), oreStack(second, size2), output);
		addRecipe(oreStack(second, size2), oreStack(first, size1), output);
	}
	
	/** Первое из имён, которое зарегистрировано в словаре руд. */
	private String firstPresent(String[] names) {
		for (int i = 0; i < names.length; i++) {
			if (!OreDictionary.getOres(names[i]).isEmpty()) return names[i];
		}
		return null;
	}
}
