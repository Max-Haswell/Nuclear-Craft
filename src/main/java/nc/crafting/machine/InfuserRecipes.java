package nc.crafting.machine;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import cpw.mods.fml.common.registry.GameRegistry;
import nc.NuclearCraft;
import nc.block.NCBlocks;
import nc.crafting.NCRecipeHelper;
import nc.item.NCItems;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidContainerRegistry;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.oredict.OreDictionary;

/**
 * Рецепты инфузера NuclearCraft 2.19d: предмет обрабатывается конкретной
 * жидкостью, объём и множители процесса задаются отдельно для каждого рецепта.
 * Необязательные жидкости и руды других модов подключаются только при наличии.
 */
public class InfuserRecipes extends NCRecipeHelper {

	private static final int BUCKET_VOLUME = FluidContainerRegistry.BUCKET_VOLUME;
	private static final String[] FISSION_ISOTOPE_ORES = new String[] {
		"U238", "U235", "U233", "Pu238", "Pu239", "Pu242", "Pu241", "Th232", "Th230",
		"Np236", "Np237", "Am241", "Am242", "Am243", "Cm243", "Cm245", "Cm246", "Cm247",
		"Bk247", "Bk248", "Cf249", "Cf250", "Cf251", "Cf252"
	};
	private static final int REDSTONE_DUST_VOLUME = 100;
	private static final int EUM_DUST_VOLUME = 250;
	private static final InfuserRecipes recipes = new InfuserRecipes();

	// NCRecipeHelper строит набор в конструкторе super(), поэтому список
	// инициализируется здесь, до обращения к нему из остальных методов.
	private List<FluidRecipe> fluidRecipes;

	public InfuserRecipes() {
		super(1, 1);
	}

	public static final InfuserRecipes instance() {
		return recipes;
	}

	@Override
	public void addRecipes() {
		fluidRecipes = new ArrayList<FluidRecipe>();

		// Mekanism: вода превращает грунт и кирпичи обратно в глиняные изделия.
		addFluidRecipe(new ItemStack(Blocks.dirt), FluidRegistry.WATER, BUCKET_VOLUME * 2,
			new ItemStack(Blocks.clay), 1D, 1D);
		addFluidRecipe(new ItemStack(Blocks.grass), FluidRegistry.WATER, BUCKET_VOLUME * 2,
			new ItemStack(Blocks.clay), 1D, 1D);
		addFluidRecipe(new ItemStack(Items.brick), FluidRegistry.WATER, BUCKET_VOLUME * 2,
			new ItemStack(Items.clay_ball), 1D, 1D);
		addFluidRecipe(new ItemStack(Blocks.hardened_clay), FluidRegistry.WATER, BUCKET_VOLUME * 4,
			new ItemStack(Blocks.clay), 4D, 1D);

		// Дополнительные предметные рецепты старого порта оставлены доступными.
		addFluidRecipe(new ItemStack(Blocks.sand, 4), FluidRegistry.WATER, BUCKET_VOLUME,
			new ItemStack(Blocks.clay), 1D, 1D);
		addFluidRecipe(new ItemStack(NCItems.material, 4, 52), FluidRegistry.WATER, BUCKET_VOLUME,
			new ItemStack(Blocks.obsidian), 1D, 1D);

		// Upstream: лёд + 50 mB жидкого гелия -> ядерный лёд.
		if (NuclearCraft.liquidHelium != null && NCBlocks.supercoldIce != null) {
			addFluidRecipe(new ItemStack[] {new ItemStack(Blocks.ice), new ItemStack(Blocks.packed_ice)},
				NuclearCraft.liquidHelium, 50, new ItemStack(NCBlocks.supercoldIce), 0.25D, 0.5D);
		}

		// Upstream: песчаник в энд-жидкости превращается в энд-камень.
		Fluid ender = FluidRegistry.getFluid("ender");
		addFluidRecipe(new ItemStack[] {
			new ItemStack(Blocks.sandstone, 1, 0),
			new ItemStack(Blocks.sandstone, 1, 1),
			new ItemStack(Blocks.sandstone, 1, 2)
		}, ender, EUM_DUST_VOLUME, new ItemStack(Blocks.end_stone), 1D, 1D);

		addOxidationRecipes();
		addFissionCompoundInfusionRecipes();
		addFissionFuelCompoundInfusionRecipes();
		addAlloyInfusionRecipes();
		addTreatedWoodRecipe();
		addRadiationMedicineRecipes();
		addSaltFissionHeaterRecipes();
		addPassiveGeneratorRecipes();
		addTritiumLampRecipe();
	}

