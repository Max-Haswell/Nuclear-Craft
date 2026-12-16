package nc;

import java.util.ArrayList;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidContainerRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.RecipeSorter;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.oredict.ShapelessOreRecipe;

import cpw.mods.fml.common.registry.GameRegistry;
import nc.block.NCBlocks;
import nc.crafting.multiblock.PebbleFissionFuelData;
import nc.block.fluid.ProcessorFluids;
import nc.crafting.recipe.FluidRecipeHelper;
import nc.item.NCItems;

/**
 * Регистрация крафтов NuclearCraft.
 *
 * Вынесена из главного класса мода: рецептов много, и в общем файле они
 * мешали искать регистрацию блоков, предметов и TileEntity.
 */
public final class NCRecipeRegistry {
	
	private NCRecipeRegistry() {}
	
	/** Добавляет все крафты и переплавку мода. Вызывается из {@link NuclearCraft#preInit}. */
	public static void addRecipes() {
	// Этот пользовательский shapeless-рецепт нужно объявить сортировщику Forge,
	// иначе при сортировке крафтов он пишет "Unknown recipe class".
	RecipeSorter.register(NuclearCraft.modid + ":rad_armor", nc.radiation.RadArmorRecipe.class,
		RecipeSorter.Category.SHAPELESS, "after:minecraft:shapeless");

	// Block Crafting Recipes
	b(0, "ingotCopper");
	b(1, "ingotTin");
	b(2, "ingotLead");
	b(3, "ingotSilver");
	b(4, "ingotUranium");
	b(5, "ingotThorium");
	b(6, "ingotBronze");
	b(8, "ingotLithium");
	b(9, "ingotBoron");
	b(10, "ingotMagnesium");
	b(NCBlocks.graphiteBlock, "ingotGraphite");
	b(11, "ingotBeryllium");
	b(12, "ingotZirconium");
	b(13, "ingotManganese");
	b(14, "ingotAluminum");
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.rareEarthBlock, 1, 0), true,
		new Object[] {"III", "III", "III", 'I', "ingotHolmium"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.rareEarthBlock, 1, 1), true,
		new Object[] {"III", "III", "III", 'I', "ingotDysprosium"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.soullessSandstoneBlock, 1), true,
		new Object[] {"SS", "SS", 'S', "blockSoullessSand"}));
	
	// Tiny Dust to Full Dust
	m(17, "dustTinyLead");
	
	// Isotope Lump Recipes
	m(24, "tinyU238Base");
	m(26, "tinyU235Base");
	m(28, "tinyU233Base");
	m(30, "tinyPu238Base");
	m(32, "tinyPu239Base");
	m(34, "tinyPu242Base");
	m(36, "tinyPu241Base");
	m(38, "tinyTh232Base");
	m(40, "tinyTh230Base");
	
	m(55, "tinyU238Oxide");
	m(57, "tinyU235Oxide");
	m(59, "tinyU233Oxide");
	m(61, "tinyPu238Oxide");
	m(63, "tinyPu239Oxide");
	m(65, "tinyPu242Oxide");
	m(67, "tinyPu241Oxide");
	m(82, "tinyTh232Oxide");
	m(84, "tinyTh230Oxide");
	
	m(46, "tinyLi6");
	m(48, "tinyB10");
	
	m(86, "tinyNp236Base");
	m(88, "tinyNp237Base");
	m(90, "tinyAm241Base");
	m(92, "tinyAm242Base");
	m(94, "tinyAm243Base");
	m(96, "tinyCm243Base");
	m(98, "tinyCm245Base");
	m(100, "tinyCm246Base");
	m(102, "tinyCm247Base");
	m(122, "tinyCf250Base");
	
	m(104, "tinyNp236Oxide");
	m(106, "tinyNp237Oxide");
	m(108, "tinyAm241Oxide");
	m(110, "tinyAm242Oxide");
	m(112, "tinyAm243Oxide");
	m(114, "tinyCm243Oxide");
	m(116, "tinyCm245Oxide");
	m(118, "tinyCm246Oxide");
	m(120, "tinyCm247Oxide");
	m(124, "tinyCf250Oxide");
	
	// Shaped Crafting Recipes
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCItems.fuel, 16, 33), true, new Object[] {" I ", "I I", " I ", 'I', "plateIron"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCItems.fuel, 16, 45), true, new Object[] {" I ", "I I", " I ", 'I', "plateTin"}));
	
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCItems.parts, 2, 0), true, new Object[] {"LLL", "CCC", 'L', "ingotLead", 'C', "dustCoal"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCItems.parts, 1, 2), true, new Object[] {"FFF", "CCC", "SSS", 'F', Items.flint, 'C', "cobblestone", 'S', Items.stick}));
	
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCItems.parts, 16, 1), true, new Object[] {"III", "IBI", "III", 'I', "ingotIron", 'B', "blockIron"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCItems.parts, 16, 6), true, new Object[] {"III", "IBI", "III", 'I', "ingotTin", 'B', "blockTin"}));
	
	GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.nuclearFurnaceIdle, true, new Object[] {"XPX", "PFP", "XPX", 'P', "plateBasic", 'X', "dustObsidian", 'F', Blocks.furnace}));
	GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.furnaceIdle, true, new Object[] {"PPP", "PXP", "PPP", 'P', "plateIron", 'X', Blocks.furnace}));
	GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.crusherIdle, true, new Object[] {"PPP", "PCP", "PPP", 'P', "plateIron", 'C', new ItemStack(NCItems.parts, 1, 2)}));
	
	GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.electricFurnaceIdle, true, new Object[] {"PRP", "RCR", "PRP", 'P', "plateIron", 'R', new ItemStack(NCItems.parts, 1, 12), 'C', NCBlocks.furnaceIdle}));
	GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.electricCrusherIdle, true, new Object[] {"PRP", "RCR", "PRP", 'P', "plateIron", 'R', new ItemStack(NCItems.parts, 1, 12), 'C', NCBlocks.crusherIdle}));
	
	// Quantum computer controller from 1.12.2o, adapted to a single-block GUI in 1.7.10.
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.quantumComputer, 1), true,
		new Object[] {"EPE", "PFP", "EPE", 'E', "ingotExtreme", 'P', Items.ender_pearl, 'F', "steelFrame"}));

	if (NuclearCraft.workspace) GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.nuclearWorkspace, true, new Object[] {"NNN", " T ", "TTT", 'N', "plateBasic", 'T', "ingotTough"}));
	
	GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.graphiteBlock, true, new Object[] {"CDC", "DCD", "CDC", 'D', "dustCoal", 'C', Items.coal}));
	
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.fusionConnector, 4), true, new Object[] {"CC", 'C', NCBlocks.electromagnetIdle}));
	
	GameRegistry.addRecipe(new ShapedOreRecipe(NCItems.upgradeSpeed, true, new Object[] {"PPP", "PCP", "PPP", 'P', "dustLapis", 'C', "plateIron"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(NCItems.upgradeEnergy, true, new Object[] {"PPP", "PCP", "PPP", 'P', "universalReactant", 'C', "plateIron"}));
	
	GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.voltaicPile, true, new Object[] {"PCP", "PMP", 'P', "plateBasic", 'C', "blockCopper", 'M', "blockMagnesium"}));
	
	// Tool Crafting Recipes
	GameRegistry.addRecipe(new ShapedOreRecipe(NCItems.bronzePickaxe, true, new Object[] {"XXX", " S ", " S ", 'X', "ingotBronze", 'S', Items.stick}));
	GameRegistry.addRecipe(new ShapedOreRecipe(NCItems.bronzeShovel, true, new Object[] {"X", "S", "S", 'X', "ingotBronze", 'S', Items.stick}));
	GameRegistry.addRecipe(new ShapedOreRecipe(NCItems.bronzeAxe, true, new Object[] {"XX", "XS", " S", 'X', "ingotBronze", 'S', Items.stick}));
	GameRegistry.addRecipe(new ShapedOreRecipe(NCItems.bronzeAxe, true, new Object[] {"XX", "SX", "S ", 'X', "ingotBronze", 'S', Items.stick}));
	GameRegistry.addRecipe(new ShapedOreRecipe(NCItems.bronzeHoe, true, new Object[] {"XX", "S ", "S ", 'X', "ingotBronze", 'S', Items.stick}));
	GameRegistry.addRecipe(new ShapedOreRecipe(NCItems.bronzeHoe, true, new Object[] {"XX", " S", " S", 'X', "ingotBronze", 'S', Items.stick}));
	GameRegistry.addRecipe(new ShapedOreRecipe(NCItems.bronzeSword, true, new Object[] {"X", "X", "S", 'X', "ingotBronze", 'S', Items.stick}));
	
	GameRegistry.addRecipe(new ShapedOreRecipe(NCItems.boronPickaxe, true, new Object[] {"XXX", " S ", " S ", 'X', "ingotBoron", 'S', Items.stick}));
	GameRegistry.addRecipe(new ShapedOreRecipe(NCItems.boronShovel, true, new Object[] {"X", "S", "S", 'X', "ingotBoron", 'S', Items.stick}));
	GameRegistry.addRecipe(new ShapedOreRecipe(NCItems.boronAxe, true, new Object[] {"XX", "XS", " S", 'X', "ingotBoron", 'S', Items.stick}));
	GameRegistry.addRecipe(new ShapedOreRecipe(NCItems.boronAxe, true, new Object[] {"XX", "SX", "S ", 'X', "ingotBoron", 'S', Items.stick}));
	GameRegistry.addRecipe(new ShapedOreRecipe(NCItems.boronHoe, true, new Object[] {"XX", "S ", "S ", 'X', "ingotBoron", 'S', Items.stick}));
	GameRegistry.addRecipe(new ShapedOreRecipe(NCItems.boronHoe, true, new Object[] {"XX", " S", " S", 'X', "ingotBoron", 'S', Items.stick}));
	GameRegistry.addRecipe(new ShapedOreRecipe(NCItems.boronSword, true, new Object[] {"X", "X", "S", 'X', "ingotBoron", 'S', Items.stick}));
	
	// Armour Crafting Recipes
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCItems.boronHelm, 1), true, new Object[] {"XXX", "X X", 'X', "ingotBoron"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCItems.boronChest, 1), true, new Object[] {"X X", "XXX", "XXX", 'X', "ingotBoron"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCItems.boronLegs, 1), true, new Object[] {"XXX", "X X", "X X", 'X', "ingotBoron"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCItems.boronBoots, 1), true, new Object[] {"X X", "X X", 'X', "ingotBoron"}));
	
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCItems.bronzeHelm, 1), true, new Object[] {"XXX", "X X", 'X', "ingotBronze"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCItems.bronzeChest, 1), true, new Object[] {"X X", "XXX", "XXX", 'X', "ingotBronze"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCItems.bronzeLegs, 1), true, new Object[] {"XXX", "X X", "X X", 'X', "ingotBronze"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCItems.bronzeBoots, 1), true, new Object[] {"X X", "X X", 'X', "ingotBronze"}));
	
	// Simple Shapeless Crafting Recipes
	GameRegistry.addShapelessRecipe(new ItemStack(NCItems.material, 9, 4), new Object[] {new ItemStack(NCBlocks.blockBlock, 1, 4)});
	GameRegistry.addShapelessRecipe(new ItemStack(NCItems.material, 9, 0), new Object[] {new ItemStack(NCBlocks.blockBlock, 1, 0)});
	GameRegistry.addShapelessRecipe(new ItemStack(NCItems.material, 9, 1), new Object[] {new ItemStack(NCBlocks.blockBlock, 1, 1)});
	GameRegistry.addShapelessRecipe(new ItemStack(NCItems.material, 9, 2), new Object[] {new ItemStack(NCBlocks.blockBlock, 1, 2)});
	GameRegistry.addShapelessRecipe(new ItemStack(NCItems.material, 9, 3), new Object[] {new ItemStack(NCBlocks.blockBlock, 1, 3)});
	GameRegistry.addShapelessRecipe(new ItemStack(NCItems.material, 9, 6), new Object[] {new ItemStack(NCBlocks.blockBlock, 1, 6)});
	GameRegistry.addShapelessRecipe(new ItemStack(NCItems.material, 9, 5), new Object[] {new ItemStack(NCBlocks.blockBlock, 1, 5)});
	GameRegistry.addShapelessRecipe(new ItemStack(NCItems.material, 9, 42), new Object[] {new ItemStack(NCBlocks.blockBlock, 1, 8)});
	GameRegistry.addShapelessRecipe(new ItemStack(NCItems.material, 9, 43), new Object[] {new ItemStack(NCBlocks.blockBlock, 1, 9)});
	GameRegistry.addShapelessRecipe(new ItemStack(NCItems.material, 25, 7), new Object[] {new ItemStack(NCBlocks.blockBlock, 1, 7)});
	GameRegistry.addShapelessRecipe(new ItemStack(NCItems.material, 9, 50), new Object[] {new ItemStack(NCBlocks.blockBlock, 1, 10)});
	GameRegistry.addShapelessRecipe(new ItemStack(NCItems.material, 9, 76), new Object[] {new ItemStack(NCBlocks.graphiteBlock, 1)});
	
	GameRegistry.addShapelessRecipe(new ItemStack(NCBlocks.tubing1, 1), new Object[] {new ItemStack(NCBlocks.tubing2)});
	GameRegistry.addShapelessRecipe(new ItemStack(NCBlocks.tubing2, 1), new Object[] {new ItemStack(NCBlocks.tubing1)});
	
	// Complex Shapeless Crafting Recipes
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.dominoes, 4), new Object[] {Items.cooked_beef, Items.cooked_porkchop, Items.cooked_chicken, Blocks.brown_mushroom, Blocks.brown_mushroom, Items.bread, Items.bread}));
	
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.material, 4, 6), new Object[] {"ingotCopper", "ingotCopper", "ingotCopper", "ingotTin"}));
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.material, 4, 21), new Object[] {"dustCopper", "dustCopper", "dustCopper", "dustTin"}));
	
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.material, 3, 71), new Object[] {"ingotMagnesium", "ingotBoron", "ingotBoron"}));
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.material, 3, 72), new Object[] {"dustMagnesium", "dustBoron", "dustBoron"}));
	
	// Fission Fuel Shapeless Recipes
	l(0, "U238", "U235Base");
	h(1, "U238", "U235Base");
	l(2, "Pu242", "Pu239Base");
	h(3, "Pu242", "Pu239Base");
	l(4, "U238", "Pu239Oxide");
	f(5, "Th232Base");
	l(6, "U238", "U233Base");
	h(7, "U238", "U233Base");
	l(8, "Pu242", "Pu241Base");
	h(9, "Pu242", "Pu241Base");
	l(10, "U238", "Pu241Oxide");
	f(76, "Th232Oxide");
	
	l(51, "U238", "U235Oxide");
	h(52, "U238", "U235Oxide");
	l(53, "Pu242", "Pu239Oxide");
	h(54, "Pu242", "Pu239Oxide");
	l(55, "U238", "U233Oxide");
	h(56, "U238", "U233Oxide");
	l(57, "Pu242", "Pu241Oxide");
	h(58, "Pu242", "Pu241Oxide");
	
	l(79, "Np237", "Np236Base");
	h(80, "Np237", "Np236Base");
	l(81, "Am243", "Am242Base");
	h(82, "Am243", "Am242Base");
	l(83, "Cm246", "Cm243Base");
	h(84, "Cm246", "Cm243Base");
	l(85, "Cm246", "Cm245Base");
	h(86, "Cm246", "Cm245Base");
	l(87, "Cm246", "Cm247Base");
	h(88, "Cm246", "Cm247Base");
	
	l(89, "Np237", "Np236Oxide");
	h(90, "Np237", "Np236Oxide");
	l(91, "Am243", "Am242Oxide");
	h(92, "Am243", "Am242Oxide");
	l(93, "Cm246", "Cm243Oxide");
	h(94, "Cm246", "Cm243Oxide");
	l(95, "Cm246", "Cm245Oxide");
	h(96, "Cm246", "Cm245Oxide");
	l(97, "Cm246", "Cm247Oxide");
	h(98, "Cm246", "Cm247Oxide");
	
	// Fuel Cell Shapeless Recipes
	c(11, "LEU235");
	c(12, "HEU235");
	c(13, "LEP239");
	c(14, "HEP239");
	c(15, "MOX239");
	c(16, "TBU");
	c(17, "LEU233");
	c(18, "HEU233");
	c(19, "LEP241");
	c(20, "HEP241");
	c(21, "MOX241");
	c(77, "TBUOxide");
	
	c(59, "LEU235Oxide");
	c(60, "HEU235Oxide");
	c(61, "LEP239Oxide");
	c(62, "HEP239Oxide");
	c(63, "LEU233Oxide");
	c(64, "HEU233Oxide");
	c(65, "LEP241Oxide");
	c(66, "HEP241Oxide");
	
	c(99, "LEN236");
	c(100, "HEN236");
	c(101, "LEA242");
	c(102, "HEA242");
	c(103, "LEC243");
	c(104, "HEC243");
	c(105, "LEC245");
	c(106, "HEC245");
	c(107, "LEC247");
	c(108, "HEC247");
	
	c(109, "LEN236Oxide");
	c(110, "HEN236Oxide");
	c(111, "LEA242Oxide");
	c(112, "HEA242Oxide");
	c(113, "LEC243Oxide");
	c(114, "HEC243Oxide");
	c(115, "LEC245Oxide");
	c(116, "HEC245Oxide");
	c(117, "LEC247Oxide");
	c(118, "HEC247Oxide");

	// Upstream 2.19d Bk/Cf fuel flow: craft ordinary and carbide fuel pellets,
	// alloy the ordinary pellets when desired, then finish carbide pellets in
	// the Assembler to produce TRISO fuel. Oxide/nitride/ZA fuels remain direct.
	String[] addedFuelBases = {"LEB248", "HEB248", "LECf249", "HECf249", "LECf251", "HECf251"};
	String[] fertileActinides = {"Bk247", "Bk247", "Cf252", "Cf252", "Cf252", "Cf252"};
	String[] fissileActinides = {"Bk248", "Bk248", "Cf249", "Cf249", "Cf251", "Cf251"};
	int[] fertileAmounts = {8, 6, 8, 6, 8, 6};
	int[] fissileAmounts = {1, 3, 1, 3, 1, 3};
	String[] materialForms = {"Carbide", "Oxide", "Nitride", "ZA"};
	String[] fuelForms = {"", "Oxide", "Nitride", "ZA"};
	for (int fuel = 0; fuel < addedFuelBases.length; fuel++) {
		fissionFuelRecipe(213 + fuel, fertileActinides[fuel], fertileAmounts[fuel],
			fissileActinides[fuel], fissileAmounts[fuel]);
		fissionFuelRecipe(219 + fuel, fertileActinides[fuel] + "Carbide", fertileAmounts[fuel],
			fissileActinides[fuel] + "Carbide", fissileAmounts[fuel]);
		for (int form = 1; form < materialForms.length; form++) {
			int rawMeta = 159 + fuel * 3 + form - 1;
			fissionFuelRecipe(rawMeta, fertileActinides[fuel] + materialForms[form], fertileAmounts[fuel],
					fissileActinides[fuel] + materialForms[form], fissileAmounts[fuel]);
		}
		for (int form = 0; form < fuelForms.length; form++) {
			int cellMeta = form == 0 ? 147 + fuel : 177 + fuel * 3 + form - 1;
			c(cellMeta, addedFuelBases[fuel] + fuelForms[form]);
		}
	}
	addPebbleFuelPelletRecipes();
	
	c(41, "Li6");
	c(42, "Li7");
	c(43, "B10");
	c(44, "B11");
	
	// Other Shapeless Recipes
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.parts, 3, 4), new Object[] {Items.sugar, "dustLapis", Items.redstone}));
	
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.fishAndRicecake, 1), new Object[] {"itemCookedFish", NCItems.ricecake}));
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.fishALaFred, 1), new Object[] {"itemCookedFish", "dustSilica"}));
	
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.recordPractice, 1), new Object[] {"record", "ingotBoron"}));
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.recordArea51, 1), new Object[] {"record", "ingotTough"}));
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.recordNeighborhood, 1), new Object[] {"record", "universalReactant"}));
	//GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.recordJoe, 1), new Object[] {"record", "record"}));
	
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.material, 4, 22), new Object[] {new ItemStack(NCItems.parts, 1, 4), "dustCoal", "dustCoal", "dustLead", "dustLead", "dustSilver", "dustSilver", "dustIron", "dustIron"}));
	
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.material, 4, 7), new Object[] {new ItemStack(NCItems.parts, 1, 4), "dustCoal", "dustCoal", "ingotLead", "ingotLead", "ingotSilver", "ingotSilver", "ingotIron", "ingotIron"}));
	
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.fuel, 1, 45), new Object[] {"filledNCGasCell"}));
	
	GameRegistry.addShapelessRecipe(new ItemStack(NCItems.fuel, 1, 34), (new ItemStack (Items.water_bucket, 1)), (new ItemStack (NCItems.fuel, 1, 45)));
	
	GameRegistry.addShapelessRecipe(new ItemStack(NCBlocks.coolerBlock, 1), (new ItemStack (Items.redstone, 1)), (new ItemStack(NCItems.parts, 1, 4)), (new ItemStack (NCBlocks.emptyCoolerBlock, 1)));
	GameRegistry.addShapelessRecipe(new ItemStack(NCBlocks.waterCoolerBlock, 1), (new ItemStack (NCItems.fuel, 1, 34)), (new ItemStack (NCBlocks.emptyCoolerBlock, 1)));
	GameRegistry.addShapelessRecipe(new ItemStack(NCBlocks.waterCoolerBlock, 1), (new ItemStack (Items.water_bucket, 1)), (new ItemStack (NCBlocks.emptyCoolerBlock, 1)));
	
	GameRegistry.addShapelessRecipe(new ItemStack(NCBlocks.heliumCoolerBlock, 1), (new ItemStack (NCBlocks.emptyCoolerBlock, 1)), (new ItemStack (NCItems.fuel, 1, 75)), (new ItemStack (NCItems.fuel, 1, 75)), (new ItemStack (NCItems.fuel, 1, 75)), (new ItemStack (NCItems.fuel, 1, 75)));

	// Девять «продвинутых» реакторных охладителей 2.19d: пустой охладитель + материал
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.quartzCoolerBlock, 1), true, new Object[] {"DQD", "DCD", "DQD", 'C', new ItemStack(NCBlocks.emptyCoolerBlock, 1), 'Q', new ItemStack(Blocks.quartz_block, 1), 'D', "dustQuartz"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.goldCoolerBlock, 1), true, new Object[] {"GGG", "GCG", "GGG", 'C', new ItemStack(NCBlocks.emptyCoolerBlock, 1), 'G', "ingotGold"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.lapisCoolerBlock, 1), true, new Object[] {"BCB", 'C', new ItemStack(NCBlocks.emptyCoolerBlock, 1), 'B', "blockLapis"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.diamondCoolerBlock, 1), true, new Object[] {"DDD", "DCD", "DDD", 'C', new ItemStack(NCBlocks.emptyCoolerBlock, 1), 'D', "gemDiamond"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.ironCoolerBlock, 1), true, new Object[] {"III", "ICI", "III", 'C', new ItemStack(NCBlocks.emptyCoolerBlock, 1), 'I', "ingotIron"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.emeraldCoolerBlock, 1), true, new Object[] {"EEE", " C ", "EEE", 'C', new ItemStack(NCBlocks.emptyCoolerBlock, 1), 'E', "gemEmerald"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.copperCoolerBlock, 1), true, new Object[] {"III", "ICI", "III", 'C', new ItemStack(NCBlocks.emptyCoolerBlock, 1), 'I', "ingotCopper"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.tinCoolerBlock, 1), true, new Object[] {"TTT", "TCT", "TTT", 'C', new ItemStack(NCBlocks.emptyCoolerBlock, 1), 'T', "ingotTin"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.magnesiumCoolerBlock, 1), true, new Object[] {"MMM", "MCM", "MMM", 'C', new ItemStack(NCBlocks.emptyCoolerBlock, 1), 'M', "ingotMagnesium"}));

	// Выпечка и шоколад 2.19d
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.roastedCocoaBeans, 1), new Object[] {new ItemStack(Items.dye, 3, 3)}));
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.groundCocoaNibs, 2), new Object[] {new ItemStack(NCItems.roastedCocoaBeans, 1)}));
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.cocoaSolids, 1), new Object[] {new ItemStack(NCItems.groundCocoaNibs, 1)}));
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.cocoaButter, 1), new Object[] {new ItemStack(NCItems.groundCocoaNibs, 1)}));
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.flour, 2), new Object[] {"cropWheat"}));
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.gelatin, 1), new Object[] {new ItemStack(Items.bone, 1), new ItemStack(Items.sugar, 1)}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCItems.grahamCracker, 4), true, new Object[] {"WWW", 'W', new ItemStack(NCItems.flour, 1)}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCItems.marshmallow, 2), true, new Object[] {"GSG", 'G', new ItemStack(NCItems.gelatin, 1), 'S', new ItemStack(Items.sugar, 1)}));
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.smore, 1), new Object[] {new ItemStack(NCItems.grahamCracker, 1), new ItemStack(NCItems.marshmallow, 1), new ItemStack(Items.dye, 1, 3)}));
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.moreSmore, 1), new Object[] {new ItemStack(NCItems.smore, 1), new ItemStack(NCItems.marshmallow, 1)}));
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.fourSmore, 1), new Object[] {new ItemStack(NCItems.moreSmore, 1), new ItemStack(NCItems.marshmallow, 1)}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCItems.unsweetenedChocolate, 1), true, new Object[] {"CB", 'C', new ItemStack(NCItems.cocoaSolids, 1), 'B', new ItemStack(NCItems.cocoaButter, 1)}));
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.darkChocolate, 1), new Object[] {new ItemStack(NCItems.unsweetenedChocolate, 1), new ItemStack(Items.sugar, 1)}));
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.milkChocolate, 1), new Object[] {new ItemStack(NCItems.darkChocolate, 1), new ItemStack(Items.milk_bucket, 1)}));

	// --- пыль и самоцветы 2.19d ---
	// Новые металлы плавятся в слитки, как и остальная пыль мода.
	GameRegistry.addSmelting(new ItemStack(NCItems.material, 1, 132), new ItemStack(NCItems.material, 1, 128), 0.7F);
	GameRegistry.addSmelting(new ItemStack(NCItems.material, 1, 133), new ItemStack(NCItems.material, 1, 129), 0.7F);
	GameRegistry.addSmelting(new ItemStack(NCItems.material, 1, 134), new ItemStack(NCItems.material, 1, 130), 0.7F);
	GameRegistry.addSmelting(new ItemStack(NCItems.material, 1, 135), new ItemStack(NCItems.material, 1, 131), 0.7F);
	// Silica Reduction: use another mod's silicon ingot when registered;
	// otherwise retain NuclearCraft's local silicon item as the fallback.
	ArrayList<ItemStack> siliconIngots = OreDictionary.getOres("ingotSilicon");
	ItemStack siliconResult = new ItemStack(NCItems.material, 1, 141);
	if (siliconIngots != null && !siliconIngots.isEmpty() && siliconIngots.get(0) != null) {
		siliconResult = siliconIngots.get(0).copy();
		siliconResult.stackSize = 1;
	}
	GameRegistry.addSmelting(new ItemStack(NCItems.compound, 1, 12), siliconResult, 0F);
	// Barite Refining и термическое разложение сульфата аммония (2.19d).
	GameRegistry.addSmelting(new ItemStack(NCItems.material, 1, 152), new ItemStack(NCItems.compound, 1, 19), 0F);
	GameRegistry.addSmelting(new ItemStack(NCItems.compound, 1, 13), new ItemStack(NCItems.compound, 1, 14), 0F);
	// Пыль самоцветов: девять пылинок в порошок, порошок обратно в самоцвет.
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCItems.material, 1, 136), true, new Object[] {"DDD", "DDD", "DDD", 'D', new ItemStack(NCItems.material, 1, 142)}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCItems.material, 1, 137), true, new Object[] {"DDD", "DDD", "DDD", 'D', new ItemStack(NCItems.material, 1, 143)}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCItems.material, 1, 138), true, new Object[] {"DDD", "DDD", "DDD", 'D', new ItemStack(NCItems.material, 1, 144)}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCItems.material, 1, 139), true, new Object[] {"DDD", "DDD", "DDD", 'D', new ItemStack(NCItems.material, 1, 145)}));
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.material, 9, 142), new Object[] {new ItemStack(NCItems.material, 1, 136)}));
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.material, 9, 143), new Object[] {new ItemStack(NCItems.material, 1, 137)}));
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.material, 9, 144), new Object[] {new ItemStack(NCItems.material, 1, 138)}));
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.material, 9, 145), new Object[] {new ItemStack(NCItems.material, 1, 139)}));
	// Кремний получают из песка, нитрид и арсенид бора — из бора и его пыли.
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.material, 1, 141), new Object[] {new ItemStack(Blocks.sand, 2), "dustCoal"}));
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.material, 1, 139), new Object[] {"dustBoron", new ItemStack(NCItems.material, 1, 141)}));
	// Пыль камня Края — помол эндерняка
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.material, 2, 148), new Object[] {new ItemStack(Blocks.end_stone, 1), "dustCoal"}));
	
	// --- соединения 2.19d ---
	// Кальций-сульфат: пыль родохрозита (карбонат) и сера.
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.compound, 2, 0), new Object[] {new ItemStack(NCItems.material, 1, 149), "dustSulfur", "dustSulfur"}));
	// Кристаллическое связующее: кальций-сульфат, кремний и сера.
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.compound, 1, 1), new Object[] {new ItemStack(NCItems.compound, 2, 0), "dustSilicon", "dustSulfur"}));
	// Энергетическая смесь: красная пыль, светокамень и сера.
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.compound, 1, 2), new Object[] {"dustRedstone", "dustGlowstone", "dustSulfur"}));
	// Гидроксиды натрия и калия — кальций-сульфат с углём и водой.
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.compound, 2, 5), new Object[] {new ItemStack(NCItems.compound, 2, 0), "dustCoal", new ItemStack(NCItems.parts, 1, 7)}));
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.compound, 2, 6), new Object[] {new ItemStack(NCItems.compound, 2, 0), "dustCharcoal", new ItemStack(NCItems.parts, 1, 7)}));
	// Фториды натрия и калия — флюорит и соответствующий гидроксид.
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.compound, 2, 3), new Object[] {"gemFluorite", new ItemStack(NCItems.compound, 2, 5)}));
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.compound, 2, 4), new Object[] {"gemFluorite", new ItemStack(NCItems.compound, 2, 6)}));
	// Бура — флюорит и пыль бора.
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.compound, 2, 7), new Object[] {"gemFluorite", "dustBoron"}));
	// Пространственная смесь — эндер-жемчуг и энергетическая смесь.
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.compound, 1, 8), new Object[] {Items.ender_pearl, new ItemStack(NCItems.compound, 1, 2)}));
	// Углерод-марганцевая смесь — уголь и марганцевая пыль.
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.compound, 2, 9), new Object[] {"dustCoal", "dustManganese"}));
	// Алугентум — алюминий с марганцем.
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.compound, 2, 10), new Object[] {"dustAluminum", "dustManganese"}));
	
	// --- детали машин 2.19d ---
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCItems.parts, 1, 21), true, new Object[] {"PSP", "CBC", "PSP", 'P', "plateBasic", 'S', "ingotSteel", 'C', "dustCoal", 'B', new ItemStack(NCItems.parts, 1, 16)}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCItems.parts, 1, 22), true, new Object[] {"PSP", "CBC", "PSP", 'P', "plateAdvanced", 'S', "ingotSteel", 'C', "dustCoal", 'B', new ItemStack(NCItems.parts, 1, 16)}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCItems.parts, 1, 23), true, new Object[] {"PSP", "CBC", "PSP", 'P', "plateAdvanced", 'S', "ingotFerroboron", 'C', "dustCoal", 'B', new ItemStack(NCItems.parts, 1, 16)}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCItems.parts, 1, 24), true, new Object[] {"PAP", "ABA", "PAP", 'P', "plateAdvanced", 'A', "ingotSteel", 'B', new ItemStack(NCItems.parts, 1, 22)}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCItems.parts, 1, 25), true, new Object[] {"S S", " S ", "S S", 'S', "ingotSteel"}));
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.parts, 1, 26), new Object[] {"ingotSiliconCarbide", "ingotSiliconCarbide", "dustSilicon"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCItems.parts, 1, 27), true, new Object[] {"PAP", "ABA", "PAP", 'P', "plateReinforced", 'A', "ingotHSLASteel", 'B', "ingotZircaloy"}));
	
	// --- Серная кислота и сульфаты ---
	// Сера есть у нас пылью (dustSulphur/sulfurDust), поэтому цепочка
	// повторяет апстримную: сера + кислород -> диоксид, диоксид + кислород ->
	// триоксид, триоксид + вода -> серная кислота, кислота + оксид металла ->
	// раствор сульфата. Рецепты идут через вёдра: в 1.7.10 это обычная практика
	// для жидкостей без собственных машин-смесителей.
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.bucketSulfurDioxide, 1), new Object[] {"dustSulphur", new ItemStack(Items.gunpowder, 1)}));
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.bucketSulfurTrioxide, 1), new Object[] {new ItemStack(NCItems.bucketSulfurDioxide, 1), new ItemStack(Items.gunpowder, 2)}));
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.bucketSulfuricAcid, 1), new Object[] {new ItemStack(NCItems.bucketSulfurTrioxide, 1), new ItemStack(Items.water_bucket, 1)}));
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.bucketOleum, 1), new Object[] {new ItemStack(NCItems.bucketSulfuricAcid, 1), new ItemStack(NCItems.bucketSulfurTrioxide, 1)}));
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.bucketSulfuricAcid, 2), new Object[] {new ItemStack(NCItems.bucketOleum, 1), new ItemStack(Items.water_bucket, 1)}));
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.bucketHydrofluoricAcid, 1), new Object[] {"dustFluorite", new ItemStack(NCItems.bucketSulfuricAcid, 1)}));
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.bucketIronSulfate, 1), new Object[] {new ItemStack(NCItems.bucketSulfuricAcid, 1), "dustIron"}));
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.bucketCopperSulfate, 1), new Object[] {new ItemStack(NCItems.bucketSulfuricAcid, 1), "dustCopper"}));
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.bucketSodiumSulfate, 1), new Object[] {new ItemStack(NCItems.bucketSulfuricAcid, 1), "dustSalt"}));
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.bucketPotassiumSulfate, 1), new Object[] {new ItemStack(NCItems.bucketSulfuricAcid, 1), "dustSaltpeter"}));
	
	// --- чертёж конфигурации 2.19d ---
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCItems.configurationBlueprint, 1), true, new Object[] {"PPP", "PBP", "PPP", 'P', "plateBasic", 'B', new ItemStack(NCItems.parts, 1, 21)}));
	

	}
	
	/**
	 * Рецепты блоков, которые создаются ПОСЛЕ {@link #addRecipes()}.
	 *
	 * Турбина, солевой реактор, конденсатор, порт реактора, сфера реактора и
	 * электромагниты ускорителя регистрируются в конце {@code NCRegistry.register},
	 * потому что зависят от блоков теплообменника. Рецепты для них нельзя
	 * добавлять в {@link #addRecipes()}: на тот момент это ещё {@code null}, и
	 * Forge пишет «Dead crafting recipe with a missing output item», а после
	 * post-init такие рецепты выкидываются — крафт просто не работает.
	 *
	 * Вызывается из {@code NCRegistry.register} уже после регистрации блоков.
	 */
	public static void addLateRecipes() {
		// These blocks are registered near the end of NCRegistry.register().
		GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.pebbleFissionControllerIdle, 1), true,
			new Object[] {"PAP", "ACA", "PAP", 'P', "plateAdvanced", 'A', "ingotSteel", 'C', new ItemStack(NCItems.parts, 1, 24)}));
		GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.pebbleFissionChamber, 1), true,
			new Object[] {"IGI", "GCG", "IGI", 'I', "ingotTough", 'G', "ingotHardCarbon", 'C', new ItemStack(NCItems.material, 1, 0)}));
		GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.pebbleFissionCooler, 1, 0), true,
			new Object[] {"TCT", "GFG", "TCT", 'T', "ingotTin", 'C', "ingotCopper", 'G', "ingotGraphite", 'F', new ItemStack(NCItems.parts, 1, 6)}));
		addPebbleFissionCoolerVariants();

		// Compact fertile isotopes into dense blocks, and recover the same nine
		// isotope items when the block is unpacked.
		int[] fertileIsotopeMetas = {24, 88, 34, 94, 100, 150, 151};
		for (int i = 0; i < fertileIsotopeMetas.length; i++) {
			GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.fertileIsotope, 1, i), true,
				new Object[] {"XXX", "XXX", "XXX", 'X', new ItemStack(NCItems.material, 1, fertileIsotopeMetas[i])}));
			GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.material, 9, fertileIsotopeMetas[i]),
				new Object[] {new ItemStack(NCBlocks.fertileIsotope, 1, i)}));
		}

		// Heavy-water moderators are framed volumes of the existing heavy-water
		// fluid; the filled bucket returns as an empty bucket during crafting.
		GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCBlocks.heavyWaterModerator, 1),
			new Object[] {new ItemStack(NCItems.parts, 1, 25), NCItems.bucketHeavyWater}));

		// The upstream infuser uses 50 mB per ice block. Adapt that to the
		// bucket-only crafting API: one 1000 mB bucket yields twenty blocks.
		GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCBlocks.supercoldIce, 20),
			new Object[] {Blocks.ice, NCItems.bucketLiquidHelium}));
		GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCBlocks.supercoldIce, 20),
			new Object[] {Blocks.packed_ice, NCItems.bucketLiquidHelium}));

		// Прозрачный электромагнит сферы: стекло и стальной корпус вокруг магнита.
		GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.fusionElectromagnetTransparentIdle, 2), true, new Object[] {" G ", "GEG", " G ", 'G', new ItemStack(Blocks.glass, 1), 'E', new ItemStack(NCBlocks.electromagnetIdle, 1)}));
	
		// --- порт реактора и сфера термоядерного реактора 2.19d ---
		// Порт ставится в стенку корпуса: обшивка реактора плюс рама и труба.
		GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCBlocks.fissionPort, 2), new Object[] {new ItemStack(NCBlocks.reactorBlock, 1), "plateAdvanced"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.fusionCore, 1), true, new Object[] {"PEP", "EHE", "PEP", 'P', "plateElite", 'E', "ingotExtreme", 'H', "ingotHardCarbon"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.fusionDummySide, 4), true, new Object[] {"EE", "EE", 'E', "ingotExtreme"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.fusionDummyTop, 4), true, new Object[] {"EPE", "PEP", "EPE", 'E', "ingotExtreme", 'P', "plateElite"}));
	
		// --- электромагниты ускорителя 2.19d ---
		GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.acceleratorElectromagnetIdle, 4), true, new Object[] {"YCY", "CMC", "YCY", 'Y', "ingotYttrium", 'C', "ingotCopper", 'M', "ingotMagnesiumDiboride"}));
	
		// --- турбина 2.19d ---
		// Контроллер: рама, шасси и мотор — сердце турбины.
		GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.turbineIdle, 1), true, new Object[] {"PAP", "ACA", "PAP", 'P', "plateAdvanced", 'A', "ingotSteel", 'C', new ItemStack(NCItems.parts, 1, 24)}));
		GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.turbineFrame, 4), true, new Object[] {"SS", "SS", 'S', "ingotSteel"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.turbineWall, 8), true, new Object[] {"PPP", "PIP", "PPP", 'P', "plateBasic", 'I', "ingotSteel"}));
		GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCBlocks.turbineGlass, 4), new Object[] {new ItemStack(Blocks.glass, 4), "ingotHardCarbon"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.turbineInlet, 2), true, new Object[] {"I I", " F ", "I I", 'I', "ingotSteel", 'F', new ItemStack(NCBlocks.turbineFrame, 1)}));
		GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.turbineOutlet, 2), true, new Object[] {"IFI", "F F", "IFI", 'I', "ingotSteel", 'F', new ItemStack(NCBlocks.turbineFrame, 1)}));
		// Вал ротора, подшипник и статор — из стали и деталей машин.
		GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.turbineRotorShaft, 4), true, new Object[] {"S", "S", "S", 'S', "ingotSteel"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.turbineRotorBearing, 2), true, new Object[] {"SAS", "A A", "SAS", 'S', "ingotSteel", 'A', new ItemStack(NCItems.parts, 1, 21)}));
		GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.turbineRotorStator, 2), true, new Object[] {"SSS", " A ", "SSS", 'S', "ingotSteel", 'A', new ItemStack(NCItems.parts, 1, 23)}));
		// Лопасти: сталь, экстремальный сплав и SiC-SiC.
		GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.turbineRotorBlades, 1, 0), true, new Object[] {"SPS", "P P", "SPS", 'S', "ingotSteel", 'P', "plateAdvanced"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.turbineRotorBlades, 1, 1), true, new Object[] {"SPS", "P P", "SPS", 'S', "ingotExtreme", 'P', "plateElite"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.turbineRotorBlades, 1, 2), true, new Object[] {"SPS", "P P", "SPS", 'S', "ingotSiCSiCCMC", 'P', "plateElite"}));
		// Катушки динамо: шесть металлов.
		String[] coilMetals = {"Magnesium", "Beryllium", "Aluminum", "Gold", "Copper", "Silver"};
		for (int i = 0; i < coilMetals.length; i++) {
			GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.turbineDynamoCoil, 2, i), true, new Object[] {"WWW", "W W", "WWW", 'W', "ingot" + coilMetals[i]}));
	}
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.turbineCoilConnector, 4), true, new Object[] {"CCC", "C C", "CCC", 'C', "ingotCopper"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.turbineComputerPort, 1), true, new Object[] {"PCP", "CMC", "PCP", 'P', "plateAdvanced", 'C', new ItemStack(NCItems.parts, 1, 18), 'M', "motor"}));
	
	// --- солевой реактор 2.19d ---
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.saltFissionControllerIdle, 1), true, new Object[] {"PAP", "ACA", "PAP", 'P', "plateAdvanced", 'A', "ingotZircaloy", 'C', new ItemStack(NCItems.parts, 1, 24)}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.saltFissionFrame, 4), true, new Object[] {"ZZ", "ZZ", 'Z', "ingotZircaloy"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.saltFissionWall, 8), true, new Object[] {"PPP", "PZP", "PPP", 'P', "plateBasic", 'Z', "ingotZircaloy"}));
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCBlocks.saltFissionGlass, 4), new Object[] {new ItemStack(Blocks.glass, 4), "ingotZircaloy"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.saltFissionBeam, 4), true, new Object[] {"Z", "Z", "Z", 'Z', "ingotZircaloy"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.saltFissionVessel, 1), true, new Object[] {"ZPZ", "P P", "ZPZ", 'Z', "ingotZircaloy", 'P', "plateElite"}));
	// Варианты рецептов 2.19d: корпус контроллера и сосуд используют
	// цирконий-молибден и стальную раму; старые рецепты выше оставлены
	// доступными, чтобы не ломать уже привычный путь крафта.
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.saltFissionControllerIdle, 1), true, new Object[] {"PMP", "EFE", "PMP", 'P', "plateElite", 'M', "ingotZirconiumMolybdenum", 'E', "ingotExtreme", 'F', "steelFrame"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.saltFissionVessel, 4), true, new Object[] {"PMP", "ZFZ", "PMP", 'P', "plateElite", 'M', "ingotZirconiumMolybdenum", 'Z', "ingotZircaloy", 'F', "steelFrame"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.saltFissionModerator, 4), true, new Object[] {"ZGZ", "GGG", "ZGZ", 'Z', "ingotZircaloy", 'G', "ingotGraphite"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.saltFissionHeater, 2), true, new Object[] {"PZP", "ZHZ", "PZP", 'P', "plateAdvanced", 'Z', "ingotZircaloy", 'H', "ingotHSLASteel"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.saltFissionDistributor, 1), true, new Object[] {"ZPZ", "PMP", "ZPZ", 'Z', "ingotZircaloy", 'P', "plateAdvanced", 'M', "motor"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.saltFissionRetriever, 1), true, new Object[] {"ZPZ", "PMP", "ZPZ", 'Z', "ingotZircaloy", 'P', "plateAdvanced", 'M', "servo"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.saltFissionVent, 2), true, new Object[] {"Z Z", "Z Z", 'Z', "ingotZircaloy"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.saltFissionRedstonePort, 1), true, new Object[] {"ZRZ", "R R", "ZRZ", 'Z', "ingotZircaloy", 'R', "dustRedstone"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.saltFissionComputerPort, 1), true, new Object[] {"PCP", "CMC", "PCP", 'P', "plateAdvanced", 'C', new ItemStack(NCItems.parts, 1, 18), 'M', "actuator"}));

	// --- твёрдотопливный реактор деления ---
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.solidFissionControllerIdle, 1), true, new Object[] {"PAP", "ACA", "PAP", 'P', "plateAdvanced", 'A', "ingotSteel", 'C', new ItemStack(NCItems.parts, 1, 24)}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.solidFissionFrame, 4), true, new Object[] {"SS", "SS", 'S', "ingotSteel"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.solidFissionWall, 8), true, new Object[] {"PPP", "PIP", "PPP", 'P', "plateBasic", 'I', "ingotSteel"}));
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCBlocks.solidFissionGlass, 4), new Object[] {new ItemStack(Blocks.glass, 4), "ingotHardCarbon"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.solidFissionPort, 1), true, new Object[] {"PCP", "CMC", "PCP", 'P', "plateAdvanced", 'C', new ItemStack(NCItems.parts, 1, 18), 'M', "actuator"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.solidFissionSource, 1, 0), true, new Object[] {" P ", "RGR", " P ", 'P', "plateBasic", 'R', "dustRedstone", 'G', "ingotGraphite"}));
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCBlocks.solidFissionSource, 1, 1), new Object[] {new ItemStack(NCBlocks.solidFissionSource, 1, 0), "ingotGold"}));
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCBlocks.solidFissionSource, 1, 2), new Object[] {new ItemStack(NCBlocks.solidFissionSource, 1, 1), "ingotTough"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.solidFissionReflector, 1, 0), true, new Object[] {"BGB", "GSG", "BGB", 'B', "ingotBeryllium", 'G', "ingotGraphite", 'S', "ingotSteel"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.solidFissionReflector, 1, 1), true, new Object[] {"LSL", "S S", "LSL", 'L', "ingotLead", 'S', "ingotSteel"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.solidFissionShield, 4, 0), true,
		new Object[] {"PBP", "SFS", "PBP", 'P', "plateBasic", 'B', "ingotBoron", 'S', "ingotSilver", 'F', "steelFrame"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.solidFissionShield, 4, 1), true,
		new Object[] {"PGP", "SFS", "PGP", 'P', "plateBasic", 'G', "ingotGadolinium", 'S', "ingotSamarium", 'F', "steelFrame"}));
	for (int code = 0; code < nc.crafting.multiblock.SolidFissionRecipes.cellVariantCount(); code++) {
		nc.crafting.multiblock.SolidFissionRecipes.FuelInfo fuel = nc.crafting.multiblock.SolidFissionRecipes.fuelInfo(code);
		GameRegistry.addRecipe(new ShapelessOreRecipe(solidFissionCellStack(code),
				new Object[] {new ItemStack(NCItems.fuel, 1, fuel.cellMeta)}));
	}

	// --- конденсатор 2.19d ---
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.heatExchangerComputerPort, 1), true, new Object[] {"III", "ICI", "III", 'I', "ingotSteel", 'C', "circuitBasic"}));
	// Корпус конденсатора: рама, стена, стекло и компьютерный порт.
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.condenserControllerIdle, 1), true, new Object[] {"PFP", "FCF", "PFP", 'P', "plateAdvanced", 'F', new ItemStack(NCBlocks.heatExchangerFrame, 1), 'C', "circuitAdvanced"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.condenserFrame, 4), true, new Object[] {"ISI", "SIS", "ISI", 'I', "ingotSteel", 'S', "ingotHardCarbon"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.condenserWall, 4), true, new Object[] {"II", "II", 'I', "ingotSteel"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.condenserGlass, 4), true, new Object[] {"IW", "WI", 'I', "ingotSteel", 'W', new ItemStack(Blocks.glass, 1)}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.condenserComputerPort, 1), true, new Object[] {"III", "ICI", "III", 'I', "ingotSteel", 'C', "circuitBasic"}));
	
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCBlocks.condenserTubeCopper, 1), new Object[] {new ItemStack(NCBlocks.heatExchangerTube, 1, 0), new ItemStack(Blocks.glass, 2)}));
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCBlocks.condenserTubeHardCarbon, 1), new Object[] {new ItemStack(NCBlocks.heatExchangerTube, 1, 1), new ItemStack(Blocks.glass, 2)}));
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCBlocks.condenserTubeThermoconducting, 1), new Object[] {new ItemStack(NCBlocks.heatExchangerTube, 1, 2), new ItemStack(Blocks.glass, 2)}));
	
	// Термопроводящая керамика и корпус теплообменника 2.19d
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.alloy, 2, 0), new Object[] {"ingotTough", "ingotHardCarbon"}));
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.alloy, 1, 1), new Object[] {new ItemStack(Blocks.sand, 4), "ingotGraphite"}));
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.alloy, 2, 2), new Object[] {new ItemStack(NCItems.alloy, 2, 1), "ingotThermoconducting"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.heatExchangerFrame, 4), true, new Object[] {"PP", "PP", 'P', "plateAdvanced"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.heatExchangerWall, 8), true, new Object[] {"PPP", "PIP", "PPP", 'P', "plateBasic", 'I', "ingotIron"}));
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCBlocks.heatExchangerGlass, 4), new Object[] {new ItemStack(Blocks.glass, 4), "ingotSiliconCarbide"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.heatExchangerVent, 2), true, new Object[] {"I I", " F ", "I I", 'I', "ingotIron", 'F', new ItemStack(NCBlocks.heatExchangerFrame, 1)}));
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCBlocks.heatExchangerTube, 3, 0), new Object[] {"ingotCopper", "ingotCopper"}));
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCBlocks.heatExchangerTube, 3, 1), new Object[] {"ingotHardCarbon", "ingotHardCarbon"}));
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCBlocks.heatExchangerTube, 3, 2), new Object[] {"ingotThermoconducting", "ingotThermoconducting"}));
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCBlocks.heatExchangerCondenserTube, 1, 0), new Object[] {new ItemStack(NCBlocks.heatExchangerTube, 1, 0), new ItemStack(Blocks.glass, 2)}));
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCBlocks.heatExchangerCondenserTube, 1, 1), new Object[] {new ItemStack(NCBlocks.heatExchangerTube, 1, 1), new ItemStack(Blocks.glass, 2)}));
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCBlocks.heatExchangerCondenserTube, 1, 2), new Object[] {new ItemStack(NCBlocks.heatExchangerTube, 1, 2), new ItemStack(Blocks.glass, 2)}));

	// Репроцессор отработавшего топлива и экстрактор 2.19d
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.fuelReprocessorIdle, 1), true, new Object[] {"PMP", "MCM", "PSP", 'P', "plateAdvanced", 'M', "motor", 'C', "chassis", 'S', "servo"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.extractorIdle, 1), true, new Object[] {"PMP", "BCB", "PSP", 'P', "plateBasic", 'M', "ingotMagnesium", 'B', Items.bucket, 'C', "chassis", 'S', "servo"}));
	// Прозрачная обшивка камеры: обшивка + стекло
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCBlocks.reactorCasingTransparent, 1), new Object[] {new ItemStack(NCBlocks.reactorBlock, 1), "blockGlass"}));

	// Сверхпроводящий охладитель электромагнита: олово, лёд и электромагнит
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.electromagnetSupercoolerIdle, 1), true, new Object[] {"TIT", "IEI", "TIT", 'T', "ingotTin", 'I', new ItemStack(NCBlocks.blockIce, 1), 'E', new ItemStack(NCBlocks.electromagnetIdle, 1)}));

	// Блоки обеднённого топлива: девять осколков сжимаются в блок (как в 2.19d)
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.blockDepletedThorium, 1), true, new Object[] {"AAA", "AAA", "AAA", 'A', new ItemStack(NCItems.material, 1, 40)}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.blockDepletedUranium, 1), true, new Object[] {"AAA", "AAA", "AAA", 'A', new ItemStack(NCItems.material, 1, 24)}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.blockDepletedNeptunium, 1), true, new Object[] {"AAA", "AAA", "AAA", 'A', new ItemStack(NCItems.material, 1, 88)}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.blockDepletedPlutonium, 1), true, new Object[] {"AAA", "AAA", "AAA", 'A', new ItemStack(NCItems.material, 1, 34)}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.blockDepletedAmericium, 1), true, new Object[] {"AAA", "AAA", "AAA", 'A', new ItemStack(NCItems.material, 1, 94)}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.blockDepletedCurium, 1), true, new Object[] {"AAA", "AAA", "AAA", 'A', new ItemStack(NCItems.material, 1, 100)}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.blockDepletedBerkelium, 1), true, new Object[] {"AAA", "AAA", "AAA", 'A', new ItemStack(NCItems.material, 1, 102)}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.blockDepletedCalifornium, 1), true, new Object[] {"AAA", "AAA", "AAA", 'A', new ItemStack(NCItems.material, 1, 122)}));
	// Обратная разборка обеднённых блоков на осколки
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.material, 9, 40), new Object[] {new ItemStack(NCBlocks.blockDepletedThorium, 1)}));
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.material, 9, 24), new Object[] {new ItemStack(NCBlocks.blockDepletedUranium, 1)}));
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.material, 9, 88), new Object[] {new ItemStack(NCBlocks.blockDepletedNeptunium, 1)}));
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.material, 9, 34), new Object[] {new ItemStack(NCBlocks.blockDepletedPlutonium, 1)}));
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.material, 9, 94), new Object[] {new ItemStack(NCBlocks.blockDepletedAmericium, 1)}));
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.material, 9, 100), new Object[] {new ItemStack(NCBlocks.blockDepletedCurium, 1)}));
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.material, 9, 102), new Object[] {new ItemStack(NCBlocks.blockDepletedBerkelium, 1)}));
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.material, 9, 122), new Object[] {new ItemStack(NCBlocks.blockDepletedCalifornium, 1)}));
	// Разборка блоков новых металлов: блок -> девять слитков
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.material, 9, 128), new Object[] {new ItemStack(NCBlocks.blockBlock, 1, 11)}));
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.material, 9, 129), new Object[] {new ItemStack(NCBlocks.blockBlock, 1, 12)}));
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.material, 9, 130), new Object[] {new ItemStack(NCBlocks.blockBlock, 1, 13)}));
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.material, 9, 131), new Object[] {new ItemStack(NCBlocks.blockBlock, 1, 14)}));
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.material, 9, 162), new Object[] {new ItemStack(NCBlocks.rareEarthBlock, 1, 0)}));
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.material, 9, 163), new Object[] {new ItemStack(NCBlocks.rareEarthBlock, 1, 1)}));

	// Дверь и люк реактора: шесть блоков обшивки
	// Дверь — это не блок, а предмет-установщик: у него нет getItemFromBlock,
	// поэтому в рецепт кладётся сам предмет (см. ItemBlockReactorDoor).
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(nc.itemblock.reactor.ItemBlockReactorDoor.instance, 1), true, new Object[] {"CC", "CC", "CC", 'C', new ItemStack(NCBlocks.reactorBlock, 1)}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.reactorTrapdoor, 2), true, new Object[] {"CCC", "CCC", 'C', new ItemStack(NCBlocks.reactorBlock, 1)}));

	// Одноблочные механизмы 2.19d
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.buffer, 1), true, new Object[] {"PSP", "BHB", "PSP", 'S', "plateTin", 'P', "plateBasic", 'H', Blocks.hopper, 'B', Items.bucket}));
	// Connected distributor: the three ports convert shapelessly, as upstream.
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.distributorBuffer, 8), true, new Object[] {"PSP", "BHB", "PSP", 'S', "solenoidCopper", 'P', "plateBasic", 'H', Blocks.hopper, 'B', Items.bucket}));
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCBlocks.distributorBuffer, 1), NCBlocks.distributorOutlet));
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCBlocks.distributorInlet, 1), NCBlocks.distributorBuffer));
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCBlocks.distributorOutlet, 1), NCBlocks.distributorInlet));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.activeCooler, 1), true, new Object[] {"PSP", "BCB", "PSP", 'S', "ingotTin", 'P', "plateBasic", 'C', Items.cauldron, 'B', "ingotCopper"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.machineInterface, 1), true, new Object[] {"PSP", "PCP", "PSP", 'S', "plateTin", 'P', "plateBasic", 'C', Blocks.hopper}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.bin, 1), true, new Object[] {"PSP", "PCP", "PSP", 'S', "ingotTough", 'P', "plateBasic", 'C', Blocks.hopper}));

	// Сборщик азота: особая воронка с фильтром
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.nitrogenCollector, 1), true, new Object[] {"PSP", "PCP", "PSP", 'S', "plateTin", 'P', "plateBasic", 'C', Items.cauldron}));

	
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.material, 2, 79), new Object[] {"dustGraphite", "dustDiamond"}));
	// Радвей: лекарство от облучения
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCItems.radaway, 2), true, new Object[] {"ABA", "BCB", "ABA", 'A', "dustCoal", 'B', "dustTinyLead", 'C', new ItemStack(NCItems.fuel, 1, 34)}));
	// Счётчик Гейгера: корпус из олова, сердце — красная пыль, экран — стекло
	// Радвей замедленного действия 2.19d: обычный радвей плюс сахар
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.radawaySlow, 2), new Object[] {NCItems.radaway, Items.sugar, Items.sugar}));
	// Литий-ионный элемент 2.19d — из лития и оксида литий-марганца
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.lithiumIonCell, 1), new Object[] {"ingotLithium", "ingotLithiumManganeseDioxide", "dustGraphite"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCItems.geiger, 1), true, new Object[] {"AAA", "BCB", "AAA", 'A', "plateTin", 'B', "dustRedstone", 'C', "blockGlass"}));
	// Рад-X: таблетки на основе угольной пыли и олова
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.radX, 2), new Object[] {"dustCoal", "dustTin", new ItemStack(NCItems.fuel, 1, 34)}));
	// Блок-счётчик: датчик из предмета-счётчика и корпуса
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.geigerBlock, 1), true, new Object[] {"AAA", "BCB", "AAA", 'A', "plateTin", 'B', new ItemStack(NCItems.geiger, 1), 'C', "dustRedstone"}));
	// Скруббер: корпус из стальных пластин и вентилятор-фильтр
	
	// Процессоры 2.19d: общий каркас RF-машины + тематический компонент
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.centrifugeIdle, 1), true, new Object[] {"ABA", "BCB", "ABA", 'A', "plateSteel", 'B', "dustGraphite", 'C', new ItemStack(NCItems.parts, 1, 6)}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.chemicalReactorIdle, 1), true, new Object[] {"ABA", "BCB", "ABA", 'A', "plateSteel", 'B', "blockGlass", 'C', new ItemStack(NCItems.parts, 1, 6)}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.saltMixerIdle, 1), true, new Object[] {"ABA", "BCB", "ABA", 'A', "plateLead", 'B', "dustSalt", 'C', new ItemStack(NCItems.parts, 1, 6)}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.supercoolerProcessorIdle, 1), true, new Object[] {"ABA", "BCB", "ABA", 'A', "plateTin", 'B', new ItemStack(Blocks.ice, 1), 'C', new ItemStack(NCItems.parts, 1, 6)}));
	// Enricher recipe adapted from the 1.12.2o crafting recipe.
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.enricherIdle, 1), true,
		new Object[] {"PHP", "LCL", "PMP", 'C', "chassis", 'P', "plateAdvanced", 'L', "gemLapis", 'M', "motor", 'H', Blocks.hopper}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.ingotFormerIdle, 1), true, new Object[] {"ABA", "BCB", "ABA", 'A', "plateSteel", 'B', "ingotGraphite", 'C', new ItemStack(NCItems.parts, 1, 6)}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.scrubber, 1), true, new Object[] {"ABA", "BCB", "ABA", 'A', "plateSteel", 'B', "dustCoal", 'C', new ItemStack(NCItems.geiger, 1)}));
	
	// Химзащита: бор — штаны и ботинки, свинец — шлем и нагрудник
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCItems.hazmatHelm, 1), true, new Object[] {"AAA", "ABA", 'A', "plateLead", 'B', "blockGlass"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCItems.hazmatChest, 1), true, new Object[] {"A A", "ABA", "AAA", 'A', "plateLead", 'B', new ItemStack(NCItems.geiger, 1)}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCItems.hazmatLegs, 1), true, new Object[] {"AAA", "A A", "A A", 'A', "plateLead"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCItems.hazmatBoots, 1), true, new Object[] {"A A", "A A", 'A', "plateLead"}));
	// Значок радиации
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCItems.radiationBadge, 1), true, new Object[] {" A ", "ABA", " A ", 'A', "plateTin", 'B', "dustBoron"}));
	// Экраны защиты: лёгкий -> средний -> тяжёлый
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCItems.radShielding, 1, 0), true, new Object[] {"AA", "AA", 'A', "plateLead"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCItems.radShielding, 1, 1), true, new Object[] {"AA", "AA", 'A', "ingotBoron"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCItems.radShielding, 1, 2), true, new Object[] {"AB", "BA", 'A', "ingotBoron", 'B', "plateLead"}));
	// Дистиллер: контроллер, корпус и тарелки — как остальные мультиблоки мода.
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.distillerControllerIdle), true, new Object[] {"ABA", "BCB", "ADA", 'A', "plateIron", 'B', "plateReinforced", 'C', new ItemStack(NCBlocks.machineBlock), 'D', "blockCopper"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.distillerFrame, 8), true, new Object[] {"AAA", "ABA", "AAA", 'A', "plateLead", 'B', new ItemStack(NCItems.parts, 1, 3)}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.distillerWall, 8), true, new Object[] {"AAA", "ABA", "AAA", 'A', "plateLead", 'B', "plateIron"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.distillerGlass, 4), true, new Object[] {"A A", " B ", 'A', Blocks.glass, 'B', "plateLead"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.distillerTray, 2), true, new Object[] {"AA", "BB", 'A', "plateBoron", 'B', "plateLead"}));
	// Мультиблок-электролизёр: контроллер, корпус и электроды.
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.electrolyserControllerIdle), true, new Object[] {"ABA", "BCB", "ADA", 'A', "plateIron", 'B', "plateReinforced", 'C', new ItemStack(NCBlocks.machineBlock), 'D', "ingotGold"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.electrolyserFrame, 8), true, new Object[] {"AAA", "ABA", "AAA", 'A', "plateLead", 'B', new ItemStack(NCItems.parts, 1, 3)}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.electrolyserWall, 8), true, new Object[] {"AAA", "ABA", "AAA", 'A', "plateLead", 'B', "plateIron"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.electrolyserGlass, 4), true, new Object[] {"A A", " B ", 'A', Blocks.glass, 'B', "plateLead"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.electrolyserElectrode, 2), true, new Object[] {"AAA", "BBB", 'A', "ingotGraphite", 'B', "plateLead"}));
	// Мультиблок-сборщик: контроллер, корпус и ядра.
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.assemblerMultiblockControllerIdle), true, new Object[] {"ABA", "BCB", "ADA", 'A', "plateIron", 'B', "plateReinforced", 'C', new ItemStack(NCBlocks.machineBlock), 'D', new ItemStack(NCItems.parts, 1, 0)}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.assemblerMultiblockFrame, 8), true, new Object[] {"AAA", "ABA", "AAA", 'A', "plateLead", 'B', new ItemStack(NCItems.parts, 1, 3)}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.assemblerMultiblockWall, 8), true, new Object[] {"AAA", "ABA", "AAA", 'A', "plateLead", 'B', "plateIron"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.assemblerMultiblockGlass, 4), true, new Object[] {"A A", " B ", 'A', Blocks.glass, 'B', "plateLead"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.assemblerMultiblockCore, 2), true, new Object[] {"AAA", "ABA", "AAA", 'A', "ingotGraphite", 'B', "ingotGold"}));
	// Мультиблок-энергохранилище: контроллер, корпус и ячейки.
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.storageMultiblockControllerIdle), true, new Object[] {"ABA", "BCB", "ADA", 'A', "plateIron", 'B', "plateReinforced", 'C', new ItemStack(NCBlocks.machineBlock), 'D', new ItemStack(NCBlocks.lithiumIonBatteryBlock)}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.storageMultiblockFrame, 8), true, new Object[] {"AAA", "ABA", "AAA", 'A', "plateLead", 'B', new ItemStack(NCItems.parts, 1, 3)}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.storageMultiblockWall, 8), true, new Object[] {"AAA", "ABA", "AAA", 'A', "plateLead", 'B', "plateIron"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.storageMultiblockGlass, 4), true, new Object[] {"A A", " B ", 'A', Blocks.glass, 'B', "plateLead"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.storageMultiblockCell, 1), true, new Object[] {"AAA", "ABA", "AAA", 'A', "ingotGold", 'B', new ItemStack(NCBlocks.lithiumIonBatteryBlock)}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.storageMultiblockCellAdvanced, 1), true, new Object[] {"AAA", "ABA", "AAA", 'A', "ingotGold", 'B', new ItemStack(NCBlocks.storageMultiblockCell)}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.storageMultiblockCellElite, 1), true, new Object[] {"AAA", "ABA", "AAA", 'A', "ingotLeadPlatinum", 'B', new ItemStack(NCBlocks.storageMultiblockCellAdvanced)}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.storageMultiblockCellUltimate, 1), true, new Object[] {"AAA", "ABA", "AAA", 'A', "ingotUranium", 'B', new ItemStack(NCBlocks.storageMultiblockCellElite)}));
	// Мультиблок РИТЭГ: контроллер, корпус и генераторы.
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.rtgMultiblockControllerIdle), true, new Object[] {"ABA", "BCB", "ADA", 'A', "plateIron", 'B', "plateReinforced", 'C', new ItemStack(NCBlocks.machineBlock), 'D', new ItemStack(NCBlocks.RTG)}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.rtgMultiblockFrame, 8), true, new Object[] {"AAA", "ABA", "AAA", 'A', "plateLead", 'B', new ItemStack(NCItems.parts, 1, 3)}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.rtgMultiblockWall, 8), true, new Object[] {"AAA", "ABA", "AAA", 'A', "plateLead", 'B', "plateIron"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.rtgMultiblockGlass, 4), true, new Object[] {"A A", " B ", 'A', Blocks.glass, 'B', "plateLead"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.rtgMultiblockRtgs, 1), true, new Object[] {"AAA", "ABA", "AAA", 'A', "plateLead", 'B', new ItemStack(NCBlocks.RTG)}));
	// Мультиблок-батарея: контроллер, корпус и ячейки.
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.batteryMultiblockControllerIdle), true, new Object[] {"ABA", "BCB", "ADA", 'A', "plateIron", 'B', "plateReinforced", 'C', new ItemStack(NCBlocks.machineBlock), 'D', new ItemStack(NCBlocks.lithiumIonBatteryBlockDU)}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.batteryMultiblockFrame, 8), true, new Object[] {"AAA", "ABA", "AAA", 'A', "plateLead", 'B', new ItemStack(NCItems.parts, 1, 3)}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.batteryMultiblockWall, 8), true, new Object[] {"AAA", "ABA", "AAA", 'A', "plateLead", 'B', "plateIron"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.batteryMultiblockGlass, 4), true, new Object[] {"A A", " B ", 'A', Blocks.glass, 'B', "plateLead"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.batteryMultiblockCell, 1), true, new Object[] {"AAA", "ABA", "AAA", 'A', "ingotGold", 'B', new ItemStack(NCBlocks.lithiumIonBatteryBlockAdvanced)}));
	// Мультиблок-пул распада: контроллер, корпус и ячейки.
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.decayPoolMultiblockControllerIdle), true, new Object[] {"ABA", "BCB", "ADA", 'A', "plateIron", 'B', "plateReinforced", 'C', new ItemStack(NCBlocks.machineBlock), 'D', new ItemStack(NCBlocks.decayGeneratorIdle)}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.decayPoolMultiblockFrame, 8), true, new Object[] {"AAA", "ABA", "AAA", 'A', "plateLead", 'B', new ItemStack(NCItems.parts, 1, 3)}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.decayPoolMultiblockWall, 8), true, new Object[] {"AAA", "ABA", "AAA", 'A', "plateLead", 'B', "plateIron"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.decayPoolMultiblockGlass, 4), true, new Object[] {"A A", " B ", 'A', Blocks.glass, 'B', "plateLead"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.decayPoolMultiblockCell, 1), true, new Object[] {"AAA", "ABA", "AAA", 'A', "plateLead", 'B', "ingotThorium"}));
	// Порты больших машин: энергия, жидкость, предметы, редстоун.
	for (int meta = 0; meta < 5; meta++) {
		Object middle = meta == 0 ? "ingotGold" : meta == 1 ? "plateLead" : meta == 2 ? "plateIron" : meta == 3 ? "dustRedstone" : new ItemStack(NCItems.parts, 1, 18);
		GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.distillerPort, 1, meta), true, new Object[] {"ABA", "BCB", "ABA", 'A', "plateLead", 'B', "plateIron", 'C', middle}));
		GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.electrolyserPort, 1, meta), true, new Object[] {"ABA", "BCB", "ABA", 'A', "plateLead", 'B', "plateIron", 'C', middle}));
		GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.assemblerMultiblockPort, 1, meta), true, new Object[] {"ABA", "BCB", "ABA", 'A', "plateLead", 'B', "plateIron", 'C', middle}));
		GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.decayPoolMultiblockPort, 1, meta), true, new Object[] {"ABA", "BCB", "ABA", 'A', "plateLead", 'B', "plateIron", 'C', middle}));
		GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.infiltratorPort, 1, meta), true, new Object[] {"ABA", "BCB", "ABA", 'A', "plateLead", 'B', "plateIron", 'C', middle}));
	}
	// Мультиблок-инфильтратор: контроллер, корпус, камеры давления и нагреватели.
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.infiltratorControllerIdle), true, new Object[] {"ABA", "BCB", "ADA", 'A', "plateIron", 'B', "plateReinforced", 'C', new ItemStack(NCBlocks.machineBlock), 'D', new ItemStack(NCItems.parts, 1, 20)}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.infiltratorFrame, 8), true, new Object[] {"AAA", "ABA", "AAA", 'A', "plateLead", 'B', new ItemStack(NCItems.parts, 1, 3)}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.infiltratorWall, 8), true, new Object[] {"AAA", "ABA", "AAA", 'A', "plateLead", 'B', "plateIron"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.infiltratorGlass, 4), true, new Object[] {"A A", " B ", 'A', Blocks.glass, 'B', "plateLead"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.infiltratorPressureChamber, 1), true, new Object[] {"AAA", "ABA", "AAA", 'A', "plateLead", 'B', "ingotSteel"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.infiltratorHeatingUnit, 1), true, new Object[] {"A A", "ABA", "A A", 'A', "ingotCopper", 'B', "dustRedstone"}));
	// Диафрагмы: стальная, полиэфирсульфоновая (пластик) и цирфоновая (цирконий).
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.machineDiaphragmSinteredSteel, 2), true, new Object[] {"AAA", "ABA", "AAA", 'A', "ingotSteel", 'B', "dustHardCarbon"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.machineDiaphragmPolyethersulfone, 2), true, new Object[] {"AAA", "ABA", "AAA", 'A', new ItemStack(NCItems.parts, 1, 20), 'B', "dustSulfur"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.machineDiaphragmZirfon, 2), true, new Object[] {"AAA", "ABA", "AAA", 'A', "ingotZircaloy", 'B', new ItemStack(NCItems.parts, 1, 20)}));
	// Ситовые сборки: сталь, фторопласт и хастеллой.
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.machineSieveAssemblySteel, 2), true, new Object[] {"ABA", "BAB", "ABA", 'A', "ingotSteel", 'B', new ItemStack(NCItems.parts, 1, 10)}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.machineSieveAssemblyPolytetrafluoroethene, 2), true, new Object[] {"ABA", "BAB", "ABA", 'A', new ItemStack(NCItems.parts, 1, 20), 'B', "dustFluorite"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.machineSieveAssemblyHastelloy, 2), true, new Object[] {"ABA", "BAB", "ABA", 'A', "ingotHSLASteel", 'B', "ingotNickel"}));

	// Катоды и аноды большого электролизёра: апстримные материалы из
	// machine_cathode_efficiency (Iron, Nickel, Molybdenum, Cobalt, Platinum,
	// Palladium) и machine_anode_efficiency (CopperOxide, TinOxide,
	// NickelOxide, CobaltOxide, RutheniumOxide, IridiumOxide). В порте по три
	// ступени из того, что есть: железо/сталь/цирконий и медь/олово/оловянная
	// бронза. Числа эффективности — как первые три записи апстримных списков.
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.electrolyserCathode, 2, 0), true, new Object[] {" A ", "ABA", " A ", 'A', "ingotIron", 'B', new ItemStack(NCItems.parts, 1, 1)}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.electrolyserCathode, 2, 1), true, new Object[] {" A ", "ABA", " A ", 'A', "ingotSteel", 'B', new ItemStack(NCItems.parts, 1, 1)}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.electrolyserCathode, 2, 2), true, new Object[] {" A ", "ABA", " A ", 'A', "ingotZirconium", 'B', new ItemStack(NCItems.parts, 1, 1)}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.electrolyserAnode, 2, 0), true, new Object[] {" A ", "ABA", " A ", 'A', "ingotCopper", 'B', "dustCopper"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.electrolyserAnode, 2, 1), true, new Object[] {" A ", "ABA", " A ", 'A', "ingotTin", 'B', "dustTin"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.electrolyserAnode, 2, 2), true, new Object[] {" A ", "ABA", " A ", 'A', "ingotTinSilver", 'B', "dustSilver"}));

	// Узлы колонны дистиллера из 2.19d: дефлегматор, кипятильник и
	// распределитель жидкости. Основа — тарелка, начинка задаёт роль узла.
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.distillerRefluxUnit, 2), true, new Object[] {" A ", "ABA", " A ", 'A', new ItemStack(NCBlocks.distillerTray, 1), 'B', "plateAdvanced"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.distillerReboilingUnit, 2), true, new Object[] {" A ", "ABA", " A ", 'A', new ItemStack(NCBlocks.distillerTray, 1), 'B', "ingotCopper"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.distillerLiquidDistributor, 2), true, new Object[] {" A ", "ABA", " A ", 'A', new ItemStack(NCBlocks.distillerTray, 1), 'B', "plateTin"}));

	// Нагреватели солевого реактора: материал задаёт скорость охлаждения
	// (fission_heater_cooling_rate). Стальной уже есть, остальные — из него.
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.saltFissionHeater, 2, 0), true, new Object[] {" A ", "ABA", " A ", 'A', "ingotSteel", 'B', new ItemStack(NCBlocks.saltFissionVessel, 1)}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.saltFissionHeater, 2, 1), true, new Object[] {" A ", "ABA", " A ", 'A', "ingotIron", 'B', new ItemStack(NCBlocks.saltFissionVessel, 1)}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.saltFissionHeater, 2, 2), true, new Object[] {" A ", "ABA", " A ", 'A', "dustRedstone", 'B', new ItemStack(NCBlocks.saltFissionVessel, 1)}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.saltFissionHeater, 2, 3), true, new Object[] {" A ", "ABA", " A ", 'A', "gemQuartz", 'B', new ItemStack(NCBlocks.saltFissionVessel, 1)}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.saltFissionHeater, 2, 4), true, new Object[] {" A ", "ABA", " A ", 'A', "dustObsidian", 'B', new ItemStack(NCBlocks.saltFissionVessel, 1)}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.saltFissionHeater, 2, 5), true, new Object[] {" A ", "ABA", " A ", 'A', "dustGlowstone", 'B', new ItemStack(NCBlocks.saltFissionVessel, 1)}));

	// Remaining material heater variants from 2.19d. The old 1.7.10 meta-5
	// glowstone recipe is intentionally retained; new variants use free slots.
	Object[] heaterMaterials = {
		Blocks.nether_brick, "gemLapis", "ingotGold", "gemPrismarine", "slimeball", Blocks.end_stone,
		"blockPurpur", "gemDiamond", "gemEmerald", "ingotCopper", "ingotTin", "ingotLead",
		"ingotBoron", "ingotLithium", "ingotMagnesium", "ingotManganese", "ingotAluminum",
		"ingotSilver", "gemFluorite", "gemVilliaumite", "gemCarobbiite", "ingotArsenic"
	};
	for (int i = 0; i < heaterMaterials.length; i++) {
		Block outputBlock = i < 10 ? NCBlocks.saltFissionHeater : NCBlocks.saltFissionHeater2;
		int outputMeta = i < 10 ? i + 6 : i - 10;
		GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(outputBlock, 1, outputMeta), true,
			new Object[] {" X ", "XHX", " X ", 'X', heaterMaterials[i],
				'H', new ItemStack(NCBlocks.saltFissionHeater, 1, 0)}));
	}
	// Обшив брони экраном: один рецепт на все подходящие части. Условия
	// (что броня, что не в чёрном списке, вкл/выкл) решает сам рецепт —
	// см. nc.radiation.RadArmorRecipe.
	if (NuclearCraft.radiationEnabled && NuclearCraft.radiationShieldingDefaultRecipes) {
		GameRegistry.addRecipe(new nc.radiation.RadArmorRecipe());
	}
	// Турбина: контроллер на корпусе машины и лопатки из прочных пластин
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.turbineIdle), true, new Object[] {"ABA", "BCB", "ADA", 'A', "plateIron", 'B', "plateReinforced", 'C', NCBlocks.machineBlock, 'D', "blockCopper"}));
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.turbineBlade, 4), true, new Object[] {" A ", "ABA", " A ", 'A', "plateBasic", 'B', "ingotCopper"}));
	// Теплообменник: корпус реактора, трубки и медный блок в основании
	GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.heatExchangerIdle), true, new Object[] {"ABA", "BCB", "ABA", 'A', "plateIron", 'B', NCBlocks.reactorBlock, 'C', "blockCopper"}));
	
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.material, 2, 80), new Object[] {"ingotLithium", "ingotManganeseDioxide"}));
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.material, 2, 81), new Object[] {"dustLithium", "dustManganeseDioxide"}));
	
	// Workspace Recipes
	if (!NuclearCraft.workspace) {
		GameRegistry.addRecipe(new ShapelessOreRecipe(NCBlocks.machineBlock, new Object[] {"plateBasic", "plateLead", "plateLead", new ItemStack(NCItems.parts, 1, 10), new ItemStack(NCItems.parts, 1, 11), new ItemStack(NCItems.parts, 1, 12), new ItemStack(NCItems.parts, 1, 13), new ItemStack(NCItems.parts, 1, 16), "dustRedstone"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.reactorBlock, 8), true, new Object[] {"ABA", "B B", "ABA", 'A', "ingotTough", 'B', "plateBasic"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.cellBlock, 1), true, new Object[] {"ABA", "CDC", "ABA", 'A', "blockGlass", 'B', "plateBasic", 'C', "ingotTough", 'D', "plateLead"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.emptyCoolerBlock, 8), true, new Object[] {"ABA", "B B", "ABA", 'A', "universalReactant", 'B', "plateBasic"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.speedBlock, 4), true, new Object[] {"ABA", "BCB", "ABA", 'A', Items.blaze_powder, 'B', "plateBasic", 'C', "dustRedstone"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.fissionReactorGraphiteIdle, true, new Object[] {"BAB", "ACA", "BAB", 'A', "plateReinforced", 'B', "plateDU", 'C', NCBlocks.machineBlock}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.fissionReactorSteamIdle, true, new Object[] {"BAB", "ACA", "BAB", 'A', new ItemStack(NCItems.parts, 1, 7), 'B', "plateAdvanced", 'C', NCBlocks.fissionReactorGraphiteIdle}));
		GameRegistry.addRecipe(new ShapelessOreRecipe(NCBlocks.blastBlock, new Object[] {NCBlocks.reactorBlock, "oreObsidian"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCItems.parts, 1, 9), true, new Object[] {"AAA", "BCB", "AAA", 'A', new ItemStack(NCItems.material, 1, 48), 'B', "plateDU", 'C', "dustDiamond"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.separatorIdle, true, new Object[] {"ABA", "CDC", "ABA", 'A', "plateLead", 'B', "ingotTough", 'C', "dustRedstone", 'D', NCBlocks.machineBlock}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.recyclerIdle, true, new Object[] {"ABA", "CDC", "ABA", 'A', "plateLead", 'B', "ingotTough", 'C', "ingotHardCarbon", 'D', NCBlocks.machineBlock}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.hastenerIdle, true, new Object[] {"ABA", "CDC", "ABA", 'A', "plateLead", 'B', "universalReactant", 'C', "ingotTough", 'D', NCBlocks.machineBlock}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.melterIdle, true, new Object[] {"ABA", "CDC", "ABA", 'A', "plateTin", 'B', "universalReactant", 'C', "ingotTough", 'D', NCBlocks.machineBlock}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.alloyFurnaceIdle, true, new Object[] {"ABA", "CDC", "ABA", 'A', "plateIron", 'B', "universalReactant", 'C', "ingotTough", 'D', NCBlocks.machineBlock}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.manufactoryIdle, true, new Object[] {"ABA", "CDC", "ABA", 'A', "plateBasic", 'B', "universalReactant", 'C', "ingotTough", 'D', NCBlocks.machineBlock}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.rockCrusherIdle, true, new Object[] {"ABA", "CDC", "ABA", 'A', "plateReinforced", 'B', new ItemStack(NCItems.parts, 1, 5), 'C', "ingotTough", 'D', NCBlocks.machineBlock}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.pressurizerIdle, true, new Object[] {"ABA", "CDC", "ABA", 'A', "plateIron", 'B', "universalReactant", 'C', "ingotTough", 'D', NCBlocks.machineBlock}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.crystallizerIdle, true, new Object[] {"ABA", "CDC", "ABA", 'A', "plateBasic", 'B', "universalReactant", 'C', "ingotTough", 'D', NCBlocks.machineBlock}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.infuserIdle, true, new Object[] {"ABA", "CDC", "ABA", 'A', "plateBasic", 'B', "plateLead", 'C', "ingotTough", 'D', NCBlocks.machineBlock}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.decayGeneratorIdle, true, new Object[] {"ABA", "CDC", "ABA", 'A', "plateReinforced", 'B', "universalReactant", 'C', "ingotTough", 'D', NCBlocks.machineBlock}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.fluidExtractorIdle, true, new Object[] {"ABA", "CDC", "ABA", 'A', "plateTin", 'B', "plateLead", 'C', "ingotTough", 'D', NCBlocks.machineBlock}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.dissolverIdle, true, new Object[] {"ABA", "CDC", "ABA", 'A', "plateBasic", 'B', "universalReactant", 'C', "ingotTough", 'D', NCBlocks.machineBlock}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.collectorIdle, true, new Object[] {"ABA", "BBB", "ABA", 'A', "plateBasic", 'B', new ItemStack(NCItems.material, 1, 40)}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.heliumCollector, true, new Object[] {"ABA", "BCB", "ABA", 'A', "plateBasic", 'B', "ingotIron", 'C', NCBlocks.collectorIdle}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.heliumCollectorCompact, true, new Object[] {"AAA", "ABA", "AAA", 'A', NCBlocks.heliumCollector, 'B', "blockTough"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.heliumCollectorDense, true, new Object[] {"AAA", "ABA", "AAA", 'A', NCBlocks.heliumCollectorCompact, 'B', "blockTough"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.waterSource, true, new Object[] {"ABA", "BCB", "ABA", 'A', "plateBasic", 'B', net.minecraft.init.Items.bucket, 'C', NCBlocks.heliumCollector}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.waterSourceCompact, true, new Object[] {"AAA", "ABA", "AAA", 'A', NCBlocks.waterSource, 'B', "blockTough"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.waterSourceDense, true, new Object[] {"AAA", "ABA", "AAA", 'A', NCBlocks.waterSourceCompact, 'B', "blockTough"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.cobblestoneGenerator, true, new Object[] {"ABA", "BCB", "ABA", 'A', "plateBasic", 'B', net.minecraft.init.Blocks.cobblestone, 'C', NCBlocks.heliumCollector}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.cobblestoneGeneratorCompact, true, new Object[] {"AAA", "ABA", "AAA", 'A', NCBlocks.cobblestoneGenerator, 'B', "blockTough"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.cobblestoneGeneratorDense, true, new Object[] {"AAA", "ABA", "AAA", 'A', NCBlocks.cobblestoneGeneratorCompact, 'B', "blockTough"}));
		// Сборщики аргона и неона: благородные газы давления инфильтратора.
		// Основа — сборщик гелия, фильтр отличает фракцию воздуха.
		GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.argonCollector, true, new Object[] {"ABA", "BCB", "ABA", 'A', "plateTin", 'B', "plateReinforced", 'C', NCBlocks.heliumCollector}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.argonCollectorCompact, true, new Object[] {"AAA", "ABA", "AAA", 'A', NCBlocks.argonCollector, 'B', "blockTough"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.argonCollectorDense, true, new Object[] {"AAA", "ABA", "AAA", 'A', NCBlocks.argonCollectorCompact, 'B', "blockTough"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.neonCollector, true, new Object[] {"ABA", "BCB", "ABA", 'A', "plateTin", 'B', "plateAdvanced", 'C', NCBlocks.heliumCollector}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.neonCollectorCompact, true, new Object[] {"AAA", "ABA", "AAA", 'A', NCBlocks.neonCollector, 'B', "blockTough"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.neonCollectorDense, true, new Object[] {"AAA", "ABA", "AAA", 'A', NCBlocks.neonCollectorCompact, 'B', "blockTough"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.tritiumLamp, true, new Object[] {" A ", "ABA", " A ", 'A', "ingotIron", 'B', new ItemStack(NCItems.fuel, 1, 0)}));
		GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCBlocks.glowingMushroom, 2), NCBlocks.dryEarth, net.minecraft.init.Blocks.brown_mushroom, net.minecraft.init.Items.glowstone_dust));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.reactionGeneratorIdle, true, new Object[] {"ABA", "CDC", "ABA", 'A', "plateLead", 'B', new ItemStack(NCItems.parts, 1, 5), 'C', "plateBasic", 'D', NCBlocks.machineBlock}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.electrolyserIdle, true, new Object[] {"ABA", "CDC", "ABA", 'A', "plateReinforced", 'B', new ItemStack(NCItems.parts, 1, 7), 'C', "universalReactant", 'D', NCBlocks.machineBlock}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.oxidiserIdle, true, new Object[] {"ABA", "CDC", "ABA", 'A', "plateDU", 'B', "universalReactant", 'C', "plateLead", 'D', NCBlocks.machineBlock}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.ioniserIdle, true, new Object[] {"ABA", "CDC", "ABA", 'A', "plateDU", 'B', "dustRedstone", 'C', "plateLead", 'D', NCBlocks.machineBlock}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.irradiatorIdle, true, new Object[] {"ABA", "CDC", "ABA", 'A', "plateDU", 'B', "universalReactant", 'C', "ingotTough", 'D', NCBlocks.machineBlock}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.coolerIdle, true, new Object[] {"ABA", "CDC", "ABA", 'A', "plateDU", 'B', "universalReactant", 'C', "plateBasic", 'D', NCBlocks.machineBlock}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.factoryIdle, true, new Object[] {"ABA", "CDC", "ABA", 'A', "ingotTough", 'B', "plateBasic", 'C', "plateIron", 'D', Blocks.piston}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.assemblerIdle, true, new Object[] {"ABA", "CDC", "ABA", 'A', "ingotTough", 'B', "plateIron", 'C', "plateBasic", 'D', Blocks.piston}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.heliumExtractorIdle, true, new Object[] {"ABA", "CDC", "ABA", 'A', "plateReinforced", 'B', new ItemStack(NCItems.parts, 1, 5), 'C', "plateTin", 'D', NCBlocks.machineBlock}));
		GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.electromagnetIdle, 2), true, new Object[] {"AAA", "BCB", "AAA", 'A', "plateReinforced", 'B', new ItemStack(NCItems.parts, 1, 12), 'C', "ingotIron"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.fusionReactor, true, new Object[] {"ABA", "BCB", "ABA", 'A', NCBlocks.reactionGeneratorIdle, 'B', "plateAdvanced", 'C', NCBlocks.electromagnetIdle}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.fusionReactorSteam, true, new Object[] {"BAB", "ACA", "BAB", 'A', new ItemStack(NCItems.parts, 1, 7), 'B', "plateAdvanced", 'C', NCBlocks.fusionReactor}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.superElectromagnetIdle, true, new Object[] {"AAA", "BCB", "AAA", 'A', "plateAdvanced", 'B', new ItemStack(NCItems.parts, 1, 17), 'C', "ingotTough"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.synchrotronIdle, true, new Object[] {"AAA", "BCB", "AAA", 'A', NCBlocks.superElectromagnetIdle, 'B', "plateAdvanced", 'C', NCBlocks.machineBlock}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.supercoolerIdle, true, new Object[] {"AAA", "BCB", "AAA", 'A', "plateAdvanced", 'B', new ItemStack(NCItems.parts, 1, 13), 'C', "universalReactant"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCItems.toughAlloyPickaxe, true, new Object[] {"XXX", " S ", " S ", 'X', "ingotTough", 'S', "ingotIron"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCItems.toughAlloyShovel, true, new Object[] {"X", "S", "S", 'X', "ingotTough", 'S', "ingotIron"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCItems.toughAlloyAxe, true, new Object[] {"XX", "XS", " S", 'X', "ingotTough", 'S', "ingotIron"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCItems.toughAlloyAxe, true, new Object[] {"XX", "SX", "S ", 'X', "ingotTough", 'S', "ingotIron"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCItems.toughAlloyHoe, true, new Object[] {"XX", "S ", "S ", 'X', "ingotTough", 'S', "ingotIron"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCItems.toughAlloyHoe, true, new Object[] {"XX", " S", " S", 'X', "ingotTough", 'S', "ingotIron"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCItems.toughAlloySword, true, new Object[] {"X", "X", "S", 'X', "ingotTough", 'S', "ingotIron"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCItems.toughAlloyPaxel, true, new Object[] {"ASP", "HIW", " I ", 'I', "ingotIron", 'A', NCItems.toughAlloyAxe, 'S', NCItems.toughAlloyShovel, 'P', NCItems.toughAlloyPickaxe, 'H', NCItems.toughAlloyHoe, 'W', NCItems.toughAlloySword}));
	// Мультиинструмент: пазель + топор и лопата того же материала.
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.multitoolToughAlloy), new Object[] {new ItemStack(NCItems.toughAlloyPaxel), new ItemStack(NCItems.toughAlloyAxe), new ItemStack(NCItems.toughAlloyShovel)}));
	GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.multitoolDU), new Object[] {new ItemStack(NCItems.dUPaxel), new ItemStack(NCItems.dUAxe), new ItemStack(NCItems.dUShovel)}));
		// Твёрдый углерод 2.19d: инструменты и броня
		GameRegistry.addRecipe(new ShapedOreRecipe(NCItems.hardCarbonPickaxe, true, new Object[] {"XXX", " S ", " S ", 'X', "ingotHardCarbon", 'S', "ingotIron"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCItems.hardCarbonShovel, true, new Object[] {"X", "S", "S", 'X', "ingotHardCarbon", 'S', "ingotIron"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCItems.hardCarbonAxe, true, new Object[] {"XX", "XS", " S", 'X', "ingotHardCarbon", 'S', "ingotIron"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCItems.hardCarbonAxe, true, new Object[] {"XX", "SX", "S ", 'X', "ingotHardCarbon", 'S', "ingotIron"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCItems.hardCarbonHoe, true, new Object[] {"XX", "S ", "S ", 'X', "ingotHardCarbon", 'S', "ingotIron"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCItems.hardCarbonHoe, true, new Object[] {"XX", " S", " S", 'X', "ingotHardCarbon", 'S', "ingotIron"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCItems.hardCarbonSword, true, new Object[] {"X", "X", "S", 'X', "ingotHardCarbon", 'S', "ingotIron"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCItems.hardCarbonHelm, true, new Object[] {"XXX", "X X", 'X', "ingotHardCarbon"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCItems.hardCarbonChest, true, new Object[] {"X X", "XXX", "XXX", 'X', "ingotHardCarbon"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCItems.hardCarbonLegs, true, new Object[] {"XXX", "X X", "X X", 'X', "ingotHardCarbon"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCItems.hardCarbonBoots, true, new Object[] {"X X", "X X", 'X', "ingotHardCarbon"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCItems.hardCarbonSpaxelhoe, true, new Object[] {"ASP", "HIW", " I ", 'I', "ingotIron", 'A', NCItems.hardCarbonAxe, 'S', NCItems.hardCarbonShovel, 'P', NCItems.hardCarbonPickaxe, 'H', NCItems.hardCarbonHoe, 'W', NCItems.hardCarbonSword}));
		// Нитрид бора 2.19d: инструменты и броня
		GameRegistry.addRecipe(new ShapedOreRecipe(NCItems.boronNitridePickaxe, true, new Object[] {"XXX", " S ", " S ", 'X', "gemBoronNitride", 'S', "ingotIron"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCItems.boronNitrideShovel, true, new Object[] {"X", "S", "S", 'X', "gemBoronNitride", 'S', "ingotIron"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCItems.boronNitrideAxe, true, new Object[] {"XX", "XS", " S", 'X', "gemBoronNitride", 'S', "ingotIron"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCItems.boronNitrideHoe, true, new Object[] {"XX", "S ", "S ", 'X', "gemBoronNitride", 'S', "ingotIron"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCItems.boronNitrideSword, true, new Object[] {"X", "X", "S", 'X', "gemBoronNitride", 'S', "ingotIron"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCItems.boronNitrideHelm, true, new Object[] {"XXX", "X X", 'X', "gemBoronNitride"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCItems.boronNitrideChest, true, new Object[] {"X X", "XXX", "XXX", 'X', "gemBoronNitride"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCItems.boronNitrideLegs, true, new Object[] {"XXX", "X X", "X X", 'X', "gemBoronNitride"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCItems.boronNitrideBoots, true, new Object[] {"X X", "X X", 'X', "gemBoronNitride"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCItems.boronNitrideSpaxelhoe, true, new Object[] {"ASP", "HIW", " I ", 'I', "ingotIron", 'A', NCItems.boronNitrideAxe, 'S', NCItems.boronNitrideShovel, 'P', NCItems.boronNitridePickaxe, 'H', NCItems.boronNitrideHoe, 'W', NCItems.boronNitrideSword}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCItems.dUPickaxe, true, new Object[] {"XXX", " S ", " S ", 'X', "plateDU", 'S', "ingotIron"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCItems.dUShovel, true, new Object[] {"X", "S", "S", 'X', "plateDU", 'S', "ingotIron"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCItems.dUAxe, true, new Object[] {"XX", "XS", " S", 'X', "plateDU", 'S', "ingotIron"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCItems.dUAxe, true, new Object[] {"XX", "SX", "S ", 'X', "plateDU", 'S', "ingotIron"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCItems.dUHoe, true, new Object[] {"XX", "S ", "S ", 'X', "plateDU", 'S', "ingotIron"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCItems.dUHoe, true, new Object[] {"XX", " S", " S", 'X', "plateDU", 'S', "ingotIron"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCItems.dUSword, true, new Object[] {"X", "X", "S", 'X', "plateDU", 'S', "ingotIron"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCItems.dUPaxel, true, new Object[] {"ASP", "HIW", " I ", 'I', "ingotIron", 'A', NCItems.dUAxe, 'S', NCItems.dUShovel, 'P', NCItems.dUPickaxe, 'H', NCItems.dUHoe, 'W', NCItems.dUSword}));
		GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCItems.toughHelm, 1), true, new Object[] {"XXX", "X X", 'X', "ingotTough"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCItems.toughChest, 1), true, new Object[] {"X X", "XXX", "XXX", 'X', "ingotTough"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCItems.toughLegs, 1), true, new Object[] {"XXX", "X X", "X X", 'X', "ingotTough"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCItems.toughBoots, 1), true, new Object[] {"X X", "X X", 'X', "ingotTough"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCItems.dUHelm, 1), true, new Object[] {"XXX", "X X", 'X', "plateDU"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCItems.dUChest, 1), true, new Object[] {"X X", "XXX", "XXX", 'X', "plateDU"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCItems.dULegs, 1), true, new Object[] {"XXX", "X X", "X X", 'X', "plateDU"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCItems.dUBoots, 1), true, new Object[] {"X X", "X X", 'X', "plateDU"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.RTG, true, new Object[] {"ABA", "BCB", "ABA", 'A', new ItemStack(NCItems.parts, 1, 11), 'B', new ItemStack(NCItems.parts, 1, 15), 'C', new ItemStack(NCItems.fuel, 1, 46)}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.AmRTG, true, new Object[] {"ABA", "BCB", "ABA", 'A', new ItemStack(NCItems.parts, 1, 11), 'B', new ItemStack(NCItems.parts, 1, 15), 'C', new ItemStack(NCItems.fuel, 1, 139)}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.CfRTG, true, new Object[] {"ABA", "BCB", "ABA", 'A', new ItemStack(NCItems.parts, 1, 11), 'B', new ItemStack(NCItems.parts, 1, 15), 'C', new ItemStack(NCItems.fuel, 1, 140)}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.WRTG, true, new Object[] {"ABA", "BBB", "ABA", 'A', "plateLead", 'B', "U238"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.steamGenerator, true, new Object[] {"PCP", "MMM", "PCP", 'P', "plateIron", 'C', new ItemStack(NCItems.parts, 1, 12), 'M', new ItemStack(NCItems.parts, 1, 19)}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.steamDecompressor, true, new Object[] {"PCP", "GMG", "PCP", 'P', "plateIron", 'C', Blocks.piston, 'G', new ItemStack(NCItems.parts, 1, 10), 'M', new ItemStack(NCItems.parts, 1, 19)}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.denseSteamDecompressor, true, new Object[] {"PPP", "CCC", "PPP", 'P', "plateAdvanced", 'C', NCBlocks.steamDecompressor}));
		if (NuclearCraft.enableNukes) {
			GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.nuke, true, new Object[] {"ABA", "BBB", "ABA", 'A', "plateReinforced", 'B', new ItemStack(NCItems.material, 1, 67)}));
			GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCItems.nuclearGrenade, 3), true, new Object[] {"  S", " S ", "N  ", 'S', Items.string, 'N', NCBlocks.nuke}));
			GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.antimatterBomb, true, new Object[] {"AAA", "ABA", "AAA", 'A', NCItems.antimatter, 'B', NCBlocks.superElectromagnetIdle}));
		}
		GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.solarPanel, true, new Object[] {"DDD", "ECE", "ABA", 'A', new ItemStack(NCItems.parts, 1, 12), 'B', Blocks.iron_block, 'C', "dustCoal", 'D', new ItemStack(NCItems.parts, 1, 15), 'E', "universalReactant"}));
		// Уровни солнечных панелей: базовая панель + материалы уровня
		GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.solarPanelAdvanced, true, new Object[] {"ABA", "ACA", "ADA", 'A', "plateAdvanced", 'B', NCBlocks.solarPanel, 'C', "ingotGraphite", 'D', "plateAdvanced"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.solarPanelDU, true, new Object[] {"ABA", "ACA", "ADA", 'A', "plateDU", 'B', NCBlocks.solarPanelAdvanced, 'C', "ingotBoron", 'D', "plateDU"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.solarPanelElite, true, new Object[] {"ABA", "ACA", "ADA", 'A', "plateReinforced", 'B', NCBlocks.solarPanelDU, 'C', "ingotHardCarbon", 'D', "plateReinforced"}));
		// Уровни аккумуляторов и вольтовых столбов
		GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.lithiumIonBatteryBlockAdvanced, true, new Object[] {"ABA", "BCB", "ABA", 'A', "plateAdvanced", 'B', NCBlocks.lithiumIonBatteryBlock, 'C', "blockGraphite"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.lithiumIonBatteryBlockDU, true, new Object[] {"ABA", "BCB", "ABA", 'A', "plateDU", 'B', NCBlocks.lithiumIonBatteryBlockAdvanced, 'C', "blockBoron"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.lithiumIonBatteryBlockElite, true, new Object[] {"ABA", "BCB", "ABA", 'A', "plateReinforced", 'B', NCBlocks.lithiumIonBatteryBlockDU, 'C', "ingotHardCarbon"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.voltaicPileAdvanced, true, new Object[] {"ABA", "BCB", "ABA", 'A', "plateAdvanced", 'B', NCBlocks.voltaicPile, 'C', "blockGraphite"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.voltaicPileDU, true, new Object[] {"ABA", "BCB", "ABA", 'A', "plateDU", 'B', NCBlocks.voltaicPileAdvanced, 'C', "blockBoron"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCBlocks.voltaicPileElite, true, new Object[] {"ABA", "BCB", "ABA", 'A', "plateReinforced", 'B', NCBlocks.voltaicPileDU, 'C', "ingotHardCarbon"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCItems.portableEnderChest, true, new Object[] {"ABA", "CDC", "AAA", 'A', Blocks.wool, 'B', Items.string, 'C', "plateLead", 'D', Items.ender_eye}));
		// 1.12.2o recipes: Ender Chest, string, tough alloy and either purple or black wool.
		GameRegistry.addRecipe(new ShapedOreRecipe(NCItems.portableEnderChest, true, new Object[] {
				" S ", "WCW", "LWL", 'C', Blocks.ender_chest, 'W', new ItemStack(Blocks.wool, 1, 10),
				'S', Items.string, 'L', "ingotTough"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCItems.portableEnderChest, true, new Object[] {
				" S ", "WCW", "LWL", 'C', Blocks.ender_chest, 'W', new ItemStack(Blocks.wool, 1, 15),
				'S', Items.string, 'L', "ingotTough"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCItems.pistol, true, new Object[] {"AAA", "BBA", "CBA", 'A', "plateReinforced", 'B', "ingotTough", 'C', "plateAdvanced"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCItems.parts, 2, 5), true, new Object[] {"ABA", "B B", "ABA", 'A', "universalReactant", 'B', "plateBasic"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCItems.parts, 1, 7), true, new Object[] {"ABA", "B B", "ABA", 'A', "plateTin", 'B', new ItemStack(NCItems.fuel, 1, 34)}));
		GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCItems.parts, 1, 3), true, new Object[] {" A ", "ABA", " A ", 'A', "ingotTough", 'B', "plateBasic"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCItems.parts, 1, 8), true, new Object[] {"AAA", "BBB", "AAA", 'A', "U238", 'B', "plateReinforced"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.tubing1, 8), true, new Object[] {"AAA", "BBB", "AAA", 'A', "plateLead", 'B', "plateIron"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.tubing2, 8), true, new Object[] {"ABA", "ABA", "ABA", 'A', "plateLead", 'B', "plateIron"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCItems.toughBow, true, new Object[] {"BA ", "B A", "BA ", 'A', "ingotTough", 'B', Items.string}));
		GameRegistry.addRecipe(new ShapedOreRecipe(NCItems.toughBow, true, new Object[] {" AB", "A B", " AB", 'A', "ingotTough", 'B', Items.string}));
		GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCItems.parts, 12, 0), true, new Object[] {"AAA", "BBB", 'A', "ingotTough", 'B', "dustTough"}));
		GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCItems.fuel, 8, 48), true, new Object[] {"ABA", "BCB", "ABA", 'B', new ItemStack(NCItems.parts, 1, 15), 'C', "ingotTough", 'A', new ItemStack (NCItems.parts, 1, 3)}));
		GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCItems.dUBullet, 4), true, new Object[] {"ABC", 'A', "U238", 'B', Items.gunpowder, 'C', "ingotTough"}));
		GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.fuel, 1, 46), new Object[] {new ItemStack(NCItems.fuel, 1, 48), "Pu238"}));
		GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.fuel, 1, 139), new Object[] {new ItemStack(NCItems.fuel, 1, 48), "Am241"}));
		GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.fuel, 1, 140), new Object[] {new ItemStack(NCItems.fuel, 1, 48), "Cf250"}));
		
		GameRegistry.addRecipe(new ShapedOreRecipe(NCItems.lithiumIonBattery, true, new Object[] {"AAA", "BCB", "DED", 'A', "ingotLithiumManganeseDioxide", 'B', "plateAdvanced", 'C', "dustLithium", 'D', "ingotHardCarbon", 'E', new ItemStack(NCItems.lithiumIonCell, 1)}));
	}
	
	// Smelting Recipes
	GameRegistry.addSmelting(new ItemStack(NCBlocks.blockOre, 1, 4), new ItemStack (NCItems.material, 1, 4), 1.2F);
	GameRegistry.addSmelting(new ItemStack(NCBlocks.blockOre, 1, 0), new ItemStack(NCItems.material, 1, 0), 0.6F);
	GameRegistry.addSmelting(new ItemStack(NCBlocks.blockOre, 1, 1), new ItemStack(NCItems.material, 1, 1), 0.6F);
	GameRegistry.addSmelting(new ItemStack(NCBlocks.blockOre, 1, 2), new ItemStack(NCItems.material, 1, 2), 0.8F);
	GameRegistry.addSmelting(new ItemStack(NCBlocks.blockOre, 1, 3), new ItemStack(NCItems.material, 1, 3), 0.8F);
	GameRegistry.addSmelting(new ItemStack(NCBlocks.blockOre, 1, 5), new ItemStack(NCItems.material, 1, 5), 1.2F);
	GameRegistry.addSmelting(new ItemStack(NCBlocks.blockOre, 1, 6), new ItemStack(NCItems.material, 1, 33), 1.2F);
	GameRegistry.addSmelting(new ItemStack(NCBlocks.blockOre, 1, 7), new ItemStack(NCItems.material, 1, 42), 0.8F);
	GameRegistry.addSmelting(new ItemStack(NCBlocks.blockOre, 1, 8), new ItemStack(NCItems.material, 1, 43), 0.8F);
	GameRegistry.addSmelting(new ItemStack(NCBlocks.blockOre, 1, 9), new ItemStack(NCItems.material, 1, 50), 0.8F);
	
	GameRegistry.addSmelting(new ItemStack(NCItems.material, 1, 8), new ItemStack(Items.iron_ingot), 0.0F);
	GameRegistry.addSmelting(new ItemStack(NCItems.material, 1, 9), new ItemStack(Items.gold_ingot), 0.0F);
	GameRegistry.addSmelting(new ItemStack(NCItems.material, 1, 15), new ItemStack(NCItems.material, 1, 0), 0.0F);
	GameRegistry.addSmelting(new ItemStack(NCItems.material, 1, 17), new ItemStack(NCItems.material, 1, 2), 0.0F);
	GameRegistry.addSmelting(new ItemStack(NCItems.material, 1, 16), new ItemStack(NCItems.material, 1, 1), 0.0F);
	GameRegistry.addSmelting(new ItemStack(NCItems.material, 1, 18), new ItemStack(NCItems.material, 1, 3), 0.0F);
	GameRegistry.addSmelting(new ItemStack(NCItems.material, 1, 19), new ItemStack(NCItems.material, 1, 4), 0.0F);
	GameRegistry.addSmelting(new ItemStack(NCItems.material, 1, 20), new ItemStack(NCItems.material, 1, 5), 0.0F);
	GameRegistry.addSmelting(new ItemStack(NCItems.material, 1, 21), new ItemStack(NCItems.material, 1, 6), 0.0F);
	GameRegistry.addSmelting(new ItemStack(NCItems.material, 1, 22), new ItemStack(NCItems.material, 1, 7), 0.0F);
	GameRegistry.addSmelting(new ItemStack(NCItems.material, 1, 44), new ItemStack(NCItems.material, 1, 42), 0.0F);
	GameRegistry.addSmelting(new ItemStack(NCItems.material, 1, 45), new ItemStack(NCItems.material, 1, 43), 0.0F);
	GameRegistry.addSmelting(new ItemStack(NCItems.material, 1, 51), new ItemStack(NCItems.material, 1, 50), 0.0F);
	GameRegistry.addSmelting(new ItemStack(NCItems.material, 1, 54), new ItemStack(NCItems.material, 1, 53), 0.0F);
	GameRegistry.addSmelting(new ItemStack(NCItems.material, 1, 127), new ItemStack(NCItems.material, 1, 126), 0.0F);
	GameRegistry.addSmelting(new ItemStack(NCItems.material, 1, 72), new ItemStack(NCItems.material, 1, 71), 0.0F);
	GameRegistry.addSmelting(new ItemStack(NCItems.material, 1, 77), new ItemStack(NCItems.material, 1, 76), 0.0F);
	GameRegistry.addSmelting(new ItemStack(NCItems.material, 1, 79), new ItemStack(NCItems.material, 1, 78), 0.0F);
	GameRegistry.addSmelting(new ItemStack(NCItems.material, 1, 81), new ItemStack(NCItems.material, 1, 80), 0.0F);
	
	GameRegistry.addSmelting(new ItemStack(Items.egg, 1), new ItemStack(NCItems.boiledEgg, 1), 0.1F);
	
	s(NCItems.fuel, 51, 0);
	s(NCItems.fuel, 52, 1);
	s(NCItems.fuel, 53, 2);
	s(NCItems.fuel, 54, 3);
	s(NCItems.fuel, 55, 6);
	s(NCItems.fuel, 56, 7);
	s(NCItems.fuel, 57, 8);
	s(NCItems.fuel, 58, 9);
	
	s(NCItems.fuel, 59, 11);
	s(NCItems.fuel, 60, 12);
	s(NCItems.fuel, 61, 13);
	s(NCItems.fuel, 62, 14);
	s(NCItems.fuel, 63, 17);
	s(NCItems.fuel, 64, 18);
	s(NCItems.fuel, 65, 19);
	s(NCItems.fuel, 66, 20);
	
	s(NCItems.fuel, 67, 22);
	s(NCItems.fuel, 68, 23);
	s(NCItems.fuel, 69, 24);
	s(NCItems.fuel, 70, 25);
	s(NCItems.fuel, 71, 28);
	s(NCItems.fuel, 72, 29);
	s(NCItems.fuel, 73, 30);
	s(NCItems.fuel, 74, 31);
	
	s(NCItems.fuel, 76, 5);
	s(NCItems.fuel, 77, 16);
	s(NCItems.fuel, 78, 27);
	
	s(NCItems.fuel, 89, 79);
	s(NCItems.fuel, 90, 80);
	s(NCItems.fuel, 91, 81);
	s(NCItems.fuel, 92, 82);
	s(NCItems.fuel, 93, 83);
	s(NCItems.fuel, 94, 84);
	s(NCItems.fuel, 95, 85);
	s(NCItems.fuel, 96, 86);
	s(NCItems.fuel, 97, 87);
	s(NCItems.fuel, 98, 88);
	
	s(NCItems.fuel, 109, 99);
	s(NCItems.fuel, 110, 100);
	s(NCItems.fuel, 111, 101);
	s(NCItems.fuel, 112, 102);
	s(NCItems.fuel, 113, 103);
	s(NCItems.fuel, 114, 104);
	s(NCItems.fuel, 115, 105);
	s(NCItems.fuel, 116, 106);
	s(NCItems.fuel, 117, 107);
	s(NCItems.fuel, 118, 108);
	
	s(NCItems.fuel, 129, 119);
	s(NCItems.fuel, 130, 120);
	s(NCItems.fuel, 131, 121);
	s(NCItems.fuel, 132, 122);
	s(NCItems.fuel, 133, 123);
	s(NCItems.fuel, 134, 124);
	s(NCItems.fuel, 135, 125);
	s(NCItems.fuel, 136, 126);
	s(NCItems.fuel, 137, 127);
	s(NCItems.fuel, 138, 128);
	
	s(NCItems.material, 53, 4);
	s(NCItems.material, 126, 5);
	s(NCItems.material, 54, 19);
	s(NCItems.material, 127, 20);
	
	s(NCItems.material, 55, 24);
	s(NCItems.material, 56, 25);
	s(NCItems.material, 57, 26);
	s(NCItems.material, 58, 27);
	s(NCItems.material, 59, 28);
	s(NCItems.material, 60, 29);
	s(NCItems.material, 61, 30);
	s(NCItems.material, 62, 31);
	s(NCItems.material, 63, 32);
	s(NCItems.material, 64, 33);
	s(NCItems.material, 65, 34);
	s(NCItems.material, 66, 35);
	s(NCItems.material, 67, 36);
	s(NCItems.material, 68, 37);
	s(NCItems.material, 82, 38);
	s(NCItems.material, 83, 39);
	s(NCItems.material, 84, 40);
	s(NCItems.material, 85, 41);
	
	s(NCItems.material, 75, 74);
	
	s(NCItems.material, 104, 86);
	s(NCItems.material, 105, 87);
	s(NCItems.material, 106, 88);
	s(NCItems.material, 107, 89);
	s(NCItems.material, 108, 90);
	s(NCItems.material, 109, 91);
	s(NCItems.material, 110, 92);
	s(NCItems.material, 111, 93);
	s(NCItems.material, 112, 94);
	s(NCItems.material, 113, 95);
	s(NCItems.material, 114, 96);
	s(NCItems.material, 115, 97);
	s(NCItems.material, 116, 98);
	s(NCItems.material, 117, 99);
	s(NCItems.material, 118, 100);
	s(NCItems.material, 119, 101);
	s(NCItems.material, 120, 102);
	s(NCItems.material, 121, 103);
	
	}
	
	/** Item form of a fuel-cell block, split into 16/16/16/10 metadata ranges. */
	private static ItemStack solidFissionCellStack(int code) {
		if (code < 0 || code >= nc.crafting.multiblock.SolidFissionRecipes.cellVariantCount()) {
			throw new IllegalArgumentException("Invalid solid-fission cell code: " + code);
		}
		if (code < 16) return new ItemStack(NCBlocks.solidFissionCell0, 1, code);
		if (code < 32) return new ItemStack(NCBlocks.solidFissionCell1, 1, code - 16);
		if (code < 48) return new ItemStack(NCBlocks.solidFissionCell2, 1, code - 32);
		return new ItemStack(NCBlocks.solidFissionCell3, 1, code - 48);
	}

	/** Переплавка предмета с одного метаданного в другое. */
	public static void s(Item item, int metaIn, int metaOut) {
		GameRegistry.addSmelting(new ItemStack(item, 1, metaIn), new ItemStack(item, 1, metaOut), 0F);
	}
	
	/** Крафт блока из девяти слитков/предметов. */
	public static void b(int meta, String item) {
		GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCBlocks.blockBlock, 1, meta), true, new Object[] {"XXX", "XXX", "XXX", 'X', item}));
	}
	
	/** Крафт блока из девяти слитков/предметов (готовый блок). */
	public static void b(Block block, String item) {
		GameRegistry.addRecipe(new ShapedOreRecipe(block, true, new Object[] {"XXX", "XXX", "XXX", 'X', item}));
	}
	
	public static void l(int meta, String fertile, String fissile) {
		GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.fuel, 1, meta), new Object[] {fertile, fertile, fissile, fissile}));
	}
	
	public static void h(int meta, String fertile, String fissile) {
		GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.fuel, 1, meta), new Object[] {fertile, fertile, fertile, fissile}));
	}
	
	public static void f(int meta, String fertile) {
		GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.fuel, 1, meta), new Object[] {fertile, fertile, fertile, fertile}));
	}
	
	/** Upstream cooler variants use a filled coolant bucket to select the block metadata. */
	private static void addPebbleFissionCoolerVariants() {
		ItemStack emptyCooler = new ItemStack(NCBlocks.pebbleFissionCooler, 1, 0);
		for (int i = 0; i < ProcessorFluids.GAS_COOLANTS.length; i++) {
			String coolantName = ProcessorFluids.GAS_COOLANTS[i];
			net.minecraftforge.fluids.Fluid coolant = FluidRecipeHelper.fluid(coolantName);
			if (coolant == null) continue;
			ItemStack filledBucket = FluidContainerRegistry.fillFluidContainer(
				new FluidStack(coolant, FluidContainerRegistry.BUCKET_VOLUME), new ItemStack(Items.bucket));
			if (filledBucket == null) continue;
			GameRegistry.addRecipe(new ShapelessOreRecipe(
				new ItemStack(NCBlocks.pebbleFissionCooler, 1, i),
				new Object[] {emptyCooler.copy(), filledBucket}));
		}
	}

	/** Крафт материала из девяти предметов. */
	public static void m(int meta, String item) {
		GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(NCItems.material, 1, meta), true, new Object[] {"XXX", "XXX", "XXX", 'X', item}));
	}
	
	/** Upstream fuel pellets are made in nine-item batches from nine isotope ingots. */
	private static void fissionFuelRecipe(int meta, String fertile, int fertileCount, String fissile, int fissileCount) {
		Object[] ingredients = new Object[fertileCount + fissileCount];
		int index = 0;
		for (int i = 0; i < fertileCount; i++) ingredients[index++] = fertile;
		for (int i = 0; i < fissileCount; i++) ingredients[index++] = fissile;
		GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.fuel, 9, meta), ingredients));
	}

	/** Build the 21 newly-portable TRISO feedstock pellets in nine-item batches. */
	private static void addPebbleFuelPelletRecipes() {
		String[] fertile = {
			"Th232Base", "U238Base", "U238Base", "U238Base", "U238Base", "Np237Base", "Np237Base",
			"Pu242Base", "Pu242Base", "Pu242Base", "Pu242Base", "U238Base", "U238Base", "Am243Base",
			"Am243Base", "Cm246Base", "Cm246Base", "Cm246Base", "Cm246Base", "Cm246Base", "Cm246Base"
		};
		String[] fissile = {
			"U233Base", "U233Base", "U233Base", "U235Base", "U235Base", "Np236Base", "Np236Base",
			"Pu239Base", "Pu239Base", "Pu241Base", "Pu241Base", "Pu239Base", "Pu241Base", "Am242Base",
			"Am242Base", "Cm243Base", "Cm243Base", "Cm245Base", "Cm245Base", "Cm247Base", "Cm247Base"
		};
		int[] fertileAmounts = {8, 8, 6, 8, 6, 8, 6, 8, 6, 8, 6, 8, 8, 8, 6, 8, 6, 8, 6, 8, 6};
		int[] fissileAmounts = {1, 1, 3, 1, 3, 1, 3, 1, 3, 1, 3, 1, 1, 1, 3, 1, 3, 1, 3, 1, 3};
		for (int fuel = 0; fuel < PebbleFissionFuelData.addedProfileCount(); fuel++) {
			// Upstream defines TBU as an 8.5:0.5 Th/U-233 blend but has no
			// integer 3x3 pellet recipe in the checked slice; use the closest
			// nine-input low-enriched ratio in this legacy crafting model.
			fissionFuelRecipe(PebbleFissionFuelData.addedPelletMeta(fuel), fertile[fuel], fertileAmounts[fuel],
				fissile[fuel], fissileAmounts[fuel]);
		}
	}

	public static void c(int meta, String fuel) {
		GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(NCItems.fuel, 1, meta), new Object[] {fuel, new ItemStack(NCItems.material, 1, 0)}));
	}
}
