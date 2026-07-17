package com.miva.slcas.gui;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;

/**
 * Advanced GUI requirement: a custom renderer. Colours each row of the
 * items table green for available, amber for borrowed-but-not-yet-due,
 * and red for overdue, so the status is visible at a glance instead of
 * only readable from the text column.
 */
public class ItemRowRenderer extends DefaultTableCellRenderer {

    private static final Color AVAILABLE = new Color(226, 246, 221);
    private static final Color BORROWED = new Color(255, 244, 214);
    private static final Color OVERDUE = new Color(252, 220, 220);

    private final ItemTableModel model;

    public ItemRowRenderer(ItemTableModel model) {
        this.model = model;
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                     boolean hasFocus, int row, int column) {
        Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        int modelRow = table.convertRowIndexToModel(row);

        if (!isSelected) {
            if (model.isOverdueAt(modelRow)) {
                c.setBackground(OVERDUE);
            } else if (model.isBorrowedAt(modelRow)) {
                c.setBackground(BORROWED);
            } else {
                c.setBackground(AVAILABLE);
            }
        } else {
            c.setBackground(table.getSelectionBackground());
        }
        return c;
    }
}