	/** Кислородная ветка 2.19d; рецепты без нужной руды пропускаются. */
	private void addOxidationRecipes() {
		Fluid oxygen = FluidRegistry.getFluid("oxygen");
		if (oxygen == null) return;

		addOxidizingRecipe("ingotThorium", oxygen);
		addOxidizingRecipe("dustThorium", oxygen);
		addOxidizingRecipe("ingotManganese", oxygen);
		addOxidizingRecipe("dustManganese", oxygen);
		addOreFluidRecipe("ingotManganeseOxide", oxygen, BUCKET_VOLUME,
			"ingotManganeseDioxide", 1D, 1D);
		addOreFluidRecipe("dustManganeseOxide", oxygen, BUCKET_VOLUME,
			"dustManganeseDioxide", 1D, 1D);
		addOreFluidRecipe("ingotZirconium", oxygen, BUCKET_VOLUME, "ingotZirconia", 1D, 1D);
		addOreFluidRecipe("dustZirconium", oxygen, BUCKET_VOLUME, "dustZirconia", 1D, 1D);
		addOxidizingRecipe("ingotTin", oxygen);
		addOxidizingRecipe("ingotNickel", oxygen);
		addOxidizingRecipe("ingotCobalt", oxygen);
		addOxidizingRecipe("ingotRuthenium", oxygen);
		addOxidizingRecipe("ingotIridium", oxygen);
	}

	private void addOxidizingRecipe(String inputOre, Fluid oxygen) {
		addOreFluidRecipe(inputOre, oxygen, BUCKET_VOLUME, inputOre + "Oxide", 1D, 1D);
	}

	/**
	 * 1.7.10 stores fission isotopes as Base/Oxide/Nitride ore-dictionary
	 * entries rather than the later ingot names used upstream. Add only forms
	 * whose input and output materials are registered in this port.
	 */
	private void addFissionCompoundInfusionRecipes() {
		Fluid oxygen = FluidRegistry.getFluid("oxygen");
		Fluid nitrogen = FluidRegistry.getFluid("nitrogen");
		for (int i = 0; i < FISSION_ISOTOPE_ORES.length; i++) {
			String isotope = FISSION_ISOTOPE_ORES[i];
			if (oxygen != null) {
				addOreFluidRecipe(isotope + "Base", oxygen, BUCKET_VOLUME,
					isotope + "Oxide", 1D, 1D);
			}
			if (nitrogen != null) {
				addOreFluidRecipe(isotope + "Base", nitrogen, BUCKET_VOLUME,
					isotope + "Nitride", 1D, 1D);
			}
		}
	}

	/** Upstream infusion of the legacy Bk/Cf TRISO fuel items into oxide/nitride. */
	private void addFissionFuelCompoundInfusionRecipes() {
		Fluid oxygen = FluidRegistry.getFluid("oxygen");
		Fluid nitrogen = FluidRegistry.getFluid("nitrogen");
		String[] fuels = {"LEB248", "HEB248", "LECf249", "HECf249", "LECf251", "HECf251"};
		for (String fuel : fuels) {
			String trisoOre = "ingot" + fuel + "TRISO";
			if (oxygen != null) addOreFluidRecipe(trisoOre, oxygen, BUCKET_VOLUME,
				"ingot" + fuel + "Oxide", 1D, 1D);
			if (nitrogen != null) addOreFluidRecipe(trisoOre, nitrogen, BUCKET_VOLUME,
				"ingot" + fuel + "Nitride", 1D, 1D);
		}
	}

