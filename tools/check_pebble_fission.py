#!/usr/bin/env python3
"""Static regression checks for Pebble Fission mechanics and 2o.9.7 fuel data."""

from pathlib import Path
import re
import struct

ROOT = Path(__file__).resolve().parents[1]


def read(relative_path):
    return (ROOT / relative_path).read_text(encoding="utf-8")


def method_body(source, signature):
    start = source.index(signature)
    opening = source.index("{", start)
    depth = 0
    for index in range(opening, len(source)):
        if source[index] == "{":
            depth += 1
        elif source[index] == "}":
            depth -= 1
            if depth == 0:
                return source[opening + 1:index]
    raise AssertionError("Unclosed method body: " + signature)


model = read("src/main/java/nc/crafting/multiblock/PebbleFissionBurnModel.java")
config = read("src/main/java/nc/NCConfig.java")
main = read("src/main/java/nc/NuclearCraft.java")
solid = read("src/main/java/nc/tile/multiblock/TileSolidFission.java")
pebble = read("src/main/java/nc/tile/multiblock/TilePebbleFission.java")
cooler = read("src/main/java/nc/tile/multiblock/TilePebbleFissionCooler.java")
docs = read("ОПИСАНИЯ.md")

assert "MAX_BURN_SPEED = 64D" in model
assert "availableCooling >= rawHeating" in model
assert "availableCooling / rawHeating" in model
assert "1D / undercoolingLifetimeFactor" in model
assert '"Pebble Fuel Cooling Efficiency Leniency"' in config
assert re.search(r"pebbleFissionCoolingEfficiencyLeniency\s*=\s*10", main), "Expected upstream leniency default 10"
assert "NuclearCraft.pebbleFissionCoolingEfficiencyLeniency" in config

prepare = method_body(pebble, "protected void prepareFuelBurnProgress(FluxState flux)")
assert "flux.valid[i]" in prepare and "flux.critical[i]" in prepare
assert "fuel.scaledHeat()" in prepare and "fuelHeatLineMultiplier(lines)" in prepare
assert "cooler.availableCooling()" in prepare
assert "PebbleFissionBurnModel.burnSpeedMultiplier" in prepare
assert "fuel instanceof PebbleFissionFuelData.FuelInfo ? fuelBurnSpeedMultiplier : 1D" in method_body(
    pebble, "protected double fuelBurnProgressMultiplier(")
assert "protected double fuelBurnProgressMultiplier(int[] cell, SolidFissionRecipes.FuelInfo fuel) { return 1D; }" in solid

available = method_body(cooler, "public int availableCooling()")
assert "ThermalCycleRecipes.findGasCoolerRecipe(stored)" in available
assert "stored.amount < inputs[0].amount" in available
assert "outputTank.getCapacity() - outputTank.getFluidAmount() < outputs[0].amount" in available
assert "return coolingRate(stored.getFluid());" in available

tick = method_body(solid, "protected void tickMachine()")
assert "prepareFuelBurnProgress(flux)" in tick
assert "state.fractionalBurnProgress + fuelBurnProgressMultiplier(cell, fuel)" in tick
assert "while (accumulatedProgress >= burnTime)" in tick
assert "if (!canRunFuelCell(cell, fuel))" in tick
assert "state.burnProgress = progress" in tick
assert 'tag.getDouble("fractionalProgress")' in solid
assert 'tag.setDouble("fractionalProgress", state.fractionalBurnProgress)' in solid
assert "partialBurnProgress" in tick

# Exercise the documented upstream ratio and the defensive zero-cooling cap.
def expected_speed(raw_heating, cooling, leniency):
    if raw_heating <= 0:
        return 1.0
    available = max(0.0, cooling) + max(0.0, leniency)
    factor = 1.0 if available >= raw_heating else max(1.0 / 64.0, available / raw_heating)
    return 1.0 / factor

assert expected_speed(100, 90, 10) == 1.0
assert expected_speed(200, 90, 10) == 2.0
assert expected_speed(1000, 0, 0) == 64.0
assert expected_speed(0, 0, 0) == 1.0
assert "Pebble Fuel Cooling Efficiency Leniency" in docs

# Keep the 21 upstream TRISO profiles, item ranges, recipes, assets and locales aligned.
fuel_data = read("src/main/java/nc/crafting/multiblock/PebbleFissionFuelData.java")
item_fuel = read("src/main/java/nc/item/ItemFuel.java")
registry = read("src/main/java/nc/NCRegistry.java")
recipe_registry = read("src/main/java/nc/NCRecipeRegistry.java")
assembler = read("src/main/java/nc/crafting/machine/AssemblerRecipes.java")
radiation = read("src/main/java/nc/radiation/RadiationSources.java")


