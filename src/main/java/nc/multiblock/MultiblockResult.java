package nc.multiblock;

/**
 * Итог проверки структуры: собрана ли она, где её границы и что мешает.
 *
 * Раньше контроллеры рассылали эти данные по отдельным сеттерам прямо из
 * середины проверки. Теперь проверка возвращает один объект, а контроллер
 * сам решает, что с ним делать.
 */
public final class MultiblockResult {
	
	public static final String CASING_INCOMPLETE = "gui.casingIncomplete";
	public static final String INVALID_STRUCTURE = "gui.invalidStructure";
	public static final String MULTIPLE_CONTROLLERS = "gui.multipleControllers";
	public static final String CASING_IN_INTERIOR = "gui.casingInInterior";
	
	private final boolean complete;
	private final String problem;
	private final int x0, y0, z0, x1, y1, z1;
	
	private MultiblockResult(boolean complete, String problem, int x0, int y0, int z0, int x1, int y1, int z1) {
		this.complete = complete;
		this.problem = problem;
		this.x0 = x0;
		this.y0 = y0;
		this.z0 = z0;
		this.x1 = x1;
		this.y1 = y1;
		this.z1 = z1;
	}
	
	public static MultiblockResult broken(String problem) {
		return new MultiblockResult(false, problem, 0, 0, 0, 0, 0, 0);
	}
	
	public static MultiblockResult complete(int x0, int y0, int z0, int x1, int y1, int z1) {
		return new MultiblockResult(true, "", x0, y0, z0, x1, y1, z1);
	}
	
	public boolean isComplete() { return complete; }
	
	public String problem() { return problem; }
	
	public int x0() { return x0; }
	
	public int y0() { return y0; }
	
	public int z0() { return z0; }
	
	public int x1() { return x1; }
	
	public int y1() { return y1; }
	
	public int z1() { return z1; }
	
	/** Ширина мультиблока по X. */
	public int sizeX() { return x1 - x0 + 1; }
	
	/** Высота мультиблока по Y. */
	public int sizeY() { return y1 - y0 + 1; }
	
	/** Глубина мультиблока по Z. */
	public int sizeZ() { return z1 - z0 + 1; }
	
	/** Объём внутренней части (без оболочки). */
	public int interiorVolume() {
		return Math.max(0, sizeX() - 2) * Math.max(0, sizeY() - 2) * Math.max(0, sizeZ() - 2);
	}
	
	/** Применить результат к контроллеру. */
	public void applyTo(IMultiblockHost host) {
		host.setMultiblockComplete(complete ? 1 : 0);
		if (complete) {
			host.setMultiblockBounds(x0, y0, z0, x1, y1, z1);
		} else {
			host.setMultiblockProblem(problem);
		}
	}
	
	@Override
	public String toString() {
		return complete ? ("мультиблок " + sizeX() + "x" + sizeY() + "x" + sizeZ()) : ("не собран: " + problem);
	}
}
