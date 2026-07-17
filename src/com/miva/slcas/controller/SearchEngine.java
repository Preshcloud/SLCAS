package com.miva.slcas.controller;

import com.miva.slcas.model.LibraryItem;

import java.util.ArrayList;
import java.util.List;

/**
 * All student-implemented search algorithms live here. The GUI's
 * Search & Sort panel decides which one to call: binary search only
 * makes sense once the catalogue is sorted by the field being searched,
 * so linear/recursive search are the fallback whenever it isn't.
 */
public class SearchEngine {

    public enum SearchField { TITLE, AUTHOR }

    /**
     * Straightforward linear scan, case-insensitive substring match.
     * Works regardless of sort order - the safe default.
     */
    public List<LibraryItem> linearSearch(List<LibraryItem> items, String query, SearchField field) {
        List<LibraryItem> results = new ArrayList<>();
        String needle = query.toLowerCase();
        for (LibraryItem item : items) {
            String haystack = (field == SearchField.TITLE ? item.getTitle() : item.getAuthor()).toLowerCase();
            if (haystack.contains(needle)) {
                results.add(item);
            }
        }
        return results;
    }

    /**
     * Recursive version of the same substring scan. Same result as
     * linearSearch, implemented as recursion-over-index instead of a loop
     * to satisfy the "recursive search" requirement independently of the
     * category-count and late-fee recursion elsewhere in the system.
     */
    public List<LibraryItem> recursiveSearch(List<LibraryItem> items, String query, SearchField field) {
        List<LibraryItem> results = new ArrayList<>();
        recursiveSearchHelper(items, query.toLowerCase(), field, 0, results);
        return results;
    }

    private void recursiveSearchHelper(List<LibraryItem> items, String needle, SearchField field,
                                        int index, List<LibraryItem> results) {
        if (index >= items.size()) {
            return; // base case
        }
        LibraryItem item = items.get(index);
        String haystack = (field == SearchField.TITLE ? item.getTitle() : item.getAuthor()).toLowerCase();
        if (haystack.contains(needle)) {
            results.add(item);
        }
        recursiveSearchHelper(items, needle, field, index + 1, results); // recursive case
    }

    /**
     * Iterative binary search for an exact title match. Only valid if
     * `items` is already sorted by title ascending - callers are
     * responsible for that precondition (the GUI tracks current sort state
     * and only offers binary search when it's safe).
     */
    public int binarySearchByTitle(List<LibraryItem> itemsSortedByTitle, String title) {
        int low = 0, high = itemsSortedByTitle.size() - 1;
        while (low <= high) {
            int mid = (low + high) / 2;
            int cmp = itemsSortedByTitle.get(mid).getTitle().compareToIgnoreCase(title);
            if (cmp == 0) return mid;
            if (cmp < 0) low = mid + 1; else high = mid - 1;
        }
        return -1;
    }

    /** Recursive binary search - same precondition as the iterative version. */
    public int recursiveBinarySearchByTitle(List<LibraryItem> itemsSortedByTitle, String title) {
        return recursiveBinaryHelper(itemsSortedByTitle, title, 0, itemsSortedByTitle.size() - 1);
    }

    private int recursiveBinaryHelper(List<LibraryItem> items, String title, int low, int high) {
        if (low > high) {
            return -1; // base case: not found
        }
        int mid = (low + high) / 2;
        int cmp = items.get(mid).getTitle().compareToIgnoreCase(title);
        if (cmp == 0) return mid;
        if (cmp < 0) return recursiveBinaryHelper(items, title, mid + 1, high);
        return recursiveBinaryHelper(items, title, low, mid - 1);
    }
}
