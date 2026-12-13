package nc.crafting.machine;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import nc.NuclearCraft;
import nc.crafting.NCRecipeHelper;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidContainerRegistry;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;

/**
 * Жидкостные рецепты процессора Supercooler из NuclearCraft 2.19d.
 *
 * Вход и выход машины — баки, поскольку рецепты upstream не преобразуют
 * предметы в предметы: газообразные гелий/азот сжижаются, а вода замерзает.
 * Если в сборке не зарегистрирована жидкость {@code ice}, последний рецепт
 * выдаёт обычный блок льда Minecraft — у 1.7.10 нет собственной жидкости льда.
 */
public class SupercoolerProcessorRecipes extends NCRecipeHelper {

	private static final SupercoolerProcessorRecipes recipes = new SupercoolerProcessorRecipes();

	// NCRecipeHelper вызывает addRecipes() из конструктора super(), до инициализации
	// полей этого класса, поэтому список создаётся непосредственно в addRecipes().
	private List<FluidRecipe> fluidRecipes;

	public SupercoolerProcessorRecipes() {
		super(1, 1);
	}

	public static final SupercoolerProcessorRecipes instance() {
		return recipes;
	}

	@Override
	public void addRecipes() {
		fluidRecipes = new ArrayList<FluidRecipe>();
		int bucket = FluidContainerRegistry.BUCKET_VOLUME;

		// Точные объёмы и коэффициенты времени/энергии из 2.19d. Upstream ID
		// liquidhelium отображается на существующий ID 1.7.10 NuclearCraft.liquidHelium.
		addFluidRecipe(NuclearCraft.helium, bucket * 8, NuclearCraft.liquidHelium, 25, 1D, 1D);
		addFluidRecipe(NuclearCraft.nitrogen, bucket * 8, NuclearCraft.liquidNitrogen, 25, 0.5D, 0.5D);
		addFluidRecipe(FluidRegistry.getFluid("emergency_coolant_heated"), bucket / 4,
			FluidRegistry.getFluid("emergency_coolant"), bucket / 4, 0.25D, 1D);

		Fluid water = FluidRegistry.getFluid("water");
		Fluid ice = FluidRegistry.getFluid("ice");
		if (water != null) {
			if (ice != null) {
				addFluidRecipe(water, bucket / 4, ice, bucket / 4, 0.25D, 0.5D);
			} else {
				// Если другой мод блокирует регистрацию fluid ID "ice", сохраним
				// преобразование upstream в обычный блок льда.
				fluidRecipes.add(new FluidRecipe(new FluidStack(water, bucket / 4), null,
					new ItemStack(Blocks.ice, 1), 0.25D, 0.5D));
			}
		}
	}

	private void addFluidRecipe(Fluid input, int inputAmount, Fluid output, int outputAmount,
			double timeMultiplier, double powerMultiplier) {
		if (input == null || output == null || inputAmount <= 0 || outputAmount <= 0) return;
		fluidRecipes.add(new FluidRecipe(new FluidStack(input, inputAmount),
			new FluidStack(output, outputAmount), null, timeMultiplier, powerMultiplier));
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

	/** Одно fluid-преобразование; выдаёт жидкость в бак или, при отсутствии ice-fluid, лёд в слот. */
	public static final class FluidRecipe {
		private final FluidStack input;
		private final FluidStack fluidOutput;
		private final ItemStack itemOutput;
		private final double timeMultiplier;
		private final double powerMultiplier;

		private FluidRecipe(FluidStack input, FluidStack fluidOutput, ItemStack itemOutput,
				double timeMultiplier, double powerMultiplier) {
			this.input = input.copy();
			this.fluidOutput = fluidOutput == null ? null : fluidOutput.copy();
			this.itemOutput = itemOutput == null ? null : itemOutput.copy();
			this.timeMultiplier = timeMultiplier;
			this.powerMultiplier = powerMultiplier;
		}

		public FluidStack input() { return input.copy(); }
		public FluidStack fluidOutput() { return fluidOutput == null ? null : fluidOutput.copy(); }
		public ItemStack itemOutput() { return itemOutput == null ? null : itemOutput.copy(); }
		public double timeMultiplier() { return timeMultiplier; }
		public double powerMultiplier() { return powerMultiplier; }

		public boolean matches(FluidStack stack) {
			return stack != null && input.isFluidEqual(stack) && stack.amount >= input.amount;
		}
	}
}
