#!/usr/bin/env python3
"""Static regression checks for fluid-block registration and radiation lookup."""

from pathlib import Path
import re
import sys


ROOT = Path(__file__).resolve().parents[1]


def require(condition, message):
    if not condition:
        raise AssertionError(message)


def method_body(source, signature):
    start = source.find(signature)
    require(start >= 0, "Missing method: " + signature)
    opening = source.find("{", start)
    require(opening >= 0, "Missing method body: " + signature)
    depth = 0
    for index in range(opening, len(source)):
        if source[index] == "{":
            depth += 1
        elif source[index] == "}":
            depth -= 1
            if depth == 0:
                return source[opening + 1:index]
    raise AssertionError("Unclosed method body: " + signature)


def string_array(method, name):
    match = re.search(r"String\[\]\s+" + re.escape(name) + r"\s*=\s*\{(.*?)\};", method, re.S)
    require(match is not None, "Missing " + name + " array")
    return re.findall(r'"([^"\\]+)"', match.group(1))


def main():
    nuclearcraft_path = ROOT / "src/main/java/nc/NuclearCraft.java"
    config_path = ROOT / "src/main/java/nc/NCConfig.java"
    registry_path = ROOT / "src/main/java/nc/NCRegistry.java"
    helper_path = ROOT / "src/main/java/nc/block/fluid/FluidBlockRegistration.java"
    processor_path = ROOT / "src/main/java/nc/block/fluid/ProcessorFluids.java"
    enricher_path = ROOT / "src/main/java/nc/block/fluid/EnricherFluids.java"
    radiation_path = ROOT / "src/main/java/nc/radiation/RadiationSources.java"

    nuclearcraft = nuclearcraft_path.read_text(encoding="utf-8")
    config = config_path.read_text(encoding="utf-8")
    registry = registry_path.read_text(encoding="utf-8")
    helper = helper_path.read_text(encoding="utf-8")
    processor = processor_path.read_text(encoding="utf-8")
    enricher = enricher_path.read_text(encoding="utf-8")
    radiation = radiation_path.read_text(encoding="utf-8")

    require("public static boolean registerFluidItemBlocks = true;" in nuclearcraft,
            "NuclearCraft.registerFluidItemBlocks must default to enabled")
    require(re.search(
        r'getBoolean\("Register Fluid Item Blocks",\s*"2\.1: Other",\s*true,', config
    ) is not None, "Fluid ItemBlock registration must default to true")
    require("NuclearCraft.registerFluidItemBlocks ? ItemBlock.class : null" in helper,
            "Fluid registration helper does not conditionally omit ItemBlocks")
    require("GameRegistry.registerBlock(block" in helper,
            "Fluid registration helper does not register the world block")

    fluid_start = registry.index("// Fluid Registry")
    fluid_end = registry.index("// Ore Registry", fluid_start)
    fluid_registry = registry[fluid_start:fluid_end]
    itemblock_calls = [line.strip() for line in fluid_registry.splitlines()
                       if "GameRegistry.registerBlock(" in line
                       and "solidifiedCorium" not in line]
    require(not itemblock_calls,
            "A fluid block bypasses FluidBlockRegistration: " + "; ".join(itemblock_calls))
    built_in_fluid_blocks = fluid_registry.count("FluidBlockRegistration.register(")
    require(built_in_fluid_blocks >= 30,
            "Expected the legacy fluid blocks to use the configurable helper")
    require("GameRegistry.registerBlock(NCBlocks.solidifiedCorium" in fluid_registry,
            "Solidified corium must retain its normal block ItemBlock")

    for name, source in (("ProcessorFluids", processor), ("EnricherFluids", enricher)):
        require("FluidBlockRegistration.register(block, name + \"Block\")" in source,
                name + " does not use configurable fluid ItemBlock registration")
        require("GameRegistry.registerBlock(block, name + \"Block\")" not in source,
                name + " still registers a fluid ItemBlock unconditionally")

    require("import net.minecraftforge.fluids.IFluidBlock;" in radiation,
            "IFluidBlock is not imported by RadiationSources")
    require("import net.minecraftforge.fluids.Fluid;" in radiation,
            "Fluid is not imported by RadiationSources")
    fluid_sources = method_body(radiation, "private static void registerFluidSources()")
    fluid_names = string_array(fluid_sources, "fluidNames")
    source_names = string_array(fluid_sources, "sourceNames")
    require(len(fluid_names) == len(source_names),
            "Fluid isotope names and source names must have matching lengths")
    require(len(fluid_names) == 23,
            "Expected all 23 supported fission-isotope fluid families")
    registered_sources = set(re.findall(r'register\("([^"\\]+)"', radiation))
    registered_sources.update(string_array(radiation, "bkCfIsotopeSymbols"))
    require(set(source_names).issubset(registered_sources),
            "A fluid radiation source does not exist in the local source table")
    isotope_fluids = set(re.findall(r'addFissionIsotope\("([^"\\]+)"', processor))
    require(set(fluid_names).issubset(isotope_fluids),
            "Radiation mappings reference fluids not registered by ProcessorFluids")
    for name in ("thorium", "uranium", "plutonium"):
        require('"' + name + '"' in fluid_sources,
                "Missing elemental fluid radiation mapping: " + name)
    for name in ("caesium_137", "tritium", "corium"):
        require('"' + name + '"' in fluid_sources,
                "Missing dedicated fluid radiation mapping: " + name)

    fluid_lookup = method_body(radiation, "public static double ofFluid(Fluid fluid)")
    require("FLUID_SOURCES.get(fluid.getName())" in fluid_lookup,
            "Fluid radiation lookup does not use the fluid registry ID")
    block_lookup = method_body(radiation, "public static double ofBlock(Block block, int metadata)")
    require("block instanceof IFluidBlock" in block_lookup and "ofFluid(((IFluidBlock) block).getFluid())" in block_lookup,
            "World-block radiation does not resolve IFluidBlock radiation")
    require("if (item == null) return 0D;" in block_lookup,
            "Fluid lookup must still preserve the ItemBlock/Ore Dictionary fallback")

    print(
        "Fluid checks passed: configurable registration for %d legacy fluid blocks and radiation mappings for %d isotope families."
        % (built_in_fluid_blocks, len(fluid_names))
    )


if __name__ == "__main__":
    try:
        main()
    except (AssertionError, OSError, ValueError) as error:
        print("Fluid radiation check failed: " + str(error), file=sys.stderr)
        sys.exit(1)
