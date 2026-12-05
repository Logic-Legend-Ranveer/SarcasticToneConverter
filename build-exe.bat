@echo off
setlocal enabledelayedexpansion

echo ============================================
echo   PigLatinConverter - Windows Setup Builder
echo ============================================

where mvn >nul 2>nul
if errorlevel 1 (
    echo [ERROR] Apache Maven ^(mvn^) was not found on PATH.
    echo Install Maven 3.8+ and ensure it is on PATH.
    exit /b 1
)

where jpackage >nul 2>nul
if errorlevel 1 (
    echo [ERROR] jpackage was not found on PATH.
    echo Install JDK 17+ and ensure JAVA_HOME\bin is on PATH.
    exit /b 1
)

set APP_VERSION=1.0.0
set UPGRADE_UUID=8f3c2a1d-4e7b-4c9a-9f12-3b6e5d8c1a40

echo.
echo [1/4] Building standalone fat JAR with Maven...
call mvn clean package
if errorlevel 1 (
    echo [ERROR] Maven build failed.
    exit /b 1
)

if exist dist rmdir /s /q dist
mkdir dist

echo.
echo [2/4] Packaging Windows .exe installer with jpackage...
jpackage ^
    --input target ^
    --name PigLatinConverter ^
    --main-jar PigLatinConverter-%APP_VERSION%.jar ^
    --main-class com.piglatinconverter.PigLatinConverterApp ^
    --type exe ^
    --app-version %APP_VERSION% ^
    --vendor "Ranveer" ^
    --description "Global hotkey alternating-case text converter" ^
    --icon src\main\resources\app.ico ^
    --win-upgrade-uuid %UPGRADE_UUID% ^
    --win-per-user-install ^
    --win-dir-chooser ^
    --win-menu ^
    --win-shortcut ^
    --dest dist

if errorlevel 1 (
    echo [ERROR] jpackage --type exe failed. Ensure WiX Toolset 3.x is installed and on PATH.
    exit /b 1
)

echo.
echo [3/4] Packaging Windows .msi setup...
jpackage ^
    --input target ^
    --name PigLatinConverter ^
    --main-jar PigLatinConverter-%APP_VERSION%.jar ^
    --main-class com.piglatinconverter.PigLatinConverterApp ^
    --type msi ^
    --app-version %APP_VERSION% ^
    --vendor "Ranveer" ^
    --description "Global hotkey alternating-case text converter" ^
    --icon src\main\resources\app.ico ^
    --win-upgrade-uuid %UPGRADE_UUID% ^
    --win-per-user-install ^
    --win-dir-chooser ^
    --win-menu ^
    --win-shortcut ^
    --dest dist

if errorlevel 1 (
    echo [ERROR] jpackage --type msi failed. Ensure WiX Toolset 3.x is installed and on PATH.
    exit /b 1
)

echo.
echo [4/4] Build complete!
echo   EXE installer : dist\PigLatinConverter-%APP_VERSION%.exe
echo   MSI installer : dist\PigLatinConverter-%APP_VERSION%.msi
endlocal
