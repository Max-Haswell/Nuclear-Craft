package nc.radiation;

import java.util.HashMap;
import java.util.Map;

import nc.block.NCBlocks;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.IFluidBlock;

/**
 * Таблица источников радиации: сколько мкрад/тик даёт тот или иной предмет.
 *
 * В NuclearCraft 2.19d у каждого радиоактивного материала своя доза, и она
 * зависит от количества: блок опаснее слитка, слиток опаснее пыли. Здесь
 * так же — значение задаётся на предмет и умножается на размер стака.
 *
 * Значения подобраны по шкале 2.19d: уран и торий — умеренные источники,
 * плутоний и америций — заметно сильнее, а готовое топливо опаснее сырья.
 */
public final class RadiationSources {
	
	private RadiationSources() {}
	
	/** Радиация предметов и блоков, в мкрад/тик на один предмет. */
	private static final Map<String, Double> SOURCES = new HashMap<String, Double>();
	/** Радиация жидкостных блоков по registry ID жидкости. */
	private static final Map<String, Double> FLUID_SOURCES = new HashMap<String, Double>();
	/** Upstream radiation unit for a full fluid-block volume. */
	private static final double FLUID_AMOUNT_FACTOR = 125D / 18D;
	
	/** Радиация по конкретному предмету (с метаданными). */
	private static final Map<String, Double> STACK_SOURCES = new HashMap<String, Double>();
	private static final double[] PEBBLE_FISSION_FUEL_RADIATION;
	
