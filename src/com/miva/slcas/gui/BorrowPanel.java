package com.miva.slcas.gui;

import com.miva.slcas.controller.*;
import com.miva.slcas.model.BorrowRecord;
import com.miva.slcas.model.UserAccount;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

/**
 * "Borrow/Return" tab. A user is picked from a combo box, an item ID is
 * typed or picked from the catalogue table on the View Items tab, and
 * Borrow/Return/Reserve buttons drive the BorrowController. All the
 * failure paths (unknown item, unknown user, item already out) come back
 * as checked exceptions and are shown as dialog boxes rather than crashing.
 */
public class BorrowPanel extends JPanel {

    private final LibraryManager manager;
    private final BorrowController borrowController;

    private final JComboBox<UserAccount> userCombo = new JComboBox<>();
    private final JTextField itemIdField = new JTextField(12);
    private final JLabel statusLabel = new JLabel(" ");
    private final DefaultListModel<String> historyModel = new DefaultListModel<>();
    private final JList<String> historyList = new JList<>(historyModel);

    public BorrowPanel(LibraryManager manager, BorrowController borrowController) {
        this.manager = manager;
        this.borrowController = borrowController;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        form.add(new JLabel("User:"), gbc);
        gbc.gridx = 1;
        userCombo.setToolTipText("Select which user account is borrowing or returning");
        form.add(userCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        form.add(new JLabel("Item ID:"), gbc);
        gbc.gridx = 1;
        itemIdField.setToolTipText("Copy the ID column from the View Items tab, e.g. BK-0001");
        form.add(itemIdField, gbc);

        JButton borrowBtn = new JButton("Borrow");
        borrowBtn.setMnemonic('B');
        borrowBtn.addActionListener(e -> doBorrow());

        JButton returnBtn = new JButton("Return");
        returnBtn.setMnemonic('T');
        returnBtn.addActionListener(e -> doReturn());

        JButton reserveBtn = new JButton("Reserve");
        reserveBtn.setMnemonic('E');
        reserveBtn.setToolTipText("Join the waitlist for an item that's currently out");
        reserveBtn.addActionListener(e -> doReserve());

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 1;
        form.add(borrowBtn, gbc);
        gbc.gridx = 1;
        form.add(returnBtn, gbc);
        gbc.gridx = 2;
        form.add(reserveBtn, gbc);

        historyList.setToolTipText("Borrowing history for the selected user");

        JPanel northStack = new JPanel(new BorderLayout(0, 4));
        northStack.add(UITheme.heading("Borrow / Return"), BorderLayout.NORTH);
        northStack.add(form, BorderLayout.CENTER);

        add(northStack, BorderLayout.NORTH);
        add(new JScrollPane(historyList), BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);

        userCombo.addActionListener(e -> refreshHistory());
    }

    public void refreshUsers() {
        UserAccount selected = (UserAccount) userCombo.getSelectedItem();
        userCombo.removeAllItems();
        for (UserAccount u : manager.getDatabase().getAllUsers()) {
            userCombo.addItem(u);
        }
        if (selected != null) userCombo.setSelectedItem(selected);
        refreshHistory();
    }

    private void refreshHistory() {
        historyModel.clear();
        UserAccount user = (UserAccount) userCombo.getSelectedItem();
        if (user == null) return;
        List<BorrowRecord> history = user.getBorrowHistory();
        if (history.isEmpty()) {
            historyModel.addElement("(no borrowing history yet)");
        }
        for (BorrowRecord r : history) {
            historyModel.addElement(r.toString());
        }
    }

    private void doBorrow() {
        UserAccount user = (UserAccount) userCombo.getSelectedItem();
        String itemId = itemIdField.getText().trim();
        if (user == null) {
            JOptionPane.showMessageDialog(this, "Add a user first (Admin tab).", "No user selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (itemId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter an item ID to borrow.", "Missing item ID", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            LocalDate due = borrowController.borrow(user.getUserId(), itemId);
            statusLabel.setText(user.getName() + " borrowed " + itemId + ", due " + due);
            refreshHistory();
        } catch (ItemNotFoundException | UserNotFoundException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Cannot borrow", JOptionPane.ERROR_MESSAGE);
        } catch (ItemUnavailableException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage() + "\nYou've been added to the reservation queue instead.",
                    "Item unavailable", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void doReturn() {
        String itemId = itemIdField.getText().trim();
        if (itemId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter an item ID to return.", "Missing item ID", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            String nextUser = borrowController.returnItem(itemId);
            if (nextUser != null) {
                statusLabel.setText(itemId + " returned and handed straight to reserved user " + nextUser);
            } else {
                statusLabel.setText(itemId + " returned.");
            }
            refreshHistory();
        } catch (ItemNotFoundException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Cannot return", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void doReserve() {
        UserAccount user = (UserAccount) userCombo.getSelectedItem();
        String itemId = itemIdField.getText().trim();
        if (user == null || itemId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a user and enter an item ID first.", "Missing information", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            borrowController.reserve(user.getUserId(), itemId);
            statusLabel.setText(user.getName() + " added to the reservation queue for " + itemId);
        } catch (ItemNotFoundException | UserNotFoundException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Cannot reserve", JOptionPane.ERROR_MESSAGE);
        }
    }
}
