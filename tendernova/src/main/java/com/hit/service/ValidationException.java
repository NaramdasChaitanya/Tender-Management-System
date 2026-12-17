package com.hit.service;

/** Business rule violation surfaced to the user as a flash message. */
public class ValidationException extends RuntimeException {
    public ValidationException(String message) { super(message); }
}