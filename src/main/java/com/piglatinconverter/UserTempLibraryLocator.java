package com.piglatinconverter;

import com.github.kwhat.jnativehook.NativeLibraryLocator;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

/**
 * Extracts the JNativeHook native library into a user-writable directory
 * (%LOCALAPPDATA%\PigLatinConverter\native) instead of the read-only Program Files directory.
 */
public final class UserTempLibraryLocator implements NativeLibraryLocator {

    @Override
    public Iterator<File> getLibraries() {
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        String arch = System.getProperty("os.arch", "").toLowerCase(Locale.ROOT);

        String normalizedArch;
        if (arch.contains("64") && (arch.contains("amd") || arch.contains("x86"))) {
            normalizedArch = "x86_64";
        } else if (arch.equals("x86") || arch.equals("i386") || arch.equals("i686")) {
            normalizedArch = "x86";
        } else if (arch.contains("aarch64") || arch.contains("arm64")) {
            normalizedArch = "arm64";
        } else {
            normalizedArch = arch;
        }

        if (!os.contains("win")) {
            throw new IllegalStateException("Unsupported OS for this locator: " + os);
        }

        String resourcePath = "/com/github/kwhat/jnativehook/lib/windows/" + normalizedArch + "/JNativeHook.dll";
        String localAppData = System.getenv("LOCALAPPDATA");
        Path baseDir = (localAppData != null && !localAppData.isBlank())
                ? Paths.get(localAppData)
                : Paths.get(System.getProperty("java.io.tmpdir"));

        Path nativeDir = baseDir.resolve("PigLatinConverter").resolve("native");
        Path targetFile = nativeDir.resolve("JNativeHook." + normalizedArch + ".dll");

        try (InputStream in = UserTempLibraryLocator.class.getResourceAsStream(resourcePath)) {
            if (in == null) {
                throw new UnsatisfiedLinkError("Unable to extract the native library " + resourcePath + "!");
            }
            Files.createDirectories(nativeDir);
            try {
                Files.copy(in, targetFile, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException copyEx) {
                // If already extracted and locked by an existing instance, reuse it if present
                if (!Files.exists(targetFile)) {
                    throw new UnsatisfiedLinkError("Failed to write native library to " + targetFile + ": " + copyEx.getMessage());
                }
            }
        } catch (IOException e) {
            throw new UnsatisfiedLinkError("Failed to prepare native library directory: " + e.getMessage());
        }

        return List.of(targetFile.toFile()).iterator();
    }
}
