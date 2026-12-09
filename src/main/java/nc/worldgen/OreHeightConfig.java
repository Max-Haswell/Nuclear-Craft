package nc.worldgen;

import net.minecraftforge.common.config.Configuration;

/**
 * Нижняя граница генерации руды — перенос {@code ore_min_height} из 2.19d.
 *
 * В порте руды генерировались от нуля до «максимальной высоты»: в апстриме
 * каждая руда задаётся парой «от и до», и у урана с торием нижняя граница не
 * ноль. Из-за этого уран появлялся прямо у бедрока и в пещерах рядом с
 * деревнями. Значения читаются из того же конфига, что и остальные настройки
 * руд, но в отдельном разделе, чтобы не переписывать существующий
 * {@code 0.x: <Ore> Ore}.
 */
public final class OreHeightConfig {

	private OreHeightConfig() {}

	/** Нижняя граница по индексам порта: медь, олово, свинец, серебро, уран, торий, литий, бор, магний. */
	public static final int[] MIN_HEIGHT = new int[9];

	/** Заполняется при чтении конфига; по умолчанию — 0, как было до переноса. */
	public static void load(Configuration config) {
		MIN_HEIGHT[0] = config.getInt("Min Height", "0.0: Copper Ore", 0, 0, 255, "Нижняя граница генерации медной руды");
		MIN_HEIGHT[1] = config.getInt("Min Height", "0.1: Tin Ore", 0, 0, 255, "Нижняя граница генерации оловянной руды");
		MIN_HEIGHT[2] = config.getInt("Min Height", "0.2: Lead Ore", 0, 0, 255, "Нижняя граница генерации свинцовой руды");
		MIN_HEIGHT[3] = config.getInt("Min Height", "0.3: Silver Ore", 0, 0, 255, "Нижняя граница генерации серебряной руды");
		MIN_HEIGHT[4] = config.getInt("Min Height", "0.4: Uranium Ore", 4, 0, 255, "Нижняя граница генерации урановой руды");
		MIN_HEIGHT[5] = config.getInt("Min Height", "0.5: Thorium Ore", 4, 0, 255, "Нижняя граница генерации ториевой руды");
		MIN_HEIGHT[6] = config.getInt("Min Height", "0.6: Lithium Ore", 0, 0, 255, "Нижняя граница генерации литиевой руды");
		MIN_HEIGHT[7] = config.getInt("Min Height", "0.7: Boron Ore", 0, 0, 255, "Нижняя граница генерации боровой руды");
		MIN_HEIGHT[8] = config.getInt("Min Height", "0.8: Magnesium Ore", 0, 0, 255, "Нижняя граница генерации магниевой руды");
	}

	/** Безопасное чтение: 0, если индекс вне таблицы. */
	public static int of(int index) {
		return index >= 0 && index < MIN_HEIGHT.length ? MIN_HEIGHT[index] : 0;
	}
}
