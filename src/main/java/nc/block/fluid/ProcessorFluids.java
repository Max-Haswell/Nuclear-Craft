package nc.block.fluid;

import java.util.ArrayList;
import java.util.List;

import cpw.mods.fml.common.registry.GameRegistry;
import nc.NuclearCraft;
import nc.itemblock.fluid.ItemBucketNC;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Items;
import net.minecraft.item.ItemBucket;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidContainerRegistry;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;

/** Fluids needed by the upstream chemical, electrolysis, salt-mixing and separation chains. */
public final class ProcessorFluids {
	/** Gas-coolant variants used by the upstream fission, turbine and heat-exchanger recipes. */
	public static final String[] GAS_COOLANTS = {
		"oxygen", "hydrogen", "helium", "nitrogen", "fluorine", "methane", "carbon_dioxide", "carbon_monoxide",
		"ethene", "ethyne", "fluoromethane", "ammonia", "diborane", "sulfur_dioxide", "sulfur_trioxide", "sulfur_hexafluoride"
	};
	private static final int[] GAS_COOLANT_COLORS = {
		0x7E8CC8, 0xB37AC4, 0xC57B81, 0x7CC37B, 0xD3C75D, 0xD9AFB3, 0x5C635A, 0x4C5649,
		0xFFE4A3, 0xFFE442, 0x424C05, 0x7AC3A0, 0xCC6E8C, 0xC3BC7A, 0xD3AE5D, 0xC6FC46
	};
	private static final List<Fluid> BUCKET_FLUIDS = new ArrayList<Fluid>();
	private static boolean registered;
	private static boolean bucketsRegistered;

	private ProcessorFluids() {}

