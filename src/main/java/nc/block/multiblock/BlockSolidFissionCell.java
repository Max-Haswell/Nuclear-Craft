package nc.block.multiblock;

/** Fuel-cell variants split over three blocks to stay within 1.7.10 metadata. */
public class BlockSolidFissionCell extends BlockMultiblockPart {

	private final int firstFuelCode;

	public BlockSolidFissionCell(int firstFuelCode, int variants) {
		super("reactor", false, variantNames(variants));
		if (firstFuelCode < 0) throw new IllegalArgumentException("Fuel cell code cannot be negative");
		this.firstFuelCode = firstFuelCode;
	}

	public int fuelCode(int meta) {
		return meta < 0 || meta >= variantCount() ? -1 : firstFuelCode + meta;
	}

	private static String[] variantNames(int variants) {
		if (variants < 1 || variants > 16) throw new IllegalArgumentException("Fuel cell block needs 1..16 variants");
		String[] names = new String[variants];
		for (int i = 0; i < names.length; i++) names[i] = "cellBlock";
		return names;
	}
}
