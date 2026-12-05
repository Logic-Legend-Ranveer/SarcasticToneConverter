package com.piglatinconverter;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.KeyEventDispatcher;
import java.awt.KeyboardFocusManager;
import java.awt.Window;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.Optional;

/**
 * Always-on-top native-styled dialog for recording a new global keyboard shortcut.
 */
public final class ShortcutDialog extends JDialog {

    private static final Color VALID_BORDER = new Color(99, 102, 241);
    private static final Color ERROR_COLOR = new Color(185, 28, 28);
    private static final Color INFO_COLOR = new Color(71, 85, 105);

    private final JLabel previewLabel;
    private final JLabel statusLabel;
    private final JButton saveButton;

    private ShortcutConfig candidateShortcut;
    private ShortcutConfig resultShortcut;
    private KeyEventDispatcher keyDispatcher;

    private ShortcutDialog(Window owner, ShortcutConfig currentShortcut) {
        super(owner, "Change Global Shortcut", ModalityType.APPLICATION_MODAL);
        this.candidateShortcut = currentShortcut;

        setAlwaysOnTop(true);
        setResizable(false);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JLabel instructionLabel = new JLabel("Press any Modifier(s) + Key combination:");
        instructionLabel.setFont(instructionLabel.getFont().deriveFont(Font.PLAIN, 13f));
        root.add(instructionLabel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));

        previewLabel = new JLabel(currentShortcut.format(), SwingConstants.CENTER);
        previewLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
        previewLabel.setOpaque(true);
        previewLabel.setBackground(new Color(241, 245, 249));
        previewLabel.setForeground(new Color(15, 23, 42));
        previewLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(VALID_BORDER, 2, true),
                BorderFactory.createEmptyBorder(14, 18, 14, 18)
        ));
        previewLabel.setAlignmentX(CENTER_ALIGNMENT);
        previewLabel.setMaximumSize(new Dimension(360, 60));
        previewLabel.setPreferredSize(new Dimension(340, 56));

        statusLabel = new JLabel("Requires at least one modifier (Ctrl, Alt, Shift, or Win).", SwingConstants.CENTER);
        statusLabel.setFont(statusLabel.getFont().deriveFont(Font.PLAIN, 11.5f));
        statusLabel.setForeground(INFO_COLOR);
        statusLabel.setAlignmentX(CENTER_ALIGNMENT);

        centerPanel.add(previewLabel);
        centerPanel.add(Box.createVerticalStrut(8));
        centerPanel.add(statusLabel);
        root.add(centerPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton resetButton = new JButton("Reset Default");
        JButton cancelButton = new JButton("Cancel");
        saveButton = new JButton("Save");

        resetButton.addActionListener(e -> {
            candidateShortcut = ShortcutConfig.defaultShortcut();
            previewLabel.setText(candidateShortcut.format());
            statusLabel.setText("Reset to default shortcut.");
            statusLabel.setForeground(INFO_COLOR);
            saveButton.setEnabled(true);
        });

        cancelButton.addActionListener(e -> {
            resultShortcut = null;
            dispose();
        });

        saveButton.addActionListener(e -> {
            if (candidateShortcut != null && candidateShortcut.isValid()) {
                resultShortcut = candidateShortcut;
                dispose();
            }
        });

        buttonPanel.add(resetButton);
        buttonPanel.add(cancelButton);
        buttonPanel.add(saveButton);
        root.add(buttonPanel, BorderLayout.SOUTH);

        setContentPane(root);
        pack();
        setLocationRelativeTo(null);

        installKeyCapture();
    }

    private void installKeyCapture() {
        keyDispatcher = e -> {
            if (!isActive() || e.getID() != KeyEvent.KEY_PRESSED) {
                return false;
            }
            int keyCode = e.getKeyCode();
            if (ShortcutConfig.isModifierKey(keyCode)) {
                return false;
            }

            int mods = e.getModifiersEx();
            boolean ctrl = (mods & InputEvent.CTRL_DOWN_MASK) != 0;
            boolean alt = (mods & InputEvent.ALT_DOWN_MASK) != 0;
            boolean shift = (mods & InputEvent.SHIFT_DOWN_MASK) != 0;
            boolean win = (mods & InputEvent.META_DOWN_MASK) != 0;

            ShortcutConfig captured = new ShortcutConfig(keyCode, ctrl, alt, shift, win);
            if (!captured.hasModifier()) {
                previewLabel.setText(KeyEvent.getKeyText(keyCode));
                statusLabel.setText("Include at least one modifier (Ctrl, Alt, Shift, or Win).");
                statusLabel.setForeground(ERROR_COLOR);
                saveButton.setEnabled(false);
            } else if (!ShortcutConfig.isSupportedKey(keyCode)) {
                previewLabel.setText(captured.format());
                statusLabel.setText("Key not supported for global hotkey. Try another key.");
                statusLabel.setForeground(ERROR_COLOR);
                saveButton.setEnabled(false);
            } else {
                candidateShortcut = captured;
                previewLabel.setText(captured.format());
                statusLabel.setText("Valid shortcut ready to save.");
                statusLabel.setForeground(INFO_COLOR);
                saveButton.setEnabled(true);
            }
            e.consume();
            return true;
        };

        KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(keyDispatcher);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                KeyboardFocusManager.getCurrentKeyboardFocusManager().removeKeyEventDispatcher(keyDispatcher);
            }
        });
    }

    /**
     * Opens the shortcut configuration dialog and returns the newly saved shortcut,
     * or empty if the user canceled.
     */
    public static Optional<ShortcutConfig> showDialog(ShortcutConfig currentShortcut) {
        ShortcutDialog dialog = new ShortcutDialog(null, currentShortcut);
        dialog.setVisible(true);
        return Optional.ofNullable(dialog.resultShortcut);
    }
}
