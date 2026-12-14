package nc.tile.generator;

import nc.NuclearCraft;

/**
 * Базовые параметры топлива для реакторов деления.
 *
 * Раньше в обычном и паровом реакторах лежали две одинаковые цепочки
 * «if (fueltype == N) { baseRF = NuclearCraft.baseRF...; baseFuel = ...; baseHeat = ...; }»
 * по сорок типов топлива. Новые типы добавляются в конец таблицы, чтобы не менять
 * старые NBT-индексы; значения параметров берутся из конфига при каждом обращении.
 */
public final class ReactorFuels {
	
	private ReactorFuels() {}
	
	/** Cell and display-name tables share the stable legacy fueltype order. */
	public static final String[] CELL_TYPES = new String[] {
		"LEU235Cell", "HEU235Cell", "LEP239Cell", "HEP239Cell",
		"MOX239Cell", "TBUCell", "LEU233Cell", "HEU233Cell",
		"LEP241Cell", "HEP241Cell", "MOX241Cell", "LEU235CellOxide",
		"HEU235CellOxide", "LEP239CellOxide", "HEP239CellOxide", "LEU233CellOxide",
		"HEU233CellOxide", "LEP241CellOxide", "HEP241CellOxide", "LEN236Cell",
		"HEN236Cell", "LEA242Cell", "HEA242Cell", "LEC243Cell",
		"HEC243Cell", "LEC245Cell", "HEC245Cell", "LEC247Cell",
		"HEC247Cell", "LEN236CellOxide", "HEN236CellOxide", "LEA242CellOxide",
		"HEA242CellOxide", "LEC243CellOxide", "HEC243CellOxide", "LEC245CellOxide",
		"HEC245CellOxide", "LEC247CellOxide", "HEC247CellOxide", "TBUCellOxide",
		"LEB248CellOxide", "HEB248CellOxide", "LECf249CellOxide", "HECf249CellOxide",
		"LECf251CellOxide", "HECf251CellOxide", "LEB248CellNitride", "HEB248CellNitride",
		"LECf249CellNitride", "HECf249CellNitride", "LECf251CellNitride", "HECf251CellNitride",
		"LEB248CellZA", "HEB248CellZA", "LECf249CellZA", "HECf249CellZA",
		"LECf251CellZA", "HECf251CellZA"
	};

	public static final String[] FUEL_TYPES = new String[] {
		"LEU", "HEU", "LEP", "HEP",
		"MOX", "TBU", "LEU", "HEU",
		"LEP", "HEP", "MOX", "LEU-Ox",
		"HEU-Ox", "LEP-Ox", "HEP-Ox", "LEU-Ox",
		"HEU-Ox", "LEP-Ox", "HEP-Ox", "LEN",
		"HEN", "LEA", "HEA", "LEC",
		"HEC", "LEC", "HEC", "LEC",
		"HEC", "LEN-Ox", "HEN-Ox", "LEA-Ox",
		"HEA-Ox", "LEC-Ox", "HEC-Ox", "LEC-Ox",
		"HEC-Ox", "LEC-Ox", "HEC-Ox", "TBU-Ox",
		"LEB248Oxide", "HEB248Oxide", "LECf249Oxide", "HECf249Oxide",
		"LECf251Oxide", "HECf251Oxide", "LEB248Nitride", "HEB248Nitride",
		"LECf249Nitride", "HECf249Nitride", "LECf251Nitride", "HECf251Nitride",
		"LEB248ZA", "HEB248ZA", "LECf249ZA", "HECf249ZA",
		"LECf251ZA", "HECf251ZA"
	};

	// Bk/Cf legacy cells use the existing LEC/HEC and LEC-Ox/HEC-Ox config profiles.
	private static final String[] SET = {
		null,
		"LEU", "HEU", "LEP", "HEP",
		"MOX", "TBU", "LEU", "HEU",
		"LEP", "HEP", "MOX", "LEUOx",
		"HEUOx", "LEPOx", "HEPOx", "LEUOx",
		"HEUOx", "LEPOx", "HEPOx", "LEN",
		"HEN", "LEA", "HEA", "LEC",
		"HEC", "LEC", "HEC", "LEC",
		"HEC", "LENOx", "HENOx", "LEAOx",
		"HEAOx", "LECOx", "HECOx", "LECOx",
		"HECOx", "LECOx", "HECOx", "TBUOx",
		"LECOx", "HECOx", "LECOx", "HECOx",
		"LECOx", "HECOx", "LEC", "HEC",
		"LEC", "HEC", "LEC", "HEC",
		"LEC", "HEC", "LEC", "HEC",
		"LEC", "HEC"
	};

	static {
		if (CELL_TYPES.length != FUEL_TYPES.length || SET.length != CELL_TYPES.length + 1) {
			throw new ExceptionInInitializerError("Legacy fission fuel tables have inconsistent lengths");
		}
	}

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
