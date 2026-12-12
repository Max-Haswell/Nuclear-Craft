package nc.container.quantum;

import nc.tile.quantum.TileQuantumComputer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;

/** Inventory-free container backing the quantum computer circuit interface. */
public class ContainerQuantumComputer extends Container {

	private final TileQuantumComputer tile;

	public ContainerQuantumComputer(TileQuantumComputer tile) {
		this.tile = tile;
	}

	public boolean isFor(TileQuantumComputer entity) {
		return tile == entity;
	}

	@Override
	public boolean canInteractWith(EntityPlayer player) {
		return tile != null && tile.getWorldObj() != null
				&& tile.getWorldObj().getTileEntity(tile.xCoord, tile.yCoord, tile.zCoord) == tile
				&& player.getDistanceSq(tile.xCoord + 0.5D, tile.yCoord + 0.5D, tile.zCoord + 0.5D) <= 64D;
	}
}