	public static void register() {
		if (registered) return;
		registered = true;

		// Common gases and chemical intermediates used by Chemical Reactor and Electrolyser.
		add("hydrogen", FluidLiquid.GAS, 0xB37AC4, -20, 300, 100);
		add("oxygen", FluidLiquid.GAS, 0x7E8CC8, -20, 300, 100);
		add("deuterium", FluidLiquid.GAS, 0x9E6FEF, -20, 300, 100);
		add("tritium", FluidLiquid.GAS, 0x5DBBD6, -20, 300, 100);
		add("fluorine", FluidLiquid.GAS, 0xD3C75D, -20, 300, 100);
		add("chlorine", FluidLiquid.GAS, 0xB4C45A, -20, 300, 100);
		add("nitrogen", FluidLiquid.GAS, 0x7CC37B, -20, 300, 100);
		add("diborane", FluidLiquid.GAS, 0xCC6E8C, -20, 300, 100);

		// Upstream 2.19d multiblock recipes use these exact fluid IDs and properties.
		add("ice", FluidLiquid.LIQUID, 0xAFF1FF, 1000, 250, 2000);
		add("slurry_ice", FluidLiquid.LIQUID, 0x7EAEB7, 950, 270, 4000);
		add("preheated_water", FluidLiquid.LIQUID, 0x1D35F2, 1000, 400, 250);
		add("condensate_water", FluidLiquid.LIQUID, 0x2F43F4, 1000, 350, 850);
		// Dedicated steam grades used by the 2.19d heat-exchanger, turbine and condenser chains.
		add("high_pressure_steam", FluidLiquid.STEAM, 0xBDBDBD, -10, 600, 40);
		add("exhaust_steam", FluidLiquid.STEAM, 0x7E7E7E, -10, 400, 40);
		add("low_pressure_steam", FluidLiquid.STEAM, 0xA8A8A8, -10, 550, 40);
		add("low_quality_steam", FluidLiquid.STEAM, 0x828282, -10, 350, 40);
		add("emergency_coolant", FluidLiquid.LIQUID, 0x6DD0E7, 2000, 250, 2000);
		add("emergency_coolant_heated", FluidLiquid.LIQUID, 0xCDBEE7, 2000, 400, 1500, 7);
		add("ammonia", FluidLiquid.GAS, 0x7AC3A0, -20, 300, 100);
		add("carbon_dioxide", FluidLiquid.GAS, 0x5C635A, -20, 300, 100);
		add("carbon_monoxide", FluidLiquid.GAS, 0x4C5649, -20, 300, 100);
		add("oxygen_difluoride", FluidLiquid.GAS, 0xEA1B01, -20, 300, 100);
		add("fluoromethane", FluidLiquid.GAS, 0x424C05, -20, 300, 100);
		add("ethene", FluidLiquid.GAS, 0xFFE4A3, -20, 300, 100);
		add("hydrogen_chloride", FluidLiquid.GAS, 0xB9C99A, -20, 300, 100);
		add("boric_acid", FluidLiquid.LIQUID, 0x696939, 1100, 300, 1000);
		add("methanol", FluidLiquid.LIQUID, 0x71524C, 800, 300, 800);
		add("beryllium", FluidLiquid.OPAQUE, 0xD4DBC2, 2500, 1300, 1800);
		// Molten rare-earth products from the upstream hodybef_vapor electrolyser recipe.
		add("holmium", FluidLiquid.OPAQUE, 0xDCB49C, 5000, 1200, 8000, 10);
		add("dysprosium", FluidLiquid.OPAQUE, 0xC381E4, 5000, 1200, 8000, 10);
		add("sulfur", FluidLiquid.OPAQUE, 0xDEDE7A, 1800, 400, 1800);
		add("carbon", FluidLiquid.OPAQUE, 0x202020, 1800, 1500, 2000);
		add("manganese", FluidLiquid.OPAQUE, 0x7284CC, 2500, 1400, 2000);
		add("manganese_dioxide", FluidLiquid.OPAQUE, 0x28211E, 3000, 1500, 2500);
		add("arsenic", FluidLiquid.OPAQUE, 0x818475, 2500, 900, 1800);
		add("bas", FluidLiquid.OPAQUE, 0x9B9B89, 3000, 1400, 2500);
		add("alugentum", FluidLiquid.OPAQUE, 0xB5C9CB, 3000, 1400, 2500);
		add("alumina", FluidLiquid.OPAQUE, 0x919880, 3000, 1500, 2500);
		add("aluminum", FluidLiquid.OPAQUE, 0xB5ECD5, 2500, 1300, 1800);
		add("silver", FluidLiquid.OPAQUE, 0xE2DAF6, 2500, 1300, 1800);
		add("sodium", FluidLiquid.OPAQUE, 0xC1898C, 900, 400, 500);
		add("potassium", FluidLiquid.OPAQUE, 0xB8C503, 850, 400, 500);
		add("naoh", FluidLiquid.OPAQUE, 0xC2B7BB, 1500, 800, 1500);
		add("koh", FluidLiquid.OPAQUE, 0xB8C6B0, 1500, 800, 1500);
		add("lif", FluidLiquid.OPAQUE, 0xCDCDCB, 2500, 1200, 2000);
		add("bef2", FluidLiquid.OPAQUE, 0xBEC6AA, 2500, 1200, 2000);
		add("flibe", FluidLiquid.OPAQUE, 0xC1C8B0, 2200, 1000, 1800);

		// Upstream 2o Chemical Reactor intermediates and products. These use
		// the same snake_case registry names as the upstream recipes; the few
		// older camelCase fluids are resolved through FluidRecipeHelper aliases.
		add("methane", FluidLiquid.GAS, 0xD9AFB3, -20, 300, 100);
		add("ethyne", FluidLiquid.GAS, 0xFFE442, -20, 300, 100);
		add("sulfur_hexafluoride", FluidLiquid.GAS, 0xC6FC46, -20, 300, 100);
		// Upstream gas-cooler/turbine/exchanger cycle: coolant -> hot gas -> exhaust gas.
		for (int i = 0; i < GAS_COOLANTS.length; i++) {
			add(GAS_COOLANTS[i] + "_hot", FluidLiquid.GAS, GAS_COOLANT_COLORS[i], -10, 1000, 40);
			add(GAS_COOLANTS[i] + "_exhaust", FluidLiquid.GAS, GAS_COOLANT_COLORS[i], -10, 800, 40);
		}
		add("hydrogen_peroxide", FluidLiquid.LIQUID, 0xE3E7E2, 1000, 300, 1000);
		add("benzene", FluidLiquid.LIQUID, 0x999999, 800, 300, 800);
		add("phenol", FluidLiquid.LIQUID, 0xF2F2F2, 1100, 300, 1000);
		add("fluorobenzene", FluidLiquid.LIQUID, 0xBAB58B, 900, 300, 900);
		add("difluorobenzene", FluidLiquid.LIQUID, 0x8CB57B, 900, 300, 900);
		add("dimethyldifluorosilane", FluidLiquid.LIQUID, 0xAEAF80, 900, 300, 900);
		add("barium", FluidLiquid.OPAQUE, 0x4B4B4B, 5000, 1200, 8000);
		add("barium_sulfide", FluidLiquid.OPAQUE, 0xBDA776, 5000, 1200, 8000);
		add("nickel", FluidLiquid.OPAQUE, 0xA3A998, 5000, 1300, 8000);
		add("nickel_oxide", FluidLiquid.OPAQUE, 0x435E49, 5000, 1200, 8000);
		add("nickel_sulfide", FluidLiquid.OPAQUE, 0xCBD3AD, 5000, 1200, 8000);
		add("aluminum_sulfide", FluidLiquid.OPAQUE, 0xBEFFA2, 5000, 1200, 8000);
		add("sodium_sulfide", FluidLiquid.OPAQUE, 0x9A8B0B, 5000, 1200, 8000);
		add("potassium_sulfide", FluidLiquid.OPAQUE, 0x917C34, 5000, 1200, 8000);
		add("chromium", FluidLiquid.OPAQUE, 0xE7E7E7, 5000, 1300, 8000);
		add("nichrome", FluidLiquid.OPAQUE, 0x5F6958, 5000, 1300, 8000);
		add("molybdenum", FluidLiquid.OPAQUE, 0xBCC5E4, 5000, 1300, 8000);
		add("hastelloy", FluidLiquid.OPAQUE, 0x8F9C9D, 5000, 1300, 8000);
		add("lead_platinum", FluidLiquid.OPAQUE, 0x415B60, 5000, 1300, 8000);
		add("silicon", FluidLiquid.OPAQUE, 0x676767, 3000, 1400, 5000);
		add("bacro", FluidLiquid.OPAQUE, 0x5E615E, 5000, 1200, 8000);
		add("baalo", FluidLiquid.OPAQUE, 0x857958, 5000, 1200, 8000);
		add("dfdps", FluidLiquid.OPAQUE, 0xB4B3A7, 5000, 1500, 8000);
		add("polyphenylene_sulfide", FluidLiquid.OPAQUE, 0x3F3D3E, 5000, 1500, 8000);
		add("polydimethylsilylene", FluidLiquid.OPAQUE, 0x774F60, 5000, 1500, 8000);
		add("polyethersulfone", FluidLiquid.OPAQUE, 0xC9B8A6, 5000, 1500, 8000);
		add("polytetrafluoroethene", FluidLiquid.OPAQUE, 0x7F9F4D, 5000, 1500, 8000);
		add("hodybeso_solution", FluidLiquid.LIQUID, 0x7C7EA1, 1000, 300, 1000);
		add("fso_vapor", FluidLiquid.GAS, 0x8C862E, 100, 1000, 200);
		add("hodybef_vapor", FluidLiquid.GAS, 0xA18A72, 100, 1000, 200);

		// Item/fluid chains used by the Salt Mixer.
		add("coal", FluidLiquid.OPAQUE, 0x202020, 1800, 1500, 2000);
		add("steel", FluidLiquid.OPAQUE, 0x7B7B7B, 7800, 1500, 5000);
		add("ferroboron", FluidLiquid.OPAQUE, 0x4A4A4A, 7000, 1500, 5000);
		add("tough", FluidLiquid.OPAQUE, 0x150F21, 7000, 1600, 5000);
		add("hard_carbon", FluidLiquid.OPAQUE, 0x195970, 1800, 1400, 2000);
		add("chocolate_liquor", FluidLiquid.OPAQUE, 0x41241C, 1300, 320, 2800);
		add("unsweetened_chocolate", FluidLiquid.OPAQUE, 0x2C0A08, 1300, 320, 2800);
		add("dark_chocolate", FluidLiquid.OPAQUE, 0x2C0B06, 1300, 320, 2800);
		add("milk_chocolate", FluidLiquid.OPAQUE, 0x884121, 1300, 320, 2800);
		add("milk", FluidLiquid.LIQUID, 0xDEDBCF, 1100, 300, 1000);
		add("gelatin", FluidLiquid.OPAQUE, 0xDDD09C, 1200, 320, 2000);
		add("hydrated_gelatin", FluidLiquid.OPAQUE, 0xC9C1A1, 1100, 320, 1500);
		add("marshmallow", FluidLiquid.OPAQUE, 0xE1E1E3, 1200, 320, 2500);

		// Molten element/isotope fluids and their fluoride/FLIBE forms.
		addFissionElement("boron", 0x7D7D7D);
		addFissionIsotope("boron10", 0x7D7D7D);
		addFissionIsotope("boron11", 0x7D7D7D);
		addFissionElement("lithium", 0xEFEFEF);
		addFissionIsotope("lithium6", 0xEFEFEF);
		addFissionIsotope("lithium7", 0xEFEFEF);
		addFissionElement("thorium", 0x242424);
		addFissionElement("uranium", 0x375437);
		addFissionElement("neptunium", 0x293E40);
		addFissionElement("plutonium", 0xDBDBDB);
		addFissionElement("americium", 0x393725);
		addFissionElement("curium", 0x311137);
		addFissionElement("berkelium", 0x5A2301);
		addFissionElement("californium", 0x460D12);
		addFissionIsotope("thorium_230", 0x383838);
		addFissionIsotope("uranium_233", 0x212E20);
		addFissionIsotope("uranium_235", 0x102D10);
		addFissionIsotope("uranium_238", 0x333E32);
		addFissionIsotope("neptunium_236", 0x293E40);
		addFissionIsotope("neptunium_237", 0x2E3A42);
		addFissionIsotope("plutonium_238", 0x999999);
		addFissionIsotope("plutonium_239", 0x9E9E9E);
		addFissionIsotope("plutonium_241", 0x909090);
		addFissionIsotope("plutonium_242", 0xABABAB);
		addFissionIsotope("americium_241", 0x393725);
		addFissionIsotope("americium_242", 0x332D1A);
		addFissionIsotope("americium_243", 0x2C280C);
		addFissionIsotope("curium_243", 0x311137);
		addFissionIsotope("curium_245", 0x2D102D);
		addFissionIsotope("curium_246", 0x3F2442);
		addFissionIsotope("curium_247", 0x321635);
		addFissionIsotope("berkelium_247", 0x5A2301);
		addFissionIsotope("berkelium_248", 0x602502);
		addFissionIsotope("californium_249", 0x460D12);
		addFissionIsotope("californium_250", 0x3E0C14);
		addFissionIsotope("californium_251", 0x3B0B16);
		addFissionIsotope("californium_252", 0x430B0E);

		// Radioactive liquids and stable molten products used by the upstream
		// Decay Pool heat-source recipes. Caesium-137 keeps the upstream spelling;
		// the recipe helper also accepts the American alias if another mod owns it.
		addFissionIsotope("strontium_90", 0xB8BE88);
		addFissionIsotope("ruthenium_106", 0xA3A3A3);
		addFissionIsotope("caesium_137", 0xADADAD);
		addFissionIsotope("promethium_147", 0x96C199);
		addFissionIsotope("europium_155", 0x74664A);
		addFissionElement("zirconium", 0xE0E0B8);
		addFissionElement("palladium", 0x767676);
		addFissionElement("barium", 0x4B4B4B);
		addFissionElement("samarium", 0xC8B4D0);
		addFissionElement("gadolinium", 0x99C3F2);

		// Coolant/NAK pairs consumed by the upstream Centrifuge and Salt Mixer.
		add("nak", FluidLiquid.LIQUID, 0xFFE5BC, 850, 400, 500);
		addCoolant("redstone", 0xAB1C09);
		addCoolant("quartz", 0xECE9E2);
		addCoolant("gold", 0xE6DA3C);
		addCoolant("glowstone", 0xA38037);
		addCoolant("lapis", 0x27438A);
		addCoolant("diamond", 0x6FDFDA);
		addCoolant("liquidhelium", 0xF3433D);
		addCoolant("ender", 0x14584D);
		addCoolant("cryotheum", 0x0099C1);
		addCoolant("iron", 0x8D1515);
		addCoolant("emerald", 0x51D975);
		addCoolant("copper", 0x5C2F1A);
		addCoolant("tin", 0xD9DDF0);
		addCoolant("magnesium", 0xEED5E1);

		// Remaining upstream 2.19d pairs. The legacy "liquidhelium" and
		// "ender" IDs above stay registered for existing 1.7.10 worlds.
		addCoolant("obsidian", 0x1C1828);
		addCoolant("nether_brick", 0x271317);
		addCoolant("prismarine", 0x70A695);
		addCoolant("slime", 0x79C865);
		addCoolant("end_stone", 0xE7E9B3);
		addCoolant("purpur", 0xA979A9);
		addCoolant("lead", 0x3F4C4C);
		addCoolant("boron", 0x7D7D7D);
		addCoolant("lithium", 0xEFEFEF);
		addCoolant("manganese", 0x99A1CA);
		addCoolant("aluminum", 0xB5ECD5);
		addCoolant("silver", 0xE2DAF6);
		addCoolant("fluorite", 0x8AB492);
		addCoolant("villiaumite", 0xB06C56);
		addCoolant("carobbiite", 0x95A251);
		addCoolant("arsenic", 0x818475);
		addCoolant("liquid_nitrogen", 0x31C23A);
		// In 1.7.10 the canonical upstream liquid_helium input resolves to
		// NuclearCraft.liquidHelium; only its new NaK product needs registering.
		addCoolantNAKOnly("liquid_helium", 0xF3433D);
		addCoolant("enderium", 0x0B5B5C);

		// Fuel fluids used by the upstream isotope-centrifuging and reprocessing recipes.
		addFuel("tbu", 0x272727);
		addFuel("leu_233", 0x1D321B); addFuel("heu_233", 0x123B0D);
		addFuel("leu_235", 0x1D321B); addFuel("heu_235", 0x123B0D);
		addFuel("len_236", 0x1B3132); addFuel("hen_236", 0x0D393B);
		addFuel("lep_239", 0x949494); addFuel("hep_239", 0x8A8A8A);
		addFuel("lep_241", 0x969696); addFuel("hep_241", 0x8C8C8C);
		addFuel("mix_239", 0x485547); addFuel("mix_241", 0x404E3E);
		addFuel("lea_242", 0x322C1B); addFuel("hea_242", 0x3B2F0D);
		addFuel("lecm_243", 0x301B32); addFuel("hecm_243", 0x360D3B);
		addFuel("lecm_245", 0x2D1A2D); addFuel("hecm_245", 0x340B2E);
		addFuel("lecm_247", 0x331F35); addFuel("hecm_247", 0x39103E);
		addFuel("leb_248", 0x4A1B04); addFuel("heb_248", 0x571B00);
		addFuel("lecf_249", 0x3D0310); addFuel("hecf_249", 0x4A0212);
		addFuel("lecf_251", 0x3A0313); addFuel("hecf_251", 0x460215);
	}

