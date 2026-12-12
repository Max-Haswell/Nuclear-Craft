package nc.quantum;

import java.util.Arrays;
import java.util.Comparator;
import java.util.Random;

import nc.util.Complex;
import nc.quantum.operator.Operator;

/** Pure quantum state stored as an interleaved complex amplitude vector. */
public class State {

	/** Bounds allocations for callers loading state sizes from external data. */
	public static final int MAX_QUBITS = 20;

	public final int size;
	public final int dim;
	public double[] vector;
	protected double[] backup;
	protected final Random rand = new Random();

	public State(int size) {
		if (size < 0 || size > MAX_QUBITS) throw new IllegalArgumentException("Unsupported qubit count: " + size);
		this.size = size;
		this.dim = 1 << size;
		this.vector = new double[dim << 1];
		this.vector[0] = 1D;
		this.backup = new double[dim << 1];
	}

	public double absSq() {
		double result = 0D;
		for (int i = 0; i < vector.length; i += 2) {
			double re = vector[i], im = vector[i + 1];
			result += re * re + im * im;
		}
		return result;
	}

	public void normalize() {
		double norm = Math.sqrt(absSq());
		if (!(norm > 0D) || Double.isInfinite(norm) || Double.isNaN(norm)) {
			Arrays.fill(vector, 0D);
			vector[0] = 1D;
			return;
		}
		for (int i = 0; i < vector.length; i++) vector[i] /= norm;
	}

	public double[] probs() {
		double[] probabilities = new double[dim];
		for (int i = 0; i < dim; i++) {
			int index = i << 1;
			double re = vector[index], im = vector[index + 1];
			probabilities[i] = re * re + im * im;
		}
		return probabilities;
	}

	public double prob(final int[] targets, int pattern) {
		validateTargets(targets);
		Integer[] order = new Integer[targets.length];
		for (int i = 0; i < order.length; i++) order[i] = i;
		Arrays.sort(order, new Comparator<Integer>() {
			@Override
			public int compare(Integer left, Integer right) {
				return Integer.compare(targets[left], targets[right]);
			}
		});

		int[] sortedTargets = new int[targets.length];
		int offset = 0;
		for (int i = 0; i < order.length; i++) {
			int originalIndex = order[i];
			sortedTargets[i] = targets[originalIndex];
			if (((pattern >>> originalIndex) & 1) != 0) offset |= 1 << sortedTargets[i];
		}

		double result = 0D;
		for (int start : Helpers.starts(sortedTargets, size)) {
			int index = (offset | start) << 1;
			double re = vector[index], im = vector[index + 1];
			result += re * re + im * im;
		}
		return result;
	}

	public double prob(int[] targets, boolean[] outcomes) {
		if (targets == null || outcomes == null || targets.length != outcomes.length) throw new IllegalArgumentException("Targets and outcomes must have matching lengths");
		int pattern = 0;
		for (int i = 0; i < outcomes.length; i++) if (outcomes[i]) pattern |= 1 << i;
		return prob(targets, pattern);
	}

	public double probAll(int[] targets) {
		if (targets == null || targets.length > MAX_QUBITS) throw new IllegalArgumentException("Invalid target list");
		return prob(targets, (1 << targets.length) - 1);
	}

	public double probAny(int[] targets) {
		return 1D - prob(targets, 0);
	}

	public boolean[] measure(int[] targets) {
		return measure(targets, rand);
	}

