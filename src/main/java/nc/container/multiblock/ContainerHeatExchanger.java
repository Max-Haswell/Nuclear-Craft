package nc.container.multiblock;

import nc.tile.multiblock.TileHeatExchanger;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.Slot;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;

/** Inventory and synchronized status values for the heat-exchanger GUI. */
public class ContainerHeatExchanger extends Container {

	private final TileHeatExchanger entity;
	public int lastGeneration;
	public int lastSteam;
	public int lastEnergy;
	public int lastCondensate;
	public int lastInputFluidId = -1;
	public int lastOutputFluidId = -1;
	/** Heat-loop temperature in percent. */
	public int lastHeat;
	private int inputAmountLow;
	private int outputAmountLow;

	public ContainerHeatExchanger(InventoryPlayer inventory, TileHeatExchanger entity) {
		this.entity = entity;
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
	public void detectAndSendChanges() {
		super.detectAndSendChanges();
		int inputFluidId = fluidId(entity.tank.getFluid());
		int outputFluidId = fluidId(entity.waterTank.getFluid());
		for (int i = 0; i < crafters.size(); ++i) {
			ICrafting crafting = (ICrafting) crafters.get(i);
			MultiblockProgressSync.sendInt(this, crafting, 1, 7, entity.generation);
			MultiblockProgressSync.sendInt(this, crafting, 2, 4, entity.tank.getFluidAmount());
			MultiblockProgressSync.sendInt(this, crafting, 3, 5, entity.storage.getEnergyStored());
			crafting.sendProgressBarUpdate(this, 6, entity.heatPercent());
			crafting.sendProgressBarUpdate(this, 8, inputFluidId);
			crafting.sendProgressBarUpdate(this, 9, outputFluidId);
			MultiblockProgressSync.sendInt(this, crafting, 10, 11, entity.waterTank.getFluidAmount());
		}
	}

	@Override
	public void updateProgressBar(int slot, int value) {
		if (slot == 1) lastGeneration = MultiblockProgressSync.combine(value, lastGeneration >>> 16);
		if (slot == 7) lastGeneration = MultiblockProgressSync.combine(lastGeneration, value);
		if (slot == 2) lastSteam = MultiblockProgressSync.combine(value, lastSteam >>> 16);
		if (slot == 4) lastSteam = MultiblockProgressSync.combine(lastSteam, value);
		if (slot == 3) lastEnergy = MultiblockProgressSync.combine(value, lastEnergy >>> 16);
		if (slot == 5) lastEnergy = MultiblockProgressSync.combine(lastEnergy, value);
		if (slot == 6) lastHeat = value;
		if (slot == 8) lastInputFluidId = decodeFluidId(value);
		if (slot == 9) lastOutputFluidId = decodeFluidId(value);
		if (slot == 10) outputAmountLow = MultiblockProgressSync.part(value);
		if (slot == 11) lastCondensate = MultiblockProgressSync.combine(outputAmountLow, value);
	}

	private int decodeFluidId(int value) {
		return value == -1 ? -1 : MultiblockProgressSync.part(value);
	}

	private int fluidId(FluidStack stack) {
		return stack == null || stack.getFluid() == null ? -1 : stack.getFluid().getID();
	}

	public Fluid inputFluid() {
		return lastInputFluidId < 0 ? null : FluidRegistry.getFluid(lastInputFluidId);
	}

	public Fluid outputFluid() {
		return lastOutputFluidId < 0 ? null : FluidRegistry.getFluid(lastOutputFluidId);
	}

	public boolean canInteractWith(EntityPlayer player) {
		return player.getDistanceSq(entity.xCoord + 0.5D, entity.yCoord + 0.5D, entity.zCoord + 0.5D) <= 64D;
	}
}
