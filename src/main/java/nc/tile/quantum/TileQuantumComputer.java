package nc.tile.quantum;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.zip.CRC32;

import nc.quantum.Consts;
import nc.quantum.Gate;
import nc.quantum.QuantumCircuitCode;
import nc.quantum.State;
import nc.quantum.operator.Operator;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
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

	private static final int MAX_CIRCUIT_OPERATIONS = 512;
	private static final int CIRCUIT_NBT_VERSION = 1;

	private State state = new State(1);
	private final List<QuantumCircuitCode.Operation> circuit = new ArrayList<QuantumCircuitCode.Operation>();
	private int maxQubitsUsed = 1;
	private boolean circuitHistoryTruncated;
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

	public boolean canExportCircuit() {
		return !circuitHistoryTruncated;
	}

	public String getQasmCode() {
		return canExportCircuit() ? QuantumCircuitCode.toQasm(maxQubitsUsed, circuit) : null;
	}

	public String getQiskitCode() {
		return canExportCircuit() ? QuantumCircuitCode.toQiskit(maxQubitsUsed, circuit) : null;
	}

	/** Applies a single gate, measurement, reset or qubit-count operation on the logical server. */
	public boolean applyOperation(int operation, int target, int control) {
		if (worldObj == null || worldObj.isRemote) return false;
		if (operation == OP_ADD_QUBIT) {
			if (state.size >= MAX_QUBITS) return false;
			state = state.withAddedZeroQubit();
			maxQubitsUsed = Math.max(maxQubitsUsed, state.size);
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
			maxQubitsUsed = state.size;
			circuit.clear();
			circuitHistoryTruncated = false;
			clearMeasurement();
			return updateAfterOperation();
		}
		if (target < 0 || target >= state.size) return false;

		int secondTarget = -1;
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
					secondTarget = (control + 1) % state.size;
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
		recordOperation(operation, target, control, secondTarget);
		return updateAfterOperation();
	}

	private boolean applyControlledGate(int target, int control, Operator operator) {
		if (state.size < 2 || control < 0 || control >= state.size || control == target) return false;
		state.update(new Gate(new int[] {control}, new int[] {target}, operator));
		return true;
	}

	private void recordOperation(int operation, int target, int control, int otherTarget) {
		if (circuitHistoryTruncated) return;
		if (circuit.size() >= MAX_CIRCUIT_OPERATIONS) {
			circuitHistoryTruncated = true;
			return;
		}
		QuantumCircuitCode.Operation instruction = circuitOperation(operation, target, control, otherTarget);
		if (instruction == null) {
			circuitHistoryTruncated = true;
			return;
		}
		circuit.add(instruction);
	}

	private QuantumCircuitCode.Operation circuitOperation(int operation, int target, int control, int otherTarget) {
		QuantumCircuitCode.Gate gate;
		int qControl = -1, qOtherTarget = -1, angle = 0;
		switch (operation) {
			case OP_X: gate = QuantumCircuitCode.Gate.X; break;
			case OP_Y: gate = QuantumCircuitCode.Gate.Y; break;
			case OP_Z: gate = QuantumCircuitCode.Gate.Z; break;
			case OP_H: gate = QuantumCircuitCode.Gate.H; break;
			case OP_S: gate = QuantumCircuitCode.Gate.S; break;
			case OP_SDG: gate = QuantumCircuitCode.Gate.SDG; break;
			case OP_T: gate = QuantumCircuitCode.Gate.T; break;
			case OP_TDG: gate = QuantumCircuitCode.Gate.TDG; break;
			case OP_CNOT: gate = QuantumCircuitCode.Gate.CX; qControl = control; break;
			case OP_CY: gate = QuantumCircuitCode.Gate.CY; qControl = control; break;
			case OP_CZ: gate = QuantumCircuitCode.Gate.CZ; qControl = control; break;
			case OP_CH: gate = QuantumCircuitCode.Gate.CH; qControl = control; break;
			case OP_CS: gate = QuantumCircuitCode.Gate.CS; qControl = control; break;
			case OP_CSDG: gate = QuantumCircuitCode.Gate.CSDG; qControl = control; break;
			case OP_CT: gate = QuantumCircuitCode.Gate.CT; qControl = control; break;
			case OP_CTDG: gate = QuantumCircuitCode.Gate.CTDG; qControl = control; break;
			case OP_SWAP: gate = QuantumCircuitCode.Gate.SWAP; qControl = control; break;
			case OP_CSWAP: gate = QuantumCircuitCode.Gate.CSWAP; qControl = control; qOtherTarget = otherTarget; break;
			case OP_PHASE: gate = QuantumCircuitCode.Gate.PHASE; angle = control; break;
			case OP_RX: gate = QuantumCircuitCode.Gate.RX; angle = control; break;
			case OP_RY: gate = QuantumCircuitCode.Gate.RY; angle = control; break;
			case OP_RZ: gate = QuantumCircuitCode.Gate.RZ; angle = control; break;
			case OP_MEASURE: gate = QuantumCircuitCode.Gate.MEASURE; break;
			case OP_RESET: gate = QuantumCircuitCode.Gate.RESET; break;
			default: return null;
		}
		return new QuantumCircuitCode.Operation(gate, target, qControl, qOtherTarget, angle);
	}

	private boolean validCircuitOperation(QuantumCircuitCode.Operation operation) {
		try {
			QuantumCircuitCode.toQasm(maxQubitsUsed, java.util.Collections.singletonList(operation));
			return true;
		} catch (IllegalArgumentException exception) {
			return false;
		}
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
		circuit.clear();
		circuitHistoryTruncated = false;
		if (nbt.hasKey("QuantumHistoryTruncated", 1)) {
			circuitHistoryTruncated = nbt.getBoolean("QuantumHistoryTruncated");
		} else if (nbt.hasKey("QuantumHistoryTruncated")) {
			circuitHistoryTruncated = true;
		}
		boolean hasCircuitQubitCount = nbt.hasKey("QuantumCircuitQubits", 3);
		int storedQubitCount = hasCircuitQubitCount ? nbt.getInteger("QuantumCircuitQubits") : size;
		if (nbt.hasKey("QuantumCircuitQubits") && !hasCircuitQubitCount) circuitHistoryTruncated = true;
		if (storedQubitCount < size || storedQubitCount > MAX_QUBITS) {
			storedQubitCount = size;
			circuitHistoryTruncated = true;
		}
		maxQubitsUsed = Math.max(1, storedQubitCount);

		boolean hasCircuitTag = nbt.hasKey("QuantumCircuit");
		boolean hasCircuitMetadata = nbt.hasKey("QuantumCircuitVersion") || nbt.hasKey("QuantumCircuitCount")
				|| nbt.hasKey("QuantumCircuitChecksum") || nbt.hasKey("QuantumCircuitQubits")
				|| nbt.hasKey("QuantumHistoryTruncated");
		if (!hasCircuitTag) {
			if (hasCircuitMetadata || nbt.hasKey("QuantumAmplitude0")) circuitHistoryTruncated = true;
		} else if (!nbt.hasKey("QuantumCircuit", 9)) {
			circuitHistoryTruncated = true;
		} else {
			NBTTagList rawList = (NBTTagList) nbt.getTag("QuantumCircuit");
			NBTTagList list = nbt.getTagList("QuantumCircuit", 10);
			int storedOperationCount = nbt.getInteger("QuantumCircuitCount");
			boolean hasIntegrityMetadata = nbt.hasKey("QuantumCircuitVersion", 3)
					&& nbt.hasKey("QuantumCircuitCount", 3) && nbt.hasKey("QuantumCircuitChecksum", 4)
					&& nbt.hasKey("QuantumHistoryTruncated", 1) && hasCircuitQubitCount;
			if (!hasIntegrityMetadata || nbt.getInteger("QuantumCircuitVersion") != CIRCUIT_NBT_VERSION
					|| storedOperationCount != rawList.tagCount() || list.tagCount() != rawList.tagCount()) {
				circuitHistoryTruncated = true;
			}
			if (rawList.tagCount() > MAX_CIRCUIT_OPERATIONS) circuitHistoryTruncated = true;
			for (int i = 0; i < Math.min(list.tagCount(), MAX_CIRCUIT_OPERATIONS); i++) {
				NBTTagCompound operationTag = list.getCompoundTagAt(i);
				QuantumCircuitCode.Operation instruction = readCircuitOperation(operationTag);
				if (instruction == null || !validCircuitOperation(instruction)) {
					circuitHistoryTruncated = true;
				} else {
					circuit.add(instruction);
				}
			}
			if (hasIntegrityMetadata && (storedOperationCount != circuit.size()
					|| nbt.getLong("QuantumCircuitChecksum") != circuitChecksum())) {
				circuitHistoryTruncated = true;
			}
		}
		lastMeasuredQubit = nbt.hasKey("QuantumLastMeasuredQubit") ? nbt.getInteger("QuantumLastMeasuredQubit") : -1;
		lastMeasurement = nbt.hasKey("QuantumLastMeasurement") ? nbt.getInteger("QuantumLastMeasurement") : -1;
		if (lastMeasuredQubit < 0 || lastMeasuredQubit >= size || (lastMeasurement != 0 && lastMeasurement != 1)) clearMeasurement();
	}

	private QuantumCircuitCode.Operation readCircuitOperation(NBTTagCompound tag) {
		if (!tag.hasKey("gate", 8) || !tag.hasKey("target", 3) || !tag.hasKey("control", 3)
				|| !tag.hasKey("otherTarget", 3) || !tag.hasKey("angle", 3)) return null;
		try {
			QuantumCircuitCode.Gate gate = QuantumCircuitCode.Gate.valueOf(tag.getString("gate"));
			return new QuantumCircuitCode.Operation(gate, tag.getInteger("target"), tag.getInteger("control"),
				tag.getInteger("otherTarget"), tag.getInteger("angle"));
		} catch (IllegalArgumentException exception) {
			return null;
		}
	}

	private long circuitChecksum() {
		CRC32 checksum = new CRC32();
		updateChecksum(checksum, maxQubitsUsed);
		updateChecksum(checksum, circuitHistoryTruncated ? 1 : 0);
		updateChecksum(checksum, circuit.size());
		for (QuantumCircuitCode.Operation operation : circuit) {
			String gateName = operation.gate.name();
			for (int i = 0; i < gateName.length(); i++) checksum.update(gateName.charAt(i));
			checksum.update(0);
			updateChecksum(checksum, operation.target);
			updateChecksum(checksum, operation.control);
			updateChecksum(checksum, operation.otherTarget);
			updateChecksum(checksum, operation.angleDegrees);
		}
		return checksum.getValue();
	}

	private void updateChecksum(CRC32 checksum, int value) {
		checksum.update(value >>> 24);
		checksum.update(value >>> 16);
		checksum.update(value >>> 8);
		checksum.update(value);
	}

	@Override
	public void writeToNBT(NBTTagCompound nbt) {
		super.writeToNBT(nbt);
		nbt.setInteger("QuantumQubits", state.size);
		for (int i = 0; i < state.vector.length; i++) nbt.setDouble("QuantumAmplitude" + i, state.vector[i]);
		NBTTagList circuitTag = new NBTTagList();
		for (QuantumCircuitCode.Operation operation : circuit) {
			NBTTagCompound operationTag = new NBTTagCompound();
			operationTag.setString("gate", operation.gate.name());
			operationTag.setInteger("target", operation.target);
			operationTag.setInteger("control", operation.control);
			operationTag.setInteger("otherTarget", operation.otherTarget);
			operationTag.setInteger("angle", operation.angleDegrees);
			circuitTag.appendTag(operationTag);
		}
		nbt.setTag("QuantumCircuit", circuitTag);
		nbt.setInteger("QuantumCircuitQubits", maxQubitsUsed);
		nbt.setBoolean("QuantumHistoryTruncated", circuitHistoryTruncated);
		nbt.setInteger("QuantumCircuitVersion", CIRCUIT_NBT_VERSION);
		nbt.setInteger("QuantumCircuitCount", circuit.size());
		nbt.setLong("QuantumCircuitChecksum", circuitChecksum());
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
