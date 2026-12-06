@echo off
REM Локальная сборка релизной версии мода в один клик (Windows).
REM Использование: build_release.bat
REM Результат: файл release\NuclearCraft-1.9g--1.7.10.jar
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
if not exist lib\CodeChickenLib-1.7.10-1.1.3.140-dev.jar goto nolib
if not exist lib\CodeChickenCore-1.7.10-1.0.7.47-dev.jar goto nolib
if not exist lib\NotEnoughItems-1.7.10-1.0.5.120-dev.jar goto nolib
if not exist lib\industrialcraft-2-2.2.811-experimental-api.jar goto nolib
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
for /f "tokens=2 delims= " %%v in ('findstr /b "version = " build.gradle') do set NCVER=%%v
set NCVER=%NCVER:~1,-8%
copy /Y build\libs\NuclearCraft-%NCVER%--1.7.10.jar release\NuclearCraft-v%NCVER%-client.jar
copy /Y build\libs\NuclearCraft-%NCVER%--1.7.10.jar release\NuclearCraft-v%NCVER%-server.jar
echo ГОТОВО: релизная версия лежит в release\NuclearCraft-1.9g--1.7.10.jar
pause
