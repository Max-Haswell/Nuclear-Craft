package nc.quantum;

import java.util.Arrays;
import java.util.Comparator;

import nc.quantum.operator.Operator;

/** A unitary operation with optional positive controls and one or more target qubits. */
public class Gate {

	protected final int[] controls;
	protected final int[] targets;
	protected final int[] window;
	protected final Operator op;
	public final int mask;

	public Gate(int[] targets, Operator op) {
		this(new int[0], targets, op);
	}

	public Gate(int[] controls, int[] targets, Operator operator) {
		if (controls == null || targets == null || operator == null || targets.length != operator.size) {
			throw new IllegalArgumentException("Gate controls, targets and operator dimensions must agree");
		}
		this.controls = Arrays.copyOf(controls, controls.length);
		this.targets = Arrays.copyOf(targets, targets.length);
		this.op = canonicalizeTargets(this.targets, operator);
		Arrays.sort(this.controls);

		boolean[] occupied = new boolean[State.MAX_QUBITS];
		int controlMask = 0, previous = -1;
		for (int control : this.controls) {
			if (control < 0 || control >= State.MAX_QUBITS || control == previous || occupied[control]) {
				throw new IllegalArgumentException("Controls must be unique valid qubit indices");
			}
			occupied[control] = true;
			controlMask |= 1 << control;
			previous = control;
		}
		for (int target : this.targets) {
			if (target < 0 || target >= State.MAX_QUBITS || occupied[target]) {
				throw new IllegalArgumentException("Targets must be unique and disjoint from controls");
			}
			occupied[target] = true;
		}
		this.window = Helpers.window(this.targets);
		this.mask = controlMask;
	}

	private static Operator canonicalizeTargets(final int[] targetIndices, Operator operator) {
		Integer[] order = new Integer[targetIndices.length];
		for (int i = 0; i < order.length; i++) order[i] = i;
		Arrays.sort(order, new Comparator<Integer>() {
			@Override
			public int compare(Integer left, Integer right) {
				return Integer.compare(targetIndices[left], targetIndices[right]);
			}
		});

		int[] sorted = new int[targetIndices.length];
		int[] basis = new int[targetIndices.length];
		boolean alreadySorted = true;
		for (int i = 0; i < order.length; i++) {
			sorted[i] = targetIndices[order[i]];
			basis[i] = order[i];
			if (i > 0 && sorted[i - 1] >= sorted[i]) throw new IllegalArgumentException("Targets must be unique");
			if (order[i] != i) alreadySorted = false;
		}
		System.arraycopy(sorted, 0, targetIndices, 0, sorted.length);
		return alreadySorted ? operator : operator.rebased(basis);
	}

	public int[] getControls() {
		return Arrays.copyOf(controls, controls.length);
	}

	public int[] getTargets() {
		return Arrays.copyOf(targets, targets.length);
	}

	/** Applies this gate. Source and destination must be distinct state vectors. */
	public void map(double[] source, double[] destination, int stateSize) {
		if (source == null || destination == null || source == destination || stateSize < 0 || stateSize > State.MAX_QUBITS
				|| source.length != (1 << stateSize) * 2 || destination.length != source.length) {
			throw new IllegalArgumentException("Invalid state vectors for gate application");
		}
		for (int control : controls) if (control >= stateSize) throw new IllegalArgumentException("Control is outside the state");
		for (int target : targets) if (target >= stateSize) throw new IllegalArgumentException("Target is outside the state");

		for (int start : Helpers.starts(targets, stateSize)) {
			int base = start << 1;
			if ((start & mask) == mask) {
				op.partialMap(source, destination, base, window);
			} else {
				for (int offset : window) {
					int index = base + offset;
					destination[index] = source[index];
					destination[index + 1] = source[index + 1];
				}
			}
		}
	}
}
