package nc.quantum;

import java.util.Arrays;

/** Complex-matrix utilities for the compact quantum simulator. Values are stored as real/imaginary pairs. */
public final class Matrix {

	private Matrix() {}

	public static void addTo(double[] a, double[] b) {
		if (a == null || b == null || a.length != b.length) throw new IllegalArgumentException("Matrix sizes differ");
		for (int i = 0; i < a.length; i++) a[i] += b[i];
	}

	/** Multiplies every complex element in place by the supplied complex scalar. */
	public static void multiplyBy(double[] values, double re, double im) {
		if (values == null || (values.length & 1) != 0) throw new IllegalArgumentException("Invalid complex array");
		for (int i = 0; i < values.length; i += 2) {
			double a = values[i], b = values[i + 1];
			values[i] = a * re - b * im;
			values[i + 1] = a * im + b * re;
		}
	}

	/** Returns an identity matrix of the requested dimension (not qubit count). */
	public static double[] identity(int dim) {
		if (dim < 1 || dim > (1 << 15)) throw new IllegalArgumentException("Invalid matrix dimension");
		double[] matrix = new double[(dim * dim) << 1];
		for (int i = 0; i < dim; i++) matrix[((dim + 1) * i) << 1] = 1D;
		return matrix;
	}

	public static int qubitCountForVectorDimension(int dimension) {
		if (dimension < 1 || (dimension & (dimension - 1)) != 0) throw new IllegalArgumentException("Dimension must be a power of two");
		return Integer.numberOfTrailingZeros(dimension);
	}

	public static int qubitCountForDenseMatrix(double[] matrix) {
		if (matrix == null || (matrix.length & 1) != 0 || matrix.length < 2) throw new IllegalArgumentException("Invalid dense matrix");
		int complexEntries = matrix.length / 2;
		int dim = (int) Math.sqrt(complexEntries);
		if (dim * dim != complexEntries || (dim & (dim - 1)) != 0) throw new IllegalArgumentException("Dense matrix dimension must be a power of two");
		return qubitCountForVectorDimension(dim);
	}

	public static double[] tensorProduct(int dimA, double[] matrixA, int dimB, double[] matrixB) {
		if (dimA < 1 || dimB < 1 || matrixA == null || matrixB == null
				|| matrixA.length != 2 * dimA * dimA || matrixB.length != 2 * dimB * dimB) {
			throw new IllegalArgumentException("Invalid tensor-product dimensions");
		}
		int dimC = dimA * dimB;
		double[] matrixC = new double[(dimC * dimC) << 1];
		for (int i = 0; i < dimA; i++) {
			for (int j = 0; j < dimA; j++) {
				int aIndex = (i * dimA + j) << 1;
				double ar = matrixA[aIndex], ai = matrixA[aIndex + 1];
				for (int k = 0; k < dimB; k++) {
					for (int l = 0; l < dimB; l++) {
						int bIndex = (k * dimB + l) << 1;
						int cIndex = ((i * dimB + k) * dimC + j * dimB + l) << 1;
						double br = matrixB[bIndex], bi = matrixB[bIndex + 1];
						matrixC[cIndex] = ar * br - ai * bi;
						matrixC[cIndex + 1] = ar * bi + ai * br;
					}
				}
			}
		}
		return matrixC;
	}

	/** Reorders a matrix into the basis specified by new-bit -> old-bit indices. */
	public static void changeIndexBasis(int dim, double[] matrix, int[] basis) {
		if (matrix == null || matrix.length != 2 * dim * dim || basis == null
				|| basis.length != qubitCountForVectorDimension(dim)) throw new IllegalArgumentException("Invalid basis change");
		int[] permutation = new int[dim];
		for (int i = 0; i < dim; i++) permutation[i] = changeIntBasis(i, basis);
		double[] source = Arrays.copyOf(matrix, matrix.length);
		for (int i = 0; i < dim; i++) {
			int row = i * dim, sourceRow = permutation[i] * dim;
			for (int j = 0; j < dim; j++) {
				int destination = (row + j) << 1;
				int sourceIndex = (sourceRow + permutation[j]) << 1;
				matrix[destination] = source[sourceIndex];
				matrix[destination + 1] = source[sourceIndex + 1];
			}
		}
	}

	public static int changeIntBasis(int value, int[] basis) {
		if (basis == null || basis.length > 20) throw new IllegalArgumentException("Invalid basis");
		int result = 0;
		for (int newBit = 0; newBit < basis.length; newBit++) {
			if (basis[newBit] < 0 || basis[newBit] >= basis.length) throw new IllegalArgumentException("Invalid basis index");
			result |= ((value >> basis[newBit]) & 1) << newBit;
		}
		return result;
	}

	public static double[] phase(double angle) {
		return new double[] {1, 0, 0, 0, 0, 0, Math.cos(angle), Math.sin(angle)};
	}

	public static double[] rotateX(double angle) {
		double c = Math.cos(angle), s = Math.sin(angle);
		return new double[] {c, 0, 0, -s, 0, -s, c, 0};
	}

	public static double[] rotateY(double angle) {
		double c = Math.cos(angle), s = Math.sin(angle);
		return new double[] {c, 0, -s, 0, s, 0, c, 0};
	}

	public static double[] rotateZ(double angle) {
		double c = Math.cos(angle), s = Math.sin(angle);
		return new double[] {c, -s, 0, 0, 0, 0, c, s};
	}

	public static final double[] I = {1, 0, 0, 0, 0, 0, 1, 0};
	public static final double[] X = {0, 0, 1, 0, 1, 0, 0, 0};
	public static final double[] Y = {0, 0, 0, -1, 0, 1, 0, 0};
	public static final double[] Z = {1, 0, 0, 0, 0, 0, -1, 0};
	public static final double[] H = {Math.sqrt(0.5), 0, Math.sqrt(0.5), 0, Math.sqrt(0.5), 0, -Math.sqrt(0.5), 0};
	public static final double[] S = {1, 0, 0, 0, 0, 0, 0, 1};
	public static final double[] Sdg = {1, 0, 0, 0, 0, 0, 0, -1};
	public static final double[] T = {1, 0, 0, 0, 0, 0, Math.sqrt(0.5), Math.sqrt(0.5)};
	public static final double[] Tdg = {1, 0, 0, 0, 0, 0, Math.sqrt(0.5), -Math.sqrt(0.5)};
	public static final double[] SWAP = {
		1, 0, 0, 0, 0, 0, 0, 0,
		0, 0, 0, 0, 1, 0, 0, 0,
		0, 0, 1, 0, 0, 0, 0, 0,
		0, 0, 0, 0, 0, 0, 1, 0
	};
}
