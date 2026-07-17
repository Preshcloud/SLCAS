package com.miva.slcas.controller;

/**
 * Command-pattern interface: every reversible admin operation
 * (currently: deleting an item) implements this and gets pushed onto
 * LibraryManager's undo stack. Undo() just replays the action in reverse.
 */
public interface AdminAction {
    void undo();
    String getDescription();
}