	/** Measures target qubits using the supplied random source and collapses the state. */
	public boolean[] measure(int[] targets, Random random) {
		validateTargets(targets);
		if (random == null) throw new IllegalArgumentException("Random source cannot be null");
		int count = targets.length;
		boolean[] outcomes = new boolean[count];
		if (count == 0) return outcomes;

		int patternCount = 1 << count;
		double[] patternProbabilities = new double[patternCount];
		for (int basis = 0; basis < dim; basis++) {
			int pattern = 0;
			for (int i = 0; i < count; i++) pattern |= ((basis >>> targets[i]) & 1) << i;
			int index = basis << 1;
			double re = vector[index], im = vector[index + 1];
			patternProbabilities[pattern] += re * re + im * im;
		}

		double total = 0D;
		for (double probability : patternProbabilities) total += probability;
		if (!(total > 0D) || Double.isInfinite(total) || Double.isNaN(total)) {
			Arrays.fill(vector, 0D);
			vector[0] = 1D;
			return outcomes;
		}

		double sample = random.nextDouble() * total;
		double cumulative = 0D;
		int resultPattern = -1;
		for (int i = 0; i < patternCount; i++) {
			cumulative += patternProbabilities[i];
			if (patternProbabilities[i] > 0D && sample < cumulative) {
				resultPattern = i;
				break;
			}
		}
		if (resultPattern < 0) {
			for (int i = patternCount - 1; i >= 0; i--) {
				if (patternProbabilities[i] > 0D) {
					resultPattern = i;
					break;
				}
			}
		}

		double scale = Math.sqrt(patternProbabilities[resultPattern]);
		for (int basis = 0; basis < dim; basis++) {
			boolean matches = true;
			for (int i = 0; i < count; i++) {
				if (((basis >>> targets[i]) & 1) != ((resultPattern >>> i) & 1)) {
					matches = false;
					break;
				}
			}
			int index = basis << 1;
			if (matches) {
				vector[index] /= scale;
				vector[index + 1] /= scale;
			} else {
				vector[index] = 0D;
				vector[index + 1] = 0D;
			}
		}
		for (int i = 0; i < count; i++) outcomes[i] = ((resultPattern >>> i) & 1) != 0;
		return outcomes;
	}

	private void validateTargets(int[] targets) {
		if (targets == null || targets.length > size) throw new IllegalArgumentException("Invalid target list");
		boolean[] seen = new boolean[size];
		for (int target : targets) {
			if (target < 0 || target >= size || seen[target]) throw new IllegalArgumentException("Targets must be unique valid qubit indices");
			seen[target] = true;
		}
	}

	public Complex inner(State other) {
		if (other == null || other.size != size) throw new IllegalArgumentException("State dimensions differ");
		double re = 0D, im = 0D;
		for (int i = 0; i < vector.length; i += 2) {
			double ar = vector[i], ai = vector[i + 1], br = other.vector[i], bi = -other.vector[i + 1];
			re += ar * br - ai * bi;
			im += ar * bi + ai * br;
		}
		return new Complex(re, im);
	}

	public double fidelity(State other) {
		return Complex.absSq(inner(other));
	}

	public void update(Gate gate) {
		if (gate == null) throw new IllegalArgumentException("Gate cannot be null");
		gate.map(vector, backup, size);
		double[] previous = vector;
		vector = backup;
		backup = previous;
	}

	public void update(Operator operator, int... targets) {
		update(new Gate(targets, operator));
	}

	/** Adds a new highest-index qubit in |0>, preserving the existing amplitudes. */
	public State withAddedZeroQubit() {
		if (size >= MAX_QUBITS) throw new IllegalStateException("Maximum qubit count reached");
		State expanded = new State(size + 1);
		System.arraycopy(vector, 0, expanded.vector, 0, vector.length);
		return expanded;
	}

	/** Removes the highest-index qubit only if it is separable and in |0>. */
	public State withoutLastZeroQubit() {
		if (size < 1 || prob(new int[] {size - 1}, 1) > 1E-12D) {
			throw new IllegalStateException("The highest qubit must be in |0> before removal");
		}
		State reduced = new State(size - 1);
		System.arraycopy(vector, 0, reduced.vector, 0, reduced.vector.length);
		reduced.normalize();
		return reduced;
	}

	public State deepCopy() {
		State copy = new State(size);
		System.arraycopy(vector, 0, copy.vector, 0, vector.length);
		return copy;
	}

	@Override
	public String toString() {
		StringBuilder builder = new StringBuilder("[");
		for (int i = 0; i < dim; i++) {
			if (i > 0) builder.append(", ");
			int index = i << 1;
			builder.append(vector[index]);
			if (vector[index + 1] >= 0D) builder.append('+');
			builder.append(vector[index + 1]).append('i');
		}
		return builder.append(']').toString();
	}
}
