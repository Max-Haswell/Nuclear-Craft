package nc.crafting.recipe;

import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;

/** A processor recipe whose ingredients and products are fluids. */
public final class FluidProcessRecipe {
	private final FluidStack[] inputs;
	private final FluidStack[] outputs;
	private final double timeMultiplier;
	private final double powerMultiplier;

	public FluidProcessRecipe(FluidStack[] inputs, FluidStack[] outputs, double timeMultiplier, double powerMultiplier) {
		this.inputs = copy(inputs);
		this.outputs = copy(outputs);
		this.timeMultiplier = timeMultiplier;
		this.powerMultiplier = powerMultiplier;
	}

	private static FluidStack[] copy(FluidStack[] stacks) {
		if (stacks == null) return new FluidStack[0];
		FluidStack[] result = new FluidStack[stacks.length];
		for (int i = 0; i < stacks.length; i++) result[i] = stacks[i] == null ? null : stacks[i].copy();
		return result;
	}

	public FluidStack[] inputs() { return copy(inputs); }
	public FluidStack[] outputs() { return copy(outputs); }
	public double timeMultiplier() { return timeMultiplier; }
	public double powerMultiplier() { return powerMultiplier; }

	/** Match each occupied recipe input to the tank at the same index. */
	public boolean matches(FluidStack[] stored) {
		if (stored == null) return false;
		for (int i = 0; i < inputs.length; i++) {
			FluidStack required = inputs[i];
			if (required == null) continue;
			FluidStack present = i < stored.length ? stored[i] : null;
			if (present == null || !required.isFluidEqual(present) || present.amount < required.amount) return false;
		}
		return true;
	}

	/** Whether this recipe accepts the fluid in a particular input tank. */
	public boolean acceptsInput(int tank, Fluid fluid) {
		if (fluid == null || tank < 0 || tank >= inputs.length || inputs[tank] == null) return false;
		return inputs[tank].getFluid() == fluid;
	}

	public boolean hasInputs() {
		for (int i = 0; i < inputs.length; i++) if (inputs[i] != null) return true;
		return false;
	}

	public boolean hasOutputs() {
		for (int i = 0; i < outputs.length; i++) if (outputs[i] != null) return true;
		return false;
	}
}
