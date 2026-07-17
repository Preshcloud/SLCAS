package com.miva.slcas.controller;

public class ItemUnavailableException extends Exception {
    public ItemUnavailableException(String title) {
        super("\"" + title + "\" is already borrowed and not available right now.");
    }
}
