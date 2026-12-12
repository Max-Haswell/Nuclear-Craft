package nc.quantum.operator;

import nc.quantum.Matrix;

/** Base class for a unitary operator acting on one or more qubits. */
public abstract class Operator {

	public final int size;
	public final int dim;

	protected Operator(int size) {
		if (size < 0 || size > StateLimit.MAX_OPERATOR_QUBITS) throw new IllegalArgumentException("Unsupported operator size: " + size);
		this.size = size;
		this.dim = 1 << size;
	}

	protected int[] perm(int[] basis) {
		if (basis == null || basis.length != size) throw new IllegalArgumentException("Invalid operator basis");
		int[] permutation = new int[dim];
		for (int i = 0; i < dim; i++) permutation[i] = Matrix.changeIntBasis(i, basis);
		return permutation;
	}

	public abstract void partialMap(double[] source, double[] target, int start, int[] window);

	public abstract Operator rebased(int[] basis);

	public static Operator phase(double angle) {
		return new DiagonalOperator(new double[] {1, 0, Math.cos(angle), Math.sin(angle)});
	}

	public static Operator rotateX(double angle) {
		double half = 0.5D * angle, c = Math.cos(half), s = Math.sin(half);
		return new DenseOperator(new double[] {c, 0, 0, -s, 0, -s, c, 0});
	}

	public static Operator rotateY(double angle) {
		double half = 0.5D * angle, c = Math.cos(half), s = Math.sin(half);
		return new DenseOperator(new double[] {c, 0, -s, 0, s, 0, c, 0});
	}

	public static Operator rotateZ(double angle) {
		double half = 0.5D * angle, c = Math.cos(half), s = Math.sin(half);
		return new DiagonalOperator(new double[] {c, -s, c, s});
	}

	/** Kept separate to avoid depending on game configuration from the math API. */
	private static final class StateLimit {
		private static final int MAX_OPERATOR_QUBITS = 16;
	}
}
