package nc.quantum.operator;

import java.util.Arrays;

/** A sparse operator with exactly one complex entry per row and column. */
public class MonomialOperator extends Operator {

	private final double[] elements;
	private final int[] offsets;

	public MonomialOperator(double[] elements, int[] offsets) {
		super(qubitCountForMonomial(elements, offsets));
		this.elements = Arrays.copyOf(elements, elements.length);
		this.offsets = Arrays.copyOf(offsets, offsets.length);
	}

	private static int qubitCountForMonomial(double[] elements, int[] offsets) {
		if (elements == null || offsets == null || (elements.length & 1) != 0 || elements.length < 2
				|| offsets.length != elements.length / 2) throw new IllegalArgumentException("Invalid monomial operator");
		int dim = offsets.length;
		nc.quantum.Matrix.qubitCountForVectorDimension(dim);
		boolean[] seen = new boolean[dim];
		for (int offset : offsets) {
			if (offset < 0 || offset >= dim || seen[offset]) throw new IllegalArgumentException("Offsets must be a permutation");
			seen[offset] = true;
		}
		return nc.quantum.Matrix.qubitCountForVectorDimension(dim);
	}

	@Override
	public void partialMap(double[] source, double[] target, int start, int[] window) {
		if (window == null || window.length != dim || source == null || target == null) throw new IllegalArgumentException("Invalid operator window");
		for (int i = 0; i < dim; i++) {
			int output = start + window[i], input = start + window[offsets[i]], element = i << 1;
			double ar = source[input], ai = source[input + 1];
			double br = elements[element], bi = elements[element + 1];
			target[output] = ar * br - ai * bi;
			target[output + 1] = ar * bi + ai * br;
		}
	}

	@Override
	public Operator rebased(int[] basis) {
		int[] permutation = perm(basis), inverse = new int[dim];
		for (int i = 0; i < dim; i++) inverse[permutation[i]] = i;
		double[] resultElements = new double[dim << 1];
		int[] resultOffsets = new int[dim];
		for (int i = 0; i < dim; i++) {
			int source = permutation[i] << 1, target = i << 1;
			resultElements[target] = elements[source];
			resultElements[target + 1] = elements[source + 1];
			resultOffsets[i] = inverse[offsets[permutation[i]]];
		}
		return new MonomialOperator(resultElements, resultOffsets);
	}
}
