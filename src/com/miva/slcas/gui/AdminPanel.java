package com.miva.slcas.gui;

import com.miva.slcas.controller.LibraryManager;
import com.miva.slcas.model.*;
import com.miva.slcas.utils.FileHandler;
import com.miva.slcas.utils.IDGenerator;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * "Admin" tab. Uses a CardLayout to switch between four sub-screens
 * (Add Item, Delete/Undo, Reports, Manage Users) picked from a side menu,
 * plus a separate Import/Export card that drives a JFileChooser. The Add
 * Item form is the "dynamic components" requirement: picking a different
 * item type at runtime swaps in a different set of extra fields.
 */
public class AdminPanel extends JPanel {

    private final LibraryManager manager;
    private final FileHandler fileHandler;
    private final Runnable onDataChanged;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cards = new JPanel();
    private JList<String> sideMenu;

    // Add Item card widgets
    private final JComboBox<String> typeCombo = new JComboBox<>(new String[]{"Book", "Magazine", "Journal"});
    private final JTextField titleField = new JTextField(18);
    private final JTextField authorField = new JTextField(18);
    private final JTextField yearField = new JTextField(6);
    private final CardLayout typeCardLayout = new CardLayout();
    private final JPanel typeFieldsPanel = new JPanel(typeCardLayout);
    private final JTextField isbnField = new JTextField(14);
    private final JTextField genreField = new JTextField(14);
    private final JTextField issueField = new JTextField(6);
    private final JTextField publisherField = new JTextField(14);
    private final JTextField volumeField = new JTextField(10);
    private final JTextField issnField = new JTextField(14);

    // Delete/Undo card widgets
    private final JTextField deleteIdField = new JTextField(12);
    private final JLabel undoStatusLabel = new JLabel(" ");

    // Reports card
    private final JTextArea reportArea = new JTextArea(16, 50);

    // Manage Users card
    private final JTextField userNameField = new JTextField(16);
    private final JTextField userEmailField = new JTextField(16);
    private final JComboBox<UserAccount.Role> roleCombo = new JComboBox<>(UserAccount.Role.values());
    private final DefaultListModel<UserAccount> userListModel = new DefaultListModel<>();
    private final JList<UserAccount> userList = new JList<>(userListModel);

