#!/usr/bin/env python3
"""Check upstream block stats adapted to the legacy 1.7.10 metadata layout."""

from pathlib import Path
import re

ROOT = Path(__file__).resolve().parents[1]


def read(path):
    return (ROOT / path).read_text(encoding="utf-8")


ore = read("src/main/java/nc/block/basic/BlockOre.java")
config = read("src/main/java/nc/NCConfig.java")
main = read("src/main/java/nc/NuclearCraft.java")
block = read("src/main/java/nc/block/basic/BlockBlock.java")
rare_earth = read("src/main/java/nc/block/basic/BlockRareEarthBlock.java")
fertile = read("src/main/java/nc/block/basic/BlockFertileIsotope.java")
graphite = read("src/main/java/nc/block/reactor/BlockGraphiteBlock.java")
multiblock = read("src/main/java/nc/block/multiblock/BlockMultiblockPart.java")
pebble = read("src/main/java/nc/block/multiblock/BlockPebbleFissionCooler.java")
heater = read("src/main/java/nc/block/multiblock/BlockSaltFissionHeater.java")
registry = read("src/main/java/nc/NCRegistry.java")

default_ore_levels = [1, 1, 1, 2, 2, 2, 2, 2]
local_meta_to_upstream = [0, 1, 2, -1, 4, 3, -1, 6, 5, 7]

# Ore strength and tier mapping follow upstream, while legacy silver and
# plutonium metadata retain the old level-1 requirement.
assert 'this.setHardness(3.0F);' in ore
assert 'this.setResistance(15.0F);' in ore
mapping = re.search(r'HARVEST_CONFIG_INDEX_BY_META\s*=\s*\{([^}]+)\}', ore)
assert mapping is not None
assert [int(value.strip()) for value in mapping.group(1).split(",")] == local_meta_to_upstream
assert 'this.setHarvestLevel("pickaxe", configuredLevels[configIndex], meta);' in ore
assert 'NuclearCraft.oreHarvestLevels = partIntArray(config, "world_gen", "ore_harvest_levels"' in config
assert 'new int[] {1, 1, 1, 2, 2, 2, 2, 2}, 0, 15' in config
assert 'public static int[] oreHarvestLevels = new int[] {1, 1, 1, 2, 2, 2, 2, 2};' in main
resolved_legacy_levels = [
    default_ore_levels[index] if index >= 0 else 1
    for index in local_meta_to_upstream
]
assert resolved_legacy_levels == [1, 1, 1, 1, 2, 2, 1, 2, 2, 2]

# BlockBlock metadata maps local uranium/thorium/boron/beryllium/zirconium/
# manganese to hardness 5, lithium to hardness 1, and other legacy metals to 3.
assert 'this.setResistance(15.0F);' in block
for meta in (4, 5, 9, 11, 12, 13):
    assert 'case %d:' % meta in block
assert 'case 8: // lithium' in block
assert '5F * hardnessForMeta(world.getBlockMetadata(x, y, z))' in block
assert 'meta == 8 || meta == 10 ? 5 : 0' in block

# Rare-earth and fertile-isotope storage blocks use upstream 5/25 durability.
for source in (rare_earth, fertile):
    assert 'setHardness(5.0F);' in source
    assert 'setResistance(25.0F);' in source
    assert 'setHarvestLevel("pickaxe", 0);' in source
assert 'setStepSound(soundTypeMetal);' in rare_earth
assert 'setStepSound(Block.soundTypeMetal);' in fertile

# Graphite supports fire; shared multiblock and pebble parts match upstream.
assert 'setHarvestLevel("pickaxe", 0);' in graphite
assert 'return 5;' in graphite
assert 'public boolean isFireSource(' in graphite and 'return true;' in graphite
assert 'setResistance(15.0F).setHardness(3.0F)' in registry
assert 'setHarvestLevel("pickaxe", 0);' in multiblock
assert 'setHardness(3F);' in multiblock and 'setResistance(15F);' in multiblock
assert 'setHardness(3F);' in pebble and 'setResistance(15F);' in pebble
assert 'setStepSound(soundTypeStone);' in pebble
assert 'setHarvestLevel("pickaxe", 0);' in pebble

# Keep the 1.7.10 heater metadata order for existing worlds, applying the
# upstream redstone/glowstone light values to its local metadata positions.
assert 'case 2: return 7;' in heater and 'case 5: return 15;' in heater
assert 'if (secondarySet) return 0;' in heater
assert 'setStepSound(Block.soundTypeStone);' in heater

def heater_names(field, secondary):
    flag = "true" if secondary else "false"
    marker = "NCBlocks.%s = new BlockSaltFissionHeater(%s," % (field, flag)
    start = registry.index(marker) + len(marker)
    end_match = re.search(r"\)\s*\.setBlockName", registry[start:])
    assert end_match is not None
    return re.findall(r'"([^"\\]+)"', registry[start:start + end_match.start()])


expected_primary = [
    "salt_fission_heater", "salt_fission_heater_iron", "salt_fission_heater_redstone",
    "salt_fission_heater_quartz", "salt_fission_heater_obsidian", "salt_fission_heater_glowstone",
    "salt_fission_heater_nether_brick", "salt_fission_heater_lapis", "salt_fission_heater_gold",
    "salt_fission_heater_prismarine", "salt_fission_heater_slime", "salt_fission_heater_end_stone",
    "salt_fission_heater_purpur", "salt_fission_heater_diamond", "salt_fission_heater_emerald",
    "salt_fission_heater_copper",
]
expected_secondary = [
    "salt_fission_heater_tin", "salt_fission_heater_lead", "salt_fission_heater_boron",
    "salt_fission_heater_lithium", "salt_fission_heater_magnesium", "salt_fission_heater_manganese",
    "salt_fission_heater_aluminum", "salt_fission_heater_silver", "salt_fission_heater_fluorite",
    "salt_fission_heater_villiaumite", "salt_fission_heater_carobbiite", "salt_fission_heater_arsenic",
    "salt_fission_heater_liquid_nitrogen", "salt_fission_heater_liquid_helium",
    "salt_fission_heater_enderium", "salt_fission_heater_cryotheum",
]
assert heater_names("saltFissionHeater", False) == expected_primary
assert heater_names("saltFissionHeater2", True) == expected_secondary
assert 'GameRegistry.registerBlock(NCBlocks.saltFissionHeater, ItemBlockMultiblockPart.class' in registry
assert 'GameRegistry.registerBlock(NCBlocks.saltFissionHeater2, ItemBlockMultiblockPart.class' in registry

# These unchanged serialized names are still registered with the legacy blocks.
for name in ("solidFissionSource", "solidFissionReflector", "solidFissionShield"):
    start = registry.index('NCBlocks.' + name + ' =')
    end = registry.index(';', start)
    assert '.setStepSound(Block.soundTypeStone)' in registry[start:end]
for name in ("nuclearFurnaceIdle", "nuclearFurnaceActive"):
    start = registry.index('NCBlocks.' + name + ' =')
    end = registry.index(';', start)
    assert '.setResistance(15.0F).setHardness(3.0F)' in registry[start:end]

print("Block metadata checks passed: ore tiers, ingot/fire properties, rare-earth/isotope durability, graphite, multiblock stats, legacy heater light and Nuclear Furnace settings.")