	static {
		// Сырьё
		register("dustUranium", 2.0D);
		register("dustThorium", 1.5D);
		register("dustPlutonium", 6.0D);
		register("dustUraniumOxide", 2.2D);
		register("dustThoriumOxide", 1.6D);
		register("ingotUranium", 3.0D);
		register("ingotThorium", 2.0D);
		register("blockUranium", 27.0D);
		register("blockThorium", 18.0D);
		
		// Изотопы: чем тяжелее, тем активнее
		register("U238", 1.5D);
		register("U235", 4.0D);
		register("U233", 5.0D);
		register("Pu238", 12.0D);
		register("Pu239", 8.0D);
		register("Pu242", 6.0D);
		register("Pu241", 9.0D);
		register("Th232", 1.0D);
		register("Th230", 3.0D);
		register("Np237", 7.0D);
		register("Am242", 15.0D);
		register("Am243", 12.0D);
		register("Cm243", 20.0D);
		register("Cm245", 18.0D);
		register("Cm246", 16.0D);
		register("Cm247", 14.0D);
		// Bk/Cf base isotopes and every supported compound form. The values use
		// this port's established radiation scale and are shared by the short,
		// full-name, base, compound and ingot Ore Dictionary aliases.
		String[] bkCfIsotopeNames = {"Berkelium247", "Berkelium248", "Californium249", "Californium250", "Californium251", "Californium252"};
		String[] bkCfIsotopeSymbols = {"Bk247", "Bk248", "Cf249", "Cf250", "Cf251", "Cf252"};
		double[] bkCfIsotopeRadiation = {25D, 22D, 35D, 40D, 38D, 45D};
		String[] bkCfCompoundForms = {"Carbide", "Oxide", "Nitride", "ZA"};
		for (int isotope = 0; isotope < bkCfIsotopeNames.length; isotope++) {
			registerBkCfIsotope(bkCfIsotopeNames[isotope], bkCfIsotopeSymbols[isotope], bkCfIsotopeRadiation[isotope], bkCfCompoundForms);
		}
		// The fertile isotope storage blocks contain nine isotope items each.
		register("blockUranium238", 13.5D);
		register("blockNeptunium237", 63.0D);
		register("blockPlutonium242", 54.0D);
		register("blockAmericium243", 108.0D);
		register("blockCurium246", 144.0D);
		register("blockBerkelium247", 225.0D);
		register("blockCalifornium252", 405.0D);
		register("corium", 80.0D);
		register("solidifiedCorium", 65.0D);
		
		// Радиоизотопы из 2.19d
		register("Cm244", 19.0D);
		register("Cm248", 15.0D);
		register("Am241", 14.0D);
		register("Np236", 6.0D);
		register("Th228", 2.0D);
		register("U232", 1.8D);
		register("Ra226", 10.0D);
		register("Po210", 30.0D);
		register("H3", 8.0D);
		register("Sr90", 9.0D);
		register("Cs137", 11.0D);
		register("Ce144", 7.0D);
		register("Ru106", 6.5D);

		// Legacy solid-fission fuel compositions missing from the original port.
		// Use the same nine-isotope mixture proportions as the upstream recipes.
		register("LEN236", (8D * source("Np237") + source("Np236")) / 9D);
		register("HEN236", (6D * source("Np237") + 3D * source("Np236")) / 9D);
		register("LEA242", (8D * source("Am243") + source("Am242")) / 9D);
		register("HEA242", (6D * source("Am243") + 3D * source("Am242")) / 9D);
		register("LEC243", (8D * source("Cm246") + source("Cm243")) / 9D);
		register("HEC243", (6D * source("Cm246") + 3D * source("Cm243")) / 9D);
		register("LEC245", (8D * source("Cm246") + source("Cm245")) / 9D);
		register("HEC245", (6D * source("Cm246") + 3D * source("Cm245")) / 9D);
		register("LEC247", (8D * source("Cm246") + source("Cm247")) / 9D);
		register("HEC247", (6D * source("Cm246") + 3D * source("Cm247")) / 9D);
		
		// Топливо: свежее опаснее сырья, обеднённое — заметно активнее
		register("LEU235", 2.5D);
		register("HEU235", 4.5D);
		register("LEU233", 3.0D);
		register("HEU233", 5.0D);
		register("LEP239", 3.5D);
		register("HEP239", 6.0D);
		register("MOX239", 7.0D);
		register("LEP241", 4.0D);
		register("HEP241", 7.0D);
		register("MOX241", 8.0D);
		register("TBU", 2.0D);
		register("LEU235Oxide", 2.7D);
		register("HEU235Oxide", 4.7D);
		register("LEP239Oxide", 3.7D);
		register("HEP239Oxide", 6.2D);
		register("TBUOxide", 2.2D);
		
		// Пыль деления 2.19d: активность по RadSources апстрима, пересчитанная
		// в шкалу порта. Полоний и протактиний-233 опаснее урана в тысячи раз,
		// висмут практически неактивен.
		register("dustBismuth", 0.0D);
		register("dustRadium", 10.0D);
		register("dustPolonium", 55.0D);
		register("dustTBP", 2.5D);
		register("dustProtactinium233", 48.0D);
		register("dustStrontium90", 12.0D);
		register("dustRuthenium106", 30.0D);
		register("dustCesium137", 11.0D);
		register("dustCaesium137", 11.0D);
		// Irradiated borax carries one quarter of the caesium-137 radiation.
		register("dustIrradiatedBorax", 2.75D);
		register("dustPromethium147", 26.0D);
		register("dustEuropium155", 20.0D);
		register("dustMolybdenum", 0.4D);

		// Upstream 2.19d fresh/depleted isotope yields, converted to the port's
		// established scale. Every TRISO/Oxide/Nitride/ZA fuel, cell and depleted
		// Ore Dictionary alias gets a value so radiation follows the whole chain.
		String[] bkCfFuels = {"LEB248", "HEB248", "LECf249", "HECf249", "LECf251", "HECf251"};
		double bk247 = source("Bk247"), bk248 = source("Bk248");
		double cf249 = source("Cf249"), cf250 = source("Cf250"), cf251 = source("Cf251"), cf252 = source("Cf252");
		double ru106 = source("Ru106"), pm147 = source("dustPromethium147"), eu155 = source("dustEuropium155");
		double[] freshBkCfFuelRadiation = {
			(8D * bk247 + bk248) / 9D, (6D * bk247 + 3D * bk248) / 9D,
			(8D * cf252 + cf249) / 9D, (6D * cf252 + 3D * cf249) / 9D,
			(8D * cf252 + cf251) / 9D, (6D * cf252 + 3D * cf251) / 9D
		};
		double[] depletedBkCfFuelRadiation = {
			(5D * bk247 + bk248 + cf249 + cf251 + ru106 * 0.5D * 0.6D + pm147 * 0.5D * 0.4D) / 9D,
			(bk248 + cf249 + 2D * cf251 + 3D * cf252 + ru106 * 1.5D * 0.6D + pm147 * 1.5D * 0.4D) / 9D,
			(8D * cf252 + ru106 * 0.5D * 0.6D + pm147 * 0.5D * 0.4D) / 9D,
			(cf250 + 6D * cf252 + ru106 * 1.5D * 0.6D + pm147 * 1.5D * 0.4D) / 9D,
			(8D * cf252 + ru106 * 0.5D * 0.6D + eu155 * 0.5D * 0.4D) / 9D,
			(7D * cf252 + ru106 * 1.5D * 0.6D + eu155 * 1.5D * 0.4D) / 9D
		};
		for (int i = 0; i < bkCfFuels.length; i++) {
			registerBkCfFuel(bkCfFuels[i], freshBkCfFuelRadiation[i], depletedBkCfFuelRadiation[i]);
		}

		// Термоядерные материалы и отходы
		register("dustTritium", 6.0D);
		register("cellTritium", 5.0D);
		register("fuelTritium", 6.5D);
		register("dustAmericium", 14.0D);
		register("dustCurium", 18.0D);
		register("dustBerkelium", 22.0D);
		register("dustCalifornium", 35.0D);
		register("ingotPlutonium", 7.0D);
		register("blockPlutonium", 63.0D);
		register("ingotNeptunium", 6.0D);
		register("ingotAmericium", 13.0D);
		register("ingotCurium", 17.0D);
		register("ingotBerkelium", 21.0D);
		register("ingotCalifornium", 33.0D);
		
		// Готовая продукция, которая «фонит» в 2.19d
		register("RTGCell", 20.0D);
		register("AmRTGCell", 25.0D);
		register("CfRTGCell", 40.0D);
		register("antiMatter", 0.0D);

		PEBBLE_FISSION_FUEL_RADIATION = registerAddedPebbleFuelRadiation();
		registerFluidSources();
	}

