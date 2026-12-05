package com.piglatinconverter;

import javax.imageio.ImageIO;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.AWTException;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.MenuItem;
import java.awt.PopupMenu;
import java.awt.RenderingHints;
import java.awt.SystemTray;
import java.awt.TrayIcon;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Main entry point for PigLatinConverter. Runs silently in the Windows System Tray.
 */
public final class PigLatinConverterApp {

    private static final String APP_NAME = "PigLatinConverter";
    public static volatile boolean DEBUG = false;

    private final ClipboardTextConverter converter;
    private final GlobalHotkeyManager hotkeyManager;
    private final AtomicBoolean dialogOpen = new AtomicBoolean(false);

    private TrayIcon trayIcon;
    private MenuItem statusItem;
    private MenuItem pauseResumeItem;

    private PigLatinConverterApp() throws AWTException {
        ShortcutConfig initialConfig = ShortcutConfig.load();
        this.converter = new ClipboardTextConverter();
        this.hotkeyManager = new GlobalHotkeyManager(converter, initialConfig);
    }

    public static void main(String[] args) {
        DEBUG = Arrays.asList(args).contains("--debug");
        System.setProperty("jnativehook.lib.locator", UserTempLibraryLocator.class.getName());

        if (!SystemTray.isSupported()) {
            System.err.println("System tray is not supported on this platform.");
            System.exit(1);
        }

        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                PigLatinConverterApp app = new PigLatinConverterApp();
                app.start();
            } catch (Throwable t) {
                t.printStackTrace();
                String message = t.getMessage();
                if (t instanceof UnsatisfiedLinkError && message != null && message.contains("arm64")) {
                    message = "JNativeHook 2.2.2 does not include a Windows ARM64 native DLL.\n"
                            + "Please run and package with an x64 (x86_64) JDK 17+ instead.\n\n"
                            + "Details: " + message;
                }
                JOptionPane.showMessageDialog(
                        null,
                        "Failed to start " + APP_NAME + ":\n" + message,
                        APP_NAME + " Error",
                        JOptionPane.ERROR_MESSAGE
                );
                System.exit(1);
            }
        });
    }

    private void start() throws Exception {
        // Initialize native hook before adding the tray icon so a native-load failure never leaves a zombie icon
        hotkeyManager.start();
        setupSystemTray();
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                hotkeyManager.stop();
            } catch (Throwable ignored) {
            }
            converter.shutdown();
        }, "PigLatinConverter-Shutdown"));
    }

    private void setupSystemTray() throws AWTException {
        PopupMenu menu = new PopupMenu();

        statusItem = new MenuItem();
        statusItem.setEnabled(false);

        MenuItem changeShortcutItem = new MenuItem("Change Shortcut...");
        changeShortcutItem.addActionListener(e -> openShortcutDialog());

        pauseResumeItem = new MenuItem("Pause");
        pauseResumeItem.addActionListener(e -> togglePause());

        MenuItem exitItem = new MenuItem("Exit");
        exitItem.addActionListener(e -> exitApplication());

        menu.add(statusItem);
        menu.addSeparator();
        menu.add(changeShortcutItem);
        menu.add(pauseResumeItem);
        menu.addSeparator();
        menu.add(exitItem);

        Image iconImage = loadTrayIconImage();
        trayIcon = new TrayIcon(iconImage, APP_NAME, menu);
        trayIcon.setImageAutoSize(true);
        trayIcon.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e) && e.getClickCount() == 1) {
                    openShortcutDialog();
                }
            }
        });

        SystemTray.getSystemTray().add(trayIcon);
        refreshTrayLabels();
    }

    private void openShortcutDialog() {
        if (!dialogOpen.compareAndSet(false, true)) {
            return;
        }
        hotkeyManager.setRecordingPaused(true);
        try {
            Optional<ShortcutConfig> updated = ShortcutDialog.showDialog(hotkeyManager.getShortcut());
            updated.ifPresent(newConfig -> {
                newConfig.save();
                hotkeyManager.setShortcut(newConfig);
                refreshTrayLabels();
            });
        } finally {
            hotkeyManager.setRecordingPaused(false);
            dialogOpen.set(false);
        }
    }

    private void togglePause() {
        boolean nextPaused = !hotkeyManager.isUserPaused();
        hotkeyManager.setUserPaused(nextPaused);
        refreshTrayLabels();
    }

    private void refreshTrayLabels() {
        ShortcutConfig config = hotkeyManager.getShortcut();
        boolean paused = hotkeyManager.isUserPaused();

        if (paused) {
            statusItem.setLabel("Paused: " + config.format());
            pauseResumeItem.setLabel("Resume");
            trayIcon.setToolTip(APP_NAME + " — Paused (" + config.format() + ")");
        } else {
            statusItem.setLabel("Active: " + config.format());
            pauseResumeItem.setLabel("Pause");
            trayIcon.setToolTip(APP_NAME + " — Active (" + config.format() + ")");
        }
    }

    private void exitApplication() {
        try {
            hotkeyManager.stop();
        } catch (Throwable ignored) {
        }
        converter.shutdown();
        if (trayIcon != null) {
            SystemTray.getSystemTray().remove(trayIcon);
        }
        System.exit(0);
    }

    private Image loadTrayIconImage() {
        try (InputStream is = PigLatinConverterApp.class.getResourceAsStream("/tray-icon.png")) {
            if (is != null) {
                return ImageIO.read(is);
            }
        } catch (IOException ignored) {
            // Fall back to programmatically drawn icon
        }
        return createFallbackIcon();
    }

    private Image createFallbackIcon() {
        BufferedImage img = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(new Color(30, 41, 59));
        g.fillRoundRect(1, 1, 30, 30, 8, 8);
        g.setColor(new Color(99, 102, 241));
        g.drawRoundRect(1, 1, 29, 29, 8, 8);
        g.setColor(Color.WHITE);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        g.drawString("P", 7, 22);
        g.dispose();
        return img;
    }
}