	private static void addFissionElement(String name, int color) {
		addFissionVariant(name, color);
	}

	private static void addFissionIsotope(String name, int color) {
		addFissionVariant(name, color);
	}

	private static void addFissionVariant(String name, int color) {
		add(name, FluidLiquid.OPAQUE, color, 2500, 1200, 1800);
		add(name + "_fluoride", FluidLiquid.OPAQUE, lighten(color, 20), 2500, 1200, 1800);
		add(name + "_fluoride_flibe", FluidLiquid.OPAQUE, lighten(color, 35), 2200, 1000, 1800);
	}

	private static void addFuel(String name, int color) {
		addFuelVariant("fuel_" + name, color);
		addFuelVariant("depleted_fuel_" + name, lighten(color, 25));
	}

	private static void addFuelVariant(String name, int color) {
		add(name, FluidLiquid.OPAQUE, color, 2500, 1200, 1800);
		add(name + "_fluoride", FluidLiquid.OPAQUE, lighten(color, 20), 2500, 1200, 1800);
		add(name + "_fluoride_flibe", FluidLiquid.OPAQUE, lighten(color, 35), 2200, 1000, 1800);
	}

	private static void addCoolant(String name, int color) {
		add(name, FluidLiquid.OPAQUE, color, 2500, 1300, 2500);
		addCoolantNAKOnly(name, color);
	}