def java_array(source, name, value_pattern):
    match = re.search(rf"{name}\s*=\s*\{{(.*?)\}};", source, re.S)
    assert match, "Missing Java array: " + name
    return re.findall(value_pattern, match.group(1))


def java_int_array(source, name):
    return [int(value) for value in java_array(source, name, r"-?\d+")]


fuel_names = java_array(fuel_data, "NAMES", r'"([^"]+)"')
added_names = [
    "TBU", "LEU233", "HEU233", "LEU235", "HEU235", "LEN236", "HEN236",
    "LEP239", "HEP239", "LEP241", "HEP241", "MIX239", "MIX241", "LEA242",
    "HEA242", "LECm243", "HECm243", "LECm245", "HECm245", "LECm247", "HECm247",
]
assert fuel_names[:6] == ["LEB248", "HEB248", "LECf249", "HECf249", "LECf251", "HECf251"]
assert fuel_names[6:] == added_names and len(fuel_names) == 27
for constant, value in (
    ("FIRST_ADDED_FUEL_META", 225), ("FIRST_ADDED_DEPLETED_META", 246),
    ("FIRST_ADDED_PELLET_META", 267), ("FIRST_ADDED_CARBIDE_PELLET_META", 288),
    ("ITEM_META_COUNT", 309),
):
    assert re.search(rf"{constant} = {value};", fuel_data), f"Incorrect {constant}"
assert java_int_array(fuel_data, "FUEL_METAS")[6:] == list(range(225, 246))
assert java_int_array(fuel_data, "CELL_METAS")[6:] == list(range(225, 246))
assert java_int_array(fuel_data, "DEPLETED_METAS")[6:] == list(range(246, 267))
assert "super(\"fuel\", \"fuel\", PebbleFissionFuelData.ITEM_META_COUNT)" in item_fuel
for ore_entry in (
    '"ingot" + name + "TRISO"', '"ingotDepleted" + name + "TRISO"',
    'PebbleFissionFuelData.addedPelletMeta(fuel)',
    'PebbleFissionFuelData.addedCarbidePelletMeta(fuel)',
):
    assert ore_entry in registry, "Missing Pebble fuel Ore Dictionary mapping: " + ore_entry
assert "PebbleFissionFuelData.addedProfileCount()" in assembler
assert 'oreStack("ingot" + fuel + "Carbide", 9)' in assembler

pellet_recipes = method_body(recipe_registry, "private static void addPebbleFuelPelletRecipes()")
pellet_ingredients = {}
for name, pattern in (
    ("fertile", r'"([^"]+)"'), ("fissile", r'"([^"]+)"'),
    ("fertileAmounts", r"(\d+)"), ("fissileAmounts", r"(\d+)"),
):
    values = java_array(pellet_recipes, name, pattern)
    assert len(values) == 21, f"Expected 21 {name} entries, got {len(values)}"
    pellet_ingredients[name] = values
fertile_amounts = [int(value) for value in pellet_ingredients["fertileAmounts"]]
fissile_amounts = [int(value) for value in pellet_ingredients["fissileAmounts"]]
assert all(fertile + fissile == 9 for fertile, fissile in zip(fertile_amounts, fissile_amounts))
assert (pellet_ingredients["fertile"][0], pellet_ingredients["fissile"][0],
        fertile_amounts[0], fissile_amounts[0]) == ("Th232Base", "U233Base", 8, 1)
assert "PebbleFissionFuelData.addedPelletMeta(fuel)" in pellet_recipes

texture_root = ROOT / "src/main/resources/assets/nc/textures/items/fuel"
for meta in range(225, 309):
    image = (texture_root / f"{meta}.png").read_bytes()
    assert image[:8] == b"\x89PNG\r\n\x1a\n", f"Fuel icon {meta} is not PNG"
    assert struct.unpack(">II", image[16:24]) == (32, 32), f"Fuel icon {meta} is not 32x32"

required_item_keys = {
    f"{name}{form}.name"
    for name in added_names
    for form in ("Pellet", "CarbidePellet", "TRISO")
} | {f"d{name}TRISO.name" for name in added_names}
locale_files = sorted((ROOT / "src/main/resources/assets/nc/lang").glob("*.lang"))
assert len(locale_files) == 6, f"Expected six existing locale files, got {len(locale_files)}"
for locale in locale_files:
    found = []
    for line in locale.read_text(encoding="utf-8").splitlines():
        if "=" in line and line.split("=", 1)[0] in required_item_keys:
            found.append(line.split("=", 1)[0])
            assert line == line.rstrip(), f"Trailing whitespace in added {locale.name} key"
    assert len(found) == 84 and set(found) == required_item_keys, (
        f"Pebble item localization mismatch in {locale.name}"
    )

