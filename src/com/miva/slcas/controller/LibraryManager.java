package com.miva.slcas.controller;

import com.miva.slcas.model.LibraryItem;
import com.miva.slcas.model.LibraryDatabase;
import com.miva.slcas.model.UserAccount;
import com.miva.slcas.model.BorrowRecord;
import com.miva.slcas.utils.MostFrequentCache;

import java.time.LocalDate;
import java.util.*;

/**
 * The central controller: owns the database, the undo stack for admin
 * actions, and the most-frequently-accessed cache. BorrowController
 * handles the borrow/return workflow specifically; this class handles
 * catalogue management (add/delete/undo) and reporting.
 */
public class LibraryManager {

    private final LibraryDatabase database;
    private final Deque<AdminAction> undoStack = new ArrayDeque<>();
    private final MostFrequentCache mostFrequentCache = new MostFrequentCache(5);

    public LibraryManager(LibraryDatabase database) {
        this.database = database;
    }

    public LibraryDatabase getDatabase() { return database; }
    public MostFrequentCache getMostFrequentCache() { return mostFrequentCache; }

    // ---- catalogue management ----

    public void addItem(LibraryItem item) {
        database.addItem(item);
        undoStack.push(new AdminAction() {
            @Override public void undo() { database.removeItem(item.getId()); }
            @Override public String getDescription() { return "Add item " + item.getTitle(); }
        });
    }

    /** @return true if the item existed and was removed. */
    public boolean deleteItem(String itemId) {
        LibraryItem item = database.findItemById(itemId);
        if (item == null) return false;
        database.removeItem(itemId);
        undoStack.push(new AdminAction() {
            @Override public void undo() { database.addItem(item); }
            @Override public String getDescription() { return "Delete item " + item.getTitle(); }
        });
        return true;
    }

    /** Pops the most recent admin action off the stack and reverses it.
     *  @return the description of what was undone, or null if the stack was empty. */
    public String undoLastAction() {
        if (undoStack.isEmpty()) return null;
        AdminAction action = undoStack.pop();
        action.undo();
        return action.getDescription();
    }

    public boolean hasUndoableAction() {
        return !undoStack.isEmpty();
    }

    /**
     * Polymorphism demo required by the brief: this method accepts any
     * LibraryItem - a Book, a Magazine, or a Journal - and produces the
     * right description and late-fee figure without ever checking
     * "instanceof Book" itself. Each subclass's own getCategory() and
     * getDailyLateFeeRate() override does the work.
     */
    public String printItemDetails(LibraryItem item, LocalDate today) {
        StringBuilder sb = new StringBuilder(item.describe());
        if (!item.isAvailable() && item.getDueDate() != null && today.isAfter(item.getDueDate())) {
            long daysLate = java.time.temporal.ChronoUnit.DAYS.between(item.getDueDate(), today);
            double fee = item.calculateLateFee(daysLate);
            sb.append(String.format(" | %d day(s) overdue, fee: %.2f", daysLate, fee));
        }
        return sb.toString();
    }

    // ---- reports ----

    public List<LibraryItem> mostBorrowedItems(int topN) {
        List<LibraryItem> sorted = new ArrayList<>(database.getAllItems());
        sorted.sort((a, b) -> Integer.compare(b.getTimesBorrowed(), a.getTimesBorrowed()));
        return sorted.subList(0, Math.min(topN, sorted.size()));
    }

    public List<UserAccount> usersWithOverdueItems(LocalDate today) {
        List<UserAccount> result = new ArrayList<>();
        for (UserAccount user : database.getAllUsers()) {
            if (!user.getOverdueLoans(today).isEmpty()) {
                result.add(user);
            }
        }
        return result;
    }

    public Map<String, Integer> categoryDistribution() {
        return database.countByCategoryRecursive();
    }

    /** Total outstanding fees for a user, computed recursively over their open,
     *  overdue loans rather than with a simple sum loop. */
    public double totalOverdueFeesForUser(UserAccount user, LocalDate today) {
        List<BorrowRecord> overdue = user.getOverdueLoans(today);
        return recursiveFeeSum(overdue, 0, today);
    }

    private double recursiveFeeSum(List<BorrowRecord> records, int index, LocalDate today) {
        if (index >= records.size()) {
            return 0.0; // base case
        }
        BorrowRecord record = records.get(index);
        LibraryItem item = database.findItemById(record.getItemId());
        long daysLate = java.time.temporal.ChronoUnit.DAYS.between(record.getDueDate(), today);
        double fee = (item == null) ? 0.0 : item.calculateLateFee(daysLate);
        return fee + recursiveFeeSum(records, index + 1, today); // recursive case
    }
}
