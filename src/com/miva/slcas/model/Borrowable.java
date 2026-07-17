package com.miva.slcas.model;

import java.time.LocalDate;

/**
 * Contract for any catalogue item that can be borrowed and returned.
 * Implemented by LibraryItem so every subclass (Book, Magazine, Journal)
 * automatically gets borrowing behaviour, but keeping it as a separate
 * interface means a future item type that should NOT be borrowable
 * (e.g. a reference-only encyclopedia) can simply skip it.
 */
public interface Borrowable {

    boolean isAvailable();

    /**
     * Marks the item as borrowed by the given user, due back on dueDate.
     * @return true if the borrow succeeded, false if the item was already out.
     */
    boolean borrowItem(String userId, LocalDate borrowDate, LocalDate dueDate);

    /**
     * Marks the item as returned.
     * @return true if a return actually happened, false if it wasn't out.
     */
    boolean returnItem();

    LocalDate getDueDate();

    String getBorrowedByUserId();
}