# Recompute the 21 process-radiation defaults from the port's local isotope and
# waste scale, and ensure the six pre-existing Bk/Cf defaults remain unchanged.
def named_java_array(name, pattern):
    return java_array(radiation, name, pattern)


source_values = {
    name: float(value)
    for name, value in re.findall(r'register\("([^"]+)",\s*([0-9.]+)D\)', radiation)
}
for full_name, symbol, value in zip(
    named_java_array("bkCfIsotopeNames", r'"([^"]+)"'),
    named_java_array("bkCfIsotopeSymbols", r'"([^"]+)"'),
    named_java_array("bkCfIsotopeRadiation", r"([0-9.]+)D"),
):
    source_values[symbol] = float(value)

profile_pattern = re.compile(
    r'new PebbleRadiationProfile\("([^"]+)",\s*new String\[\]\s*\{([^}]*)\},'
    r'\s*new double\[\]\s*\{([^}]*)\},\s*new String\[\]\s*\{([^}]*)\},'
    r'\s*new double\[\]\s*\{([^}]*)\},\s*"([^"]+)",\s*"([^"]+)",'
    r'\s*([0-9.]+)D,\s*([0-9.]+)D,\s*(true|false)\)', re.S
)
radiation_profiles = profile_pattern.findall(radiation)
assert [profile[0] for profile in radiation_profiles] == added_names


def parse_names(value):
    return re.findall(r'"([^"]+)"', value)


def parse_numbers(value):
    return [float(number.strip().rstrip("D")) for number in value.split(",")]


calculated_radiation = {}
for profile in radiation_profiles:
    name, fresh_names, fresh_amounts, spent_names, spent_amounts, waste_a, waste_b, multiplier, fraction, add_cs = profile
    fresh_names, spent_names = parse_names(fresh_names), parse_names(spent_names)
    fresh_amounts, spent_amounts = parse_numbers(fresh_amounts), parse_numbers(spent_amounts)
    assert len(fresh_names) == len(fresh_amounts) and len(spent_names) == len(spent_amounts)
    source_names = fresh_names + spent_names + [waste_a, waste_b]
    if add_cs == "true":
        source_names.append("Cs137")
    assert all(source_name in source_values for source_name in source_names), (
        f"Missing local radiation source in {name}"
    )
    fresh = sum(source_values[key] * amount for key, amount in zip(fresh_names, fresh_amounts)) / 9.0
    spent = (
        sum(source_values[key] * amount for key, amount in zip(spent_names, spent_amounts))
        + source_values[waste_a] * float(multiplier) * float(fraction)
        + source_values[waste_b] * float(multiplier) * (1.0 - float(fraction))
    ) / 9.0
    rate = (fresh + spent + (source_values["Cs137"] if add_cs == "true" else 0.0)) / 64.0
    calculated_radiation[name] = rate

expected_radiation = {
    "TBU": 0.24523, "LEU233": 0.09939, "HEU233": 0.13585, "LEU235": 0.09870,
    "HEU235": 0.11120, "LEN236": 0.17161, "HEN236": 0.17630, "LEP239": 0.24045,
    "HEP239": 0.31337, "LEP241": 0.25955, "HEP241": 0.32726, "MIX239": 0.11892,
    "MIX241": 0.12847, "LEA242": 0.41944, "HEA242": 0.43368, "LECm243": 0.52882,
    "HECm243": 0.54479, "LECm245": 0.54361, "HECm245": 0.53708, "LECm247": 0.53493,
    "HECm247": 0.59958,
}
assert set(calculated_radiation) == set(expected_radiation)
assert all(abs(calculated_radiation[name] - expected) < 0.00001
           for name, expected in expected_radiation.items())
assert "return total / 9D;" in radiation
assert 'profile.includeCaesium137 ? source("Cs137") : 0D' in radiation
assert ") / 64D;" in radiation
legacy_defaults = named_java_array("result", r"([0-9.]+)D")
assert [float(value) for value in legacy_defaults] == [
    0.779774305556, 0.877517361111, 1.323177083333,
    1.226475694444, 1.326302083333, 1.244531250000,
]

print("Pebble Fission checks passed: 21 upstream profiles, 84 item textures, 84 localized keys per locale, local-scale radiation defaults, undercooling, cooler capacity, fractional burn progress and blocked-output handling verified.")
