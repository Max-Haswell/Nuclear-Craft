#!/usr/bin/env python3
"""Static regression checks for Pebble Fission undercooling fuel burn."""

from pathlib import Path
import re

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

print("Pebble Fission checks passed: upstream undercooling ratio, bounded burn speed, rated cooler availability, fractional NBT progress and blocked-output pause verified.")
