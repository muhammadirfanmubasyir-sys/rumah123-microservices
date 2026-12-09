package com.irfan.mubasyir.demo.exception;

// Custom Exception
public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(String id) {
        super("User not found with ID: " + id);
    }
}