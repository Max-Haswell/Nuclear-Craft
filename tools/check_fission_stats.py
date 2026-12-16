#!/usr/bin/env python3
"""Static regression checks for upstream-normalized fission statistics."""

from pathlib import Path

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


solid = read("src/main/java/nc/tile/multiblock/TileSolidFission.java")
pebble = read("src/main/java/nc/tile/multiblock/TilePebbleFission.java")

# Upstream's base heat is counted only for functional fuel: actively fissioning
# or still producing residual decay heat.
base_heating = method_body(solid, "protected boolean includeFuelInBaseHeating(")
assert "return running || hasDecayHeat;" in base_heating
assert "if (includeFuelInBaseHeating(cell, fuel, running, hasDecayHeat))" in solid
assert "totalBaseFuelHeating += baseFuelHeat * geometryHeatMultiplier;" in solid

# Decay is an output of an inactive fuel cell, not an extra multiplier on fuel
# that is already running. Its raw and effective heat are both represented.
assert "return !running;" in method_body(solid, "protected boolean applyFuelDecayHeat(")
assert "return !running;" in method_body(solid, "protected boolean decayHeatContributesToEffectiveHeating(")
assert "decayHeatContributesToMeanHeatMultiplier" not in solid + pebble

tick = method_body(solid, "protected void tickMachine()")
assert "double rawHeat = flux.shieldHeat;" in tick
assert "double weightedEfficiency = flux.shieldEffectiveHeat" in tick
assert "rawHeat += fissionHeat;" in tick
assert "weightedEfficiency += fissionHeat * cellEff;" in tick
assert "rawHeat += decayHeating;" in tick
assert "if (decayHeatContributesToEffectiveHeating(running)) weightedEfficiency += decayHeating;" in tick
assert "meanHeatMultiplier = totalBaseFuelHeating <= 0D ? 0D : rawHeat / totalBaseFuelHeating;" in tick
assert "meanEfficiency = totalBaseFuelHeating <= 0D ? 0D : weightedEfficiency / totalBaseFuelHeating;" in tick
assert "fuelHeating" not in tick, "Statistics must use total raw heat, including neutron shields"

# The Pebble reactor inherits the same functional-fuel and decay rules rather
# than carrying a divergent copy of the base hooks.
assert "includeFuelInBaseHeating(" not in pebble
assert "applyFuelDecayHeat(" not in pebble
assert "decayHeatContributesToEffectiveHeating(" not in pebble

# Representative ratios: shield heat and residual decay count in both totals;
# a reactor without functional fuel reports finite zero statistics.
def ratio(value, base):
    return 0.0 if base <= 0.0 else value / base

assert ratio(100.0 + 20.0 + 10.0, 100.0) == 1.3
assert ratio(100.0 * 0.9 + 20.0 * 0.75 + 10.0, 100.0) == 1.15
assert ratio(0.0, 0.0) == 0.0

print("Fission statistics checks passed: functional-fuel denominator, shield/decay heat, heat-weighted efficiency and zero-base guards verified.")
