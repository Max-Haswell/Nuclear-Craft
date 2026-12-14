package nc.tile.multiblock;

import nc.crafting.multiblock.PebbleFissionFuelData;
import nc.crafting.multiblock.PebbleFissionRecipes;
import nc.item.NCItems;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;

/** One fuel-loading chamber inside a Pebble Fission reactor. */
public class TilePebbleFissionChamber extends TileEntity implements IInventory {

	private static final String INVENTORY_NAME = "container.pebble_fission_chamber";
	private ItemStack fuel;
	/** Transient source level while the controller is actively fissioning this chamber. */
	private double activeRadiation;
	private long activeRadiationTick = -1L;

	/** Returns the Pebble fuel-table index, or -1 when the chamber is empty. */
	public int fuelCode() {
		return fuel == null || fuel.stackSize <= 0 || fuel.getItem() != NCItems.fuel
			? -1 : PebbleFissionFuelData.fuelCodeForItemMeta(fuel.getItemDamage());
	}

	public int fuelAmount() {
		return fuel == null ? 0 : fuel.stackSize;
	}

	/** Server-side source level; a short timeout clears it if the reactor unloads. */
	public double activeRadiationLevel() {
		if (worldObj == null || worldObj.isRemote || activeRadiationTick < 0L) return 0D;
		long age = worldObj.getTotalWorldTime() - activeRadiationTick;
		return age >= 0L && age <= 1L ? activeRadiation : 0D;
	}

	/** Called by the shared reactor simulation for each discovered fuel chamber. */
	public void setActiveRadiationLevel(double radiation) {
		activeRadiation = Double.isNaN(radiation) || radiation <= 0D ? 0D : radiation;
		activeRadiationTick = worldObj == null ? -1L : worldObj.getTotalWorldTime();
	}

	/** Consume one TRISO item and drop its matching depleted product. */
	public boolean consumeFuel(int expectedFuelCode) {
		if (worldObj == null || worldObj.isRemote) return false;
		int currentCode = fuelCode();
		if (currentCode != expectedFuelCode) return currentCode < 0;
		PebbleFissionFuelData.FuelInfo info = PebbleFissionFuelData.fuelInfo(expectedFuelCode);
		if (info == null) return true;

		fuel.stackSize--;
		ItemStack depleted = PebbleFissionRecipes.instance().getOutput(0,
			new ItemStack(NCItems.fuel, 1, info.fuelMeta));
		if (depleted == null) depleted = new ItemStack(NCItems.fuel, 1, info.depletedMeta);
		else depleted = depleted.copy();
		worldObj.spawnEntityInWorld(new EntityItem(worldObj, xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D, depleted));
		if (fuel.stackSize <= 0) fuel = null;
		markDirty();
		worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
		return fuel == null;
	}

	@Override
	public int getSizeInventory() { return 1; }

	@Override
	public ItemStack getStackInSlot(int slot) { return slot == 0 ? fuel : null; }

	@Override
	public ItemStack decrStackSize(int slot, int amount) {
		if (slot != 0 || fuel == null || amount <= 0) return null;
		ItemStack result;
		if (fuel.stackSize <= amount) {
			result = fuel;
			fuel = null;
		} else {
			result = fuel.splitStack(amount);
			if (fuel.stackSize <= 0) fuel = null;
		}
		markDirty();
		return result;
	}

	@Override
	public ItemStack getStackInSlotOnClosing(int slot) {
		if (slot != 0 || fuel == null) return null;
		ItemStack result = fuel;
		fuel = null;
		markDirty();
		return result;
	}

	@Override
	public void setInventorySlotContents(int slot, ItemStack stack) {
		if (slot != 0 || (stack != null && !isItemValidForSlot(slot, stack))) return;
		if (stack != null && stack.stackSize <= 0) stack = null;
		fuel = stack;
		if (fuel != null && fuel.stackSize > getInventoryStackLimit()) fuel.stackSize = getInventoryStackLimit();
		markDirty();
		if (worldObj != null && !worldObj.isRemote) worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
	}

	@Override
	public String getInventoryName() { return INVENTORY_NAME; }

	@Override
	public boolean hasCustomInventoryName() { return false; }

	@Override
	public int getInventoryStackLimit() { return 64; }

	@Override
	public boolean isUseableByPlayer(EntityPlayer player) {
		return worldObj != null && worldObj.getTileEntity(xCoord, yCoord, zCoord) == this
			&& player.getDistanceSq(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D) <= 64D;
	}

	@Override
	public void openInventory() {}

	@Override
	public void closeInventory() {}

	@Override
	public boolean isItemValidForSlot(int slot, ItemStack stack) {
		return slot == 0 && stack != null && stack.getItem() == NCItems.fuel
			&& PebbleFissionFuelData.fuelInfoForFuelMeta(stack.getItemDamage()) != null;
	}

	@Override
	public void readFromNBT(NBTTagCompound nbt) {
		super.readFromNBT(nbt);
		fuel = nbt.hasKey("pebbleFuel") ? ItemStack.loadItemStackFromNBT(nbt.getCompoundTag("pebbleFuel")) : null;
	}

	@Override
	public void writeToNBT(NBTTagCompound nbt) {
		super.writeToNBT(nbt);
		if (fuel != null) {
			NBTTagCompound fuelTag = new NBTTagCompound();
			fuel.writeToNBT(fuelTag);
			nbt.setTag("pebbleFuel", fuelTag);
		} else {
			nbt.removeTag("pebbleFuel");
		}
	}

	@Override
	public Packet getDescriptionPacket() {
		NBTTagCompound nbt = new NBTTagCompound();
		writeToNBT(nbt);
		return new S35PacketUpdateTileEntity(xCoord, yCoord, zCoord, 0, nbt);
	}

	@Override
	public void onDataPacket(NetworkManager network, S35PacketUpdateTileEntity packet) {
		super.onDataPacket(network, packet);
		readFromNBT(packet.func_148857_g());
	}
}
