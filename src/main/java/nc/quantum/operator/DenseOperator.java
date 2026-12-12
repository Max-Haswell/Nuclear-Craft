package nc.quantum.operator;

import java.util.Arrays;

import nc.quantum.Matrix;

/** General dense complex operator. */
public class DenseOperator extends Operator {

	private final double[] matrix;

	public DenseOperator(double[] matrix) {
		super(Matrix.qubitCountForDenseMatrix(matrix));
		this.matrix = Arrays.copyOf(matrix, matrix.length);
	}

	@Override
	public void partialMap(double[] source, double[] target, int start, int[] window) {
		if (window == null || window.length != dim || source == null || target == null) throw new IllegalArgumentException("Invalid operator window");
		for (int row = 0; row < dim; row++) {
			int output = start + window[row];
			double re = 0D, im = 0D;
			int matrixRow = row * dim;
			for (int column = 0; column < dim; column++) {
				int input = start + window[column];
				int coefficient = (matrixRow + column) << 1;
				double ar = source[input], ai = source[input + 1];
				double br = matrix[coefficient], bi = matrix[coefficient + 1];
				re += ar * br - ai * bi;
				im += ar * bi + ai * br;
			}
			target[output] = re;
			target[output + 1] = im;
		}
	}

	@Override
	public Operator rebased(int[] basis) {
		double[] copy = Arrays.copyOf(matrix, matrix.length);
		Matrix.changeIndexBasis(dim, copy, basis);
		return new DenseOperator(copy);
	}
}
