package com.irem.fairshare.settlement.exception;

/** Thrown when a settlement does not exist. Maps to HTTP 404. */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
