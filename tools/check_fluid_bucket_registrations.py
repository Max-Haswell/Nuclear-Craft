#!/usr/bin/env python3
"""Static regression checks for built-in and processor-fluid bucket mappings."""

from pathlib import Path
import re
import sys


ROOT = Path(__file__).resolve().parents[1]
REGISTRY_PATH = ROOT / "src/main/java/nc/NCRegistry.java"
ITEMS_PATH = ROOT / "src/main/java/nc/item/NCItems.java"
NUCLEARCRAFT_PATH = ROOT / "src/main/java/nc/NuclearCraft.java"
PROCESSOR_FLUIDS_PATH = ROOT / "src/main/java/nc/block/fluid/ProcessorFluids.java"
ENRICHER_FLUIDS_PATH = ROOT / "src/main/java/nc/block/fluid/EnricherFluids.java"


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


def main():
    registry = REGISTRY_PATH.read_text(encoding="utf-8")
    items = ITEMS_PATH.read_text(encoding="utf-8")
    nuclearcraft = NUCLEARCRAFT_PATH.read_text(encoding="utf-8")

    bucket_start = registry.index("// --- Вёдра жидкостей 2.19d ---")
    bucket_end = registry.index("GameRegistry.registerItem(NCItems.lithiumIonCell", bucket_start)
    bucket_section = registry[bucket_start:bucket_end]
    static_buckets = set(re.findall(r"NCItems\.(bucket\w+)\s*=\s*new ItemBucketNC\b", bucket_section))
    mapped_pairs = re.findall(
        r"registerBucketContainer\(NuclearCraft\.(\w+),\s*NCItems\.(bucket\w+)\)",
        bucket_section,
    )
    mapped_buckets = [bucket for _, bucket in mapped_pairs]

    require(static_buckets, "No built-in ItemBucketNC registrations were found")
    require(
        len(mapped_buckets) == len(set(mapped_buckets)),
        "A built-in bucket is registered more than once with FluidContainerRegistry",
    )
    require(
        static_buckets == set(mapped_buckets),
        "Bucket/container mismatch: missing=%s extra=%s"
        % (sorted(static_buckets - set(mapped_buckets)), sorted(set(mapped_buckets) - static_buckets)),
    )

    for fluid_name, bucket_name in mapped_pairs:
        require(
            re.search(r"public\s+static\s+Item\s+" + re.escape(bucket_name) + r"\s*;", items) is not None,
            "Unknown NCItems bucket field: " + bucket_name,
        )
        require(
            re.search(r"public\s+static\s+Fluid\s+" + re.escape(fluid_name) + r"\s*;", nuclearcraft)
            is not None,
            "Unknown NuclearCraft fluid field: " + fluid_name,
        )

    helper = method_body(registry, "private static void registerBucketContainer(")
    require("FluidContainerRegistry.registerFluidContainer" in helper, "Helper does not register a Forge container")
    require("FluidContainerRegistry.BUCKET_VOLUME" in helper, "Helper does not use the bucket volume")
    require("new ItemStack(Items.bucket)" in helper, "Helper does not return an empty vanilla bucket")
    require("FluidRegistry.getFluid(fluid.getName()) != fluid" in helper, "Helper does not skip unowned fluid IDs")

    processor = PROCESSOR_FLUIDS_PATH.read_text(encoding="utf-8")
    gas_array = re.search(r"GAS_COOLANTS\s*=\s*\{(.*?)\};", processor, re.S)
    require(gas_array is not None, "ProcessorFluids.GAS_COOLANTS is missing")
    gas_coolants = re.findall(r'"([a-z_]+)"', gas_array.group(1))
    require(len(gas_coolants) == 16, "Expected 16 Pebble gas coolants, found %d" % len(gas_coolants))

    static_fluids = {fluid for fluid, _ in mapped_pairs}
    upstream_owned_elsewhere = {
        "helium": "helium",
        "nitrogen": "nitrogen",
        "sulfur_dioxide": "sulfurDioxide",
        "sulfur_trioxide": "sulfurTrioxide",
    }
    for gas in gas_coolants:
        if gas in upstream_owned_elsewhere:
            require(
                upstream_owned_elsewhere[gas] in static_fluids,
                "No built-in bucket mapping for gas coolant: " + gas,
            )
        else:
            require(
                re.search(r'add\("' + re.escape(gas) + r'"\s*,', processor) is not None,
                "No ProcessorFluids base-gas registration for cooler variant: " + gas,
            )

    for path in (PROCESSOR_FLUIDS_PATH, ENRICHER_FLUIDS_PATH):
        source = path.read_text(encoding="utf-8")
        bucket_method = method_body(source, "public static void registerBuckets()")
        require("GameRegistry.registerItem(bucket, itemName)" in bucket_method, str(path) + " does not register its buckets")
        require(
            "FluidContainerRegistry.registerFluidContainer" in bucket_method,
            str(path) + " buckets are not registered as Forge fluid containers",
        )

    print(
        "Fluid bucket checks passed: %d built-in buckets and %d Pebble gas coolants."
        % (len(static_buckets), len(gas_coolants))
    )


if __name__ == "__main__":
    try:
        main()
    except (AssertionError, OSError, ValueError) as error:
        print("Fluid bucket check failed: " + str(error), file=sys.stderr)
        sys.exit(1)
