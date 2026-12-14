package nc.compat;

import java.lang.reflect.Method;

import cpw.mods.fml.common.Loader;
import nc.item.NCItems;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;

/** Optional reflection-based compatibility with Tinkers' Construct 1.7.10. */
public final class TConstructCompat {

	private TConstructCompat() {}

	public static void init() {
		if (!Loader.isModLoaded("TConstruct")) return;
		Object smeltery = smelteryInstance();
		if (smeltery == null) {
			System.out.println("[NuclearCraft] TConstruct найден, но реестр плавки не найден — совместимость пропущена.");
			return;
		}

		int registered = 0;
		// NCItems.material metadata: 0 copper, 1 tin, 2 lead, 3 silver.
		// The old loop stopped at 3 and its switch mapped the variants to the
		// wrong fluids, so silver was never registered and tin could be skipped.
		for (int meta = 0; meta <= 3; meta++) {
			FluidStack molten = metalFluid(meta);
			if (molten != null) {
				registered += melt(smeltery, new ItemStack(NCItems.material, 1, meta), molten, 600);
			}
		}

		registered += melt(smeltery, oreStack("dustCopper"), metalFluid("copper", 144), 600);
		registered += melt(smeltery, oreStack("dustTin"), metalFluid("tin", 144), 600);
		registered += melt(smeltery, oreStack("dustLead"), metalFluid("lead", 144), 600);
		registered += melt(smeltery, oreStack("dustSilver"), metalFluid("silver", 144), 600);
		// TConstruct already handles vanilla ingots; register the extra dust
		// forms so NuclearCraft's own dusts can enter the same molten-metal loop.
		registered += melt(smeltery, oreStack("dustIron"), metalFluid("iron", 144), 600);
		registered += melt(smeltery, oreStack("dustGold"), metalFluid("gold", 144), 600);

		if (registered > 0) {
			System.out.println("[NuclearCraft] TConstruct: добавлено рецептов плавки — " + registered);
		}
	}

	/** Register Nexus ingots in the same optional smeltery routes as NC's legacy ingots. */
	public static boolean addHaswellNexusIngots(ItemStack[] ingots) {
		if (!Loader.isModLoaded("TConstruct")) return true;
		if (ingots == null || ingots.length < 3) return false;
		Object smeltery = smelteryInstance();
		if (smeltery == null) return false;

		String[] metals = {"copper", "tin", "lead"};
		boolean complete = true;
		for (int i = 0; i < metals.length; i++) {
			if (ingots[i] == null || ingots[i].getItem() == null) {
				complete = false;
				continue;
			}
			FluidStack molten = metalFluid(metals[i], 144);
			// If this TConstruct build has no matching molten metal, there is no
			// existing NC smeltery route for that material to synchronize.
			if (molten != null && melt(smeltery, ingots[i], molten, 600) == 0) complete = false;
		}
		return complete;
	}

	private static Object smelteryInstance() {
		try {
			Class<?> clazz = Class.forName("tconstruct.library.crafting.Smeltery");
			try {
				return clazz.getField("instance").get(null);
			} catch (NoSuchFieldException e) {
				// Some versions expose a static registry instead of an instance.
				return clazz;
			}
		} catch (Throwable ignored) {
			return null;
		}
	}

	/** Invoke whichever three-argument addMelting overload this TConstruct build exposes. */
	private static int melt(Object target, ItemStack input, FluidStack output, int temperature) {
		if (input == null || output == null || input.getItem() == null) return 0;
		Class<?> clazz = target instanceof Class ? (Class<?>) target : target.getClass();
		Method[] methods = clazz.getMethods();
		for (int i = 0; i < methods.length; i++) {
			Method method = methods[i];
			if (!"addMelting".equals(method.getName())) continue;
			Class<?>[] params = method.getParameterTypes();
			if (params.length != 3 || !params[0].isAssignableFrom(ItemStack.class)) continue;
			Object[] arguments = new Object[3];
			arguments[0] = input;
			boolean hasFluid = false;
			boolean hasTemperature = false;
			boolean supported = true;
			for (int parameter = 1; parameter < params.length; parameter++) {
				if (params[parameter].isAssignableFrom(FluidStack.class)) {
					arguments[parameter] = output.copy();
					hasFluid = true;
				} else {
					Object temperatureValue = temperatureArgument(params[parameter], temperature);
					if (temperatureValue == null) {
						supported = false;
						break;
					}
					arguments[parameter] = temperatureValue;
					hasTemperature = true;
				}
			}
			if (!supported || !hasFluid || !hasTemperature) continue;
			Object receiver = target instanceof Class ? null : target;
			try {
				method.invoke(receiver, arguments);
				return 1;
			} catch (Throwable ignored) {
				// Try another overload; incompatible APIs remain optional.
			}
		}
		return 0;
	}

	private static Object temperatureArgument(Class<?> type, int temperature) {
		if (type == int.class || type == Integer.class) return Integer.valueOf(temperature);
		if (type == long.class || type == Long.class) return Long.valueOf(temperature);
		if (type == short.class || type == Short.class) return Short.valueOf((short) temperature);
		if (type == byte.class || type == Byte.class) return Byte.valueOf((byte) temperature);
		return null;
	}

	/** First usable stack from an Ore Dictionary entry. */
	private static ItemStack oreStack(String name) {
		java.util.List<ItemStack> ores = net.minecraftforge.oredict.OreDictionary.getOres(name);
		return ores.isEmpty() ? null : ores.get(0).copy();
	}

	private static FluidStack metalFluid(int meta) {
		switch (meta) {
			case 0: return metalFluid("copper", 144);
			case 1: return metalFluid("tin", 144);
			case 2: return metalFluid("lead", 144);
			case 3: return metalFluid("silver", 144);
			default: return null;
		}
	}

	/** Prefer TConstruct's fluid IDs, then accept common Forge aliases. */
	private static FluidStack metalFluid(String name, int amount) {
		if (name == null || name.length() == 0) return null;
		String capitalized = Character.toUpperCase(name.charAt(0)) + name.substring(1);
		String[] candidates = {"molten" + capitalized, "molten." + name, name + ".molten", name};
		for (int i = 0; i < candidates.length; i++) {
			if (FluidRegistry.isFluidRegistered(candidates[i])) {
				Fluid fluid = FluidRegistry.getFluid(candidates[i]);
				if (fluid != null) return new FluidStack(fluid, amount);
			}
		}
		return null;
	}

	/** For startup diagnostics: can the optional smeltery registry be reached? */
	public static boolean available() {
		return Loader.isModLoaded("TConstruct") && smelteryInstance() != null;
	}
}