	/** Mirror the upstream fluid families using this port's radiation scale. */
	private static void registerFluidSources() {
		registerFissionFluid(source("ingotThorium"), "thorium");
		registerFissionFluid(source("ingotUranium"), "uranium", "yellorium");
		registerFissionFluid(source("ingotPlutonium"), "plutonium", "blutonium");

		String[] fluidNames = {
			"thorium_230", "uranium_233", "uranium_235", "uranium_238",
			"neptunium_236", "neptunium_237", "plutonium_238", "plutonium_239",
			"plutonium_241", "plutonium_242", "americium_241", "americium_242",
			"americium_243", "curium_243", "curium_245", "curium_246", "curium_247",
			"berkelium_247", "berkelium_248", "californium_249", "californium_250",
			"californium_251", "californium_252"
		};
		String[] sourceNames = {
			"Th230", "U233", "U235", "U238", "Np236", "Np237", "Pu238", "Pu239",
			"Pu241", "Pu242", "Am241", "Am242", "Am243", "Cm243", "Cm245", "Cm246",
			"Cm247", "Bk247", "Bk248", "Cf249", "Cf250", "Cf251", "Cf252"
		};
		for (int i = 0; i < fluidNames.length; i++) {
			registerFissionFluid(source(sourceNames[i]), fluidNames[i]);
		}

		// These liquids have dedicated upstream radiation entries rather than
		// being part of the standard isotope-fluoride family.
		registerFluidSource("caesium_137", source("Cs137") * FLUID_AMOUNT_FACTOR);
		registerFluidSource("tritium", source("H3") * FLUID_AMOUNT_FACTOR);
		registerFluidSource("corium", 80D);
	}

	private static void registerFissionFluid(double radiation, String... fluidNames) {
		for (String fluidName : fluidNames) {
			registerFluidSource(fluidName, radiation * FLUID_AMOUNT_FACTOR);
			registerFluidSource(fluidName + "_fluoride", radiation * FLUID_AMOUNT_FACTOR);
			registerFluidSource(fluidName + "_fluoride_flibe", radiation * FLUID_AMOUNT_FACTOR / 2D);
		}
	}

