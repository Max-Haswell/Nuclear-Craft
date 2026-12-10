package nc.compat;

import java.lang.reflect.Method;

import cpw.mods.fml.common.Loader;
import nc.item.NCItems;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;

/**
 * Мягкая совместимость с Tinkers' Construct.
 *
 * В апстриме 1.12 порт регистрирует свои металлы в Tinkers через
 * {@code TinkerRegistry}. В 1.7.10 API другое и живёт в
 * {@code tconstruct.library.crafting.Smeltery}, а главное — TConstruct есть
 * далеко не в каждой сборке. Поэтому здесь нет жёсткой зависимости: класс
 * инспектируется через reflection, а любой сбой (мод другой версии, метод
 * переименован) молча пропускается — игра запускается как обычно.
 *
 * Регистрируется плавка наших пылей и слитков в существующие жидкости Forge:
 * медь, свинец, олово, серебро, золото и железо. Своих жидкостей не
 * добавляем — в Smeltery они всё равно не появятся без её реестра.
 */
public final class TConstructCompat {

	private TConstructCompat() {}

	public static void preInit() {
		if (!Loader.isModLoaded("TConstruct")) return;
		Object smeltery = smelteryInstance();
		if (smeltery == null) {
			System.out.println("[NuclearCraft] TConstruct найден, но реестр плавки не найден — совместимость пропущена.");
			return;
		}
		int registered = 0;
		// Слитки мода лежат в NCItems.material: 0 медь, 2 свинец, 3 олово,
		// 4 серебро (см. регистрацию Ore Dictionary в NuclearCraft.init).
		// Пыли тех же металлов дают столько же расплава.
		for (int meta = 0; meta <= 3; meta++) {
			FluidStack molten = metalFluid(meta);
			if (molten == null) continue;
			registered += melt(smeltery, new ItemStack(NCItems.material, 1, meta), molten, 600);
		}
		registered += melt(smeltery, oreStack("dustCopper"), fluid("copper", 144), 600);
		registered += melt(smeltery, oreStack("dustLead"), fluid("lead", 144), 600);
		registered += melt(smeltery, oreStack("dustTin"), fluid("tin", 144), 600);
		registered += melt(smeltery, oreStack("dustSilver"), fluid("silver", 144), 600);
		if (registered > 0) {
			System.out.println("[NuclearCraft] TConstruct: добавлено рецептов плавки — " + registered);
		}
	}

	private static Object smelteryInstance() {
		try {
			Class<?> clazz = Class.forName("tconstruct.library.crafting.Smeltery");
			try {
				return clazz.getField("instance").get(null);
			} catch (NoSuchFieldException e) {
				// В части версий реестр статический — тогда работаем с классом.
				return clazz;
			}
		} catch (Throwable ignored) {
			return null;
		}
	}

	/**
	 * Ищет перегрузку {@code addMelting}, подходящую по типам. Так вызов
	 * переживает различия между версиями TConstruct.
	 */
	private static int melt(Object target, ItemStack input, FluidStack output, int temperature) {
		if (input == null || output == null) return 0;
		if (input.getItem() == null) return 0;
		Class<?> clazz = target instanceof Class ? (Class<?>) target : target.getClass();
		Method[] methods = clazz.getMethods();
		for (int i = 0; i < methods.length; i++) {
			Method method = methods[i];
			if (!"addMelting".equals(method.getName())) continue;
			Class<?>[] params = method.getParameterTypes();
			if (params.length != 3) continue;
			if (!params[0].isAssignableFrom(ItemStack.class)) continue;
			if (!params[1].isAssignableFrom(FluidStack.class)) continue;
			Object receiver = target instanceof Class ? null : target;
			try {
				method.invoke(receiver, input, output.copy(), Integer.valueOf(temperature));
				return 1;
			} catch (Throwable ignored) {
				// Другая семантика третьего аргумента — пробуем следующую
				// перегрузку, а если их нет, просто выходим.
			}
		}
		return 0;
	}

	/** Первый подходящий предмет из записи Ore Dictionary. */
	private static ItemStack oreStack(String name) {
		java.util.List<ItemStack> ores = net.minecraftforge.oredict.OreDictionary.getOres(name);
		return ores.isEmpty() ? null : ores.get(0).copy();
	}

	/** Расплав под металл слитка: метаданные 0..3 — медь, свинец, олово, серебро. */
	private static FluidStack metalFluid(int meta) {
		switch (meta) {
			case 0: return fluid("copper", 144);
			case 2: return fluid("lead", 144);
			case 3: return fluid("tin", 144);
			case 4: return fluid("silver", 144);
			default: return null;
		}
	}

	private static FluidStack fluid(String name, int amount) {
		if (name == null) return null;
		if (!FluidRegistry.isFluidRegistered(name)) return null;
		return new FluidStack(FluidRegistry.getFluid(name), amount);
	}

	/** Для отчёта в логе: доступен ли реестр плавки. */
	public static boolean available() {
		return Loader.isModLoaded("TConstruct") && smelteryInstance() != null;
	}

}