    public AdminPanel(LibraryManager manager, FileHandler fileHandler, Runnable onDataChanged) {
        this.manager = manager;
        this.fileHandler = fileHandler;
        this.onDataChanged = onDataChanged;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] menuItems = {"Add Item", "Delete / Undo", "Reports", "Manage Users", "Import / Export"};
        sideMenu = new JList<>(menuItems);
        sideMenu.setSelectedIndex(0);
        sideMenu.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) cardLayout.show(cards, sideMenu.getSelectedValue());
        });
        sideMenu.setBorder(BorderFactory.createTitledBorder("Admin menu"));

        cards.setLayout(cardLayout);
        cards.add(buildAddItemCard(), "Add Item");
        cards.add(buildDeleteUndoCard(), "Delete / Undo");
        cards.add(buildReportsCard(), "Reports");
        cards.add(buildUsersCard(), "Manage Users");
        cards.add(buildImportExportCard(), "Import / Export");

        add(sideMenu, BorderLayout.WEST);
        add(cards, BorderLayout.CENTER);
        add(UITheme.heading("Admin"), BorderLayout.NORTH);

        refreshUsers();
    }

    /** Switches the visible admin card, keeping the side menu selection in sync.
     *  Used by the demo/screenshot driver as well as available for future deep-linking. */
    public void showCard(String cardName) {
        sideMenu.setSelectedValue(cardName, true);
        cardLayout.show(cards, cardName);
    }

    public void refreshCategoryReportForDemo() {
        showCategoryReport();
    }

    // ---------------- Add Item ----------------

    private JPanel buildAddItemCard() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;
        gbc.gridx = 0; gbc.gridy = row; panel.add(new JLabel("Type:"), gbc);
        gbc.gridx = 1; panel.add(typeCombo, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row; panel.add(new JLabel("Title:"), gbc);
        gbc.gridx = 1; titleField.setToolTipText("Full title of the item"); panel.add(titleField, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row; panel.add(new JLabel("Author:"), gbc);
        gbc.gridx = 1; panel.add(authorField, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row; panel.add(new JLabel("Year:"), gbc);
        gbc.gridx = 1; yearField.setToolTipText("Four-digit publication year, e.g. 2021"); panel.add(yearField, gbc);
        row++;

        // dynamic type-specific fields - this panel's visible card changes with typeCombo
        JPanel bookFields = new JPanel(new GridBagLayout());
        addLabelledField(bookFields, "ISBN:", isbnField, 0);
        addLabelledField(bookFields, "Genre:", genreField, 1);

        JPanel magazineFields = new JPanel(new GridBagLayout());
        addLabelledField(magazineFields, "Issue #:", issueField, 0);
        addLabelledField(magazineFields, "Publisher:", publisherField, 1);

        JPanel journalFields = new JPanel(new GridBagLayout());
        addLabelledField(journalFields, "Volume:", volumeField, 0);
        addLabelledField(journalFields, "ISSN:", issnField, 1);

        typeFieldsPanel.add(bookFields, "Book");
        typeFieldsPanel.add(magazineFields, "Magazine");
        typeFieldsPanel.add(journalFields, "Journal");

        typeCombo.addActionListener(e -> typeCardLayout.show(typeFieldsPanel, (String) typeCombo.getSelectedItem()));

        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        panel.add(typeFieldsPanel, gbc);
        row++;
        gbc.gridwidth = 1;

        JButton addButton = new JButton("Add Item");
        addButton.setMnemonic('A');
        addButton.addActionListener(e -> submitAddItem());
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        panel.add(addButton, gbc);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(panel, BorderLayout.NORTH);
        return wrapper;
    }

    private void addLabelledField(JPanel panel, String label, JTextField field, int row) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(3, 3, 3, 3);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1;
        panel.add(field, gbc);
    }

    private void submitAddItem() {
        String title = titleField.getText().trim();
        String author = authorField.getText().trim();
        String type = (String) typeCombo.getSelectedItem();

        if (title.isEmpty() || author.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Title and author are required.", "Missing information", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int year;
        try {
            year = Integer.parseInt(yearField.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Year must be a whole number, e.g. 2021.", "Invalid year", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            LibraryItem item = switch (type) {
                case "Book" -> new Book(IDGenerator.nextItemId("BK"), title, author, year,
                        isbnField.getText().trim(), genreField.getText().trim());
                case "Magazine" -> new Magazine(IDGenerator.nextItemId("MG"), title, author, year,
                        Integer.parseInt(issueField.getText().trim()), publisherField.getText().trim());
                case "Journal" -> new Journal(IDGenerator.nextItemId("JN"), title, author, year,
                        volumeField.getText().trim(), issnField.getText().trim());
                default -> throw new IllegalStateException("Unexpected type: " + type);
            };
            manager.addItem(item);
            JOptionPane.showMessageDialog(this, "Added " + item.getId() + " - " + item.getTitle());
            titleField.setText(""); authorField.setText(""); yearField.setText("");
            isbnField.setText(""); genreField.setText(""); issueField.setText("");
            publisherField.setText(""); volumeField.setText(""); issnField.setText("");
            onDataChanged.run();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Issue number must be a whole number.", "Invalid input", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ---------------- Delete / Undo ----------------

    private JPanel buildDeleteUndoCard() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Item ID to delete:"), gbc);
        gbc.gridx = 1;
        deleteIdField.setToolTipText("Copy the ID column from View Items, e.g. BK-0001");
        panel.add(deleteIdField, gbc);

        JButton deleteButton = new JButton("Delete");
        deleteButton.setMnemonic('D');
        deleteButton.addActionListener(e -> submitDelete());
        gbc.gridx = 2;
        panel.add(deleteButton, gbc);

        JButton undoButton = new JButton("Undo Last Action");
        undoButton.setMnemonic('U');
        undoButton.setToolTipText("Reverses the most recent add or delete (Stack-based undo)");
        undoButton.addActionListener(e -> {
            String desc = manager.undoLastAction();
            undoStatusLabel.setText(desc == null ? "Nothing to undo." : "Undid: " + desc);
            onDataChanged.run();
        });
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 2;
        panel.add(undoButton, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 3;
        panel.add(undoStatusLabel, gbc);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(panel, BorderLayout.NORTH);
        return wrapper;
    }

    private void submitDelete() {
        String id = deleteIdField.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter an item ID first.", "Missing item ID", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Delete item " + id + "? This can be undone.",
                "Confirm delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        boolean removed = manager.deleteItem(id);
        undoStatusLabel.setText(removed ? "Deleted " + id + "." : "No item found with ID " + id + ".");
        if (removed) onDataChanged.run();
    }

    // ---------------- Reports ----------------

    private JPanel buildReportsCard() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton mostBorrowedBtn = new JButton("Most Borrowed Items");
        mostBorrowedBtn.addActionListener(e -> showMostBorrowedReport());

        JButton overdueBtn = new JButton("Users With Overdue Items");
        overdueBtn.addActionListener(e -> showOverdueReport());

        JButton categoryBtn = new JButton("Category Distribution");
        categoryBtn.addActionListener(e -> showCategoryReport());

        JButton cacheBtn = new JButton("Most Frequently Accessed (cache)");
        cacheBtn.setToolTipText("Reads straight from the fixed-size array cache, not a fresh scan");
        cacheBtn.addActionListener(e -> showCacheReport());

        buttonRow.add(mostBorrowedBtn);
        buttonRow.add(overdueBtn);
        buttonRow.add(categoryBtn);
        buttonRow.add(cacheBtn);

        reportArea.setEditable(false);
        reportArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));

        panel.add(buttonRow, BorderLayout.NORTH);
        panel.add(new JScrollPane(reportArea), BorderLayout.CENTER);
        return panel;
    }

    private void showMostBorrowedReport() {
        StringBuilder sb = new StringBuilder("Most borrowed items:\n\n");
        List<LibraryItem> top = manager.mostBorrowedItems(10);
        if (top.isEmpty()) sb.append("(catalogue is empty)\n");
        for (LibraryItem item : top) {
            sb.append(String.format("%-10s %-30s borrowed %d time(s)%n", item.getId(), item.getTitle(), item.getTimesBorrowed()));
        }
        reportArea.setText(sb.toString());
    }

    private void showOverdueReport() {
        StringBuilder sb = new StringBuilder("Users with overdue items:\n\n");
        LocalDate today = LocalDate.now();
        List<UserAccount> overdueUsers = manager.usersWithOverdueItems(today);
        if (overdueUsers.isEmpty()) sb.append("(no overdue items right now)\n");
        for (UserAccount user : overdueUsers) {
            double fee = manager.totalOverdueFeesForUser(user, today);
            sb.append(String.format("%-20s %-10s owes fee: %.2f%n", user.getName(), user.getUserId(), fee));
            for (BorrowRecord r : user.getOverdueLoans(today)) {
                sb.append("    - ").append(r).append("\n");
            }
        }
        reportArea.setText(sb.toString());
    }

    private void showCategoryReport() {
        StringBuilder sb = new StringBuilder("Category distribution (computed recursively):\n\n");
        Map<String, Integer> counts = manager.categoryDistribution();
        if (counts.isEmpty()) sb.append("(catalogue is empty)\n");
        for (Map.Entry<String, Integer> e : counts.entrySet()) {
            sb.append(String.format("%-12s %d%n", e.getKey(), e.getValue()));
        }
        reportArea.setText(sb.toString());
    }

    private void showCacheReport() {
        StringBuilder sb = new StringBuilder("Most frequently accessed items (fixed-size array cache, capacity ")
                .append(manager.getMostFrequentCache().capacity()).append("):\n\n");
        LibraryItem[] snapshot = manager.getMostFrequentCache().snapshot();
        if (snapshot.length == 0) sb.append("(nothing borrowed yet)\n");
        for (LibraryItem item : snapshot) {
            sb.append(String.format("%-10s %-30s %d borrow(s)%n", item.getId(), item.getTitle(), item.getTimesBorrowed()));
        }
        reportArea.setText(sb.toString());
    }

    // ---------------- Manage Users ----------------

    private JPanel buildUsersCard() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0; form.add(new JLabel("Name:"), gbc);
        gbc.gridx = 1; form.add(userNameField, gbc);
        gbc.gridx = 0; gbc.gridy = 1; form.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1; form.add(userEmailField, gbc);
        gbc.gridx = 0; gbc.gridy = 2; form.add(new JLabel("Role:"), gbc);
        gbc.gridx = 1; form.add(roleCombo, gbc);

        JButton addUserBtn = new JButton("Add User");
        addUserBtn.setMnemonic('N');
        addUserBtn.addActionListener(e -> submitAddUser());
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        form.add(addUserBtn, gbc);

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(userList), BorderLayout.CENTER);
        return panel;
    }

    private void submitAddUser() {
        String name = userNameField.getText().trim();
        String email = userEmailField.getText().trim();
        if (name.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name and email are required.", "Missing information", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!email.contains("@")) {
            JOptionPane.showMessageDialog(this, "That doesn't look like a valid email address.", "Invalid email", JOptionPane.ERROR_MESSAGE);
            return;
        }
        UserAccount.Role role = (UserAccount.Role) roleCombo.getSelectedItem();
        UserAccount user = new UserAccount(IDGenerator.nextUserId(), name, email, role);
        manager.getDatabase().addUser(user);
        userNameField.setText("");
        userEmailField.setText("");
        refreshUsers();
        onDataChanged.run();
        JOptionPane.showMessageDialog(this, "Added user " + user.getUserId());
    }

    private void refreshUsers() {
        userListModel.clear();
        for (UserAccount u : manager.getDatabase().getAllUsers()) {
            userListModel.addElement(u);
        }
    }

    // ---------------- Import / Export ----------------

    private JPanel buildImportExportCard() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel info = new JLabel("Save or load the full catalogue and user list as JSON files.");
        JButton saveBtn = new JButton("Save Data Now");
        saveBtn.setToolTipText("Writes items.json and users.json to the data folder");
        saveBtn.addActionListener(e -> {
            try {
                fileHandler.saveAll(manager.getDatabase());
                JOptionPane.showMessageDialog(this, "Saved to " + fileHandler.getItemsFile().getParent());
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Could not save: " + ex.getMessage(), "Save failed", JOptionPane.ERROR_MESSAGE);
            }
        });

        JButton exportBtn = new JButton("Export Items To...");
        exportBtn.addActionListener(e -> exportItems());

        JButton importBtn = new JButton("Import Items From...");
        importBtn.addActionListener(e -> importItems());

        info.setAlignmentX(Component.LEFT_ALIGNMENT);
        saveBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        exportBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        importBtn.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(info);
        panel.add(Box.createVerticalStrut(10));
        panel.add(saveBtn);
        panel.add(Box.createVerticalStrut(6));
        panel.add(exportBtn);
        panel.add(Box.createVerticalStrut(6));
        panel.add(importBtn);
        return panel;
    }

    private void exportItems() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export items to JSON");
        chooser.setSelectedFile(new java.io.File("exported_items.json"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                java.nio.file.Files.writeString(chooser.getSelectedFile().toPath(),
                        com.miva.slcas.utils.JsonUtil.write(buildItemsExportList()));
                JOptionPane.showMessageDialog(this, "Exported to " + chooser.getSelectedFile());
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Export failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private java.util.List<Object> buildItemsExportList() {
        java.util.List<Object> list = new java.util.ArrayList<>();
        for (LibraryItem item : manager.getDatabase().getAllItems()) {
            java.util.Map<String, Object> map = new java.util.LinkedHashMap<>();
            map.put("category", item.getCategory());
            map.put("id", item.getId());
            map.put("title", item.getTitle());
            map.put("author", item.getAuthor());
            map.put("year", (double) item.getYear());
            map.put("available", item.isAvailable());
            list.add(map);
        }
        return list;
    }

    private void importItems() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Import items from JSON");
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                LibraryDatabase scratch = new LibraryDatabase();
                importFromExactFile(chooser.getSelectedFile(), scratch);
                for (LibraryItem item : scratch.getAllItems()) {
                    manager.addItem(item);
                }
                onDataChanged.run();
                JOptionPane.showMessageDialog(this, "Imported " + scratch.getItemCount() + " item(s).");
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Import failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /** Reads a JSON item array from an arbitrary file path (not the standard
     *  items.json convention) and adds the items to the given scratch database. */
    @SuppressWarnings("unchecked")
    private void importFromExactFile(java.io.File file, LibraryDatabase scratch) throws IOException {
        String text = java.nio.file.Files.readString(file.toPath());
        if (text.isBlank()) return;
        java.util.List<Object> itemList = (java.util.List<Object>) com.miva.slcas.utils.JsonUtil.parse(text);
        for (Object o : itemList) {
            java.util.Map<String, Object> map = (java.util.Map<String, Object>) o;
            String category = (String) map.get("category");
            String id = (String) map.get("id");
            String title = (String) map.get("title");
            String author = (String) map.get("author");
            int year = ((Double) map.get("year")).intValue();
            LibraryItem item = switch (category) {
                case "Book" -> new Book(id, title, author, year, "", "");
                case "Magazine" -> new Magazine(id, title, author, year, 0, "");
                case "Journal" -> new Journal(id, title, author, year, "", "");
                default -> null;
            };
            if (item != null) scratch.addItem(item);
        }
    }
}
