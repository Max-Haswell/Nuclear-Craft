package nc.block.fluid;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import cpw.mods.fml.common.registry.GameRegistry;
import nc.NuclearCraft;
import nc.itemblock.fluid.ItemBucketNC;
import net.minecraft.block.Block;
import net.minecraft.init.Items;
import net.minecraft.item.ItemBucket;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidContainerRegistry;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;

/** Fluids used by the 2.19d Enricher processor and its recipes. */
public final class EnricherFluids {

	private static final Map<String, Integer> COLORS = new HashMap<String, Integer>();
	private static final List<Fluid> BUCKET_FLUIDS = new ArrayList<Fluid>();
	private static boolean registered;
	private static boolean bucketsRegistered;

	private EnricherFluids() {}

	/** Register recipe fluids missing from the 1.7.10 port. */
	public static void register() {
		if (registered) return;
		registered = true;

		// Aqueous solutions use the upstream 50% solute/water colors and defaults.
		addFluid("boron_nitride_solution", waterBlend(0x6F8E5C, 0.5F), FluidLiquid.LIQUID, 1000, 300, 1000);
		addFluid("fluorite_water", waterBlend(0x8AB492, 0.5F), FluidLiquid.LIQUID, 1000, 300, 1000);
		addFluid("calcium_sulfate_solution", waterBlend(0xB8B0A6, 0.5F), FluidLiquid.LIQUID, 1000, 300, 1000);
		addFluid("sodium_fluoride_solution", waterBlend(0xC2B1A1, 0.5F), FluidLiquid.LIQUID, 1000, 300, 1000);
		addFluid("potassium_fluoride_solution", waterBlend(0xC1C99D, 0.5F), FluidLiquid.LIQUID, 1000, 300, 1000);
		addFluid("sodium_hydroxide_solution", waterBlend(0xC2B7BB, 0.5F), FluidLiquid.LIQUID, 1000, 300, 1000);
		addFluid("potassium_hydroxide_solution", waterBlend(0xB8C6B0, 0.5F), FluidLiquid.LIQUID, 1000, 300, 1000);
		addFluid("borax_solution", waterBlend(0xEEEEEE, 0.5F), FluidLiquid.LIQUID, 1000, 300, 1000);
		addFluid("irradiated_borax_solution", waterBlend(0xFFD0A3, 0.5F), FluidLiquid.LIQUID, 1000, 300, 1000);
		addFluid("ammonium_sulfate_solution", waterBlend(0x6CA377, 0.5F), FluidLiquid.LIQUID, 1000, 300, 1000);
		addFluid("ammonium_bisulfate_solution", waterBlend(0x5F8450, 0.5F), FluidLiquid.LIQUID, 1000, 300, 1000);
		addFluid("ammonium_persulfate_solution", waterBlend(0x74A364, 0.5F), FluidLiquid.LIQUID, 1000, 300, 1000);
		addFluid("hydroquinone_solution", waterBlend(0xB7B7B7, 0.5F), FluidLiquid.LIQUID, 1000, 300, 1000);
		addFluid("sodium_hydroquinone_solution", waterBlend(0xC9B9BA, 0.5F), FluidLiquid.LIQUID, 1000, 300, 1000);
		addFluid("potassium_hydroquinone_solution", waterBlend(0xC6CA94, 0.5F), FluidLiquid.LIQUID, 1000, 300, 1000);
		addFluid("dysprholminite_water", waterBlend(0x454215, 0.5F), FluidLiquid.LIQUID, 1000, 300, 1000);
		// Upstream makes hodybeso_solution in ChemicalReactorRecipes, not in the Enricher.

		// Additional crystallizer inputs used by the silicon-carbide chain.
		addFluid("orthosilicic_acid", 0xB8B8B8, FluidLiquid.LIQUID, 1300, 300, 1000);
		addFluid("sic_vapor", 0x78746A, FluidLiquid.GAS, 100, 1500, 200);

		// Additional products used by the Extractor processor recipes.
		addFluid("helium_3", 0xCBBB67, FluidLiquid.GAS, -20, 300, 100);
		addFluid("cocoa_butter", 0xF6EEBF, FluidLiquid.LIQUID, 1200, 320, 3000);

		// Additional reactants and products used by non-water recipes.
		addFluid("barium_oxide", 0xC7D4D6, FluidLiquid.OPAQUE, 5000, 1200, 8000);
		addFluid("bacro_nio", 0x414641, FluidLiquid.OPAQUE, 5000, 1200, 8000);
		addFluid("ethanol", 0x655140, FluidLiquid.LIQUID, 800, 300, 800);
		addFluid("redstone_ethanol", 0x8B3D28, FluidLiquid.LIQUID, 1000, 300, 1000);
		addFluid("radaway", 0x7F8D9C, FluidLiquid.LIQUID, 1000, 300, 1000);
		addFluid("radaway_slow", 0x7C8796, FluidLiquid.LIQUID, 1000, 300, 1000);
		addFluid("soul", 0x7B6F68, FluidLiquid.GAS, -10, 300, 40);
		addFluid("mysterious_soul", 0x985CA4, FluidLiquid.GAS, -10, 300, 40);
	}