	/** Redstone Arsenal / Thermal Foundation инфузии из upstream. */
	private void addAlloyInfusionRecipes() {
		addIngotInfusionRecipes("Electrum", "redstone", REDSTONE_DUST_VOLUME * 2, "ElectrumFlux");
		addIngotInfusionRecipes("Shibuichi", "redstone", EUM_DUST_VOLUME, "Signalum");
		addIngotInfusionRecipes("TinSilver", "glowstone", EUM_DUST_VOLUME, "Lumium");
		addIngotInfusionRecipes("LeadPlatinum", "ender", EUM_DUST_VOLUME, "Enderium");
	}

	private void addIngotInfusionRecipes(String input, String fluidName, int amount, String output) {
		Fluid fluid = FluidRegistry.getFluid(fluidName);
		addOreFluidRecipe("ingot" + input, fluid, amount, "ingot" + output, 1D, 1D);
		addOreFluidRecipe("dust" + input, fluid, amount, "dust" + output, 1D, 1D);
	}

	/** Immersive Engineering 1.7 and newer registry spellings are both accepted. */
	private void addTreatedWoodRecipe() {
		Fluid creosote = FluidRegistry.getFluid("creosote");
		Block treatedWood = GameRegistry.findBlock("ImmersiveEngineering", "treatedWood");
		if (treatedWood == null) treatedWood = GameRegistry.findBlock("immersiveengineering", "treated_wood");
		if (treatedWood != null) {
			addFluidRecipe(oreVariants("plankWood"), creosote, 125,
				new ItemStack(treatedWood), 0.25D, 0.5D);
		}
	}

	/** Upstream RadAway recipes; bioplastic and redstone are optional inputs. */
	private void addRadiationMedicineRecipes() {
		Fluid radaway = FluidRegistry.getFluid("radaway");
		Fluid slowRadaway = FluidRegistry.getFluid("radaway_slow");
		// Upstream consumes two bioplastic per RadAway dose.
		addOreInputFluidRecipe("bioplastic", 2, radaway, BUCKET_VOLUME / 4,
			new ItemStack(NCItems.radaway), 1D, 0.5D);
		addOreInputFluidRecipe("bioplastic", 2, slowRadaway, BUCKET_VOLUME / 4,
			new ItemStack(NCItems.radawaySlow), 1D, 0.5D);
		addFluidRecipe(new ItemStack(NCItems.radaway), FluidRegistry.getFluid("redstone"),
			REDSTONE_DUST_VOLUME * 2, new ItemStack(NCItems.radawaySlow), 1D, 0.5D);
	}

	/** Upstream liquid upgrades for the final four salt-fission heater tiers. */
	private void addSaltFissionHeaterRecipes() {
		if (NCBlocks.saltFissionHeater == null || NCBlocks.saltFissionHeater2 == null) return;
		ItemStack standardHeater = new ItemStack(NCBlocks.saltFissionHeater, 1, 0);
		addFluidRecipe(standardHeater, FluidRegistry.getFluid("liquid_nitrogen"), BUCKET_VOLUME,
			new ItemStack(NCBlocks.saltFissionHeater2, 1, 12), 1D, 1D);
		Fluid helium = NuclearCraft.liquidHelium != null
			? NuclearCraft.liquidHelium : FluidRegistry.getFluid("liquid_helium");
		addFluidRecipe(standardHeater, helium, BUCKET_VOLUME,
			new ItemStack(NCBlocks.saltFissionHeater2, 1, 13), 1D, 1D);
		addFluidRecipe(standardHeater, FluidRegistry.getFluid("enderium"), 576,
			new ItemStack(NCBlocks.saltFissionHeater2, 1, 14), 1D, 1D);
		addFluidRecipe(standardHeater, FluidRegistry.getFluid("cryotheum"), BUCKET_VOLUME,
			new ItemStack(NCBlocks.saltFissionHeater2, 1, 15), 1D, 1D);
	}

