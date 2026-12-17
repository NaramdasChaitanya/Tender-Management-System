package com.hit.util;

/** Wraps checked SQL exceptions so servlets can fail fast. */
public class DataException extends RuntimeException {
    public DataException(String message, Throwable cause) { super(message, cause); }
    public DataException(Throwable cause) { super(cause); }
}