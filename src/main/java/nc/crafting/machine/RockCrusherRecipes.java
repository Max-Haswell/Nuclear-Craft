package nc.crafting.machine;

import java.util.ArrayList;
import java.util.List;

import cpw.mods.fml.common.Loader;
import nc.NuclearCraft;
import nc.crafting.NCRecipeHelper;
import nc.crafting.recipe.MachineRecipe;
import nc.crafting.recipe.RecipeInput;
import nc.crafting.recipe.RecipeOutput;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

/**
 * Recipes for the Rock Crusher. Native 1.7.10 recipes retain their guaranteed
 * output and optional by-products; compatible 2.19d stone recipes use three
 * independent chance outputs and are registered only when their Ore Dictionary
 * input blocks exist in the modpack.
 */
public class RockCrusherRecipes extends NCRecipeHelper {

	private static final RockCrusherRecipes recipes = new RockCrusherRecipes();

	public RockCrusherRecipes() {
		super(1, 3);
	}

	public static final NCRecipeHelper instance() {
		return recipes;
	}

	public void addRecipes() {
		// --- ordinary 1.7.10 rocks ---
		crush(new ItemStack(Blocks.stone, 1), new ItemStack(Blocks.cobblestone, 1),
			"dustRhodochrosite", 1, 0.30F, "dustQuartz", 1, 0.15F);
		crush(new ItemStack(Blocks.cobblestone, 1), new ItemStack(Blocks.gravel, 1),
			"dustQuartz", 1, 0.20F, "dustObsidian", 1, 0.05F);
		crush(new ItemStack(Blocks.gravel, 1), new ItemStack(Blocks.sand, 1),
			"dustQuartz", 1, 0.35F, "dustCoal", 1, 0.05F);
		crush(new ItemStack(Blocks.sand, 1), new ItemStack(Blocks.sand, 2),
			"dustQuartz", 1, 0.50F, "dustDiamond", 1, 0.02F);
		crush(new ItemStack(Blocks.sandstone, 1), new ItemStack(Blocks.sand, 4),
			"dustBarite", 1, 0.10F, "dustQuartz", 1, 0.10F);
		crush(new ItemStack(Blocks.obsidian, 1), new ItemStack(Blocks.gravel, 2),
			"dustObsidian", 1, 0.60F, "dustDiamond", 1, 0.10F);

		// --- NC ores: guaranteed two dust, with a 50% bonus dust ---
		ore("Copper");
		ore("Tin");
		ore("Lead");
		ore("Silver");
		ore("Uranium");
		ore("Thorium");
		ore("Boron");
		ore("Lithium");
		ore("Magnesium");

		// 2.19d stone recipes. In 1.7.10 these rock types are mod-provided.
		// The alternate flag changes granite/andesite only; QMD's coal
		// substitution is specific to Soulless Sandstone in upstream.
		if (NuclearCraft.rockCrusherAlternate) {
			addChanceOnlyRecipe(new String[] {"stoneGranite", "stoneGranitePolished"},
				new String[] {"dustRhodochrosite", "dustRhodochrosite", "dustVilliaumite"},
				new int[] {2, 2, 1}, new float[] {0.20F, 0.20F, 0.35F});
			addChanceOnlyRecipe(new String[] {"stoneAndesite", "stoneAndesitePolished"},
				new String[] {"dustBeryllium", "dustBeryllium", "dustArsenic"},
				new int[] {2, 2, 1}, new float[] {0.20F, 0.20F, 0.30F});
		} else {
			addChanceOnlyRecipe(new String[] {"stoneGranite", "stoneGranitePolished"},
				new String[] {"dustRhodochrosite", "dustSulfur", "dustVilliaumite"},
				new int[] {2, 2, 1}, new float[] {0.40F, 0.30F, 0.35F});
			addChanceOnlyRecipe(new String[] {"stoneAndesite", "stoneAndesitePolished"},
				new String[] {"dustBeryllium", "dustAlugentum", "dustArsenic"},
				new int[] {2, 2, 1}, new float[] {0.40F, 0.30F, 0.30F});
		}
		addChanceOnlyRecipe(new String[] {"stoneDiorite", "stoneDioritePolished"},
			new String[] {"dustZirconium", "dustFluorite", "dustCarobbiite"},
			new int[] {2, 2, 1}, new float[] {0.50F, 0.45F, 0.70F});
		String soullessSecondary = Loader.isModLoaded("qmd") ? "dustCoal" : "dustNichromite";
		addChanceOnlyRecipe(new String[] {"blockSoullessSandstone", "blockSoullessSand"},
			new String[] {"dustBarite", soullessSecondary, "dustDysprholminite"},
			new int[] {1, 1, 1}, new float[] {0.80F, 0.60F, 0.40F});
	}