	private static void registerFluidSource(String fluidName, double radiation) {
		if (fluidName == null || fluidName.length() == 0 || Double.isNaN(radiation) || Double.isInfinite(radiation)) return;
		FLUID_SOURCES.put(fluidName, Math.max(0D, radiation));
	}
	
	private static double source(String oreName) {
		Double value = SOURCES.get(oreName);
		return value == null ? 0D : value;
	}

	/**
	 * Build active Pebble radiation on this port's isotope/waste scale. The six
	 * established Bk/Cf defaults are copied verbatim; new entries use local
	 * fresh + spent source means, with the upstream extra Cs-137 term for TBU.
	 */
	private static double[] registerAddedPebbleFuelRadiation() {
		PebbleRadiationProfile[] profiles = {
			new PebbleRadiationProfile("TBU", new String[] {"Th232", "U233"}, new double[] {8.5D, 0.5D},
				new String[] {"U233", "U238", "Np236", "Np237"}, new double[] {1D, 5D, 1D, 1D},
				"dustStrontium90", "dustCesium137", 0.5D, 0.5D, true),
			new PebbleRadiationProfile("LEU233", new String[] {"U238", "U233"}, new double[] {8D, 1D},
				new String[] {"U238", "Pu241", "Pu242", "Am243"}, new double[] {5D, 1D, 1D, 1D},
				"dustStrontium90", "dustCesium137", 0.5D, 0.5D, false),
			new PebbleRadiationProfile("HEU233", new String[] {"U238", "U233"}, new double[] {6D, 3D},
				new String[] {"U235", "U238", "Pu242", "Am243"}, new double[] {1D, 2D, 3D, 1D},
				"dustStrontium90", "dustCesium137", 1.5D, 0.5D, false),
			new PebbleRadiationProfile("LEU235", new String[] {"U238", "U235"}, new double[] {8D, 1D},
				new String[] {"U238", "Pu239", "Pu242", "Am243"}, new double[] {4D, 1D, 2D, 1D},
				"dustMolybdenum", "dustCesium137", 0.5D, 0.5D, false),
			new PebbleRadiationProfile("HEU235", new String[] {"U238", "U235"}, new double[] {6D, 3D},
				new String[] {"U238", "Np236", "Pu242", "Am243"}, new double[] {3D, 1D, 2D, 1D},
				"dustMolybdenum", "dustCesium137", 1.5D, 0.5D, false),
			new PebbleRadiationProfile("LEN236", new String[] {"Np237", "Np236"}, new double[] {8D, 1D},
				new String[] {"U238", "Np237", "Pu241", "Pu242"}, new double[] {4D, 1D, 1D, 2D},
				"dustMolybdenum", "dustCesium137", 0.5D, 0.5D, false),
			new PebbleRadiationProfile("HEN236", new String[] {"Np237", "Np236"}, new double[] {6D, 3D},
				new String[] {"U238", "Pu238", "Pu241", "Pu242"}, new double[] {4D, 1D, 1D, 1D},
				"dustMolybdenum", "dustCesium137", 1.5D, 0.5D, false),
			new PebbleRadiationProfile("LEP239", new String[] {"Pu242", "Pu239"}, new double[] {8D, 1D},
				new String[] {"Pu242", "Am242", "Am243", "Cm246"}, new double[] {5D, 1D, 1D, 1D},
				"dustStrontium90", "dustPromethium147", 0.5D, 0.5D, false),
			new PebbleRadiationProfile("HEP239", new String[] {"Pu242", "Pu239"}, new double[] {6D, 3D},
				new String[] {"Pu241", "Am242", "Am243", "Cm243"}, new double[] {1D, 1D, 4D, 1D},
				"dustStrontium90", "dustPromethium147", 1.5D, 0.5D, false),
			new PebbleRadiationProfile("LEP241", new String[] {"Pu242", "Pu241"}, new double[] {8D, 1D},
				new String[] {"Pu242", "Am243", "Cm246", "Bk247"}, new double[] {5D, 1D, 1D, 1D},
				"dustStrontium90", "dustPromethium147", 0.5D, 0.5D, false),
			new PebbleRadiationProfile("HEP241", new String[] {"Pu242", "Pu241"}, new double[] {6D, 3D},
				new String[] {"Am241", "Am242", "Am243", "Cm246"}, new double[] {1D, 1D, 3D, 2D},
				"dustStrontium90", "dustPromethium147", 1.5D, 0.5D, false),
			new PebbleRadiationProfile("MIX239", new String[] {"U238", "Pu239"}, new double[] {8D, 1D},
				new String[] {"U238", "Pu241", "Pu242", "Am243"}, new double[] {4D, 1D, 2D, 1D},
				"dustStrontium90", "dustPromethium147", 0.5D, 0.5D, false),
			new PebbleRadiationProfile("MIX241", new String[] {"U238", "Pu241"}, new double[] {8D, 1D},
				new String[] {"U238", "Pu241", "Pu242", "Am243"}, new double[] {3D, 1D, 3D, 1D},
				"dustStrontium90", "dustPromethium147", 0.5D, 0.5D, false),
			new PebbleRadiationProfile("LEA242", new String[] {"Am243", "Am242"}, new double[] {8D, 1D},
				new String[] {"Am243", "Cm245", "Cm246", "Bk248"}, new double[] {3D, 1D, 3D, 1D},
				"dustMolybdenum", "dustPromethium147", 0.5D, 0.5D, false),
			new PebbleRadiationProfile("HEA242", new String[] {"Am243", "Am242"}, new double[] {6D, 3D},
				new String[] {"Am243", "Cm243", "Cm246", "Bk247"}, new double[] {3D, 1D, 2D, 1D},
				"dustMolybdenum", "dustPromethium147", 1.5D, 0.5D, false),
			new PebbleRadiationProfile("LECm243", new String[] {"Cm246", "Cm243"}, new double[] {8D, 1D},
				new String[] {"Cm246", "Cm247", "Bk247", "Bk248"}, new double[] {4D, 1D, 2D, 1D},
				"dustMolybdenum", "dustPromethium147", 0.5D, 0.5D, false),
			new PebbleRadiationProfile("HECm243", new String[] {"Cm246", "Cm243"}, new double[] {6D, 3D},
				new String[] {"Cm245", "Cm246", "Bk247", "Bk248"}, new double[] {1D, 3D, 2D, 1D},
				"dustMolybdenum", "dustPromethium147", 1.5D, 0.5D, false),
			new PebbleRadiationProfile("LECm245", new String[] {"Cm246", "Cm245"}, new double[] {8D, 1D},
				new String[] {"Cm246", "Cm247", "Bk247", "Cf249"}, new double[] {4D, 1D, 2D, 1D},
				"dustMolybdenum", "dustEuropium155", 0.5D, 0.6D, false),
			new PebbleRadiationProfile("HECm245", new String[] {"Cm246", "Cm245"}, new double[] {6D, 3D},
				new String[] {"Cm246", "Cm247", "Bk247", "Cf249"}, new double[] {3D, 1D, 2D, 1D},
				"dustMolybdenum", "dustEuropium155", 1.5D, 0.6D, false),
			new PebbleRadiationProfile("LECm247", new String[] {"Cm246", "Cm247"}, new double[] {8D, 1D},
				new String[] {"Cm246", "Bk247", "Bk248", "Cf249"}, new double[] {5D, 1D, 1D, 1D},
				"dustMolybdenum", "dustEuropium155", 0.5D, 0.6D, false),
			new PebbleRadiationProfile("HECm247", new String[] {"Cm246", "Cm247"}, new double[] {6D, 3D},
				new String[] {"Bk247", "Bk248", "Cf249", "Cf251"}, new double[] {4D, 1D, 1D, 1D},
				"dustMolybdenum", "dustEuropium155", 1.5D, 0.6D, false)
		};

		double[] result = {
			0.779774305556D, 0.877517361111D, 1.323177083333D,
			1.226475694444D, 1.326302083333D, 1.244531250000D
		};
		double[] expanded = new double[result.length + profiles.length];
		System.arraycopy(result, 0, expanded, 0, result.length);
		for (int i = 0; i < profiles.length; i++) {
			PebbleRadiationProfile profile = profiles[i];
			double fresh = weightedRadiation(profile.freshIsotopes, profile.freshAmounts);
			double depleted = weightedRadiation(profile.depletedIsotopes, profile.depletedAmounts);
			depleted += (source(profile.firstWaste) * profile.wasteMultiplier * profile.firstWasteFraction
				+ source(profile.secondWaste) * profile.wasteMultiplier * (1D - profile.firstWasteFraction)) / 9D;
			registerAddedPebbleFuel(profile.name, fresh, depleted);
			double rate = (fresh + depleted + (profile.includeCaesium137 ? source("Cs137") : 0D)) / 64D;
			expanded[result.length + i] = Double.isNaN(rate) || Double.isInfinite(rate) ? 0D : Math.max(0D, rate);
		}
		return expanded;
	}

