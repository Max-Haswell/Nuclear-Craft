package nc.quantum;

import java.util.Arrays;

/** Index helpers used by the quantum circuit simulator. */
public final class Helpers {

	private Helpers() {}

	/** Returns the powers of two for basis bits that are not targeted by a gate. */
	public static int[] powers(int[] targets, int size) {
		validateSize(size);
		if (targets == null || targets.length > size) throw new IllegalArgumentException("Invalid target list");
		int previous = -1;
		for (int target : targets) {
			if (target < 0 || target >= size || target <= previous) {
				throw new IllegalArgumentException("Targets must be sorted, unique qubit indices");
			}
			previous = target;
		}

		int[] powers = new int[size - targets.length];
		for (int bit = 0, targetIndex = 0, out = 0; bit < size; bit++) {
			if (targetIndex < targets.length && targets[targetIndex] == bit) {
				targetIndex++;
			} else {
				powers[out++] = 1 << bit;
			}
		}
		return powers;
	}

	/** Builds all subset sums of the supplied distinct powers of two. */
	public static int[] offsets(int[] powers) {
		if (powers == null || powers.length > 20) throw new IllegalArgumentException("Too many basis bits");
		int[] offsets = new int[1 << powers.length];
		for (int i = 1; i < offsets.length; i++) {
			int lsb = i & -i;
			offsets[i] = offsets[i ^ lsb] | powers[Integer.numberOfTrailingZeros(lsb)];
		}
		return offsets;
	}

	/** Basis indices outside the target bits for applying a gate to a state. */
	public static int[] starts(int[] targets, int size) {
		return offsets(powers(targets, size));
	}

	/** Offsets, in interleaved real/imaginary storage, for a gate's local basis. */
	public static int[] window(int[] targets) {
		if (targets == null || targets.length > 20) throw new IllegalArgumentException("Invalid target list");
		int[] powers = new int[targets.length];
		int previous = -1;
		for (int i = 0; i < targets.length; i++) {
			if (targets[i] < 0 || targets[i] >= 20 || targets[i] <= previous) {
				throw new IllegalArgumentException("Targets must be sorted, unique qubit indices");
			}
			previous = targets[i];
			powers[i] = 2 << targets[i];
		}
		return offsets(powers);
	}

	private static void validateSize(int size) {
		if (size < 0 || size > State.MAX_QUBITS) throw new IllegalArgumentException("Unsupported qubit count: " + size);
	}
}
