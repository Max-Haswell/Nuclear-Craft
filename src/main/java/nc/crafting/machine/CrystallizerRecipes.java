package nc.crafting.machine;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import nc.crafting.NCRecipeHelper;
import nc.item.NCItems;
import nc.radiation.RadiationSources;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidContainerRegistry;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.oredict.OreDictionary;

/**
 * Item recipes retained from the 1.7.10 port plus the solution-crystallization
 * recipes from NuclearCraft 2.19d. Fluid recipes use a dedicated input tank;
 * they do not displace the machine's existing item-input mode.
 */
public class CrystallizerRecipes extends NCRecipeHelper {

	private static final int BUCKET_VOLUME = FluidContainerRegistry.BUCKET_VOLUME;
	private static final int GEM_VOLUME = 666;
	private static final int INGOT_VOLUME = 144;
	private static final CrystallizerRecipes recipes = new CrystallizerRecipes();

	// NCRecipeHelper invokes addRecipes() from its constructor, before subclass
	// field initializers run, so this list is allocated inside addRecipes().
	private List<FluidRecipe> fluidRecipes;

	public CrystallizerRecipes() {
		super(1, 1);
	}

	public static final CrystallizerRecipes instance() {
		return recipes;
	}

	@Override
	public void addRecipes() {
		fluidRecipes = new ArrayList<FluidRecipe>();

		// Existing 1.7.10 item-mode recipes.
		parts("tinyU238", "U238");
		parts("tinyU235", "U235");
		parts("tinyU233", "U233");
		parts("tinyPu238", "Pu238");
		parts("tinyPu239", "Pu239");
		parts("tinyPu242", "Pu242");
		parts("tinyPu241", "Pu241");
		parts("tinyTh232", "Th232");
		parts("tinyTh230", "Th230");
		parts("dustTinyLead", "ingotLead");
		parts("tinyLi6", "Li6");
		parts("tinyB10", "B10");

		addRecipe(new ItemStack(NCItems.material, 1, 13), new ItemStack(Items.quartz, 1));
		// The quartz block is the available item-mode substitute for silica
		// precipitation from orthosilicic acid in the fluid recipe below.
		addRecipe(new ItemStack(Blocks.quartz_block, 1), new ItemStack(NCItems.compound, 1, 12));
		addRecipe(new ItemStack(NCItems.material, 1, 73), new ItemStack(NCItems.material, 1, 73));

		// Upstream solution crystallization (666 mB -> one dust each).
		addFluidRecipe("boron_nitride_solution", GEM_VOLUME, "dustBoronNitride", 1, 1D, 1D);
		addFluidRecipe("fluorite_water", GEM_VOLUME, "dustFluorite", 1, 1D, 1D);
		addFluidRecipe("calcium_sulfate_solution", GEM_VOLUME, "dustCalciumSulfate", 1, 1D, 1D);
		addFluidRecipe("sodium_fluoride_solution", GEM_VOLUME, "dustSodiumFluoride", 1, 1D, 1D);
		addFluidRecipe("potassium_fluoride_solution", GEM_VOLUME, "dustPotassiumFluoride", 1, 1D, 1D);
		addFluidRecipe("sodium_hydroxide_solution", GEM_VOLUME, "dustSodiumHydroxide", 1, 0.5D, 0.5D);
		addFluidRecipe("potassium_hydroxide_solution", GEM_VOLUME, "dustPotassiumHydroxide", 1, 0.5D, 0.5D);
		addFluidRecipe("borax_solution", GEM_VOLUME, "dustBorax", 1, 0.5D, 0.5D);
		// Upstream assigns this recipe one quarter of the Cs-137 source. Use the
		// 1.7.10 port's equivalent rate so the active Crystallizer emits radiation.
		addFluidRecipe("irradiated_borax_solution", GEM_VOLUME, "dustBorax", 1,
			0.5D, 0.5D, RadiationSources.ofOre("dustIrradiatedBorax"));
		addFluidRecipe("ammonium_sulfate_solution", GEM_VOLUME, "dustAmmoniumSulfate", 1, 1D, 1D);
		addFluidRecipe("ammonium_bisulfate_solution", GEM_VOLUME, "dustAmmoniumBisulfate", 1, 1D, 1D);
		addFluidRecipe("ammonium_persulfate_solution", GEM_VOLUME, "dustAmmoniumPersulfate", 1, 1D, 1D);
		addFluidRecipe("hydroquinone_solution", GEM_VOLUME, "dustHydroquinone", 1, 1D, 1D);
		addFluidRecipe("sodium_hydroquinone_solution", GEM_VOLUME, "dustSodiumHydroquinone", 1, 1D, 1D);
		addFluidRecipe("potassium_hydroquinone_solution", GEM_VOLUME, "dustPotassiumHydroquinone", 1, 1D, 1D);
		addFluidRecipe("dysprholminite_water", GEM_VOLUME, "dustDysprholminite", 1, 1D, 1D);

		addFluidRecipe("sic_vapor", INGOT_VOLUME, "fiberSiliconCarbide", 1, 2D, 2D);
		addFluidRecipe("orthosilicic_acid", BUCKET_VOLUME, "dustSilica", 1, 1D, 1D);
	}

