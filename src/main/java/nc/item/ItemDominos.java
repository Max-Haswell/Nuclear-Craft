package nc.item;

import net.minecraft.potion.PotionEffect;

public class ItemDominos extends ItemFoodNC {
	
	public ItemDominos(int food, float saturation, boolean wolfFood, String nam, String... lines) {
		super(food, saturation, wolfFood, nam, lines);
	}

	public ItemDominos(int food, float saturation, boolean wolfFood, PotionEffect[] effects,
			String nam, String... lines) {
		super(food, saturation, wolfFood, effects, nam, lines);
	}
}
