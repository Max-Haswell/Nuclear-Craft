package nc.crafting.multiblock;

import nc.crafting.NCRecipeHelper;
import nc.item.NCItems;
import net.minecraft.item.ItemStack;

/** TRISO fuel consumption recipes for the Pebble Fission fuel chambers. */
public class PebbleFissionRecipes extends NCRecipeHelper {

	private PebbleFissionRecipes() {
		super(1, 1);
	}

	public static PebbleFissionRecipes instance() {
		return Holder.INSTANCE;
	}

	private static final class Holder {
		private static final PebbleFissionRecipes INSTANCE = new PebbleFissionRecipes();
	}

	@Override
	public void addRecipes() {
		for (int code = 0; code < PebbleFissionFuelData.fuelCount(); code++) {
			PebbleFissionFuelData.FuelInfo fuel = PebbleFissionFuelData.fuelInfo(code);
			if (fuel != null) {
				addRecipe(new ItemStack(NCItems.fuel, 1, fuel.fuelMeta),
					new ItemStack(NCItems.fuel, 1, fuel.depletedMeta));
			}
		}
	}
}
