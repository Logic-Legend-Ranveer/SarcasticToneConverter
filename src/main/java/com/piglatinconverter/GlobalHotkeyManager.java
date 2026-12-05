package com.piglatinconverter;

import com.github.kwhat.jnativehook.GlobalScreen;
import com.github.kwhat.jnativehook.NativeHookException;
import com.github.kwhat.jnativehook.keyboard.NativeKeyEvent;
import com.github.kwhat.jnativehook.keyboard.NativeKeyListener;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Manages the JNativeHook global keyboard listener and delegates matching hotkeys
 * to {@link ClipboardTextConverter}.
 */
public final class GlobalHotkeyManager implements NativeKeyListener {

    private static final int MODIFIER_MASK =
            NativeKeyEvent.CTRL_MASK
                    | NativeKeyEvent.ALT_MASK
                    | NativeKeyEvent.SHIFT_MASK
                    | NativeKeyEvent.META_MASK;

    private final ClipboardTextConverter converter;
    private final AtomicReference<ShortcutConfig> activeShortcut;
    private final AtomicBoolean userPaused = new AtomicBoolean(false);
    private final AtomicBoolean recordingPaused = new AtomicBoolean(false);
    private final AtomicBoolean keyHeldDown = new AtomicBoolean(false);

    private final Object modifierLock = new Object();
    private volatile int currentModifiers = 0;

    public GlobalHotkeyManager(ClipboardTextConverter converter, ShortcutConfig initialShortcut) {
        this.converter = converter;
        this.activeShortcut = new AtomicReference<>(initialShortcut);
    }

    public void start() throws NativeHookException {
        Logger logger = Logger.getLogger(GlobalScreen.class.getPackage().getName());
        logger.setLevel(Level.OFF);
        logger.setUseParentHandlers(false);

        GlobalScreen.registerNativeHook();
        GlobalScreen.addNativeKeyListener(this);
        if (PigLatinConverterApp.DEBUG) {
            System.out.println("[DEBUG] Global native hook registered. Active shortcut: " + activeShortcut.get());
        }
    }

    public void stop() {
        try {
            GlobalScreen.removeNativeKeyListener(this);
            if (GlobalScreen.isNativeHookRegistered()) {
                GlobalScreen.unregisterNativeHook();
            }
        } catch (NativeHookException e) {
            System.err.println("Failed to unregister native hook: " + e.getMessage());
        }
    }

    public void setShortcut(ShortcutConfig config) {
        this.activeShortcut.set(config);
        this.keyHeldDown.set(false);
        if (PigLatinConverterApp.DEBUG) {
            System.out.println("[DEBUG] Shortcut updated to: " + config + " (nativeKeyCode=" + config.getNativeKeyCode() + ")");
        }
    }

    public ShortcutConfig getShortcut() {
        return activeShortcut.get();
    }

    public void setUserPaused(boolean paused) {
        this.userPaused.set(paused);
    }

    public boolean isUserPaused() {
        return userPaused.get();
    }

    public void setRecordingPaused(boolean recording) {
        this.recordingPaused.set(recording);
    }

    /**
     * Waits briefly for the user to physically release modifier keys so simulated Ctrl+C
     * is not corrupted into Ctrl+Alt+C or Ctrl+Shift+C.
     */
    public void waitForModifiersReleased(long timeoutMs) throws InterruptedException {
        long deadline = System.currentTimeMillis() + timeoutMs;
        synchronized (modifierLock) {
            while ((currentModifiers & MODIFIER_MASK) != 0) {
                long remaining = deadline - System.currentTimeMillis();
                if (remaining <= 0) {
                    break;
                }
                modifierLock.wait(remaining);
            }
        }
    }

    @Override
    public void nativeKeyPressed(NativeKeyEvent event) {
        synchronized (modifierLock) {
            currentModifiers = event.getModifiers();
        }

        if (userPaused.get() || recordingPaused.get()) {
            return;
        }

        ShortcutConfig shortcut = activeShortcut.get();
        if (PigLatinConverterApp.DEBUG && (event.getModifiers() & MODIFIER_MASK) != 0) {
            System.out.printf("[DEBUG] KeyPressed: keyCode=%d (%s), mods=0x%X, expectedKey=%d, match=%s%n",
                    event.getKeyCode(),
                    NativeKeyEvent.getKeyText(event.getKeyCode()),
                    event.getModifiers(),
                    shortcut != null ? shortcut.getNativeKeyCode() : -1,
                    shortcut != null && shortcut.matches(event));
        }

        if (shortcut != null && shortcut.matches(event)) {
            if (keyHeldDown.compareAndSet(false, true)) {
                converter.triggerConversionAsync(this::waitForModifiersReleased);
            }
        }
    }

    @Override
    public void nativeKeyReleased(NativeKeyEvent event) {
        synchronized (modifierLock) {
            currentModifiers = event.getModifiers();
            if ((currentModifiers & MODIFIER_MASK) == 0) {
                modifierLock.notifyAll();
            }
        }

        ShortcutConfig shortcut = activeShortcut.get();
        if (shortcut != null && event.getKeyCode() == shortcut.getNativeKeyCode()) {
            keyHeldDown.set(false);
        }
    }
}