	/** Upstream water-source, cobblestone-generator and heavy-water recipes. */
	private void addPassiveGeneratorRecipes() {
		if (NCBlocks.waterSource != null) {
			addOreInputFluidRecipe("emptyFrame", FluidRegistry.WATER, BUCKET_VOLUME * 2,
				new ItemStack(NCBlocks.waterSource), 1D, 1D);
			if (NCBlocks.cobblestoneGenerator != null) {
				addFluidRecipe(new ItemStack(NCBlocks.waterSource), FluidRegistry.LAVA, BUCKET_VOLUME,
					new ItemStack(NCBlocks.cobblestoneGenerator), 1D, 1D);
			}
		}
		Fluid heavyWater = NuclearCraft.heavyWater;
		if (heavyWater == null) heavyWater = FluidRegistry.getFluid("heavywater");
		if (heavyWater == null) heavyWater = FluidRegistry.getFluid("heavy_water");
		if (NCBlocks.heavyWaterModerator != null) {
			addOreInputFluidRecipe("emptyFrame", heavyWater, BUCKET_VOLUME,
				new ItemStack(NCBlocks.heavyWaterModerator), 1D, 1D);
		}
	}

	/** Upstream toughened-glass + tritium recipe, when a fluid provider exists. */
	private void addTritiumLampRecipe() {
		Fluid tritium = FluidRegistry.getFluid("tritium");
		if (tritium == null || NCBlocks.tritiumLamp == null) return;
		String glassOre = OreDictionary.getOres("blockGlassHardened").isEmpty()
			? "blockGlass" : "blockGlassHardened";
		addOreInputFluidRecipe(glassOre, tritium, BUCKET_VOLUME,
			new ItemStack(NCBlocks.tritiumLamp), 1D, 1D);
	}

	private void addOreInputFluidRecipe(String inputOre, Fluid fluid, int amount,
			ItemStack output, double timeMultiplier, double powerMultiplier) {
		addOreInputFluidRecipe(inputOre, 1, fluid, amount, output, timeMultiplier, powerMultiplier);
	}

	private void addOreInputFluidRecipe(String inputOre, int itemAmount, Fluid fluid, int amount,
			ItemStack output, double timeMultiplier, double powerMultiplier) {
		if (fluid == null || output == null || itemAmount <= 0) return;
		ItemStack[] inputs = oreVariants(inputOre);
		for (int i = 0; i < inputs.length; i++) inputs[i].stackSize = itemAmount;
		addFluidRecipe(inputs, fluid, amount, output, timeMultiplier, powerMultiplier);
	}

	private void addOreFluidRecipe(String inputOre, Fluid fluid, int amount,
			String outputOre, double timeMultiplier, double powerMultiplier) {
		if (fluid == null) return;
		ItemStack[] inputs = oreVariants(inputOre);
		ArrayList<ItemStack> outputs = OreDictionary.getOres(outputOre);
		if (inputs.length == 0 || outputs == null || outputs.isEmpty()) return;
		addFluidRecipe(inputs, fluid, amount, outputs.get(0).copy(), timeMultiplier, powerMultiplier);
	}

	/** Все зарегистрированные варианты руды с одинаковой единичной дозой. */
	private ItemStack[] oreVariants(String oreName) {
		ArrayList<ItemStack> ores = OreDictionary.getOres(oreName);
		if (ores == null || ores.isEmpty()) return new ItemStack[0];
		ItemStack[] variants = new ItemStack[ores.size()];
		for (int i = 0; i < ores.size(); i++) {
			variants[i] = ores.get(i).copy();
			variants[i].stackSize = 1;
		}
		return variants;
	}

	private void addFluidRecipe(ItemStack input, Fluid fluid, int fluidAmount,
			ItemStack output, double timeMultiplier, double powerMultiplier) {
		addFluidRecipe(new ItemStack[] {input}, fluid, fluidAmount, output, timeMultiplier, powerMultiplier);
	}

