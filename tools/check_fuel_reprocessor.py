#!/usr/bin/env python3
"""Static regression checks for the eight-output fuel reprocessor port."""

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


def png_size(relative_path):
    data = (ROOT / relative_path).read_bytes()
    assert data[:8] == b"\x89PNG\r\n\x1a\n", relative_path + " is not PNG"
    return struct.unpack(">II", data[16:24])


recipes = read("src/main/java/nc/crafting/machine/FuelReprocessorRecipes.java")
add_recipes = method_body(recipes, "public void addRecipes()")
fuel = read("src/main/java/nc/item/ItemFuel.java")
material = read("src/main/java/nc/item/ItemMaterial.java")
tile = read("src/main/java/nc/tile/machine/TileFuelReprocessor.java")
container = read("src/main/java/nc/container/machine/ContainerFuelReprocessor.java")
nei = read("src/main/java/nc/crafting/nei/FuelReprocessorRecipeHandler.java")
recipe_output = read("src/main/java/nc/crafting/recipe/RecipeOutput.java")
machine_recipe = read("src/main/java/nc/crafting/recipe/MachineRecipe.java")

# Legacy/advanced oxide cells and all 21 added Pebble fuels have explicit recipes.
direct_calls = [int(value) for value in re.findall(
    r"\breprocess(?:Upstream(?:WithIsotopeOutputs|WithBerkelium247)?|Materials)\(\s*(\d+)",
    add_recipes,
)]
expected_legacy_direct = set(range(22, 33)) | set(range(67, 75)) | {78} | set(range(119, 139))
expected_added_pebble = set(range(246, 267))
legacy_direct_calls = [value for value in direct_calls if value in expected_legacy_direct]
added_pebble_calls = [value for value in direct_calls if value in expected_added_pebble]
expected_direct = expected_legacy_direct | expected_added_pebble
assert len(legacy_direct_calls) == 40 and set(legacy_direct_calls) == expected_legacy_direct, (
    "Expected all 40 legacy/oxide fuel recipes to remain unchanged"
)
assert len(added_pebble_calls) == 21 and set(added_pebble_calls) == expected_added_pebble, (
    "Expected one explicit reprocessing recipe for each of the 21 added Pebble fuels"
)
assert len(direct_calls) == 61 and len(set(direct_calls)) == len(direct_calls), (
    "Expected 61 unique explicit depleted-cell recipes"
)
assert set(direct_calls) == expected_direct, "Missing or unexpected explicit depleted-cell recipes"

