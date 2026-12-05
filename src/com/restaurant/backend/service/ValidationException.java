package com.restaurant.backend.service;

/**
 * Thrown when user input breaks a business rule. The message is written for the person
 * at the screen; the UI shows it as is in a JOptionPane.
 *
 * [MODULE 6 - Inheritance] Extends RuntimeException, which extends Exception, which extends Throwable.
 */
public class ValidationException extends RuntimeException {

    public ValidationException(String message) {
        super(message);
    }
}
