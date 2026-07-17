package com.miva.slcas.gui;

import javax.swing.*;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;
import java.awt.*;

/**
 * A small, one-shot theme applied at startup. This isn't a full look-and-feel
 * implementation - just a set of UIManager defaults (fonts, colours) tweaked
 * from the plain Swing defaults so the app doesn't look like an out-of-the-box
 * grey Swing app. Kept deliberately simple: one accent colour, one font
 * weight change, applied everywhere via UIManager rather than styled
 * component-by-component.
 */
public final class UITheme {

    // A calm academic blue rather than anything flashy
    public static final Color ACCENT = new Color(0x1F, 0x4E, 0x79);
    public static final Color ACCENT_LIGHT = new Color(0xDD, 0xE9, 0xF5);
    public static final Color PANEL_BG = new Color(0xF7, 0xF9, 0xFB);

    private UITheme() { }

    public static void apply() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Fall back to the cross-platform default if the system L&F isn't available
        }

        Font base = new Font("SansSerif", Font.BOLD, 13);

        // Bold text everywhere
        String[] fontKeys = {
                "Label.font", "Button.font", "CheckBox.font", "RadioButton.font",
                "ComboBox.font", "TextField.font", "TextArea.font", "List.font",
                "TabbedPane.font", "Menu.font", "MenuItem.font", "MenuBar.font",
                "Table.font", "TableHeader.font", "TitledBorder.font",
                "OptionPane.messageFont", "OptionPane.buttonFont", "ToolTip.font"
        };

        for (String key : fontKeys) {
            UIManager.put(key, new FontUIResource(base));
        }

        // Theme colours
        UIManager.put("TabbedPane.selected", ACCENT_LIGHT);
        UIManager.put("TabbedPane.focus", ACCENT);
        UIManager.put("TitledBorder.titleColor", new ColorUIResource(ACCENT));

        // ===== Updated Table Header =====
        UIManager.put("TableHeader.background", new ColorUIResource(ACCENT_LIGHT));
        UIManager.put("TableHeader.foreground",
                new ColorUIResource(new Color(45, 45, 45))); // Dark charcoal
        UIManager.put("TableHeader.font",
                new FontUIResource(new Font("SansSerif", Font.BOLD, 13)));

        // Table selection colours
        UIManager.put("Table.selectionBackground", new ColorUIResource(ACCENT_LIGHT));
        UIManager.put("Table.selectionForeground", new ColorUIResource(Color.BLACK));

        // Progress bar
        UIManager.put("ProgressBar.foreground", new ColorUIResource(ACCENT));
    }

    /** Reusable bold header label for panel titles, e.g. "Add a new item". */
    public static JLabel heading(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 17));
        label.setForeground(ACCENT);
        return label;
    }
}