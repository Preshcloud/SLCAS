package com.miva.slcas.gui;

import com.miva.slcas.controller.LibraryManager;
import com.miva.slcas.controller.SearchEngine;
import com.miva.slcas.controller.SortEngine;
import com.miva.slcas.model.LibraryItem;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * "Search & Sort" tab. Lets the user pick a search algorithm (linear,
 * recursive, or binary) and a sort algorithm + field via dropdowns, per
 * the brief's requirement for a GUI dropdown to choose the algorithm.
 * Binary search is only enabled once the catalogue is actually sorted by
 * the field being searched, since that's the whole precondition for it
 * to work correctly.
 */
public class SearchSortPanel extends JPanel {

    private final LibraryManager manager;
    private final SearchEngine searchEngine;
    private final SortEngine sortEngine;

    private final JTextField queryField = new JTextField(18);
    private final JComboBox<SearchEngine.SearchField> searchFieldCombo = new JComboBox<>(SearchEngine.SearchField.values());
    private final JComboBox<String> searchAlgoCombo = new JComboBox<>(new String[]{"Linear", "Recursive", "Binary (title, sorted only)"});

    private final JComboBox<SortEngine.SortField> sortFieldCombo = new JComboBox<>(SortEngine.SortField.values());
    private final JComboBox<SortEngine.Algorithm> sortAlgoCombo = new JComboBox<>(SortEngine.Algorithm.values());

    private final ItemTableModel tableModel = new ItemTableModel();
    private final JTable table = new JTable(tableModel);
    private final JLabel stateLabel = new JLabel("Catalogue is not currently sorted by any field.");

    // tracks what the live catalogue list is currently sorted by, so we know
    // when binary search on title is actually valid
    private SortEngine.SortField currentSortField = null;

    public SearchSortPanel(LibraryManager manager, SearchEngine searchEngine, SortEngine sortEngine) {
        this.manager = manager;
        this.searchEngine = searchEngine;
        this.sortEngine = sortEngine;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel controls = new JPanel();
        controls.setLayout(new BoxLayout(controls, BoxLayout.Y_AXIS));

        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchRow.add(new JLabel("Search:"));
        queryField.setToolTipText("Partial text is fine for linear/recursive search");
        searchRow.add(queryField);
        searchRow.add(searchFieldCombo);
        searchRow.add(searchAlgoCombo);
        JButton searchBtn = new JButton("Search");
        searchBtn.setMnemonic('S');
        searchBtn.addActionListener(e -> doSearch());
        searchRow.add(searchBtn);
        JButton clearBtn = new JButton("Clear");
        clearBtn.addActionListener(e -> refreshFromDatabase());
        searchRow.add(clearBtn);

        JPanel sortRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        sortRow.add(new JLabel("Sort by:"));
        sortRow.add(sortFieldCombo);
        sortRow.add(new JLabel("using:"));
        sortRow.add(sortAlgoCombo);
        JButton sortBtn = new JButton("Sort");
        sortBtn.setMnemonic('O');
        sortBtn.addActionListener(e -> doSort());
        sortRow.add(sortBtn);

        controls.add(searchRow);
        controls.add(sortRow);
        controls.add(stateLabel);

        table.setDefaultRenderer(Object.class, new ItemRowRenderer(tableModel));
        table.setRowHeight(22);

        JPanel northStack = new JPanel(new BorderLayout(0, 4));
        northStack.add(UITheme.heading("Search & Sort"), BorderLayout.NORTH);
        northStack.add(controls, BorderLayout.CENTER);

        add(northStack, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        refreshFromDatabase();
    }

    public void refreshFromDatabase() {
        currentSortField = null;
        stateLabel.setText("Catalogue is not currently sorted by any field.");
        tableModel.setItems(manager.getDatabase().getAllItems());
    }

    private void doSort() {
        SortEngine.SortField field = (SortEngine.SortField) sortFieldCombo.getSelectedItem();
        SortEngine.Algorithm algo = (SortEngine.Algorithm) sortAlgoCombo.getSelectedItem();
        List<LibraryItem> items = manager.getDatabase().getAllItems();
        long start = System.nanoTime();
        sortEngine.sort(items, algo, field);
        long micros = (System.nanoTime() - start) / 1000;
        currentSortField = field;
        stateLabel.setText(String.format("Sorted by %s using %s sort in %d microseconds.", field, algo, micros));
        tableModel.setItems(items);
    }

    private void doSearch() {
        String query = queryField.getText().trim();
        if (query.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Type something to search for first.", "Empty search", JOptionPane.WARNING_MESSAGE);
            return;
        }
        SearchEngine.SearchField field = (SearchEngine.SearchField) searchFieldCombo.getSelectedItem();
        String algo = (String) searchAlgoCombo.getSelectedItem();
        List<LibraryItem> allItems = manager.getDatabase().getAllItems();

        if (algo.startsWith("Binary")) {
            if (field != SearchEngine.SearchField.TITLE || currentSortField != SortEngine.SortField.TITLE) {
                JOptionPane.showMessageDialog(this,
                        "Binary search needs the catalogue sorted by Title first.\nUse the Sort controls above (Title + any algorithm), then try again.",
                        "Sort required for binary search", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int index = searchEngine.binarySearchByTitle(allItems, query);
            if (index < 0) {
                stateLabel.setText("Binary search: no exact title match for \"" + query + "\".");
                tableModel.setItems(List.of());
            } else {
                stateLabel.setText("Binary search found an exact title match at position " + index + ".");
                tableModel.setItems(List.of(allItems.get(index)));
            }
            return;
        }

        List<LibraryItem> results = algo.equals("Recursive")
                ? searchEngine.recursiveSearch(allItems, query, field)
                : searchEngine.linearSearch(allItems, query, field);

        stateLabel.setText(algo + " search found " + results.size() + " match(es) for \"" + query + "\".");
        tableModel.setItems(results);
    }
}
