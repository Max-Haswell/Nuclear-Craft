package nc.packet;

import io.netty.buffer.ByteBuf;
import nc.NuclearCraft;
import nc.container.quantum.ContainerQuantumComputer;
import nc.tile.quantum.TileQuantumComputer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;

/** Client request to apply one allowed operation to a nearby quantum computer. */
public class PacketQuantumComputer implements IMessage {

	private int x;
	private int y;
	private int z;
	private int operation;
	private int target;
	private int control;

	public PacketQuantumComputer() {}

	public PacketQuantumComputer(int x, int y, int z, int operation, int target, int control) {
		this.x = x;
		this.y = y;
		this.z = z;
		this.operation = operation;
		this.target = target;
		this.control = control;
	}

	@Override
	public void toBytes(ByteBuf buffer) {
		buffer.writeInt(x);
		buffer.writeInt(y);
		buffer.writeInt(z);
		buffer.writeInt(operation);
		buffer.writeInt(target);
		buffer.writeInt(control);
	}

	@Override
	public void fromBytes(ByteBuf buffer) {
		x = buffer.readInt();
		y = buffer.readInt();
		z = buffer.readInt();
		operation = buffer.readInt();
		target = buffer.readInt();
		control = buffer.readInt();
	}

	public static class Handler implements IMessageHandler<PacketQuantumComputer, IMessage> {
		@Override
		public IMessage onMessage(PacketQuantumComputer message, MessageContext context) {
			EntityPlayer player = NuclearCraft.NCProxy.getPlayerEntity(context);
			if (player == null || player.worldObj == null || player.worldObj.isRemote) return null;
			if (!player.worldObj.blockExists(message.x, message.y, message.z)
					|| player.getDistanceSq(message.x + 0.5D, message.y + 0.5D, message.z + 0.5D) > 64D
					|| !(player.openContainer instanceof ContainerQuantumComputer)) return null;
			TileEntity tile = player.worldObj.getTileEntity(message.x, message.y, message.z);
			if (tile instanceof TileQuantumComputer
					&& ((ContainerQuantumComputer) player.openContainer).isFor((TileQuantumComputer) tile)) {
				((TileQuantumComputer) tile).applyOperation(message.operation, message.target, message.control);
			}
			return null;
		}
	}
}
