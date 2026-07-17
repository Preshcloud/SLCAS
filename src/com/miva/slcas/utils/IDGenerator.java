package com.miva.slcas.utils;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Generates short, human-readable, unique IDs for items and users
 * (e.g. BK-0001, MG-0002, USR-0003) instead of raw UUIDs, so they're
 * easy to read in the GUI tables and easy to type into a search box.
 */
public final class IDGenerator {

    private static final AtomicInteger itemCounter = new AtomicInteger(0);
    private static final AtomicInteger userCounter = new AtomicInteger(0);

    private IDGenerator() { }

    public static String nextItemId(String categoryPrefix) {
        return categoryPrefix + "-" + String.format("%04d", itemCounter.incrementAndGet());
    }

    public static String nextUserId() {
        return "USR-" + String.format("%04d", userCounter.incrementAndGet());
    }

    /** Lets FileHandler re-seed the counters after loading existing data,
     *  so newly generated IDs never collide with ones loaded from disk. */
    public static void fastForwardItemCounter(int atLeast) {
        itemCounter.updateAndGet(current -> Math.max(current, atLeast));
    }

    public static void fastForwardUserCounter(int atLeast) {
        userCounter.updateAndGet(current -> Math.max(current, atLeast));
    }
}