# Six Bk/Cf families each register the exact four upstream outputs in all four forms.
generated_families = [int(value) for value in re.findall(r"reprocessBkCfFamily\((\d+),", add_recipes)]
assert generated_families == list(range(6)), "Expected six ordered Bk/Cf family registrations"
generated = set(range(153, 159)) | set(range(195, 213))
family_calls = re.findall(
    r"reprocessBkCfFamily\((\d+),\s*new int\[\]\s*\{([^}]*)\},\s*new int\[\]\s*\{([^}]*)\}\)",
    add_recipes,
)
parsed_families = {
    int(family): (
        [int(value.strip()) for value in indexes.split(",")],
        [int(value.strip()) for value in counts.split(",")],
    )
    for family, indexes, counts in family_calls
}
expected_families = {
    0: ([0, 1, 2, 4], [5, 1, 1, 1]),
    1: ([1, 2, 4, 5], [1, 1, 2, 3]),
    2: ([5, 5, 5, 5], [2, 2, 2, 2]),
    3: ([3, 5, 5, 5], [1, 2, 2, 2]),
    4: ([5, 5, 5, 5], [2, 2, 2, 2]),
    5: ([5, 5, 5, 5], [2, 2, 2, 1]),
}
assert parsed_families == expected_families, "Bk/Cf main products differ from the upstream recipe table"
bk_cf_builder = method_body(recipes, "private void reprocessBkCfFamily(")
assert "form == FORM_TRISO ? 153 + family : 195 + family * 3 + form - 1" in bk_cf_builder
bk_cf_profile = method_body(recipes, "private WasteProfile bkCfWasteProfile(")
assert "int split = family < 2 ? 50 : 60" in bk_cf_profile
assert "split * enrichmentFactor / 2, (100 - split) * enrichmentFactor / 2" in bk_cf_profile
expected_bk_cf_chances = {
    0: (25, 25), 1: (75, 75), 2: (30, 20),
    3: (90, 60), 4: (30, 20), 5: (90, 60),
}
for family, (first, second) in expected_bk_cf_chances.items():
    split = 50 if family < 2 else 60
    enrichment_factor = 3 if family % 2 else 1
    assert (split * enrichment_factor // 2,
            (100 - split) * enrichment_factor // 2) == (first, second)

fuel_metadata = {int(value) for value in re.findall(r"case\s+(\d+)\s*:\s*return", fuel)}
material_metadata = {int(value) for value in re.findall(r"case\s+(\d+)\s*:\s*return", material)}
tiny_metadata = {
    int(value) for name, value in re.findall(r"(TINY_[A-Z0-9_]+)\s*=\s*(\d+)", recipes)
    if name != "TINY_PARTS_PER_INGOT"
}
pebble_data = read("src/main/java/nc/crafting/multiblock/PebbleFissionFuelData.java")
depleted_meta_table = re.search(r"DEPLETED_METAS\s*=\s*\{(.*?)\};", pebble_data, re.S)
assert depleted_meta_table, "Missing Pebble depleted-cell metadata table"
pebble_depleted_metadata = {int(value) for value in re.findall(r"\d+", depleted_meta_table.group(1))}
assert expected_legacy_direct | generated <= fuel_metadata, "A legacy depleted-cell metadata is not registered"
assert expected_added_pebble <= pebble_depleted_metadata, "An added Pebble depleted-cell metadata is not registered"
assert "depletedCell >= PebbleFissionFuelData.FIRST_ADDED_DEPLETED_META" in recipes
assert "addedPebbleWasteProfile(depletedCell - PebbleFissionFuelData.FIRST_ADDED_DEPLETED_META)" in recipes
assert tiny_metadata <= material_metadata, "A tiny isotope metadata is not registered"
assert (set(range(180, 203)) | {124}) <= material_metadata, "A Bk/Cf output-form metadata is not registered"
assert "depletedFuelIC2" not in recipes and "ic2:nuclear" not in recipes, "Unverified IC2 recipes must not be added"

# Verify that both UIs preserve the same eight recipe-output positions.
def output_positions(source):
    match = re.search(r"OUTPUT_POSITIONS\s*=\s*\{(.*?)\};", source, re.S)
    assert match, "Missing OUTPUT_POSITIONS table"
    return [tuple(map(int, pair)) for pair in re.findall(r"\{(\d+),\s*(\d+)\}", match.group(1))]

assert len(output_positions(container)) == 8
assert output_positions(container) == output_positions(nei), "Container and NEI output layouts differ"
assert "super(1, 8)" in recipes and re.search(r"super\(\"fuelReprocessor\",\s*250000,\s*1,\s*8,", tile)
assert "RecipeOutput.chanceEach(output.stack(), maxAmount, chancePercent / 100F)" in recipes
assert "output.roll(random)" in tile and "chancePerItem" in recipe_output
assert "RecipeOutput.chanceEach(mapped, output.amount(), output.chance())" in machine_recipe
assert 'data.hasKey("fuelReprocessorOutputSlots")' in tile
assert 'item.setByte("Slot", (byte) 9)' in tile and 'item.setByte("Slot", (byte) 10)' in tile
assert "UpgradeSlot(tile, 9," in container and "UpgradeSlot(tile, 10," in container
assert "fuelReprocessor.png" in read("src/main/java/nc/gui/machine/GuiFuelReprocessor.java")
assert "fuelReprocessorNEI.png" in nei
assert "nc.nei.fuelReprocessor.chance" in nei
assert "nc.nei.fuelReprocessor.chance=Chance per item:" in read("src/main/resources/assets/nc/lang/en_US.lang")
assert "nc.nei.fuelReprocessor.chance=Шанс каждого предмета:" in read("src/main/resources/assets/nc/lang/ru_RU.lang")
assert png_size("src/main/resources/assets/nc/textures/gui/fuelReprocessor.png") == (512, 512)
assert png_size("src/main/resources/assets/nc/textures/gui/fuelReprocessorNEI.png") == (256, 256)

print("Fuel Reprocessor checks passed: 40 legacy/oxide cells + 21 added Pebble fuels + 24 Bk/Cf form recipes; yields/chances, metadata, eight-slot UI, NBT migration, localization and textures verified.")
