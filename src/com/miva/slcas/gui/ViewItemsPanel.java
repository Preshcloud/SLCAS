package com.miva.slcas.gui;

import com.miva.slcas.controller.LibraryManager;

import javax.swing.*;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.Map;

/**
 * "View Items" tab: a sortable/searchable table of the whole catalogue,
 * plus a small live summary of how many items fall in each category
 * (computed via LibraryManager's recursive category count).
 */
public class ViewItemsPanel extends JPanel {

    private final LibraryManager manager;
    private final ItemTableModel tableModel = new ItemTableModel();
    private final JTable table;
    private final JLabel summaryLabel = new JLabel();

    public ViewItemsPanel(LibraryManager manager) {
        this.manager = manager;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        table = new JTable(tableModel);
        table.setRowSorter(new TableRowSorter<>(tableModel));
        table.setDefaultRenderer(Object.class, new ItemRowRenderer(tableModel));
        table.setToolTipText("Green = available, amber = borrowed, red = overdue");
        table.setRowHeight(22);

        JButton refreshButton = new JButton("Refresh");
        refreshButton.setMnemonic('R');
        refreshButton.setToolTipText("Reload the table from the current catalogue state");
        refreshButton.addActionListener(e -> refresh());

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(summaryLabel, BorderLayout.WEST);
        topPanel.add(refreshButton, BorderLayout.EAST);

        JPanel northStack = new JPanel(new BorderLayout(0, 6));
        northStack.add(UITheme.heading("Catalogue"), BorderLayout.NORTH);
        northStack.add(topPanel, BorderLayout.CENTER);

        add(northStack, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        refresh();
    }

    public void refresh() {
        tableModel.setItems(manager.getDatabase().getAllItems());
        Map<String, Integer> counts = manager.categoryDistribution();
        StringBuilder sb = new StringBuilder("<html><b>Total: " + manager.getDatabase().getItemCount() + " &nbsp; ");
        for (Map.Entry<String, Integer> e : counts.entrySet()) {
            sb.append(e.getKey()).append(": ").append(e.getValue()).append(" &nbsp; ");
        }
        sb.append("</b></html>");
        summaryLabel.setText(sb.toString());
    }
}
