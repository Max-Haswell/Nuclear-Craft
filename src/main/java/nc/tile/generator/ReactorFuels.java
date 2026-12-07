package nc.tile.generator;

import nc.NuclearCraft;

/**
 * Базовые параметры топлива для реакторов деления.
 *
 * Раньше в обычном и паровом реакторах лежали две одинаковые цепочки
 * «if (fueltype == N) { baseRF = NuclearCraft.baseRF...; baseFuel = ...; baseHeat = ...; }»
 * по сорок типов топлива. Таблица вынесена сюда, а значения по-прежнему
 * берутся из конфига при каждом обращении.
 */
public final class ReactorFuels {
	
	private ReactorFuels() {}
	
	/** Набор настроек для типа топлива (индекс — значение fueltype). */
	private static final String[] SET = {
		null,
		"LEU", "HEU", "LEP", "HEP", "MOX", "TBU", "LEU", "HEU", "LEP", "HEP",
		"MOX", "LEUOx", "HEUOx", "LEPOx", "HEPOx", "LEUOx", "HEUOx", "LEPOx", "HEPOx", "LEN",
		"HEN", "LEA", "HEA", "LEC", "HEC", "LEC", "HEC", "LEC", "HEC", "LENOx",
		"HENOx", "LEAOx", "HEAOx", "LECOx", "HECOx", "LECOx", "HECOx", "LECOx", "HECOx", "TBUOx"
	};
	
	/** Набор настроек топлива или null, если тип неизвестен. */
	public static String set(int fueltype) {
		return fueltype > 0 && fueltype < SET.length ? SET[fueltype] : null;
	}
	
	/** Базовая мощность (RF) для типа топлива. */
	public static double rf(int fueltype) { return value(fueltype, 0); }
	
	/** Базовый расход топлива для типа топлива. */
	public static double fuelAmount(int fueltype) { return value(fueltype, 1); }
	
	/** Базовое тепло для типа топлива. */
	public static double heat(int fueltype) { return value(fueltype, 2); }
	
	private static double value(int fueltype, int kind) {
		String s = set(fueltype);
		if (s == null) return 0;
		
		if (s.equals("LEU"))   return kind == 0 ? NuclearCraft.baseRFLEU   : kind == 1 ? NuclearCraft.baseFuelLEU   : NuclearCraft.baseHeatLEU;
		if (s.equals("HEU"))   return kind == 0 ? NuclearCraft.baseRFHEU   : kind == 1 ? NuclearCraft.baseFuelHEU   : NuclearCraft.baseHeatHEU;
		if (s.equals("LEP"))   return kind == 0 ? NuclearCraft.baseRFLEP   : kind == 1 ? NuclearCraft.baseFuelLEP   : NuclearCraft.baseHeatLEP;
		if (s.equals("HEP"))   return kind == 0 ? NuclearCraft.baseRFHEP   : kind == 1 ? NuclearCraft.baseFuelHEP   : NuclearCraft.baseHeatHEP;
		if (s.equals("MOX"))   return kind == 0 ? NuclearCraft.baseRFMOX   : kind == 1 ? NuclearCraft.baseFuelMOX   : NuclearCraft.baseHeatMOX;
		if (s.equals("TBU"))   return kind == 0 ? NuclearCraft.baseRFTBU   : kind == 1 ? NuclearCraft.baseFuelTBU   : NuclearCraft.baseHeatTBU;
		if (s.equals("LEUOx")) return kind == 0 ? NuclearCraft.baseRFLEUOx : kind == 1 ? NuclearCraft.baseFuelLEUOx : NuclearCraft.baseHeatLEUOx;
		if (s.equals("HEUOx")) return kind == 0 ? NuclearCraft.baseRFHEUOx : kind == 1 ? NuclearCraft.baseFuelHEUOx : NuclearCraft.baseHeatHEUOx;
		if (s.equals("LEPOx")) return kind == 0 ? NuclearCraft.baseRFLEPOx : kind == 1 ? NuclearCraft.baseFuelLEPOx : NuclearCraft.baseHeatLEPOx;
		if (s.equals("HEPOx")) return kind == 0 ? NuclearCraft.baseRFHEPOx : kind == 1 ? NuclearCraft.baseFuelHEPOx : NuclearCraft.baseHeatHEPOx;
		if (s.equals("LEN"))   return kind == 0 ? NuclearCraft.baseRFLEN   : kind == 1 ? NuclearCraft.baseFuelLEN   : NuclearCraft.baseHeatLEN;
		if (s.equals("HEN"))   return kind == 0 ? NuclearCraft.baseRFHEN   : kind == 1 ? NuclearCraft.baseFuelHEN   : NuclearCraft.baseHeatHEN;
		if (s.equals("LEA"))   return kind == 0 ? NuclearCraft.baseRFLEA   : kind == 1 ? NuclearCraft.baseFuelLEA   : NuclearCraft.baseHeatLEA;
		if (s.equals("HEA"))   return kind == 0 ? NuclearCraft.baseRFHEA   : kind == 1 ? NuclearCraft.baseFuelHEA   : NuclearCraft.baseHeatHEA;
		if (s.equals("LEC"))   return kind == 0 ? NuclearCraft.baseRFLEC   : kind == 1 ? NuclearCraft.baseFuelLEC   : NuclearCraft.baseHeatLEC;
		if (s.equals("HEC"))   return kind == 0 ? NuclearCraft.baseRFHEC   : kind == 1 ? NuclearCraft.baseFuelHEC   : NuclearCraft.baseHeatHEC;
		if (s.equals("LENOx")) return kind == 0 ? NuclearCraft.baseRFLENOx : kind == 1 ? NuclearCraft.baseFuelLENOx : NuclearCraft.baseHeatLENOx;
		if (s.equals("HENOx")) return kind == 0 ? NuclearCraft.baseRFHENOx : kind == 1 ? NuclearCraft.baseFuelHENOx : NuclearCraft.baseHeatHENOx;
		if (s.equals("LEAOx")) return kind == 0 ? NuclearCraft.baseRFLEAOx : kind == 1 ? NuclearCraft.baseFuelLEAOx : NuclearCraft.baseHeatLEAOx;
		if (s.equals("HEAOx")) return kind == 0 ? NuclearCraft.baseRFHEAOx : kind == 1 ? NuclearCraft.baseFuelHEAOx : NuclearCraft.baseHeatHEAOx;
		if (s.equals("LECOx")) return kind == 0 ? NuclearCraft.baseRFLECOx : kind == 1 ? NuclearCraft.baseFuelLECOx : NuclearCraft.baseHeatLECOx;
		if (s.equals("HECOx")) return kind == 0 ? NuclearCraft.baseRFHECOx : kind == 1 ? NuclearCraft.baseFuelHECOx : NuclearCraft.baseHeatHECOx;
		if (s.equals("TBUOx")) return kind == 0 ? NuclearCraft.baseRFTBUOx : kind == 1 ? NuclearCraft.baseFuelTBUOx : NuclearCraft.baseHeatTBUOx;
		return 0;
	}
}
