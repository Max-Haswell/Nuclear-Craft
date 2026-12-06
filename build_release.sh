#!/bin/sh
# Локальная сборка релизной версии мода в один клик (Linux / macOS).
# Использование: ./build_release.sh
# Результат: файл release/NuclearCraft-1.9g--1.7.10.jar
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
COUNT=$(ls lib/*.jar 2>/dev/null | wc -l)
if [ "$COUNT" -lt 4 ]; then
  echo "ОШИБКА: в папке lib/ должно быть 4 банка, найдено $COUNT."
  echo "Скачайте банки и положите в lib/ — список в файле СБОРКА.md."
  exit 1
fi
echo "Банки в lib/ на месте ($COUNT шт)."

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
VERSION=$(grep -E '^version = ' build.gradle | head -n 1 | sed -E 's/version = "([^"]*)--.*/\1/')
cp "build/libs/NuclearCraft-$VERSION--1.7.10.jar" "release/NuclearCraft-v$VERSION-client.jar"
cp "build/libs/NuclearCraft-$VERSION--1.7.10.jar" "release/NuclearCraft-v$VERSION-server.jar"
echo "ГОТОВО: релизная версия лежит в release/NuclearCraft-1.9g--1.7.10.jar"
ls -lh release/
