package nc.container.multiblock;

import nc.tile.multiblock.TileCondenser;
import nc.tile.multiblock.TileMultiblockMachine;
import nc.tile.multiblock.TilePebbleFission;
import nc.tile.multiblock.TileTurbine;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.Slot;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;

/**
 * Empty multiblock container: player inventory plus fluid status sync when a
 * turbine or condenser uses the generic status GUI.
 */
public class ContainerMultiblockSimple extends Container {

	private final TileMultiblockMachine machine;
	private int sentInputAmount = Integer.MIN_VALUE;
	private int sentOutputAmount = Integer.MIN_VALUE;
	private int sentInputFluidId = Integer.MIN_VALUE;
	private int sentOutputFluidId = Integer.MIN_VALUE;

	private int inputAmount;
	private int outputAmount;
	private int inputFluidId = -1;
	private int outputFluidId = -1;
	private int inputAmountLow;
	private int outputAmountLow;

	public ContainerMultiblockSimple(InventoryPlayer inventory) {
		this(inventory, null);
	}

	public ContainerMultiblockSimple(InventoryPlayer inventory, TileEntity tile) {
		machine = tile instanceof TileMultiblockMachine ? (TileMultiblockMachine) tile : null;
		for (int i = 0; i < 3; i++) {
			for (int j = 0; j < 9; j++) {
				addSlotToContainer(new Slot(inventory, j + i * 9 + 9, 8 + j * 18, 84 + i * 18));
			}
		}
		for (int i = 0; i < 9; i++) {
			addSlotToContainer(new Slot(inventory, i, 8 + i * 18, 142));
		}
	}

	@Override
	public void addCraftingToCrafters(ICrafting crafting) {
		super.addCraftingToCrafters(crafting);
		if (machine == null) return;
		FluidStack input = inputFluidStack();
		FluidStack output = outputFluidStack();
		int currentInputAmount = input == null ? 0 : input.amount;
		int currentOutputAmount = output == null ? 0 : output.amount;
		int currentInputFluidId = fluidId(input);
		int currentOutputFluidId = fluidId(output);
		MultiblockProgressSync.sendInt(this, crafting, 0, 1, currentInputAmount);
		MultiblockProgressSync.sendInt(this, crafting, 2, 3, currentOutputAmount);
		crafting.sendProgressBarUpdate(this, 4, currentInputFluidId);
		crafting.sendProgressBarUpdate(this, 5, currentOutputFluidId);
		sentInputAmount = currentInputAmount;
		sentOutputAmount = currentOutputAmount;
		sentInputFluidId = currentInputFluidId;
		sentOutputFluidId = currentOutputFluidId;
	}

	@Override
	public void detectAndSendChanges() {
		super.detectAndSendChanges();
		if (machine == null) return;
		FluidStack input = inputFluidStack();
		FluidStack output = outputFluidStack();
		int currentInputAmount = input == null ? 0 : input.amount;
		int currentOutputAmount = output == null ? 0 : output.amount;
		int currentInputFluidId = fluidId(input);
		int currentOutputFluidId = fluidId(output);
		for (int i = 0; i < crafters.size(); i++) {
			ICrafting crafting = (ICrafting) crafters.get(i);
			if (sentInputAmount != currentInputAmount) {
				MultiblockProgressSync.sendInt(this, crafting, 0, 1, currentInputAmount);
			}
			if (sentOutputAmount != currentOutputAmount) {
				MultiblockProgressSync.sendInt(this, crafting, 2, 3, currentOutputAmount);
			}
			if (sentInputFluidId != currentInputFluidId) crafting.sendProgressBarUpdate(this, 4, currentInputFluidId);
			if (sentOutputFluidId != currentOutputFluidId) crafting.sendProgressBarUpdate(this, 5, currentOutputFluidId);
		}
		sentInputAmount = currentInputAmount;
		sentOutputAmount = currentOutputAmount;
		sentInputFluidId = currentInputFluidId;
		sentOutputFluidId = currentOutputFluidId;
	}

	@Override
	public void updateProgressBar(int id, int value) {
		if (id == 0) inputAmountLow = MultiblockProgressSync.part(value);
		if (id == 1) inputAmount = MultiblockProgressSync.combine(inputAmountLow, value);
		if (id == 2) outputAmountLow = MultiblockProgressSync.part(value);
		if (id == 3) outputAmount = MultiblockProgressSync.combine(outputAmountLow, value);
		if (id == 4) inputFluidId = decodeFluidId(value);
		if (id == 5) outputFluidId = decodeFluidId(value);
	}

	private int decodeFluidId(int value) {
		return value == -1 ? -1 : MultiblockProgressSync.part(value);
	}

	private int fluidId(FluidStack stack) {
		return stack == null || stack.getFluid() == null ? -1 : stack.getFluid().getID();
	}

	private FluidStack inputFluidStack() {
		if (machine instanceof TilePebbleFission) return ((TilePebbleFission) machine).pebbleInputFluid();
		return machine == null ? null : machine.tank.getFluid();
	}

	private FluidStack outputFluidStack() {
		if (machine instanceof TilePebbleFission) return ((TilePebbleFission) machine).pebbleOutputFluid();
		FluidTank tank = outputTank();
		return tank == null ? null : tank.getFluid();
	}

	private FluidTank outputTank() {
		if (machine instanceof TileTurbine) return ((TileTurbine) machine).exhaustTank;
		if (machine instanceof TileCondenser) return ((TileCondenser) machine).waterTank;
		return null;
	}

	public Fluid inputFluid() {
		return inputFluidId < 0 ? null : FluidRegistry.getFluid(inputFluidId);
	}

	public Fluid outputFluid() {
		return outputFluidId < 0 ? null : FluidRegistry.getFluid(outputFluidId);
	}

	public int inputAmount() { return inputAmount; }
	public int outputAmount() { return outputAmount; }

	public boolean canInteractWith(EntityPlayer player) {
		return true;
	}
}
