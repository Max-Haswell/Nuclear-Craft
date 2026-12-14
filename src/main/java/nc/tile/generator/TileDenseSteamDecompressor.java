package nc.tile.generator;

import nc.util.NCDirty;
import nc.NuclearCraft;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidHandler;

public class TileDenseSteamDecompressor extends TileEntity implements IFluidHandler {
	public int fluid;
	public FluidTank tank;
	public int fluid2;
	public FluidTank tank2;

	public TileDenseSteamDecompressor() {
		super();
		tank = new FluidTank(NuclearCraft.steamDecompressRate);
		tank2 = new FluidTank(NuclearCraft.steamDecompressRate*1000);
	}
	
	/** Значения предыдущего тика — чтобы не помечать блок изменённым зря. */
	protected long[] dirtyState;
	
	public void updateEntity() {
		super.updateEntity();
		if (worldObj != null && !worldObj.isRemote) {
			steam();
			addSteam();
		}

		fluid = tank == null ? 0 : tank.getFluidAmount();
		fluid2 = tank2 == null ? 0 : tank2.getFluidAmount();
		dirtyState = NCDirty.update(this, dirtyState, fluid, fluidId(tank), fluid2, fluidId(tank2));
	}

	private long fluidId(FluidTank source) {
		FluidStack stored = source == null ? null : source.getFluid();
		return stored == null || stored.getFluid() == null ? -1L : stored.getFluid().getID();
	}

	public void addSteam() {
		if (worldObj == null) return;
		for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
			TileEntity tile = worldObj.getTileEntity(xCoord + side.offsetX, yCoord + side.offsetY, zCoord + side.offsetZ);
			if (tile instanceof TileSteamDecompressor) {
				tank2.drain(((TileSteamDecompressor)tile).fill(side.getOpposite(), tank2.drain(tank2.getCapacity(), false), true), true);
			}
		}
	}

	public void steam() {
		if (tank == null || tank.getFluidAmount() == 0 || tank.getFluid() == null) return;
		Fluid storedFluid = tank.getFluid().getFluid();
		Fluid superdenseSteam = FluidRegistry.getFluid("superdenseSteam");
		if (storedFluid != NuclearCraft.superdenseSteam && storedFluid != superdenseSteam) {
			tank.drain(NuclearCraft.steamDecompressRate, true);
		} else {
			for (int i = 0; i < NuclearCraft.steamDecompressRate; i++) {
				if (tank2.getFluidAmount() <= tank2.getCapacity() - 1000 && tank.getFluidAmount() != 0) {
					tank2.fill(new FluidStack(NuclearCraft.denseSteam, 1000), true);
					tank.drain(1, true);
				} else break;
			}
		}
	}

	public int fill(ForgeDirection from, FluidStack resource, boolean doFill) {
		if (resource == null || resource.getFluid() == null || !canFill(from, resource.getFluid())) return 0;
		int accepted = tank.fill(resource, doFill);
		if (doFill && accepted > 0) updateFluidState();
		return accepted;
	}

	public FluidStack drain(ForgeDirection from, FluidStack resource, boolean doDrain) {
		if (resource == null || resource.getFluid() == null || resource.amount <= 0
				|| tank2.getFluid() == null || !tank2.getFluid().isFluidEqual(resource)) return null;
		FluidStack drained = tank2.drain(resource.amount, doDrain);
		if (doDrain && drained != null) updateFluidState();
		return drained;
	}

	public FluidStack drain(ForgeDirection from, int maxDrain, boolean doDrain) {
		FluidStack drained = tank2.drain(maxDrain, doDrain);
		if (doDrain && drained != null) updateFluidState();
		return drained;
	}

	public boolean canFill(ForgeDirection from, Fluid fluid) {
		return fluid != null && (fluid == NuclearCraft.superdenseSteam || fluid == FluidRegistry.getFluid("superdenseSteam"));
	}

	public boolean canDrain(ForgeDirection from, Fluid fluid) {
		return false;
	}

	public FluidTankInfo[] getTankInfo(ForgeDirection from) {
		return new FluidTankInfo[] {this.tank.getInfo(), this.tank2.getInfo()};
	}

	private void updateFluidState() {
		fluid = tank.getFluidAmount();
		fluid2 = tank2.getFluidAmount();
		markDirty();
		if (worldObj != null && !worldObj.isRemote) worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
	}
	
	public void readFromNBT(NBTTagCompound nbt) {
		super.readFromNBT(nbt);
		readFluid(nbt);
	}

	public void writeToNBT(NBTTagCompound nbt) {
		super.writeToNBT(nbt);
		writeFluid(nbt);
	}

	private void writeFluidTanks(NBTTagCompound nbt) {
		// Serialize each tank into its own tag; reusing one compound aliases both NBT keys.
		NBTTagCompound inputTag = new NBTTagCompound();
		tank.writeToNBT(inputTag);
		nbt.setTag("tank", inputTag);

		NBTTagCompound outputTag = new NBTTagCompound();
		tank2.writeToNBT(outputTag);
		nbt.setTag("tank2", outputTag);
	}

	public void writeFluid(NBTTagCompound nbt) {
		writeFluidTanks(nbt);
	}

	public Packet getDescriptionPacket() {
		NBTTagCompound nbtTag = new NBTTagCompound();
		fluid = tank.getFluidAmount();
		fluid2 = tank2.getFluidAmount();
		nbtTag.setInteger("fluid", fluid);
		nbtTag.setInteger("fluid2", fluid2);
		writeFluid(nbtTag);
		writeToNBT(nbtTag);
		return new S35PacketUpdateTileEntity(xCoord, yCoord, zCoord, 0, nbtTag);
	}

	public void readFluid(NBTTagCompound nbt) {
		if (nbt.hasKey("tank")) tank.readFromNBT(nbt.getCompoundTag("tank"));
		if (nbt.hasKey("tank2")) tank2.readFromNBT(nbt.getCompoundTag("tank2"));
		fluid = tank.getFluidAmount();
		fluid2 = tank2.getFluidAmount();
	}

	public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity packet) {
		super.onDataPacket(net, packet);
		readFluid(packet.func_148857_g());
		readFromNBT(packet.func_148857_g());
	}
}