	private static double weightedRadiation(String[] isotopes, double[] amounts) {
		if (isotopes == null || amounts == null || isotopes.length != amounts.length) return 0D;
		double total = 0D;
		for (int i = 0; i < isotopes.length; i++) total += source(isotopes[i]) * amounts[i];
		return total / 9D;
	}

	private static void registerAddedPebbleFuel(String name, double freshRadiation, double depletedRadiation) {
		// Pellet, carbide-pellet, finished TRISO and spent TRISO aliases.
		register("ingot" + name, freshRadiation);
		register("ingot" + name + "Carbide", freshRadiation);
		register(name + "TRISO", freshRadiation);
		register("ingot" + name + "TRISO", freshRadiation);
		register("d" + name + "TRISO", depletedRadiation);
		register("ingotDepleted" + name + "TRISO", depletedRadiation);
	}

	private static final class PebbleRadiationProfile {
		private final String name;
		private final String[] freshIsotopes;
		private final double[] freshAmounts;
		private final String[] depletedIsotopes;
		private final double[] depletedAmounts;
		private final String firstWaste;
		private final String secondWaste;
		private final double wasteMultiplier;
		private final double firstWasteFraction;
		private final boolean includeCaesium137;

		private PebbleRadiationProfile(String name, String[] freshIsotopes, double[] freshAmounts,
				String[] depletedIsotopes, double[] depletedAmounts, String firstWaste, String secondWaste,
				double wasteMultiplier, double firstWasteFraction, boolean includeCaesium137) {
			this.name = name;
			this.freshIsotopes = freshIsotopes;
			this.freshAmounts = freshAmounts;
			this.depletedIsotopes = depletedIsotopes;
			this.depletedAmounts = depletedAmounts;
			this.firstWaste = firstWaste;
			this.secondWaste = secondWaste;
			this.wasteMultiplier = wasteMultiplier;
			this.firstWasteFraction = firstWasteFraction;
			this.includeCaesium137 = includeCaesium137;
		}
	}

