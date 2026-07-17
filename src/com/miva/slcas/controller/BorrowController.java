package com.miva.slcas.controller;

import com.miva.slcas.model.LibraryDatabase;
import com.miva.slcas.model.LibraryItem;
import com.miva.slcas.model.UserAccount;
import com.miva.slcas.utils.MostFrequentCache;

import java.time.LocalDate;

/**
 * Everything to do with the borrow/return/reservation lifecycle.
 * Kept separate from LibraryManager because it touches two aggregates
 * at once (the item AND the user account) and has its own validation
 * rules that don't belong in either model class.
 */
public class BorrowController {

    private static final int DEFAULT_LOAN_DAYS = 14;

    private final LibraryDatabase database;
    private final MostFrequentCache mostFrequentCache;

    public BorrowController(LibraryDatabase database, MostFrequentCache mostFrequentCache) {
        this.database = database;
        this.mostFrequentCache = mostFrequentCache;
    }

    /**
     * Borrows an item for a user. If the item is already out, the user is
     * added to its reservation queue instead of the borrow failing silently -
     * the caller can tell the two cases apart because only the "unavailable"
     * case throws.
     */
    public LocalDate borrow(String userId, String itemId)
            throws ItemNotFoundException, UserNotFoundException, ItemUnavailableException {

        LibraryItem item = database.findItemById(itemId);
        if (item == null) throw new ItemNotFoundException(itemId);

        UserAccount user = database.findUserById(userId);
        if (user == null) throw new UserNotFoundException(userId);

        if (!item.isAvailable()) {
            item.addReservation(userId);
            throw new ItemUnavailableException(item.getTitle());
        }

        LocalDate today = LocalDate.now();
        LocalDate dueDate = today.plusDays(DEFAULT_LOAN_DAYS);
        item.borrowItem(userId, today, dueDate);
        user.recordBorrow(item.getId(), item.getTitle(), today, dueDate);
        mostFrequentCache.register(item);
        return dueDate;
    }

    /**
     * Returns an item. If anyone is waiting in the reservation queue, the
     * item is immediately handed to the next person in line instead of
     * sitting idle - the returned String is that next user's ID, or null
     * if nobody was waiting.
     */
    public String returnItem(String itemId) throws ItemNotFoundException {
        LibraryItem item = database.findItemById(itemId);
        if (item == null) throw new ItemNotFoundException(itemId);

        String previousBorrower = item.getBorrowedByUserId();
        if (previousBorrower != null) {
            UserAccount user = database.findUserById(previousBorrower);
            if (user != null) {
                user.recordReturn(itemId, LocalDate.now());
            }
        }
        item.returnItem();

        String nextUserId = item.pollNextReservation();
        if (nextUserId != null) {
            UserAccount nextUser = database.findUserById(nextUserId);
            if (nextUser != null) {
                LocalDate today = LocalDate.now();
                LocalDate dueDate = today.plusDays(DEFAULT_LOAN_DAYS);
                item.borrowItem(nextUserId, today, dueDate);
                nextUser.recordBorrow(item.getId(), item.getTitle(), today, dueDate);
                mostFrequentCache.register(item);
                return nextUserId;
            }
        }
        return null;
    }

    public void reserve(String userId, String itemId) throws ItemNotFoundException, UserNotFoundException {
        LibraryItem item = database.findItemById(itemId);
        if (item == null) throw new ItemNotFoundException(itemId);
        if (database.findUserById(userId) == null) throw new UserNotFoundException(userId);
        item.addReservation(userId);
    }
}
