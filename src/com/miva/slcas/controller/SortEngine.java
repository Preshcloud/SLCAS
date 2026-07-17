package com.miva.slcas.controller;

import com.miva.slcas.model.LibraryItem;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * All student-implemented sorting algorithms live here, each written out
 * by hand rather than calling Collections.sort - that's the point of the
 * exercise. The GUI's algorithm dropdown picks which one runs; sortField
 * picks what field the comparison is based on.
 */
public class SortEngine {

    public enum Algorithm { SELECTION, INSERTION, MERGE, QUICK }
    public enum SortField { TITLE, AUTHOR, YEAR }

    public void sort(List<LibraryItem> items, Algorithm algorithm, SortField field) {
        Comparator<LibraryItem> comparator = comparatorFor(field);
        switch (algorithm) {
            case SELECTION -> selectionSort(items, comparator);
            case INSERTION -> insertionSort(items, comparator);
            case MERGE -> {
                List<LibraryItem> sorted = mergeSort(items, comparator);
                items.clear();
                items.addAll(sorted);
            }
            case QUICK -> quickSort(items, 0, items.size() - 1, comparator);
        }
    }

    private Comparator<LibraryItem> comparatorFor(SortField field) {
        return switch (field) {
            case TITLE -> Comparator.comparing(LibraryItem::getTitle, String.CASE_INSENSITIVE_ORDER);
            case AUTHOR -> Comparator.comparing(LibraryItem::getAuthor, String.CASE_INSENSITIVE_ORDER);
            case YEAR -> Comparator.comparingInt(LibraryItem::getYear);
        };
    }

    // ---- Selection sort: O(n^2), picks the smallest remaining each pass ----
    private void selectionSort(List<LibraryItem> items, Comparator<LibraryItem> cmp) {
        int n = items.size();
        for (int i = 0; i < n - 1; i++) {
            int smallest = i;
            for (int j = i + 1; j < n; j++) {
                if (cmp.compare(items.get(j), items.get(smallest)) < 0) {
                    smallest = j;
                }
            }
            if (smallest != i) {
                swap(items, i, smallest);
            }
        }
    }

    // ---- Insertion sort: O(n^2), good on small/near-sorted lists ----
    private void insertionSort(List<LibraryItem> items, Comparator<LibraryItem> cmp) {
        for (int i = 1; i < items.size(); i++) {
            LibraryItem key = items.get(i);
            int j = i - 1;
            while (j >= 0 && cmp.compare(items.get(j), key) > 0) {
                items.set(j + 1, items.get(j));
                j--;
            }
            items.set(j + 1, key);
        }
    }

    // ---- Merge sort: O(n log n), stable, recommended for the larger catalogue ----
    private List<LibraryItem> mergeSort(List<LibraryItem> items, Comparator<LibraryItem> cmp) {
        if (items.size() <= 1) {
            return new ArrayList<>(items); // base case
        }
        int mid = items.size() / 2;
        List<LibraryItem> left = mergeSort(items.subList(0, mid), cmp);
        List<LibraryItem> right = mergeSort(items.subList(mid, items.size()), cmp);
        return merge(left, right, cmp);
    }

    private List<LibraryItem> merge(List<LibraryItem> left, List<LibraryItem> right, Comparator<LibraryItem> cmp) {
        List<LibraryItem> result = new ArrayList<>(left.size() + right.size());
        int i = 0, j = 0;
        while (i < left.size() && j < right.size()) {
            if (cmp.compare(left.get(i), right.get(j)) <= 0) {
                result.add(left.get(i++));
            } else {
                result.add(right.get(j++));
            }
        }
        while (i < left.size()) result.add(left.get(i++));
        while (j < right.size()) result.add(right.get(j++));
        return result;
    }

    // ---- Quick sort: O(n log n) average, in place, Lomuto partition ----
    private void quickSort(List<LibraryItem> items, int low, int high, Comparator<LibraryItem> cmp) {
        if (low >= high) {
            return; // base case
        }
        int pivotIndex = partition(items, low, high, cmp);
        quickSort(items, low, pivotIndex - 1, cmp);
        quickSort(items, pivotIndex + 1, high, cmp);
    }

    private int partition(List<LibraryItem> items, int low, int high, Comparator<LibraryItem> cmp) {
        LibraryItem pivot = items.get(high);
        int i = low - 1;
        for (int j = low; j < high; j++) {
            if (cmp.compare(items.get(j), pivot) <= 0) {
                i++;
                swap(items, i, j);
            }
        }
        swap(items, i + 1, high);
        return i + 1;
    }

    private void swap(List<LibraryItem> items, int a, int b) {
        LibraryItem temp = items.get(a);
        items.set(a, items.get(b));
        items.set(b, temp);
    }
}
