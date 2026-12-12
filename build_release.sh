#!/bin/sh
# Локальная сборка релизной версии мода в один клик (Linux / macOS).
# Использование: ./build_release.sh
# Результат: клиентский и серверный JAR с текущей версией в папке release/
set -e

echo "=== Сборка релизной версии NuclearCraft ==="

# 1. Проверка Java 8
if ! command -v java >/dev/null 2>&1; then
  echo "ОШИБКА: Java не найдена. Установите Java 8 (https://adoptium.net/)."
  exit 1
fi
JAVA_VER=$(java -version 2>&1 | head -n 1)
echo "Найдена Java: $JAVA_VER"
case "$JAVA_VER" in
  *1.8*|*8\.*) echo "Версия Java подходит." ;;
  *)
    echo "ОШИБКА: нужна именно Java 8, а найдена другая версия."
    echo "Установите Java 8 и укажите JAVA_HOME на неё."
    exit 1
    ;;
esac

# 2. Проверка папки lib
# CodeChickenLib больше не нужен: он вшит внутрь CodeChickenCore версии GTNH.
for NEED in CodeChickenCore-dev.jar NotEnoughItems-dev.jar Industrial.Craft.2-api.jar; do
  if [ ! -f "lib/$NEED" ]; then
    echo "ОШИБКА: в папке lib/ нет файла $NEED."
    echo "Скачайте банки и положите в lib/ — список и ссылки в файле СБОРКА.md."
    exit 1
  fi
done
echo "Банки в lib/ на месте."

# 3. Выбор Gradle
if [ -x "./gradlew" ]; then
  GRADLE="./gradlew"
elif command -v gradle >/dev/null 2>&1; then
  GRADLE="gradle"
else
  echo "ОШИБКА: не найден Gradle. Скачайте Gradle 6.9.1:"
  echo "  https://services.gradle.org/distributions/gradle-6.9.1-bin.zip"
  echo "или создайте обёртку: gradle wrapper --gradle-version 6.9.1"
  exit 1
fi
echo "Используется: $GRADLE"

# 4. Сборка
echo "Подготовка рабочей области (один раз, может занять долго)..."
$GRADLE setupDecompWorkspace build --stacktrace

# 5. Копирование результата
mkdir -p release
if [ -f version.txt ] && [ -s version.txt ]; then
  VERSION=$(tr -d '[:space:]' < version.txt)
else
  VERSION=$(sed -n 's/^ext\.ncVersion = "\([^"]*\)".*/\1/p' build.gradle | head -n 1)
fi
if [ -z "$VERSION" ]; then
  echo "ОШИБКА: не удалось определить версию из version.txt или build.gradle."
  exit 1
fi
JAR="build/libs/NuclearCraft-$VERSION--1.7.10.jar"
if [ ! -f "$JAR" ]; then
  echo "ОШИБКА: не найден результат сборки: $JAR"
  exit 1
fi
cp "$JAR" "release/NuclearCraft-v$VERSION-client.jar"
cp "$JAR" "release/NuclearCraft-v$VERSION-server.jar"
echo "ГОТОВО: JAR версии $VERSION лежат в release/ (client и server — одинаковый модуль)."
ls -lh "release/NuclearCraft-v$VERSION-client.jar" "release/NuclearCraft-v$VERSION-server.jar"
