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
		addAlloyInfusionRecipes();
		addTreatedWoodRecipe();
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
