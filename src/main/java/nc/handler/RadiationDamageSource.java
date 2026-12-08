package nc.handler;

import net.minecraft.util.DamageSource;

/**
 * Источник урона от облучения.
 *
 * Отдельный тип нужен, чтобы смерть от радиации отличалась от голода или
 * падения, и чтобы броня от неё не спасала — дозу снимает только лекарство.
 */
public final class RadiationDamageSource extends DamageSource {
	
	private static RadiationDamageSource instance;
	
	private RadiationDamageSource(String name) {
		super(name);
		setDamageBypassesArmor();
		setDamageIsAbsolute();
	}
	
	public static DamageSource get() {
		if (instance == null) instance = new RadiationDamageSource("nuclearCraftRadiation");
		return instance;
	}
}
