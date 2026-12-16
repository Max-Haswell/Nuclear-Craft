#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

python3 tools/check_fuel_reprocessor.py

JAVA_FILES=(
  src/main/java/nc/crafting/machine/FuelReprocessorRecipes.java
  src/main/java/nc/crafting/recipe/RecipeOutput.java
  src/main/java/nc/crafting/recipe/MachineRecipe.java
  src/main/java/nc/tile/machine/TileFuelReprocessor.java
  src/main/java/nc/container/machine/ContainerFuelReprocessor.java
  src/main/java/nc/crafting/nei/FuelReprocessorRecipeHandler.java
  src/main/java/nc/gui/machine/GuiFuelReprocessor.java
)
if python3 -c 'import javalang' >/dev/null 2>&1; then
  python3 - "${JAVA_FILES[@]}" <<'PY'
import pathlib
import sys
import javalang
for filename in sys.argv[1:]:
    javalang.parse.parse(pathlib.Path(filename).read_text(encoding="utf-8"))
    print("Java syntax OK:", filename)
PY
else
  echo "SKIP: javalang unavailable; Java syntax parse not run" >&2
fi

if [ -x ./gradlew ]; then
  ./gradlew --no-daemon compileJava
else
  echo "SKIP: ./gradlew absent; Gradle compile unavailable" >&2
fi