	private void addFluidRecipe(String fluidName, int inputAmount, String outputOre, int outputAmount,
			double timeMultiplier, double powerMultiplier) {
		addFluidRecipe(fluidName, inputAmount, outputOre, outputAmount,
			timeMultiplier, powerMultiplier, 0D);
	}

	private void addFluidRecipe(String fluidName, int inputAmount, String outputOre, int outputAmount,
			double timeMultiplier, double powerMultiplier, double radiation) {
		Fluid fluid = FluidRegistry.getFluid(fluidName);
		ArrayList<ItemStack> outputs = OreDictionary.getOres(outputOre);
		if (fluid == null || inputAmount <= 0 || outputAmount <= 0 || outputs == null || outputs.isEmpty()
				|| radiation < 0D || Double.isNaN(radiation) || Double.isInfinite(radiation)) return;
		ItemStack output = outputs.get(0).copy();
		output.stackSize = outputAmount;
		fluidRecipes.add(new FluidRecipe(new FluidStack(fluid, inputAmount), output,
			timeMultiplier, powerMultiplier, radiation));
	}

	/** Nine small particles of one material make a full item. */
	private void parts(String tiny, String full) {
		if (OreDictionary.getOres(tiny).isEmpty() || OreDictionary.getOres(full).isEmpty()) return;
		addRecipe(oreStack(tiny, 9), oreStack(full, 1));
	}

	public List<FluidRecipe> fluidRecipes() {
		return Collections.unmodifiableList(fluidRecipes);
	}

	public FluidRecipe findFluidRecipe(FluidStack input) {
		if (input == null) return null;
		for (FluidRecipe recipe : fluidRecipes) {
			if (recipe.matches(input)) return recipe;
		}
		return null;
	}

	public boolean isFluidInput(Fluid fluid) {
		if (fluid == null) return false;
		for (FluidRecipe recipe : fluidRecipes) {
			if (recipe.input().getFluid() == fluid) return true;
		}
		return false;
	}

	/** One fluid input yields an item output in the existing output slot. */
	public static final class FluidRecipe {
		private final FluidStack input;
		private final ItemStack output;
		private final double timeMultiplier;
		private final double powerMultiplier;
		private final double radiation;

		private FluidRecipe(FluidStack input, ItemStack output, double timeMultiplier,
				double powerMultiplier, double radiation) {
			this.input = input.copy();
			this.output = output.copy();
			this.timeMultiplier = timeMultiplier;
			this.powerMultiplier = powerMultiplier;
			this.radiation = radiation;
		}

		public FluidStack input() { return input.copy(); }
		public ItemStack output() { return output.copy(); }
		public double timeMultiplier() { return timeMultiplier; }
		public double powerMultiplier() { return powerMultiplier; }
		/** Radiation emission per active machine tick, in the port's local dose scale. */
		public double radiation() { return radiation; }

		public boolean matches(FluidStack stack) {
			return stack != null && input.isFluidEqual(stack) && stack.amount >= input.amount;
		}
	}
}
