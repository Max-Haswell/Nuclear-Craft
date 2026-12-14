package nc.crafting.machine;

import nc.crafting.NCRecipeHelper;

public class SeparatorRecipes extends NCRecipeHelper {

	private static final SeparatorRecipes recipes = new SeparatorRecipes();

	public SeparatorRecipes(){
		super(1, 2);
	}
	public static final NCRecipeHelper instance() {
		return recipes;
	}

	public void addRecipes() {
		fuel("U235", "U238", "U235");
		fuel("P239", "Pu242", "Pu239");
		fuel("U233", "U238", "U233");
		fuel("P241", "Pu242", "Pu241");
		
		recipe("MOX239", "U238Oxide", 8, "Pu239Oxide", 1);
		recipe("MOX239Cell", "U238Oxide", 8, "Pu239Oxide", 1);
		recipe("MOX241", "U238Oxide", 8, "Pu241Oxide", 1);
		recipe("MOX241Cell", "U238Oxide", 8, "Pu241Oxide", 1);
		recipe("TBU", "Th232Base", 5, "Th232Base", 4);
		recipe("TBUCell", "Th232Base", 5, "Th232Base", 4);
		recipe("TBUOxide", "Th232Oxide", 5, "Th232Oxide", 4);
		recipe("TBUCellOxide", "Th232Oxide", 5, "Th232Oxide", 4);
		
		fuel("N236", "Np237", "Np236");
		fuel("A242", "Am243", "Am242");
		fuel("C243", "Cm246", "Cm243");
		fuel("C245", "Cm246", "Cm245");
		fuel("C247", "Cm246", "Cm247");
		// Upstream Bk/Cf TRISO, oxide, nitride and zirconium-alloy fuels.
		fuelBase("B248", "Bk247", "Bk248");
		fuelBase("Cf249", "Cf252", "Cf249");
		fuelBase("Cf251", "Cf252", "Cf251");
		for (String form : new String[] {"Oxide", "Nitride"}) {
			fuelCompound("B248", "Bk247", "Bk248", form);
			fuelCompound("Cf249", "Cf252", "Cf249", form);
			fuelCompound("Cf251", "Cf252", "Cf251", form);
		}
		addBkCfAlloySeparationRecipes();
		
		// Natural isotope separation uses the exact 2.19d input/output ratios.
		isotopeRecipe("ingotUranium", 10, "U238Base", 9, "U235Base", 1);
		isotopeRecipe("dustUranium", 10, "U238Base", 9, "U235Base", 1);
		isotopeRecipe("ingotUraniumOxide", 10, "U238Oxide", 9, "U235Oxide", 1);
		isotopeRecipe("dustUraniumOxide", 10, "U238Oxide", 9, "U235Oxide", 1);
		isotopeRecipe("ingotLithium", 10, "Li7", 9, "Li6", 1);
		isotopeRecipe("dustLithium", 10, "Li7", 9, "Li6", 1);
		isotopeRecipe("ingotBoron", 12, "B11", 9, "B10", 3);
		isotopeRecipe("dustBoron", 12, "B11", 9, "B10", 3);
		
		recipe("ingotYellorium", "U238Base", "tinyU235Base");
		recipe("dustYellorium", "U238Base", "tinyU235Base");
		recipe("ingotYellorite", "U238Base", "tinyU235Base");
		recipe("dustYellorite", "U238Base", "tinyU235Base");
		
		recipe("ingotThorium", "Th232Base", 2, "tinyTh230Base", 2);
		recipe("dustThorium", "Th232Base", 2, "tinyTh230Base", 2);
		
		recipe("ingotThoriumOxide", "Th232Oxide", 2, "tinyTh230Oxide", 2);
		recipe("dustThoriumOxide", "Th232Oxide", 2, "tinyTh230Oxide", 2);
	}
	
	public void recipe(String in, String out1, int num1, String out2, int num2) {
		addRecipe(in, oreStack(out1, num1), oreStack(out2, num2));
	}
	
	public void recipe(String in, String out1, String out2, int num2) {
		addRecipe(in, out1, oreStack(out2, num2));
	}
	
	public void recipe(String in, String out1, int num1, String out2) {
		addRecipe(in, oreStack(out1, num1), out2);
	}
	
	public void recipe(String in, String out1, String out2) {
		addRecipe(in, out1, out2);
	}

	/** Add an isotope-separation recipe with the upstream-sized input stack. */
	private void isotopeRecipe(String in, int inputAmount, String out1, int amount1,
			String out2, int amount2) {
		addRecipe(oreStack(in, inputAmount), oreStack(out1, amount1), oreStack(out2, amount2));
	}
	
	public void fuel(String fuel, String fertile, String fissile) {
		fuelBase(fuel, fertile, fissile);
		recipe("LE" + fuel + "Oxide", fertile + "Oxide", 8, fissile + "Oxide", 1);
		recipe("HE" + fuel + "Oxide", fertile + "Oxide", 6, fissile + "Oxide", 3);
		recipe("LE" + fuel + "CellOxide", fertile + "Oxide", 8, fissile + "Oxide", 1);
		recipe("HE" + fuel + "CellOxide", fertile + "Oxide", 6, fissile + "Oxide", 3);
	}

	private void fuelBase(String fuel, String fertile, String fissile) {
		recipe("LE" + fuel, fertile + "Base", 8, fissile + "Base", 1);
		recipe("HE" + fuel, fertile + "Base", 6, fissile + "Base", 3);
		recipe("LE" + fuel + "Cell", fertile + "Base", 8, fissile + "Base", 1);
		recipe("HE" + fuel + "Cell", fertile + "Base", 6, fissile + "Base", 3);
	}

	private void fuelCompound(String fuel, String fertile, String fissile, String form) {
		recipe("LE" + fuel + form, fertile + form, 8, fissile + form, 1);
		recipe("HE" + fuel + form, fertile + form, 6, fissile + form, 3);
		recipe("LE" + fuel + "Cell" + form, fertile + form, 8, fissile + form, 1);
		recipe("HE" + fuel + "Cell" + form, fertile + form, 6, fissile + form, 3);
	}

	/** Separate supported Bk/Cf Carbide and ZA alloys without broadening fuel separation. */
	private void addBkCfAlloySeparationRecipes() {
		String[] isotopes = {
			"Berkelium247", "Berkelium248", "Californium249",
			"Californium250", "Californium251", "Californium252"
		};
		for (String isotope : isotopes) {
			recipe("ingot" + isotope + "Carbide", "ingot" + isotope, "dustGraphite");
			recipe("ingot" + isotope + "ZA", "ingot" + isotope, "dustZirconium");
		}
	}
}
