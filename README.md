# PigLatinConverter

A lightweight Java 17 Windows background utility that converts highlighted text in any application into alternating case (`"Hello World"` → `"hElLo WoRlD"`) using a customizable global keyboard shortcut (default: `Ctrl + Alt + P`).

## Features

- **Global Hotkey (`jnativehook:2.2.2`)**: Listens system-wide across any Windows application and waits for physical modifier keys to release before copying.
- **In-Place Clipboard Automation**: Releases active modifiers, simulates `Ctrl + C`, transforms text via `PigLatinTranslator.toPigLatin(String)`, writes back to the clipboard, and pastes in place with `Ctrl + V` on a dedicated single-thread executor.
- **Windows System Tray**: Runs silently with no console window, showing active/paused status, **Change Shortcut...** (also on left-click), **Pause / Resume**, and **Exit**.
- **Live Shortcut Customization**: Always-on-top native Windows dialog captures any `Modifier(s) + Key` combination, validates at least one modifier (`Ctrl`, `Alt`, `Shift`, or `Win`), and persists settings via `java.util.prefs.Preferences`.
- **No-Admin DLL Extraction**: `UserTempLibraryLocator` unpacks `JNativeHook` into `%LOCALAPPDATA%\PigLatinConverter\native` so the app runs cleanly without Administrator privileges.
- **Easy Customization**: Edit `PigLatinTranslator.toPigLatin(String input)` in `src/main/java/com/piglatinconverter/PigLatinTranslator.java` to swap in any custom text transformation.

## Windows Build Prerequisites

1. **x64 (x86_64) JDK 17+** (with `jpackage` on `PATH` — required on both x64 and ARM64 Windows because `jnativehook:2.2.2` bundles `x86_64` native DLLs)
2. **Apache Maven 3.8+** (`mvn` on `PATH`)
3. **WiX Toolset 3.11+** (`candle.exe` and `light.exe` on `PATH`, required by `jpackage`)

## Building the Windows Installers

1. Extract `PigLatinConverter.zip` and open a Command Prompt in the project root.
2. Run:
   ```bat
   build-exe.bat
   ```
3. This generates both installers in `dist\`:
   - `dist\PigLatinConverter-1.0.0.exe` — standalone per-user Windows installer
   - `dist\PigLatinConverter-1.0.0.msi` — standalone per-user MSI setup (supports **Change / Repair / Uninstall** directly from the setup file)

## Usage & Verification

- **Run from source / debug mode:**
  ```bat
  mvn clean package
  java -jar target\PigLatinConverter-1.0.0.jar --debug
  ```
- **Run standalone unit tests:**
  ```bat
  javac -d out src\main\java\com\piglatinconverter\PigLatinTranslator.java src\test\java\com\piglatinconverter\PigLatinTranslatorTest.java
  java -cp out com.piglatinconverter.PigLatinTranslatorTest
  ```
- **Test in-place conversion:** Highlight `"Hello World"` in Notepad, press `Ctrl + Shift + L`, and verify it is replaced with `"hElLo WoRlD"`.
- **Upgrading & Uninstalling:** Future builds with a bumped `APP_VERSION` upgrade cleanly in place via `--win-upgrade-uuid`, and `PigLatinConverter-1.0.0.msi` can be double-clicked at any time to repair or uninstall.
