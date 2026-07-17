package com.miva.slcas.model;

import java.time.LocalDate;

/**
 * One line of a user's borrowing history. UserAccount is composed of a
 * list of these rather than inheriting anything from LibraryItem -
 * composition, not inheritance, since a borrow record IS-NOT-A item.
 */
public class BorrowRecord {

    private final String itemId;
    private final String itemTitle;
    private final LocalDate borrowDate;
    private final LocalDate dueDate;
    private LocalDate returnDate; // null while still out

    public BorrowRecord(String itemId, String itemTitle, LocalDate borrowDate, LocalDate dueDate) {
        this.itemId = itemId;
        this.itemTitle = itemTitle;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
    }

    public void markReturned(LocalDate returnDate) {
        this.returnDate = returnDate;
    }

    public boolean isOpen() {
        return returnDate == null;
    }

    public boolean isOverdue(LocalDate today) {
        return isOpen() && today.isAfter(dueDate);
    }

    public String getItemId() { return itemId; }
    public String getItemTitle() { return itemTitle; }
    public LocalDate getBorrowDate() { return borrowDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }

    @Override
    public String toString() {
        String status = isOpen() ? ("due " + dueDate) : ("returned " + returnDate);
        return itemTitle + " (" + itemId + ") - " + status;
    }
}
