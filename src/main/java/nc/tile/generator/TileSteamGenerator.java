package nc.tile.generator;

import nc.NuclearCraft;
import nc.util.NCDirty;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidHandler;

public class TileSteamGenerator extends TileContinuousBase implements IFluidHandler {
	public int fluid;
	public FluidTank tank;
	private long[] fluidDirtyState;

	public TileSteamGenerator() {
		super("steamGenerator", NuclearCraft.steamRFUsageRate*20);
		tank = new FluidTank(NuclearCraft.steamRFUsageRate);
	}

	@Override
	public void updateEntity() {
		int fluidBefore = tank == null ? 0 : tank.getFluidAmount();
		long fluidIdBefore = fluidId();
		super.updateEntity();
		fluid = tank == null ? 0 : tank.getFluidAmount();
		long fluidId = fluidId();
		fluidDirtyState = NCDirty.update(this, fluidDirtyState, fluid, fluidId);
		if (fluidBefore != fluid || fluidIdBefore != fluidId) markDirty();
	}

	private long fluidId() {
		FluidStack stored = tank == null ? null : tank.getFluid();
		return stored == null || stored.getFluid() == null ? -1L : stored.getFluid().getID();
	}

	public void energy() {
		FluidStack stored = tank.getFluid();
		if (stored == null || !isSteam(stored.getFluid())) return;

		// Preserve whole mB units and leave steam stored when the RF buffer is full.
		int energyRoom = storage.getMaxEnergyStored() - storage.getEnergyStored();
		int steamToProcess = Math.min(tank.getFluidAmount(), Math.max(0, energyRoom / 2));
		if (steamToProcess <= 0) return;

		int acceptedEnergy = storage.receiveEnergy(2 * steamToProcess, false);
		int consumedSteam = Math.min(steamToProcess, acceptedEnergy / 2);
		if (consumedSteam > 0) tank.drain(consumedSteam, true);
	}

	public int fill(ForgeDirection from, FluidStack resource, boolean doFill) {
		if (resource == null || resource.getFluid() == null || !canFill(from, resource.getFluid())) return 0;
		int accepted = tank.fill(resource, doFill);
		if (doFill && accepted > 0) {
			fluid = tank.getFluidAmount();
			markDirty();
		}
		return accepted;
	}

	public FluidStack drain(ForgeDirection from, FluidStack resource, boolean doDrain) {
		if (resource == null || resource.getFluid() == null || resource.amount <= 0
				|| tank.getFluid() == null || !tank.getFluid().isFluidEqual(resource)) return null;
		FluidStack drained = tank.drain(resource.amount, doDrain);
		if (doDrain && drained != null) {
			fluid = tank.getFluidAmount();
			markDirty();
		}
		return drained;
	}

	public FluidStack drain(ForgeDirection from, int maxDrain, boolean doDrain) {
		FluidStack drained = tank.drain(maxDrain, doDrain);
		if (doDrain && drained != null) {
			fluid = tank.getFluidAmount();
			markDirty();
		}
		return drained;
	}

	private boolean isSteam(Fluid fluid) {
		return fluid != null && (fluid == NuclearCraft.steam || fluid == FluidRegistry.getFluid("steam"));
	}

	public boolean canFill(ForgeDirection from, Fluid fluid) {
		return isSteam(fluid);
	}

	public boolean canDrain(ForgeDirection from, Fluid fluid) {
		return false;
	}

	public FluidTankInfo[] getTankInfo(ForgeDirection from) {
		return new FluidTankInfo[] {this.tank.getInfo()};
	}
	
	public void readFromNBT(NBTTagCompound nbt) {
		super.readFromNBT(nbt);
		this.tank.readFromNBT(nbt.getCompoundTag("tank"));
		fluid = tank.getFluidAmount();
	}

	public void writeToNBT(NBTTagCompound nbt) {
		super.writeToNBT(nbt);
		NBTTagCompound fluidTag = new NBTTagCompound();
		this.tank.writeToNBT(fluidTag);
		nbt.setTag("tank", fluidTag);
	}
	
	public void writeFluid(NBTTagCompound nbt) {
		NBTTagCompound fluidTag = new NBTTagCompound();
		this.tank.writeToNBT(fluidTag);
		nbt.setTag("tank", fluidTag);
	}

	public Packet getDescriptionPacket() {
		NBTTagCompound nbtTag = new NBTTagCompound();
		nbtTag.setInteger("fluid", this.tank.getFluidAmount());
		this.fluid = nbtTag.getInteger("fluid");
		writeFluid(nbtTag);
		this.writeToNBT(nbtTag);
		return new S35PacketUpdateTileEntity(this.xCoord, this.yCoord, this.zCoord, 0, nbtTag);
	}
	
	public void readFluid(NBTTagCompound nbt) {
		if (nbt.hasKey("tank")) this.tank.readFromNBT(nbt.getCompoundTag("tank"));
		fluid = tank.getFluidAmount();
	}

	public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity packet) {
		super.onDataPacket(net, packet);
		readFluid(packet.func_148857_g());
		this.readFromNBT(packet.func_148857_g());
	}
}