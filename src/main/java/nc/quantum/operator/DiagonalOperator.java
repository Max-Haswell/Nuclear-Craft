package nc.quantum.operator;

import java.util.Arrays;

/** Operator represented by its complex diagonal entries. */
public class DiagonalOperator extends Operator {

	private final double[] elements;

	public DiagonalOperator(double[] elements) {
		super(qubitCountForDiagonal(elements));
		this.elements = Arrays.copyOf(elements, elements.length);
	}

	private static int qubitCountForDiagonal(double[] elements) {
		if (elements == null || (elements.length & 1) != 0 || elements.length < 2) throw new IllegalArgumentException("Invalid diagonal operator");
		return nc.quantum.Matrix.qubitCountForVectorDimension(elements.length / 2);
	}

	@Override
	public void partialMap(double[] source, double[] target, int start, int[] window) {
		if (window == null || window.length != dim || source == null || target == null) throw new IllegalArgumentException("Invalid operator window");
		for (int i = 0; i < dim; i++) {
			int index = start + window[i], element = i << 1;
			double ar = source[index], ai = source[index + 1];
			double br = elements[element], bi = elements[element + 1];
			target[index] = ar * br - ai * bi;
			target[index + 1] = ar * bi + ai * br;
		}
	}

	@Override
	public Operator rebased(int[] basis) {
		int[] permutation = perm(basis);
		double[] result = new double[dim << 1];
		for (int i = 0; i < dim; i++) {
			int source = permutation[i] << 1, target = i << 1;
			result[target] = elements[source];
			result[target + 1] = elements[source + 1];
		}
		return new DiagonalOperator(result);
	}
}