	private static void addCoolantNAKOnly(String name, int color) {
		add(name + "_nak", FluidLiquid.LIQUID, lighten(color, 25), 1000, 500, 900);
	}

	private static int lighten(int color, int amount) {
		int red = Math.min(255, ((color >> 16) & 0xFF) + amount);
		int green = Math.min(255, ((color >> 8) & 0xFF) + amount);
		int blue = Math.min(255, (color & 0xFF) + amount);
		return (red << 16) | (green << 8) | blue;
	}

	/** Only register blocks and buckets for fluids we own; foreign registry entries are reused as-is. */
	private static Fluid add(String name, int kind, int color, int density, int temperature, int viscosity) {
		return add(name, kind, color, density, temperature, viscosity, 0);
	}

	private static Fluid add(String name, int kind, int color, int density, int temperature,
			int viscosity, int luminosity) {
		Fluid fluid = FluidRegistry.getFluid(name);
		if (fluid != null) return fluid;

		FluidLiquid candidate = new FluidLiquid(name, kind, color, density, temperature, viscosity);
		candidate.setLuminosity(luminosity);
		if (!FluidRegistry.registerFluid(candidate)) return FluidRegistry.getFluid(name);
		Material material = kind == FluidLiquid.GAS
			? NuclearCraft.gasMaterial.setReplaceable()
			: NuclearCraft.steamMaterial.setReplaceable();
		BlockFluidGeneric block = new BlockFluidGeneric(candidate, material,
			candidate.stillTexture(), candidate.flowingTexture());
		block.setBlockName(name + "Block");
		FluidBlockRegistration.register(block, name + "Block");
		BUCKET_FLUIDS.add(candidate);
		return candidate;
	}

	public static void registerBuckets() {
		if (bucketsRegistered) return;
		bucketsRegistered = true;
		for (int i = 0; i < BUCKET_FLUIDS.size(); i++) {
			Fluid fluid = BUCKET_FLUIDS.get(i);
			Block block = fluid == null ? null : fluid.getBlock();
			if (block == null) continue;
			String itemName = "bucket_" + fluid.getName();
			ItemBucket bucket = new ItemBucketNC(block);
			bucket.setUnlocalizedName(itemName);
			bucket.setCreativeTab(NuclearCraft.tabNC);
			GameRegistry.registerItem(bucket, itemName);
			FluidContainerRegistry.registerFluidContainer(new FluidStack(fluid, FluidContainerRegistry.BUCKET_VOLUME),
				new ItemStack(bucket), new ItemStack(Items.bucket));
		}
	}
}