	/**
	 * Create a registered fluid if another mod has not already supplied it.
	 * Existing fluids are reused, avoiding duplicate registry names.
	 */
	private static Fluid addFluid(String name, int color, int kind, int density, int temperature, int viscosity) {
		Fluid fluid = FluidRegistry.getFluid(name);
		if (fluid == null) {
			Fluid candidate = new FluidLiquid(name, kind, color, density, temperature, viscosity);
			if (FluidRegistry.registerFluid(candidate)) {
				fluid = candidate;
				if (kind == FluidLiquid.OPAQUE) fluid.setLuminosity(10);
			} else {
				fluid = FluidRegistry.getFluid(name);
			}
		}
		if (fluid == null) return null;

		COLORS.put(fluid.getName(), Integer.valueOf(color));
		if (fluid.getBlock() == null) {
			BlockFluidGeneric block;
			if ("soul".equals(name) || "mysterious_soul".equals(name)) {
				// Soul uses an animated dedicated sprite and dissipates at the source.
				block = new BlockFluidSoul(fluid, "fluid/soul");
			} else {
				String still = "fluid/liquidstill";
				String flowing = "fluid/liquidflow";
				if (fluid instanceof FluidLiquid) {
					still = ((FluidLiquid) fluid).stillTexture();
					flowing = ((FluidLiquid) fluid).flowingTexture();
				} else if (kind == FluidLiquid.OPAQUE) {
					still = "fluid/liquidopaquestill";
					flowing = "fluid/liquidopaqueflow";
				}
				block = new BlockFluidGeneric(fluid, NuclearCraft.steamMaterial.setReplaceable(), still, flowing);
			}
			block.setBlockName(name + "Block");
			FluidBlockRegistration.register(block, name + "Block");
		}
		if (fluid.getBlock() instanceof BlockFluidGeneric && !BUCKET_FLUIDS.contains(fluid)) BUCKET_FLUIDS.add(fluid);
		return fluid;
	}

	/** Register usable buckets after the fluid blocks and normal items exist. */
	public static void registerBuckets() {
		if (bucketsRegistered) return;
		bucketsRegistered = true;
		for (Fluid fluid : BUCKET_FLUIDS) {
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

	/** Blend a solute color with the upstream water base color for salt solutions. */
	private static int waterBlend(int soluteColor, float ratio) {
		double blend = Math.max(0D, Math.min(1D, ratio));
		int waterColor = 0x2F43F4;
		int red = blendChannel(waterColor, soluteColor, blend, 16);
		int green = blendChannel(waterColor, soluteColor, blend, 8);
		int blue = blendChannel(waterColor, soluteColor, blend, 0);
		return (red << 16) | (green << 8) | blue;
	}

	private static int blendChannel(int firstColor, int secondColor, double blend, int shift) {
		int first = (firstColor >> shift) & 0xFF;
		int second = (secondColor >> shift) & 0xFF;
		return (int) (first + (second - first) * blend);
	}

	/** Resolve a fluid by its registry ID after {@link #register()} has run. */
	public static Fluid getFluid(String name) {
		return name == null ? null : FluidRegistry.getFluid(name);
	}

	/** Color used for the Enricher GUI tank indicators. */
	public static int color(Fluid fluid) {
		if (fluid == null) return 0x777777;
		Integer color = COLORS.get(fluid.getName());
		if (color != null) return color.intValue();
		if ("water".equals(fluid.getName())) return 0x3F76E4;
		if ("cryotheum".equals(fluid.getName())) return 0x0099C1;
		if ("NuclearCraft.liquidHelium".equals(fluid.getName())) return 0x9BD7E8;
		return 0x777777;
	}
}
