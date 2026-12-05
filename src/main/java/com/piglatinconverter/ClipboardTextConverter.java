package com.piglatinconverter;

import java.awt.AWTException;
import java.awt.Image;
import java.awt.Robot;
import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.StringSelection;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.awt.event.KeyEvent;
import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Performs clipboard-based in-place text conversion on a dedicated single-thread executor,
 * then restores or clears the clipboard so converted text does not linger.
 */
public final class ClipboardTextConverter {

    @FunctionalInterface
    public interface ModifierWaiter {
        void awaitRelease(long timeoutMs) throws InterruptedException;
    }

    private static final int CLIPBOARD_RETRIES = 6;
    private static final int CLIPBOARD_RETRY_DELAY_MS = 30;
    private static final long MODIFIER_RELEASE_WAIT_MS = 600;
    private static final long PASTE_SETTLE_DELAY_MS = 160;

    private final ExecutorService executor;
    private final Robot robot;
    private final AtomicBoolean busy = new AtomicBoolean(false);

    public ClipboardTextConverter() throws AWTException {
        this.robot = new Robot();
        this.executor = Executors.newSingleThreadExecutor(runnable -> {
            Thread thread = new Thread(runnable, "PigLatinConverter-Worker");
            thread.setDaemon(true);
            return thread;
        });
    }

    /**
     * Triggers an asynchronous copy -> convert -> paste cycle if one is not already running.
     */
    public void triggerConversionAsync(ModifierWaiter modifierWaiter) {
        if (!busy.compareAndSet(false, true)) {
            return;
        }
        executor.submit(() -> {
            try {
                performConversion(modifierWaiter);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } catch (Exception e) {
                System.err.println("Conversion failed: " + e.getMessage());
                if (PigLatinConverterApp.DEBUG) {
                    e.printStackTrace();
                }
            } finally {
                busy.set(false);
            }
        });
    }

    private void performConversion(ModifierWaiter modifierWaiter) throws InterruptedException {
        if (PigLatinConverterApp.DEBUG) {
            System.out.println("[DEBUG] Conversion triggered; waiting for modifier release...");
        }

        // 0. Snapshot the user's existing clipboard so we can restore/clear it afterwards
        Transferable previousClipboard = snapshotClipboard();

        // 1. Wait for physical modifier keys to be released, then send synthetic releases as a safety net
        if (modifierWaiter != null) {
            modifierWaiter.awaitRelease(MODIFIER_RELEASE_WAIT_MS);
        }
        releaseModifierKeys();
        Thread.sleep(40);

        // 2. Simulate Ctrl + C to copy highlighted text
        simulateShortcut(KeyEvent.VK_CONTROL, KeyEvent.VK_C);
        Thread.sleep(150);

        // 3. Read copied text from the system clipboard
        String selectedText = readClipboardText();
        if (PigLatinConverterApp.DEBUG) {
            System.out.println("[DEBUG] Clipboard read: " + (selectedText == null ? "<null>" : "\"" + selectedText + "\""));
        }
        if (selectedText == null || selectedText.isEmpty()) {
            return;
        }

        // 4. Convert text
        String converted = PigLatinTranslator.toPigLatin(selectedText);
        if (PigLatinConverterApp.DEBUG) {
            System.out.println("[DEBUG] Converted: \"" + converted + "\"");
        }
        if (converted.equals(selectedText)) {
            restoreClipboard(previousClipboard);
            return;
        }

        // 5. Write converted text back to clipboard, paste via Ctrl + V, then restore/clear clipboard
        if (writeClipboardText(converted)) {
            Thread.sleep(50);
            simulateShortcut(KeyEvent.VK_CONTROL, KeyEvent.VK_V);
            if (PigLatinConverterApp.DEBUG) {
                System.out.println("[DEBUG] Pasted converted text via Ctrl+V.");
            }
            Thread.sleep(PASTE_SETTLE_DELAY_MS);
            restoreClipboard(previousClipboard);
        }
    }

