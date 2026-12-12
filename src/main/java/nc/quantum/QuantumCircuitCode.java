package nc.quantum;

import java.util.List;
import java.util.Locale;

/** Generates portable OpenQASM 2.0 and Qiskit source for a recorded circuit. */
public final class QuantumCircuitCode {

	private QuantumCircuitCode() {}

	public enum Gate {
		X, Y, Z, H, S, SDG, T, TDG,
		CX, CY, CZ, CH, CS, CSDG, CT, CTDG,
		SWAP, CSWAP, PHASE, RX, RY, RZ, MEASURE, RESET
	}

	/** Immutable circuit instruction; control is also the second target for SWAP. */
	public static final class Operation {
		public final Gate gate;
		public final int target;
		public final int control;
		public final int otherTarget;
		public final int angleDegrees;

		public Operation(Gate gate, int target, int control, int otherTarget, int angleDegrees) {
			if (gate == null) throw new IllegalArgumentException("Gate cannot be null");
			this.gate = gate;
			this.target = target;
			this.control = control;
			this.otherTarget = otherTarget;
			this.angleDegrees = angleDegrees;
		}
	}

	public static String toQasm(int qubitCount, List<Operation> operations) {
		validate(qubitCount, operations);
		StringBuilder code = new StringBuilder();
		code.append("OPENQASM 2.0;\ninclude \"qelib1.inc\";\n\n")
			.append("qreg q[").append(qubitCount).append("];\n")
			.append("creg c[").append(qubitCount).append("];\n");
		for (Operation operation : operations) appendQasm(code, operation, qubitCount);
		return code.toString();
	}

	public static String toQiskit(int qubitCount, List<Operation> operations) {
		validate(qubitCount, operations);
		StringBuilder code = new StringBuilder();
		code.append("from qiskit import QuantumCircuit, QuantumRegister, ClassicalRegister\n\n")
			.append("q = QuantumRegister(").append(qubitCount).append(", 'q')\n")
			.append("c = ClassicalRegister(").append(qubitCount).append(", 'c')\n")
			.append("qc = QuantumCircuit(q, c)\n");
		for (Operation operation : operations) appendQiskit(code, operation, qubitCount);
		code.append("\nqc.draw(output='text')\n");
		return code.toString();
	}

	private static void validate(int qubitCount, List<Operation> operations) {
		if (qubitCount < 1 || qubitCount > State.MAX_QUBITS || operations == null) {
			throw new IllegalArgumentException("Invalid circuit dimensions");
		}
		for (Operation operation : operations) {
			if (operation == null) throw new IllegalArgumentException("Circuit contains a null operation");
			switch (operation.gate) {
				case RESET:
					break;
				case CX: case CY: case CZ: case CH: case CS: case CSDG: case CT: case CTDG: case SWAP:
					checkQubit(operation.target, qubitCount);
					checkQubit(operation.control, qubitCount);
					if (operation.target == operation.control) throw new IllegalArgumentException("Control and target must differ");
					break;
				case CSWAP:
					checkQubit(operation.target, qubitCount);
					checkQubit(operation.control, qubitCount);
					checkQubit(operation.otherTarget, qubitCount);
					if (operation.target == operation.control || operation.target == operation.otherTarget
							|| operation.control == operation.otherTarget) throw new IllegalArgumentException("Controlled swap qubits must differ");
					break;
				case PHASE: case RX: case RY: case RZ:
					checkQubit(operation.target, qubitCount);
					if (operation.angleDegrees < -360 || operation.angleDegrees > 360) throw new IllegalArgumentException("Invalid rotation angle");
					break;
				default:
					checkQubit(operation.target, qubitCount);
			}
		}
	}

	private static void checkQubit(int qubit, int qubitCount) {
		if (qubit < 0 || qubit >= qubitCount) throw new IllegalArgumentException("Qubit index outside circuit");
	}

