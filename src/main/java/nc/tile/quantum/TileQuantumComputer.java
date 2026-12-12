package nc.tile.quantum;

import java.util.Arrays;
import java.util.Random;

import nc.quantum.Consts;
import nc.quantum.Gate;
import nc.quantum.State;
import nc.quantum.operator.Operator;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;

/**
 * A compact 1.7.10 quantum circuit controller. The qubit amplitudes live on
 * the server; the GUI submits validated gate operations and receives a tile
 * description update after each operation.
 */
public class TileQuantumComputer extends TileEntity {

	public static final int MAX_QUBITS = 8;

	public static final int OP_X = 0;
	public static final int OP_Y = 1;
	public static final int OP_Z = 2;
	public static final int OP_H = 3;
	public static final int OP_S = 4;
	public static final int OP_T = 5;
	public static final int OP_CNOT = 6;
	public static final int OP_SWAP = 7;
	public static final int OP_MEASURE = 8;
	public static final int OP_RESET = 9;
	public static final int OP_ADD_QUBIT = 10;
	public static final int OP_REMOVE_QUBIT = 11;
	public static final int OP_CY = 12;
	public static final int OP_CZ = 13;
	public static final int OP_CH = 14;
	public static final int OP_CS = 15;
	public static final int OP_CSDG = 16;
	public static final int OP_CT = 17;
	public static final int OP_CTDG = 18;
	public static final int OP_CSWAP = 19;
	public static final int OP_PHASE = 20;
	public static final int OP_RX = 21;
	public static final int OP_RY = 22;
	public static final int OP_RZ = 23;
	public static final int OP_SDG = 24;
	public static final int OP_TDG = 25;

	private State state = new State(1);
	private int lastMeasuredQubit = -1;
	private int lastMeasurement = -1;

	public int getQubitCount() {
		return state.size;
	}

	public double[] getProbabilities() {
		return state.probs();
	}

	/** Whether the pure state can safely lose its highest-index |0> qubit. */
	public boolean canRemoveQubit() {
		return state.size > 1 && state.prob(new int[] {state.size - 1}, 1) <= 1E-12D;
	}

	public double probability(int[] targets, int pattern) {
		return state.prob(targets, pattern);
	}

	public double[] getStateVector() {
		return Arrays.copyOf(state.vector, state.vector.length);
	}

	public int getLastMeasuredQubit() {
		return lastMeasuredQubit;
	}

	public int getLastMeasurement() {
		return lastMeasurement;
	}

	/** Applies a single gate, measurement, reset or qubit-count operation on the logical server. */
	public boolean applyOperation(int operation, int target, int control) {
		if (worldObj == null || worldObj.isRemote) return false;
		if (operation == OP_ADD_QUBIT) {
			if (state.size >= MAX_QUBITS) return false;
			state = state.withAddedZeroQubit();
			clearMeasurement();
			return updateAfterOperation();
		}
		if (operation == OP_REMOVE_QUBIT) {
			if (!canRemoveQubit()) return false;
			state = state.withoutLastZeroQubit();
			clearMeasurement();
			return updateAfterOperation();
		}
		if (operation == OP_RESET) {
			state = new State(state.size);
			clearMeasurement();
			return updateAfterOperation();
		}
		if (target < 0 || target >= state.size) return false;

		try {
			switch (operation) {
				case OP_X: state.update(new Gate(new int[] {target}, Consts.X)); break;
				case OP_Y: state.update(new Gate(new int[] {target}, Consts.Y)); break;
				case OP_Z: state.update(new Gate(new int[] {target}, Consts.Z)); break;
				case OP_H: state.update(new Gate(new int[] {target}, Consts.H)); break;
				case OP_S: state.update(new Gate(new int[] {target}, Consts.S)); break;
				case OP_T: state.update(new Gate(new int[] {target}, Consts.T)); break;
				case OP_SDG: state.update(new Gate(new int[] {target}, Consts.Sdg)); break;
				case OP_TDG: state.update(new Gate(new int[] {target}, Consts.Tdg)); break;
				case OP_CNOT: if (!applyControlledGate(target, control, Consts.X)) return false; break;
				case OP_CY: if (!applyControlledGate(target, control, Consts.Y)) return false; break;
				case OP_CZ: if (!applyControlledGate(target, control, Consts.Z)) return false; break;
				case OP_CH: if (!applyControlledGate(target, control, Consts.H)) return false; break;
				case OP_CS: if (!applyControlledGate(target, control, Consts.S)) return false; break;
				case OP_CSDG: if (!applyControlledGate(target, control, Consts.Sdg)) return false; break;
				case OP_CT: if (!applyControlledGate(target, control, Consts.T)) return false; break;
				case OP_CTDG: if (!applyControlledGate(target, control, Consts.Tdg)) return false; break;
				case OP_SWAP:
					if (state.size < 2 || control < 0 || control >= state.size || control == target) return false;
					state.update(new Gate(new int[0], new int[] {target, control}, Consts.SWAP));
					break;
				case OP_CSWAP:
					if (state.size < 3 || control < 0 || control >= state.size || control == target) return false;
					int secondTarget = (control + 1) % state.size;
					if (secondTarget == target) return false;
					state.update(new Gate(new int[] {control}, new int[] {target, secondTarget}, Consts.SWAP));
					break;
				case OP_PHASE:
					if (control < -360 || control > 360) return false;
					state.update(Operator.phase(Math.toRadians(control)), target);
					break;
				case OP_RX:
					if (control < -360 || control > 360) return false;
					state.update(Operator.rotateX(Math.toRadians(control)), target);
					break;
				case OP_RY:
					if (control < -360 || control > 360) return false;
					state.update(Operator.rotateY(Math.toRadians(control)), target);
					break;
				case OP_RZ:
					if (control < -360 || control > 360) return false;
					state.update(Operator.rotateZ(Math.toRadians(control)), target);
					break;
				case OP_MEASURE:
					Random random = worldObj.rand;
					boolean[] result = state.measure(new int[] {target}, random);
					lastMeasuredQubit = target;
					lastMeasurement = result.length > 0 && result[0] ? 1 : 0;
					break;
				default: return false;
			}
		} catch (IllegalArgumentException exception) {
			return false;
		}
		return updateAfterOperation();
	}

