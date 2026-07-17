package com.miva.slcas.model;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.Queue;

/**
 * Abstract base for every catalogue item. Holds the fields and borrowing
 * behaviour common to Book, Magazine and Journal, and leaves the parts
 * that genuinely differ per item type (late-fee rate, category label)
 * as abstract methods for the subclasses to fill in.
 */
public abstract class LibraryItem implements Borrowable {

    protected final String id;
    protected String title;
    protected String author;
    protected int year;

    protected boolean available = true;
    protected String borrowedByUserId;
    protected LocalDate borrowDate;
    protected LocalDate dueDate;

    // how many times this item has ever been borrowed - feeds the
    // "most frequently accessed" cache and the "most borrowed" report
    protected int timesBorrowed = 0;

    // FIFO waitlist of user IDs waiting for this item when it's out
    protected final Queue<String> reservationQueue = new LinkedList<>();

    protected LibraryItem(String id, String title, String author, int year) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.year = year;
    }

    // ---- abstract, item-type-specific behaviour ----

    /** Late fee per day overdue, in naira. Differs by item type. */
    public abstract double getDailyLateFeeRate();

    /** Short label used throughout the GUI and reports, e.g. "Book". */
    public abstract String getCategory();

    /** Recursive late-fee calculation: rate * daysLate, computed recursively
     *  rather than with simple multiplication, as required by the brief. */
    public double calculateLateFee(long daysLate) {
        if (daysLate <= 0) {
            return 0.0;
        }
        // recursive case: fee for one day plus the fee for the rest
        return getDailyLateFeeRate() + calculateLateFee(daysLate - 1);
    }

    // ---- Borrowable implementation (shared across all item types) ----

    @Override
    public boolean isAvailable() {
        return available;
    }

    @Override
    public boolean borrowItem(String userId, LocalDate borrowDate, LocalDate dueDate) {
        if (!available) {
            return false;
        }
        this.available = false;
        this.borrowedByUserId = userId;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
        this.timesBorrowed++;
        return true;
    }

    @Override
    public boolean returnItem() {
        if (available) {
            return false;
        }
        this.available = true;
        this.borrowedByUserId = null;
        this.borrowDate = null;
        this.dueDate = null;
        return true;
    }

    @Override
    public LocalDate getDueDate() {
        return dueDate;
    }

    @Override
    public String getBorrowedByUserId() {
        return borrowedByUserId;
    }

    // ---- reservation queue ----

    public void addReservation(String userId) {
        if (!reservationQueue.contains(userId)) {
            reservationQueue.add(userId);
        }
    }

    public String pollNextReservation() {
        return reservationQueue.poll();
    }

    public Queue<String> getReservationQueue() {
        return reservationQueue;
    }

    // ---- plain getters / setters ----

    public String getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }
    public int getTimesBorrowed() { return timesBorrowed; }
    public LocalDate getBorrowDate() { return borrowDate; }

    /**
     * Used only by FileHandler when reloading saved data: sets the item's
     * state directly instead of replaying borrow/return calls, so loading
     * a file can never trigger side effects meant for live borrow actions.
     */
    public void restoreState(boolean available, String borrowedByUserId,
                              LocalDate borrowDate, LocalDate dueDate, int timesBorrowed) {
        this.available = available;
        this.borrowedByUserId = borrowedByUserId;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
        this.timesBorrowed = timesBorrowed;
    }

    /**
     * Polymorphic description used by LibraryManager.printItemDetails(LibraryItem),
     * which can be called with a Book, Magazine or Journal and always gets the
     * right details without knowing which subclass it holds.
     */
    public String describe() {
        return String.format("[%s] %s - %s (%d) | %s | %s",
                getCategory(), title, author, year,
                available ? "Available" : ("Borrowed by " + borrowedByUserId + ", due " + dueDate),
                id);
    }

    @Override
    public String toString() {
        return describe();
    }
}
