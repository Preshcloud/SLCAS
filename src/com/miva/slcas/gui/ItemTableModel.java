package com.miva.slcas.gui;

import com.miva.slcas.model.LibraryItem;

import javax.swing.table.AbstractTableModel;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Adapts a List<LibraryItem> to Swing's JTable. Kept deliberately dumb -
 * it just reflects whatever list it's given; panels call setItems()
 * whenever the underlying data changes (after add/delete/sort/search).
 */
public class ItemTableModel extends AbstractTableModel {

    private static final String[] COLUMNS = {
            "ID", "Type", "Title", "Author", "Year", "Status", "Due Date", "Times Borrowed"
    };

    private List<LibraryItem> items = new ArrayList<>();

    public void setItems(List<LibraryItem> newItems) {
        this.items = new ArrayList<>(newItems);
        fireTableDataChanged();
    }

    public LibraryItem getItemAt(int row) {
        return items.get(row);
    }

    @Override
    public int getRowCount() { return items.size(); }

    @Override
    public int getColumnCount() { return COLUMNS.length; }

    @Override
    public String getColumnName(int col) { return COLUMNS[col]; }

    @Override
    public Object getValueAt(int row, int col) {
        LibraryItem item = items.get(row);
        return switch (col) {
            case 0 -> item.getId();
            case 1 -> item.getCategory();
            case 2 -> item.getTitle();
            case 3 -> item.getAuthor();
            case 4 -> item.getYear();
            case 5 -> item.isAvailable() ? "Available" : "Borrowed";
            case 6 -> item.getDueDate() == null ? "-" : item.getDueDate().toString();
            case 7 -> item.getTimesBorrowed();
            default -> "";
        };
    }

    /** Used by the custom renderer to decide row colour without recomputing dates itself. */
    public boolean isOverdueAt(int row) {
        LibraryItem item = items.get(row);
        return !item.isAvailable() && item.getDueDate() != null && LocalDate.now().isAfter(item.getDueDate());
    }

    public boolean isBorrowedAt(int row) {
        return !items.get(row).isAvailable();
    }
}
