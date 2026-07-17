package com.miva.slcas.controller;

public class UserNotFoundException extends Exception {
    public UserNotFoundException(String userId) {
        super("No user account found with ID " + userId);
    }
}