	/** One guaranteed output plus zero or more independent chance by-products. */
	private void crush(ItemStack input, ItemStack output, String bonus1, int amount1, float chance1,
			String bonus2, int amount2, float chance2) {
		List<RecipeInput> inputs = new ArrayList<RecipeInput>();
		inputs.add(RecipeInput.of(input.copy()));
		List<RecipeOutput> outputs = new ArrayList<RecipeOutput>();
		outputs.add(RecipeOutput.of(output.copy()));
		addChanceOutput(outputs, bonus1, amount1, chance1);
		addChanceOutput(outputs, bonus2, amount2, chance2);
		addRecipe(new MachineRecipe(inputs, outputs, 0));
	}

	/** Register an upstream recipe whose three outputs are all chance-based. */
	private void addChanceOnlyRecipe(String[] inputOreNames, String[] outputOreNames,
			int[] amounts, float[] chances) {
		if (inputOreNames == null || outputOreNames == null || amounts == null || chances == null
				|| outputOreNames.length != amounts.length || amounts.length != chances.length) return;

		ItemStack[] inputVariants = oreVariants(inputOreNames);
		if (inputVariants.length == 0) return;

		List<RecipeInput> inputs = new ArrayList<RecipeInput>();
		inputs.add(RecipeInput.of(inputVariants));
		List<RecipeOutput> outputs = new ArrayList<RecipeOutput>();
		for (int i = 0; i < outputOreNames.length; i++) {
			if (amounts[i] < 1 || chances[i] <= 0F || chances[i] > 1F) return;
			ItemStack output = firstOreStack(outputOreNames[i]);
			if (output == null) return;
			outputs.add(RecipeOutput.chance(output, amounts[i], chances[i]));
		}
		if (!outputs.isEmpty()) addRecipe(new MachineRecipe(inputs, outputs, 0));
	}

	/** Add a bonus only if its output material is registered. */
	private void addChanceOutput(List<RecipeOutput> outputs, String ore, int amount, float chance) {
		ItemStack bonus = firstOreStack(ore);
		if (bonus != null) outputs.add(RecipeOutput.chance(bonus, amount, chance));
	}

	/** NC ore: two guaranteed dust and one 50% bonus dust. */
	private void ore(String type) {
		ArrayList<ItemStack> ores = OreDictionary.getOres("ore" + type);
		ArrayList<ItemStack> dusts = OreDictionary.getOres("dust" + type);
		if (ores.isEmpty() || dusts.isEmpty()) return;
		ItemStack input = ores.get(0).copy();
		ItemStack guaranteed = dusts.get(0).copy();
		guaranteed.stackSize = 2;
		ItemStack bonus = dusts.get(0).copy();
		bonus.stackSize = 1;

		List<RecipeInput> inputs = new ArrayList<RecipeInput>();
		inputs.add(RecipeInput.of(input));
		List<RecipeOutput> outputs = new ArrayList<RecipeOutput>();
		outputs.add(RecipeOutput.of(guaranteed));
		outputs.add(RecipeOutput.chance(bonus, 1, 0.50F));
		addRecipe(new MachineRecipe(inputs, outputs, 0));
	}

	/** Alternative modded block items accepted for a stone Ore Dictionary group. */
	private ItemStack[] oreVariants(String[] oreNames) {
		ArrayList<ItemStack> variants = new ArrayList<ItemStack>();
		for (int i = 0; i < oreNames.length; i++) {
			ArrayList<ItemStack> ores = OreDictionary.getOres(oreNames[i]);
			for (int j = 0; j < ores.size(); j++) {
				ItemStack candidate = ores.get(j);
				if (candidate == null || candidate.getItem() == null || isExistingRockInput(candidate)) continue;
				boolean duplicate = false;
				for (int k = 0; k < variants.size(); k++) {
					if (sameType(variants.get(k), candidate)) {
						duplicate = true;
						break;
					}
				}
				if (duplicate) continue;
				ItemStack copy = candidate.copy();
				copy.stackSize = 1;
				variants.add(copy);
			}
		}
		return variants.toArray(new ItemStack[variants.size()]);
	}

	/** Do not shadow the existing recipes for vanilla stone and its products. */
	private boolean isExistingRockInput(ItemStack candidate) {
		return sameType(candidate, new ItemStack(Blocks.stone))
			|| sameType(candidate, new ItemStack(Blocks.cobblestone))
			|| sameType(candidate, new ItemStack(Blocks.gravel))
			|| sameType(candidate, new ItemStack(Blocks.sand))
			|| sameType(candidate, new ItemStack(Blocks.sandstone))
			|| sameType(candidate, new ItemStack(Blocks.obsidian));
	}

	/** First item in an ore-dictionary entry, or {@code null} if it is absent. */
	private ItemStack firstOreStack(String oreName) {
		if (oreName == null) return null;
		ArrayList<ItemStack> ores = OreDictionary.getOres(oreName);
		if (ores.isEmpty() || ores.get(0) == null) return null;
		ItemStack stack = ores.get(0).copy();
		stack.stackSize = 1;
		return stack;
	}

	private boolean sameType(ItemStack first, ItemStack second) {
		return first != null && second != null && first.getItem() == second.getItem()
			&& first.getItemDamage() == second.getItemDamage();
	}
}
