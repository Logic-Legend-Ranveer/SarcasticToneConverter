package com.piglatinconverter;

import com.github.kwhat.jnativehook.keyboard.NativeKeyEvent;

import java.awt.event.KeyEvent;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.prefs.Preferences;

/**
 * Persistent global shortcut configuration and AWT <-> JNativeHook key code mapping.
 */
public final class ShortcutConfig {

    private static final String PREF_KEY_CODE = "shortcut.awtKeyCode";
    private static final String PREF_CTRL = "shortcut.ctrl";
    private static final String PREF_ALT = "shortcut.alt";
    private static final String PREF_SHIFT = "shortcut.shift";
    private static final String PREF_WIN = "shortcut.win";

    private static final Map<Integer, Integer> AWT_TO_NATIVE = new HashMap<>();

    static {
        // Letters A-Z
        AWT_TO_NATIVE.put(KeyEvent.VK_A, NativeKeyEvent.VC_A);
        AWT_TO_NATIVE.put(KeyEvent.VK_B, NativeKeyEvent.VC_B);
        AWT_TO_NATIVE.put(KeyEvent.VK_C, NativeKeyEvent.VC_C);
        AWT_TO_NATIVE.put(KeyEvent.VK_D, NativeKeyEvent.VC_D);
        AWT_TO_NATIVE.put(KeyEvent.VK_E, NativeKeyEvent.VC_E);
        AWT_TO_NATIVE.put(KeyEvent.VK_F, NativeKeyEvent.VC_F);
        AWT_TO_NATIVE.put(KeyEvent.VK_G, NativeKeyEvent.VC_G);
        AWT_TO_NATIVE.put(KeyEvent.VK_H, NativeKeyEvent.VC_H);
        AWT_TO_NATIVE.put(KeyEvent.VK_I, NativeKeyEvent.VC_I);
        AWT_TO_NATIVE.put(KeyEvent.VK_J, NativeKeyEvent.VC_J);
        AWT_TO_NATIVE.put(KeyEvent.VK_K, NativeKeyEvent.VC_K);
        AWT_TO_NATIVE.put(KeyEvent.VK_L, NativeKeyEvent.VC_L);
        AWT_TO_NATIVE.put(KeyEvent.VK_M, NativeKeyEvent.VC_M);
        AWT_TO_NATIVE.put(KeyEvent.VK_N, NativeKeyEvent.VC_N);
        AWT_TO_NATIVE.put(KeyEvent.VK_O, NativeKeyEvent.VC_O);
        AWT_TO_NATIVE.put(KeyEvent.VK_P, NativeKeyEvent.VC_P);
        AWT_TO_NATIVE.put(KeyEvent.VK_Q, NativeKeyEvent.VC_Q);
        AWT_TO_NATIVE.put(KeyEvent.VK_R, NativeKeyEvent.VC_R);
        AWT_TO_NATIVE.put(KeyEvent.VK_S, NativeKeyEvent.VC_S);
        AWT_TO_NATIVE.put(KeyEvent.VK_T, NativeKeyEvent.VC_T);
        AWT_TO_NATIVE.put(KeyEvent.VK_U, NativeKeyEvent.VC_U);
        AWT_TO_NATIVE.put(KeyEvent.VK_V, NativeKeyEvent.VC_V);
        AWT_TO_NATIVE.put(KeyEvent.VK_W, NativeKeyEvent.VC_W);
        AWT_TO_NATIVE.put(KeyEvent.VK_X, NativeKeyEvent.VC_X);
        AWT_TO_NATIVE.put(KeyEvent.VK_Y, NativeKeyEvent.VC_Y);
        AWT_TO_NATIVE.put(KeyEvent.VK_Z, NativeKeyEvent.VC_Z);

        // Digits 0-9
        AWT_TO_NATIVE.put(KeyEvent.VK_0, NativeKeyEvent.VC_0);
        AWT_TO_NATIVE.put(KeyEvent.VK_1, NativeKeyEvent.VC_1);
        AWT_TO_NATIVE.put(KeyEvent.VK_2, NativeKeyEvent.VC_2);
        AWT_TO_NATIVE.put(KeyEvent.VK_3, NativeKeyEvent.VC_3);
        AWT_TO_NATIVE.put(KeyEvent.VK_4, NativeKeyEvent.VC_4);
        AWT_TO_NATIVE.put(KeyEvent.VK_5, NativeKeyEvent.VC_5);
        AWT_TO_NATIVE.put(KeyEvent.VK_6, NativeKeyEvent.VC_6);
        AWT_TO_NATIVE.put(KeyEvent.VK_7, NativeKeyEvent.VC_7);
        AWT_TO_NATIVE.put(KeyEvent.VK_8, NativeKeyEvent.VC_8);
        AWT_TO_NATIVE.put(KeyEvent.VK_9, NativeKeyEvent.VC_9);

        // Function keys F1-F12
        AWT_TO_NATIVE.put(KeyEvent.VK_F1, NativeKeyEvent.VC_F1);
        AWT_TO_NATIVE.put(KeyEvent.VK_F2, NativeKeyEvent.VC_F2);
        AWT_TO_NATIVE.put(KeyEvent.VK_F3, NativeKeyEvent.VC_F3);
        AWT_TO_NATIVE.put(KeyEvent.VK_F4, NativeKeyEvent.VC_F4);
        AWT_TO_NATIVE.put(KeyEvent.VK_F5, NativeKeyEvent.VC_F5);
        AWT_TO_NATIVE.put(KeyEvent.VK_F6, NativeKeyEvent.VC_F6);
        AWT_TO_NATIVE.put(KeyEvent.VK_F7, NativeKeyEvent.VC_F7);
        AWT_TO_NATIVE.put(KeyEvent.VK_F8, NativeKeyEvent.VC_F8);
        AWT_TO_NATIVE.put(KeyEvent.VK_F9, NativeKeyEvent.VC_F9);
        AWT_TO_NATIVE.put(KeyEvent.VK_F10, NativeKeyEvent.VC_F10);
        AWT_TO_NATIVE.put(KeyEvent.VK_F11, NativeKeyEvent.VC_F11);
        AWT_TO_NATIVE.put(KeyEvent.VK_F12, NativeKeyEvent.VC_F12);

        // Navigation & editing
        AWT_TO_NATIVE.put(KeyEvent.VK_SPACE, NativeKeyEvent.VC_SPACE);
        AWT_TO_NATIVE.put(KeyEvent.VK_ENTER, NativeKeyEvent.VC_ENTER);
        AWT_TO_NATIVE.put(KeyEvent.VK_TAB, NativeKeyEvent.VC_TAB);
        AWT_TO_NATIVE.put(KeyEvent.VK_BACK_SPACE, NativeKeyEvent.VC_BACKSPACE);
        AWT_TO_NATIVE.put(KeyEvent.VK_DELETE, NativeKeyEvent.VC_DELETE);
        AWT_TO_NATIVE.put(KeyEvent.VK_INSERT, NativeKeyEvent.VC_INSERT);
        AWT_TO_NATIVE.put(KeyEvent.VK_HOME, NativeKeyEvent.VC_HOME);
        AWT_TO_NATIVE.put(KeyEvent.VK_END, NativeKeyEvent.VC_END);
        AWT_TO_NATIVE.put(KeyEvent.VK_PAGE_UP, NativeKeyEvent.VC_PAGE_UP);
        AWT_TO_NATIVE.put(KeyEvent.VK_PAGE_DOWN, NativeKeyEvent.VC_PAGE_DOWN);
        AWT_TO_NATIVE.put(KeyEvent.VK_UP, NativeKeyEvent.VC_UP);
        AWT_TO_NATIVE.put(KeyEvent.VK_DOWN, NativeKeyEvent.VC_DOWN);
        AWT_TO_NATIVE.put(KeyEvent.VK_LEFT, NativeKeyEvent.VC_LEFT);
        AWT_TO_NATIVE.put(KeyEvent.VK_RIGHT, NativeKeyEvent.VC_RIGHT);

        // Punctuation & symbols
        AWT_TO_NATIVE.put(KeyEvent.VK_MINUS, NativeKeyEvent.VC_MINUS);
        AWT_TO_NATIVE.put(KeyEvent.VK_EQUALS, NativeKeyEvent.VC_EQUALS);
        AWT_TO_NATIVE.put(KeyEvent.VK_OPEN_BRACKET, NativeKeyEvent.VC_OPEN_BRACKET);
        AWT_TO_NATIVE.put(KeyEvent.VK_CLOSE_BRACKET, NativeKeyEvent.VC_CLOSE_BRACKET);
        AWT_TO_NATIVE.put(KeyEvent.VK_BACK_SLASH, NativeKeyEvent.VC_BACK_SLASH);
        AWT_TO_NATIVE.put(KeyEvent.VK_SEMICOLON, NativeKeyEvent.VC_SEMICOLON);
        AWT_TO_NATIVE.put(KeyEvent.VK_QUOTE, NativeKeyEvent.VC_QUOTE);
        AWT_TO_NATIVE.put(KeyEvent.VK_COMMA, NativeKeyEvent.VC_COMMA);
        AWT_TO_NATIVE.put(KeyEvent.VK_PERIOD, NativeKeyEvent.VC_PERIOD);
        AWT_TO_NATIVE.put(KeyEvent.VK_SLASH, NativeKeyEvent.VC_SLASH);
        AWT_TO_NATIVE.put(KeyEvent.VK_BACK_QUOTE, NativeKeyEvent.VC_BACKQUOTE);
    }

