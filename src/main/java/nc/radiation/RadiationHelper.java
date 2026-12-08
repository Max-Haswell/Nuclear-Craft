package nc.radiation;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumChatFormatting;

/**
 * Текстовые помощники для радиации.
 *
 * В 2.19d счётчик Гейгера и эффекты сравнивают дозу с порогами и красят
 * показатель в зависимости от опасности. Здесь та же логика, но без
 * capability-слоя: данные лежат в {@link RadiationPlayerData}.
 */
public final class RadiationHelper {
	
	/** Порог «ничего не происходит» в мкрад — 1% от порога вреда. */
	public static final double NEGLIGIBLE = 10D;
	
	private RadiationHelper() {}
	
	/** Данные игрока; если игрок только что вошёл — навешиваем их. */
	public static RadiationPlayerData data(EntityPlayer player) {
		if (player == null) return null;
		RadiationPlayerData data = RadiationPlayerData.get(player);
		if (data == null) {
			RadiationPlayerData.attach(player);
			data = RadiationPlayerData.get(player);
		}
		return data;
	}
	
	/** Накопленная доза в «радах» — 1 рад = 1000 мкрад. */
	public static String rads(double microrads) {
		return Math.round(microrads / 1000D) + " Rad";
	}
	
	/** Облучённость в радах за тик. */
	public static String radsPerTick(double microrads) {
		return Math.round(microrads / 1000D) + " Rad/t";
	}
	
	/** Цвет дозы: серый, жёлтый, красный — как у индикатора 2.19d. */
	public static EnumChatFormatting color(double microrads) {
		if (microrads < NEGLIGIBLE) return EnumChatFormatting.GRAY;
		if (microrads < 100000D) return EnumChatFormatting.YELLOW;
		return EnumChatFormatting.RED;
	}
	
	/** Доля от смертельного порога, %. */
	public static int percent(double microrads, double lethal) {
		if (lethal <= 0D) return 0;
		return (int) Math.min(100D, Math.round(microrads * 100D / lethal));
	}
}