	/** Return a defensive copy so config handling cannot mutate the source table. */
	public static double[] defaultPebbleFissionFuelRadiation() {
		return PEBBLE_FISSION_FUEL_RADIATION.clone();
	}

	private static void registerBkCfIsotope(String name, String symbol, double radiation, String[] forms) {
		register(symbol, radiation);
		register(symbol + "Base", radiation);
		register(name, radiation);
		register(name + "Base", radiation);
		register("ingot" + name, radiation);
		register("ingot" + name + "All", radiation);
		for (String form : forms) {
			register(symbol + form, radiation);
			register(name + form, radiation);
			register("ingot" + name + form, radiation);
			register("ingot" + name + "All", radiation);
		}
	}

	private static void registerBkCfFuel(String fuel, double freshRadiation, double depletedRadiation) {
		// Pellet metadata used before the upstream carbide -> TRISO Assembler step.
		register("ingot" + fuel, freshRadiation);
		register("ingot" + fuel + "Carbide", freshRadiation);
		register("ingotDepleted" + fuel, depletedRadiation);
		register("ingotDepleted" + fuel + "Carbide", depletedRadiation);
		String[] itemForms = {"", "Oxide", "Nitride", "ZA"};
		String[] upstreamForms = {"TRISO", "Oxide", "Nitride", "ZA"};
		for (int form = 0; form < itemForms.length; form++) {
			String raw = fuel + itemForms[form];
			String cell = fuel + "Cell" + itemForms[form];
			String depletedCell = "d" + cell;
			String upstream = "ingot" + fuel + upstreamForms[form];
			String depletedUpstream = "ingotDepleted" + fuel + upstreamForms[form];
			register(raw, freshRadiation);
			register(upstream, freshRadiation);
			register(cell, freshRadiation);
			register(depletedCell, depletedRadiation);
			register(depletedUpstream, depletedRadiation);
		}
	}

