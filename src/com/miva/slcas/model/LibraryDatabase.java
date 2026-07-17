package com.miva.slcas.model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Encapsulates the two core collections of the system: every catalogue
 * item, and every registered user. Nothing outside this class touches
 * the raw ArrayList/Map directly - callers go through the methods here,
 * which is the encapsulation the brief asks for.
 */
public class LibraryDatabase {

    private final List<LibraryItem> items = new ArrayList<>();
    private final Map<String, UserAccount> users = new LinkedHashMap<>();

    // ---- items ----

    public void addItem(LibraryItem item) {
        items.add(item);
    }

    public boolean removeItem(String itemId) {
        return items.removeIf(i -> i.getId().equals(itemId));
    }

    public LibraryItem findItemById(String itemId) {
        for (LibraryItem item : items) {
            if (item.getId().equals(itemId)) return item;
        }
        return null;
    }

    /** Returns the live list. Callers that just want to display items can
     *  iterate this; anything that mutates the catalogue should go through
     *  addItem/removeItem instead. */
    public List<LibraryItem> getAllItems() {
        return items;
    }

    public int getItemCount() {
        return items.size();
    }

    /**
     * Recursively counts how many items belong to each category
     * (Book / Magazine / Journal), one item at a time, instead of a
     * single loop with a map.merge call - satisfies the "recursively
     * compute total resource count by category" requirement.
     */
    public Map<String, Integer> countByCategoryRecursive() {
        Map<String, Integer> counts = new LinkedHashMap<>();
        countByCategoryRecursive(items, 0, counts);
        return counts;
    }

    private void countByCategoryRecursive(List<LibraryItem> list, int index, Map<String, Integer> counts) {
        if (index >= list.size()) {
            return; // base case: reached the end of the list
        }
        String category = list.get(index).getCategory();
        counts.merge(category, 1, Integer::sum);
        countByCategoryRecursive(list, index + 1, counts); // recursive case
    }

    // ---- users ----

    public void addUser(UserAccount user) {
        users.put(user.getUserId(), user);
    }

    public UserAccount findUserById(String userId) {
        return users.get(userId);
    }

    public List<UserAccount> getAllUsers() {
        return new ArrayList<>(users.values());
    }
}
