@echo off
setlocal enabledelayedexpansion

echo ==================================================
echo   SarcasticToneConverter - Windows Setup Builder
echo ==================================================

if exist "C:\Program Files\Java\jdk-25.0.5.1\bin\java.exe" (
    set "JAVA_HOME=C:\Program Files\Java\jdk-25.0.5.1"
    set "PATH=!JAVA_HOME!\bin;!PATH!"
)

where mvn >nul 2>nul
if errorlevel 1 (
    echo [ERROR] Apache Maven was not found on PATH.
    echo Install Maven 3.8+ and ensure it is on PATH.
    exit /b 1
)

where jpackage >nul 2>nul
if errorlevel 1 (
    echo [ERROR] jpackage was not found on PATH.
    echo Install x64 JDK 17+ and ensure JAVA_HOME\bin is on PATH.
    exit /b 1
)

java -XshowSettings:properties -version 2>&1 | findstr /i "os.arch = amd64" >nul
if errorlevel 1 (
    echo [ERROR] Active JDK is not x64 amd64. JNativeHook 2.2.2 requires an x64 JDK.
    echo Set JAVA_HOME to an x64 JDK 17+ and retry.
    exit /b 1
)

set APP_VERSION=1.0.0
set UPGRADE_UUID=c4a9e1b2-7d3f-4b8a-9c61-2e5f8a1d3b70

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
    --name SarcasticToneConverter ^
    --main-jar SarcasticToneConverter-%APP_VERSION%.jar ^
    --main-class com.sarcastictoneconverter.SarcasticToneConverterApp ^
    --type exe ^
    --app-version %APP_VERSION% ^
    --vendor "Ranveer" ^
    --description "Global hotkey alternating-case sarcastic tone text converter" ^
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
    --name SarcasticToneConverter ^
    --main-jar SarcasticToneConverter-%APP_VERSION%.jar ^
    --main-class com.sarcastictoneconverter.SarcasticToneConverterApp ^
    --type msi ^
    --app-version %APP_VERSION% ^
    --vendor "Ranveer" ^
    --description "Global hotkey alternating-case sarcastic tone text converter" ^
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
echo   EXE installer : dist\SarcasticToneConverter-%APP_VERSION%.exe
echo   MSI installer : dist\SarcasticToneConverter-%APP_VERSION%.msi
endlocal
