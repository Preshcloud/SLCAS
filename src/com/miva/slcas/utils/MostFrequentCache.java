package com.miva.slcas.utils;

import com.miva.slcas.model.LibraryItem;

/**
 * Fixed-size, array-backed cache of the most frequently borrowed items.
 * Deliberately a plain array (not a List/Map) per the brief's requirement
 * for a "quick fixed-size cache". Every time an item is borrowed the
 * controller calls register(item); the cache keeps itself sorted by
 * timesBorrowed, highest first, and simply drops whatever no longer
 * makes the top N.
 */
public class MostFrequentCache {

    private final LibraryItem[] slots;
    private int filled = 0;

    public MostFrequentCache(int capacity) {
        this.slots = new LibraryItem[capacity];
    }

    public void register(LibraryItem item) {
        // if it's already cached, just re-sort around its new count
        for (int i = 0; i < filled; i++) {
            if (slots[i] == item) {
                bubbleUp(i);
                return;
            }
        }
        if (filled < slots.length) {
            slots[filled] = item;
            bubbleUp(filled);
            filled++;
            return;
        }
        // cache is full - only replace the weakest slot if this item now beats it
        int weakestIndex = filled - 1;
        if (item.getTimesBorrowed() > slots[weakestIndex].getTimesBorrowed()) {
            slots[weakestIndex] = item;
            bubbleUp(weakestIndex);
        }
    }

    /** Moves the item at index up while it outranks its left neighbour -
     *  a small manual insertion step, cheap because capacity is tiny. */
    private void bubbleUp(int index) {
        while (index > 0 && slots[index].getTimesBorrowed() > slots[index - 1].getTimesBorrowed()) {
            LibraryItem temp = slots[index - 1];
            slots[index - 1] = slots[index];
            slots[index] = temp;
            index--;
        }
    }

    public LibraryItem[] snapshot() {
        LibraryItem[] result = new LibraryItem[filled];
        System.arraycopy(slots, 0, result, 0, filled);
        return result;
    }

    public int capacity() {
        return slots.length;
    }
}