	private static void appendQasm(StringBuilder code, Operation operation, int qubitCount) {
		String target = "q[" + operation.target + "]";
		String control = "q[" + operation.control + "]";
		switch (operation.gate) {
			case X: code.append("x ").append(target).append(";\n"); break;
			case Y: code.append("y ").append(target).append(";\n"); break;
			case Z: code.append("z ").append(target).append(";\n"); break;
			case H: code.append("h ").append(target).append(";\n"); break;
			case S: code.append("s ").append(target).append(";\n"); break;
			case SDG: code.append("sdg ").append(target).append(";\n"); break;
			case T: code.append("t ").append(target).append(";\n"); break;
			case TDG: code.append("tdg ").append(target).append(";\n"); break;
			case CX: code.append("cx ").append(control).append(", ").append(target).append(";\n"); break;
			case CY: code.append("cy ").append(control).append(", ").append(target).append(";\n"); break;
			case CZ: code.append("cz ").append(control).append(", ").append(target).append(";\n"); break;
			case CH: code.append("ch ").append(control).append(", ").append(target).append(";\n"); break;
			case CS: code.append("cu1(").append(formatRadians(Math.PI / 2D)).append(") ").append(control).append(", ").append(target).append(";\n"); break;
			case CSDG: code.append("cu1(").append(formatRadians(-Math.PI / 2D)).append(") ").append(control).append(", ").append(target).append(";\n"); break;
			case CT: code.append("cu1(").append(formatRadians(Math.PI / 4D)).append(") ").append(control).append(", ").append(target).append(";\n"); break;
			case CTDG: code.append("cu1(").append(formatRadians(-Math.PI / 4D)).append(") ").append(control).append(", ").append(target).append(";\n"); break;
			case SWAP: code.append("swap ").append(target).append(", ").append(control).append(";\n"); break;
			case CSWAP: code.append("cswap ").append(control).append(", ").append(target).append(", q[").append(operation.otherTarget).append("];\n"); break;
			case PHASE: code.append("u1(").append(formatRadians(Math.toRadians(operation.angleDegrees))).append(") ").append(target).append(";\n"); break;
			case RX: code.append("rx(").append(formatRadians(Math.toRadians(operation.angleDegrees))).append(") ").append(target).append(";\n"); break;
			case RY: code.append("ry(").append(formatRadians(Math.toRadians(operation.angleDegrees))).append(") ").append(target).append(";\n"); break;
			case RZ: code.append("rz(").append(formatRadians(Math.toRadians(operation.angleDegrees))).append(") ").append(target).append(";\n"); break;
			case MEASURE: code.append("measure ").append(target).append(" -> c[").append(operation.target).append("];\n"); break;
			case RESET:
				for (int qubit = 0; qubit < qubitCount; qubit++) code.append("reset q[").append(qubit).append("];\n");
				break;
		}
	}

	private static void appendQiskit(StringBuilder code, Operation operation, int qubitCount) {
		String target = "q[" + operation.target + "]";
		String control = "q[" + operation.control + "]";
		switch (operation.gate) {
			case X: code.append("qc.x(").append(target).append(")\n"); break;
			case Y: code.append("qc.y(").append(target).append(")\n"); break;
			case Z: code.append("qc.z(").append(target).append(")\n"); break;
			case H: code.append("qc.h(").append(target).append(")\n"); break;
			case S: code.append("qc.s(").append(target).append(")\n"); break;
			case SDG: code.append("qc.sdg(").append(target).append(")\n"); break;
			case T: code.append("qc.t(").append(target).append(")\n"); break;
			case TDG: code.append("qc.tdg(").append(target).append(")\n"); break;
			case CX: code.append("qc.cx(").append(control).append(", ").append(target).append(")\n"); break;
			case CY: code.append("qc.cy(").append(control).append(", ").append(target).append(")\n"); break;
			case CZ: code.append("qc.cz(").append(control).append(", ").append(target).append(")\n"); break;
			case CH: code.append("qc.ch(").append(control).append(", ").append(target).append(")\n"); break;
			case CS: code.append("qc.cp(").append(formatRadians(Math.PI / 2D)).append(", ").append(control).append(", ").append(target).append(")\n"); break;
			case CSDG: code.append("qc.cp(").append(formatRadians(-Math.PI / 2D)).append(", ").append(control).append(", ").append(target).append(")\n"); break;
			case CT: code.append("qc.cp(").append(formatRadians(Math.PI / 4D)).append(", ").append(control).append(", ").append(target).append(")\n"); break;
			case CTDG: code.append("qc.cp(").append(formatRadians(-Math.PI / 4D)).append(", ").append(control).append(", ").append(target).append(")\n"); break;
			case SWAP: code.append("qc.swap(").append(target).append(", ").append(control).append(")\n"); break;
			case CSWAP: code.append("qc.cswap(").append(control).append(", ").append(target).append(", q[").append(operation.otherTarget).append("])\n"); break;
			case PHASE: code.append("qc.p(").append(formatRadians(Math.toRadians(operation.angleDegrees))).append(", ").append(target).append(")\n"); break;
			case RX: code.append("qc.rx(").append(formatRadians(Math.toRadians(operation.angleDegrees))).append(", ").append(target).append(")\n"); break;
			case RY: code.append("qc.ry(").append(formatRadians(Math.toRadians(operation.angleDegrees))).append(", ").append(target).append(")\n"); break;
			case RZ: code.append("qc.rz(").append(formatRadians(Math.toRadians(operation.angleDegrees))).append(", ").append(target).append(")\n"); break;
			case MEASURE: code.append("qc.measure(").append(target).append(", c[").append(operation.target).append("])\n"); break;
			case RESET:
				for (int qubit = 0; qubit < qubitCount; qubit++) code.append("qc.reset(q[").append(qubit).append("])\n");
				break;
		}
	}

	private static String formatRadians(double angle) {
		String value = String.format(Locale.US, "%.12f", angle);
		while (value.indexOf('.') >= 0 && value.endsWith("0")) value = value.substring(0, value.length() - 1);
		if (value.endsWith(".")) value = value.substring(0, value.length() - 1);
		return value.equals("-0") ? "0" : value;
	}
}