    private final int awtKeyCode;
    private final boolean ctrl;
    private final boolean alt;
    private final boolean shift;
    private final boolean win;

    public ShortcutConfig(int awtKeyCode, boolean ctrl, boolean alt, boolean shift, boolean win) {
        this.awtKeyCode = awtKeyCode;
        this.ctrl = ctrl;
        this.alt = alt;
        this.shift = shift;
        this.win = win;
    }

    public static ShortcutConfig defaultShortcut() {
        return new ShortcutConfig(KeyEvent.VK_P, true, true, false, false);
    }

    public static boolean isModifierKey(int awtKeyCode) {
        return awtKeyCode == KeyEvent.VK_CONTROL
                || awtKeyCode == KeyEvent.VK_ALT
                || awtKeyCode == KeyEvent.VK_ALT_GRAPH
                || awtKeyCode == KeyEvent.VK_SHIFT
                || awtKeyCode == KeyEvent.VK_WINDOWS
                || awtKeyCode == KeyEvent.VK_META;
    }

    public static boolean isSupportedKey(int awtKeyCode) {
        return AWT_TO_NATIVE.containsKey(awtKeyCode);
    }

    public static ShortcutConfig load() {
        Preferences prefs = Preferences.userNodeForPackage(ShortcutConfig.class);
        int keyCode = prefs.getInt(PREF_KEY_CODE, KeyEvent.VK_P);
        boolean ctrl = prefs.getBoolean(PREF_CTRL, true);
        boolean alt = prefs.getBoolean(PREF_ALT, true);
        boolean shift = prefs.getBoolean(PREF_SHIFT, false);
        boolean win = prefs.getBoolean(PREF_WIN, false);

        ShortcutConfig loaded = new ShortcutConfig(keyCode, ctrl, alt, shift, win);
        if (!loaded.isValid()) {
            return defaultShortcut();
        }
        return loaded;
    }