	private static void register(String oreName, double radiation) {
		SOURCES.put(oreName, radiation);
	}
	
	/** Радиация записи словаря руд; 0, если материал не радиоактивен. */
	public static double ofOre(String oreName) {
		Double value = SOURCES.get(oreName);
		return value == null ? 0D : value;
	}

	/**
	 * Baseline fission-source rate for one solid-fission cell, before the
	 * per-cell multiplier. Upstream distributes fuel radiation across 64
	 * pellets; the legacy block cell uses the same normalized source scale.
	 */
	public static double solidFissionFuelRadiation(String fuelName) {
		double value = ofOre(fuelName) / 64D;
		return Double.isNaN(value) || Double.isInfinite(value) ? 0D : Math.max(0D, value);
	}
	
	/**
	 * Радиация стака. Перебирать словарь руд каждый тик слишком дорого,
	 * поэтому результат кэшируется по «предмет + метаданные».
	 */
	public static double of(ItemStack stack) {
		if (stack == null) return 0D;
		Item item = stack.getItem();
		if (item == null) return 0D;
		String key = Item.getIdFromItem(item) + ":" + stack.getItemDamage();
		Double cached = STACK_SOURCES.get(key);
		if (cached != null) return cached * stack.stackSize;
		double value = lookup(item, stack.getItemDamage());
		STACK_SOURCES.put(key, value);
		return value * stack.stackSize;
	}
	
	/** Поиск значения по всем записям словаря руд, куда входит предмет. */
	private static double lookup(Item item, int meta) {
		ItemStack stack = new ItemStack(item, 1, meta);
		int[] ids = net.minecraftforge.oredict.OreDictionary.getOreIDs(stack);
		double best = 0D;
		for (int i = 0; i < ids.length; i++) {
			String name = net.minecraftforge.oredict.OreDictionary.getOreName(ids[i]);
			Double value = SOURCES.get(name);
			if (value != null && value > best) best = value;
		}
		return best;
	}

	/** Радиация жидкостного блока по registry ID его жидкости. */
	public static double ofFluid(Fluid fluid) {
		if (fluid == null || fluid.getName() == null) return 0D;
		Double radiation = FLUID_SOURCES.get(fluid.getName());
		return radiation == null ? 0D : radiation.doubleValue();
	}
	
	/** Радиация блока в мире (если он тоже радиоактивен). */
	public static double ofBlock(Block block) {
		return ofBlock(block, 0);
	}

	/** Радиация блока с учётом его варианта/метаданных. */
	public static double ofBlock(Block block, int metadata) {
		if (block == null) return 0D;
		// Corium is a radioactive reactor-meltdown product, not an ore-dictionary
		// material. Keep the fluid and its solid crust hazardous in-world.
		if (block == NCBlocks.blockCorium) return 80D;
		if (block == NCBlocks.solidifiedCorium) return 65D;
		if (block instanceof IFluidBlock) {
			double fluidRadiation = ofFluid(((IFluidBlock) block).getFluid());
			if (fluidRadiation > 0D) return fluidRadiation;
		}
		Item item = Item.getItemFromBlock(block);
		if (item == null) return 0D;
		return lookup(item, metadata);
	}
	
	/** Все известные источники — для отладочной команды и NEI. */
	public static Map<String, Double> all() {
		return java.util.Collections.unmodifiableMap(SOURCES);
	}
}
