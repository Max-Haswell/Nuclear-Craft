@echo off
REM Локальная сборка релизной версии мода в один клик (Windows).
REM Использование: build_release.bat
REM Результат: клиентский и серверный JAR с текущей версией в папке release\
echo === Сборка релизной версии NuclearCraft ===

REM 1. Проверка Java 8
java -version 2>nul
if errorlevel 1 (
  echo ОШИБКА: Java не найдена. Установите Java 8 ^(https://adoptium.net/^).
  pause
  exit /b 1
)
java -version 2>&1 | findstr /C:"1.8" >nul
if errorlevel 1 (
  echo ОШИБКА: нужна именно Java 8. Установите Java 8 и укажите JAVA_HOME на неё.
  pause
  exit /b 1
)
echo Версия Java подходит.

REM 2. Проверка папки lib
REM CodeChickenLib больше не нужен: он вшит внутрь CodeChickenCore версии GTNH.
if not exist lib\CodeChickenCore-dev.jar goto nolib
if not exist lib\NotEnoughItems-dev.jar goto nolib
if not exist lib\Industrial.Craft.2-api.jar goto nolib
echo Банки в lib\ на месте.
goto havegradle
:nolib
echo ОШИБКА: в папке lib\ не хватает банков. Список — в файле СБОРКА.md.
pause
exit /b 1

:havegradle
REM 3. Выбор Gradle
if exist gradlew.bat (
  set GRADLE=gradlew.bat
) else (
  where gradle >nul 2>nul
  if errorlevel 1 (
    echo ОШИБКА: не найден Gradle. Скачайте Gradle 6.9.1:
    echo   https://services.gradle.org/distributions/gradle-6.9.1-bin.zip
    pause
    exit /b 1
  )
  set GRADLE=gradle
)
echo Используется: %GRADLE%

REM 4. Сборка
echo Подготовка рабочей области (один раз, может занять долго)...
call %GRADLE% setupDecompWorkspace build --stacktrace
if errorlevel 1 (
  echo ОШИБКА: сборка не удалась. Посмотрите текст выше.
  pause
  exit /b 1
)

REM 5. Копирование результата
if not exist release mkdir release
set "NCVER="
if exist version.txt set /p NCVER=<version.txt
if not defined NCVER (
  for /f "tokens=2 delims== " %%v in ('findstr /b "ext.ncVersion = " build.gradle') do set "NCVER=%%~v"
)
if not defined NCVER (
  echo ОШИБКА: не удалось определить версию из version.txt или build.gradle.
  pause
  exit /b 1
)
if not exist build\libs\NuclearCraft-%NCVER%--1.7.10.jar (
  echo ОШИБКА: не найден результат сборки build\libs\NuclearCraft-%NCVER%--1.7.10.jar
  pause
  exit /b 1
)
copy /Y build\libs\NuclearCraft-%NCVER%--1.7.10.jar release\NuclearCraft-v%NCVER%-client.jar
if errorlevel 1 goto copyerror
copy /Y build\libs\NuclearCraft-%NCVER%--1.7.10.jar release\NuclearCraft-v%NCVER%-server.jar
if errorlevel 1 goto copyerror
echo ГОТОВО: JAR версии %NCVER% лежат в release\ (client и server — одинаковый модуль).
dir /b release\NuclearCraft-v%NCVER%-*.jar
goto done
:copyerror
echo ОШИБКА: не удалось скопировать релизные JAR.
pause
exit /b 1
:done
pause