	private boolean applyControlledGate(int target, int control, Operator operator) {
		if (state.size < 2 || control < 0 || control >= state.size || control == target) return false;
		state.update(new Gate(new int[] {control}, new int[] {target}, operator));
		return true;
	}

	private void clearMeasurement() {
		lastMeasuredQubit = -1;
		lastMeasurement = -1;
	}

	private boolean updateAfterOperation() {
		markDirty();
		if (worldObj != null) worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
		return true;
	}

	@Override
	public void readFromNBT(NBTTagCompound nbt) {
		super.readFromNBT(nbt);
		int size = nbt.getInteger("QuantumQubits");
		if (size < 1 || size > MAX_QUBITS) size = 1;
		State loaded = new State(size);
		boolean hasVector = nbt.hasKey("QuantumAmplitude0");
		if (hasVector) {
			for (int i = 0; i < loaded.vector.length; i++) {
				String key = "QuantumAmplitude" + i;
				if (!nbt.hasKey(key)) {
					hasVector = false;
					break;
				}
				loaded.vector[i] = nbt.getDouble(key);
			}
		}
		double norm = loaded.absSq();
		if (!hasVector || !(norm > 0D) || Double.isInfinite(norm) || Double.isNaN(norm)) {
			loaded = new State(size);
		} else {
			loaded.normalize();
		}
		state = loaded;
		lastMeasuredQubit = nbt.hasKey("QuantumLastMeasuredQubit") ? nbt.getInteger("QuantumLastMeasuredQubit") : -1;
		lastMeasurement = nbt.hasKey("QuantumLastMeasurement") ? nbt.getInteger("QuantumLastMeasurement") : -1;
		if (lastMeasuredQubit < 0 || lastMeasuredQubit >= size || (lastMeasurement != 0 && lastMeasurement != 1)) clearMeasurement();
	}

	@Override
	public void writeToNBT(NBTTagCompound nbt) {
		super.writeToNBT(nbt);
		nbt.setInteger("QuantumQubits", state.size);
		for (int i = 0; i < state.vector.length; i++) nbt.setDouble("QuantumAmplitude" + i, state.vector[i]);
		nbt.setInteger("QuantumLastMeasuredQubit", lastMeasuredQubit);
		nbt.setInteger("QuantumLastMeasurement", lastMeasurement);
	}

	@Override
	public Packet getDescriptionPacket() {
		NBTTagCompound tag = new NBTTagCompound();
		writeToNBT(tag);
		return new S35PacketUpdateTileEntity(xCoord, yCoord, zCoord, 0, tag);
	}

	@Override
	public void onDataPacket(NetworkManager network, S35PacketUpdateTileEntity packet) {
		readFromNBT(packet.func_148857_g());
	}
}