	private void addFluidRecipe(ItemStack[] inputs, Fluid fluid, int fluidAmount,
			ItemStack output, double timeMultiplier, double powerMultiplier) {
		if (inputs == null || inputs.length == 0 || fluid == null || fluidAmount <= 0
				|| output == null || timeMultiplier <= 0D || powerMultiplier < 0D) return;

		ArrayList<ItemStack> validInputs = new ArrayList<ItemStack>();
		for (int i = 0; i < inputs.length; i++) {
			if (inputs[i] != null) validInputs.add(inputs[i].copy());
		}
		if (validInputs.isEmpty()) return;

		ItemStack[] inputCopies = validInputs.toArray(new ItemStack[validInputs.size()]);
		ItemStack outputCopy = output.copy();
		addRecipe(inputCopies, outputCopy.copy());
		fluidRecipes.add(new FluidRecipe(inputCopies, new FluidStack(fluid, fluidAmount),
			outputCopy, timeMultiplier, powerMultiplier));
	}

	public List<FluidRecipe> fluidRecipes() {
		return Collections.unmodifiableList(fluidRecipes);
	}

	public FluidRecipe findFluidRecipe(ItemStack item, FluidStack fluid) {
		if (item == null || fluid == null) return null;
		for (int i = 0; i < fluidRecipes.size(); i++) {
			FluidRecipe recipe = fluidRecipes.get(i);
			if (recipe.matches(item, fluid)) return recipe;
		}
		return null;
	}

	public boolean isFluidInput(Fluid fluid) {
		if (fluid == null) return false;
		for (int i = 0; i < fluidRecipes.size(); i++) {
			if (fluidRecipes.get(i).input().getFluid() == fluid) return true;
		}
		return false;
	}

	@Override
	public boolean validInput(ItemStack input) {
		if (super.validInput(input)) return true;
		if (input == null) return false;
		for (int i = 0; i < fluidRecipes.size(); i++) {
			if (fluidRecipes.get(i).matchesItem(input)) return true;
		}
		return false;
	}

	/** Одно преобразование предмета с конкретным количеством входной жидкости. */
	public static final class FluidRecipe {
		private final ItemStack[] itemInputs;
		private final FluidStack input;
		private final ItemStack output;
		private final double timeMultiplier;
		private final double powerMultiplier;

		private FluidRecipe(ItemStack[] itemInputs, FluidStack input, ItemStack output,
				double timeMultiplier, double powerMultiplier) {
			this.itemInputs = new ItemStack[itemInputs.length];
			for (int i = 0; i < itemInputs.length; i++) this.itemInputs[i] = itemInputs[i].copy();
			this.input = input.copy();
			this.output = output.copy();
			this.timeMultiplier = timeMultiplier;
			this.powerMultiplier = powerMultiplier;
		}

		public ItemStack[] itemInputs() {
			ItemStack[] copies = new ItemStack[itemInputs.length];
			for (int i = 0; i < itemInputs.length; i++) copies[i] = itemInputs[i].copy();
			return copies;
		}

		public FluidStack input() { return input.copy(); }
		public ItemStack output() { return output.copy(); }
		public double timeMultiplier() { return timeMultiplier; }
		public double powerMultiplier() { return powerMultiplier; }

		public int itemAmount(ItemStack stack) {
			if (stack == null) return 0;
			for (int i = 0; i < itemInputs.length; i++) {
				if (sameItem(itemInputs[i], stack)) return itemInputs[i].stackSize;
			}
			return 0;
		}

		public boolean matchesItem(ItemStack stack) {
			return itemAmount(stack) > 0;
		}

		public boolean matches(ItemStack stack, FluidStack fluid) {
			return stack != null && fluid != null && matchesItem(stack)
				&& stack.stackSize >= itemAmount(stack) && input.isFluidEqual(fluid)
				&& fluid.amount >= input.amount;
		}

		private static boolean sameItem(ItemStack first, ItemStack second) {
			return first != null && second != null && first.getItem() == second.getItem()
				&& (first.getItemDamage() == second.getItemDamage()
					|| first.getItemDamage() == OreDictionary.WILDCARD_VALUE
					|| second.getItemDamage() == OreDictionary.WILDCARD_VALUE);
		}
	}
}