    private Transferable snapshotClipboard() throws InterruptedException {
        Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
        for (int attempt = 0; attempt < CLIPBOARD_RETRIES; attempt++) {
            try {
                if (clipboard.isDataFlavorAvailable(DataFlavor.stringFlavor)) {
                    Object data = clipboard.getData(DataFlavor.stringFlavor);
                    if (data instanceof String s) {
                        return new StringSelection(s);
                    }
                } else if (clipboard.isDataFlavorAvailable(DataFlavor.imageFlavor)) {
                    Object data = clipboard.getData(DataFlavor.imageFlavor);
                    if (data instanceof Image img) {
                        return new ImageTransferable(img);
                    }
                }
                return null;
            } catch (IllegalStateException e) {
                Thread.sleep(CLIPBOARD_RETRY_DELAY_MS);
            } catch (UnsupportedFlavorException | IOException e) {
                return null;
            }
        }
        return null;
    }

    private void restoreClipboard(Transferable previous) throws InterruptedException {
        Transferable toSet = (previous != null) ? previous : new StringSelection("");
        writeClipboardTransferable(toSet);
        if (PigLatinConverterApp.DEBUG) {
            System.out.println("[DEBUG] Clipboard " + (previous != null ? "restored." : "cleared."));
        }
    }

    private void releaseModifierKeys() {
        safeKeyRelease(KeyEvent.VK_ALT);
        safeKeyRelease(KeyEvent.VK_SHIFT);
        safeKeyRelease(KeyEvent.VK_CONTROL);
        safeKeyRelease(KeyEvent.VK_WINDOWS);
    }

    private void safeKeyRelease(int keyCode) {
        try {
            robot.keyRelease(keyCode);
        } catch (IllegalArgumentException ignored) {
            // Key code not supported on current platform
        }
    }

    private void simulateShortcut(int modifierKey, int actionKey) {
        robot.keyPress(modifierKey);
        robot.keyPress(actionKey);
        robot.delay(30);
        robot.keyRelease(actionKey);
        robot.keyRelease(modifierKey);
    }

    private String readClipboardText() throws InterruptedException {
        Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
        for (int attempt = 0; attempt < CLIPBOARD_RETRIES; attempt++) {
            try {
                if (clipboard.isDataFlavorAvailable(DataFlavor.stringFlavor)) {
                    Object data = clipboard.getData(DataFlavor.stringFlavor);
                    return data instanceof String ? (String) data : null;
                }
                return null;
            } catch (IllegalStateException e) {
                Thread.sleep(CLIPBOARD_RETRY_DELAY_MS);
            } catch (UnsupportedFlavorException | IOException e) {
                return null;
            }
        }
        return null;
    }

    private boolean writeClipboardText(String text) throws InterruptedException {
        return writeClipboardTransferable(new StringSelection(text));
    }

    private boolean writeClipboardTransferable(Transferable transferable) throws InterruptedException {
        Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
        for (int attempt = 0; attempt < CLIPBOARD_RETRIES; attempt++) {
            try {
                clipboard.setContents(transferable, null);
                return true;
            } catch (IllegalStateException e) {
                Thread.sleep(CLIPBOARD_RETRY_DELAY_MS);
            }
        }
        return false;
    }

    public void shutdown() {
        executor.shutdownNow();
    }

    private static final class ImageTransferable implements Transferable {
        private final Image image;

        ImageTransferable(Image image) {
            this.image = image;
        }

        @Override
        public DataFlavor[] getTransferDataFlavors() {
            return new DataFlavor[]{DataFlavor.imageFlavor};
        }

        @Override
        public boolean isDataFlavorSupported(DataFlavor flavor) {
            return DataFlavor.imageFlavor.equals(flavor);
        }

        @Override
        public Object getTransferData(DataFlavor flavor) throws UnsupportedFlavorException {
            if (!isDataFlavorSupported(flavor)) {
                throw new UnsupportedFlavorException(flavor);
            }
            return image;
        }
    }
}