    public void save() {
        Preferences prefs = Preferences.userNodeForPackage(ShortcutConfig.class);
        prefs.putInt(PREF_KEY_CODE, awtKeyCode);
        prefs.putBoolean(PREF_CTRL, ctrl);
        prefs.putBoolean(PREF_ALT, alt);
        prefs.putBoolean(PREF_SHIFT, shift);
        prefs.putBoolean(PREF_WIN, win);
    }

    public boolean hasModifier() {
        return ctrl || alt || shift || win;
    }

    public boolean isValid() {
        return hasModifier() && isSupportedKey(awtKeyCode);
    }

    public int getAwtKeyCode() {
        return awtKeyCode;
    }

    public int getNativeKeyCode() {
        return AWT_TO_NATIVE.getOrDefault(awtKeyCode, NativeKeyEvent.VC_UNDEFINED);
    }

    public boolean isCtrl() {
        return ctrl;
    }

    public boolean isAlt() {
        return alt;
    }

    public boolean isShift() {
        return shift;
    }

    public boolean isWin() {
        return win;
    }

    /**
     * Checks whether the JNativeHook key event exactly matches this shortcut's key and modifiers.
     */
    public boolean matches(NativeKeyEvent event) {
        if (event.getKeyCode() != getNativeKeyCode()) {
            return false;
        }
        int mods = event.getModifiers();
        boolean hasCtrl = (mods & NativeKeyEvent.CTRL_MASK) != 0;
        boolean hasAlt = (mods & NativeKeyEvent.ALT_MASK) != 0;
        boolean hasShift = (mods & NativeKeyEvent.SHIFT_MASK) != 0;
        boolean hasWin = (mods & NativeKeyEvent.META_MASK) != 0;

        return hasCtrl == ctrl
                && hasAlt == alt
                && hasShift == shift
                && hasWin == win;
    }

    public String format() {
        StringBuilder sb = new StringBuilder();
        if (ctrl) {
            sb.append("Ctrl + ");
        }
        if (alt) {
            sb.append("Alt + ");
        }
        if (shift) {
            sb.append("Shift + ");
        }
        if (win) {
            sb.append("Win + ");
        }
        sb.append(KeyEvent.getKeyText(awtKeyCode));
        return sb.toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ShortcutConfig that)) return false;
        return awtKeyCode == that.awtKeyCode
                && ctrl == that.ctrl
                && alt == that.alt
                && shift == that.shift
                && win == that.win;
    }

    @Override
    public int hashCode() {
        return Objects.hash(awtKeyCode, ctrl, alt, shift, win);
    }

    @Override
    public String toString() {
        return format();
    }
}
