package com.irem.fairshare.expense.exception;

/** Thrown when a requested group, member or expense does not exist. Maps to HTTP 404. */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
