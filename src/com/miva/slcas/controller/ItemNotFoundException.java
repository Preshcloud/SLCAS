package com.miva.slcas.controller;

public class ItemNotFoundException extends Exception {
    public ItemNotFoundException(String itemId) {
        super("No catalogue item found with ID " + itemId);
    }
}
